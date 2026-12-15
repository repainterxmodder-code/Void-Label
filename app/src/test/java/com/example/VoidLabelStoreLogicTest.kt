package com.example

import com.example.data.GuestSessionStore
import com.example.data.VoidLabelSeedData
import com.example.fulfillment.QikinkFulfillmentAdapter
import com.example.fulfillment.QikinkSubmissionResult
import com.example.model.FulfillmentStatus
import com.example.model.OrderRecord
import com.example.model.PaymentMethod
import com.example.model.PaymentStatus
import com.example.model.Product
import com.example.model.ProductCatalogResolver
import com.example.model.UpiApp
import com.example.payment.PaymentGateway
import com.example.payment.PaymentInitiationResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VoidLabelStoreLogicTest {

    @Test
    fun paymentGateway_neverFakesPaidAndRespectsAdminCodToggle() {
        val gateway = PaymentGateway()

        assertFalse(gateway.capabilities.applePaySupported)
        assertEquals(listOf(PaymentMethod.UPI, PaymentMethod.CARD), gateway.availableMethods(codEnabledByAdmin = false))
        assertEquals(
            listOf(PaymentMethod.UPI, PaymentMethod.CARD, PaymentMethod.COD),
            gateway.availableMethods(codEnabledByAdmin = true)
        )

        val codDisabledResult = gateway.initiateCheckout(
            method = PaymentMethod.COD,
            upiApp = null,
            codEnabledByAdmin = false,
            orderNumber = "TVL-1001"
        )
        assertTrue(codDisabledResult is PaymentInitiationResult.Failed)

        val codEnabledResult = gateway.initiateCheckout(
            method = PaymentMethod.COD,
            upiApp = null,
            codEnabledByAdmin = true,
            orderNumber = "TVL-1002"
        )
        assertTrue(codEnabledResult is PaymentInitiationResult.CodConfirmedPendingCollection)

        val upiMissingConfig = gateway.initiateCheckout(
            method = PaymentMethod.UPI,
            upiApp = UpiApp.FAMAPP,
            codEnabledByAdmin = true,
            orderNumber = "TVL-1003",
            merchantUpiId = "",
            userPaymentReference = "432198765432"
        )
        assertTrue(upiMissingConfig is PaymentInitiationResult.Failed)

        val upiMissingUtr = gateway.initiateCheckout(
            method = PaymentMethod.UPI,
            upiApp = UpiApp.FAMAPP,
            codEnabledByAdmin = true,
            orderNumber = "TVL-1003",
            merchantUpiId = "northstardevs@fam",
            userPaymentReference = ""
        )
        assertTrue(upiMissingUtr is PaymentInitiationResult.Failed)

        val upiResult = gateway.initiateCheckout(
            method = PaymentMethod.UPI,
            upiApp = UpiApp.FAMAPP,
            codEnabledByAdmin = true,
            orderNumber = "TVL-1003",
            merchantUpiId = "northstardevs@fam",
            merchantPayeeName = "NorthStar Devs",
            userPaymentReference = "432198765432"
        )
        assertTrue(upiResult is PaymentInitiationResult.AwaitingProviderVerification)
        assertEquals("432198765432", (upiResult as PaymentInitiationResult.AwaitingProviderVerification).reference)

        val cardMissingLink = gateway.initiateCheckout(
            method = PaymentMethod.CARD,
            upiApp = null,
            codEnabledByAdmin = true,
            orderNumber = "TVL-1004",
            cardPaymentLinkUrl = "",
            userPaymentReference = "pay_123456"
        )
        assertTrue(cardMissingLink is PaymentInitiationResult.Failed)

        val cardMissingRef = gateway.initiateCheckout(
            method = PaymentMethod.CARD,
            upiApp = null,
            codEnabledByAdmin = true,
            orderNumber = "TVL-1004",
            cardPaymentLinkUrl = "https://rzp.io/l/thevoidlabel",
            userPaymentReference = ""
        )
        assertTrue(cardMissingRef is PaymentInitiationResult.Failed)

        val cardValidResult = gateway.initiateCheckout(
            method = PaymentMethod.CARD,
            upiApp = null,
            codEnabledByAdmin = true,
            orderNumber = "TVL-1004",
            cardPaymentLinkUrl = "https://rzp.io/l/thevoidlabel",
            userPaymentReference = "pay_Px12345678"
        )
        assertTrue(cardValidResult is PaymentInitiationResult.AwaitingProviderVerification)
        assertEquals("pay_Px12345678", (cardValidResult as PaymentInitiationResult.AwaitingProviderVerification).reference)

        val deepLink = gateway.buildUpiDeepLink(
            upiId = "northstardevs@fam",
            payeeName = "NorthStar Devs",
            amountInr = 1999.0,
            orderNote = "THE VOID LABEL"
        )
        assertTrue(deepLink.startsWith("upi://pay?"))
        assertTrue(deepLink.contains("pa=northstardevs%40fam"))
        assertTrue(deepLink.contains("pn=NorthStar%20Devs"))
        assertTrue(deepLink.contains("am=1999.00"))
        assertTrue(deepLink.contains("cu=INR"))
    }

    @Test
    fun qikinkAdapter_buildsVariantSkuAndRejectsUnverifiedOrders() = runBlocking {
        val adapter = QikinkFulfillmentAdapter()
        assertFalse(adapter.isConfigured)

        val product = Product(
            id = "prod_hoodie_01",
            name = "Obsidian Heavyweight Hoodie",
            qikinkSkuPrefix = "TVL-HD-480"
        )
        assertEquals("TVL-HD-480-OBS-XL", adapter.buildVariantSku(product, size = "XL", color = "Obsidian"))

        val pendingOrder = OrderRecord(
            orderNumber = "TVL-2001",
            paymentStatus = PaymentStatus.PENDING_VERIFICATION.name,
            fulfillmentStatus = FulfillmentStatus.ORDER_CONFIRMED.name
        )
        assertTrue(adapter.submitVerifiedOrder(pendingOrder) is QikinkSubmissionResult.Rejected)

        val verifiedOrder = pendingOrder.copy(
            paymentStatus = PaymentStatus.PAID.name,
            idempotencyKey = "idem-123"
        )
        assertTrue(adapter.submitVerifiedOrder(verifiedOrder) is QikinkSubmissionResult.NotConfigured)
    }

    @Test
    fun fulfillmentTimeline_containsAllSevenRequiredMilestonesInOrder() {
        val timeline = listOf(
            FulfillmentStatus.ORDER_CONFIRMED,
            FulfillmentStatus.PAYMENT_VERIFIED,
            FulfillmentStatus.SUBMITTED_TO_FULFILMENT,
            FulfillmentStatus.IN_PRODUCTION,
            FulfillmentStatus.SHIPPED,
            FulfillmentStatus.OUT_FOR_DELIVERY,
            FulfillmentStatus.DELIVERED
        )
        assertEquals(7, timeline.size)
        assertEquals("Order placed", timeline.first().label)
        assertEquals("Payment confirmed", timeline[1].label)
        assertEquals("Submitted to fulfilment", timeline[2].label)
        assertEquals("In production", timeline[3].label)
        assertEquals("Shipped", timeline[4].label)
        assertEquals("Out for delivery", timeline[5].label)
        assertEquals("Delivered", timeline.last().label)
    }

    @Test
    fun verifiedRevenue_excludesPendingCancelledAndRefundedOrders() {
        val orders = listOf(
            OrderRecord(id = "1", orderNumber = "TVL-1", paymentStatus = PaymentStatus.PAID.name, totalInr = 3499.0),
            OrderRecord(id = "2", orderNumber = "TVL-2", paymentStatus = PaymentStatus.PENDING_VERIFICATION.name, totalInr = 2500.0),
            OrderRecord(id = "3", orderNumber = "TVL-3", paymentStatus = PaymentStatus.COD_PENDING.name, totalInr = 1999.0),
            OrderRecord(id = "4", orderNumber = "TVL-4", paymentStatus = PaymentStatus.PAID.name, totalInr = 4999.0),
            OrderRecord(id = "5", orderNumber = "TVL-5", paymentStatus = PaymentStatus.CANCELLED.name, totalInr = 1200.0),
            OrderRecord(id = "6", orderNumber = "TVL-6", paymentStatus = PaymentStatus.REFUNDED.name, totalInr = 2999.0)
        )
        val verifiedRevenue = orders
            .filter { it.paymentStatus == PaymentStatus.PAID.name }
            .sumOf { it.totalInr }

        assertEquals(8498.0, verifiedRevenue, 0.001)
    }

    @Test
    fun productCatalogResolver_usesDistinctCategoryMatchedDrawablesAndCleanPlaceholders() {
        val products = VoidLabelSeedData.defaultProducts.map { it.second }
        val resolvedDrawables = products.map { product ->
            val primaryColor = ProductCatalogResolver.orderedColorsForProduct(product).first()
            val media = ProductCatalogResolver.resolveMedia(product, selectedColor = primaryColor)
            assertTrue("Expected verified primary image for ${product.id}", media.hasVerifiedImage)
            assertTrue(media.matchesSelectedColor)
            val drawableRes = media.galleryItems.firstOrNull()?.drawableRes
            assertNotNull("Expected matched studio drawable for ${product.id}", drawableRes)
            drawableRes!!
        }

        // Every one of the 8 default products has its own distinct product-specific visual
        assertEquals(8, resolvedDrawables.toSet().size)

        // Flagship garments expose Front, Back, and Detail multi-view studio galleries
        val hoodie = products.first { it.id == "unseen-heavy-hoodie" }
        val hoodieMedia = ProductCatalogResolver.resolveMedia(hoodie, selectedColor = "Obsidian")
        assertEquals(3, hoodieMedia.galleryItems.size)
        assertEquals(3, hoodieMedia.galleryItems.mapNotNull { it.drawableRes }.toSet().size)
        assertTrue(hoodieMedia.galleryItems[0].caption.contains("FRONT VIEW"))
        assertTrue(hoodieMedia.galleryItems[1].caption.contains("BACK VIEW"))
        assertTrue(hoodieMedia.galleryItems[2].caption.contains("FABRIC DETAIL"))

        val graphicTee = products.first { it.id == "monolith-graphic-tee" }
        val teeMedia = ProductCatalogResolver.resolveMedia(graphicTee, selectedColor = "Obsidian")
        assertEquals(2, teeMedia.galleryItems.size)
        assertTrue(teeMedia.galleryItems[0].caption.contains("FRONT VIEW"))
        assertTrue(teeMedia.galleryItems[1].caption.contains("BACK PRINT DETAIL"))

        val trousers = products.first { it.id == "pleated-wide-trouser" }
        val trouserMedia = ProductCatalogResolver.resolveMedia(trousers, selectedColor = "Obsidian")
        assertEquals(2, trouserMedia.galleryItems.size)

        // Unphotographed secondary colour triggers a clean placeholder rather than showing wrong colourway
        val alternateMedia = ProductCatalogResolver.resolveMedia(hoodie, selectedColor = "Charcoal")
        assertFalse(alternateMedia.hasVerifiedImage)
        assertFalse(alternateMedia.matchesSelectedColor)
        assertTrue(alternateMedia.galleryItems.isEmpty())

        // New admin product without uploaded photos or matched key must show clean placeholder (never hero or sweatshirt)
        val unphotographedProduct = Product(
            id = "custom-cargo-short",
            name = "Custom Cargo Short",
            category = "Pants & Joggers",
            colors = listOf("Olive"),
            fallbackKey = "none"
        )
        val missingMedia = ProductCatalogResolver.resolveMedia(unphotographedProduct, selectedColor = "Olive")
        assertFalse(missingMedia.hasVerifiedImage)
        assertNull(ProductCatalogResolver.matchedDrawableForKey("none", "Hoodies", "custom-cargo-short"))
        assertNull(ProductCatalogResolver.matchedDrawableForKey("sweatshirt", "Basic T-shirts", "custom-new-tee"))
    }

    @Test
    fun productCatalogResolver_providesDistinctCategorySizeGuidesWithoutInventedMeasurements() {
        val products = VoidLabelSeedData.defaultProducts.associate { it.first to it.second }

        val basicTeeGuide = ProductCatalogResolver.resolveSizeGuide(products.getValue("core-heavy-basic-tee"))
        assertEquals("Regular Fit", basicTeeGuide.fitType)
        assertTrue(basicTeeGuide.isSupplierSpecAvailable)
        assertEquals(listOf("SIZE", "CHEST", "SHOULDER", "LENGTH", "SLEEVE"), basicTeeGuide.measurementHeaders)
        assertEquals("38\"", basicTeeGuide.rows.first { it.size == "S" }.chestIn)

        val oversizedTeeGuide = ProductCatalogResolver.resolveSizeGuide(products.getValue("void-oversized-drop-tee"))
        assertEquals("Oversized Fit", oversizedTeeGuide.fitType)
        assertTrue(oversizedTeeGuide.isSupplierSpecAvailable)
        assertEquals(listOf("SIZE", "CHEST", "SHOULDER", "LENGTH"), oversizedTeeGuide.measurementHeaders)
        assertEquals("42\"", oversizedTeeGuide.rows.first { it.size == "S" }.chestIn)

        val hoodieGuide = ProductCatalogResolver.resolveSizeGuide(products.getValue("unseen-heavy-hoodie"))
        assertEquals("Oversized Fit", hoodieGuide.fitType)
        assertEquals(listOf("SIZE", "CHEST", "LENGTH"), hoodieGuide.measurementHeaders)
        assertEquals("28\"", hoodieGuide.rows.first { it.size == "M" }.lengthIn)

        val pantsGuide = ProductCatalogResolver.resolveSizeGuide(products.getValue("pleated-wide-trouser"))
        assertEquals("Tailored Wide Fit", pantsGuide.fitType)
        assertEquals(listOf("SIZE", "WAIST", "OUTSEAM"), pantsGuide.measurementHeaders)
        assertEquals("30\"", pantsGuide.rows.first { it.size == "S" }.waistIn)

        // Custom cut-and-sew knitwear & wool overshirt must NOT fabricate supplier numbers
        val sweaterGuide = ProductCatalogResolver.resolveSizeGuide(products.getValue("ribbed-merino-knit"))
        assertEquals("Boxy Cropped Fit", sweaterGuide.fitType)
        assertFalse(sweaterGuide.isSupplierSpecAvailable)
        assertTrue(sweaterGuide.rows.isEmpty())

        val overshirtGuide = ProductCatalogResolver.resolveSizeGuide(products.getValue("brushed-wool-overshirt"))
        assertEquals("Relaxed Layering Fit", overshirtGuide.fitType)
        assertFalse(overshirtGuide.isSupplierSpecAvailable)
        assertTrue(overshirtGuide.rows.isEmpty())
    }

    @Test
    fun guestSessionStore_preservesCartVariantsWishlistPromoAndCheckoutRedirect() {
        val store = GuestSessionStore()
        val products = VoidLabelSeedData.defaultProducts.associate { it.first to it.second }
        val hoodie = products.getValue("unseen-heavy-hoodie")
        val tee = products.getValue("void-oversized-drop-tee")

        // Guest adds items, adjusts quantities, saves wishlist, and applies promo without logging in
        store.addToCart(hoodie, size = "L", color = "Obsidian", quantityToAdd = 1L, qikinkSku = "TVL-HD-520-OBS-L")
        store.addToCart(tee, size = "M", color = "Stone", quantityToAdd = 2L, qikinkSku = "TVL-OT-280-STO-M")
        store.updateCartQuantity(store.cartItems.value.first().id, 2L)
        store.toggleWishlist(hoodie, currentlyWishlisted = false)
        store.setPromoState("VOID10", "VOID10")
        store.setPendingPostAuthRoute(VoidRoutes.CHECKOUT)

        val payload = store.snapshotForAccountMerge()
        assertEquals(2, payload.cartItems.size)
        assertEquals(2L, payload.cartItems.first { it.productId == hoodie.id }.quantity)
        assertEquals("Obsidian", payload.cartItems.first { it.productId == hoodie.id }.selectedColor)
        assertEquals("L", payload.cartItems.first { it.productId == hoodie.id }.selectedSize)
        assertEquals(2L, payload.cartItems.first { it.productId == tee.id }.quantity)
        assertEquals("Stone", payload.cartItems.first { it.productId == tee.id }.selectedColor)
        assertEquals(1, payload.wishlistItems.size)
        assertEquals("VOID10", payload.appliedPromoCode)

        // Post-auth redirect consumes route exactly once
        assertEquals(VoidRoutes.CHECKOUT, store.consumePendingPostAuthRoute())
        assertNull(store.consumePendingPostAuthRoute())

        // Clearing after account sync empties guest storage cleanly
        store.clearCartWishlistPromoAfterSync()
        assertTrue(store.cartItems.value.isEmpty())
        assertTrue(store.wishlistItems.value.isEmpty())
        assertNull(store.appliedPromoCode.value)
    }
}
