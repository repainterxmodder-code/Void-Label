package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GuestSessionStore
import com.example.data.VoidLabelRepository
import com.example.fulfillment.QikinkFulfillmentAdapter
import com.example.model.Product
import com.example.model.ProductSortOption
import com.example.model.StoreConfig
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
import java.util.Locale

class GuestStorefrontViewModel(
    private val repository: VoidLabelRepository,
    private val guestStore: GuestSessionStore
) : ViewModel() {

    private companion object {
        const val TAG = "GuestStorefrontVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private val qikinkAdapter = QikinkFulfillmentAdapter()

    private val _filters = MutableStateFlow(ShopFilterState())
    val filters: StateFlow<ShopFilterState> = _filters.asStateFlow()

    private val _promoError = MutableStateFlow<String?>(null)

    private val _uiNotice = MutableStateFlow<String?>(null)
    val uiNotice: StateFlow<String?> = _uiNotice.asStateFlow()

    val checkoutPromoInputState: StateFlow<CheckoutInputState> = combine(
        guestStore.promoInput,
        guestStore.appliedPromoCode,
        _promoError
    ) { input, applied, err ->
        CheckoutInputState(
            promoInput = input,
            appliedPromoCode = applied,
            promoError = err
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CheckoutInputState(
            promoInput = guestStore.promoInput.value,
            appliedPromoCode = guestStore.appliedPromoCode.value
        )
    )

    private val publicCatalogFlow = combine(
        repository.observeStoreConfig(),
        repository.observeCollections(),
        repository.observeProducts()
    ) { config, collections, products ->
        Triple(config, collections, products)
    }

    val storefrontState: StateFlow<UiState<StorefrontSnapshot>> = combine(
        publicCatalogFlow,
        guestStore.cartItems,
        guestStore.wishlistItems
    ) { (config, collections, products), cart, wishlist ->
        StorefrontSnapshot(
            config = config,
            collections = collections,
            products = products,
            userProfile = null,
            savedAddresses = emptyList(),
            cartItems = cart,
            wishlist = wishlist,
            userOrders = emptyList()
        )
    }.toSafeUiState("guest catalog")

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

    // --- GUEST CART & WISHLIST ---

    fun addToCart(product: Product, size: String, color: String, quantity: Long = 1L) {
        if (product.stockCount <= 0L) {
            _uiNotice.value = "${product.name} is currently out of stock."
            return
        }
        val sku = qikinkAdapter.buildVariantSku(product, size, color)
        guestStore.addToCart(product, size, color, quantity, sku)
        _uiNotice.value = "Added ${product.name} ($size · $color) to bag."
    }

    fun updateCartQuantity(cartItemId: String, newQty: Long) {
        guestStore.updateCartQuantity(cartItemId, newQty)
    }

    fun removeCartItem(cartItemId: String) {
        guestStore.removeCartItem(cartItemId)
    }

    fun toggleWishlist(product: Product, currentlyWishlisted: Boolean) {
        guestStore.toggleWishlist(product, currentlyWishlisted)
        _uiNotice.value = if (currentlyWishlisted) {
            "Removed ${product.name} from wishlist."
        } else {
            "Saved ${product.name} to wishlist."
        }
    }

    // --- PROMO & TOTALS ---

    fun updatePromoInput(input: String) {
        _promoError.value = null
        guestStore.setPromoState(input, guestStore.appliedPromoCode.value)
    }

    fun applyPromoCode() {
        val code = guestStore.promoInput.value.trim().uppercase(Locale.US)
        if (code == "VOID10" || code == "UNSEEN10") {
            _promoError.value = null
            guestStore.setPromoState(code, code)
        } else if (code.isEmpty()) {
            _promoError.value = null
            guestStore.setPromoState("", null)
        } else {
            _promoError.value = "Code not recognized — try VOID10"
        }
    }

    fun clearPromoCode() {
        _promoError.value = null
        guestStore.setPromoState("", null)
    }

    fun computeSubtotal(items: List<com.example.model.CartItemRecord>): Double = items.sumOf { it.lineTotalInr }

    fun computeDiscount(subtotal: Double, appliedCode: String?): Double =
        if (appliedCode != null) subtotal * 0.10 else 0.0

    fun computeShipping(subtotal: Double, config: StoreConfig): Double {
        if (subtotal <= 0.0) return 0.0
        return if (subtotal >= config.freeShippingThresholdInr) 0.0 else config.shippingFeeInr
    }

    fun computeTax(taxableAmount: Double, config: StoreConfig): Double =
        (taxableAmount * (config.taxRatePercent / 100.0)).coerceAtLeast(0.0)
}
