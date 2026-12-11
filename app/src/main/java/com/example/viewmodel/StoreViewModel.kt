package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CartItem
import com.example.data.NaveenRepository
import com.example.data.Offer
import com.example.data.Order
import com.example.data.OrderItem
import com.example.data.Product
import com.example.data.SecondHandListing
import com.example.data.StoreConstants
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WishlistItem
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab(val label: String) {
    HOME("Home"),
    SHOP("Shop"),
    SELL("Sell"),
    CART("Cart"),
    ACCOUNT("Account")
}

enum class ShopSection(val label: String) {
    NEW_PHONES("New Phones"),
    SECOND_HAND("Second-Hand"),
    ACCESSORIES("Accessories")
}

sealed interface AppDestination {
    data object MainTabs : AppDestination
    data class ProductDetail(val productId: String) : AppDestination
    data class Checkout(val buyNowProduct: Product? = null) : AppDestination
    data class OrderTracking(val focusOrderId: String? = null) : AppDestination
    data object Wishlist : AppDestination
    data object AdminPanel : AppDestination
}

@OptIn(ExperimentalCoroutinesApi::class)
class StoreViewModel(
    private val repository: NaveenRepository,
    val currentUserId: String,
    val userDisplayName: String,
    val userEmail: String,
    isEmailVerified: Boolean
) : ViewModel() {

    private val initialAdminGuess =
        isEmailVerified && userEmail.equals(StoreConstants.ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true)

    private val _isAdmin = MutableStateFlow(initialAdminGuess)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _backStack = MutableStateFlow<List<AppDestination>>(listOf(AppDestination.MainTabs))
    val currentDestination: StateFlow<AppDestination> = _backStack
        .map { it.lastOrNull() ?: AppDestination.MainTabs }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppDestination.MainTabs)

    // Catalog filter state
    private val _shopSection = MutableStateFlow(ShopSection.NEW_PHONES)
    val shopSection: StateFlow<ShopSection> = _shopSection.asStateFlow()

    private val _selectedBrand = MutableStateFlow<String?>(null)
    val selectedBrand: StateFlow<String?> = _selectedBrand.asStateFlow()

    private val _selectedAccessoryCategory = MutableStateFlow<String?>(null)
    val selectedAccessoryCategory: StateFlow<String?> = _selectedAccessoryCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    // Reactive Firestore Streams (Two-tier error unwrapping)
    val productsState: StateFlow<UiState<List<Product>>> = _isAdmin
        .flatMapLatest { admin -> repository.observeProducts(admin) }
        .toUiState("Failed to load products")

    val offersState: StateFlow<UiState<List<Offer>>> = _isAdmin
        .flatMapLatest { admin -> repository.observeOffers(admin) }
        .toUiState("Failed to load offers")

    val listingsState: StateFlow<UiState<List<SecondHandListing>>> = _isAdmin
        .flatMapLatest { admin -> repository.observeListings(currentUserId, admin) }
        .toUiState("Failed to load phone listings")

    val ordersState: StateFlow<UiState<List<Order>>> = _isAdmin
        .flatMapLatest { admin -> repository.observeOrders(currentUserId, admin) }
        .toUiState("Failed to load orders")

    val cartState: StateFlow<UiState<List<CartItem>>> = repository.observeCart(currentUserId)
        .toUiState("Failed to load cart")

    val wishlistState: StateFlow<UiState<List<WishlistItem>>> = repository.observeWishlist(currentUserId)
        .toUiState("Failed to load wishlist")

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .toUiState("Failed to load profile")

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, userDisplayName, userEmail)
            val user = Firebase.auth.currentUser
            if (user != null) {
                val adminConfirmed = repository.checkIsAdmin(user)
                _isAdmin.value = adminConfirmed
                if (adminConfirmed) {
                    repository.seedInitialCatalogIfEmpty()
                }
            }
        }
    }

    private fun <T> Flow<T>.toUiState(fallbackMessage: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackMessage, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: fallbackMessage))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    // --- NAVIGATION ---

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        _backStack.value = listOf(AppDestination.MainTabs)
    }

    fun openShop(section: ShopSection, brand: String? = null, accessoryCategory: String? = null) {
        _shopSection.value = section
        _selectedBrand.value = brand
        _selectedAccessoryCategory.value = accessoryCategory
        _selectedTab.value = MainTab.SHOP
        _backStack.value = listOf(AppDestination.MainTabs)
    }

    fun setShopSection(section: ShopSection) {
        _shopSection.value = section
    }

    fun setSelectedBrand(brand: String?) {
        _selectedBrand.value = brand
    }

    fun setSelectedAccessoryCategory(category: String?) {
        _selectedAccessoryCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun navigateTo(destination: AppDestination) {
        _backStack.value = _backStack.value + destination
    }

    fun navigateBack(): Boolean {
        val current = _backStack.value
        if (current.size > 1) {
            _backStack.value = current.dropLast(1)
            return true
        }
        return false
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    // --- CUSTOMER ACTIONS ---

    fun addToCart(product: Product) {
        viewModelScope.launch {
            val res = repository.addToCart(currentUserId, product, 1L)
            res.onSuccess { _toastMessage.value = "Added ${product.name} to cart" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not add to cart" }
        }
    }

    fun updateCartQuantity(productId: String, newQty: Long) {
        viewModelScope.launch {
            repository.updateCartQuantity(currentUserId, productId, newQty)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to update cart" }
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            repository.removeFromCart(currentUserId, productId)
                .onSuccess { _toastMessage.value = "Removed from cart" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to remove item" }
        }
    }

    fun toggleWishlist(product: Product, currentlySaved: Boolean) {
        viewModelScope.launch {
            repository.toggleWishlist(currentUserId, product, currentlySaved)
                .onSuccess {
                    _toastMessage.value = if (currentlySaved) "Removed from wishlist" else "Saved to wishlist"
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Wishlist update failed" }
        }
    }

    fun saveProfile(name: String, phone: String, address: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateUserProfile(currentUserId, name, userEmail, phone, address)
                .onSuccess { _toastMessage.value = "Profile saved" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not save profile" }
            _isBusy.value = false
        }
    }

    fun placeOrder(
        customerName: String,
        customerPhone: String,
        shippingAddress: String,
        items: List<OrderItem>,
        subtotal: Long,
        discountAmount: Long,
        promoCode: String,
        paymentMethod: String,
        upiRefId: String,
        clearCartIds: List<String>,
        onOrderPlaced: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            // Also persist user's contact & shipping address for faster future checkouts
            repository.updateUserProfile(currentUserId, customerName, userEmail, customerPhone, shippingAddress)
            val result = repository.placeOrder(
                userId = currentUserId,
                customerName = customerName,
                customerPhone = customerPhone,
                shippingAddress = shippingAddress,
                items = items,
                subtotal = subtotal,
                discountAmount = discountAmount,
                promoCode = promoCode,
                paymentMethod = paymentMethod,
                upiRefId = upiRefId,
                clearCartIds = clearCartIds
            )
            _isBusy.value = false
            result.onSuccess { orderId ->
                _toastMessage.value = "Order placed successfully!"
                onOrderPlaced(orderId)
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Order placement failed"
            }
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            repository.cancelOrder(orderId)
                .onSuccess { _toastMessage.value = "Order cancelled" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not cancel order" }
        }
    }

    fun submitSecondHandListing(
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
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitSecondHandListing(
                userId = currentUserId,
                sellerName = sellerName,
                sellerPhone = sellerPhone,
                brand = brand,
                model = model,
                ram = ram,
                storage = storage,
                condition = condition,
                expectedPrice = expectedPrice,
                imeiNumber = imeiNumber,
                description = description,
                photoBase64List = photoBase64List
            )
            _isBusy.value = false
            res.onSuccess {
                _toastMessage.value = "Listing submitted for Naveen Mobiles verification!"
                onSuccess()
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Submission failed"
            }
        }
    }

    fun deleteListing(listingId: String) {
        viewModelScope.launch {
            repository.deleteListing(listingId)
                .onSuccess { _toastMessage.value = "Listing removed" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to remove listing" }
        }
    }

    // --- ADMIN ACTIONS ---

    fun seedCatalog() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.seedInitialCatalogIfEmpty()
                .onSuccess { seeded ->
                    _toastMessage.value = if (seeded) "Store catalog populated!" else "Catalog already has products"
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Seed failed" }
            _isBusy.value = false
        }
    }

    fun saveProduct(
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
        active: Boolean,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveProduct(
                existingId, name, productType, brand, category, price, discountPrice,
                ram, storage, condition, description, stockCount, imageKey, photoBase64, featuredTag, active
            )
            _isBusy.value = false
            res.onSuccess {
                _toastMessage.value = if (existingId == null) "Product added to catalog" else "Product updated"
                onSaved()
            }.onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to save product" }
        }
    }

    fun quickUpdateProduct(productId: String, price: Long, discountPrice: Long, stockCount: Long, active: Boolean) {
        viewModelScope.launch {
            repository.quickUpdateProductStockAndPrice(productId, price, discountPrice, stockCount, active)
                .onSuccess { _toastMessage.value = "Inventory updated" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Update failed" }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
                .onSuccess { _toastMessage.value = "Product deleted" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Delete failed" }
        }
    }

    fun reviewListing(
        listing: SecondHandListing,
        approved: Boolean,
        adminNotes: String,
        publishToStorefront: Boolean,
        storeSellingPrice: Long
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.reviewSecondHandListing(
                listing, approved, adminNotes, publishToStorefront, storeSellingPrice
            )
            _isBusy.value = false
            res.onSuccess {
                _toastMessage.value = when {
                    approved && publishToStorefront -> "Listing approved & published to storefront!"
                    approved -> "Listing approved"
                    else -> "Listing rejected"
                }
            }.onFailure { _toastMessage.value = it.localizedMessage ?: "Review action failed" }
        }
    }

    fun updateOrderStatus(orderId: String, status: String, paymentStatus: String, trackingNote: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status, paymentStatus, trackingNote)
                .onSuccess { _toastMessage.value = "Order #$orderId updated to ${status.replace('_', ' ')}" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Order update failed" }
        }
    }

    fun saveOffer(
        title: String,
        subtitle: String,
        promoCode: String,
        discountPercent: Long,
        maxDiscountAmount: Long,
        minOrderAmount: Long,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveOffer(title, subtitle, promoCode, discountPercent, maxDiscountAmount, minOrderAmount)
            _isBusy.value = false
            res.onSuccess {
                _toastMessage.value = "Offer $promoCode created!"
                onSaved()
            }.onFailure { _toastMessage.value = it.localizedMessage ?: "Could not create offer" }
        }
    }

    fun toggleOffer(offerId: String, active: Boolean) {
        viewModelScope.launch {
            repository.toggleOfferActive(offerId, active)
                .onSuccess { _toastMessage.value = if (active) "Offer activated" else "Offer paused" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not update offer" }
        }
    }

    fun deleteOffer(offerId: String) {
        viewModelScope.launch {
            repository.deleteOffer(offerId)
                .onSuccess { _toastMessage.value = "Offer removed" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not delete offer" }
        }
    }

    private companion object {
        const val TAG = "StoreViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
