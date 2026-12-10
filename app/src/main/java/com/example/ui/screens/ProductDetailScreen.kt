package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Straighten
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Product
import com.example.model.ProductCatalogResolver
import com.example.model.ProductSizeGuide
import com.example.model.ResolvedProductMedia
import com.example.model.SizeMeasurementRow
import com.example.ui.components.ProductImagePlaceholder
import com.example.ui.components.QuantityStepperBox
import com.example.ui.components.VoidProductImage
import com.example.ui.components.formatInr
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VeyloraMonoMd
import com.example.ui.theme.VeyloraMonoSm
import com.example.ui.theme.WarningAmber
import java.util.Locale

@Composable
fun ProductDetailScreen(
    product: Product,
    isWishlisted: Boolean,
    onAddToCart: (String, String, Long) -> Unit,
    onBuyNow: (String, String, Long) -> Unit,
    onToggleWishlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val orderedColors = remember(product) { ProductCatalogResolver.orderedColorsForProduct(product) }
    val sizeGuide = remember(product) { ProductCatalogResolver.resolveSizeGuide(product) }

    var selectedSize by remember(product.id) { mutableStateOf(product.sizes.firstOrNull() ?: "M") }
    var selectedColor by remember(product.id) { mutableStateOf(orderedColors.firstOrNull() ?: "Obsidian") }
    var allowReferenceViewForColor by remember(product.id, selectedColor) { mutableStateOf(false) }
    var quantity by remember(product.id) { mutableLongStateOf(1L) }
    var selectedImageIdx by remember(product.id, selectedColor) { mutableIntStateOf(0) }
    var showSizeGuide by remember(product.id) { mutableStateOf(false) }

    LaunchedEffect(product.id, product.sizes) {
        if (product.sizes.isNotEmpty() && selectedSize !in product.sizes) {
            selectedSize = product.sizes.first()
        }
    }
    LaunchedEffect(product.id, orderedColors) {
        if (orderedColors.isNotEmpty() && selectedColor !in orderedColors) {
            selectedColor = orderedColors.first()
        }
    }

    val resolvedMedia = remember(product, selectedColor, allowReferenceViewForColor) {
        ProductCatalogResolver.resolveMedia(
            product = product,
            selectedColor = selectedColor,
            allowReferenceFallbackForAlternateColor = allowReferenceViewForColor
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val isWide = maxWidth >= 760.dp

        Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .widthIn(max = 1280.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (isWide) 40.dp else 20.dp, vertical = 24.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("product_detail_root_${product.id}")
            ) {
                if (isWide) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(48.dp),
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ProductGallerySection(
                            product = product,
                            selectedColor = selectedColor,
                            resolvedMedia = resolvedMedia,
                            selectedIndex = selectedImageIdx,
                            onSelectIndex = { selectedImageIdx = it },
                            onRequestReferenceView = { allowReferenceViewForColor = true },
                            modifier = Modifier.weight(1f)
                        )
                        ProductDetailInfoSection(
                            product = product,
                            orderedColors = orderedColors,
                            sizeGuide = sizeGuide,
                            selectedSize = selectedSize,
                            selectedColor = selectedColor,
                            quantity = quantity,
                            isWishlisted = isWishlisted,
                            onSelectSize = { selectedSize = it },
                            onSelectColor = { selectedColor = it },
                            onDecrementQty = { if (quantity > 1L) quantity -= 1L },
                            onIncrementQty = { if (quantity < 10L) quantity += 1L },
                            onOpenSizeGuide = { showSizeGuide = true },
                            onToggleWishlist = onToggleWishlist,
                            onAddToCart = { onAddToCart(selectedSize, selectedColor, quantity) },
                            onBuyNow = { onBuyNow(selectedSize, selectedColor, quantity) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    ProductGallerySection(
                        product = product,
                        selectedColor = selectedColor,
                        resolvedMedia = resolvedMedia,
                        selectedIndex = selectedImageIdx,
                        onSelectIndex = { selectedImageIdx = it },
                        onRequestReferenceView = { allowReferenceViewForColor = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    ProductDetailInfoSection(
                        product = product,
                        orderedColors = orderedColors,
                        sizeGuide = sizeGuide,
                        selectedSize = selectedSize,
                        selectedColor = selectedColor,
                        quantity = quantity,
                        isWishlisted = isWishlisted,
                        onSelectSize = { selectedSize = it },
                        onSelectColor = { selectedColor = it },
                        onDecrementQty = { if (quantity > 1L) quantity -= 1L },
                        onIncrementQty = { if (quantity < 10L) quantity += 1L },
                        onOpenSizeGuide = { showSizeGuide = true },
                        onToggleWishlist = onToggleWishlist,
                        onAddToCart = { onAddToCart(selectedSize, selectedColor, quantity) },
                        onBuyNow = { onBuyNow(selectedSize, selectedColor, quantity) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showSizeGuide) {
        SizeGuideBottomSheet(
            productName = product.name,
            selectedSize = selectedSize,
            availableSizes = product.sizes,
            sizeGuide = sizeGuide,
            onDismiss = { showSizeGuide = false }
        )
    }
}

@Composable
private fun ProductGallerySection(
    product: Product,
    selectedColor: String,
    resolvedMedia: ResolvedProductMedia,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    onRequestReferenceView: () -> Unit,
    modifier: Modifier = Modifier
) {
    val galleryItems = resolvedMedia.galleryItems
    val safeIndex = if (galleryItems.isEmpty()) 0 else selectedIndex.coerceIn(0, galleryItems.lastIndex)
    val currentItem = galleryItems.getOrNull(safeIndex)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            if (currentItem != null) {
                VoidProductImage(
                    imageUrl = currentItem.imageUrl,
                    drawableResOverride = currentItem.drawableRes,
                    fallbackKey = ProductCatalogResolver.effectiveFallbackKey(product),
                    category = product.category,
                    productId = product.id,
                    colorLabel = selectedColor,
                    contentDescription = "${product.name} in $selectedColor",
                    modifier = Modifier.fillMaxSize()
                )

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
                    val captionText = if (!resolvedMedia.matchesSelectedColor && resolvedMedia.primaryPhotographedColor.isNotBlank()) {
                        "STUDIO REFERENCE (${resolvedMedia.primaryPhotographedColor.uppercase(Locale.US)})"
                    } else {
                        currentItem.caption.ifBlank { selectedColor.uppercase(Locale.US) }
                    }
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.90f))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(captionText, style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurface)
                    }
                    if (galleryItems.size > 1) {
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.90f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${safeIndex + 1} / ${galleryItems.size}",
                                style = VeyloraMonoSm,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    ProductImagePlaceholder(
                        title = product.name,
                        category = product.category,
                        colorLabel = selectedColor,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (!resolvedMedia.matchesSelectedColor && resolvedMedia.primaryPhotographedColor.isNotBlank()) {
                        OutlinedButton(
                            onClick = onRequestReferenceView,
                            shape = MaterialTheme.shapes.extraSmall,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp)
                                .testTag("view_primary_color_photo_btn")
                        ) {
                            Text(
                                text = "VIEW ${resolvedMedia.primaryPhotographedColor.uppercase(Locale.US)} STUDIO PHOTO",
                                style = VeyloraMonoSm,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        if (galleryItems.size > 1) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(galleryItems) { index, item ->
                    Box(
                        modifier = Modifier
                            .size(width = 72.dp, height = 90.dp)
                            .border(
                                width = if (index == safeIndex) 2.dp else 1.dp,
                                color = if (index == safeIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                            .clickable { onSelectIndex(index) }
                            .testTag("gallery_thumb_$index")
                    ) {
                        VoidProductImage(
                            imageUrl = item.imageUrl,
                            drawableResOverride = item.drawableRes,
                            fallbackKey = ProductCatalogResolver.effectiveFallbackKey(product),
                            category = product.category,
                            productId = product.id,
                            colorLabel = selectedColor,
                            contentDescription = "${product.name} view ${index + 1}",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductDetailInfoSection(
    product: Product,
    orderedColors: List<String>,
    sizeGuide: ProductSizeGuide,
    selectedSize: String,
    selectedColor: String,
    quantity: Long,
    isWishlisted: Boolean,
    onSelectSize: (String) -> Unit,
    onSelectColor: (String) -> Unit,
    onDecrementQty: () -> Unit,
    onIncrementQty: () -> Unit,
    onOpenSizeGuide: () -> Unit,
    onToggleWishlist: () -> Unit,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedRow = remember(sizeGuide, selectedSize) {
        sizeGuide.rows.firstOrNull { it.size.equals(selectedSize, ignoreCase = true) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp), modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = product.category.uppercase(Locale.US),
                        style = VeyloraMonoSm,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .testTag("product_fit_badge")
                    ) {
                        Text(
                            text = sizeGuide.fitType.uppercase(Locale.US),
                            style = VeyloraMonoSm,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                IconButton(onClick = onToggleWishlist, modifier = Modifier.testTag("detail_wishlist_btn")) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Save to wishlist",
                        tint = if (isWishlisted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Text(
                text = product.name.uppercase(Locale.US),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatInr(product.priceInr),
                    style = VeyloraMonoMd.copy(fontSize = MaterialTheme.typography.headlineSmall.fontSize),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (product.compareAtPriceInr != null && product.compareAtPriceInr > product.priceInr) {
                    Text(
                        text = formatInr(product.compareAtPriceInr),
                        style = VeyloraMonoMd.copy(textDecoration = TextDecoration.LineThrough),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val (stockText, stockColor) = when {
                product.stockCount <= 0L -> "OUT OF STOCK" to MaterialTheme.colorScheme.error
                product.stockCount <= 5L -> "LOW STOCK · ${product.stockCount} LEFT" to WarningAmber
                else -> "IN STOCK · ${product.stockCount} UNITS" to SuccessGreen
            }
            Text(text = stockText, style = VeyloraMonoSm, color = stockColor)
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Text(
            text = product.description.ifBlank { "Architectural heavyweight streetwear garment crafted for THE VOID LABEL." },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Color Selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("COLOUR · ${selectedColor.uppercase(Locale.US)}", style = MaterialTheme.typography.labelMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                orderedColors.forEach { color ->
                    val selected = color == selectedColor
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                            .clickable(role = Role.RadioButton) { onSelectColor(color) }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("detail_color_$color")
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

        // Size Selector + Product-Specific Size Guide Trigger
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("SELECT SIZE · ${sizeGuide.fitType.uppercase(Locale.US)}", style = MaterialTheme.typography.labelMedium)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onOpenSizeGuide)
                        .padding(horizontal = 4.dp)
                        .testTag("open_size_guide_btn")
                ) {
                    Icon(Icons.Outlined.Straighten, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SIZE GUIDE", style = VeyloraMonoSm.copy(textDecoration = TextDecoration.Underline))
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                product.sizes.forEach { size ->
                    val selected = size == selectedSize
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                            .clickable(role = Role.RadioButton) { onSelectSize(size) }
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                            .testTag("detail_size_$size")
                    ) {
                        Text(
                            text = size,
                            style = VeyloraMonoMd,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Inline measurement preview for the active size & category
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenSizeGuide)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(12.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "FIT & GARMENT SPEC (${selectedSize.uppercase(Locale.US)})",
                            style = VeyloraMonoSm,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "FULL CHART →",
                            style = VeyloraMonoSm,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selectedRow != null) {
                        val metrics = buildList {
                            if (selectedRow.chestIn.isNotBlank()) add("Chest ${selectedRow.chestIn}")
                            if (selectedRow.shoulderIn.isNotBlank()) add("Shoulder ${selectedRow.shoulderIn}")
                            if (selectedRow.lengthIn.isNotBlank()) add("Length ${selectedRow.lengthIn}")
                            if (selectedRow.sleeveIn.isNotBlank()) add("Sleeve ${selectedRow.sleeveIn}")
                            if (selectedRow.waistIn.isNotBlank()) add("Waist ${selectedRow.waistIn}")
                            if (selectedRow.outseamIn.isNotBlank()) add("Outseam ${selectedRow.outseamIn}")
                        }.joinToString(" · ")
                        Text(
                            text = metrics.ifBlank { sizeGuide.fitGuidanceNote },
                            style = VeyloraMonoSm,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "${sizeGuide.fitType}: ${sizeGuide.specSourceLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quantity
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("QUANTITY", style = MaterialTheme.typography.labelMedium)
            QuantityStepperBox(
                quantity = quantity,
                onDecrement = onDecrementQty,
                onIncrement = onIncrementQty,
                tagPrefix = "detail_${product.id}"
            )
        }

        // CTAs
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onAddToCart,
                enabled = product.stockCount > 0L,
                shape = MaterialTheme.shapes.extraSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(vertical = 18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("detail_add_to_cart")
            ) {
                Text(
                    text = if (product.stockCount > 0L) "ADD TO CART — ${formatInr(product.priceInr * quantity)}" else "OUT OF STOCK",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            OutlinedButton(
                onClick = onBuyNow,
                enabled = product.stockCount > 0L,
                shape = MaterialTheme.shapes.extraSmall,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface),
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("detail_buy_now")
            ) {
                Text("BUY NOW", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SizeGuideBottomSheet(
    productName: String,
    selectedSize: String,
    availableSizes: List<String>,
    sizeGuide: ProductSizeGuide,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.extraSmall
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .testTag("size_guide_sheet")
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${sizeGuide.category.uppercase(Locale.US)} · ${sizeGuide.fitType.uppercase(Locale.US)}",
                        style = VeyloraMonoSm,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = productName.uppercase(Locale.US),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close size guide")
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "FIT CLASSIFICATION: ${sizeGuide.fitType.uppercase(Locale.US)}",
                        style = VeyloraMonoSm,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = sizeGuide.fitGuidanceNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "AVAILABLE SIZES: ${availableSizes.joinToString(" · ").ifBlank { "S · M · L · XL" }}",
                        style = VeyloraMonoSm,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (sizeGuide.isSupplierSpecAvailable && sizeGuide.rows.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        sizeGuide.measurementHeaders.forEach { header ->
                            Text(
                                text = header,
                                style = VeyloraMonoSm,
                                color = MaterialTheme.colorScheme.onPrimary,
                                textAlign = if (header == "SIZE") TextAlign.Start else TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    sizeGuide.rows.forEach { row ->
                        val isHighlighted = row.size.equals(selectedSize, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isHighlighted) MaterialTheme.colorScheme.surfaceContainerHigh
                                    else MaterialTheme.colorScheme.surface
                                )
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            sizeGuide.measurementHeaders.forEach { header ->
                                val cell = valueForHeader(row, header)
                                Text(
                                    text = cell,
                                    style = VeyloraMonoSm,
                                    fontWeight = if (isHighlighted || header == "SIZE") FontWeight.Bold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = if (header == "SIZE") TextAlign.Start else TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "SUPPLIER MEASUREMENTS PENDING",
                            style = VeyloraMonoMd,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Exact laid-flat garment measurements for ${sizeGuide.category} (${sizeGuide.measurementHeaders.drop(1).joinToString(", ")}) will appear here once the supplier mill specification sheet is uploaded. THE VOID LABEL never publishes unverified estimates.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = sizeGuide.specSourceLabel,
                    style = VeyloraMonoSm,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = sizeGuide.howToMeasureNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun valueForHeader(row: SizeMeasurementRow, header: String): String {
    return when (header) {
        "SIZE" -> row.size
        "CHEST" -> row.chestIn.ifBlank { "—" }
        "SHOULDER" -> row.shoulderIn.ifBlank { "—" }
        "LENGTH" -> row.lengthIn.ifBlank { "—" }
        "SLEEVE" -> row.sleeveIn.ifBlank { "—" }
        "WAIST" -> row.waistIn.ifBlank { "—" }
        "OUTSEAM" -> row.outseamIn.ifBlank { "—" }
        else -> "—"
    }
}
