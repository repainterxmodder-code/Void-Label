package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.CartItemRecord
import com.example.model.Product
import com.example.model.ProductCatalogResolver
import com.example.model.WishlistItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject

data class GuestMergePayload(
    val cartItems: List<CartItemRecord>,
    val wishlistItems: List<WishlistItem>,
    val promoInput: String,
    val appliedPromoCode: String?
) {
    val isEmpty: Boolean
        get() = cartItems.isEmpty() && wishlistItems.isEmpty() && appliedPromoCode == null && promoInput.isBlank()
}

interface GuestSessionPersistence {
    fun getString(key: String): String?
    fun putString(key: String, value: String?)
}

class SharedPrefsGuestPersistence(context: Context) : GuestSessionPersistence {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("void_label_guest_session", Context.MODE_PRIVATE)

    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun putString(key: String, value: String?) {
        prefs.edit().apply {
            if (value == null) remove(key) else putString(key, value)
        }.apply()
    }
}

class InMemoryGuestPersistence : GuestSessionPersistence {
    private val map = mutableMapOf<String, String>()
    override fun getString(key: String): String? = map[key]
    override fun putString(key: String, value: String?) {
        if (value == null) map.remove(key) else map[key] = value
    }
}

class GuestSessionStore(
    private val persistence: GuestSessionPersistence = InMemoryGuestPersistence()
) {
    companion object {
        private const val KEY_CART = "guest_cart_json"
        private const val KEY_WISHLIST = "guest_wishlist_json"
        private const val KEY_PROMO_INPUT = "guest_promo_input"
        private const val KEY_PROMO_APPLIED = "guest_promo_applied"
        private const val KEY_PENDING_ROUTE = "guest_pending_post_auth_route"

        @Volatile
        private var instance: GuestSessionStore? = null

        fun getInstance(context: Context): GuestSessionStore {
            return instance ?: synchronized(this) {
                instance ?: GuestSessionStore(SharedPrefsGuestPersistence(context)).also {
                    instance = it
                }
            }
        }
    }

    private val lock = Any()

    private val _cartItems = MutableStateFlow(loadCartFromPersistence())
    val cartItems: StateFlow<List<CartItemRecord>> = _cartItems.asStateFlow()

    private val _wishlistItems = MutableStateFlow(loadWishlistFromPersistence())
    val wishlistItems: StateFlow<List<WishlistItem>> = _wishlistItems.asStateFlow()

    private val _promoInput = MutableStateFlow(persistence.getString(KEY_PROMO_INPUT).orEmpty())
    val promoInput: StateFlow<String> = _promoInput.asStateFlow()

    private val _appliedPromoCode = MutableStateFlow(persistence.getString(KEY_PROMO_APPLIED)?.takeIf { it.isNotBlank() })
    val appliedPromoCode: StateFlow<String?> = _appliedPromoCode.asStateFlow()

    private val _pendingPostAuthRoute = MutableStateFlow(persistence.getString(KEY_PENDING_ROUTE)?.takeIf { it.isNotBlank() })
    val pendingPostAuthRoute: StateFlow<String?> = _pendingPostAuthRoute.asStateFlow()

    fun addToCart(
        product: Product,
        size: String,
        color: String,
        quantityToAdd: Long,
        qikinkSku: String
    ) {
        val safeSize = size.trim().ifBlank { "M" }.take(16)
        val safeColor = color.trim().ifBlank { "Obsidian" }.take(40)
        val docId = "${product.id}_${safeSize}_${safeColor}"
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(120)

        synchronized(lock) {
            _cartItems.update { current ->
                val idx = current.indexOfFirst { it.id == docId }
                val updated = if (idx >= 0) {
                    val existing = current[idx]
                    val nextQty = (existing.quantity + quantityToAdd).coerceIn(1L, 20L)
                    current.toMutableList().apply {
                        this[idx] = existing.copy(
                            quantity = nextQty,
                            unitPriceInr = product.priceInr
                        )
                    }
                } else {
                    val resolvedMedia = ProductCatalogResolver.resolveMedia(
                        product = product,
                        selectedColor = safeColor,
                        allowReferenceFallbackForAlternateColor = true
                    )
                    val preferredUrl = resolvedMedia.galleryItems
                        .firstOrNull { !it.imageUrl.isNullOrBlank() }
                        ?.imageUrl
                        ?.take(1000)
                    val resolvedFallback = ProductCatalogResolver.effectiveFallbackKey(product).ifBlank { "none" }.take(40)
                    current + CartItemRecord(
                        id = docId,
                        userId = "guest",
                        productId = product.id,
                        productName = product.name.take(100),
                        category = product.category.take(60),
                        selectedSize = safeSize,
                        selectedColor = safeColor,
                        unitPriceInr = product.priceInr,
                        quantity = quantityToAdd.coerceIn(1L, 20L),
                        imageUrl = preferredUrl,
                        fallbackKey = resolvedFallback,
                        qikinkSku = qikinkSku.take(80)
                    )
                }
                saveCartToPersistence(updated)
                updated
            }
        }
    }

    fun updateCartQuantity(cartItemId: String, newQuantity: Long) {
        val bounded = newQuantity.coerceIn(1L, 20L)
        synchronized(lock) {
            _cartItems.update { current ->
                val updated = current.map { item ->
                    if (item.id == cartItemId) item.copy(quantity = bounded) else item
                }
                saveCartToPersistence(updated)
                updated
            }
        }
    }

    fun removeCartItem(cartItemId: String) {
        synchronized(lock) {
            _cartItems.update { current ->
                val updated = current.filterNot { it.id == cartItemId }
                saveCartToPersistence(updated)
                updated
            }
        }
    }

    fun toggleWishlist(product: Product, currentlyWishlisted: Boolean) {
        synchronized(lock) {
            _wishlistItems.update { current ->
                val updated = if (currentlyWishlisted) {
                    current.filterNot { it.productId == product.id }
                } else if (current.any { it.productId == product.id }) {
                    current
                } else {
                    val resolvedMedia = ProductCatalogResolver.resolveMedia(product)
                    val preferredUrl = resolvedMedia.galleryItems
                        .firstOrNull { !it.imageUrl.isNullOrBlank() }
                        ?.imageUrl
                        ?.take(1000)
                    val resolvedFallback = ProductCatalogResolver.effectiveFallbackKey(product).ifBlank { "none" }.take(40)
                    current + WishlistItem(
                        id = product.id,
                        userId = "guest",
                        productId = product.id,
                        productName = product.name.take(100),
                        priceInr = product.priceInr,
                        imageUrl = preferredUrl,
                        fallbackKey = resolvedFallback
                    )
                }
                saveWishlistToPersistence(updated)
                updated
            }
        }
    }

    fun setPromoState(promoInput: String, appliedCode: String?) {
        synchronized(lock) {
            _promoInput.value = promoInput
            _appliedPromoCode.value = appliedCode
            persistence.putString(KEY_PROMO_INPUT, promoInput)
            persistence.putString(KEY_PROMO_APPLIED, appliedCode)
        }
    }

    fun setPendingPostAuthRoute(route: String?) {
        synchronized(lock) {
            val clean = route?.takeIf { it.isNotBlank() }
            _pendingPostAuthRoute.value = clean
            persistence.putString(KEY_PENDING_ROUTE, clean)
        }
    }

    fun consumePendingPostAuthRoute(): String? {
        synchronized(lock) {
            val route = _pendingPostAuthRoute.value
            _pendingPostAuthRoute.value = null
            persistence.putString(KEY_PENDING_ROUTE, null)
            return route
        }
    }

    fun snapshotForAccountMerge(): GuestMergePayload {
        synchronized(lock) {
            return GuestMergePayload(
                cartItems = _cartItems.value,
                wishlistItems = _wishlistItems.value,
                promoInput = _promoInput.value,
                appliedPromoCode = _appliedPromoCode.value
            )
        }
    }

    fun clearCartWishlistPromoAfterSync() {
        synchronized(lock) {
            _cartItems.value = emptyList()
            _wishlistItems.value = emptyList()
            _promoInput.value = ""
            _appliedPromoCode.value = null
            persistence.putString(KEY_CART, null)
            persistence.putString(KEY_WISHLIST, null)
            persistence.putString(KEY_PROMO_INPUT, null)
            persistence.putString(KEY_PROMO_APPLIED, null)
        }
    }

    private fun saveCartToPersistence(items: List<CartItemRecord>) {
        if (persistence is InMemoryGuestPersistence) return
        if (items.isEmpty()) {
            persistence.putString(KEY_CART, null)
            return
        }
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("productId", item.productId)
                    put("productName", item.productName)
                    put("category", item.category)
                    put("selectedSize", item.selectedSize)
                    put("selectedColor", item.selectedColor)
                    put("unitPriceInr", item.unitPriceInr)
                    put("quantity", item.quantity)
                    put("imageUrl", item.imageUrl ?: "")
                    put("fallbackKey", item.fallbackKey)
                    put("qikinkSku", item.qikinkSku)
                }
            )
        }
        persistence.putString(KEY_CART, arr.toString())
    }

    private fun loadCartFromPersistence(): List<CartItemRecord> {
        val raw = persistence.getString(KEY_CART) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                CartItemRecord(
                    id = obj.optString("id"),
                    userId = "guest",
                    productId = obj.optString("productId"),
                    productName = obj.optString("productName"),
                    category = obj.optString("category"),
                    selectedSize = obj.optString("selectedSize", "M"),
                    selectedColor = obj.optString("selectedColor", "Obsidian"),
                    unitPriceInr = obj.optDouble("unitPriceInr", 0.0),
                    quantity = obj.optLong("quantity", 1L).coerceIn(1L, 20L),
                    imageUrl = obj.optString("imageUrl").takeIf { it.isNotBlank() },
                    fallbackKey = obj.optString("fallbackKey", "none"),
                    qikinkSku = obj.optString("qikinkSku")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveWishlistToPersistence(items: List<WishlistItem>) {
        if (persistence is InMemoryGuestPersistence) return
        if (items.isEmpty()) {
            persistence.putString(KEY_WISHLIST, null)
            return
        }
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("productId", item.productId)
                    put("productName", item.productName)
                    put("priceInr", item.priceInr)
                    put("imageUrl", item.imageUrl ?: "")
                    put("fallbackKey", item.fallbackKey)
                }
            )
        }
        persistence.putString(KEY_WISHLIST, arr.toString())
    }

    private fun loadWishlistFromPersistence(): List<WishlistItem> {
        val raw = persistence.getString(KEY_WISHLIST) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                WishlistItem(
                    id = obj.optString("id"),
                    userId = "guest",
                    productId = obj.optString("productId"),
                    productName = obj.optString("productName"),
                    priceInr = obj.optDouble("priceInr", 0.0),
                    imageUrl = obj.optString("imageUrl").takeIf { it.isNotBlank() },
                    fallbackKey = obj.optString("fallbackKey", "none")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
