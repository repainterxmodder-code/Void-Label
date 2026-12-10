package com.example.fulfillment

import com.example.model.OrderRecord
import com.example.model.PaymentStatus
import com.example.model.Product

/**
 * Print-on-Demand (Qikink) integration contract.
 * Intentionally unconfigured until official Qikink merchant credentials, webhook secrets,
 * and endpoint base URLs are supplied by the store owner.
 */
data class QikinkSkuMapping(
    val internalProductId: String,
    val selectedSize: String,
    val selectedColor: String,
    val qikinkSku: String,
    val designId: String
)

data class QikinkOrderSubmissionRequest(
    val idempotencyKey: String,
    val orderNumber: String,
    val recipientName: String,
    val phone: String,
    val streetAddress: String,
    val city: String,
    val stateName: String,
    val pinCode: String,
    val isCod: Boolean,
    val lineItems: List<QikinkSkuMapping>
)

sealed interface QikinkSubmissionResult {
    data class NotConfigured(val reason: String) : QikinkSubmissionResult
    data class Rejected(val reason: String) : QikinkSubmissionResult
    data class Queued(val externalOrderRef: String) : QikinkSubmissionResult
}

interface FulfillmentProvider {
    val providerName: String
    val isConfigured: Boolean

    fun buildVariantSku(product: Product, size: String, color: String): String

    suspend fun submitVerifiedOrder(order: OrderRecord): QikinkSubmissionResult
}

class QikinkFulfillmentAdapter : FulfillmentProvider {
    override val providerName: String = "Qikink Print-on-Demand"
    override val isConfigured: Boolean = false

    override fun buildVariantSku(product: Product, size: String, color: String): String {
        val prefix = product.qikinkSkuPrefix.ifBlank { "TVL-${product.id.take(6).uppercase()}" }
        val colorCode = color.trim().take(3).uppercase()
        return "$prefix-$colorCode-${size.trim().uppercase()}"
    }

    override suspend fun submitVerifiedOrder(order: OrderRecord): QikinkSubmissionResult {
        val isEligible = order.paymentStatus == PaymentStatus.PAID.name ||
            order.paymentStatus == PaymentStatus.COD_PENDING.name
        if (!isEligible) {
            return QikinkSubmissionResult.Rejected(
                "Order ${order.orderNumber} cannot be submitted before payment verification or COD confirmation."
            )
        }
        return QikinkSubmissionResult.NotConfigured(
            "Qikink API credentials and merchant account are not connected yet. Order ${order.orderNumber} is mapped with idempotency key ${order.idempotencyKey} for manual or future API dispatch."
        )
    }
}
