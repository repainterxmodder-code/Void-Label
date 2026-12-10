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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CartItemRecord
import com.example.ui.components.QuantityStepperBox
import com.example.ui.components.VoidProductImage
import com.example.ui.components.formatInr
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VeyloraMonoMd
import com.example.ui.theme.VeyloraMonoSm
import com.example.viewmodel.CheckoutInputState
import com.example.viewmodel.StorefrontSnapshot
import java.util.Locale

@Composable
fun CartScreen(
    snapshot: StorefrontSnapshot,
    checkoutInput: CheckoutInputState,
    subtotalInr: Double,
    discountInr: Double,
    shippingInr: Double,
    taxInr: Double,
    totalInr: Double,
    isGuest: Boolean = false,
    onOpenProductDetail: (String) -> Unit,
    onUpdateQuantity: (String, Long) -> Unit,
    onRemoveItem: (String) -> Unit,
    onPromoInputChange: (String) -> Unit,
    onApplyPromo: () -> Unit,
    onClearPromo: () -> Unit,
    onContinueShopping: () -> Unit,
    onProceedToCheckout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val items = snapshot.cartItems
    val totalCount = items.sumOf { it.quantity }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val isWide = maxWidth >= 760.dp

        Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier
                    .widthIn(max = 1280.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (isWide) 40.dp else 20.dp, vertical = 24.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("BAG SUMMARY", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("SHOPPING BAG", style = MaterialTheme.typography.headlineLarge)
                    }
                    Text(
                        text = if (totalCount == 1L) "01 ITEM" else "${totalCount.toString().padStart(2, '0')} ITEMS",
                        style = VeyloraMonoSm,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (items.isEmpty()) {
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
                            Icon(Icons.Outlined.ShoppingBag, contentDescription = null, modifier = Modifier.size(36.dp))
                            Text("YOUR SHOPPING BAG IS EMPTY", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "Explore THE VOID LABEL catalog to add pieces to your bag.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onContinueShopping,
                                shape = MaterialTheme.shapes.extraSmall,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("cart_continue_shopping_empty")
                            ) {
                                Text("CONTINUE SHOPPING", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                } else if (isWide) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CartItemsColumn(
                            items = items,
                            onOpenProductDetail = onOpenProductDetail,
                            onUpdateQuantity = onUpdateQuantity,
                            onRemoveItem = onRemoveItem,
                            modifier = Modifier.weight(7f)
                        )
                        CartTotalsCard(
                            snapshot = snapshot,
                            checkoutInput = checkoutInput,
                            subtotalInr = subtotalInr,
                            discountInr = discountInr,
                            shippingInr = shippingInr,
                            taxInr = taxInr,
                            totalInr = totalInr,
                            isGuest = isGuest,
                            onPromoInputChange = onPromoInputChange,
                            onApplyPromo = onApplyPromo,
                            onClearPromo = onClearPromo,
                            onContinueShopping = onContinueShopping,
                            onProceedToCheckout = onProceedToCheckout,
                            modifier = Modifier.weight(5f)
                        )
                    }
                } else {
                    CartItemsColumn(
                        items = items,
                        onOpenProductDetail = onOpenProductDetail,
                        onUpdateQuantity = onUpdateQuantity,
                        onRemoveItem = onRemoveItem,
                        modifier = Modifier.fillMaxWidth()
                    )
                    CartTotalsCard(
                        snapshot = snapshot,
                        checkoutInput = checkoutInput,
                        subtotalInr = subtotalInr,
                        discountInr = discountInr,
                        shippingInr = shippingInr,
                        taxInr = taxInr,
                        totalInr = totalInr,
                        isGuest = isGuest,
                        onPromoInputChange = onPromoInputChange,
                        onApplyPromo = onApplyPromo,
                        onClearPromo = onClearPromo,
                        onContinueShopping = onContinueShopping,
                        onProceedToCheckout = onProceedToCheckout,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun CartItemsColumn(
    items: List<CartItemRecord>,
    onOpenProductDetail: (String) -> Unit,
    onUpdateQuantity: (String, Long) -> Unit,
    onRemoveItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = modifier) {
        items.forEach { item ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 84.dp, height = 104.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            .clickable { onOpenProductDetail(item.productId) }
                    ) {
                        VoidProductImage(
                            imageUrl = item.imageUrl,
                            fallbackKey = item.fallbackKey,
                            category = item.category,
                            productId = item.productId,
                            colorLabel = item.selectedColor,
                            contentDescription = item.productName,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onOpenProductDetail(item.productId) }
                            ) {
                                Text(
                                    text = item.productName,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.selectedColor} · SIZE ${item.selectedSize}".uppercase(Locale.US),
                                    style = VeyloraMonoSm,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = formatInr(item.lineTotalInr),
                                style = VeyloraMonoMd
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            QuantityStepperBox(
                                quantity = item.quantity,
                                onDecrement = { if (item.quantity > 1L) onUpdateQuantity(item.id, item.quantity - 1L) },
                                onIncrement = { if (item.quantity < 20L) onUpdateQuantity(item.id, item.quantity + 1L) },
                                tagPrefix = item.id
                            )
                            Text(
                                text = "REMOVE",
                                style = VeyloraMonoSm.copy(textDecoration = TextDecoration.Underline),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(role = Role.Button) { onRemoveItem(item.id) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartTotalsCard(
    snapshot: StorefrontSnapshot,
    checkoutInput: CheckoutInputState,
    subtotalInr: Double,
    discountInr: Double,
    shippingInr: Double,
    taxInr: Double,
    totalInr: Double,
    isGuest: Boolean,
    onPromoInputChange: (String) -> Unit,
    onApplyPromo: () -> Unit,
    onClearPromo: () -> Unit,
    onContinueShopping: () -> Unit,
    onProceedToCheckout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(24.dp)) {
            Text("ORDER SUMMARY", style = MaterialTheme.typography.headlineSmall)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Promo Code
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            .padding(horizontal = 12.dp)
                    ) {
                        if (checkoutInput.promoInput.isEmpty()) {
                            Text(
                                text = "Promo code (try VOID10)",
                                style = VeyloraMonoSm.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                        BasicTextField(
                            value = checkoutInput.promoInput,
                            onValueChange = onPromoInputChange,
                            singleLine = true,
                            textStyle = VeyloraMonoMd.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedButton(
                        onClick = if (checkoutInput.appliedPromoCode != null) onClearPromo else onApplyPromo,
                        shape = MaterialTheme.shapes.extraSmall,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = if (checkoutInput.appliedPromoCode != null) "CLEAR" else "APPLY",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                if (checkoutInput.appliedPromoCode != null) {
                    Text(
                        text = "Archive code ${checkoutInput.appliedPromoCode} applied (10% off)",
                        style = MaterialTheme.typography.bodySmall,
                        color = SuccessGreen
                    )
                } else if (checkoutInput.promoError != null) {
                    Text(
                        text = checkoutInput.promoError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CartSummaryRow("Subtotal", formatInr(subtotalInr))
                if (discountInr > 0.0) {
                    CartSummaryRow("Archive Discount", "-${formatInr(discountInr)}", SuccessGreen)
                }
                CartSummaryRow(
                    label = "Shipping",
                    value = if (shippingInr == 0.0) "FREE" else formatInr(shippingInr)
                )
                CartSummaryRow(
                    label = "Estimated GST (${snapshot.config.taxRatePercent.toInt()}%)",
                    value = formatInr(taxInr)
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Total", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = formatInr(totalInr),
                        style = VeyloraMonoMd.copy(
                            fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Button(
                onClick = onProceedToCheckout,
                shape = MaterialTheme.shapes.extraSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(vertical = 18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("proceed_to_checkout_button")
            ) {
                Text("PROCEED TO CHECKOUT", style = MaterialTheme.typography.labelLarge)
            }

            if (isGuest) {
                Text(
                    text = "You will be asked to sign up or log in next — your bag stays preserved.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedButton(
                onClick = onContinueShopping,
                shape = MaterialTheme.shapes.extraSmall,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("continue_shopping_button")
            ) {
                Text("CONTINUE SHOPPING", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun CartSummaryRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = VeyloraMonoMd, color = valueColor)
    }
}
