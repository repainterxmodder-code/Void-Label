package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Product
import com.example.model.ProductCatalogResolver
import com.example.model.StoreCollection
import com.example.ui.components.EditorialProductCard
import com.example.ui.components.InfoPolicyBottomSheet
import com.example.ui.components.QuickViewBottomSheet
import com.example.ui.components.VoidTextField
import com.example.ui.theme.VeyloraMonoSm
import com.example.viewmodel.StorefrontSnapshot
import java.util.Locale

@Composable
fun HomeScreen(
    snapshot: StorefrontSnapshot,
    onShopNow: () -> Unit,
    onExploreCollections: () -> Unit,
    onOpenCollection: (String) -> Unit,
    onOpenProductDetail: (String) -> Unit,
    onAddToCart: (Product, String, String) -> Unit,
    onToggleWishlist: (Product, Boolean) -> Unit,
    onSubscribeNewsletter: (String) -> Unit,
    onOpenOrderTracking: () -> Unit,
    modifier: Modifier = Modifier
) {
    var quickViewProduct by remember { mutableStateOf<Product?>(null) }
    var newsletterEmail by remember { mutableStateOf(snapshot.userProfile?.email ?: "") }
    var activePolicySheet by remember { mutableStateOf<Pair<String, String>?>(null) }

    val wishlistedIds = remember(snapshot.wishlist) {
        snapshot.wishlist.map { it.productId }.toSet()
    }
    val activeProducts = remember(snapshot.products) {
        snapshot.products.filter { it.active }
    }
    val newArrivals = remember(activeProducts) {
        activeProducts.filter { it.newArrival }
    }
    val bestSellers = remember(activeProducts) {
        activeProducts
            .sortedWith(compareByDescending<Product> { it.popularityScore }.thenByDescending { it.featured })
            .take(4)
    }
    val activeCollections = remember(snapshot.collections) {
        snapshot.collections.filter { it.active }.sortedBy { it.displayOrder }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val isCompact = maxWidth < 480.dp
        val isWide = maxWidth >= 760.dp
        val gridCols = if (maxWidth >= 960.dp) 4 else if (maxWidth >= 560.dp) 2 else 1

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // C. Hero Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isWide) 520.dp else 460.dp)
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_void_hero_campaign_1796744163472),
                    contentDescription = "THE VOID LABEL AW26 campaign",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Black.copy(alpha = 0.78f)
                                )
                            )
                        )
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .widthIn(max = 1280.dp)
                        .fillMaxWidth()
                        .padding(horizontal = if (isWide) 48.dp else 20.dp, vertical = 32.dp)
                ) {
                    Text(
                        text = "THE VOID LABEL · INDIA",
                        style = VeyloraMonoSm,
                        color = Color(0xFFF5F0E6)
                    )
                    Text(
                        text = snapshot.config.heroHeadline.uppercase(Locale.US),
                        style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFF5F0E6)
                    )
                    Text(
                        text = snapshot.config.heroSubheadline,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFE3DCD0)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Button(
                            onClick = onShopNow,
                            shape = MaterialTheme.shapes.extraSmall,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF5F0E6),
                                contentColor = Color(0xFF111111)
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                            modifier = Modifier.testTag("hero_shop_now")
                        ) {
                            Text("SHOP NOW", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onExploreCollections,
                            shape = MaterialTheme.shapes.extraSmall,
                            border = BorderStroke(1.dp, Color(0xFFF5F0E6)),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                            modifier = Modifier.testTag("hero_explore_collection")
                        ) {
                            Text(
                                text = "EXPLORE COLLECTION",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFF5F0E6)
                            )
                        }
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(48.dp),
                modifier = Modifier
                    .widthIn(max = 1360.dp)
                    .fillMaxWidth()
                    .padding(horizontal = if (isWide) 40.dp else 20.dp, vertical = 36.dp)
            ) {
                // D. Featured Collections
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SectionHeading(
                        eyebrow = "01 · SILHOUETTES",
                        title = "FEATURED COLLECTIONS"
                    )
                    val collectionList = if (activeCollections.isNotEmpty()) {
                        activeCollections
                    } else {
                        listOf(
                            "Graphic T-shirts", "Oversized T-shirts", "Basic T-shirts",
                            "Hoodies", "Sweatshirts", "Pants & Joggers", "Sweaters", "Jackets"
                        ).mapIndexed { i, name -> StoreCollection(id = name, name = name, slug = name, displayOrder = i.toLong()) }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(collectionList, key = { it.name }) { col ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .width(200.dp)
                                    .clickable { onOpenCollection(col.name) }
                                    .testTag("collection_tile_${col.slug}")
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = col.name.uppercase(Locale.US),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (col.description.isNotBlank()) {
                                        Text(
                                            text = col.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2
                                        )
                                    }
                                    Text(
                                        text = "EXPLORE →",
                                        style = VeyloraMonoSm,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // E. New Arrivals
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SectionHeading(
                            eyebrow = "02 · JUST LANDED",
                            title = "NEW ARRIVALS"
                        )
                        Text(
                            text = "VIEW ALL",
                            style = VeyloraMonoSm.copy(textDecoration = TextDecoration.Underline),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onShopNow)
                                .padding(vertical = 8.dp)
                        )
                    }

                    if (newArrivals.isEmpty()) {
                        EmptyDatabaseNotice(
                            message = "New collection pieces will appear here once published by the studio."
                        )
                    } else {
                        ProductRowsGrid(
                            products = newArrivals,
                            columns = gridCols,
                            wishlistedIds = wishlistedIds,
                            onOpenDetail = onOpenProductDetail,
                            onQuickView = { quickViewProduct = it },
                            onToggleWishlist = onToggleWishlist,
                            onAddToCart = onAddToCart
                        )
                    }
                }

                // F. Best Sellers (sorted by live catalog popularity without fabricated stats or reviews)
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SectionHeading(
                            eyebrow = "03 · MOST SOUGHT PIECES",
                            title = "BEST SELLERS"
                        )
                        Text(
                            text = "SHOP ALL",
                            style = VeyloraMonoSm.copy(textDecoration = TextDecoration.Underline),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onShopNow)
                                .padding(vertical = 8.dp)
                        )
                    }
                    if (bestSellers.isEmpty()) {
                        EmptyDatabaseNotice("Best sellers are ranked directly from the live product catalog.")
                    } else {
                        ProductRowsGrid(
                            products = bestSellers,
                            columns = gridCols,
                            wishlistedIds = wishlistedIds,
                            onOpenDetail = onOpenProductDetail,
                            onQuickView = { quickViewProduct = it },
                            onToggleWishlist = onToggleWishlist,
                            onAddToCart = onAddToCart
                        )
                    }
                }

                // G. Brand Story
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(if (isWide) 40.dp else 24.dp)
                    ) {
                        Text(
                            text = "04 · BRAND MANIFESTO · BUILT FOR THE UNSEEN.",
                            style = VeyloraMonoSm,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                        )
                        Text(
                            text = snapshot.config.storyHeadline.uppercase(Locale.US),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = snapshot.config.storyBody,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                    }
                }

                // H. Newsletter Subscription
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text("05 · PRIVATE DISPATCH", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("JOIN THE ARCHIVE LIST", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = "Receive early access to seasonal Indian drops and restock alerts.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isCompact) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                VoidTextField(
                                    label = "EMAIL ADDRESS",
                                    value = newsletterEmail,
                                    onValueChange = { newsletterEmail = it },
                                    placeholder = "you@domain.com",
                                    keyboardType = KeyboardType.Email,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "newsletter_email_input"
                                )
                                Button(
                                    onClick = { onSubscribeNewsletter(newsletterEmail) },
                                    shape = MaterialTheme.shapes.extraSmall,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("newsletter_subscribe_button")
                                ) {
                                    Text("SUBSCRIBE", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Bottom,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                VoidTextField(
                                    label = "EMAIL ADDRESS",
                                    value = newsletterEmail,
                                    onValueChange = { newsletterEmail = it },
                                    placeholder = "you@domain.com",
                                    keyboardType = KeyboardType.Email,
                                    modifier = Modifier.weight(1f),
                                    testTag = "newsletter_email_input"
                                )
                                Button(
                                    onClick = { onSubscribeNewsletter(newsletterEmail) },
                                    shape = MaterialTheme.shapes.extraSmall,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("newsletter_subscribe_button")
                                ) {
                                    Text("SUBSCRIBE", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                // I. Complete Footer
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                StoreFooter(
                    supportPlaceholder = snapshot.config.supportEmailPlaceholder,
                    isCompact = isCompact,
                    onOpenPolicy = { title, body -> activePolicySheet = title to body },
                    onOpenOrderTracking = onOpenOrderTracking
                )
            }
        }
    }

    quickViewProduct?.let { product ->
        QuickViewBottomSheet(
            product = product,
            onDismiss = { quickViewProduct = null },
            onAddToCart = { size, color -> onAddToCart(product, size, color) },
            onViewFullDetails = { onOpenProductDetail(product.id) }
        )
    }

    activePolicySheet?.let { (title, body) ->
        InfoPolicyBottomSheet(
            title = title,
            body = body,
            onDismiss = { activePolicySheet = null }
        )
    }
}

@Composable
private fun SectionHeading(eyebrow: String, title: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(eyebrow, style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun EmptyDatabaseNotice(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(20.dp)
        )
    }
}

@Composable
private fun ProductRowsGrid(
    products: List<Product>,
    columns: Int,
    wishlistedIds: Set<String>,
    onOpenDetail: (String) -> Unit,
    onQuickView: (Product) -> Unit,
    onToggleWishlist: (Product, Boolean) -> Unit,
    onAddToCart: (Product, String, String) -> Unit
) {
    val rows = products.chunked(columns)
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        rows.forEach { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowItems.forEach { product ->
                    Box(modifier = Modifier.weight(1f)) {
                        EditorialProductCard(
                            product = product,
                            isWishlisted = wishlistedIds.contains(product.id),
                            onOpenDetail = { onOpenDetail(product.id) },
                            onQuickView = { onQuickView(product) },
                            onToggleWishlist = { onToggleWishlist(product, wishlistedIds.contains(product.id)) },
                            onAddToCart = {
                                onAddToCart(
                                    product,
                                    product.sizes.firstOrNull() ?: "M",
                                    ProductCatalogResolver.orderedColorsForProduct(product).firstOrNull() ?: "Obsidian"
                                )
                            }
                        )
                    }
                }
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StoreFooter(
    supportPlaceholder: String,
    isCompact: Boolean,
    onOpenPolicy: (String, String) -> Unit,
    onOpenOrderTracking: () -> Unit
) {
    val policyLinks = listOf(
        "About Us" to "THE VOID LABEL is an Indian contemporary streetwear label. Tagline: BUILT FOR THE UNSEEN. [Owner placeholder: add registered studio address & story details].",
        "Contact" to "Customer Concierge: $supportPlaceholder\n[Owner placeholder: add verified support phone number, hours, and Mumbai/Bengaluru studio address].",
        "FAQ" to "[Owner placeholder: Add sizing, fabric care, domestic shipping, and payment verification FAQs here.]",
        "Shipping Policy" to "[Owner placeholder: Specify dispatch timelines, courier partners, and serviceable Indian PIN codes. Do not publish unverified delivery guarantees.]",
        "Returns & Refunds" to "[Owner placeholder: Add return window, condition requirements, and refund processing timelines.]",
        "Cancellation Policy" to "Orders awaiting payment verification may be cancelled from Order Tracking before fulfilment submission. [Owner placeholder: add post-dispatch cancellation terms.]",
        "Privacy Policy" to "[Owner placeholder: Insert DPDP Act / Indian data privacy disclosures and data-retention notice.]",
        "Terms & Conditions" to "[Owner placeholder: Insert governing law, pricing, and usage terms for THE VOID LABEL.]",
        "Size Guide" to "Category-specific sizing (Qikink Official Garment Specs ±0.5\" tolerance):\n\n" +
            "• Basic T-shirts (Regular Fit): S 38\"/26\" · M 40\"/26.5\" · L 42\"/27\" · XL 44\"/27.5\" (Chest/Length)\n" +
            "• Oversized & Graphic T-shirts (Oversized / Relaxed Fit): S 42\"/28\" · M 44\"/29\" · L 46\"/30\" · XL 48\"/31\"\n" +
            "• Hoodies (Oversized Fit): S 40\"/27\" · M 42\"/28\" · L 44\"/29\" · XL 46\"/30\"\n" +
            "• Sweatshirts (Relaxed Fit): S 40\"/26\" · M 42\"/27\" · L 44\"/28\" · XL 46\"/29\"\n" +
            "• Pants & Joggers: S Waist 30\"/38\" · M Waist 32\"/38\" · L Waist 34\"/40\" · XL Waist 36\"/41\"\n" +
            "• Jackets & Sweaters: Open any product's Size Guide for garment-specific chest, shoulder, length & sleeve specs."
    )
    val footerCols = if (isCompact) 2 else 3

    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp)
    ) {
        Text("THE VOID LABEL — BUILT FOR THE UNSEEN.", style = MaterialTheme.typography.headlineSmall)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            policyLinks.chunked(footerCols).forEach { rowLinks ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowLinks.forEach { (title, body) ->
                        Text(
                            text = title.uppercase(Locale.US),
                            style = VeyloraMonoSm,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable(role = Role.Button) { onOpenPolicy(title, body) }
                                .padding(vertical = 8.dp)
                        )
                    }
                    repeat(footerCols - rowLinks.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            if (isCompact) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "ORDER TRACKING",
                        style = VeyloraMonoSm,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(role = Role.Button, onClick = onOpenOrderTracking)
                            .padding(vertical = 8.dp)
                    )
                    Text(
                        text = "INSTAGRAM (@THEVOIDLABEL.PLACEHOLDER)",
                        style = VeyloraMonoSm,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable {
                                onOpenPolicy(
                                    "Social Media",
                                    "Instagram, YouTube & X handles: [Owner placeholder — configure official brand social URLs in Admin / app settings]."
                                )
                            }
                            .padding(vertical = 8.dp)
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "ORDER TRACKING",
                        style = VeyloraMonoSm,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable(role = Role.Button, onClick = onOpenOrderTracking)
                            .padding(vertical = 8.dp)
                    )
                    Text(
                        text = "INSTAGRAM (@THEVOIDLABEL.PLACEHOLDER)",
                        style = VeyloraMonoSm,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .weight(2f)
                            .minimumInteractiveComponentSize()
                            .clickable {
                                onOpenPolicy(
                                    "Social Media",
                                    "Instagram, YouTube & X handles: [Owner placeholder — configure official brand social URLs in Admin / app settings]."
                                )
                            }
                            .padding(vertical = 8.dp)
                    )
                }
            }
        }
        Text(
            text = "© THE VOID LABEL · INDIA · ALL RIGHTS RESERVED",
            style = VeyloraMonoSm,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
