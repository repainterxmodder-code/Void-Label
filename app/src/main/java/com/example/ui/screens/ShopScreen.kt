package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.Product
import com.example.model.ProductCatalogResolver
import com.example.model.ProductSortOption
import com.example.ui.components.EditorialProductCard
import com.example.ui.components.QuickViewBottomSheet
import com.example.ui.components.VoidTextField
import com.example.ui.components.formatInr
import com.example.ui.theme.VeyloraMonoSm
import com.example.viewmodel.ShopFilterState
import com.example.viewmodel.StorefrontSnapshot
import java.util.Locale

@Composable
fun ShopScreen(
    snapshot: StorefrontSnapshot,
    filters: ShopFilterState,
    filteredProducts: List<Product>,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectSize: (String) -> Unit,
    onSelectColor: (String) -> Unit,
    onMaxPriceChange: (Double) -> Unit,
    onSelectSort: (ProductSortOption) -> Unit,
    onResetFilters: () -> Unit,
    onOpenProductDetail: (String) -> Unit,
    onAddToCart: (Product, String, String) -> Unit,
    onToggleWishlist: (Product, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var quickViewProduct by remember { mutableStateOf<Product?>(null) }
    var showFiltersExpanded by remember { mutableStateOf(false) }

    val wishlistedIds = remember(snapshot.wishlist) { snapshot.wishlist.map { it.productId }.toSet() }
    val categories = remember(snapshot.collections, snapshot.products) {
        val fromCollections = snapshot.collections.filter { it.active }.map { it.name }
        val fromProducts = snapshot.products.filter { it.active }.map { it.category }
        listOf("ALL") + (fromCollections + fromProducts).distinct()
    }
    val sizes = listOf("ALL", "S", "M", "L", "XL", "XXL")
    val colors = remember(snapshot.products) {
        listOf("ALL") + snapshot.products.flatMap { it.colors }.distinct()
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val isWide = maxWidth >= 760.dp
        val columns = when {
            maxWidth < 480.dp -> 1
            maxWidth < 840.dp -> 2
            else -> 4
        }

        Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(
                    start = if (isWide) 40.dp else 20.dp,
                    end = if (isWide) 40.dp else 20.dp,
                    top = 24.dp,
                    bottom = 48.dp
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .widthIn(max = 1360.dp)
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                item(span = { GridItemSpan(columns) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("CATALOG · ARCHIVE", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = if (filters.selectedCategory == "ALL") "SHOP ALL" else filters.selectedCategory.uppercase(Locale.US),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "${filteredProducts.size} PIECES",
                                style = VeyloraMonoSm,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        val isCompactHeader = this@BoxWithConstraints.maxWidth < 440.dp
                        if (isCompactHeader) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                VoidTextField(
                                    label = "SEARCH",
                                    value = filters.searchQuery,
                                    onValueChange = onSearchChange,
                                    placeholder = "Hoodies, Graphic T-shirts, Wool...",
                                    leadingIcon = Icons.Outlined.Search,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "shop_search_input"
                                )
                                OutlinedButton(
                                    onClick = { showFiltersExpanded = !showFiltersExpanded },
                                    shape = MaterialTheme.shapes.extraSmall,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("shop_filter_toggle")
                                ) {
                                    Text(
                                        text = if (showFiltersExpanded) "HIDE FILTERS" else "FILTERS & SORT",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Bottom,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                VoidTextField(
                                    label = "SEARCH",
                                    value = filters.searchQuery,
                                    onValueChange = onSearchChange,
                                    placeholder = "Hoodies, Graphic T-shirts, Wool...",
                                    leadingIcon = Icons.Outlined.Search,
                                    modifier = Modifier.weight(1f),
                                    testTag = "shop_search_input"
                                )
                                OutlinedButton(
                                    onClick = { showFiltersExpanded = !showFiltersExpanded },
                                    shape = MaterialTheme.shapes.extraSmall,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("shop_filter_toggle")
                                ) {
                                    Text(
                                        text = if (showFiltersExpanded) "HIDE FILTERS" else "FILTERS & SORT",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Category Filter Strip
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categories) { category ->
                                FilterChipBox(
                                    label = category.uppercase(Locale.US),
                                    selected = filters.selectedCategory.equals(category, ignoreCase = true),
                                    onClick = { onSelectCategory(category) }
                                )
                            }
                        }

                        if (showFiltersExpanded) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    .padding(16.dp)
                            ) {
                                Text("SORT BY", style = VeyloraMonoSm)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(ProductSortOption.entries) { option ->
                                        FilterChipBox(
                                            label = option.label.uppercase(Locale.US),
                                            selected = filters.sortOption == option,
                                            onClick = { onSelectSort(option) }
                                        )
                                    }
                                }

                                Text("SIZE", style = VeyloraMonoSm)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(sizes) { sz ->
                                        FilterChipBox(
                                            label = sz,
                                            selected = filters.selectedSize == sz,
                                            onClick = { onSelectSize(sz) }
                                        )
                                    }
                                }

                                Text("COLOUR", style = VeyloraMonoSm)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(colors) { clr ->
                                        FilterChipBox(
                                            label = clr.uppercase(Locale.US),
                                            selected = filters.selectedColor.equals(clr, ignoreCase = true),
                                            onClick = { onSelectColor(clr) }
                                        )
                                    }
                                }

                                Column {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("MAX PRICE", style = VeyloraMonoSm)
                                        Text(formatInr(filters.maxPriceInr), style = VeyloraMonoSm)
                                    }
                                    Slider(
                                        value = filters.maxPriceInr.toFloat(),
                                        onValueChange = { onMaxPriceChange(it.toDouble()) },
                                        valueRange = 1000f..10000f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = MaterialTheme.colorScheme.primary,
                                            activeTrackColor = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }

                                OutlinedButton(
                                    onClick = onResetFilters,
                                    shape = MaterialTheme.shapes.extraSmall,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface)
                                ) {
                                    Text("RESET FILTERS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }

                if (filteredProducts.isEmpty()) {
                    item(span = { GridItemSpan(columns) }) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                .padding(32.dp)
                        ) {
                            Text("NO GARMENTS MATCH CURRENT FILTERS", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "Adjust category, size, colour, or search query to view available archive pieces.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = onResetFilters,
                                shape = MaterialTheme.shapes.extraSmall,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface)
                            ) {
                                Text("CLEAR FILTERS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                } else {
                    items(filteredProducts, key = { it.id }) { product ->
                        EditorialProductCard(
                            product = product,
                            isWishlisted = wishlistedIds.contains(product.id),
                            onOpenDetail = { onOpenProductDetail(product.id) },
                            onQuickView = { quickViewProduct = product },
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
}

@Composable
private fun FilterChipBox(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = VeyloraMonoSm,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}
