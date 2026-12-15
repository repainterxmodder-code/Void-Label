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
                if (merchantUpiId.isBlank()) {
                    return PaymentInitiationResult.Failed(
                        "UPI checkout is temporarily unavailable because the store UPI ID is not configured yet in Admin Settings."
                    )
                }
                val cleanRef = customRef.replace(Regex("\\s+"), "")
                val looksLikeDummy = Regex("^([a-zA-Z0-9])\\1+$").matches(cleanRef) ||
                    cleanRef.startsWith("01234567") ||
                    cleanRef.startsWith("12345678") ||
                    cleanRef.startsWith("98765432")
                if (!Regex("^[A-Za-z0-9]{10,35}$").matches(cleanRef) || looksLikeDummy) {
                    return PaymentInitiationResult.Failed(
                        "Complete UPI payment first and enter your genuine 12-digit UTR / Transaction ID from your UPI app."
                    )
                }
                val appLabel = upiApp?.displayName ?: "UPI"
                val payee = merchantPayeeName.trim().ifBlank { "NorthStar Devs" }
                PaymentInitiationResult.AwaitingProviderVerification(
                    reference = cleanRef,
                    message = "Order $orderNumber placed with $appLabel UTR ($cleanRef) to $payee. Verification pending before fulfilment."
                )
            }
            PaymentMethod.CARD -> {
                val cleanUrl = cardPaymentLinkUrl.trim()
                val hasSafeCardUrl = cleanUrl.startsWith("http://", ignoreCase = true) ||
                    cleanUrl.startsWith("https://", ignoreCase = true)
                if (!hasSafeCardUrl) {
                    return PaymentInitiationResult.Failed(
                        "Online card checkout link is not linked yet in Admin Settings. Please pay via UPI or Cash on Delivery."
                    )
                }
                if (!Regex("^[A-Za-z0-9_-]{6,64}$").matches(customRef)) {
                    return PaymentInitiationResult.Failed(
                        "Complete card payment on the hosted checkout page first and enter your Payment / Receipt ID."
                    )
                }
                PaymentInitiationResult.AwaitingProviderVerification(
                    reference = customRef,
                    message = "Order $orderNumber placed with hosted card receipt ($customRef). Verification pending before fulfilment."
                )
            }
        }
    }
}

