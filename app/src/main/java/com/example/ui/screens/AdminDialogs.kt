package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Order
import com.example.data.Product
import com.example.data.SecondHandListing
import com.example.data.StoreConstants
import com.example.data.compressUriToBase64
import com.example.ui.components.Base64PhotoImage
import com.example.ui.theme.CrimsonSale
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AdminProductEditorDialog(
    existingProduct: Product?,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        name: String,
        productType: String,
        brand: String,
        category: String,
        price: Long,
        discountPrice: Long,
        ram: String,
        storage: String,
        condition: String,
        description: String,
        stockCount: Long,
        imageKey: String,
        photoBase64: String?,
        featuredTag: String,
        active: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(existingProduct?.name ?: "") }
    var productType by remember { mutableStateOf(existingProduct?.productType ?: "NEW_PHONE") }
    var brand by remember { mutableStateOf(existingProduct?.brand ?: "Apple") }
    var category by remember { mutableStateOf(existingProduct?.category ?: "Smartphone") }
    var price by remember { mutableStateOf(existingProduct?.price?.toString() ?: "") }
    var discountPrice by remember { mutableStateOf(existingProduct?.discountPrice?.toString() ?: "") }
    var ram by remember { mutableStateOf(existingProduct?.ram ?: "8 GB") }
    var storage by remember { mutableStateOf(existingProduct?.storage ?: "128 GB") }
    var condition by remember { mutableStateOf(existingProduct?.condition ?: "Brand New") }
    var description by remember { mutableStateOf(existingProduct?.description ?: "") }
    var stockCount by remember { mutableStateOf(existingProduct?.stockCount?.toString() ?: "10") }
    var featuredTag by remember { mutableStateOf(existingProduct?.featuredTag ?: "NONE") }
    var active by remember { mutableStateOf(existingProduct?.active ?: true) }
    var photoBase64 by remember { mutableStateOf(existingProduct?.photoBase64) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                photoBase64 = withContext(Dispatchers.IO) { compressUriToBase64(context, uri) }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existingProduct == null) "Add New Product" else "Edit Product") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Product Type", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("NEW_PHONE" to "New Phone", "USED_PHONE" to "Used Phone", "ACCESSORY" to "Accessory")) { (code, label) ->
                        FilterChip(
                            selected = productType == code,
                            onClick = {
                                productType = code
                                if (code == "ACCESSORY") {
                                    category = StoreConstants.ACCESSORY_CATEGORIES.first()
                                    condition = "Accessory"
                                    ram = ""
                                    storage = ""
                                } else {
                                    category = "Smartphone"
                                    condition = if (code == "NEW_PHONE") "Brand New" else "Like New"
                                    if (ram.isBlank()) ram = "8 GB"
                                    if (storage.isBlank()) storage = "128 GB"
                                }
                            },
                            label = { Text(label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (productType != "ACCESSORY") {
                    Text("Brand", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(StoreConstants.PHONE_BRANDS) { b ->
                            FilterChip(selected = brand == b, onClick = { brand = b }, label = { Text(b) })
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Accessory Brand") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Accessory Category", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(StoreConstants.ACCESSORY_CATEGORIES) { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it.filter { ch -> ch.isDigit() } },
                        label = { Text("MRP (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = discountPrice,
                        onValueChange = { discountPrice = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Offer Price (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (productType != "ACCESSORY") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ram,
                            onValueChange = { ram = it },
                            label = { Text("RAM") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = storage,
                            onValueChange = { storage = it },
                            label = { Text("Storage") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (productType == "USED_PHONE") {
                        Text("Condition", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(StoreConstants.USED_CONDITIONS) { c ->
                                FilterChip(selected = condition == c, onClick = { condition = c }, label = { Text(c) })
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = stockCount,
                    onValueChange = { stockCount = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Stock Quantity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Home Spotlight Tag", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(StoreConstants.FEATURED_TAGS) { tag ->
                        FilterChip(
                            selected = featuredTag == tag,
                            onClick = { featuredTag = tag },
                            label = { Text(tag.replace('_', ' ')) }
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    ) {
                        Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (photoBase64 != null) "Change Photo" else "Upload Photo")
                    }
                    if (photoBase64 != null) {
                        Base64PhotoImage(
                            base64 = photoBase64!!,
                            contentDescription = "Preview",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Visible in Storefront", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mrp = (price.toLongOrNull() ?: 0L).coerceAtLeast(1L)
                    val offer = (discountPrice.toLongOrNull() ?: mrp).coerceIn(1L, mrp)
                    val stock = (stockCount.toLongOrNull() ?: 0L).coerceAtLeast(0L)
                    val imgKey = if (productType == "ACCESSORY") "acc_custom" else "phone_${brand.lowercase()}"
                    onSave(
                        existingProduct?.id,
                        name.ifBlank { "$brand Product" },
                        productType,
                        brand.ifBlank { "Naveen Mobiles" },
                        category,
                        mrp,
                        offer,
                        if (productType == "ACCESSORY") "" else ram,
                        if (productType == "ACCESSORY") "" else storage,
                        condition,
                        description.ifBlank { "Genuine product from Naveen Mobiles." },
                        stock,
                        imgKey,
                        photoBase64,
                        featuredTag,
                        active
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = PureWhite)
            ) {
                Text("Save Product")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AdminQuickStockPriceDialog(
    product: Product,
    onDismiss: () -> Unit,
    onConfirm: (price: Long, discountPrice: Long, stockCount: Long, active: Boolean) -> Unit
) {
    var price by remember { mutableStateOf(product.price.toString()) }
    var discountPrice by remember { mutableStateOf(product.discountPrice.toString()) }
    var stock by remember { mutableStateOf(product.stockCount.toString()) }
    var active by remember { mutableStateOf(product.active) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Price & Stock") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(product.name, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it.filter { ch -> ch.isDigit() } },
                    label = { Text("MRP (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = discountPrice,
                    onValueChange = { discountPrice = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Discount Price (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stock,
                    onValueChange = { stock = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Stock Count") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Active in Storefront")
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val p = (price.toLongOrNull() ?: product.price).coerceAtLeast(1L)
                val d = (discountPrice.toLongOrNull() ?: p).coerceIn(1L, p)
                val s = (stock.toLongOrNull() ?: product.stockCount).coerceAtLeast(0L)
                onConfirm(p, d, s, active)
            }) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AdminListingReviewDialog(
    listing: SecondHandListing,
    approveMode: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (approved: Boolean, notes: String, publishToStore: Boolean, storePrice: Long) -> Unit
) {
    var notes by remember {
        mutableStateOf(
            if (approveMode) "IMEI verified clean. Approved by Naveen Mobiles."
            else "Unable to approve at requested price/condition. Please contact shop on WhatsApp."
        )
    }
    var publishToStore by remember { mutableStateOf(approveMode) }
    var resalePrice by remember { mutableStateOf((listing.expectedPrice + 2000L).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (approveMode) "Approve Second-Hand Phone" else "Reject Listing") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "${listing.brand} ${listing.model} (${listing.ram} / ${listing.storage})",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    "Private IMEI: ${listing.imeiNumber}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricBlue
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Admin Verification Notes") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                if (approveMode) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = publishToStore, onCheckedChange = { publishToStore = it })
                        Text(
                            "Publish to Storefront (IMEI stays private)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (publishToStore) {
                        OutlinedTextField(
                            value = resalePrice,
                            onValueChange = { resalePrice = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Storefront Selling Price (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = (resalePrice.toLongOrNull() ?: listing.expectedPrice).coerceAtLeast(500L)
                    onConfirm(approveMode, notes, approveMode && publishToStore, price)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (approveMode) EmeraldSuccess else CrimsonSale,
                    contentColor = PureWhite
                )
            ) {
                Text(if (approveMode) "Confirm Approval" else "Reject Listing")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AdminOrderUpdateDialog(
    order: Order,
    onDismiss: () -> Unit,
    onConfirm: (status: String, paymentStatus: String, trackingNote: String) -> Unit
) {
    var status by remember { mutableStateOf(order.status) }
    var paymentStatus by remember { mutableStateOf(order.paymentStatus) }
    var trackingNote by remember { mutableStateOf(order.trackingNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Order #${order.id.takeLast(8).uppercase()}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Order Status", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(StoreConstants.ALL_ORDER_STATUSES) { s ->
                        FilterChip(
                            selected = status == s,
                            onClick = { status = s },
                            label = { Text(s.replace('_', ' ')) }
                        )
                    }
                }
                Text("Payment Status (${order.paymentMethod})", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(StoreConstants.PAYMENT_STATUSES) { ps ->
                        FilterChip(
                            selected = paymentStatus == ps,
                            onClick = { paymentStatus = ps },
                            label = { Text(ps) }
                        )
                    }
                }
                OutlinedTextField(
                    value = trackingNote,
                    onValueChange = { trackingNote = it },
                    label = { Text("Customer Tracking Note / Courier AWB") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(status, paymentStatus, trackingNote) }) {
                Text("Save Order")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AdminCreateOfferDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        subtitle: String,
        promoCode: String,
        discountPercent: Long,
        maxDiscountAmount: Long,
        minOrderAmount: Long
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var promoCode by remember { mutableStateOf("") }
    var percent by remember { mutableStateOf("10") }
    var maxCap by remember { mutableStateOf("2000") }
    var minOrder by remember { mutableStateOf("1000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Discount & Offer") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Offer Headline (e.g. Weekend Flash Sale)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Subtitle / Terms") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = promoCode,
                    onValueChange = { promoCode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(20) },
                    label = { Text("Promo Code (e.g. NAVEEN15)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = percent,
                        onValueChange = { percent = it.filter { ch -> ch.isDigit() }.take(2) },
                        label = { Text("Discount %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxCap,
                        onValueChange = { maxCap = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Max Off (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = minOrder,
                    onValueChange = { minOrder = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Min Order Value (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        title.ifBlank { "Special Store Offer" },
                        subtitle.ifBlank { "Exclusive savings at Naveen Mobiles" },
                        promoCode.ifBlank { "SAVE10" },
                        (percent.toLongOrNull() ?: 10L).coerceIn(1L, 90L),
                        (maxCap.toLongOrNull() ?: 1000L).coerceIn(1L, 100000L),
                        (minOrder.toLongOrNull() ?: 0L).coerceAtLeast(0L)
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = PureWhite)
            ) {
                Text("Publish Offer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
