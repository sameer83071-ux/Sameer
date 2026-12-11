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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Offer
import com.example.data.Order
import com.example.data.Product
import com.example.data.SecondHandListing
import com.example.data.UiState
import com.example.data.formatInr
import com.example.data.openWhatsApp
import com.example.ui.components.Base64PhotoImage
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.CrimsonSale
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WhatsAppGreen

@Composable
fun AdminPanelScreen(
    productsState: UiState<List<Product>>,
    offersState: UiState<List<Offer>>,
    listingsState: UiState<List<SecondHandListing>>,
    ordersState: UiState<List<Order>>,
    onBack: () -> Unit,
    onSeedCatalog: () -> Unit,
    onSaveProduct: (
        existingId: String?, name: String, productType: String, brand: String, category: String,
        price: Long, discountPrice: Long, ram: String, storage: String, condition: String,
        description: String, stockCount: Long, imageKey: String, photoBase64: String?,
        featuredTag: String, active: Boolean, onSaved: () -> Unit
    ) -> Unit,
    onQuickUpdateProduct: (String, Long, Long, Long, Boolean) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onReviewListing: (SecondHandListing, Boolean, String, Boolean, Long) -> Unit,
    onUpdateOrder: (String, String, String, String) -> Unit,
    onCreateOffer: (String, String, String, Long, Long, Long, () -> Unit) -> Unit,
    onToggleOffer: (String, Boolean) -> Unit,
    onDeleteOffer: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    val products = (productsState as? UiState.Success)?.data ?: emptyList()
    val offers = (offersState as? UiState.Success)?.data ?: emptyList()
    val listings = (listingsState as? UiState.Success)?.data ?: emptyList()
    val orders = (ordersState as? UiState.Success)?.data ?: emptyList()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Sales",
        "Products (${products.size})",
        "Used Phones (${listings.count { it.status == "PENDING" }})",
        "Orders (${orders.size})",
        "Offers (${offers.size})"
    )

    var showProductEditor by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var quickStockProduct by remember { mutableStateOf<Product?>(null) }
    var reviewTarget by remember { mutableStateOf<Pair<SecondHandListing, Boolean>?>(null) }
    var editingOrder by remember { mutableStateOf<Order?>(null) }
    var showCreateOffer by remember { mutableStateOf(false) }

    val validOrders = orders.filter { it.status != "CANCELLED" }
    val totalRevenue = validOrders.sumOf { it.totalAmount }
    val deliveredRevenue = orders.filter { it.status == "DELIVERED" }.sumOf { it.totalAmount }
    val upiRevenue = validOrders.filter { it.paymentMethod == "UPI" }.sumOf { it.totalAmount }
    val codRevenue = validOrders.filter { it.paymentMethod == "COD" }.sumOf { it.totalAmount }
    val pendingListingsCount = listings.count { it.status == "PENDING" }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = ObsidianBlack, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureWhite)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Admin Dashboard", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                            Text("NAVEEN MOBILES Control Center", style = MaterialTheme.typography.labelSmall, color = CobaltGlow)
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(tabs.indices.toList()) { idx ->
                            val sel = selectedTab == idx
                            Surface(
                                onClick = { selectedTab = idx },
                                shape = RoundedCornerShape(10.dp),
                                color = if (sel) ElectricBlue else PureWhite.copy(alpha = 0.12f),
                                modifier = Modifier.testTag("admin_tab_$idx")
                            ) {
                                Text(
                                    text = tabs[idx],
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            when (selectedTab) {
                1 -> FloatingActionButton(
                    onClick = {
                        editingProduct = null
                        showProductEditor = true
                    },
                    containerColor = ElectricBlue,
                    contentColor = PureWhite,
                    modifier = Modifier.testTag("admin_add_product_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Product")
                }
                4 -> FloatingActionButton(
                    onClick = { showCreateOffer = true },
                    containerColor = ElectricBlue,
                    contentColor = PureWhite,
                    modifier = Modifier.testTag("admin_add_offer_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Create Offer")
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
            when (selectedTab) {
                // 0: SALES & REVENUE OVERVIEW
                0 -> {
                    LazyColumn(
                        modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ObsidianBlack,
                                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("TOTAL STORE SALES", style = MaterialTheme.typography.labelSmall, color = CobaltGlow)
                                    Text(
                                        text = formatInr(totalRevenue),
                                        style = MaterialTheme.typography.displaySmall,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "${validOrders.size} active/completed orders • Delivered: ${formatInr(deliveredRevenue)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                            }
                        }

                        item {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                AdminKpiTile("UPI Revenue", formatInr(upiRevenue), ElectricBlue, Modifier.weight(1f))
                                AdminKpiTile("COD Revenue", formatInr(codRevenue), EmeraldSuccess, Modifier.weight(1f))
                            }
                        }

                        item {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                AdminKpiTile("Catalog Products", "${products.size}", ObsidianBlack, Modifier.weight(1f))
                                AdminKpiTile("Pending Used Phones", "$pendingListingsCount", AmberWarning, Modifier.weight(1f))
                            }
                        }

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
                                    Text("Quick Store Actions", style = MaterialTheme.typography.titleMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = {
                                                editingProduct = null
                                                showProductEditor = true
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("+ Product")
                                        }
                                        Button(
                                            onClick = { showCreateOffer = true },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = PureWhite),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("+ Offer")
                                        }
                                    }
                                    if (products.isEmpty()) {
                                        OutlinedButton(
                                            onClick = onSeedCatalog,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Populate Starter Store Catalog")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 1: PRODUCTS, PRICE & STOCK MANAGEMENT
                1 -> {
                    if (products.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Filled.Inventory2,
                            title = "No products yet",
                            subtitle = "Add smartphones or accessories, or populate the starter catalog.",
                            actionLabel = "Seed Starter Catalog",
                            onAction = onSeedCatalog
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 84.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(products, key = { it.id }) { prod ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    prod.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    "${prod.brand} • ${prod.category} • Stock: ${prod.stockCount}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            StatusPill(status = if (prod.active) "ACTIVE" else "INACTIVE")
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${formatInr(prod.effectivePrice)} (MRP ${formatInr(prod.price)})",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ElectricBlue
                                            )
                                            Row {
                                                OutlinedButton(
                                                    onClick = { quickStockProduct = prod },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text("Price/Stock", style = MaterialTheme.typography.labelMedium)
                                                }
                                                IconButton(onClick = {
                                                    editingProduct = prod
                                                    showProductEditor = true
                                                }) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "Edit product")
                                                }
                                                IconButton(onClick = { onDeleteProduct(prod.id) }) {
                                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = CrimsonSale)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2: SECOND-HAND PHONE LISTINGS APPROVAL QUEUE
                2 -> {
                    if (listings.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Filled.SwapHoriz,
                            title = "No second-hand requests",
                            subtitle = "Customer submissions with private IMEI numbers will appear here for approval."
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(listings, key = { it.id }) { listing ->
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
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${listing.brand} ${listing.model}", style = MaterialTheme.typography.titleMedium)
                                                Text(
                                                    "${listing.ram} • ${listing.storage} • ${listing.condition}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            StatusPill(status = listing.status)
                                        }

                                        if (listing.photoBase64List.isNotEmpty()) {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                items(listing.photoBase64List) { b64 ->
                                                    Base64PhotoImage(
                                                        base64 = b64,
                                                        contentDescription = "Customer phone photo",
                                                        modifier = Modifier
                                                            .size(72.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                    )
                                                }
                                            }
                                        }

                                        // Private IMEI Verification Box (Admin-only visibility)
                                        Surface(
                                            color = ElectricBlue.copy(alpha = 0.08f),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(Icons.Filled.Lock, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                                                Text(
                                                    text = "Private IMEI: ${listing.imeiNumber}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = ElectricBlue
                                                )
                                            }
                                        }

                                        Text(
                                            text = "Seller: ${listing.sellerName} (${listing.sellerPhone}) • Expected: ${formatInr(listing.expectedPrice)}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        if (listing.description.isNotBlank()) {
                                            Text(
                                                text = listing.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = { reviewTarget = listing to true },
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = PureWhite),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Approve")
                                            }
                                            OutlinedButton(
                                                onClick = { reviewTarget = listing to false },
                                                border = BorderStroke(1.dp, CrimsonSale),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonSale),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Reject")
                                            }
                                            IconButton(onClick = {
                                                openWhatsApp(
                                                    context,
                                                    "Hi ${listing.sellerName}, regarding your ${listing.brand} ${listing.model} listing on Naveen Mobiles."
                                                )
                                            }) {
                                                Icon(Icons.Filled.Chat, contentDescription = "WhatsApp Seller", tint = WhatsAppGreen)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3: CUSTOMER ORDERS MANAGEMENT
                3 -> {
                    if (orders.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Filled.ShoppingBag,
                            title = "No customer orders yet",
                            subtitle = "New UPI and Cash on Delivery orders will appear here in real time."
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(orders, key = { it.id }) { order ->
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
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "Order #${order.id.takeLast(8).uppercase()} • ${formatInr(order.totalAmount)}",
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            StatusPill(status = order.status)
                                        }
                                        Text(
                                            "${order.customerName} • ${order.customerPhone}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            order.shippingAddress,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            StatusPill(status = order.paymentMethod)
                                            StatusPill(status = order.paymentStatus)
                                            if (order.upiRefId.isNotBlank()) {
                                                Text("UTR: ${order.upiRefId}", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        HorizontalDivider()
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${order.itemCount} item(s)", style = MaterialTheme.typography.labelMedium)
                                            Button(
                                                onClick = { editingOrder = order },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = PureWhite)
                                            ) {
                                                Text("Update Status")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4: DISCOUNTS & OFFERS MANAGEMENT
                4 -> {
                    if (offers.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Filled.LocalOffer,
                            title = "No active offers",
                            subtitle = "Create promo codes and store discounts for your customers.",
                            actionLabel = "Create Offer",
                            onAction = { showCreateOffer = true }
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 84.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(offers, key = { it.id }) { offer ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text(offer.promoCode, style = MaterialTheme.typography.titleMedium, color = ElectricBlue)
                                                StatusPill(status = "${offer.discountPercent}% OFF")
                                            }
                                            Text(offer.title, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "${offer.subtitle} • Min ${formatInr(offer.minOrderAmount)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = offer.active,
                                            onCheckedChange = { onToggleOffer(offer.id, it) }
                                        )
                                        IconButton(onClick = { onDeleteOffer(offer.id) }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete offer", tint = CrimsonSale)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (showProductEditor) {
        AdminProductEditorDialog(
            existingProduct = editingProduct,
            onDismiss = { showProductEditor = false },
            onSave = { id, name, type, brand, cat, mrp, offer, ram, storage, cond, desc, stock, imgKey, photo, tag, active ->
                onSaveProduct(id, name, type, brand, cat, mrp, offer, ram, storage, cond, desc, stock, imgKey, photo, tag, active) {
                    showProductEditor = false
                }
            }
        )
    }

    quickStockProduct?.let { prod ->
        AdminQuickStockPriceDialog(
            product = prod,
            onDismiss = { quickStockProduct = null },
            onConfirm = { p, d, s, a ->
                onQuickUpdateProduct(prod.id, p, d, s, a)
                quickStockProduct = null
            }
        )
    }

    reviewTarget?.let { (listing, approveMode) ->
        AdminListingReviewDialog(
            listing = listing,
            approveMode = approveMode,
            onDismiss = { reviewTarget = null },
            onConfirm = { approved, notes, publish, price ->
                onReviewListing(listing, approved, notes, publish, price)
                reviewTarget = null
            }
        )
    }

    editingOrder?.let { order ->
        AdminOrderUpdateDialog(
            order = order,
            onDismiss = { editingOrder = null },
            onConfirm = { status, payStatus, note ->
                onUpdateOrder(order.id, status, payStatus, note)
                editingOrder = null
            }
        )
    }

    if (showCreateOffer) {
        AdminCreateOfferDialog(
            onDismiss = { showCreateOffer = false },
            onConfirm = { title, subtitle, code, pct, cap, minOrd ->
                onCreateOffer(title, subtitle, code, pct, cap, minOrd) {
                    showCreateOffer = false
                }
            }
        )
    }
}

@Composable
private fun AdminKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }
    }
}
