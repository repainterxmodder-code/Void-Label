package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.Product
import com.example.model.ProductCatalogResolver
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VeyloraMonoMd
import com.example.ui.theme.VeyloraMonoSm
import com.example.ui.theme.WarningAmber
import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

fun formatInr(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    format.maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
    return format.format(amount)
}

fun formatOrderTimestamp(timestamp: Timestamp?): String {
    if (timestamp == null) return "Pending"
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("en", "IN"))
    return sdf.format(timestamp.toDate())
}

@Composable
fun VoidProductImage(
    imageUrl: String?,
    fallbackKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    @DrawableRes drawableResOverride: Int? = null,
    category: String = "",
    productId: String = "",
    colorLabel: String = ""
) {
    val resolvedDrawable = drawableResOverride ?: ProductCatalogResolver.matchedDrawableForKey(
        key = fallbackKey,
        category = category,
        productId = productId
    )
    var remoteFailed by remember(imageUrl) { mutableStateOf(false) }

    when {
        !imageUrl.isNullOrBlank() && !remoteFailed -> {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                placeholder = resolvedDrawable?.let { painterResource(id = it) },
                error = resolvedDrawable?.let { painterResource(id = it) },
                onError = { remoteFailed = true },
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        resolvedDrawable != null -> {
            Image(
                painter = painterResource(id = resolvedDrawable),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        else -> {
            ProductImagePlaceholder(
                title = contentDescription,
                category = category,
                colorLabel = colorLabel,
                modifier = modifier
            )
        }
    }
}

@Composable
fun ProductImagePlaceholder(
    title: String,
    category: String,
    colorLabel: String = "",
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp)
            .testTag("product_image_placeholder")
    ) {
        Icon(
            imageVector = Icons.Outlined.Checkroom,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "THE VOID LABEL",
            style = VeyloraMonoSm,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = listOf(category, colorLabel).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { title }
                .uppercase(Locale.US),
            style = VeyloraMonoSm,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "IMAGE NOT AVAILABLE FOR THIS VARIANT",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AnnouncementBanner(
    text: String,
    visible: Boolean
) {
    if (!visible || text.isBlank()) return
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("announcement_bar")
    ) {
        Text(
            text = text.uppercase(Locale.US),
            style = VeyloraMonoSm,
            color = MaterialTheme.colorScheme.onPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun VoidStoreTopBar(
    announcementText: String,
    announcementActive: Boolean,
    cartCount: Int,
    isWide: Boolean,
    showBack: Boolean = false,
    onBackClick: () -> Unit = {},
    onNavigateHome: () -> Unit,
    onNavigateShop: () -> Unit,
    onNavigateCollections: () -> Unit,
    onNavigateAbout: () -> Unit,
    onNavigateSearch: () -> Unit,
    onNavigateWishlist: () -> Unit,
    onNavigateCart: () -> Unit,
    onNavigateAccount: () -> Unit,
    onOpenMobileMenu: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
            AnnouncementBanner(text = announcementText, visible = announcementActive)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = if (isWide) 32.dp else 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showBack) {
                        IconButton(onClick = onBackClick, modifier = Modifier.testTag("topbar_back")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else if (!isWide) {
                        IconButton(onClick = onOpenMobileMenu, modifier = Modifier.testTag("topbar_menu")) {
                            Icon(
                                imageVector = Icons.Outlined.Menu,
                                contentDescription = "Open navigation menu",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Text(
                        text = "THE VOID LABEL",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier
                            .clickable(onClick = onNavigateHome)
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("topbar_logo")
                    )
                }

                if (isWide) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NavLinkText("HOME", onNavigateHome)
                        NavLinkText("SHOP", onNavigateShop)
                        NavLinkText("COLLECTIONS", onNavigateCollections)
                        NavLinkText("ABOUT", onNavigateAbout)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onNavigateSearch, modifier = Modifier.testTag("topbar_search")) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search catalog",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onNavigateWishlist, modifier = Modifier.testTag("topbar_wishlist")) {
                        Icon(
                            imageVector = Icons.Outlined.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onNavigateAccount, modifier = Modifier.testTag("topbar_account")) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "Customer account",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(role = Role.Button, onClick = onNavigateCart)
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                            .testTag("topbar_cart")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingBag,
                            contentDescription = "Shopping cart",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (cartCount < 10) "0$cartCount" else "$cartCount",
                            style = VeyloraMonoSm,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun NavLinkText(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = VeyloraMonoSm,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 12.dp)
    )
}

@Composable
fun VoidTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    helperText: String? = null,
    leadingIcon: ImageVector? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    useMonoText: Boolean = false,
    singleLine: Boolean = true,
    testTag: String = ""
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant

    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier) {
        Text(
            text = label.uppercase(Locale.US),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        val textStyle: TextStyle = if (useMonoText) {
            VeyloraMonoMd.copy(color = MaterialTheme.colorScheme.onSurface)
        } else {
            MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (singleLine) Modifier.height(48.dp) else Modifier.padding(vertical = 2.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .border(1.dp, borderColor)
                .padding(horizontal = 14.dp, vertical = if (singleLine) 0.dp else 12.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.weight(1f)) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        style = textStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    textStyle = textStyle,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                        .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
                )
            }
        }
        if (helperText != null) {
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun EditorialProductCard(
    product: Product,
    isWishlisted: Boolean,
    onOpenDetail: () -> Unit,
    onQuickView: () -> Unit,
    onToggleWishlist: () -> Unit,
    onAddToCart: () -> Unit
) {
    val resolvedMedia = remember(product) { ProductCatalogResolver.resolveMedia(product) }
    val primaryGalleryItem = resolvedMedia.galleryItems.firstOrNull()
    val fitType = remember(product) { ProductCatalogResolver.resolveFitType(product) }
    val orderedColors = remember(product) { ProductCatalogResolver.orderedColorsForProduct(product) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("product_card_${product.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
            ) {
                VoidProductImage(
                    imageUrl = primaryGalleryItem?.imageUrl,
                    drawableResOverride = primaryGalleryItem?.drawableRes,
                    fallbackKey = ProductCatalogResolver.effectiveFallbackKey(product),
                    category = product.category,
                    productId = product.id,
                    colorLabel = orderedColors.firstOrNull().orEmpty(),
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize()
                )

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    val stockBadge = when {
                        product.stockCount <= 0L -> "OUT OF STOCK" to MaterialTheme.colorScheme.error
                        product.stockCount <= 5L -> "LOW STOCK" to WarningAmber
                        product.newArrival -> "NEW DROP" to MaterialTheme.colorScheme.primary
                        else -> null
                    }
                    if (stockBadge != null) {
                        Box(
                            modifier = Modifier
                                .background(stockBadge.second)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stockBadge.first,
                                style = VeyloraMonoSm,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                .clickable(role = Role.Button, onClick = onQuickView)
                                .testTag("quick_view_${product.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = "Quick view ${product.name}",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                .clickable(role = Role.Button, onClick = onToggleWishlist)
                                .testTag("wishlist_toggle_${product.id}")
                        ) {
                            Icon(
                                imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Toggle wishlist for ${product.name}",
                                tint = if (isWishlisted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Text(
                    text = "${product.category.uppercase(Locale.US)} · ${fitType.uppercase(Locale.US)}",
                    style = VeyloraMonoSm,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatInr(product.priceInr),
                        style = VeyloraMonoMd,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (product.compareAtPriceInr != null && product.compareAtPriceInr > product.priceInr) {
                        Text(
                            text = formatInr(product.compareAtPriceInr),
                            style = VeyloraMonoSm.copy(textDecoration = TextDecoration.LineThrough),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = orderedColors.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedButton(
                    onClick = onAddToCart,
                    enabled = product.stockCount > 0L,
                    shape = MaterialTheme.shapes.extraSmall,
                    border = BorderStroke(
                        1.dp,
                        if (product.stockCount > 0L) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .testTag("card_add_to_cart_${product.id}")
                ) {
                    Text(
                        text = if (product.stockCount > 0L) "+ ADD TO BAG" else "SOLD OUT",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (product.stockCount > 0L) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun QuantityStepperBox(
    quantity: Long,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    tagPrefix: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(width = 38.dp, height = 36.dp)
                .clickable(role = Role.Button, onClick = onDecrement)
                .testTag("qty_dec_$tagPrefix")
        ) {
            Text(
                text = "-",
                style = VeyloraMonoMd,
                color = if (quantity > 1L) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = quantity.toString(),
            style = VeyloraMonoSm,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(width = 38.dp, height = 36.dp)
                .clickable(role = Role.Button, onClick = onIncrement)
                .testTag("qty_inc_$tagPrefix")
        ) {
            Text("+", style = VeyloraMonoMd, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickViewBottomSheet(
    product: Product,
    onDismiss: () -> Unit,
    onAddToCart: (String, String) -> Unit,
    onViewFullDetails: () -> Unit
) {
    val orderedColors = remember(product) { ProductCatalogResolver.orderedColorsForProduct(product) }
    val fitType = remember(product) { ProductCatalogResolver.resolveFitType(product) }

    var selectedSize by remember(product.id) {
        mutableStateOf(product.sizes.firstOrNull() ?: "M")
    }
    var selectedColor by remember(product.id) {
        mutableStateOf(orderedColors.firstOrNull() ?: "Obsidian")
    }
    val resolvedMedia = remember(product, selectedColor) {
        ProductCatalogResolver.resolveMedia(product, selectedColor)
    }
    val previewItem = resolvedMedia.galleryItems.firstOrNull()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.extraSmall
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 96.dp, height = 120.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    VoidProductImage(
                        imageUrl = previewItem?.imageUrl,
                        drawableResOverride = previewItem?.drawableRes,
                        fallbackKey = if (resolvedMedia.hasVerifiedImage) ProductCatalogResolver.effectiveFallbackKey(product) else "none",
                        category = product.category,
                        productId = product.id,
                        colorLabel = selectedColor,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    Text("${product.category.uppercase(Locale.US)} · ${fitType.uppercase(Locale.US)}", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(product.name, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(formatInr(product.priceInr), style = VeyloraMonoMd, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = if (product.stockCount > 0) "${product.stockCount} units available" else "Out of stock",
                        style = VeyloraMonoSm,
                        color = if (product.stockCount > 0) SuccessGreen else MaterialTheme.colorScheme.error
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close quick view")
                }
            }

            if (orderedColors.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("COLOUR · ${selectedColor.uppercase(Locale.US)}", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        orderedColors.forEach { color ->
                            val selected = color == selectedColor
                            Box(
                                modifier = Modifier
                                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest)
                                    .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                                    .clickable { selectedColor = color }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = color.uppercase(Locale.US),
                                    style = VeyloraMonoSm,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            if (product.sizes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SIZE", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        product.sizes.forEach { size ->
                            val selected = size == selectedSize
                            Box(
                                modifier = Modifier
                                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest)
                                    .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                                    .clickable { selectedSize = size }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = size,
                                    style = VeyloraMonoMd,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onAddToCart(selectedSize, selectedColor)
                    onDismiss()
                },
                enabled = product.stockCount > 0L,
                shape = MaterialTheme.shapes.extraSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("ADD TO BAG — ${formatInr(product.priceInr)}", style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onViewFullDetails()
                },
                shape = MaterialTheme.shapes.extraSmall,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("VIEW FULL DETAILS & SIZE GUIDE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoPolicyBottomSheet(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.extraSmall
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(title.uppercase(Locale.US), style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close")
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
