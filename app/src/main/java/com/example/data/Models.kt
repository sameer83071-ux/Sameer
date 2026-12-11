package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val name: String = "",
    val productType: String = "NEW_PHONE", // NEW_PHONE, USED_PHONE, ACCESSORY
    val brand: String = "",
    val category: String = "Smartphone",
    val price: Long = 0L,
    val discountPrice: Long = 0L,
    val ram: String = "",
    val storage: String = "",
    val condition: String = "Brand New",
    val description: String = "",
    val stockCount: Long = 0L,
    val imageKey: String = "phone_default",
    val photoBase64: String? = null,
    val featuredTag: String = "NONE",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val effectivePrice: Long get() = if (discountPrice in 1..price) discountPrice else price
    val hasDiscount: Boolean get() = discountPrice in 1 until price
    val inStock: Boolean get() = stockCount > 0
}

@Keep
@IgnoreExtraProperties
data class Offer(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val promoCode: String = "",
    val discountPercent: Long = 10L,
    val maxDiscountAmount: Long = 1000L,
    val minOrderAmount: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun computeDiscount(subtotal: Long): Long {
        if (!active || subtotal < minOrderAmount || subtotal <= 0L) return 0L
        val raw = (subtotal * discountPercent) / 100L
        return raw.coerceAtMost(maxDiscountAmount).coerceAtMost(subtotal - 1L).coerceAtLeast(0L)
    }
}

@Keep
@IgnoreExtraProperties
data class SecondHandListing(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sellerName: String = "",
    val sellerPhone: String = "",
    val brand: String = "",
    val model: String = "",
    val ram: String = "",
    val storage: String = "",
    val condition: String = "Good",
    val expectedPrice: Long = 0L,
    val imeiNumber: String = "",
    val description: String = "",
    val photoBase64List: List<String> = emptyList(),
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val adminNotes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderItem(
    val productId: String = "",
    val name: String = "",
    val price: Long = 0L,
    val quantity: Long = 1L,
    val productType: String = "NEW_PHONE",
    val imageKey: String = "phone_default"
) {
    fun toMap(): Map<String, Any> = mapOf(
        "productId" to productId,
        "name" to name,
        "price" to price,
        "quantity" to quantity,
        "productType" to productType,
        "imageKey" to imageKey
    )
}

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val shippingAddress: String = "",
    val items: List<OrderItem> = emptyList(),
    val itemCount: Long = 1L,
    val subtotal: Long = 0L,
    val discountAmount: Long = 0L,
    val promoCode: String = "",
    val totalAmount: Long = 0L,
    val paymentMethod: String = "COD", // COD, UPI
    val paymentStatus: String = "PENDING", // PENDING, PAID, VERIFIED
    val upiRefId: String = "",
    val status: String = "PLACED",
    val trackingNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val name: String = "",
    val brand: String = "",
    val productType: String = "NEW_PHONE",
    val price: Long = 0L,
    val discountPrice: Long = 0L,
    val quantity: Long = 1L,
    val imageKey: String = "phone_default",
    val photoBase64: String? = null,
    val ram: String = "",
    val storage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val unitPrice: Long get() = if (discountPrice in 1..price) discountPrice else price
    val lineTotal: Long get() = unitPrice * quantity
}

@Keep
@IgnoreExtraProperties
data class WishlistItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val name: String = "",
    val brand: String = "",
    val productType: String = "NEW_PHONE",
    val price: Long = 0L,
    val discountPrice: Long = 0L,
    val imageKey: String = "phone_default",
    @ServerTimestamp val createdAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
