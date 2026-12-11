package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import java.net.URLEncoder
import kotlin.math.max

object StoreConstants {
    const val BRAND_NAME = "NAVEEN MOBILES"
    const val TAGLINE = "BUY • SELL • ACCESSORIES"
    const val ADMIN_BOOTSTRAP_EMAIL = "shaiksameer1924@gmail.com"

    const val SHOP_WHATSAPP_NUMBER = "919848012345"
    const val SHOP_PHONE_DISPLAY = "+91 98480 12345"
    const val SHOP_PHONE_DIAL = "+919848012345"
    const val SHOP_UPI_ID = "naveenmobiles@upi"
    const val SHOP_UPI_NAME = "Naveen Mobiles"
    const val SHOP_ADDRESS = "Shop No. 14, Ground Floor, Tech Plaza, Main Road, Hyderabad, Telangana 500001"
    const val SHOP_MAPS_QUERY = "Naveen Mobiles Tech Plaza Main Road Hyderabad"
    const val SHOP_INSTAGRAM_HANDLE = "naveenmobiles.official"

    val PHONE_BRANDS = listOf(
        "Apple",
        "Samsung",
        "Vivo",
        "Oppo",
        "Realme",
        "Redmi",
        "Poco",
        "OnePlus",
        "Motorola"
    )

    val ACCESSORY_CATEGORIES = listOf(
        "Mobile Back Covers",
        "Tempered Glass",
        "D+ Glass",
        "UV Tempered Glass",
        "Privacy Glass",
        "Camera Lens Protectors",
        "Charging Cables",
        "Fast Chargers",
        "Earphones",
        "Neckbands",
        "Bluetooth Speakers",
        "Power Banks",
        "Mobile Holders",
        "Other Mobile Accessories"
    )

    val RAM_OPTIONS = listOf("4 GB", "6 GB", "8 GB", "12 GB", "16 GB")
    val STORAGE_OPTIONS = listOf("64 GB", "128 GB", "256 GB", "512 GB", "1 TB")
    val USED_CONDITIONS = listOf("Like New", "Mint", "Good", "Fair")
    val ALL_CONDITIONS = listOf("Brand New", "Like New", "Mint", "Good", "Fair", "Accessory")

    val ORDER_STATUS_STEPS = listOf(
        "PLACED",
        "CONFIRMED",
        "PACKED",
        "SHIPPED",
        "OUT_FOR_DELIVERY",
        "DELIVERED"
    )

    val ALL_ORDER_STATUSES = ORDER_STATUS_STEPS + "CANCELLED"
    val PAYMENT_STATUSES = listOf("PENDING", "PAID", "VERIFIED")
    val FEATURED_TAGS = listOf("NONE", "NEW_ARRIVAL", "BEST_SELLER", "SPECIAL_OFFER", "SECOND_HAND_DEAL")
}

fun formatInr(amount: Long): String {
    val negative = amount < 0
    val digits = kotlin.math.abs(amount).toString()
    if (digits.length <= 3) return "${if (negative) "-" else ""}₹$digits"
    val lastThree = digits.takeLast(3)
    val rest = digits.dropLast(3)
    val sb = StringBuilder()
    var count = 0
    for (i in rest.length - 1 downTo 0) {
        sb.append(rest[i])
        count++
        if (count == 2 && i > 0) {
            sb.append(',')
            count = 0
        }
    }
    val formatted = "${sb.reverse()},$lastThree"
    return "${if (negative) "-" else ""}₹$formatted"
}

fun discountPercentage(price: Long, discountPrice: Long): Int {
    if (price <= 0 || discountPrice >= price) return 0
    return (((price - discountPrice) * 100) / price).toInt()
}

fun orderStatusLabel(status: String): String = when (status) {
    "PLACED" -> "Order Placed"
    "CONFIRMED" -> "Confirmed"
    "PACKED" -> "Packed"
    "SHIPPED" -> "Shipped"
    "OUT_FOR_DELIVERY" -> "Out for Delivery"
    "DELIVERED" -> "Delivered"
    "CANCELLED" -> "Cancelled"
    else -> status
}

fun openWhatsApp(context: Context, message: String) {
    val encoded = URLEncoder.encode(message, "UTF-8")
    val url = "https://wa.me/${StoreConstants.SHOP_WHATSAPP_NUMBER}?text=$encoded"
    launchViewIntent(context, url)
}

fun openPhoneDialer(context: Context) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${StoreConstants.SHOP_PHONE_DIAL}"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}

fun openGoogleMaps(context: Context) {
    val encoded = URLEncoder.encode(StoreConstants.SHOP_MAPS_QUERY, "UTF-8")
    val geoUri = Uri.parse("geo:0,0?q=$encoded")
    val mapIntent = Intent(Intent.ACTION_VIEW, geoUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (runCatching { context.startActivity(mapIntent) }.isFailure) {
        launchViewIntent(context, "https://www.google.com/maps/search/?api=1&query=$encoded")
    }
}

fun openInstagram(context: Context) {
    launchViewIntent(context, "https://www.instagram.com/${StoreConstants.SHOP_INSTAGRAM_HANDLE}/")
}

fun launchUpiPaymentIntent(context: Context, amountInr: Long, note: String, txnRef: String): Boolean {
    val uri = Uri.Builder()
        .scheme("upi")
        .authority("pay")
        .appendQueryParameter("pa", StoreConstants.SHOP_UPI_ID)
        .appendQueryParameter("pn", StoreConstants.SHOP_UPI_NAME)
        .appendQueryParameter("tr", txnRef)
        .appendQueryParameter("tn", note)
        .appendQueryParameter("am", "$amountInr.00")
        .appendQueryParameter("cu", "INR")
        .build()
    val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return runCatching {
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}

private fun launchViewIntent(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
        .onFailure { Log.w("StoreIntents", "Could not open URL: $url", it) }
}

/**
 * Compresses a zero-permission Photo Picker Uri to a lightweight JPEG Base64 string (<= ~75 KB)
 * so it fits comfortably within Firestore document and security-rule bounds.
 */
fun compressUriToBase64(context: Context, uri: Uri, maxDimPx: Int = 420): String? {
    return runCatching {
        val resolver = context.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, boundsOpts) }
        val maxSide = max(boundsOpts.outWidth, boundsOpts.outHeight)
        var sampleSize = 1
        while (maxSide / (sampleSize * 2) >= maxDimPx) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val rawBitmap = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        } ?: return null

        val scale = maxDimPx.toFloat() / max(rawBitmap.width, rawBitmap.height).coerceAtLeast(1)
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                rawBitmap,
                (rawBitmap.width * scale).toInt().coerceAtLeast(1),
                (rawBitmap.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            rawBitmap
        }
        val out = ByteArrayOutputStream()
        var quality = 70
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
        while (out.size() > 75_000 && quality > 25) {
            out.reset()
            quality -= 15
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
        val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        if (encoded.length <= 115_000) encoded else null
    }.getOrNull()
}

fun decodeBase64ImageBitmap(base64: String?): ImageBitmap? {
    if (base64.isNullOrBlank()) return null
    return runCatching {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()
}
