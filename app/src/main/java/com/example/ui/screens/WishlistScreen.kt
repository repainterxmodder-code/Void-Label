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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Product
import com.example.model.ProductCatalogResolver
import com.example.ui.components.VoidProductImage
import com.example.ui.components.formatInr
import com.example.ui.theme.VeyloraMonoMd
import com.example.ui.theme.VeyloraMonoSm
import com.example.viewmodel.StorefrontSnapshot

@Composable
fun WishlistScreen(
    snapshot: StorefrontSnapshot,
    onOpenProductDetail: (String) -> Unit,
    onAddToCart: (Product, String, String) -> Unit,
    onRemoveWishlist: (Product) -> Unit,
    onExploreShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wishlistProducts = snapshot.wishlist.map { w ->
        snapshot.products.find { it.id == w.productId } ?: Product(
            id = w.productId,
            name = w.productName,
            category = "Archive",
            priceInr = w.priceInr,
            colors = listOf("Obsidian"),
            sizes = listOf("M", "L"),
            stockCount = 1L,
            imageUrls = listOfNotNull(w.imageUrl),
            fallbackKey = w.fallbackKey
        )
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
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("SAVED PIECES", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("WISHLIST", style = MaterialTheme.typography.headlineLarge)
                        }
                        Text(
                            text = "${wishlistProducts.size} SAVED",
                            style = VeyloraMonoSm,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (wishlistProducts.isEmpty()) {
                    item(span = { GridItemSpan(columns) }) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(40.dp)
                            ) {
                                Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, modifier = Modifier.size(36.dp))
                                Text("NO SAVED GARMENTS YET", style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    text = "Tap the heart icon on any piece to keep it ready for your next drop.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = onExploreShop,
                                    shape = MaterialTheme.shapes.extraSmall,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Text("EXPLORE SHOP", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                } else {
                    items(wishlistProducts, key = { it.id }) { product ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenProductDetail(product.id) }
                                .testTag("wishlist_card_${product.id}")
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(3f / 4f)
                                        .background(MaterialTheme.colorScheme.surfaceContainer)
                                ) {
                                    val media = ProductCatalogResolver.resolveMedia(product)
                                    val firstView = media.galleryItems.firstOrNull()
                                    VoidProductImage(
                                        imageUrl = firstView?.imageUrl,
                                        drawableResOverride = firstView?.drawableRes,
                                        fallbackKey = ProductCatalogResolver.effectiveFallbackKey(product),
                                        category = product.category,
                                        productId = product.id,
                                        colorLabel = ProductCatalogResolver.orderedColorsForProduct(product).firstOrNull().orEmpty(),
                                        contentDescription = product.name,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    IconButton(
                                        onClick = { onRemoveWishlist(product) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Favorite,
                                            contentDescription = "Remove ${product.name} from wishlist",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Text(
                                        text = product.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(formatInr(product.priceInr), style = VeyloraMonoMd)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    OutlinedButton(
                                        onClick = {
                                            onAddToCart(
                                                product,
                                                product.sizes.firstOrNull() ?: "M",
                                                ProductCatalogResolver.orderedColorsForProduct(product).firstOrNull() ?: "Obsidian"
                                            )
                                        },
                                        enabled = product.stockCount > 0L,
                                        shape = MaterialTheme.shapes.extraSmall,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface),
                                        modifier = Modifier.fillMaxWidth().height(44.dp)
                                    ) {
                                        Text(
                                            text = if (product.stockCount > 0L) "MOVE TO BAG" else "SOLD OUT",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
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
