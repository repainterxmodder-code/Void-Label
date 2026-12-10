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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.FulfillmentStatus
import com.example.model.OrderRecord
import com.example.model.PaymentStatus
import com.example.model.Product
import com.example.model.ProductCatalogResolver
import com.example.model.SavedAddress
import com.example.ui.components.VoidProductImage
import com.example.ui.components.VoidTextField
import com.example.ui.components.formatInr
import com.example.ui.components.formatOrderTimestamp
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VeyloraMonoMd
import com.example.ui.theme.VeyloraMonoSm
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.StorefrontSnapshot
import java.util.Locale

@Composable
fun AccountScreen(
    snapshot: StorefrontSnapshot,
    initialFocusOrders: Boolean = false,
    onUpdateProfile: (String, String) -> Unit,
    onSaveAddress: (SavedAddress) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onOpenOrderDetail: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialFocusOrders) {
        mutableIntStateOf(if (initialFocusOrders) 2 else 0)
    }
    var editingAddress by remember { mutableStateOf<SavedAddress?>(null) }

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
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("CUSTOMER PORTAL", style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("MY ACCOUNT", style = MaterialTheme.typography.headlineLarge)
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = MaterialTheme.shapes.extraSmall,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.testTag("account_sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SIGN OUT", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                // Section Tab Switcher (Never shows an Admin button in customer account menu)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("PROFILE", "ADDRESSES (${snapshot.savedAddresses.size})", "MY ORDERS (${snapshot.userOrders.size})")
                        .forEachIndexed { idx, label ->
                            val selected = selectedTab == idx
                            Box(
                                modifier = Modifier
                                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow)
                                    .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                                    .clickable { selectedTab = idx }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("account_tab_$idx")
                            ) {
                                Text(
                                    text = label,
                                    style = VeyloraMonoSm,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                }

                when (selectedTab) {
                    0 -> ProfileSection(snapshot = snapshot, onUpdateProfile = onUpdateProfile)
                    1 -> AddressesSection(
                        addresses = snapshot.savedAddresses,
                        onAddNew = { editingAddress = SavedAddress(fullName = snapshot.userProfile?.displayName ?: "") },
                        onEdit = { editingAddress = it },
                        onDelete = onDeleteAddress
                    )
                    else -> MyOrdersSection(
                        orders = snapshot.userOrders,
                        catalogProducts = snapshot.products,
                        onOpenOrderDetail = onOpenOrderDetail
                    )
                }
            }
        }
    }

    editingAddress?.let { initial ->
        AddressEditorDialog(
            initial = initial,
            onDismiss = { editingAddress = null },
            onSave = {
                onSaveAddress(it)
                editingAddress = null
            }
        )
    }
}

