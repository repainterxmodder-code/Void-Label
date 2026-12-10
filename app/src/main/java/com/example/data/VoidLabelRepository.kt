package com.example.data

import com.example.model.CartItemRecord
import com.example.model.FulfillmentStatus
import com.example.model.OrderLineItem
import com.example.model.OrderRecord
import com.example.model.PaymentMethod
import com.example.model.PaymentStatus
import com.example.model.Product
import com.example.model.ProductCatalogResolver
import com.example.model.QikinkSyncStatus
import com.example.model.SavedAddress
import com.example.model.StoreCollection
import com.example.model.StoreConfig
import com.example.model.UserProfile
import com.example.model.WishlistItem
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

class VoidLabelRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, uid: String? = auth.currentUser?.uid): Flow<T> {
        return this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val ex = firestoreError ?: (error as? Exception)
            if (ex != null && (uid == null || auth.currentUser?.uid == uid)) {
                handleFirestoreError(ex, op, path)
            }
            throw error
        }
    }

    // --- STOREFRONT READS (Public non-PII catalog) ---

    fun observeStoreConfig(): Flow<StoreConfig> {
        val path = "store_config/main"
        return db.collection("store_config").document("main")
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(StoreConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: VoidLabelSeedData.defaultConfig
                } else {
                    VoidLabelSeedData.defaultConfig
                }
            }
            .logFirestoreErrors(OperationType.GET, path)
    }

    fun observeCollections(): Flow<List<StoreCollection>> {
        val path = "collections"
        return db.collection("collections")
            .orderBy("displayOrder", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(StoreCollection::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (list.isEmpty()) VoidLabelSeedData.defaultCollections.map { (id, col) -> col.copy(id = id) } else list
            }
            .logFirestoreErrors(OperationType.LIST, path)
    }

    fun observeProducts(): Flow<List<Product>> {
        val path = "products"
        return db.collection("products")
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (list.isEmpty()) VoidLabelSeedData.defaultProducts.map { it.second } else list
            }
            .logFirestoreErrors(OperationType.LIST, path)
    }

    // --- USER PROFILE & ADDRESSES ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        require(uid == userId) { "Refusing cross-user profile read." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .logFirestoreErrors(OperationType.GET, path, uid)
        )
    }

    suspend fun ensureUserProfile(displayName: String, email: String): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val existing = docRef.get().await()
            val safeName = displayName.trim().ifBlank { "Member" }.take(80)
            val safeEmail = email.trim().ifBlank { "member@thevoidlabel.in" }.take(120)
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "phone" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(displayName: String, phone: String): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim()
            require(cleanName.isNotEmpty() && cleanName.length <= 80) { "Name must be 1 to 80 characters." }
            val cleanPhone = phone.trim().take(20)
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            docRef.update(
                mapOf(
                    "displayName" to cleanName,
                    "phone" to cleanPhone,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeSavedAddresses(userId: String): Flow<List<SavedAddress>> = flow {
        val uid = requireUserId()
        require(uid == userId) { "Refusing cross-user address read." }
        val path = "users/$uid/addresses"
        emitAll(
            db.collection("users").document(uid).collection("addresses")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavedAddress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun saveAddress(address: SavedAddress): Result<Unit> {
        var path = "users/unknown/addresses"
        return try {
            val uid = requireUserId()
            val cleanLabel = address.label.trim().ifBlank { "Home" }.take(40)
            val cleanName = address.fullName.trim().take(80)
            val cleanPhone = address.phone.trim().take(20)
            val cleanStreet = address.streetAddress.trim().take(200)
            val cleanCity = address.city.trim().take(60)
            val cleanState = address.stateName.trim().take(60)
            val cleanPin = address.pinCode.trim().take(12)
            require(cleanName.isNotEmpty()) { "Full name is required." }
            require(cleanPhone.length >= 6) { "Valid phone number is required." }
            require(cleanStreet.length >= 3) { "Street address must be at least 3 characters." }
            require(cleanCity.isNotEmpty() && cleanState.isNotEmpty()) { "City and state are required." }
            require(cleanPin.length >= 4) { "Valid PIN code is required." }

            val col = db.collection("users").document(uid).collection("addresses")
            val docRef = if (address.id.isNotBlank()) col.document(address.id) else col.document()
            path = docRef.path

            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "label" to cleanLabel,
                "fullName" to cleanName,
                "phone" to cleanPhone,
                "streetAddress" to cleanStreet,
                "city" to cleanCity,
                "stateName" to cleanState,
                "pinCode" to cleanPin,
                "deliveryInstructions" to address.deliveryInstructions.trim().take(200),
                "defaultAddress" to address.defaultAddress,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (address.id.isBlank()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                payload["createdAt"] = requireNotNull(address.createdAt) { "Missing createdAt for update" }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(addressId: String): Result<Unit> {
        var path = "users/unknown/addresses/$addressId"
        return try {
            val uid = requireUserId()
            require(addressId.isNotBlank()) { "Address ID required." }
            val docRef = db.collection("users").document(uid).collection("addresses").document(addressId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- CART & WISHLIST ---

    fun observeCart(userId: String): Flow<List<CartItemRecord>> = flow {
        val uid = requireUserId()
        require(uid == userId) { "Refusing cross-user cart read." }
        val path = "users/$uid/cart"
        emitAll(
            db.collection("users").document(uid).collection("cart")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CartItemRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun addToCart(
        product: Product,
        size: String,
        color: String,
        quantityToAdd: Long,
        qikinkSku: String
    ): Result<Unit> {
        var path = "users/unknown/cart"
        return try {
            val uid = requireUserId()
            val safeSize = size.trim().ifBlank { "M" }.take(16)
            val safeColor = color.trim().ifBlank { "Obsidian" }.take(40)
            val docId = "${product.id}_${safeSize}_${safeColor}"
                .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                .take(120)
            val docRef = db.collection("users").document(uid).collection("cart").document(docId)
            path = docRef.path
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existingQty = snap.getLong("quantity") ?: 1L
                val nextQty = (existingQty + quantityToAdd).coerceIn(1L, 20L)
                docRef.update(
                    mapOf(
                        "quantity" to nextQty,
                        "unitPriceInr" to product.priceInr,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val resolvedMedia = ProductCatalogResolver.resolveMedia(
                    product = product,
                    selectedColor = safeColor,
                    allowReferenceFallbackForAlternateColor = true
                )
                val preferredUrl = resolvedMedia.galleryItems.firstOrNull { !it.imageUrl.isNullOrBlank() }?.imageUrl?.take(1000)
                val resolvedFallback = ProductCatalogResolver.effectiveFallbackKey(product).ifBlank { "none" }.take(40)
                val payload = mapOf(
                    "userId" to uid,
                    "productId" to product.id,
                    "productName" to product.name.take(100),
                    "category" to product.category.take(60),
                    "selectedSize" to safeSize,
                    "selectedColor" to safeColor,
                    "unitPriceInr" to product.priceInr,
                    "quantity" to quantityToAdd.coerceIn(1L, 20L),
                    "imageUrl" to preferredUrl,
                    "fallbackKey" to resolvedFallback,
                    "qikinkSku" to qikinkSku.take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(cartItemId: String, newQuantity: Long): Result<Unit> {
        var path = "users/unknown/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            require(cartItemId.isNotBlank()) { "Cart item ID required." }
            val bounded = newQuantity.coerceIn(1L, 20L)
            val docRef = db.collection("users").document(uid).collection("cart").document(cartItemId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "quantity" to bounded,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeCartItem(cartItemId: String): Result<Unit> {
        var path = "users/unknown/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            require(cartItemId.isNotBlank()) { "Cart item ID required." }
            val docRef = db.collection("users").document(uid).collection("cart").document(cartItemId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearCart(cartItems: List<CartItemRecord>): Result<Unit> {
        var path = "users/unknown/cart"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            cartItems.forEach { item ->
                if (item.id.isNotBlank()) {
                    val ref = db.collection("users").document(uid).collection("cart").document(item.id)
                    path = ref.path
                    batch.delete(ref)
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeWishlist(userId: String): Flow<List<WishlistItem>> = flow {
        val uid = requireUserId()
        require(uid == userId) { "Refusing cross-user wishlist read." }
        val path = "users/$uid/wishlist"
        emitAll(
            db.collection("users").document(uid).collection("wishlist")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WishlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun toggleWishlist(product: Product, currentlyWishlisted: Boolean): Result<Unit> {
        var path = "users/unknown/wishlist/${product.id}"
        return try {
            val uid = requireUserId()
            require(product.id.isNotBlank()) { "Product ID required." }
            val docRef = db.collection("users").document(uid).collection("wishlist").document(product.id)
            path = docRef.path
            if (currentlyWishlisted) {
                docRef.delete().await()
            } else {
                val resolvedMedia = ProductCatalogResolver.resolveMedia(product)
                val preferredUrl = resolvedMedia.galleryItems.firstOrNull { !it.imageUrl.isNullOrBlank() }?.imageUrl?.take(1000)
                val resolvedFallback = ProductCatalogResolver.effectiveFallbackKey(product).ifBlank { "none" }.take(40)
                val payload = mapOf(
                    "userId" to uid,
                    "productId" to product.id,
                    "productName" to product.name.take(100),
                    "priceInr" to product.priceInr,
                    "imageUrl" to preferredUrl,
                    "fallbackKey" to resolvedFallback,
                    "createdAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun mergeGuestItemsIntoAccount(
        guestCartItems: List<CartItemRecord>,
        guestWishlistItems: List<WishlistItem>
    ): Result<Unit> {
        var path = "users/unknown/cart"
        return try {
            val uid = requireUserId()
            guestCartItems.forEach { item ->
                val safeSize = item.selectedSize.trim().ifBlank { "M" }.take(16)
                val safeColor = item.selectedColor.trim().ifBlank { "Obsidian" }.take(40)
                val docId = "${item.productId}_${safeSize}_${safeColor}"
                    .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                    .take(120)
                val docRef = db.collection("users").document(uid).collection("cart").document(docId)
                path = docRef.path
                val snap = docRef.get().await()
                if (snap.exists()) {
                    val existingQty = snap.getLong("quantity") ?: 1L
                    val nextQty = (existingQty + item.quantity).coerceIn(1L, 20L)
                    docRef.update(
                        mapOf(
                            "quantity" to nextQty,
                            "unitPriceInr" to item.unitPriceInr,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    val payload = mapOf(
                        "userId" to uid,
                        "productId" to item.productId,
                        "productName" to item.productName.take(100),
                        "category" to item.category.take(60),
                        "selectedSize" to safeSize,
                        "selectedColor" to safeColor,
                        "unitPriceInr" to item.unitPriceInr,
                        "quantity" to item.quantity.coerceIn(1L, 20L),
                        "imageUrl" to item.imageUrl?.take(1000),
                        "fallbackKey" to item.fallbackKey.ifBlank { "none" }.take(40),
                        "qikinkSku" to item.qikinkSku.take(80),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    docRef.set(payload).await()
                }
            }

            guestWishlistItems.forEach { item ->
                val cleanProdId = item.productId.trim()
                if (cleanProdId.isNotEmpty()) {
                    val safeDocId = cleanProdId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
                    val wishRef = db.collection("users").document(uid).collection("wishlist").document(safeDocId)
                    path = wishRef.path
                    val snap = wishRef.get().await()
                    if (!snap.exists()) {
                        val payload = mapOf(
                            "userId" to uid,
                            "productId" to cleanProdId,
                            "productName" to item.productName.take(100),
                            "priceInr" to item.priceInr,
                            "imageUrl" to item.imageUrl?.take(1000),
                            "fallbackKey" to item.fallbackKey.ifBlank { "none" }.take(40),
                            "createdAt" to FieldValue.serverTimestamp()
                        ).filterValues { it != null }
                        wishRef.set(payload).await()
                    }
                }
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- ORDERS & TRACKING ---

    fun observeUserOrders(userId: String): Flow<List<OrderRecord>> = flow {
        val uid = requireUserId()
        require(uid == userId) { "Refusing cross-user order query." }
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OrderRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun createOrder(
        orderNumber: String,
        customerName: String,
        customerEmail: String,
        customerPhone: String,
        streetAddress: String,
        city: String,
        stateName: String,
        pinCode: String,
        deliveryInstructions: String,
        items: List<OrderLineItem>,
        subtotalInr: Double,
        shippingInr: Double,
        taxInr: Double,
        discountInr: Double,
        promoCode: String,
        totalInr: Double,
        paymentMethod: PaymentMethod,
        upiApp: String,
        paymentStatus: PaymentStatus,
        paymentReference: String,
        idempotencyKey: String
    ): Result<String> {
        var path = "orders"
        return try {
            val uid = requireUserId()
            require(items.isNotEmpty() && items.size <= 25) { "Order must contain 1 to 25 items." }
            require(
                paymentStatus == PaymentStatus.PENDING_VERIFICATION ||
                    paymentStatus == PaymentStatus.COD_PENDING
            ) { "Client can only create pending or COD orders." }

            val sanitizedKey = idempotencyKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(110)
            val docId = "ord_$sanitizedKey"
            val docRef = db.collection("orders").document(docId)
            path = docRef.path
            val nowTs = Timestamp.now()

            val itemMaps = items.map { line ->
                mapOf(
                    "productId" to line.productId,
                    "productName" to line.productName,
                    "selectedSize" to line.selectedSize,
                    "selectedColor" to line.selectedColor,
                    "quantity" to line.quantity,
                    "unitPriceInr" to line.unitPriceInr,
                    "imageUrl" to line.imageUrl,
                    "fallbackKey" to line.fallbackKey.ifBlank { "hoodie" },
                    "qikinkSkuMapping" to line.qikinkSkuMapping,
                    "qikinkDesignMapping" to line.qikinkDesignMapping
                ).filterValues { it != null }
            }

            val initialStatusEvents = listOf(
                mapOf(
                    "status" to FulfillmentStatus.ORDER_CONFIRMED.name,
                    "label" to FulfillmentStatus.ORDER_CONFIRMED.label,
                    "note" to "Order $orderNumber created by customer",
                    "actorUid" to uid,
                    "occurredAt" to nowTs
                )
            )
            val initialPaymentEvents = listOf(
                mapOf(
                    "status" to paymentStatus.name,
                    "method" to paymentMethod.name,
                    "reference" to paymentReference.take(128),
                    "note" to paymentStatus.label,
                    "occurredAt" to nowTs
                )
            )

            val payload = mapOf(
                "userId" to uid,
                "orderNumber" to orderNumber.take(32),
                "customerName" to customerName.trim().take(80),
                "customerEmail" to customerEmail.trim().take(120),
                "customerPhone" to customerPhone.trim().take(20),
                "streetAddress" to streetAddress.trim().take(200),
                "city" to city.trim().take(60),
                "stateName" to stateName.trim().take(60),
                "pinCode" to pinCode.trim().take(12),
                "deliveryInstructions" to deliveryInstructions.trim().take(200),
                "items" to itemMaps,
                "subtotalInr" to subtotalInr,
                "shippingInr" to shippingInr,
                "taxInr" to taxInr,
                "discountInr" to discountInr,
                "promoCode" to promoCode.trim().take(32),
                "totalInr" to totalInr,
                "paymentMethod" to paymentMethod.name,
                "upiApp" to upiApp.take(24),
                "paymentStatus" to paymentStatus.name,
                "paymentReference" to paymentReference.take(128),
                "fulfillmentStatus" to FulfillmentStatus.ORDER_CONFIRMED.name,
                "qikinkSyncStatus" to QikinkSyncStatus.NOT_SUBMITTED.name,
                "courierName" to "",
                "trackingNumber" to "",
                "idempotencyKey" to idempotencyKey.take(80),
                "statusHistory" to initialStatusEvents,
                "paymentEvents" to initialPaymentEvents,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelPendingOrder(orderId: String): Result<Unit> {
        var path = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank()) { "Order ID required." }
            val docRef = db.collection("orders").document(orderId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "paymentStatus" to PaymentStatus.CANCELLED.name,
                    "fulfillmentStatus" to FulfillmentStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- NEWSLETTER ---

    suspend fun subscribeNewsletter(email: String): Result<Unit> {
        var path = "newsletter_subscribers"
        return try {
            val uid = requireUserId()
            val clean = email.trim().lowercase(Locale.US)
            require(clean.contains("@") && clean.length in 3..120) { "Enter a valid email address." }
            val safeId = clean.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            val docRef = db.collection("newsletter_subscribers").document(safeId)
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "email" to clean,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
