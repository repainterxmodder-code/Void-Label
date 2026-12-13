package com.example.payment

import com.example.model.PaymentMethod
import com.example.model.UpiApp
import java.net.URLEncoder
import java.util.Locale

/**
 * Payment gateway abstraction for Indian checkout (UPI, Cards, COD).
 * Supports direct UPI intent links (e.g., FamApp / GPay / PhonePe / Paytm) and hosted card links,
 * while never fabricating PAID states or collecting raw card PAN/CVV.
 */
data class PaymentProviderCapabilities(
    val upiProviderConfigured: Boolean = false,
    val cardGatewayConfigured: Boolean = false,
    val applePaySupported: Boolean = false,
    val providerDisplayName: String = "UPI Direct & Hosted Card Link"
)

sealed interface PaymentInitiationResult {
    data class CodConfirmedPendingCollection(val reference: String) : PaymentInitiationResult
    data class AwaitingProviderVerification(
        val reference: String,
        val message: String
    ) : PaymentInitiationResult
    data class Failed(val message: String) : PaymentInitiationResult
    data class Cancelled(val message: String) : PaymentInitiationResult
}

class PaymentGateway {
    val capabilities = PaymentProviderCapabilities(
        upiProviderConfigured = false,
        cardGatewayConfigured = false,
        applePaySupported = false
    )

    fun availableMethods(
        codEnabledByAdmin: Boolean,
        cardEnabledByAdmin: Boolean = true
    ): List<PaymentMethod> {
        val list = mutableListOf(PaymentMethod.UPI)
        if (cardEnabledByAdmin) {
            list.add(PaymentMethod.CARD)
        }
        if (codEnabledByAdmin) {
            list.add(PaymentMethod.COD)
        }
        return list
    }

    fun buildUpiDeepLink(
        upiId: String,
        payeeName: String,
        amountInr: Double,
        orderNote: String = "THE VOID LABEL"
    ): String {
        val cleanUpi = upiId.trim()
        if (cleanUpi.isEmpty()) return ""
        val cleanName = payeeName.trim().ifBlank { "NorthStar Devs" }
        val amountStr = String.format(Locale.US, "%.2f", amountInr.coerceAtLeast(1.0))
        val cleanNote = orderNote.trim().ifBlank { "THE VOID LABEL" }.take(50)
        fun enc(v: String): String = URLEncoder.encode(v, "UTF-8").replace("+", "%20")
        return "upi://pay?pa=${enc(cleanUpi)}&pn=${enc(cleanName)}&am=${enc(amountStr)}&cu=INR&tn=${enc(cleanNote)}"
    }

    fun initiateCheckout(
        method: PaymentMethod,
        upiApp: UpiApp?,
        codEnabledByAdmin: Boolean,
        orderNumber: String,
        merchantUpiId: String = "",
        merchantPayeeName: String = "NorthStar Devs",
        cardPaymentLinkUrl: String = "",
        userPaymentReference: String = ""
    ): PaymentInitiationResult {
        val customRef = userPaymentReference.trim().take(128)
        return when (method) {
            PaymentMethod.COD -> {
                if (!codEnabledByAdmin) {
                    PaymentInitiationResult.Failed("Cash on Delivery is currently disabled by store administration.")
                } else {
                    PaymentInitiationResult.CodConfirmedPendingCollection(
                        reference = "COD-$orderNumber"
                    )
                }
            }
            PaymentMethod.UPI -> {
                val appLabel = upiApp?.displayName ?: "UPI"
                val ref = customRef.ifBlank { "UPI-PENDING-$orderNumber" }
                val message = if (merchantUpiId.isNotBlank()) {
                    val payee = merchantPayeeName.trim().ifBlank { "NorthStar Devs" }
                    if (customRef.isNotBlank()) {
                        "Order $orderNumber placed with $appLabel UTR ($customRef) to $payee. Verification pending before fulfilment."
                    } else {
                        "Order $orderNumber saved for $appLabel payment to $payee ($merchantUpiId). Saved as Pending Verification until payment is confirmed."
                    }
                } else {
                    "$appLabel order saved as Pending Verification until store UPI confirmation."
                }
                PaymentInitiationResult.AwaitingProviderVerification(
                    reference = ref,
                    message = message
                )
            }
            PaymentMethod.CARD -> {
                val ref = customRef.ifBlank { "CARD-PENDING-$orderNumber" }
                val message = if (cardPaymentLinkUrl.trim().startsWith("http", ignoreCase = true)) {
                    "Order $orderNumber saved with hosted card checkout. Reference: $ref (Pending Verification)."
                } else {
                    "Card order $orderNumber saved as Pending Verification. Raw card numbers are never collected in the app."
                }
                PaymentInitiationResult.AwaitingProviderVerification(
                    reference = ref,
                    message = message
                )
            }
        }
    }
}

