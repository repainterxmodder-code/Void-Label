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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.OutlinedButton
import com.example.model.PaymentMethod
import com.example.model.SavedAddress
import com.example.model.UpiApp
import com.example.payment.PaymentGateway
import com.example.ui.components.VoidProductImage
import com.example.ui.components.VoidTextField
import com.example.ui.components.formatInr
import com.example.ui.theme.VeyloraMonoMd
import com.example.ui.theme.VeyloraMonoSm
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.CheckoutInputState
import com.example.viewmodel.StorefrontSnapshot
import java.util.Locale

@Composable
fun CheckoutScreen(
    snapshot: StorefrontSnapshot,
    checkoutInput: CheckoutInputState,
    paymentGateway: PaymentGateway,
    subtotalInr: Double,
    discountInr: Double,
    shippingInr: Double,
    taxInr: Double,
    totalInr: Double,
    isSubmitting: Boolean,
    onPrefillAddress: (SavedAddress) -> Unit,
    onUpdateForm: ((CheckoutInputState) -> CheckoutInputState) -> Unit,
    onPlaceOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val availableMethods = paymentGateway.availableMethods(
        codEnabledByAdmin = snapshot.config.codEnabled,
        cardEnabledByAdmin = snapshot.config.cardCheckoutEnabled
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val isWide = maxWidth >= 760.dp
        val isNarrow = maxWidth < 460.dp

        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier
                    .widthIn(max = 1360.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (isWide) 40.dp else 20.dp, vertical = 24.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("INDIA CHECKOUT · ENCRYPTED FLOW", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("CHECKOUT", style = MaterialTheme.typography.headlineLarge)
                }

                if (isWide) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(40.dp),
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CheckoutFormSection(
                            snapshot = snapshot,
                            checkoutInput = checkoutInput,
                            paymentGateway = paymentGateway,
                            availableMethods = availableMethods,
                            totalInr = totalInr,
                            isNarrow = false,
                            isSubmitting = isSubmitting,
                            onPrefillAddress = onPrefillAddress,
                            onUpdateForm = onUpdateForm,
                            onPlaceOrder = onPlaceOrder,
                            modifier = Modifier.weight(7f)
                        )
                        CheckoutSummaryAside(
                            snapshot = snapshot,
                            subtotalInr = subtotalInr,
                            discountInr = discountInr,
                            shippingInr = shippingInr,
                            taxInr = taxInr,
                            totalInr = totalInr,
                            modifier = Modifier.weight(5f)
                        )
                    }
                } else {
                    CheckoutSummaryAside(
                        snapshot = snapshot,
                        subtotalInr = subtotalInr,
                        discountInr = discountInr,
                        shippingInr = shippingInr,
                        taxInr = taxInr,
                        totalInr = totalInr,
                        modifier = Modifier.fillMaxWidth()
                    )
                    CheckoutFormSection(
                        snapshot = snapshot,
                        checkoutInput = checkoutInput,
                        paymentGateway = paymentGateway,
                        availableMethods = availableMethods,
                        totalInr = totalInr,
                        isNarrow = isNarrow,
                        isSubmitting = isSubmitting,
                        onPrefillAddress = onPrefillAddress,
                        onUpdateForm = onUpdateForm,
                        onPlaceOrder = onPlaceOrder,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun CheckoutSummaryAside(
    snapshot: StorefrontSnapshot,
    subtotalInr: Double,
    discountInr: Double,
    shippingInr: Double,
    taxInr: Double,
    totalInr: Double,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(20.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ORDER REVIEW", style = MaterialTheme.typography.headlineSmall)
                Text("${snapshot.cartItems.sumOf { it.quantity }} ITEMS", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            snapshot.cartItems.forEach { item ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 56.dp, height = 68.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.productName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${item.selectedColor} · ${item.selectedSize} · QTY ${item.quantity}".uppercase(Locale.US),
                            style = VeyloraMonoSm,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(formatInr(item.lineTotalInr), style = VeyloraMonoMd)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Subtotal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatInr(subtotalInr), style = VeyloraMonoMd)
            }
            if (discountInr > 0.0) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Discount", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("-${formatInr(discountInr)}", style = VeyloraMonoMd)
                }
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Shipping", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(if (shippingInr == 0.0) "FREE" else formatInr(shippingInr), style = VeyloraMonoMd)
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("GST (${snapshot.config.taxRatePercent.toInt()}%)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatInr(taxInr), style = VeyloraMonoMd)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Total Payable", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = formatInr(totalInr),
                    style = VeyloraMonoMd.copy(fontSize = MaterialTheme.typography.headlineSmall.fontSize, fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CheckoutFormSection(
    snapshot: StorefrontSnapshot,
    checkoutInput: CheckoutInputState,
    paymentGateway: PaymentGateway,
    availableMethods: List<PaymentMethod>,
    totalInr: Double,
    isNarrow: Boolean,
    isSubmitting: Boolean,
    onPrefillAddress: (SavedAddress) -> Unit,
    onUpdateForm: ((CheckoutInputState) -> CheckoutInputState) -> Unit,
    onPlaceOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    Column(verticalArrangement = Arrangement.spacedBy(24.dp), modifier = modifier) {
        if (snapshot.savedAddresses.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SAVED ADDRESSES", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(snapshot.savedAddresses, key = { it.id }) { addr ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.clickable { onPrefillAddress(addr) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(addr.label.uppercase(Locale.US), style = VeyloraMonoSm)
                                Text("${addr.city}, ${addr.pinCode}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        // 01 · Contact
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("01 · CUSTOMER DETAILS", style = MaterialTheme.typography.headlineSmall)
            VoidTextField(
                label = "Customer Name",
                value = checkoutInput.customerName,
                onValueChange = { v -> onUpdateForm { it.copy(customerName = v) } },
                placeholder = "Aarav Sharma",
                testTag = "checkout_name_input"
            )
            VoidTextField(
                label = "Email",
                value = checkoutInput.customerEmail,
                onValueChange = { v -> onUpdateForm { it.copy(customerEmail = v) } },
                leadingIcon = Icons.Outlined.Mail,
                keyboardType = KeyboardType.Email,
                testTag = "checkout_email_input"
            )
            VoidTextField(
                label = "Phone Number (India)",
                value = checkoutInput.customerPhone,
                onValueChange = { v -> onUpdateForm { it.copy(customerPhone = v) } },
                leadingIcon = Icons.Outlined.Phone,
                placeholder = "+91 98765 43210",
                keyboardType = KeyboardType.Phone,
                testTag = "checkout_phone_input"
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // 02 · Shipping Address
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("02 · SHIPPING ADDRESS", style = MaterialTheme.typography.headlineSmall)
            VoidTextField(
                label = "Street Address",
                value = checkoutInput.streetAddress,
                onValueChange = { v -> onUpdateForm { it.copy(streetAddress = v) } },
                placeholder = "Flat / House No., Building, Street, Locality",
                testTag = "checkout_street_input"
            )

            if (isNarrow) {
                VoidTextField(
                    label = "City",
                    value = checkoutInput.city,
                    onValueChange = { v -> onUpdateForm { it.copy(city = v) } },
                    placeholder = "Mumbai",
                    testTag = "checkout_city_input"
                )
                VoidTextField(
                    label = "State",
                    value = checkoutInput.stateName,
                    onValueChange = { v -> onUpdateForm { it.copy(stateName = v) } },
                    placeholder = "Maharashtra",
                    testTag = "checkout_state_input"
                )
                VoidTextField(
                    label = "PIN Code",
                    value = checkoutInput.pinCode,
                    onValueChange = { v -> onUpdateForm { it.copy(pinCode = v) } },
                    placeholder = "400001",
                    keyboardType = KeyboardType.Number,
                    useMonoText = true,
                    testTag = "checkout_pincode_input"
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    VoidTextField(
                        label = "City",
                        value = checkoutInput.city,
                        onValueChange = { v -> onUpdateForm { it.copy(city = v) } },
                        placeholder = "Mumbai",
                        modifier = Modifier.weight(1f),
                        testTag = "checkout_city_input"
                    )
                    VoidTextField(
                        label = "State",
                        value = checkoutInput.stateName,
                        onValueChange = { v -> onUpdateForm { it.copy(stateName = v) } },
                        placeholder = "Maharashtra",
                        modifier = Modifier.weight(1f),
                        testTag = "checkout_state_input"
                    )
                    VoidTextField(
                        label = "PIN Code",
                        value = checkoutInput.pinCode,
                        onValueChange = { v -> onUpdateForm { it.copy(pinCode = v) } },
                        placeholder = "400001",
                        keyboardType = KeyboardType.Number,
                        useMonoText = true,
                        modifier = Modifier.weight(0.8f),
                        testTag = "checkout_pincode_input"
                    )
                }
            }

            VoidTextField(
                label = "Delivery Instructions (Optional)",
                value = checkoutInput.deliveryInstructions,
                onValueChange = { v -> onUpdateForm { it.copy(deliveryInstructions = v) } },
                placeholder = "Gate code, security desk note, preferred timing",
                testTag = "checkout_instructions_input"
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // 03 · Payment Selection
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("03 · PAYMENT METHOD", style = MaterialTheme.typography.headlineSmall)

            availableMethods.forEach { method ->
                val selected = checkoutInput.selectedPaymentMethod == method
                Surface(
                    color = if (selected) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable(role = Role.RadioButton) {
                            onUpdateForm {
                                it.copy(
                                    selectedPaymentMethod = method,
                                    hasConfirmedPayment = false,
                                    validationError = null
                                )
                            }
                        }
                        .testTag("payment_method_${method.name}")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = when (method) {
                                    PaymentMethod.UPI -> Icons.Outlined.QrCode2
                                    PaymentMethod.CARD -> Icons.Outlined.CreditCard
                                    PaymentMethod.COD -> Icons.Outlined.LocalShipping
                                },
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(method.title, style = MaterialTheme.typography.titleMedium)
                                Text(method.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        if (selected && method == PaymentMethod.UPI) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 6.dp)
                            ) {
                                UpiApp.entries.forEach { app ->
                                    val appSelected = checkoutInput.selectedUpiApp == app
                                    Box(
                                        modifier = Modifier
                                            .background(if (appSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                            .border(1.dp, if (appSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                                            .clickable { onUpdateForm { it.copy(selectedUpiApp = app) } }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                            .testTag("upi_app_${app.name}")
                                    ) {
                                        Text(
                                            text = app.displayName.uppercase(Locale.US),
                                            style = VeyloraMonoSm,
                                            color = if (appSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            val upiId = snapshot.config.merchantUpiId.trim()
                            val payeeName = snapshot.config.merchantPayeeName.trim().ifBlank { "NorthStar Devs" }
                            if (upiId.isNotEmpty()) {
                                val upiDeepLink = paymentGateway.buildUpiDeepLink(
                                    upiId = upiId,
                                    payeeName = payeeName,
                                    amountInr = totalInr,
                                    orderNote = "THE VOID LABEL"
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "PAY VIA UPI · ${payeeName.uppercase(Locale.US)}",
                                            style = VeyloraMonoSm,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "UPI ID: $upiId · Amount: ${formatInr(totalInr)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            Button(
                                                onClick = {
                                                    try {
                                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(upiDeepLink))
                                                        context.startActivity(intent)
                                                    } catch (_: ActivityNotFoundException) {
                                                        Toast.makeText(
                                                            context,
                                                            "No UPI app found on device. Copy UPI ID to pay.",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                },
                                                shape = MaterialTheme.shapes.extraSmall,
                                                modifier = Modifier.weight(1f).testTag("open_upi_app_button")
                                            ) {
                                                Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("PAY VIA UPI APP", style = VeyloraMonoSm)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                    clipboard?.setPrimaryClip(ClipData.newPlainText("UPI ID", upiId))
                                                    Toast.makeText(context, "Copied UPI ID: $upiId", Toast.LENGTH_SHORT).show()
                                                },
                                                shape = MaterialTheme.shapes.extraSmall,
                                                modifier = Modifier.testTag("copy_upi_id_button")
                                            ) {
                                                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy UPI ID", modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("COPY ID", style = VeyloraMonoSm)
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (selected && method == PaymentMethod.CARD) {
                            val cardUrl = snapshot.config.cardPaymentLinkUrl.trim()
                            if (cardUrl.startsWith("http://", ignoreCase = true) || cardUrl.startsWith("https://", ignoreCase = true)) {
                                Button(
                                    onClick = {
                                        try {
                                            uriHandler.openUri(cardUrl)
                                        } catch (_: Exception) {
                                            Toast.makeText(context, "Could not open card checkout link.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = MaterialTheme.shapes.extraSmall,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                        .testTag("open_card_gateway_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("OPEN HOSTED CARD CHECKOUT (${formatInr(totalInr)})", style = VeyloraMonoSm)
                                }
                            }
                        }
                    }
                }
            }

            val upiReady = snapshot.config.merchantUpiId.trim().isNotEmpty()
            val trimmedCardUrl = snapshot.config.cardPaymentLinkUrl.trim()
            val cardReady = trimmedCardUrl.startsWith("http://", ignoreCase = true) ||
                trimmedCardUrl.startsWith("https://", ignoreCase = true)
            val showPaymentRefField = (checkoutInput.selectedPaymentMethod == PaymentMethod.UPI && upiReady) ||
                (checkoutInput.selectedPaymentMethod == PaymentMethod.CARD && cardReady)
            val canSubmitSelectedPayment = when (checkoutInput.selectedPaymentMethod) {
                PaymentMethod.COD -> snapshot.config.codEnabled
                PaymentMethod.UPI -> upiReady
                PaymentMethod.CARD -> cardReady
            }

            if (showPaymentRefField) {
                VoidTextField(
                    value = checkoutInput.paymentReference,
                    onValueChange = { value -> onUpdateForm { it.copy(paymentReference = value, validationError = null) } },
                    label = if (checkoutInput.selectedPaymentMethod == PaymentMethod.UPI) {
                        "12-DIGIT UTR / UPI TRANSACTION ID * (REQUIRED AFTER PAYING)"
                    } else {
                        "PAYMENT RECEIPT / TRANSACTION ID * (REQUIRED AFTER PAYING)"
                    },
                    placeholder = if (checkoutInput.selectedPaymentMethod == PaymentMethod.UPI) {
                        "e.g. 432198765432 (after paying via UPI)"
                    } else {
                        "e.g. pay_... (after paying on card page)"
                    },
                    leadingIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
                    testTag = "checkout_payment_ref_input"
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onUpdateForm {
                                it.copy(
                                    hasConfirmedPayment = !it.hasConfirmedPayment,
                                    validationError = null
                                )
                            }
                        }
                        .testTag("checkout_payment_confirm_checkbox")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Checkbox(
                            checked = checkoutInput.hasConfirmedPayment,
                            onCheckedChange = { checked ->
                                onUpdateForm { it.copy(hasConfirmedPayment = checked, validationError = null) }
                            }
                        )
                        Text(
                            text = if (checkoutInput.selectedPaymentMethod == PaymentMethod.UPI) {
                                "I have completed the UPI payment and entered my genuine UTR / Transaction ID above."
                            } else {
                                "I have completed the card payment and entered my genuine Payment Receipt ID above."
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // Honest Provider Verification Notice / Unconfigured Gateway Alert
            val noticeBorderColor = if (canSubmitSelectedPayment) WarningAmber else MaterialTheme.colorScheme.error
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, noticeBorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Icon(
                        Icons.Outlined.Info,
                        contentDescription = null,
                        tint = noticeBorderColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = when (checkoutInput.selectedPaymentMethod) {
                            PaymentMethod.COD -> "Cash on Delivery is enabled by store administration. Order will be recorded as COD Pending Collection."
                            PaymentMethod.UPI -> if (upiReady) {
                                "Step 1: Complete payment via FamApp / GPay / PhonePe / Paytm to ${snapshot.config.merchantPayeeName.ifBlank { "NorthStar Devs" }} (${snapshot.config.merchantUpiId.trim()}). Step 2: Paste your 12-digit UTR above before placing the order."
                            } else {
                                "UPI checkout is temporarily unavailable because the store UPI ID is not configured yet in Admin Settings."
                            }
                            PaymentMethod.CARD -> if (cardReady) {
                                "Step 1: Pay via Visa / Mastercard / RuPay on the hosted gateway page above. Step 2: Paste your receipt ID above to place your order. Raw card numbers are never entered in this app."
                            } else {
                                "Online Credit / Debit Card payments are not linked yet (add your Razorpay / Cashfree link in Admin Store Settings). Please pay via UPI${if (snapshot.config.codEnabled) " or Cash on Delivery" else ""}."
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (canSubmitSelectedPayment) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }
            }

            if (checkoutInput.validationError != null) {
                Text(
                    text = checkoutInput.validationError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("checkout_error_text")
                )
            }

            Button(
                onClick = onPlaceOrder,
                enabled = !isSubmitting && canSubmitSelectedPayment,
                shape = MaterialTheme.shapes.extraSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(vertical = 18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("place_order_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("SUBMITTING ORDER...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    val ctaLabel = when {
                        !canSubmitSelectedPayment && checkoutInput.selectedPaymentMethod == PaymentMethod.CARD ->
                            "CARD GATEWAY NOT LINKED — CHOOSE UPI"
                        !canSubmitSelectedPayment && checkoutInput.selectedPaymentMethod == PaymentMethod.UPI ->
                            "UPI NOT CONFIGURED YET"
                        !canSubmitSelectedPayment && checkoutInput.selectedPaymentMethod == PaymentMethod.COD ->
                            "COD CURRENTLY DISABLED"
                        checkoutInput.selectedPaymentMethod == PaymentMethod.COD ->
                            "PLACE COD ORDER — ${formatInr(totalInr)}"
                        checkoutInput.selectedPaymentMethod == PaymentMethod.CARD ->
                            "VERIFY RECEIPT & PLACE ORDER — ${formatInr(totalInr)}"
                        else ->
                            "VERIFY UTR & PLACE ORDER — ${formatInr(totalInr)}"
                    }
                    Text(ctaLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
