package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.authStateFlow
import com.example.auth.performSignOut
import com.example.data.GuestSessionStore
import com.example.data.VoidLabelRepository
import com.example.model.StoreConfig
import com.example.ui.components.VoidStoreTopBar
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AuthRedirectReason
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderDetailScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.VeyloraMonoSm
import com.example.ui.theme.VoidLabelTheme
import com.example.viewmodel.GuestStorefrontViewModel
import com.example.viewmodel.StorefrontSnapshot
import com.example.viewmodel.UiState
import com.example.viewmodel.VoidLabelStoreViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.util.Locale

object VoidRoutes {
    const val HOME = "home"
    const val SHOP = "shop"
    const val COLLECTIONS = "collections"
    const val ABOUT = "about"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val WISHLIST = "wishlist"
    const val ACCOUNT = "account"
    const val MY_ORDERS = "my_orders"
    const val ORDER_DETAIL = "order/{orderId}"

    fun productDetail(productId: String): String = "product/$productId"
    fun orderDetail(orderId: String): String = "order/$orderId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            VoidLabelTheme {
                val context = LocalContext.current
                val guestStore = remember(context) { GuestSessionStore.getInstance(context) }
                val currentUser by Firebase.auth.authStateFlow()
                    .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

                var authPromptReason by rememberSaveable { mutableStateOf<AuthRedirectReason?>(null) }

                val guestCart by guestStore.cartItems.collectAsStateWithLifecycle()
                val guestAppliedPromo by guestStore.appliedPromoCode.collectAsStateWithLifecycle()
                val pendingPostAuthRoute by guestStore.pendingPostAuthRoute.collectAsStateWithLifecycle()

                LaunchedEffect(currentUser?.uid) {
                    if (currentUser != null) {
                        authPromptReason = null
                    }
                }

