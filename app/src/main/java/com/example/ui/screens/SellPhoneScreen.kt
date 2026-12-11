package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.SecondHandListing
import com.example.data.StoreConstants
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.compressUriToBase64
import com.example.data.formatInr
import com.example.data.openWhatsApp
import com.example.ui.components.Base64PhotoImage
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusPill
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.CrimsonSale
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SellPhoneScreen(
    currentUserId: String,
    defaultName: String,
    profile: UserProfile?,
    listingsState: UiState<List<SecondHandListing>>,
    isBusy: Boolean,
    onSubmitListing: (
        sellerName: String,
        sellerPhone: String,
        brand: String,
        model: String,
        ram: String,
        storage: String,
        condition: String,
        expectedPrice: Long,
        imeiNumber: String,
        description: String,
        photoBase64List: List<String>,
        onSuccess: () -> Unit
    ) -> Unit,
    onDeleteListing: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Sell Form, 1 = My Listings

    // Form state
    var brand by remember { mutableStateOf(StoreConstants.PHONE_BRANDS.first()) }
    var model by remember { mutableStateOf("") }
    var ram by remember { mutableStateOf("8 GB") }
    var storage by remember { mutableStateOf("128 GB") }
    var condition by remember { mutableStateOf("Like New") }
    var expectedPrice by remember { mutableStateOf("") }
    var imei by remember { mutableStateOf("") }
    var sellerName by remember(profile?.displayName) {
        mutableStateOf(profile?.displayName?.ifBlank { defaultName } ?: defaultName)
    }
    var sellerPhone by remember(profile?.phone) {
        mutableStateOf(profile?.phone ?: "")
    }
    var description by remember { mutableStateOf("") }
    var photos by remember { mutableStateOf<List<String>>(emptyList()) }
    var isProcessingPhoto by remember { mutableStateOf(false) }

    val myListings = remember(listingsState, currentUserId) {
        ((listingsState as? UiState.Success)?.data ?: emptyList())
            .filter { it.userId == currentUserId }
    }

    // Zero-permission Android Photo Picker (Google Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 3)
    ) { uris ->
        if (uris.isNotEmpty()) {
            isProcessingPhoto = true
            scope.launch {
                val compressed = withContext(Dispatchers.IO) {
                    uris.take(3).mapNotNull { compressUriToBase64(context, it) }
                }
                photos = (photos + compressed).take(3)
                isProcessingPhoto = false
                if (compressed.isEmpty()) {
                    onShowMessage("Could not process selected photo. Try another image.")
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Surface(color = ObsidianBlack, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Sell Your Phone",
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite
                )
                Text(
                    text = "Get an instant verified offer from Naveen Mobiles. Your IMEI stays strictly private.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.72f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Sell a Phone", "My Listings (${myListings.size})").forEachIndexed { idx, label ->
                        val sel = activeTab == idx
                        Surface(
                            onClick = { activeTab = idx },
                            shape = RoundedCornerShape(12.dp),
                            color = if (sel) ElectricBlue else PureWhite.copy(alpha = 0.12f),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sell_tab_$idx")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
            if (activeTab == 0) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Photo Upload Section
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
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Upload Phone Pictures", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "Up to 3 clear photos (front, back & sides)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        enabled = photos.size < 3 && !isProcessingPhoto,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("sell_upload_photo_button")
                                    ) {
                                        Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Add")
                                    }
                                }

                                if (isProcessingPhoto) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Text("Optimizing photo...", style = MaterialTheme.typography.bodySmall)
                                    }
                                }

                                if (photos.isNotEmpty()) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        itemsIndexed(photos) { index, b64 ->
                                            Box(modifier = Modifier.size(86.dp)) {
                                                Base64PhotoImage(
                                                    base64 = b64,
                                                    contentDescription = "Uploaded phone photo ${index + 1}",
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .clip(RoundedCornerShape(12.dp))
                                                )
                                                IconButton(
                                                    onClick = { photos = photos.filterIndexed { i, _ -> i != index } },
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .size(26.dp)
                                                ) {
                                                    Surface(shape = CircleShape, color = ObsidianBlack.copy(alpha = 0.75f)) {
                                                        Icon(
                                                            Icons.Filled.Close,
                                                            contentDescription = "Remove photo",
                                                            tint = PureWhite,
                                                            modifier = Modifier.padding(3.dp).size(14.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Brand Selection
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Select Brand", style = MaterialTheme.typography.titleSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(StoreConstants.PHONE_BRANDS) { item ->
                                    FilterChip(
                                        selected = brand == item,
                                        onClick = { brand = item },
                                        label = { Text(item) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ElectricBlue,
                                            selectedLabelColor = PureWhite
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Model Name
                    item {
                        OutlinedTextField(
                            value = model,
                            onValueChange = { model = it },
                            label = { Text("Phone Model (e.g. iPhone 14 Pro, Galaxy S23)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sell_model_input")
                        )
                    }

                    // RAM Selector
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("RAM", style = MaterialTheme.typography.titleSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(StoreConstants.RAM_OPTIONS) { opt ->
                                    FilterChip(
                                        selected = ram == opt,
                                        onClick = { ram = opt },
                                        label = { Text(opt) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ObsidianBlack,
                                            selectedLabelColor = PureWhite
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Storage Selector
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Storage", style = MaterialTheme.typography.titleSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(StoreConstants.STORAGE_OPTIONS) { opt ->
                                    FilterChip(
                                        selected = storage == opt,
                                        onClick = { storage = opt },
                                        label = { Text(opt) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ObsidianBlack,
                                            selectedLabelColor = PureWhite
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Condition Selector
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Phone Condition", style = MaterialTheme.typography.titleSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(StoreConstants.USED_CONDITIONS) { cond ->
                                    FilterChip(
                                        selected = condition == cond,
                                        onClick = { condition = cond },
                                        label = { Text(cond) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ElectricBlue,
                                            selectedLabelColor = PureWhite
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Expected Price + Private IMEI
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = expectedPrice,
                                onValueChange = { expectedPrice = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Expected Selling Price (₹)") },
                                prefix = { Text("₹ ") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sell_price_input")
                            )

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ElectricBlue.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Lock,
                                            contentDescription = "Private IMEI",
                                            tint = ElectricBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Private IMEI Verification (Shop Admin Only)",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ElectricBlue
                                        )
                                    }
                                    OutlinedTextField(
                                        value = imei,
                                        onValueChange = { imei = it.filter { ch -> ch.isDigit() }.take(17) },
                                        label = { Text("15-Digit IMEI Number (Dial *#06#)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("sell_imei_input")
                                    )
                                    Text(
                                        text = "Protected by Firestore security rules. Never shown to other customers.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Seller Contact & Notes
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = sellerName,
                                onValueChange = { sellerName = it },
                                label = { Text("Your Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = sellerPhone,
                                onValueChange = { sellerPhone = it.take(16) },
                                label = { Text("WhatsApp / Mobile Number") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sell_phone_input")
                            )
                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Details (Box, Bill, Battery Health, Scratches)") },
                                minLines = 3,
                                maxLines = 4,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Submit & WhatsApp CTA
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val priceLong = expectedPrice.toLongOrNull() ?: 0L
                                    when {
                                        model.isBlank() -> onShowMessage("Please enter your phone model.")
                                        priceLong < 500L -> onShowMessage("Enter a valid expected price (min ₹500).")
                                        imei.length !in 14..17 -> onShowMessage("Enter a valid 15-digit IMEI number.")
                                        sellerPhone.trim().length < 7 -> onShowMessage("Enter your contact phone number.")
                                        else -> {
                                            onSubmitListing(
                                                sellerName.ifBlank { defaultName },
                                                sellerPhone,
                                                brand,
                                                model,
                                                ram,
                                                storage,
                                                condition,
                                                priceLong,
                                                imei,
                                                description,
                                                photos
                                            ) {
                                                model = ""
                                                expectedPrice = ""
                                                imei = ""
                                                description = ""
                                                photos = emptyList()
                                                activeTab = 1
                                            }
                                        }
                                    }
                                },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricBlue,
                                    contentColor = PureWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("submit_listing_button")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PureWhite, strokeWidth = 2.dp)
                                } else {
                                    Text(
                                        "Submit for Verification",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    val summary = "Hi Naveen Mobiles, I want to sell my $brand ${model.ifBlank { "smartphone" }} ($ram / $storage, Condition: $condition). Expected price: ₹${expectedPrice.ifBlank { "Negotiable" }}."
                                    openWhatsApp(context, summary)
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, WhatsAppGreen),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("sell_whatsapp_button")
                            ) {
                                Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Contact Naveen Mobiles on WhatsApp", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else {
                // My Listings Tab
                if (myListings.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Filled.PhoneAndroid,
                        title = "No phone submissions yet",
                        subtitle = "Submit your old smartphone to get a quick verification and cash quote from Naveen Mobiles.",
                        actionLabel = "List Your Phone",
                        onAction = { activeTab = 0 }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(myListings, key = { it.id }) { listing ->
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
                                            Text(
                                                text = "${listing.brand} ${listing.model}",
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = "${listing.ram} • ${listing.storage} • ${listing.condition}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        StatusPill(status = listing.status)
                                    }

                                    if (listing.photoBase64List.isNotEmpty()) {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(listing.photoBase64List) { photo ->
                                                Base64PhotoImage(
                                                    base64 = photo,
                                                    contentDescription = "Listing photo",
                                                    modifier = Modifier
                                                        .size(64.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Expected: ${formatInr(listing.expectedPrice)}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = ElectricBlue
                                        )
                                        val maskedImei = "••••••${listing.imeiNumber.takeLast(4)}"
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.Lock,
                                                contentDescription = "Private IMEI",
                                                tint = CobaltGlow,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "IMEI $maskedImei",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    if (listing.adminNotes.isNotBlank()) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Shop Review: ${listing.adminNotes}",
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }

                                    if (listing.status == "PENDING") {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            OutlinedButton(
                                                onClick = { onDeleteListing(listing.id) },
                                                border = BorderStroke(1.dp, CrimsonSale.copy(alpha = 0.5f)),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonSale)
                                            ) {
                                                Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Withdraw")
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
}
