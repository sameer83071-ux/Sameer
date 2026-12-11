package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Order
import com.example.data.Product
import com.example.data.StoreConstants
import com.example.data.UiState
import com.example.data.WishlistItem
import com.example.data.formatInr
import com.example.data.openWhatsApp
import com.example.data.orderStatusLabel
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductVisualArtwork
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrimsonSale
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WhatsAppGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersTrackingScreen(
    currentUserId: String,
    ordersState: UiState<List<Order>>,
    onBack: () -> Unit,
    onCancelOrder: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val myOrders = ((ordersState as? UiState.Success)?.data ?: emptyList())
        .filter { it.userId == currentUserId }

    val dateFormatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("orders_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureWhite)
                    }
                    Column {
                        Text("Orders & Live Tracking", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        Text(
                            "${myOrders.size} order(s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.7f)
                        )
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
            if (myOrders.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.LocalShipping,
                    title = "No orders yet",
                    subtitle = "Your placed orders and live delivery status updates will appear here."
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(myOrders, key = { it.id }) { order ->
                        val dateText = dateFormatter.format((order.createdAt?.toDate() ?: Date()))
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
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Order #${order.id.takeLast(8).uppercase()}",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = dateText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusPill(status = order.status)
                                }

                                // Visual Order Tracking Stepper
                                if (order.status != "CANCELLED") {
                                    val activeIndex = StoreConstants.ORDER_STATUS_STEPS.indexOf(order.status).coerceAtLeast(0)
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            StoreConstants.ORDER_STATUS_STEPS.forEachIndexed { idx, _ ->
                                                val done = idx <= activeIndex
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (done) ElectricBlue else MaterialTheme.colorScheme.surfaceVariant,
                                                    modifier = Modifier.size(20.dp)
                                                ) {
                                                    if (done) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                Icons.Filled.Check,
                                                                contentDescription = null,
                                                                tint = PureWhite,
                                                                modifier = Modifier.size(12.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                if (idx < StoreConstants.ORDER_STATUS_STEPS.lastIndex) {
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(2.5.dp)
                                                            .background(
                                                                if (idx < activeIndex) ElectricBlue
                                                                else MaterialTheme.colorScheme.outline
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "Stage: ${orderStatusLabel(order.status)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ElectricBlue
                                        )
                                    }
                                }

                                if (order.trackingNote.isNotBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = order.trackingNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                HorizontalDivider()

                                order.items.forEach { item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${item.name} ×${item.quantity}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(formatInr(item.price * item.quantity), style = MaterialTheme.typography.bodyMedium)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(status = order.paymentMethod)
                                        StatusPill(status = order.paymentStatus)
                                    }
                                    Text(
                                        text = formatInr(order.totalAmount),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            openWhatsApp(
                                                context,
                                                "Hi Naveen Mobiles, I need an update on Order #${order.id.takeLast(8).uppercase()} (${formatInr(order.totalAmount)})."
                                            )
                                        },
                                        border = BorderStroke(1.dp, WhatsAppGreen),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("WhatsApp Help")
                                    }
                                    if (order.status == "PLACED") {
                                        OutlinedButton(
                                            onClick = { onCancelOrder(order.id) },
                                            border = BorderStroke(1.dp, CrimsonSale.copy(alpha = 0.6f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonSale)
                                        ) {
                                            Text("Cancel")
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
}

@Composable
fun WishlistScreen(
    wishlistItems: List<WishlistItem>,
    allProducts: List<Product>,
    onBack: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onRemoveWishlist: (Product) -> Unit
) {
    BackHandler(onBack = onBack)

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("wishlist_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureWhite)
                    }
                    Text("My Wishlist (${wishlistItems.size})", style = MaterialTheme.typography.titleLarge, color = PureWhite)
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
            if (wishlistItems.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.FavoriteBorder,
                    title = "Wishlist is empty",
                    subtitle = "Tap the heart icon on any smartphone or accessory to bookmark it for later."
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(wishlistItems, key = { it.productId }) { item ->
                        val liveProduct = allProducts.firstOrNull { it.id == item.productId }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenProduct(item.productId) }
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
                                    photoBase64 = liveProduct?.photoBase64,
                                    compact = true,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        formatInr(if (item.discountPrice > 0) item.discountPrice else item.price),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ElectricBlue
                                    )
                                }
                                if (liveProduct != null) {
                                    IconButton(onClick = { onAddToCart(liveProduct) }) {
                                        Icon(Icons.Filled.ShoppingCart, contentDescription = "Add to cart", tint = EmeraldSuccess)
                                    }
                                    IconButton(onClick = { onRemoveWishlist(liveProduct) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove", tint = CrimsonSale)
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
