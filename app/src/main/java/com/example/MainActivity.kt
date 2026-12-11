package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutUser
import com.example.data.NaveenRepository
import com.example.data.UiState
import com.example.ui.screens.AccountContactScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrdersTrackingScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SellPhoneScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NaveenMobilesTheme
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.viewmodel.AppDestination
import com.example.viewmodel.MainTab
import com.example.viewmodel.ShopSection
import com.example.viewmodel.StoreViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }
        enableEdgeToEdge()
        setContent {
            NaveenMobilesTheme {
                NaveenMobilesRoot()
            }
        }
    }
}

@Composable
private fun NaveenMobilesRoot() {
    val auth = remember { runCatching { Firebase.auth }.getOrNull() }
    if (auth == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Text(
                text = "Initializing Naveen Mobiles services. Please reopen the app if this persists.",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        return
    }

    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = auth.currentUser })
    } else {
        // Key composition & ViewModel by UID so signing out or switching accounts disposes old listeners cleanly
        key(user.uid) {
            AuthenticatedStoreApp(
                userId = user.uid,
                userName = user.displayName ?: "Naveen Customer",
                userEmail = user.email ?: "",
                isEmailVerified = user.isEmailVerified
            )
        }
    }
}

@Composable
private fun AuthenticatedStoreApp(
    userId: String,
    userName: String,
    userEmail: String,
    isEmailVerified: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: StoreViewModel = viewModel(
        key = userId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                StoreViewModel(
                    repository = NaveenRepository(db),
                    currentUserId = userId,
                    userDisplayName = userName,
                    userEmail = userEmail,
                    isEmailVerified = isEmailVerified
                )
            }
        }
    )

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val destination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val shopSection by viewModel.shopSection.collectAsStateWithLifecycle()
    val selectedBrand by viewModel.selectedBrand.collectAsStateWithLifecycle()
    val selectedAccessoryCategory by viewModel.selectedAccessoryCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val productsState by viewModel.productsState.collectAsStateWithLifecycle()
    val offersState by viewModel.offersState.collectAsStateWithLifecycle()
    val listingsState by viewModel.listingsState.collectAsStateWithLifecycle()
    val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
    val cartState by viewModel.cartState.collectAsStateWithLifecycle()
    val wishlistState by viewModel.wishlistState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()

    val allProducts = (productsState as? UiState.Success)?.data ?: emptyList()
    val allOffers = (offersState as? UiState.Success)?.data ?: emptyList()
    val cartItems = (cartState as? UiState.Success)?.data ?: emptyList()
    val wishlistItems = (wishlistState as? UiState.Success)?.data ?: emptyList()
    val allOrders = (ordersState as? UiState.Success)?.data ?: emptyList()
    val profile = (profileState as? UiState.Success)?.data

    val wishlistIds = remember(wishlistItems) { wishlistItems.map { it.productId }.toSet() }
    val cartCount = remember(cartItems) { cartItems.sumOf { it.quantity }.toInt() }
    val myOrdersCount = remember(allOrders, userId) { allOrders.count { it.userId == userId } }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 680.dp

        val showMainNav = destination is AppDestination.MainTabs

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && showMainNav) {
                NavigationRail(
                    containerColor = ObsidianBlack,
                    contentColor = PureWhite,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                TabIconWithBadge(tab = tab, selected = selected, cartCount = cartCount)
                            },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("nav_tab_${tab.name}")
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (!useNavRail && showMainNav) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 4.dp
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = selectedTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        TabIconWithBadge(tab = tab, selected = selected, cartCount = cartCount)
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PureWhite,
                                        selectedTextColor = ElectricBlue,
                                        indicatorColor = ElectricBlue,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.name}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    AnimatedContent(
                        targetState = destination,
                        label = "AppDestinationTransition"
                    ) { targetDest ->
                        when (targetDest) {
                            AppDestination.MainTabs -> {
                                when (selectedTab) {
                                    MainTab.HOME -> HomeScreen(
                                        productsState = productsState,
                                        offersState = offersState,
                                        wishlistProductIds = wishlistIds,
                                        cartCount = cartCount,
                                        searchQuery = searchQuery,
                                        isAdmin = isAdmin,
                                        onSearchChange = viewModel::setSearchQuery,
                                        onProductClick = { p -> viewModel.navigateTo(AppDestination.ProductDetail(p.id)) },
                                        onToggleWishlist = viewModel::toggleWishlist,
                                        onAddToCart = viewModel::addToCart,
                                        onOpenShop = viewModel::openShop,
                                        onOpenSell = { viewModel.selectTab(MainTab.SELL) },
                                        onOpenCart = { viewModel.selectTab(MainTab.CART) },
                                        onOpenWishlist = { viewModel.navigateTo(AppDestination.Wishlist) },
                                        onOpenAdmin = { viewModel.navigateTo(AppDestination.AdminPanel) },
                                        onCopyPromo = { code -> viewModel.showToast("Promo code $code copied!") },
                                        onSeedCatalog = viewModel::seedCatalog
                                    )

                                    MainTab.SHOP -> ShopScreen(
                                        productsState = productsState,
                                        selectedSection = shopSection,
                                        selectedBrand = selectedBrand,
                                        selectedAccessoryCategory = selectedAccessoryCategory,
                                        wishlistProductIds = wishlistIds,
                                        onSelectSection = viewModel::setShopSection,
                                        onSelectBrand = viewModel::setSelectedBrand,
                                        onSelectAccessoryCategory = viewModel::setSelectedAccessoryCategory,
                                        onProductClick = { p -> viewModel.navigateTo(AppDestination.ProductDetail(p.id)) },
                                        onToggleWishlist = viewModel::toggleWishlist,
                                        onAddToCart = viewModel::addToCart
                                    )

                                    MainTab.SELL -> SellPhoneScreen(
                                        currentUserId = userId,
                                        defaultName = userName,
                                        profile = profile,
                                        listingsState = listingsState,
                                        isBusy = isBusy,
                                        onSubmitListing = viewModel::submitSecondHandListing,
                                        onDeleteListing = viewModel::deleteListing,
                                        onShowMessage = viewModel::showToast
                                    )

                                    MainTab.CART -> CartScreen(
                                        cartState = cartState,
                                        onUpdateQty = viewModel::updateCartQuantity,
                                        onRemove = viewModel::removeFromCart,
                                        onExploreShop = { viewModel.openShop(ShopSection.NEW_PHONES) },
                                        onProceedToCheckout = { viewModel.navigateTo(AppDestination.Checkout(null)) }
                                    )

                                    MainTab.ACCOUNT -> AccountContactScreen(
                                        userName = userName,
                                        userEmail = userEmail,
                                        profile = profile,
                                        isAdmin = isAdmin,
                                        ordersCount = myOrdersCount,
                                        wishlistCount = wishlistItems.size,
                                        onOpenOrders = { viewModel.navigateTo(AppDestination.OrderTracking(null)) },
                                        onOpenWishlist = { viewModel.navigateTo(AppDestination.Wishlist) },
                                        onOpenAdmin = { viewModel.navigateTo(AppDestination.AdminPanel) },
                                        onSaveProfile = viewModel::saveProfile,
                                        onSignOut = {
                                            signOutUser(credentialManager, scope)
                                        }
                                    )
                                }
                            }

                            is AppDestination.ProductDetail -> {
                                val prod = allProducts.firstOrNull { it.id == targetDest.productId }
                                ProductDetailScreen(
                                    product = prod,
                                    isWishlisted = prod != null && prod.id in wishlistIds,
                                    onBack = { viewModel.navigateBack() },
                                    onToggleWishlist = viewModel::toggleWishlist,
                                    onAddToCart = viewModel::addToCart,
                                    onBuyNow = { p -> viewModel.navigateTo(AppDestination.Checkout(p)) }
                                )
                            }

                            is AppDestination.Checkout -> {
                                CheckoutScreen(
                                    buyNowProduct = targetDest.buyNowProduct,
                                    cartItems = cartItems,
                                    offers = allOffers,
                                    defaultName = userName,
                                    profile = profile,
                                    isBusy = isBusy,
                                    onBack = { viewModel.navigateBack() },
                                    onPlaceOrder = { name, phone, addr, items, sub, disc, code, payMethod, upiRef, clearIds ->
                                        viewModel.placeOrder(
                                            customerName = name,
                                            customerPhone = phone,
                                            shippingAddress = addr,
                                            items = items,
                                            subtotal = sub,
                                            discountAmount = disc,
                                            promoCode = code,
                                            paymentMethod = payMethod,
                                            upiRefId = upiRef,
                                            clearCartIds = clearIds
                                        ) { newOrderId ->
                                            viewModel.selectTab(MainTab.ACCOUNT)
                                            viewModel.navigateTo(AppDestination.OrderTracking(newOrderId))
                                        }
                                    },
                                    onShowMessage = viewModel::showToast
                                )
                            }

                            is AppDestination.OrderTracking -> {
                                OrdersTrackingScreen(
                                    currentUserId = userId,
                                    ordersState = ordersState,
                                    onBack = { viewModel.navigateBack() },
                                    onCancelOrder = viewModel::cancelOrder
                                )
                            }

                            AppDestination.Wishlist -> {
                                WishlistScreen(
                                    wishlistItems = wishlistItems,
                                    allProducts = allProducts,
                                    onBack = { viewModel.navigateBack() },
                                    onOpenProduct = { prodId -> viewModel.navigateTo(AppDestination.ProductDetail(prodId)) },
                                    onAddToCart = viewModel::addToCart,
                                    onRemoveWishlist = { prod -> viewModel.toggleWishlist(prod, true) }
                                )
                            }

                            AppDestination.AdminPanel -> {
                                AdminPanelScreen(
                                    productsState = productsState,
                                    offersState = offersState,
                                    listingsState = listingsState,
                                    ordersState = ordersState,
                                    onBack = { viewModel.navigateBack() },
                                    onSeedCatalog = viewModel::seedCatalog,
                                    onSaveProduct = viewModel::saveProduct,
                                    onQuickUpdateProduct = viewModel::quickUpdateProduct,
                                    onDeleteProduct = viewModel::deleteProduct,
                                    onReviewListing = viewModel::reviewListing,
                                    onUpdateOrder = viewModel::updateOrderStatus,
                                    onCreateOffer = viewModel::saveOffer,
                                    onToggleOffer = viewModel::toggleOffer,
                                    onDeleteOffer = viewModel::deleteOffer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(tab: MainTab, selected: Boolean, cartCount: Int) {
    val icon: ImageVector = when (tab) {
        MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        MainTab.SHOP -> if (selected) Icons.Filled.Storefront else Icons.Outlined.Storefront
        MainTab.SELL -> if (selected) Icons.Filled.SwapHoriz else Icons.Outlined.SwapHoriz
        MainTab.CART -> if (selected) Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart
        MainTab.ACCOUNT -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
    }
    if (tab == MainTab.CART && cartCount > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = ElectricBlue, contentColor = PureWhite) {
                    Text(cartCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}
