package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GuestSessionStore
import com.example.data.VoidLabelRepository
import com.example.fulfillment.QikinkFulfillmentAdapter
import com.example.model.CartItemRecord
import com.example.model.FulfillmentStatus
import com.example.model.OrderLineItem
import com.example.model.OrderRecord
import com.example.model.PaymentMethod
import com.example.model.PaymentStatus
import com.example.model.Product
import com.example.model.ProductSortOption
import com.example.model.QikinkSyncStatus
import com.example.model.SavedAddress
import com.example.model.StoreCollection
import com.example.model.StoreConfig
import com.example.model.UpiApp
import com.example.model.UserProfile
import com.example.model.WishlistItem
import com.example.payment.PaymentGateway
import com.example.payment.PaymentInitiationResult
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ShopFilterState(
    val searchQuery: String = "",
    val selectedCategory: String = "ALL",
    val selectedSize: String = "ALL",
    val selectedColor: String = "ALL",
    val maxPriceInr: Double = 10000.0,
    val sortOption: ProductSortOption = ProductSortOption.NEWEST
)

data class CheckoutInputState(
    val customerName: String = "",
    val customerEmail: String = "",
    val customerPhone: String = "",
    val streetAddress: String = "",
    val city: String = "",
    val stateName: String = "",
    val pinCode: String = "",
    val deliveryInstructions: String = "",
    val promoInput: String = "",
    val appliedPromoCode: String? = null,
    val promoError: String? = null,
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.UPI,
    val selectedUpiApp: UpiApp = UpiApp.GPAY,
    val paymentReference: String = "",
    val hasConfirmedPayment: Boolean = false,
    val validationError: String? = null,
    val draftIdempotencyKey: String = UUID.randomUUID().toString()
)

data class StorefrontSnapshot(
    val config: StoreConfig = StoreConfig(),
    val collections: List<StoreCollection> = emptyList(),
    val products: List<Product> = emptyList(),
    val userProfile: UserProfile? = null,
    val savedAddresses: List<SavedAddress> = emptyList(),
    val cartItems: List<CartItemRecord> = emptyList(),
    val wishlist: List<WishlistItem> = emptyList(),
    val userOrders: List<OrderRecord> = emptyList()
)

