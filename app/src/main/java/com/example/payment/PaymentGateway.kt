package com.example.payment

import com.example.model.PaymentMethod
import com.example.model.UpiApp

/**
 * Payment gateway abstraction for Indian checkout (UPI, Cards, COD).
 * Apple Pay is omitted gracefully on Android / unsupported Indian merchant configurations.
 * Never fabricates PAID states or stores raw card PAN/CVV.
 */
data class PaymentProviderCapabilities(
    val upiProviderConfigured: Boolean = false,
    val cardGatewayConfigured: Boolean = false,
    val applePaySupported: Boolean = false,
    val providerDisplayName: String = "Razorpay / Cashfree (Credentials Required)"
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

    fun availableMethods(codEnabledByAdmin: Boolean): List<PaymentMethod> {
        val list = mutableListOf(PaymentMethod.UPI, PaymentMethod.CARD)
        if (codEnabledByAdmin) {
            list.add(PaymentMethod.COD)
        }
        return list
    }

    fun initiateCheckout(
        method: PaymentMethod,
        upiApp: UpiApp?,
        codEnabledByAdmin: Boolean,
        orderNumber: String
    ): PaymentInitiationResult {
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
                PaymentInitiationResult.AwaitingProviderVerification(
                    reference = "UPI-PENDING-$orderNumber",
                    message = "$appLabel checkout requires verified payment-provider merchant credentials and webhook verification before marking the order Paid. Order saved as Pending Verification."
                )
            }
            PaymentMethod.CARD -> {
                PaymentInitiationResult.AwaitingProviderVerification(
                    reference = "CARD-PENDING-$orderNumber",
                    message = "Hosted card checkout (Visa / Mastercard / RuPay) requires verified merchant credentials. Raw card numbers and CVV are never collected or stored in the app. Order saved as Pending Verification."
                )
            }
        }
    }
}
