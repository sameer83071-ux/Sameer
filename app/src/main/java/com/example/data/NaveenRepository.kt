package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class NaveenRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    suspend fun checkIsAdmin(user: FirebaseUser): Boolean {
        if (user.isEmailVerified && user.email.equals(StoreConstants.ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true)) {
            return true
        }
        val path = "admins/${user.uid}"
        return try {
            db.collection("admins").document(user.uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            false
        }
    }

    // --- REALTIME OBSERVATION STREAMS ---

    fun observeProducts(isAdmin: Boolean): Flow<List<Product>> = flow {
        val uid = requireUserId()
        val path = "products"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            // Aligned with firestore.rules: customers MUST filter active == true
            db.collection(path).whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeOffers(isAdmin: Boolean): Flow<List<Offer>> = flow {
        val uid = requireUserId()
        val path = "offers"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Offer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeListings(userId: String, isAdmin: Boolean): Flow<List<SecondHandListing>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "second_hand_listings"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("userId", userId)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SecondHandListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeOrders(userId: String, isAdmin: Boolean): Flow<List<Order>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "orders"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("userId", userId)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeCart(userId: String): Flow<List<CartItem>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/cart"
        emitAll(
            db.collection("users").document(userId).collection("cart")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CartItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeWishlist(userId: String): Flow<List<WishlistItem>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/wishlist"
        emitAll(
            db.collection("users").document(userId).collection("wishlist")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WishlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    // --- USER PROFILE ---

    suspend fun ensureUserProfile(userId: String, displayName: String, email: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile initialization." }
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "Naveen Customer" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to email.trim().take(120),
                    "phone" to "",
                    "address" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        userId: String,
        displayName: String,
        email: String,
        phone: String,
        address: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile update." }
            val safeName = displayName.trim().ifBlank { "Naveen Customer" }.take(80)
            val safeEmail = email.trim().take(120)
            val safePhone = phone.trim().take(20)
            val safeAddress = address.trim().take(300)
            val docRef = db.collection("users").document(uid)
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "email" to safeEmail,
                        "phone" to safePhone,
                        "address" to safeAddress,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "email" to safeEmail,
                        "phone" to safePhone,
                        "address" to safeAddress,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- CART & WISHLIST ---

    suspend fun addToCart(userId: String, product: Product, deltaQty: Long = 1L): Result<Unit> {
        val path = "users/$userId/cart/${product.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user cart access refused." }
            require(product.id.isNotBlank()) { "Product ID must not be blank." }
            require(product.stockCount > 0L) { "Product is currently out of stock." }

            val docRef = db.collection("users").document(uid).collection("cart").document(product.id)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val currentQty = snap.getLong("quantity") ?: 1L
                val nextQty = (currentQty + deltaQty).coerceIn(1L, 20L)
                docRef.update(
                    mapOf(
                        "quantity" to nextQty,
                        "price" to product.price,
                        "discountPrice" to product.effectivePrice,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val rawMap = mapOf(
                    "productId" to product.id,
                    "name" to product.name.take(120),
                    "brand" to product.brand.take(50),
                    "productType" to product.productType,
                    "price" to product.price.coerceAtLeast(1L),
                    "discountPrice" to product.effectivePrice.coerceIn(1L, product.price.coerceAtLeast(1L)),
                    "quantity" to deltaQty.coerceIn(1L, 20L),
                    "imageKey" to product.imageKey.take(80),
                    "photoBase64" to product.photoBase64?.takeIf { it.isNotBlank() && it.length <= 120000 },
                    "ram" to product.ram.take(30),
                    "storage" to product.storage.take(30),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(rawMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(userId: String, productId: String, newQty: Long): Result<Unit> {
        val path = "users/$userId/cart/$productId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user cart update refused." }
            val docRef = db.collection("users").document(uid).collection("cart").document(productId)
            if (newQty <= 0L) {
                docRef.delete().await()
            } else {
                docRef.update(
                    mapOf(
                        "quantity" to newQty.coerceIn(1L, 20L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFromCart(userId: String, productId: String): Result<Unit> {
        val path = "users/$userId/cart/$productId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user cart delete refused." }
            db.collection("users").document(uid).collection("cart").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleWishlist(userId: String, product: Product, currentlySaved: Boolean): Result<Unit> {
        val path = "users/$userId/wishlist/${product.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user wishlist access refused." }
            val docRef = db.collection("users").document(uid).collection("wishlist").document(product.id)
            if (currentlySaved) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "productId" to product.id,
                    "name" to product.name.take(120),
                    "brand" to product.brand.take(50),
                    "productType" to product.productType,
                    "price" to product.price.coerceAtLeast(1L),
                    "discountPrice" to product.effectivePrice.coerceIn(1L, product.price.coerceAtLeast(1L)),
                    "imageKey" to product.imageKey.take(80),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- ORDERS & CHECKOUT ---

    suspend fun placeOrder(
        userId: String,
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
    ): Result<String> {
        val orderId = "NM_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}"
        val path = "orders/$orderId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user order creation refused." }
            require(customerName.trim().length in 1..80) { "Enter a valid recipient name." }
            require(customerPhone.trim().length in 7..20) { "Enter a valid phone number." }
            require(shippingAddress.trim().length in 5..300) { "Enter a complete delivery address." }
            require(items.isNotEmpty() && items.size <= 30) { "Order must contain 1 to 30 items." }

            val safeSubtotal = subtotal.coerceAtLeast(1L)
            val safeDiscount = discountAmount.coerceIn(0L, safeSubtotal - 1L)
            val safeTotal = (safeSubtotal - safeDiscount).coerceAtLeast(1L)
            val safeItemCount = items.sumOf { it.quantity }.coerceIn(1L, 200L)
            val cleanUpiRef = upiRefId.trim().take(80)
            val initialPaymentStatus = if (paymentMethod == "UPI" && cleanUpiRef.isNotBlank()) "PAID" else "PENDING"
            val initialNote = if (paymentMethod == "UPI") {
                "Order placed via UPI. Awaiting dispatch from Naveen Mobiles."
            } else {
                "Order placed (Cash on Delivery). Confirming with Naveen Mobiles."
            }

            val payload = mapOf(
                "userId" to uid,
                "customerName" to customerName.trim().take(80),
                "customerPhone" to customerPhone.trim().take(20),
                "shippingAddress" to shippingAddress.trim().take(300),
                "items" to items.map { it.toMap() },
                "itemCount" to safeItemCount,
                "subtotal" to safeSubtotal,
                "discountAmount" to safeDiscount,
                "promoCode" to promoCode.trim().uppercase().take(24),
                "totalAmount" to safeTotal,
                "paymentMethod" to if (paymentMethod == "UPI") "UPI" else "COD",
                "paymentStatus" to initialPaymentStatus,
                "upiRefId" to cleanUpiRef,
                "status" to "PLACED",
                "trackingNote" to initialNote,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(db.collection("orders").document(orderId), payload)
            clearCartIds.forEach { prodId ->
                if (prodId.isNotBlank()) {
                    batch.delete(db.collection("users").document(uid).collection("cart").document(prodId))
                }
            }
            batch.commit().await()
            Result.success(orderId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelOrder(orderId: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank()) { "Order ID missing." }
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to "CANCELLED",
                    "trackingNote" to "Cancelled by customer before dispatch.",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- SECOND-HAND PHONE BUY & SELL ---

    suspend fun submitSecondHandListing(
        userId: String,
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
        photoBase64List: List<String>
    ): Result<String> {
        val listingId = "SH_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}"
        val path = "second_hand_listings/$listingId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user listing submission refused." }
            val cleanImei = imeiNumber.filter { it.isDigit() }
            require(sellerName.trim().length in 1..80) { "Please enter your name." }
            require(sellerPhone.trim().length in 7..20) { "Please enter a valid contact phone number." }
            require(brand.trim().isNotEmpty()) { "Please select a phone brand." }
            require(model.trim().length in 1..80) { "Please enter the phone model." }
            require(expectedPrice in 500L..500000L) { "Expected price must be between ₹500 and ₹5,00,000." }
            require(cleanImei.length in 14..17) { "Enter a valid 15-digit IMEI number for shop verification." }
            require(condition in StoreConstants.USED_CONDITIONS) { "Select a valid phone condition." }

            val safePhotos = photoBase64List.filter { it.isNotBlank() && it.length <= 120000 }.take(3)
            val payload = mapOf(
                "userId" to uid,
                "sellerName" to sellerName.trim().take(80),
                "sellerPhone" to sellerPhone.trim().take(20),
                "brand" to brand.trim().take(40),
                "model" to model.trim().take(80),
                "ram" to ram.trim().take(30),
                "storage" to storage.trim().take(30),
                "condition" to condition,
                "expectedPrice" to expectedPrice,
                "imeiNumber" to cleanImei,
                "description" to description.trim().take(800),
                "photoBase64List" to safePhotos,
                "status" to "PENDING",
                "adminNotes" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("second_hand_listings").document(listingId).set(payload).await()
            Result.success(listingId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteListing(listingId: String): Result<Unit> {
        val path = "second_hand_listings/$listingId"
        return try {
            requireUserId()
            db.collection("second_hand_listings").document(listingId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN OPERATIONS ---

    suspend fun seedInitialCatalogIfEmpty(): Result<Boolean> {
        val path = "products"
        return try {
            requireUserId()
            val existingProducts = db.collection("products").limit(1).get().await()
            if (!existingProducts.isEmpty) {
                return Result.success(false)
            }
            val batch = db.batch()
            CatalogSeedData.initialProducts.forEach { p ->
                val data = mapOf(
                    "name" to p.name,
                    "productType" to p.productType,
                    "brand" to p.brand,
                    "category" to p.category,
                    "price" to p.price,
                    "discountPrice" to p.discountPrice,
                    "ram" to p.ram,
                    "storage" to p.storage,
                    "condition" to p.condition,
                    "description" to p.description,
                    "stockCount" to p.stockCount,
                    "imageKey" to p.imageKey,
                    "featuredTag" to p.featuredTag,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(db.collection("products").document(p.docId), data)
            }
            CatalogSeedData.initialOffers.forEach { o ->
                val data = mapOf(
                    "title" to o.title,
                    "subtitle" to o.subtitle,
                    "promoCode" to o.promoCode,
                    "discountPercent" to o.discountPercent,
                    "maxDiscountAmount" to o.maxDiscountAmount,
                    "minOrderAmount" to o.minOrderAmount,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(db.collection("offers").document(o.docId), data)
            }
            batch.commit().await()
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveProduct(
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
    ): Result<Unit> {
        val docId = existingId?.takeIf { it.isNotBlank() }
            ?: "NM_PROD_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}"
        val path = "products/$docId"
        return try {
            requireUserId()
            val safePrice = price.coerceIn(1L, 10000000L)
            val safeDiscount = discountPrice.coerceIn(1L, safePrice)
            val safeStock = stockCount.coerceIn(0L, 100000L)
            require(name.trim().length in 1..120) { "Product name is required." }
            require(brand.trim().length in 1..50) { "Brand is required." }
            require(category.trim().length in 1..60) { "Category is required." }
            require(description.trim().length in 1..1200) { "Product description is required." }

            val cleanPhoto = photoBase64?.takeIf { it.isNotBlank() && it.length <= 120000 }
            val docRef = db.collection("products").document(docId)
            if (existingId.isNullOrBlank()) {
                val createPayload = mapOf(
                    "name" to name.trim().take(120),
                    "productType" to productType,
                    "brand" to brand.trim().take(50),
                    "category" to category.trim().take(60),
                    "price" to safePrice,
                    "discountPrice" to safeDiscount,
                    "ram" to ram.trim().take(30),
                    "storage" to storage.trim().take(30),
                    "condition" to condition,
                    "description" to description.trim().take(1200),
                    "stockCount" to safeStock,
                    "imageKey" to imageKey.trim().take(80),
                    "photoBase64" to cleanPhoto,
                    "featuredTag" to featuredTag,
                    "active" to active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mutableMapOf<String, Any>(
                    "name" to name.trim().take(120),
                    "productType" to productType,
                    "brand" to brand.trim().take(50),
                    "category" to category.trim().take(60),
                    "price" to safePrice,
                    "discountPrice" to safeDiscount,
                    "ram" to ram.trim().take(30),
                    "storage" to storage.trim().take(30),
                    "condition" to condition,
                    "description" to description.trim().take(1200),
                    "stockCount" to safeStock,
                    "imageKey" to imageKey.trim().take(80),
                    "featuredTag" to featuredTag,
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanPhoto != null) {
                    updatePayload["photoBase64"] = cleanPhoto
                }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun quickUpdateProductStockAndPrice(
        productId: String,
        price: Long,
        discountPrice: Long,
        stockCount: Long,
        active: Boolean
    ): Result<Unit> {
        val path = "products/$productId"
        return try {
            requireUserId()
            val safePrice = price.coerceIn(1L, 10000000L)
            val safeDiscount = discountPrice.coerceIn(1L, safePrice)
            db.collection("products").document(productId).update(
                mapOf(
                    "price" to safePrice,
                    "discountPrice" to safeDiscount,
                    "stockCount" to stockCount.coerceIn(0L, 100000L),
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        val path = "products/$productId"
        return try {
            requireUserId()
            db.collection("products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewSecondHandListing(
        listing: SecondHandListing,
        approved: Boolean,
        adminNotes: String,
        publishToStorefront: Boolean,
        storeSellingPrice: Long
    ): Result<Unit> {
        val path = "second_hand_listings/${listing.id}"
        return try {
            requireUserId()
            val newStatus = if (approved) "APPROVED" else "REJECTED"
            val batch = db.batch()
            batch.update(
                db.collection("second_hand_listings").document(listing.id),
                mapOf(
                    "status" to newStatus,
                    "adminNotes" to adminNotes.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            // When approved + publishToStorefront is selected, publish a clean public product WITHOUT private IMEI or sellerPhone!
            if (approved && publishToStorefront) {
                val safePrice = storeSellingPrice.coerceIn(500L, 500000L)
                val mrp = (safePrice + (safePrice * 15 / 100)).coerceAtMost(10000000L)
                val pubId = "NM_USED_${listing.id.takeLast(12)}"
                val desc = buildString {
                    append("Naveen Mobiles Verified Pre-Owned ${listing.brand} ${listing.model}. ")
                    append("IMEI & hardware checked by our technicians. ")
                    if (listing.description.isNotBlank()) append(listing.description)
                }.take(1200)
                val firstPhoto = listing.photoBase64List.firstOrNull()?.takeIf { it.length <= 120000 }
                val pubData = mapOf(
                    "name" to "${listing.brand} ${listing.model} (Verified Used)".take(120),
                    "productType" to "USED_PHONE",
                    "brand" to listing.brand.take(50),
                    "category" to "Smartphone",
                    "price" to mrp,
                    "discountPrice" to safePrice,
                    "ram" to listing.ram.take(30),
                    "storage" to listing.storage.take(30),
                    "condition" to listing.condition,
                    "description" to desc,
                    "stockCount" to 1L,
                    "imageKey" to "phone_${listing.brand.lowercase()}",
                    "photoBase64" to firstPhoto,
                    "featuredTag" to "SECOND_HAND_DEAL",
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                batch.set(db.collection("products").document(pubId), pubData)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(
        orderId: String,
        status: String,
        paymentStatus: String,
        trackingNote: String
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to status,
                    "paymentStatus" to paymentStatus,
                    "trackingNote" to trackingNote.trim().take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveOffer(
        title: String,
        subtitle: String,
        promoCode: String,
        discountPercent: Long,
        maxDiscountAmount: Long,
        minOrderAmount: Long
    ): Result<Unit> {
        val offerId = "OFFER_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}"
        val path = "offers/$offerId"
        return try {
            requireUserId()
            require(title.trim().length in 1..100) { "Enter offer title." }
            require(subtitle.trim().length in 1..200) { "Enter offer description." }
            val cleanCode = promoCode.trim().uppercase().filter { it.isLetterOrDigit() }
            require(cleanCode.length in 2..24) { "Promo code must be 2-24 alphanumeric chars." }
            val payload = mapOf(
                "title" to title.trim().take(100),
                "subtitle" to subtitle.trim().take(200),
                "promoCode" to cleanCode,
                "discountPercent" to discountPercent.coerceIn(1L, 90L),
                "maxDiscountAmount" to maxDiscountAmount.coerceIn(1L, 100000L),
                "minOrderAmount" to minOrderAmount.coerceIn(0L, 1000000L),
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("offers").document(offerId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleOfferActive(offerId: String, active: Boolean): Result<Unit> {
        val path = "offers/$offerId"
        return try {
            requireUserId()
            db.collection("offers").document(offerId).update(
                mapOf(
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteOffer(offerId: String): Result<Unit> {
        val path = "offers/$offerId"
        return try {
            requireUserId()
            db.collection("offers").document(offerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