class VoidLabelStoreViewModel(
    private val repository: VoidLabelRepository,
    val currentUserId: String,
    initialDisplayName: String,
    val initialEmail: String,
    private val guestSessionStore: GuestSessionStore? = null
) : ViewModel() {

    private companion object {
        const val TAG = "VoidLabelStoreVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    val paymentGateway = PaymentGateway()
    val qikinkAdapter = QikinkFulfillmentAdapter()

    private val _filters = MutableStateFlow(ShopFilterState())
    val filters: StateFlow<ShopFilterState> = _filters.asStateFlow()

    private val _checkoutInput = MutableStateFlow(
        CheckoutInputState(
            customerName = initialDisplayName,
            customerEmail = initialEmail
        )
    )
    val checkoutInput: StateFlow<CheckoutInputState> = _checkoutInput.asStateFlow()

    private val _uiNotice = MutableStateFlow<String?>(null)
    val uiNotice: StateFlow<String?> = _uiNotice.asStateFlow()

    private val _lastCreatedOrderId = MutableStateFlow<String?>(null)
    val lastCreatedOrderId: StateFlow<String?> = _lastCreatedOrderId.asStateFlow()

    private val _isSubmittingOrder = MutableStateFlow(false)
    val isSubmittingOrder: StateFlow<Boolean> = _isSubmittingOrder.asStateFlow()

    private val _isGuestSyncComplete = MutableStateFlow(
        guestSessionStore?.snapshotForAccountMerge()?.isEmpty ?: true
    )
    val isGuestSyncComplete: StateFlow<Boolean> = _isGuestSyncComplete.asStateFlow()

    private val submittedIdempotencyKeys = mutableSetOf<String>()

    private fun <T> Flow<T>.toSafeUiState(label: String): StateFlow<UiState<T>> {
        return this
            .map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(root.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    private val baseCatalogFlow = combine(
        repository.observeStoreConfig(),
        repository.observeCollections(),
        repository.observeProducts()
    ) { config, collections, products ->
        Triple(config, collections, products)
    }

    private val userStateFlow = combine(
        repository.observeUserProfile(currentUserId),
        repository.observeSavedAddresses(currentUserId),
        repository.observeCart(currentUserId),
        repository.observeWishlist(currentUserId),
        repository.observeUserOrders(currentUserId)
    ) { profile, addresses, cart, wishlist, orders ->
        listOf(profile, addresses, cart, wishlist, orders)
    }

    val storefrontState: StateFlow<UiState<StorefrontSnapshot>> = combine(
        baseCatalogFlow,
        userStateFlow
    ) { (config, collections, products), userList ->
        @Suppress("UNCHECKED_CAST")
        val profile = userList[0] as UserProfile?
        @Suppress("UNCHECKED_CAST")
        val addresses = userList[1] as List<SavedAddress>
        @Suppress("UNCHECKED_CAST")
        val cart = userList[2] as List<CartItemRecord>
        @Suppress("UNCHECKED_CAST")
        val wishlist = userList[3] as List<WishlistItem>
        @Suppress("UNCHECKED_CAST")
        val orders = userList[4] as List<OrderRecord>

        StorefrontSnapshot(
            config = config,
            collections = collections,
            products = products,
            userProfile = profile,
            savedAddresses = addresses,
            cartItems = cart,
            wishlist = wishlist,
            userOrders = orders
        )
    }.toSafeUiState("storefront")

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(initialDisplayName, initialEmail)
            val guestPayload = guestSessionStore?.snapshotForAccountMerge()
            if (guestPayload != null && !guestPayload.isEmpty) {
                if (guestPayload.cartItems.isNotEmpty() || guestPayload.wishlistItems.isNotEmpty()) {
                    val mergeResult = repository.mergeGuestItemsIntoAccount(
                        guestCartItems = guestPayload.cartItems,
                        guestWishlistItems = guestPayload.wishlistItems
                    )
                    if (mergeResult.isFailure) {
                        _uiNotice.value = "Could not sync all saved bag items automatically. Please review your bag."
                    }
                }
                if (guestPayload.appliedPromoCode != null || guestPayload.promoInput.isNotBlank()) {
                    _checkoutInput.update {
                        it.copy(
                            promoInput = guestPayload.promoInput,
                            appliedPromoCode = guestPayload.appliedPromoCode
                        )
                    }
                }
                guestSessionStore.clearCartWishlistPromoAfterSync()
                if (guestPayload.cartItems.isNotEmpty()) {
                    _uiNotice.value = "Your ${guestPayload.cartItems.sumOf { it.quantity }} bag item(s) have been saved to your account."
                }
            }
            _isGuestSyncComplete.value = true
        }
    }

    fun clearNotice() {
        _uiNotice.value = null
    }

    fun showNotice(message: String) {
        _uiNotice.value = message
    }

    // --- FILTERS ---

    fun updateSearchQuery(query: String) {
        _filters.update { it.copy(searchQuery = query) }
    }

    fun selectCategoryFilter(category: String) {
        _filters.update { it.copy(selectedCategory = category) }
    }

    fun selectSizeFilter(size: String) {
        _filters.update { it.copy(selectedSize = size) }
    }

    fun selectColorFilter(color: String) {
        _filters.update { it.copy(selectedColor = color) }
    }

    fun updateMaxPrice(priceInr: Double) {
        _filters.update { it.copy(maxPriceInr = priceInr) }
    }

    fun selectSortOption(option: ProductSortOption) {
        _filters.update { it.copy(sortOption = option) }
    }

    fun resetFilters() {
        _filters.value = ShopFilterState()
    }

    fun filterAndSortProducts(products: List<Product>, filter: ShopFilterState): List<Product> {
        val q = filter.searchQuery.trim().lowercase(Locale.US)
        val filtered = products.filter { p ->
            p.active &&
                (q.isEmpty() || p.name.lowercase(Locale.US).contains(q) ||
                    p.category.lowercase(Locale.US).contains(q) ||
                    p.description.lowercase(Locale.US).contains(q)) &&
                (filter.selectedCategory == "ALL" || p.category.equals(filter.selectedCategory, ignoreCase = true)) &&
                (filter.selectedSize == "ALL" || p.sizes.any { it.equals(filter.selectedSize, ignoreCase = true) }) &&
                (filter.selectedColor == "ALL" || p.colors.any { it.equals(filter.selectedColor, ignoreCase = true) }) &&
                p.priceInr <= filter.maxPriceInr
        }
        return when (filter.sortOption) {
            ProductSortOption.NEWEST -> filtered.sortedByDescending { it.createdAt?.seconds ?: 0L }
            ProductSortOption.PRICE_LOW_HIGH -> filtered.sortedBy { it.priceInr }
            ProductSortOption.PRICE_HIGH_LOW -> filtered.sortedByDescending { it.priceInr }
            ProductSortOption.POPULARITY -> filtered.sortedByDescending { it.popularityScore }
        }
    }

    // --- CART & WISHLIST ACTIONS ---

    fun addToCart(product: Product, size: String, color: String, quantity: Long = 1L) {
        if (product.stockCount <= 0L) {
            _uiNotice.value = "${product.name} is currently out of stock."
            return
        }
        viewModelScope.launch {
            val sku = qikinkAdapter.buildVariantSku(product, size, color)
            val result = repository.addToCart(product, size, color, quantity, sku)
            _uiNotice.value = if (result.isSuccess) {
                "Added ${product.name} ($size · $color) to bag."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Could not add to bag."
            }
        }
    }

    fun updateCartQuantity(cartItemId: String, newQty: Long) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItemId, newQty)
        }
    }

    fun removeCartItem(cartItemId: String) {
        viewModelScope.launch {
            repository.removeCartItem(cartItemId)
        }
    }

    fun toggleWishlist(product: Product, currentlyWishlisted: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleWishlist(product, currentlyWishlisted)
            if (res.isSuccess) {
                _uiNotice.value = if (currentlyWishlisted) {
                    "Removed ${product.name} from wishlist."
                } else {
                    "Saved ${product.name} to wishlist."
                }
            }
        }
    }

    // --- CHECKOUT & PROMO ---

    fun updateCheckoutForm(transform: (CheckoutInputState) -> CheckoutInputState) {
        _checkoutInput.update { transform(it).copy(validationError = null) }
    }

    fun prefillFromAddress(address: SavedAddress) {
        _checkoutInput.update {
            it.copy(
                customerName = address.fullName,
                customerPhone = address.phone,
                streetAddress = address.streetAddress,
                city = address.city,
                stateName = address.stateName,
                pinCode = address.pinCode,
                deliveryInstructions = address.deliveryInstructions,
                validationError = null
            )
        }
        _uiNotice.value = "Loaded '${address.label}' address."
    }

    fun applyPromoCode() {
        _checkoutInput.update { state ->
            val code = state.promoInput.trim().uppercase(Locale.US)
            if (code == "VOID10" || code == "UNSEEN10") {
                state.copy(appliedPromoCode = code, promoError = null)
            } else if (code.isEmpty()) {
                state.copy(appliedPromoCode = null, promoError = null)
            } else {
                state.copy(promoError = "Code not recognized — try VOID10")
            }
        }
    }

    fun clearPromoCode() {
        _checkoutInput.update {
            it.copy(promoInput = "", appliedPromoCode = null, promoError = null)
        }
    }

    fun computeSubtotal(items: List<CartItemRecord>): Double = items.sumOf { it.lineTotalInr }

    fun computeDiscount(subtotal: Double, appliedCode: String?): Double =
        if (appliedCode != null) subtotal * 0.10 else 0.0

    fun computeShipping(subtotal: Double, config: StoreConfig): Double {
        if (subtotal <= 0.0) return 0.0
        return if (subtotal >= config.freeShippingThresholdInr) 0.0 else config.shippingFeeInr
    }

    fun computeTax(taxableAmount: Double, config: StoreConfig): Double {
        return (taxableAmount * (config.taxRatePercent / 100.0)).coerceAtLeast(0.0)
    }

    fun placeOrder(snapshot: StorefrontSnapshot) {
        if (_isSubmittingOrder.value) return
        val form = _checkoutInput.value
        val items = snapshot.cartItems
        if (items.isEmpty()) {
            _checkoutInput.update { it.copy(validationError = "Your shopping bag is empty.") }
            return
        }
        val idempotencyKey = form.draftIdempotencyKey
        if (idempotencyKey in submittedIdempotencyKeys) {
            return
        }
        val validationError = when {
            form.customerName.isBlank() -> "Customer name is required."
            !form.customerEmail.contains("@") -> "Valid email address is required."
            form.customerPhone.trim().length < 10 -> "Valid 10-digit Indian phone number is required."
            form.streetAddress.trim().length < 5 -> "Complete shipping address is required."
            form.city.isBlank() || form.stateName.isBlank() -> "City and state are required."
            form.pinCode.trim().length != 6 -> "Enter a valid 6-digit Indian PIN code."
            form.selectedPaymentMethod == PaymentMethod.COD && !snapshot.config.codEnabled ->
                "Cash on Delivery is currently disabled by store administration."
            else -> null
        }
        if (validationError != null) {
            _checkoutInput.update { it.copy(validationError = validationError) }
            return
        }

        val subtotal = computeSubtotal(items)
        val discount = computeDiscount(subtotal, form.appliedPromoCode)
        val afterDiscount = (subtotal - discount).coerceAtLeast(0.0)
        val shipping = computeShipping(afterDiscount, snapshot.config)
        val tax = computeTax(afterDiscount, snapshot.config)
        val total = afterDiscount + shipping + tax

        val orderNumber = "TVL-${(1000..9999).random()}"

        val paymentResult = paymentGateway.initiateCheckout(
            method = form.selectedPaymentMethod,
            upiApp = if (form.selectedPaymentMethod == PaymentMethod.UPI) form.selectedUpiApp else null,
            codEnabledByAdmin = snapshot.config.codEnabled,
            orderNumber = orderNumber,
            merchantUpiId = snapshot.config.merchantUpiId,
            merchantPayeeName = snapshot.config.merchantPayeeName,
            cardPaymentLinkUrl = snapshot.config.cardPaymentLinkUrl,
            userPaymentReference = form.paymentReference
        )

        if (form.selectedPaymentMethod != PaymentMethod.COD &&
            paymentResult is PaymentInitiationResult.AwaitingProviderVerification &&
            !form.hasConfirmedPayment
        ) {
            _checkoutInput.update {
                it.copy(validationError = "Please tick the confirmation box confirming you completed the payment.")
            }
            return
        }

        val (paymentStatus, paymentRef, noticeMsg) = when (paymentResult) {
            is PaymentInitiationResult.CodConfirmedPendingCollection -> Triple(
                PaymentStatus.COD_PENDING,
                paymentResult.reference,
                "Order $orderNumber placed with Cash on Delivery (Pending Collection)."
            )
            is PaymentInitiationResult.AwaitingProviderVerification -> Triple(
                PaymentStatus.PENDING_VERIFICATION,
                paymentResult.reference,
                paymentResult.message
            )
            is PaymentInitiationResult.Cancelled -> {
                _checkoutInput.update { it.copy(validationError = "Payment was cancelled.") }
                return
            }
            is PaymentInitiationResult.Failed -> {
                _checkoutInput.update { it.copy(validationError = paymentResult.message) }
                return
            }
        }

        val lineItems = items.map { cart ->
            val prod = snapshot.products.find { it.id == cart.productId }
            OrderLineItem(
                productId = cart.productId,
                productName = cart.productName,
                selectedSize = cart.selectedSize,
                selectedColor = cart.selectedColor,
                quantity = cart.quantity,
                unitPriceInr = cart.unitPriceInr,
                imageUrl = cart.imageUrl ?: prod?.imageUrls?.firstOrNull(),
                fallbackKey = cart.fallbackKey.ifBlank { prod?.fallbackKey ?: "hoodie" },
                qikinkSkuMapping = cart.qikinkSku.ifBlank {
                    prod?.let { qikinkAdapter.buildVariantSku(it, cart.selectedSize, cart.selectedColor) } ?: ""
                },
                qikinkDesignMapping = prod?.qikinkDesignId ?: ""
            )
        }

        viewModelScope.launch {
            _isSubmittingOrder.value = true
            val res = repository.createOrder(
                orderNumber = orderNumber,
                customerName = form.customerName,
                customerEmail = form.customerEmail,
                customerPhone = form.customerPhone,
                streetAddress = form.streetAddress,
                city = form.city,
                stateName = form.stateName,
                pinCode = form.pinCode,
                deliveryInstructions = form.deliveryInstructions,
                items = lineItems,
                subtotalInr = subtotal,
                shippingInr = shipping,
                taxInr = tax,
                discountInr = discount,
                promoCode = form.appliedPromoCode ?: "",
                totalInr = total,
                paymentMethod = form.selectedPaymentMethod,
                upiApp = if (form.selectedPaymentMethod == PaymentMethod.UPI) form.selectedUpiApp.name else "",
                paymentStatus = paymentStatus,
                paymentReference = paymentRef,
                idempotencyKey = idempotencyKey
            )
            _isSubmittingOrder.value = false

            if (res.isSuccess) {
                submittedIdempotencyKeys.add(idempotencyKey)
                repository.clearCart(items)
                _checkoutInput.update {
                    it.copy(
                        promoInput = "",
                        appliedPromoCode = null,
                        promoError = null,
                        paymentReference = "",
                        hasConfirmedPayment = false,
                        validationError = null,
                        draftIdempotencyKey = UUID.randomUUID().toString()
                    )
                }
                _lastCreatedOrderId.value = res.getOrNull()
                _uiNotice.value = noticeMsg
            } else {
                _checkoutInput.update {
                    it.copy(validationError = res.exceptionOrNull()?.localizedMessage ?: "Failed to create order.")
                }
            }
        }
    }

    fun cancelPendingOrder(orderId: String) {
        viewModelScope.launch {
            val res = repository.cancelPendingOrder(orderId)
            _uiNotice.value = if (res.isSuccess) "Order cancelled." else "Unable to cancel order."
        }
    }

    // --- PROFILE, ADDRESSES & NEWSLETTER ---

    fun updateProfile(displayName: String, phone: String) {
        viewModelScope.launch {
            val res = repository.updateUserProfile(displayName, phone)
            _uiNotice.value = if (res.isSuccess) "Profile updated." else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun saveAddress(address: SavedAddress) {
        viewModelScope.launch {
            val res = repository.saveAddress(address)
            _uiNotice.value = if (res.isSuccess) "Address saved." else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            val res = repository.deleteAddress(addressId)
            if (res.isSuccess) _uiNotice.value = "Address removed."
        }
    }

    fun subscribeNewsletter(email: String) {
        viewModelScope.launch {
            val res = repository.subscribeNewsletter(email)
            _uiNotice.value = if (res.isSuccess) {
                "Subscribed to THE VOID LABEL dispatches."
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Enter a valid email address."
            }
        }
    }
}
