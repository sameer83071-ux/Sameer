package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Offer
import com.example.data.Product
import com.example.data.StoreConstants
import com.example.data.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.NaveenBrandLockup
import com.example.ui.components.ProductCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.accessoryIconForCategory
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.viewmodel.ShopSection

@Composable
fun HomeScreen(
    productsState: UiState<List<Product>>,
    offersState: UiState<List<Offer>>,
    wishlistProductIds: Set<String>,
    cartCount: Int,
    searchQuery: String,
    isAdmin: Boolean,
    onSearchChange: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleWishlist: (Product, Boolean) -> Unit,
    onAddToCart: (Product) -> Unit,
    onOpenShop: (ShopSection, String?, String?) -> Unit,
    onOpenSell: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenAdmin: () -> Unit,
    onCopyPromo: (String) -> Unit,
    onSeedCatalog: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val allProducts = (productsState as? UiState.Success)?.data?.filter { it.active } ?: emptyList()
    val offers = (offersState as? UiState.Success)?.data?.filter { it.active } ?: emptyList()

    val searchResults = remember(allProducts, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) emptyList()
        else allProducts.filter {
            it.name.lowercase().contains(q) ||
                it.brand.lowercase().contains(q) ||
                it.category.lowercase().contains(q) ||
                it.ram.lowercase().contains(q) ||
                it.storage.lowercase().contains(q)
        }
    }

    val newArrivals = remember(allProducts) {
        allProducts.filter { it.featuredTag == "NEW_ARRIVAL" || it.productType == "NEW_PHONE" }.take(8)
    }
    val bestSellers = remember(allProducts) {
        allProducts.filter { it.featuredTag == "BEST_SELLER" || it.hasDiscount }.take(8)
    }
    val secondHandDeals = remember(allProducts) {
        allProducts.filter { it.productType == "USED_PHONE" }.take(8)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Brand Header + Quick Actions
        item {
            Surface(
                color = ObsidianBlack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NaveenBrandLockup(darkSurface = true)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isAdmin) {
                                IconButton(
                                    onClick = onOpenAdmin,
                                    modifier = Modifier.testTag("home_admin_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = "Open Admin Panel",
                                        tint = CobaltGlow
                                    )
                                }
                            }
                            IconButton(
                                onClick = onOpenWishlist,
                                modifier = Modifier.testTag("home_wishlist_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FavoriteBorder,
                                    contentDescription = "Wishlist",
                                    tint = PureWhite
                                )
                            }
                            IconButton(
                                onClick = onOpenCart,
                                modifier = Modifier.testTag("home_cart_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (cartCount > 0) {
                                            Badge(containerColor = ElectricBlue, contentColor = PureWhite) {
                                                Text(cartCount.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ShoppingCart,
                                        contentDescription = "Shopping Cart",
                                        tint = PureWhite
                                    )
                                }
                            }
                        }
                    }

                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                text = "Search iPhone, Samsung, UV Glass, Chargers...",
                                color = Color(0xFF94A3B8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search products",
                                tint = CobaltGlow
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear search",
                                        tint = PureWhite
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF151E31),
                            unfocusedContainerColor = Color(0xFF151E31),
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = Color(0xFF283548),
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            cursorColor = CobaltGlow
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input")
                    )
                }
            }
        }

        // Live Search Results Mode
        if (searchQuery.isNotBlank()) {
            item {
                Text(
                    text = "Search Results (${searchResults.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            if (searchResults.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Filled.Search,
                        title = "No matching products",
                        subtitle = "Try searching by brand (Apple, OnePlus, Vivo) or accessory type (Tempered Glass, Power Bank)."
                    )
                }
            } else {
                items(searchResults.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { prod ->
                            ProductCard(
                                product = prod,
                                isWishlisted = prod.id in wishlistProductIds,
                                onProductClick = { onProductClick(prod) },
                                onToggleWishlist = { onToggleWishlist(prod, prod.id in wishlistProductIds) },
                                onAddToCart = { onAddToCart(prod) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            return@LazyColumn
        }

        // Loading / Error / Empty Catalog Handling
        when (productsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ElectricBlue)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    EmptyStateView(
                        icon = Icons.Filled.Storefront,
                        title = "Store Sync Issue",
                        subtitle = productsState.message
                    )
                }
            }
            is UiState.Success -> {
                if (allProducts.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.Storefront,
                            title = "Catalog Is Being Stocked",
                            subtitle = if (isAdmin) {
                                "Tap below to load Naveen Mobiles smartphones, certified pre-owned deals, and all 14 accessory categories."
                            } else {
                                "Naveen Mobiles is updating live inventory. Please check back shortly."
                            },
                            actionLabel = if (isAdmin) "Load Store Catalog" else null,
                            onAction = if (isAdmin) onSeedCatalog else null
                        )
                    }
                }
            }
        }

        // Hero Flagship Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(210.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOpenShop(ShopSection.NEW_PHONES, null, null) }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_flagship_1796991620520),
                    contentDescription = "Flagship Smartphones Collection",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.92f),
                                    ObsidianBlack.copy(alpha = 0.5f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(20.dp)
                        .fillMaxWidth(0.72f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = ElectricBlue,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "FLAGSHIP 5G STORE",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "Latest Smartphones.\nBest Store Prices.",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite
                    )
                    Text(
                        text = "Genuine warranty • Instant UPI & COD",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )
                    Button(
                        onClick = { onOpenShop(ShopSection.NEW_PHONES, null, null) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PureWhite,
                            contentColor = ObsidianBlack
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("hero_shop_phones_button")
                    ) {
                        Text("Explore Phones", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Special Offers & Discounts Carousel
        if (offers.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Special Offers & Discounts",
                        subtitle = "Tap any code to copy for checkout",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(offers, key = { it.id }) { offer ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ObsidianBlack,
                                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .width(260.dp)
                                    .clickable {
                                        clipboard.setText(AnnotatedString(offer.promoCode))
                                        onCopyPromo(offer.promoCode)
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.LocalOffer,
                                                contentDescription = "Offer",
                                                tint = CobaltGlow,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "${offer.discountPercent}% OFF",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = CobaltGlow
                                            )
                                        }
                                        Surface(
                                            color = ElectricBlue.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = offer.promoCode,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = PureWhite
                                                )
                                                Icon(
                                                    imageVector = Icons.Filled.ContentCopy,
                                                    contentDescription = "Copy promo code",
                                                    tint = PureWhite,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = offer.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = offer.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF94A3B8),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top Smartphone Brands Strip (All 9 Brands)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Shop by Brand",
                    actionLabel = "All Phones",
                    onActionClick = { onOpenShop(ShopSection.NEW_PHONES, null, null) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(StoreConstants.PHONE_BRANDS) { brand ->
                        Surface(
                            onClick = { onOpenShop(ShopSection.NEW_PHONES, brand, null) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("brand_chip_$brand")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = ElectricBlue.copy(alpha = 0.12f),
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Smartphone,
                                            contentDescription = brand,
                                            tint = ElectricBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = brand,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // New Arrivals Carousel
        if (newArrivals.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "New Arrivals",
                        subtitle = "Fresh factory-sealed smartphones",
                        actionLabel = "See All",
                        onActionClick = { onOpenShop(ShopSection.NEW_PHONES, null, null) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(newArrivals, key = { "new_${it.id}" }) { product ->
                            ProductCard(
                                product = product,
                                isWishlisted = product.id in wishlistProductIds,
                                onProductClick = { onProductClick(product) },
                                onToggleWishlist = { onToggleWishlist(product, product.id in wishlistProductIds) },
                                onAddToCart = { onAddToCart(product) },
                                modifier = Modifier.width(182.dp)
                            )
                        }
                    }
                }
            }
        }

        // Second-Hand Phone Deals Banner + Sell CTA
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(176.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenSell)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_secondhand_banner_1796991622165),
                        contentDescription = "Certified Second-Hand Phones",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ObsidianBlack.copy(alpha = 0.92f),
                                        ObsidianBlack.copy(alpha = 0.45f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "BUY & SELL USED PHONES",
                            style = MaterialTheme.typography.labelSmall,
                            color = CobaltGlow
                        )
                        Text(
                            text = "Get Top Value for\nYour Old Smartphone",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onOpenSell,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricBlue,
                                    contentColor = PureWhite
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("home_sell_phone_cta")
                            ) {
                                Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sell Now", style = MaterialTheme.typography.labelLarge)
                            }
                            Surface(
                                onClick = { onOpenShop(ShopSection.SECOND_HAND, null, null) },
                                shape = RoundedCornerShape(10.dp),
                                color = PureWhite.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "Browse Deals",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                if (secondHandDeals.isNotEmpty()) {
                    SectionHeader(
                        title = "Second-Hand Phone Deals",
                        subtitle = "IMEI-verified & shop warranty included",
                        actionLabel = "View All",
                        onActionClick = { onOpenShop(ShopSection.SECOND_HAND, null, null) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(secondHandDeals, key = { "used_${it.id}" }) { product ->
                            ProductCard(
                                product = product,
                                isWishlisted = product.id in wishlistProductIds,
                                onProductClick = { onProductClick(product) },
                                onToggleWishlist = { onToggleWishlist(product, product.id in wishlistProductIds) },
                                onAddToCart = { onAddToCart(product) },
                                modifier = Modifier.width(182.dp)
                            )
                        }
                    }
                }
            }
        }

        // Best-Selling Products Carousel
        if (bestSellers.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Best-Selling Products",
                        subtitle = "Customer favorites at Naveen Mobiles",
                        actionLabel = "Shop All",
                        onActionClick = { onOpenShop(ShopSection.NEW_PHONES, null, null) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(bestSellers, key = { "best_${it.id}" }) { product ->
                            ProductCard(
                                product = product,
                                isWishlisted = product.id in wishlistProductIds,
                                onProductClick = { onProductClick(product) },
                                onToggleWishlist = { onToggleWishlist(product, product.id in wishlistProductIds) },
                                onAddToCart = { onAddToCart(product) },
                                modifier = Modifier.width(182.dp)
                            )
                        }
                    }
                }
            }
        }

        // Accessories Hub Banner + All 14 Categories Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(155.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenShop(ShopSection.ACCESSORIES, null, null) }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_accessories_hero_1796991623694),
                        contentDescription = "Mobile Accessories",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.88f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "14 ACCESSORY CATEGORIES",
                                style = MaterialTheme.typography.labelSmall,
                                color = CobaltGlow
                            )
                            Text(
                                text = "Pro Cases, Glasses & Audio",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                        }
                        Surface(
                            color = ElectricBlue,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Explore",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(StoreConstants.ACCESSORY_CATEGORIES) { category ->
                        Surface(
                            onClick = { onOpenShop(ShopSection.ACCESSORIES, null, category) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = accessoryIconForCategory(category),
                                    contentDescription = category,
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
