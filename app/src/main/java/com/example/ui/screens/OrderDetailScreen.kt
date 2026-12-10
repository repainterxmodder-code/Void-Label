package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.FulfillmentStatus
import com.example.model.OrderRecord
import com.example.model.PaymentStatus
import com.example.model.Product
import com.example.model.ProductCatalogResolver
import com.example.ui.components.VoidProductImage
import com.example.ui.components.formatInr
import com.example.ui.components.formatOrderTimestamp
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VeyloraMonoMd
import com.example.ui.theme.VeyloraMonoSm
import com.example.ui.theme.WarningAmber
import com.google.firebase.Timestamp
import java.util.Locale

@Composable
fun OrderDetailScreen(
    order: OrderRecord,
    catalogProducts: List<Product>,
    onCancelPendingOrder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val paymentEnum = PaymentStatus.entries.find { it.name == order.paymentStatus } ?: PaymentStatus.PENDING_VERIFICATION
    val fulfillmentEnum = FulfillmentStatus.entries.find { it.name == order.fulfillmentStatus } ?: FulfillmentStatus.ORDER_CONFIRMED

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val isWide = maxWidth >= 760.dp

        Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier
                    .widthIn(max = 1280.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (isWide) 40.dp else 20.dp, vertical = 24.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("order_detail_screen")
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("ORDER DETAILS · ${order.id}", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(order.orderNumber, style = MaterialTheme.typography.headlineLarge)
                        Text(
                            text = "PLACED ON ${formatOrderTimestamp(order.createdAt).uppercase(Locale.US)}",
                            style = VeyloraMonoSm,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = paymentEnum.label.uppercase(Locale.US),
                            style = VeyloraMonoSm,
                            color = when (paymentEnum) {
                                PaymentStatus.PAID -> SuccessGreen
                                PaymentStatus.CANCELLED, PaymentStatus.FAILED -> MaterialTheme.colorScheme.error
                                else -> WarningAmber
                            }
                        )
                        Text(
                            text = fulfillmentEnum.label.uppercase(Locale.US),
                            style = VeyloraMonoSm,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // 7-Stage Order Tracking Timeline with Real Timestamps
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(20.dp)) {
                        Text("ORDER TRACKING TIMELINE", style = MaterialTheme.typography.headlineSmall)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        if (fulfillmentEnum == FulfillmentStatus.CANCELLED) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.08f))
                                    .border(1.dp, MaterialTheme.colorScheme.error)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = "ORDER CANCELLED · ${formatOrderTimestamp(order.updatedAt)}",
                                    style = VeyloraMonoSm,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        } else {
                            val stageMilestones: List<Pair<FulfillmentStatus, Timestamp?>> = listOf(
                                FulfillmentStatus.ORDER_CONFIRMED to order.createdAt,
                                FulfillmentStatus.PAYMENT_VERIFIED to order.paymentVerifiedAt,
                                FulfillmentStatus.SUBMITTED_TO_FULFILMENT to order.submittedToFulfilmentAt,
                                FulfillmentStatus.IN_PRODUCTION to order.inProductionAt,
                                FulfillmentStatus.SHIPPED to order.shippedAt,
                                FulfillmentStatus.OUT_FOR_DELIVERY to order.outForDeliveryAt,
                                FulfillmentStatus.DELIVERED to order.deliveredAt
                            )
                            stageMilestones.forEach { (stage, stageTs) ->
                                val reached = fulfillmentEnum.stepIndex >= stage.stepIndex
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (reached) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                            contentDescription = stage.label,
                                            tint = if (reached) SuccessGreen else MaterialTheme.colorScheme.outlineVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = stage.label.uppercase(Locale.US),
                                            style = VeyloraMonoSm,
                                            color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    val eventTs = stageTs ?: order.statusHistory.lastOrNull { it.status == stage.name }?.occurredAt
                                    Text(
                                        text = if (eventTs != null) formatOrderTimestamp(eventTs) else if (reached) "Recorded" else "Awaiting update",
                                        style = VeyloraMonoSm,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Line Items (Preserved Product Snapshots + Images)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(20.dp)) {
                        Text("PURCHASED ITEMS (${order.items.sumOf { it.quantity }})", style = MaterialTheme.typography.headlineSmall)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        order.items.forEach { item ->
                            val fallbackProd = catalogProducts.find { it.id == item.productId }
                            val resolvedFromProd = fallbackProd?.let {
                                ProductCatalogResolver.resolveMedia(it, item.selectedColor, allowReferenceFallbackForAlternateColor = true)
                            }
                            val firstGallery = resolvedFromProd?.galleryItems?.firstOrNull()
                            val imageUrl = item.imageUrl ?: firstGallery?.imageUrl
                            val fallbackKey = fallbackProd?.let { ProductCatalogResolver.effectiveFallbackKey(it) }
                                ?: item.fallbackKey.ifBlank { "none" }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 72.dp, height = 88.dp)
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    VoidProductImage(
                                        imageUrl = imageUrl,
                                        drawableResOverride = firstGallery?.drawableRes,
                                        fallbackKey = fallbackKey,
                                        category = fallbackProd?.category.orEmpty(),
                                        productId = item.productId,
                                        colorLabel = item.selectedColor,
                                        contentDescription = item.productName,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                                    Text(item.productName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "COLOUR: ${item.selectedColor} · SIZE: ${item.selectedSize} · QTY: ${item.quantity}".uppercase(Locale.US),
                                        style = VeyloraMonoSm,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "UNIT: ${formatInr(item.unitPriceInr)}",
                                        style = VeyloraMonoSm,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (item.qikinkSkuMapping.isNotBlank()) {
                                        Text(
                                            text = "POD SKU: ${item.qikinkSkuMapping}",
                                            style = VeyloraMonoSm,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(formatInr(item.unitPriceInr * item.quantity), style = VeyloraMonoMd)
                            }
                        }
                    }
                }

                // Financial Breakdown + Payment + Shipping + Courier Info
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(20.dp)) {
                        Text("PAYMENT, SHIPPING & TOTALS", style = MaterialTheme.typography.headlineSmall)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        DetailLedgerRow("Subtotal", formatInr(order.subtotalInr))
                        DetailLedgerRow(
                            label = if (order.promoCode.isNotBlank()) "Discount (${order.promoCode})" else "Discounts Applied",
                            value = if (order.discountInr > 0) "-${formatInr(order.discountInr)}" else "₹0"
                        )
                        DetailLedgerRow("Shipping Charges", if (order.shippingInr == 0.0) "FREE" else formatInr(order.shippingInr))
                        DetailLedgerRow("Taxes (GST)", formatInr(order.taxInr))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = if (paymentEnum == PaymentStatus.PAID) "Amount Paid" else "Order Total",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(formatInr(order.totalInr), style = VeyloraMonoMd.copy(fontWeight = FontWeight.Bold))
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        DetailLedgerRow("Payment Method", "${order.paymentMethod}${if (order.upiApp.isNotBlank()) " (${order.upiApp})" else ""}")
                        DetailLedgerRow("Payment Status", paymentEnum.label)
                        if (order.paymentReference.isNotBlank()) {
                            DetailLedgerRow("Payment Reference", order.paymentReference)
                        }
                        DetailLedgerRow("Fulfilment Status", fulfillmentEnum.label)
                        DetailLedgerRow("Qikink Sync", order.qikinkSyncStatus)
                        if (order.courierName.isNotBlank()) {
                            DetailLedgerRow("Courier Name", order.courierName)
                        }
                        if (order.trackingNumber.isNotBlank()) {
                            DetailLedgerRow("Tracking Number", order.trackingNumber)
                        }
                        if (order.deliveredAt != null) {
                            DetailLedgerRow("Actual Delivery Time", formatOrderTimestamp(order.deliveredAt))
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text("SHIPPING DESTINATION", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${order.customerName}\n${order.streetAddress}\n${order.city}, ${order.stateName} - ${order.pinCode}\n${order.customerPhone} · ${order.customerEmail}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (order.deliveryInstructions.isNotBlank()) {
                            Text("Instructions: ${order.deliveryInstructions}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                // Event History Logs
                if (order.statusHistory.isNotEmpty() || order.paymentEvents.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(20.dp)) {
                            Text("STATUS & PAYMENT HISTORY", style = MaterialTheme.typography.titleMedium)
                            order.statusHistory.forEach { ev ->
                                Text(
                                    text = "• [${formatOrderTimestamp(ev.occurredAt)}] ${ev.label}: ${ev.note}",
                                    style = VeyloraMonoSm,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            order.paymentEvents.forEach { ev ->
                                Text(
                                    text = "• [${formatOrderTimestamp(ev.occurredAt)}] PAYMENT (${ev.method}): ${ev.note} (${ev.reference})",
                                    style = VeyloraMonoSm,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (order.paymentStatus == PaymentStatus.PENDING_VERIFICATION.name) {
                    OutlinedButton(
                        onClick = { onCancelPendingOrder(order.id) },
                        shape = MaterialTheme.shapes.extraSmall,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("detail_cancel_order_${order.orderNumber}")
                    ) {
                        Text("CANCEL PENDING ORDER", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                    }
                }

                Spacer(modifier = Modifier.padding(bottom = 12.dp))
            }
        }
    }
}

@Composable
private fun DetailLedgerRow(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurface)
    }
}