@Composable
private fun ProfileSection(
    snapshot: StorefrontSnapshot,
    onUpdateProfile: (String, String) -> Unit
) {
    val profile = snapshot.userProfile
    var name by remember(profile) { mutableStateOf(profile?.displayName ?: "") }
    var phone by remember(profile) { mutableStateOf(profile?.phone ?: "") }

    LaunchedEffect(profile?.displayName, profile?.phone) {
        if (profile != null) {
            if (name.isBlank()) name = profile.displayName
            if (phone.isBlank()) phone = profile.phone
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(24.dp)) {
            Text("MEMBER DETAILS", style = MaterialTheme.typography.headlineSmall)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = "EMAIL: ${profile?.email ?: "Authenticated via Google"}",
                style = VeyloraMonoSm,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            VoidTextField(
                label = "Display Name",
                value = name,
                onValueChange = { name = it },
                testTag = "profile_name_input"
            )
            VoidTextField(
                label = "Phone Number",
                value = phone,
                onValueChange = { phone = it },
                placeholder = "+91 98765 43210",
                keyboardType = KeyboardType.Phone,
                testTag = "profile_phone_input"
            )
            Button(
                onClick = { onUpdateProfile(name, phone) },
                shape = MaterialTheme.shapes.extraSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                modifier = Modifier.testTag("profile_save_button")
            ) {
                Text("SAVE PROFILE", style = MaterialTheme.typography.labelLarge)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = "Historical orders and saved addresses remain bound to your verified customer account across sign-outs.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AddressesSection(
    addresses: List<SavedAddress>,
    onAddNew: () -> Unit,
    onEdit: (SavedAddress) -> Unit,
    onDelete: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("SAVED INDIAN ADDRESSES", style = MaterialTheme.typography.headlineSmall)
            Button(
                onClick = onAddNew,
                shape = MaterialTheme.shapes.extraSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("add_address_button")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("ADD ADDRESS", style = MaterialTheme.typography.labelMedium)
            }
        }

        if (addresses.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No saved addresses yet. Add a delivery address to pre-fill future checkouts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(24.dp)
                )
            }
        } else {
            addresses.forEach { addr ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                            Text(addr.label.uppercase(Locale.US), style = VeyloraMonoSm)
                            Text(addr.fullName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${addr.streetAddress}, ${addr.city}, ${addr.stateName} - ${addr.pinCode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(addr.phone, style = VeyloraMonoSm, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row {
                            IconButton(onClick = { onEdit(addr) }) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit address")
                            }
                            IconButton(onClick = { onDelete(addr.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete address", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyOrdersSection(
    orders: List<OrderRecord>,
    catalogProducts: List<Product>,
    onOpenOrderDetail: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("MY ORDERS", style = MaterialTheme.typography.headlineSmall)
        if (orders.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "You have not placed any orders yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(24.dp)
                )
            }
        } else {
            orders.forEach { order ->
                MyOrderSummaryCard(
                    order = order,
                    catalogProducts = catalogProducts,
                    onClick = { onOpenOrderDetail(order.id) }
                )
            }
        }
    }
}

@Composable
private fun MyOrderSummaryCard(
    order: OrderRecord,
    catalogProducts: List<Product>,
    onClick: () -> Unit
) {
    val paymentEnum = PaymentStatus.entries.find { it.name == order.paymentStatus } ?: PaymentStatus.PENDING_VERIFICATION
    val fulfillmentEnum = FulfillmentStatus.entries.find { it.name == order.fulfillmentStatus } ?: FulfillmentStatus.ORDER_CONFIRMED

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("order_card_${order.orderNumber}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(20.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(order.orderNumber, style = VeyloraMonoMd.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = formatOrderTimestamp(order.createdAt),
                        style = VeyloraMonoSm,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(formatInr(order.totalInr), style = VeyloraMonoMd.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = paymentEnum.label.uppercase(Locale.US),
                        style = VeyloraMonoSm,
                        color = when (paymentEnum) {
                            PaymentStatus.PAID -> SuccessGreen
                            PaymentStatus.CANCELLED, PaymentStatus.FAILED -> MaterialTheme.colorScheme.error
                            else -> WarningAmber
                        }
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(order.items) { line ->
                    val fallbackProd = catalogProducts.find { it.id == line.productId }
                    val resolvedFromProd = fallbackProd?.let {
                        ProductCatalogResolver.resolveMedia(it, line.selectedColor, allowReferenceFallbackForAlternateColor = true)
                    }
                    val firstGallery = resolvedFromProd?.galleryItems?.firstOrNull()
                    val imageUrl = line.imageUrl ?: firstGallery?.imageUrl
                    val fallbackKey = fallbackProd?.let { ProductCatalogResolver.effectiveFallbackKey(it) }
                        ?: line.fallbackKey.ifBlank { "none" }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(8.dp)
                    ) {
                        Box(modifier = Modifier.size(width = 40.dp, height = 48.dp)) {
                            VoidProductImage(
                                imageUrl = imageUrl,
                                drawableResOverride = firstGallery?.drawableRes,
                                fallbackKey = fallbackKey,
                                category = fallbackProd?.category.orEmpty(),
                                productId = line.productId,
                                colorLabel = line.selectedColor,
                                contentDescription = line.productName,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column {
                            Text(line.productName, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "${line.selectedSize} · ${line.selectedColor} · x${line.quantity} · ${formatInr(line.unitPriceInr)}",
                                style = VeyloraMonoSm,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = "FULFILMENT: ${fulfillmentEnum.label.uppercase(Locale.US)} · PAYMENT: ${order.paymentMethod}",
                style = VeyloraMonoSm,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "DISCOUNT: ${if (order.discountInr > 0) "-${formatInr(order.discountInr)}" else "₹0"} · SHIPPING: ${if (order.shippingInr == 0.0) "FREE" else formatInr(order.shippingInr)} · TAX: ${formatInr(order.taxInr)}",
                style = VeyloraMonoSm,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (order.courierName.isNotBlank() || order.trackingNumber.isNotBlank()) {
                Text(
                    text = "COURIER: ${order.courierName.ifBlank { "Pending" }} · AWB: ${order.trackingNumber.ifBlank { "Pending" }}",
                    style = VeyloraMonoSm,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (order.deliveredAt != null) {
                Text(
                    text = "DELIVERED ON: ${formatOrderTimestamp(order.deliveredAt)}",
                    style = VeyloraMonoSm,
                    color = SuccessGreen
                )
            }

            Text(
                text = "OPEN ORDER DETAILS & TRACKING TIMELINE →",
                style = VeyloraMonoSm,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun AddressEditorDialog(
    initial: SavedAddress,
    onDismiss: () -> Unit,
    onSave: (SavedAddress) -> Unit
) {
    var label by remember { mutableStateOf(initial.label) }
    var fullName by remember { mutableStateOf(initial.fullName) }
    var phone by remember { mutableStateOf(initial.phone) }
    var street by remember { mutableStateOf(initial.streetAddress) }
    var city by remember { mutableStateOf(initial.city) }
    var stateName by remember { mutableStateOf(initial.stateName) }
    var pin by remember { mutableStateOf(initial.pinCode) }
    var notes by remember { mutableStateOf(initial.deliveryInstructions) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "ADD SHIPPING ADDRESS" else "EDIT ADDRESS") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                VoidTextField("Label", label, { label = it }, placeholder = "Home / Studio")
                VoidTextField("Full Name", fullName, { fullName = it })
                VoidTextField("Phone", phone, { phone = it }, keyboardType = KeyboardType.Phone)
                VoidTextField("Street Address", street, { street = it })
                VoidTextField("City", city, { city = it })
                VoidTextField("State", stateName, { stateName = it })
                VoidTextField("PIN Code", pin, { pin = it }, keyboardType = KeyboardType.Number)
                VoidTextField("Delivery Instructions", notes, { notes = it })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            label = label,
                            fullName = fullName,
                            phone = phone,
                            streetAddress = street,
                            city = city,
                            stateName = stateName,
                            pinCode = pin,
                            deliveryInstructions = notes
                        )
                    )
                },
                shape = MaterialTheme.shapes.extraSmall
            ) { Text("SAVE") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL") }
        }
    )
}