                val user = currentUser
                if (user == null) {
                    if (authPromptReason != null) {
                        val bagCount = guestCart.sumOf { it.quantity }.toInt()
                        val bagSubtotal = guestCart.sumOf { it.lineTotalInr }
                        val bagDiscount = if (guestAppliedPromo != null) bagSubtotal * 0.10 else 0.0
                        val bagAfterDiscount = (bagSubtotal - bagDiscount).coerceAtLeast(0.0)
                        AuthScreen(
                            reason = authPromptReason!!,
                            preservedBagCount = bagCount,
                            preservedBagTotalInr = if (bagCount > 0) bagAfterDiscount else null,
                            onAuthSuccess = { authPromptReason = null },
                            onContinueAsGuest = {
                                guestStore.setPendingPostAuthRoute(null)
                                authPromptReason = null
                            }
                        )
                    } else {
                        GuestAppShell(
                            guestStore = guestStore,
                            onRequestAuth = { reason, targetRoute ->
                                guestStore.setPendingPostAuthRoute(targetRoute)
                                authPromptReason = reason
                            }
                        )
                    }
                } else {
                    key(user.uid) {
                        AuthenticatedAppShell(
                            user = user,
                            guestStore = guestStore,
                            pendingPostAuthRoute = pendingPostAuthRoute
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuestAppShell(
    guestStore: GuestSessionStore,
    onRequestAuth: (AuthRedirectReason, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val guestViewModel: GuestStorefrontViewModel = viewModel(
        key = "guest_store",
        factory = viewModelFactory {
            initializer {
                val db = FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
                val repository = VoidLabelRepository(db = db, auth = Firebase.auth)
                GuestStorefrontViewModel(
                    repository = repository,
                    guestStore = guestStore
                )
            }
        }
    )

    val storefrontState by guestViewModel.storefrontState.collectAsStateWithLifecycle()
    val filters by guestViewModel.filters.collectAsStateWithLifecycle()
    val checkoutPromoInput by guestViewModel.checkoutPromoInputState.collectAsStateWithLifecycle()
    val uiNotice by guestViewModel.uiNotice.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: VoidRoutes.HOME
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiNotice) {
        val msg = uiNotice
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            guestViewModel.clearNotice()
        }
    }

    fun navigateSingleTop(route: String) {
        scope.launch { drawerState.close() }
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    val snapshot = (storefrontState as? UiState.Success<StorefrontSnapshot>)?.data ?: StorefrontSnapshot()
    val cartCount = snapshot.cartItems.sumOf { it.quantity }.toInt()

    // Public navigation drawer for Guest visitors: free browsing, bag, wishlist, & Sign In trigger; NO Admin button
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                drawerContentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("THE VOID LABEL", style = MaterialTheme.typography.headlineSmall)
                    Text("BUILT FOR THE UNSEEN.", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(8.dp))

                    val items = listOf(
                        "HOME" to VoidRoutes.HOME,
                        "SHOP ALL" to VoidRoutes.SHOP,
                        "COLLECTIONS" to VoidRoutes.COLLECTIONS,
                        "ABOUT & POLICIES" to VoidRoutes.ABOUT,
                        "WISHLIST (${snapshot.wishlist.size})" to VoidRoutes.WISHLIST,
                        "SHOPPING BAG ($cartCount)" to VoidRoutes.CART
                    )
                    items.forEach { (label, route) ->
                        NavigationDrawerItem(
                            label = { Text(label, style = VeyloraMonoSm) },
                            selected = currentRoute == route,
                            onClick = { navigateSingleTop(route) }
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 8.dp))
                    NavigationDrawerItem(
                        label = { Text("MY ORDERS (SIGN IN)", style = VeyloraMonoSm) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onRequestAuth(AuthRedirectReason.ORDERS, VoidRoutes.MY_ORDERS)
                        }
                    )
                    NavigationDrawerItem(
                        label = { Text("SIGN IN / CREATE ACCOUNT", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.primary) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onRequestAuth(AuthRedirectReason.ACCOUNT, VoidRoutes.ACCOUNT)
                        }
                    )
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 840.dp
            val showBack = currentRoute == VoidRoutes.PRODUCT_DETAIL

            Scaffold(
                containerColor = MaterialTheme.colorScheme.surface,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    VoidStoreTopBar(
                        announcementText = snapshot.config.announcementText,
                        announcementActive = snapshot.config.announcementActive,
                        cartCount = cartCount,
                        isWide = isWide,
                        showBack = showBack,
                        onBackClick = { navController.popBackStack() },
                        onNavigateHome = { navigateSingleTop(VoidRoutes.HOME) },
                        onNavigateShop = {
                            guestViewModel.selectCategoryFilter("ALL")
                            navigateSingleTop(VoidRoutes.SHOP)
                        },
                        onNavigateCollections = { navigateSingleTop(VoidRoutes.COLLECTIONS) },
                        onNavigateAbout = { navigateSingleTop(VoidRoutes.ABOUT) },
                        onNavigateSearch = {
                            guestViewModel.selectCategoryFilter("ALL")
                            navigateSingleTop(VoidRoutes.SHOP)
                        },
                        onNavigateWishlist = { navigateSingleTop(VoidRoutes.WISHLIST) },
                        onNavigateCart = { navigateSingleTop(VoidRoutes.CART) },
                        onNavigateAccount = {
                            onRequestAuth(AuthRedirectReason.ACCOUNT, VoidRoutes.ACCOUNT)
                        },
                        onOpenMobileMenu = { scope.launch { drawerState.open() } }
                    )
                }
            ) { innerPadding ->
                when (val state = storefrontState) {
                    UiState.Loading -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Text("LOADING THE VOID LABEL...", style = VeyloraMonoSm)
                            }
                        }
                    }

                    is UiState.Error -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(24.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(24.dp)) {
                                    Text("STOREFRONT CONNECTION ERROR", style = MaterialTheme.typography.headlineSmall)
                                    Text(state.message, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    is UiState.Success -> {
                        val data = state.data
                        val subtotal = guestViewModel.computeSubtotal(data.cartItems)
                        val discount = guestViewModel.computeDiscount(subtotal, checkoutPromoInput.appliedPromoCode)
                        val afterDiscount = (subtotal - discount).coerceAtLeast(0.0)
                        val shipping = guestViewModel.computeShipping(afterDiscount, data.config)
                        val tax = guestViewModel.computeTax(afterDiscount, data.config)
                        val total = afterDiscount + shipping + tax

                        NavHost(
                            navController = navController,
                            startDestination = VoidRoutes.HOME,
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable(VoidRoutes.HOME) {
                                HomeScreen(
                                    snapshot = data,
                                    onShopNow = {
                                        guestViewModel.selectCategoryFilter("ALL")
                                        navigateSingleTop(VoidRoutes.SHOP)
                                    },
                                    onExploreCollections = { navigateSingleTop(VoidRoutes.COLLECTIONS) },
                                    onOpenCollection = { colName ->
                                        guestViewModel.selectCategoryFilter(colName)
                                        navigateSingleTop(VoidRoutes.SHOP)
                                    },
                                    onOpenProductDetail = { prodId ->
                                        navigateSingleTop(VoidRoutes.productDetail(prodId))
                                    },
                                    onAddToCart = { prod, size, color ->
                                        guestViewModel.addToCart(prod, size, color, 1L)
                                    },
                                    onToggleWishlist = guestViewModel::toggleWishlist,
                                    onSubscribeNewsletter = {
                                        guestViewModel.showNotice("Sign in via Checkout or Account to activate email dispatches.")
                                    },
                                    onOpenOrderTracking = {
                                        onRequestAuth(AuthRedirectReason.ORDERS, VoidRoutes.MY_ORDERS)
                                    }
                                )
                            }

                            composable(VoidRoutes.SHOP) {
                                val filtered = remember(data.products, filters) {
                                    guestViewModel.filterAndSortProducts(data.products, filters)
                                }
                                ShopScreen(
                                    snapshot = data,
                                    filters = filters,
                                    filteredProducts = filtered,
                                    onSearchChange = guestViewModel::updateSearchQuery,
                                    onSelectCategory = guestViewModel::selectCategoryFilter,
                                    onSelectSize = guestViewModel::selectSizeFilter,
                                    onSelectColor = guestViewModel::selectColorFilter,
                                    onMaxPriceChange = guestViewModel::updateMaxPrice,
                                    onSelectSort = guestViewModel::selectSortOption,
                                    onResetFilters = guestViewModel::resetFilters,
                                    onOpenProductDetail = { prodId ->
                                        navigateSingleTop(VoidRoutes.productDetail(prodId))
                                    },
                                    onAddToCart = { prod, size, color ->
                                        guestViewModel.addToCart(prod, size, color, 1L)
                                    },
                                    onToggleWishlist = guestViewModel::toggleWishlist
                                )
                            }

                            composable(VoidRoutes.COLLECTIONS) {
                                CollectionsDirectoryScreen(
                                    snapshot = data,
                                    onOpenCollection = { name ->
                                        guestViewModel.selectCategoryFilter(name)
                                        navigateSingleTop(VoidRoutes.SHOP)
                                    }
                                )
                            }

                            composable(VoidRoutes.ABOUT) {
                                AboutBrandScreen(config = data.config)
                            }

                            composable(
                                route = VoidRoutes.PRODUCT_DETAIL,
                                arguments = listOf(navArgument("productId") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val productId = backStackEntry.arguments?.getString("productId")
                                val product = productId?.let { id -> data.products.find { it.id == id } }
                                    ?: data.products.firstOrNull()

                                if (product != null) {
                                    val wishlisted = data.wishlist.any { it.productId == product.id }
                                    ProductDetailScreen(
                                        product = product,
                                        isWishlisted = wishlisted,
                                        onAddToCart = { size, color, qty ->
                                            guestViewModel.addToCart(product, size, color, qty)
                                        },
                                        onBuyNow = { size, color, qty ->
                                            guestViewModel.addToCart(product, size, color, qty)
                                            onRequestAuth(AuthRedirectReason.CHECKOUT, VoidRoutes.CHECKOUT)
                                        },
                                        onToggleWishlist = { guestViewModel.toggleWishlist(product, wishlisted) }
                                    )
                                } else {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                        Text("PRODUCT NOT FOUND", style = MaterialTheme.typography.headlineSmall)
                                    }
                                }
                            }

                            composable(VoidRoutes.CART) {
                                CartScreen(
                                    snapshot = data,
                                    checkoutInput = checkoutPromoInput,
                                    subtotalInr = subtotal,
                                    discountInr = discount,
                                    shippingInr = shipping,
                                    taxInr = tax,
                                    totalInr = total,
                                    isGuest = true,
                                    onOpenProductDetail = { prodId ->
                                        navigateSingleTop(VoidRoutes.productDetail(prodId))
                                    },
                                    onUpdateQuantity = guestViewModel::updateCartQuantity,
                                    onRemoveItem = guestViewModel::removeCartItem,
                                    onPromoInputChange = guestViewModel::updatePromoInput,
                                    onApplyPromo = guestViewModel::applyPromoCode,
                                    onClearPromo = guestViewModel::clearPromoCode,
                                    onContinueShopping = { navigateSingleTop(VoidRoutes.SHOP) },
                                    onProceedToCheckout = {
                                        onRequestAuth(AuthRedirectReason.CHECKOUT, VoidRoutes.CHECKOUT)
                                    }
                                )
                            }

                            composable(VoidRoutes.WISHLIST) {
                                WishlistScreen(
                                    snapshot = data,
                                    onOpenProductDetail = { prodId ->
                                        navigateSingleTop(VoidRoutes.productDetail(prodId))
                                    },
                                    onAddToCart = { prod, size, color ->
                                        guestViewModel.addToCart(prod, size, color, 1L)
                                    },
                                    onRemoveWishlist = { prod ->
                                        guestViewModel.toggleWishlist(prod, currentlyWishlisted = true)
                                    },
                                    onExploreShop = { navigateSingleTop(VoidRoutes.SHOP) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    user: FirebaseUser,
    guestStore: GuestSessionStore,
    pendingPostAuthRoute: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: VoidLabelStoreViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val db = FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
                val repository = VoidLabelRepository(db = db, auth = Firebase.auth)
                VoidLabelStoreViewModel(
                    repository = repository,
                    currentUserId = user.uid,
                    initialDisplayName = user.displayName.orEmpty(),
                    initialEmail = user.email.orEmpty(),
                    guestSessionStore = guestStore
                )
            }
        }
    )

    val storefrontState by viewModel.storefrontState.collectAsStateWithLifecycle()
    val isGuestSyncComplete by viewModel.isGuestSyncComplete.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val checkoutInput by viewModel.checkoutInput.collectAsStateWithLifecycle()
    val uiNotice by viewModel.uiNotice.collectAsStateWithLifecycle()
    val lastCreatedOrderId by viewModel.lastCreatedOrderId.collectAsStateWithLifecycle()
    val isSubmittingOrder by viewModel.isSubmittingOrder.collectAsStateWithLifecycle()

    val onSignOutAction = {
        guestStore.setPendingPostAuthRoute(null)
        performSignOut(
            credentialManager = credentialManager,
            scope = scope
        )
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: VoidRoutes.HOME
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    var lastHandledOrderId by remember(user.uid) { mutableStateOf<String?>(null) }

    LaunchedEffect(uiNotice) {
        val msg = uiNotice
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearNotice()
        }
    }

    LaunchedEffect(lastCreatedOrderId) {
        val created = lastCreatedOrderId
        if (!created.isNullOrBlank() && created != lastHandledOrderId) {
            lastHandledOrderId = created
            navController.navigate(VoidRoutes.orderDetail(created)) {
                popUpTo(VoidRoutes.HOME) { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    val isStorefrontReady = isGuestSyncComplete && storefrontState is UiState.Success<*>
    LaunchedEffect(isStorefrontReady, pendingPostAuthRoute) {
        if (isStorefrontReady && !pendingPostAuthRoute.isNullOrBlank()) {
            val target = guestStore.consumePendingPostAuthRoute()
            if (target == VoidRoutes.CHECKOUT) {
                navController.navigate(VoidRoutes.CART) {
                    launchSingleTop = true
                }
                navController.navigate(VoidRoutes.CHECKOUT) {
                    launchSingleTop = true
                }
            } else if (!target.isNullOrBlank()) {
                navController.navigate(target) {
                    launchSingleTop = true
                }
            }
        }
    }

    fun navigateSingleTop(route: String) {
        scope.launch { drawerState.close() }
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    val snapshot = (storefrontState as? UiState.Success<StorefrontSnapshot>)?.data ?: StorefrontSnapshot()
    val cartCount = snapshot.cartItems.sumOf { it.quantity }.toInt()

    // Public navigation drawer contains NO Admin button per security spec
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                drawerContentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("THE VOID LABEL", style = MaterialTheme.typography.headlineSmall)
                    Text("BUILT FOR THE UNSEEN.", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(8.dp))

                    val items = listOf(
                        "HOME" to VoidRoutes.HOME,
                        "SHOP ALL" to VoidRoutes.SHOP,
                        "COLLECTIONS" to VoidRoutes.COLLECTIONS,
                        "ABOUT & POLICIES" to VoidRoutes.ABOUT,
                        "WISHLIST (${snapshot.wishlist.size})" to VoidRoutes.WISHLIST,
                        "SHOPPING BAG ($cartCount)" to VoidRoutes.CART,
                        "MY ACCOUNT" to VoidRoutes.ACCOUNT,
                        "MY ORDERS (${snapshot.userOrders.size})" to VoidRoutes.MY_ORDERS
                    )
                    items.forEach { (label, route) ->
                        NavigationDrawerItem(
                            label = { Text(label, style = VeyloraMonoSm) },
                            selected = currentRoute == route,
                            onClick = { navigateSingleTop(route) }
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 8.dp))
                    NavigationDrawerItem(
                        label = { Text("SIGN OUT", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.error) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onSignOutAction()
                        }
                    )
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 840.dp
            val showBack = currentRoute == VoidRoutes.PRODUCT_DETAIL ||
                currentRoute == VoidRoutes.ORDER_DETAIL ||
                currentRoute == VoidRoutes.CHECKOUT

            Scaffold(
                containerColor = MaterialTheme.colorScheme.surface,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    VoidStoreTopBar(
                        announcementText = snapshot.config.announcementText,
                        announcementActive = snapshot.config.announcementActive,
                        cartCount = cartCount,
                        isWide = isWide,
                        showBack = showBack,
                        onBackClick = { navController.popBackStack() },
                        onNavigateHome = { navigateSingleTop(VoidRoutes.HOME) },
                        onNavigateShop = {
                            viewModel.selectCategoryFilter("ALL")
                            navigateSingleTop(VoidRoutes.SHOP)
                        },
                        onNavigateCollections = { navigateSingleTop(VoidRoutes.COLLECTIONS) },
                        onNavigateAbout = { navigateSingleTop(VoidRoutes.ABOUT) },
                        onNavigateSearch = {
                            viewModel.selectCategoryFilter("ALL")
                            navigateSingleTop(VoidRoutes.SHOP)
                        },
                        onNavigateWishlist = { navigateSingleTop(VoidRoutes.WISHLIST) },
                        onNavigateCart = { navigateSingleTop(VoidRoutes.CART) },
                        onNavigateAccount = { navigateSingleTop(VoidRoutes.ACCOUNT) },
                        onOpenMobileMenu = { scope.launch { drawerState.open() } }
                    )
                }
            ) { innerPadding ->
                if (!isGuestSyncComplete || storefrontState is UiState.Loading) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (!isGuestSyncComplete) "SYNCING YOUR BAG TO ACCOUNT..." else "LOADING THE VOID LABEL...",
                                style = VeyloraMonoSm
                            )
                        }
                    }
                } else {
                    when (val state = storefrontState) {
                        UiState.Loading -> Unit

                        is UiState.Error -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .padding(24.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(24.dp)) {
                                        Text("STOREFRONT CONNECTION ERROR", style = MaterialTheme.typography.headlineSmall)
                                        Text(state.message, style = MaterialTheme.typography.bodyMedium)
                                        OutlinedButton(onClick = onSignOutAction, shape = MaterialTheme.shapes.extraSmall) {
                                            Text("SIGN OUT", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }

                        is UiState.Success -> {
                            val data = state.data
                            val subtotal = viewModel.computeSubtotal(data.cartItems)
                            val discount = viewModel.computeDiscount(subtotal, checkoutInput.appliedPromoCode)
                            val afterDiscount = (subtotal - discount).coerceAtLeast(0.0)
                            val shipping = viewModel.computeShipping(afterDiscount, data.config)
                            val tax = viewModel.computeTax(afterDiscount, data.config)
                            val total = afterDiscount + shipping + tax

                            NavHost(
                                navController = navController,
                                startDestination = VoidRoutes.HOME,
                                modifier = Modifier.padding(innerPadding)
                            ) {
                                composable(VoidRoutes.HOME) {
                                    HomeScreen(
                                        snapshot = data,
                                        onShopNow = {
                                            viewModel.selectCategoryFilter("ALL")
                                            navigateSingleTop(VoidRoutes.SHOP)
                                        },
                                        onExploreCollections = { navigateSingleTop(VoidRoutes.COLLECTIONS) },
                                        onOpenCollection = { colName ->
                                            viewModel.selectCategoryFilter(colName)
                                            navigateSingleTop(VoidRoutes.SHOP)
                                        },
                                        onOpenProductDetail = { prodId ->
                                            navigateSingleTop(VoidRoutes.productDetail(prodId))
                                        },
                                        onAddToCart = { prod, size, color ->
                                            viewModel.addToCart(prod, size, color, 1L)
                                        },
                                        onToggleWishlist = viewModel::toggleWishlist,
                                        onSubscribeNewsletter = viewModel::subscribeNewsletter,
                                        onOpenOrderTracking = { navigateSingleTop(VoidRoutes.MY_ORDERS) }
                                    )
                                }

                                composable(VoidRoutes.SHOP) {
                                    val filtered = remember(data.products, filters) {
                                        viewModel.filterAndSortProducts(data.products, filters)
                                    }
                                    ShopScreen(
                                        snapshot = data,
                                        filters = filters,
                                        filteredProducts = filtered,
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onSelectCategory = viewModel::selectCategoryFilter,
                                        onSelectSize = viewModel::selectSizeFilter,
                                        onSelectColor = viewModel::selectColorFilter,
                                        onMaxPriceChange = viewModel::updateMaxPrice,
                                        onSelectSort = viewModel::selectSortOption,
                                        onResetFilters = viewModel::resetFilters,
                                        onOpenProductDetail = { prodId ->
                                            navigateSingleTop(VoidRoutes.productDetail(prodId))
                                        },
                                        onAddToCart = { prod, size, color ->
                                            viewModel.addToCart(prod, size, color, 1L)
                                        },
                                        onToggleWishlist = viewModel::toggleWishlist
                                    )
                                }

                                composable(VoidRoutes.COLLECTIONS) {
                                    CollectionsDirectoryScreen(
                                        snapshot = data,
                                        onOpenCollection = { name ->
                                            viewModel.selectCategoryFilter(name)
                                            navigateSingleTop(VoidRoutes.SHOP)
                                        }
                                    )
                                }

                                composable(VoidRoutes.ABOUT) {
                                    AboutBrandScreen(config = data.config)
                                }

                                composable(
                                    route = VoidRoutes.PRODUCT_DETAIL,
                                    arguments = listOf(navArgument("productId") { type = NavType.StringType })
                                ) { backStackEntry ->
                                    val productId = backStackEntry.arguments?.getString("productId")
                                    val product = productId?.let { id -> data.products.find { it.id == id } }
                                        ?: data.products.firstOrNull()

                                    if (product != null) {
                                        val wishlisted = data.wishlist.any { it.productId == product.id }
                                        ProductDetailScreen(
                                            product = product,
                                            isWishlisted = wishlisted,
                                            onAddToCart = { size, color, qty ->
                                                viewModel.addToCart(product, size, color, qty)
                                            },
                                            onBuyNow = { size, color, qty ->
                                                viewModel.addToCart(product, size, color, qty)
                                                navigateSingleTop(VoidRoutes.CHECKOUT)
                                            },
                                            onToggleWishlist = { viewModel.toggleWishlist(product, wishlisted) }
                                        )
                                    } else {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                            Text("PRODUCT NOT FOUND", style = MaterialTheme.typography.headlineSmall)
                                        }
                                    }
                                }

                                composable(VoidRoutes.CART) {
                                    CartScreen(
                                        snapshot = data,
                                        checkoutInput = checkoutInput,
                                        subtotalInr = subtotal,
                                        discountInr = discount,
                                        shippingInr = shipping,
                                        taxInr = tax,
                                        totalInr = total,
                                        isGuest = false,
                                        onOpenProductDetail = { prodId ->
                                            navigateSingleTop(VoidRoutes.productDetail(prodId))
                                        },
                                        onUpdateQuantity = viewModel::updateCartQuantity,
                                        onRemoveItem = viewModel::removeCartItem,
                                        onPromoInputChange = { txt ->
                                            viewModel.updateCheckoutForm { it.copy(promoInput = txt, promoError = null) }
                                        },
                                        onApplyPromo = viewModel::applyPromoCode,
                                        onClearPromo = viewModel::clearPromoCode,
                                        onContinueShopping = { navigateSingleTop(VoidRoutes.SHOP) },
                                        onProceedToCheckout = { navigateSingleTop(VoidRoutes.CHECKOUT) }
                                    )
                                }

                                composable(VoidRoutes.CHECKOUT) {
                                    CheckoutScreen(
                                        snapshot = data,
                                        checkoutInput = checkoutInput,
                                        paymentGateway = viewModel.paymentGateway,
                                        subtotalInr = subtotal,
                                        discountInr = discount,
                                        shippingInr = shipping,
                                        taxInr = tax,
                                        totalInr = total,
                                        isSubmitting = isSubmittingOrder,
                                        onPrefillAddress = viewModel::prefillFromAddress,
                                        onUpdateForm = viewModel::updateCheckoutForm,
                                        onPlaceOrder = { viewModel.placeOrder(data) }
                                    )
                                }

                                composable(VoidRoutes.WISHLIST) {
                                    WishlistScreen(
                                        snapshot = data,
                                        onOpenProductDetail = { prodId ->
                                            navigateSingleTop(VoidRoutes.productDetail(prodId))
                                        },
                                        onAddToCart = { prod, size, color ->
                                            viewModel.addToCart(prod, size, color, 1L)
                                        },
                                        onRemoveWishlist = { prod ->
                                            viewModel.toggleWishlist(prod, currentlyWishlisted = true)
                                        },
                                        onExploreShop = { navigateSingleTop(VoidRoutes.SHOP) }
                                    )
                                }

                                composable(VoidRoutes.ACCOUNT) {
                                    AccountScreen(
                                        snapshot = data,
                                        initialFocusOrders = false,
                                        onUpdateProfile = viewModel::updateProfile,
                                        onSaveAddress = viewModel::saveAddress,
                                        onDeleteAddress = viewModel::deleteAddress,
                                        onOpenOrderDetail = { orderId ->
                                            navigateSingleTop(VoidRoutes.orderDetail(orderId))
                                        },
                                        onSignOut = onSignOutAction
                                    )
                                }

                                composable(VoidRoutes.MY_ORDERS) {
                                    AccountScreen(
                                        snapshot = data,
                                        initialFocusOrders = true,
                                        onUpdateProfile = viewModel::updateProfile,
                                        onSaveAddress = viewModel::saveAddress,
                                        onDeleteAddress = viewModel::deleteAddress,
                                        onOpenOrderDetail = { orderId ->
                                            navigateSingleTop(VoidRoutes.orderDetail(orderId))
                                        },
                                        onSignOut = onSignOutAction
                                    )
                                }

                                composable(
                                    route = VoidRoutes.ORDER_DETAIL,
                                    arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                                ) { backStackEntry ->
                                    val orderId = backStackEntry.arguments?.getString("orderId")
                                    val order = orderId?.let { id -> data.userOrders.find { it.id == id } }
                                    if (order != null) {
                                        OrderDetailScreen(
                                            order = order,
                                            catalogProducts = data.products,
                                            onCancelPendingOrder = viewModel::cancelPendingOrder
                                        )
                                    } else {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                            Text("ORDER NOT FOUND OR RESTRICTED", style = MaterialTheme.typography.headlineSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionsDirectoryScreen(
    snapshot: StorefrontSnapshot,
    onOpenCollection: (String) -> Unit
) {
    val activeCols = snapshot.collections.filter { it.active }.sortedBy { it.displayOrder }
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(max = 1280.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Text("SILHOUETTE INDEX", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("COLLECTIONS", style = MaterialTheme.typography.headlineLarge)

            activeCols.forEach { col ->
                val count = snapshot.products.count { it.active && it.category.equals(col.name, ignoreCase = true) }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenCollection(col.name) }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(20.dp)) {
                        Text(col.name.uppercase(Locale.US), style = MaterialTheme.typography.headlineSmall)
                        if (col.description.isNotBlank()) {
                            Text(col.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        val unit = if (count == 1) "PIECE" else "PIECES"
                        Text("$count AVAILABLE $unit · EXPLORE →", style = VeyloraMonoSm)
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutBrandScreen(config: StoreConfig) {
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .widthIn(max = 960.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Text("THE VOID LABEL · INDIA", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("BUILT FOR THE UNSEEN.", style = MaterialTheme.typography.displaySmall)
            Surface(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(24.dp)) {
                    Text(config.storyHeadline.uppercase(Locale.US), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onPrimary)
                    Text(config.storyBody, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f))
                }
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(20.dp)) {
                    Text("STUDIO & POLICY DISCLOSURES", style = MaterialTheme.typography.titleMedium)
                    val shippingLine = if (config.shippingFeeInr <= 0.0) {
                        "Complimentary free pan-India shipping on all orders"
                    } else {
                        "Complimentary shipping above ₹${config.freeShippingThresholdInr.toInt()} INR; flat ₹${config.shippingFeeInr.toInt()} otherwise"
                    }
                    Text(
                        text = "Support contact: ${config.supportEmailPlaceholder}\n" +
                            "Shipping & GST: $shippingLine; ${config.taxRatePercent.toInt()}% GST.\n" +
                            "Payments & Fulfilment: UPI/Card checkout & Qikink POD auto-sync require live merchant credentials configured by store administration.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
