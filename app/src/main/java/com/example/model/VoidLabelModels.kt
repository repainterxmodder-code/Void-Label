package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class StoreConfig(
    @DocumentId val id: String = "main",
    val announcementText: String = "AW26 DROP · BUILT FOR THE UNSEEN · FREE PAN-INDIA SHIPPING",
    val announcementActive: Boolean = true,
    val heroHeadline: String = "BUILT FOR THE UNSEEN.",
    val heroSubheadline: String = "Streetwear without boundaries.",
    val storyHeadline: String = "ENGINEERED IN SILENCE. WORN IN THE VOID.",
    val storyBody: String = "THE VOID LABEL crafts architectural Indian streetwear in heavyweight combed cottons and structured brushed fleece. Every silhouette is cut for permanence, restraint, and movement without noise.",
    val codEnabled: Boolean = false,
    val merchantUpiId: String = "",
    val merchantPayeeName: String = "NorthStar Devs",
    val cardPaymentLinkUrl: String = "",
    val cardCheckoutEnabled: Boolean = true,
    val shippingFeeInr: Double = 0.0,
    val freeShippingThresholdInr: Double = 0.0,
    val taxRatePercent: Double = 12.0,
    val supportEmailPlaceholder: String = "concierge@thevoidlabel.in (Owner placeholder)",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoreCollection(
    @DocumentId val id: String = "",
    val name: String = "",
    val slug: String = "",
    val description: String = "",
    val displayOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SizeMeasurementRow(
    val size: String = "",
    val chestIn: String = "",
    val shoulderIn: String = "",
    val lengthIn: String = "",
    val sleeveIn: String = "",
    val waistIn: String = "",
    val outseamIn: String = ""
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val name: String = "",
    val category: String = "",
    val description: String = "",
    val fitType: String = "",
    val fitNote: String = "",
    val sizeChartSource: String = "",
    val sizeMeasurements: List<SizeMeasurementRow> = emptyList(),
    val priceInr: Double = 0.0,
    val compareAtPriceInr: Double? = null,
    val colors: List<String> = emptyList(),
    val colorImages: Map<String, List<String>> = emptyMap(),
    val sizes: List<String> = emptyList(),
    val stockCount: Long = 0L,
    val imageUrls: List<String> = emptyList(),
    val fallbackKey: String = "none",
    val featured: Boolean = false,
    val newArrival: Boolean = false,
    val popularityScore: Long = 0L,
    val qikinkSkuPrefix: String = "",
    val qikinkDesignId: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedAddress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "Home",
    val fullName: String = "",
    val phone: String = "",
    val streetAddress: String = "",
    val city: String = "",
    val stateName: String = "",
    val pinCode: String = "",
    val deliveryInstructions: String = "",
    val defaultAddress: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CartItemRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val productName: String = "",
    val category: String = "",
    val selectedSize: String = "M",
    val selectedColor: String = "Obsidian",
    val unitPriceInr: Double = 0.0,
    val quantity: Long = 1L,
    val imageUrl: String? = null,
    val fallbackKey: String = "hoodie",
    val qikinkSku: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val lineTotalInr: Double get() = unitPriceInr * quantity
}

@Keep
@IgnoreExtraProperties
data class WishlistItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val productName: String = "",
    val priceInr: Double = 0.0,
    val imageUrl: String? = null,
    val fallbackKey: String = "hoodie",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderLineItem(
    val productId: String = "",
    val productName: String = "",
    val selectedSize: String = "",
    val selectedColor: String = "",
    val quantity: Long = 1L,
    val unitPriceInr: Double = 0.0,
    val imageUrl: String? = null,
    val fallbackKey: String = "hoodie",
    val qikinkSkuMapping: String = "",
    val qikinkDesignMapping: String = ""
)

@Keep
@IgnoreExtraProperties
data class OrderStatusEvent(
    val status: String = "",
    val label: String = "",
    val note: String = "",
    val actorUid: String = "",
    val occurredAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentEvent(
    val status: String = "",
    val method: String = "",
    val reference: String = "",
    val note: String = "",
    val occurredAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderNumber: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val customerPhone: String = "",
    val streetAddress: String = "",
    val city: String = "",
    val stateName: String = "",
    val pinCode: String = "",
    val deliveryInstructions: String = "",
    val items: List<OrderLineItem> = emptyList(),
    val subtotalInr: Double = 0.0,
    val shippingInr: Double = 0.0,
    val taxInr: Double = 0.0,
    val discountInr: Double = 0.0,
    val promoCode: String = "",
    val totalInr: Double = 0.0,
    val paymentMethod: String = PaymentMethod.UPI.name,
    val upiApp: String = "",
    val paymentStatus: String = PaymentStatus.PENDING_VERIFICATION.name,
    val paymentReference: String = "",
    val fulfillmentStatus: String = FulfillmentStatus.ORDER_CONFIRMED.name,
    val qikinkSyncStatus: String = QikinkSyncStatus.NOT_SUBMITTED.name,
    val courierName: String = "",
    val trackingNumber: String = "",
    val idempotencyKey: String = "",
    val paymentVerifiedAt: Timestamp? = null,
    val submittedToFulfilmentAt: Timestamp? = null,
    val inProductionAt: Timestamp? = null,
    val shippedAt: Timestamp? = null,
    val outForDeliveryAt: Timestamp? = null,
    val deliveredAt: Timestamp? = null,
    val statusHistory: List<OrderStatusEvent> = emptyList(),
    val paymentEvents: List<PaymentEvent> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminOwnerRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val role: String = "OWNER",
    val recoveryHint: String = "Recover primary Google owner account at accounts.google.com/signin/recovery or re-bind owner UID in Firebase Console admins/{uid}.",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminAuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val targetType: String = "",
    val targetId: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NewsletterSubscriber(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class PaymentMethod(val title: String, val subtitle: String) {
    UPI("UPI", "Google Pay, PhonePe, Paytm, FamApp"),
    CARD("Credit / Debit Card", "Visa, Mastercard, RuPay via hosted gateway"),
    COD("Cash on Delivery", "Enabled only when admin & POD fulfilment support COD")
}

enum class UpiApp(val displayName: String) {
    GPAY("Google Pay"),
    PHONEPE("PhonePe"),
    PAYTM("Paytm"),
    FAMAPP("FamApp")
}

enum class PaymentStatus(val label: String) {
    PENDING_VERIFICATION("Pending Verification"),
    COD_PENDING("COD Pending Collection"),
    PAID("Payment Confirmed"),
    FAILED("Payment Failed"),
    CANCELLED("Payment Cancelled"),
    REFUNDED("Refunded")
}

enum class FulfillmentStatus(val label: String, val stepIndex: Int) {
    ORDER_CONFIRMED("Order placed", 0),
    PAYMENT_VERIFIED("Payment confirmed", 1),
    SUBMITTED_TO_FULFILMENT("Submitted to fulfilment", 2),
    IN_PRODUCTION("In production", 3),
    SHIPPED("Shipped", 4),
    OUT_FOR_DELIVERY("Out for delivery", 5),
    DELIVERED("Delivered", 6),
    CANCELLED("Cancelled", -1)
}

enum class QikinkSyncStatus(val label: String) {
    NOT_SUBMITTED("Not Submitted (Awaiting API Credentials)"),
    QUEUED("Queued for Qikink"),
    FAILED("Sync Failed")
}

enum class ProductSortOption(val label: String) {
    NEWEST("Newest"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    POPULARITY("Popularity")
}
