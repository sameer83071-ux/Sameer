package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CartItem
import com.example.data.Offer
import com.example.data.OrderItem
import com.example.data.Product
import com.example.data.StoreConstants
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.formatInr
import com.example.data.launchUpiPaymentIntent
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductVisualArtwork
import com.example.ui.theme.CrimsonSale
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite

@Composable
fun CartScreen(
    cartState: UiState<List<CartItem>>,
    onUpdateQty: (String, Long) -> Unit,
    onRemove: (String) -> Unit,
    onExploreShop: () -> Unit,
    onProceedToCheckout: () -> Unit
) {
    val cartItems = (cartState as? UiState.Success)?.data ?: emptyList()
    val subtotal = cartItems.sumOf { it.lineTotal }
    val totalSavings = cartItems.sumOf { (it.price - it.unitPrice).coerceAtLeast(0L) * it.quantity }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = ObsidianBlack, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text("Shopping Cart", style = MaterialTheme.typography.headlineSmall, color = PureWhite)
                Text(
                    "${cartItems.sumOf { it.quantity }} item(s) ready for checkout",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.72f)
                )
            }
        }

        if (cartItems.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                EmptyStateView(
                    icon = Icons.Filled.ShoppingCart,
                    title = "Your cart is empty",
                    subtitle = "Explore new smartphones, certified pre-owned deals, and mobile accessories.",
                    actionLabel = "Browse Store",
                    onAction = onExploreShop
                )
            }
        } else {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cartItems, key = { it.productId }) { item ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ProductVisualArtwork(
                                    productType = item.productType,
                                    brand = item.brand,
                                    category = "",
                                    imageKey = item.imageKey,
                                    photoBase64 = item.photoBase64,
                                    compact = true,
                                    modifier = Modifier
                                        .size(82.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val spec = listOf(item.brand, item.ram, item.storage)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" • ")
                                    Text(
                                        text = spec,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = formatInr(item.lineTotal),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ElectricBlue
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { onUpdateQty(item.productId, item.quantity - 1L) },
                                                modifier = Modifier.testTag("cart_dec_${item.productId}")
                                            ) {
                                                Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity")
                                            }
                                            Text(
                                                text = item.quantity.toString(),
                                                style = MaterialTheme.typography.titleSmall,
                                                modifier = Modifier.padding(horizontal = 6.dp)
                                            )
                                            IconButton(
                                                onClick = { onUpdateQty(item.productId, item.quantity + 1L) },
                                                modifier = Modifier.testTag("cart_inc_${item.productId}")
                                            ) {
                                                Icon(Icons.Filled.Add, contentDescription = "Increase quantity")
                                            }
                                        }
                                        IconButton(
                                            onClick = { onRemove(item.productId) },
                                            modifier = Modifier.testTag("cart_remove_${item.productId}")
                                        ) {
                                            Icon(
                                                Icons.Filled.DeleteOutline,
                                                contentDescription = "Remove item",
                                                tint = CrimsonSale
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Checkout Summary Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (totalSavings > 0L) {
                        Text(
                            text = "You are saving ${formatInr(totalSavings)} on MRP!",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldSuccess
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Subtotal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                formatInr(subtotal),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Button(
                            onClick = onProceedToCheckout,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = PureWhite),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("proceed_checkout_button")
                        ) {
                            Text("Proceed to Checkout", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CheckoutScreen(
    buyNowProduct: Product?,
    cartItems: List<CartItem>,
    offers: List<Offer>,
    defaultName: String,
    profile: UserProfile?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onPlaceOrder: (
        customerName: String,
        customerPhone: String,
        shippingAddress: String,
        items: List<OrderItem>,
        subtotal: Long,
        discountAmount: Long,
        promoCode: String,
        paymentMethod: String,
        upiRefId: String,
        clearCartIds: List<String>
    ) -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    val orderItems = remember(buyNowProduct, cartItems) {
        if (buyNowProduct != null) {
            listOf(
                OrderItem(
                    productId = buyNowProduct.id,
                    name = buyNowProduct.name,
                    price = buyNowProduct.effectivePrice,
                    quantity = 1L,
                    productType = buyNowProduct.productType,
                    imageKey = buyNowProduct.imageKey
                )
            )
        } else {
            cartItems.map {
                OrderItem(
                    productId = it.productId,
                    name = it.name,
                    price = it.unitPrice,
                    quantity = it.quantity,
                    productType = it.productType,
                    imageKey = it.imageKey
                )
            }
        }
    }

    val subtotal = orderItems.sumOf { it.price * it.quantity }
    val activeOffers = remember(offers) { offers.filter { it.active } }

    var customerName by remember(profile?.displayName) {
        mutableStateOf(profile?.displayName?.ifBlank { defaultName } ?: defaultName)
    }
    var customerPhone by remember(profile?.phone) { mutableStateOf(profile?.phone ?: "") }
    var shippingAddress by remember(profile?.address) { mutableStateOf(profile?.address ?: "") }
    var promoInput by remember { mutableStateOf("") }
    var appliedOffer by remember { mutableStateOf<Offer?>(null) }
    var paymentMethod by remember { mutableStateOf("UPI") } // UPI or COD
    var upiRefId by remember { mutableStateOf("") }

    val promoDiscount = appliedOffer?.computeDiscount(subtotal) ?: 0L
    val grandTotal = (subtotal - promoDiscount).coerceAtLeast(1L)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = ObsidianBlack, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("checkout_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureWhite)
                    }
                    Text("Secure Checkout", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Payable", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            formatInr(grandTotal),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Button(
                        onClick = {
                            when {
                                orderItems.isEmpty() -> onShowMessage("No items to order.")
                                customerName.trim().length < 2 -> onShowMessage("Enter recipient name.")
                                customerPhone.trim().length < 7 -> onShowMessage("Enter a valid phone number.")
                                shippingAddress.trim().length < 5 -> onShowMessage("Enter full delivery address.")
                                else -> {
                                    val clearIds = if (buyNowProduct == null) cartItems.map { it.productId } else emptyList()
                                    onPlaceOrder(
                                        customerName,
                                        customerPhone,
                                        shippingAddress,
                                        orderItems,
                                        subtotal,
                                        promoDiscount,
                                        appliedOffer?.promoCode ?: "",
                                        paymentMethod,
                                        if (paymentMethod == "UPI") upiRefId else "",
                                        clearIds
                                    )
                                }
                            }
                        },
                        enabled = !isBusy && orderItems.isNotEmpty(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = PureWhite),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("place_order_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PureWhite, strokeWidth = 2.dp)
                        } else {
                            Text(
                                if (paymentMethod == "UPI") "Confirm UPI Order" else "Place COD Order",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Delivery Details
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("1. Delivery Details", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = customerName,
                                onValueChange = { customerName = it },
                                label = { Text("Full Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = customerPhone,
                                onValueChange = { customerPhone = it.take(16) },
                                label = { Text("Mobile Number") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = shippingAddress,
                                onValueChange = { shippingAddress = it },
                                label = { Text("Delivery Address (House, Street, City, Pincode)") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Promo Code Section
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                                Text("2. Apply Discount Offer", style = MaterialTheme.typography.titleMedium)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = promoInput,
                                    onValueChange = { promoInput = it.uppercase() },
                                    label = { Text("Promo Code") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        val match = activeOffers.firstOrNull {
                                            it.promoCode.equals(promoInput.trim(), ignoreCase = true)
                                        }
                                        when {
                                            match == null -> onShowMessage("Invalid or expired promo code.")
                                            subtotal < match.minOrderAmount ->
                                                onShowMessage("Min order ${formatInr(match.minOrderAmount)} required for ${match.promoCode}.")
                                            else -> {
                                                appliedOffer = match
                                                onShowMessage("Applied ${match.promoCode}! Saved ${formatInr(match.computeDiscount(subtotal))}")
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Text("Apply")
                                }
                            }
                            if (activeOffers.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(activeOffers) { offer ->
                                        FilterChip(
                                            selected = appliedOffer?.id == offer.id,
                                            onClick = {
                                                promoInput = offer.promoCode
                                                if (subtotal >= offer.minOrderAmount) {
                                                    appliedOffer = offer
                                                } else {
                                                    onShowMessage("Min order ${formatInr(offer.minOrderAmount)} for ${offer.promoCode}")
                                                }
                                            },
                                            label = { Text("${offer.promoCode} (${offer.discountPercent}% OFF)") }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Payment Method (UPI + Cash on Delivery)
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("3. Payment Method", style = MaterialTheme.typography.titleMedium)

                            // UPI Option
                            Surface(
                                onClick = { paymentMethod = "UPI" },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (paymentMethod == "UPI") ElectricBlue else MaterialTheme.colorScheme.outline
                                ),
                                color = if (paymentMethod == "UPI") ElectricBlue.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth().testTag("payment_option_upi")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = paymentMethod == "UPI", onClick = { paymentMethod = "UPI" })
                                        Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = ElectricBlue)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text("UPI Payment (GPay / PhonePe / Paytm)", style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "Merchant UPI: ${StoreConstants.SHOP_UPI_ID}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    if (paymentMethod == "UPI") {
                                        OutlinedButton(
                                            onClick = {
                                                val txnRef = "NM${System.currentTimeMillis()}"
                                                val launched = launchUpiPaymentIntent(
                                                    context = context,
                                                    amountInr = grandTotal,
                                                    note = "Naveen Mobiles Order",
                                                    txnRef = txnRef
                                                )
                                                if (!launched) {
                                                    onShowMessage("No UPI app detected on this device. Pay to ${StoreConstants.SHOP_UPI_ID} and enter your UTR below.")
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth().testTag("launch_upi_app_button")
                                        ) {
                                            Text("Pay ${formatInr(grandTotal)} via Installed UPI App")
                                        }
                                        OutlinedTextField(
                                            value = upiRefId,
                                            onValueChange = { upiRefId = it.take(60) },
                                            label = { Text("UPI Transaction / UTR Reference (Optional)") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            // COD Option
                            Surface(
                                onClick = { paymentMethod = "COD" },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (paymentMethod == "COD") ElectricBlue else MaterialTheme.colorScheme.outline
                                ),
                                color = if (paymentMethod == "COD") ElectricBlue.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth().testTag("payment_option_cod")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = paymentMethod == "COD", onClick = { paymentMethod = "COD" })
                                    Icon(Icons.Filled.Payments, contentDescription = null, tint = EmeraldSuccess)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Cash on Delivery (COD)", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Pay in cash or UPI upon delivery",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Order Summary
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Order Summary (${orderItems.sumOf { it.quantity }} items)", style = MaterialTheme.typography.titleMedium)
                            orderItems.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "${item.name} ×${item.quantity}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(formatInr(item.price * item.quantity), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            HorizontalDivider()
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("Subtotal", style = MaterialTheme.typography.bodyMedium)
                                Text(formatInr(subtotal), style = MaterialTheme.typography.bodyMedium)
                            }
                            if (promoDiscount > 0L) {
                                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                    Text("Promo (${appliedOffer?.promoCode})", style = MaterialTheme.typography.bodyMedium, color = EmeraldSuccess)
                                    Text("-${formatInr(promoDiscount)}", style = MaterialTheme.typography.bodyMedium, color = EmeraldSuccess)
                                }
                            }
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("Delivery", style = MaterialTheme.typography.bodyMedium)
                                Text("FREE", style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                            }
                            HorizontalDivider()
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("Grand Total", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    formatInr(grandTotal),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ElectricBlue
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
