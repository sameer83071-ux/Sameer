package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BluetoothAudio
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DevicesOther
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Product
import com.example.data.StoreConstants
import com.example.data.decodeBase64ImageBitmap
import com.example.data.discountPercentage
import com.example.data.formatInr
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonSale
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlueDark

@Composable
fun NaveenBrandLockup(
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false
) {
    val titleColor = if (darkSurface) PureWhite else MaterialTheme.colorScheme.onBackground
    val subtitleColor = if (darkSurface) CobaltGlow else ElectricBlue
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_naveen_logo),
            contentDescription = "Naveen Mobiles Logo",
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )
        Column {
            Text(
                text = StoreConstants.BRAND_NAME,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = StoreConstants.TAGLINE,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                color = subtitleColor,
                maxLines = 1
            )
        }
    }
}

fun accessoryIconForCategory(category: String): ImageVector = when (category) {
    "Mobile Back Covers" -> Icons.Filled.PhoneAndroid
    "Tempered Glass" -> Icons.Filled.Shield
    "D+ Glass" -> Icons.Filled.Security
    "UV Tempered Glass" -> Icons.Filled.Smartphone
    "Privacy Glass" -> Icons.Filled.VisibilityOff
    "Camera Lens Protectors" -> Icons.Filled.CameraAlt
    "Charging Cables" -> Icons.Filled.Cable
    "Fast Chargers" -> Icons.Filled.Power
    "Earphones" -> Icons.Filled.Headphones
    "Neckbands" -> Icons.Filled.HeadsetMic
    "Bluetooth Speakers" -> Icons.Filled.Speaker
    "Power Banks" -> Icons.Filled.BatteryChargingFull
    "Mobile Holders" -> Icons.Filled.BluetoothAudio
    else -> Icons.Filled.DevicesOther
}

private fun brandAccentPair(imageKey: String, brand: String): Pair<Color, Color> {
    val key = "${imageKey.lowercase()} ${brand.lowercase()}"
    return when {
        "apple" in key -> Color(0xFF1E293B) to Color(0xFF3B82F6)
        "samsung" in key -> Color(0xFF0F172A) to Color(0xFF2563EB)
        "oneplus" in key -> Color(0xFF18181B) to Color(0xFFEF4444)
        "vivo" in key -> Color(0xFF0C1A3B) to Color(0xFF38BDF8)
        "oppo" in key -> Color(0xFF0B221D) to Color(0xFF10B981)
        "realme" in key -> Color(0xFF1E1B0E) to Color(0xFFF59E0B)
        "redmi" in key -> Color(0xFF1E152A) to Color(0xFF6366F1)
        "poco" in key -> Color(0xFF1F1B0A) to Color(0xFFEAB308)
        "motorola" in key -> Color(0xFF0D1B2A) to Color(0xFF60A5FA)
        else -> Color(0xFF0B1324) to ElectricBlue
    }
}

@Composable
fun Base64PhotoImage(
    base64: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(base64) { decodeBase64ImageBitmap(base64) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier.background(DeepSlate),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Smartphone,
                contentDescription = contentDescription,
                tint = CobaltGlow,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
fun ProductVisualArtwork(
    productType: String,
    brand: String,
    category: String,
    imageKey: String,
    photoBase64: String?,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val decoded = remember(photoBase64) { decodeBase64ImageBitmap(photoBase64) }
    if (decoded != null) {
        Image(
            bitmap = decoded,
            contentDescription = "$brand $category",
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
        return
    }

    val (bgDark, accent) = brandAccentPair(imageKey, brand)
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(ObsidianBlack, bgDark, accent.copy(alpha = 0.28f)),
                start = Offset(0f, 0f),
                end = Offset(600f, 600f)
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle radial glow behind device
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.32f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.48f),
                    radius = size.minDimension * 0.52f
                )
            )
            if (productType != "ACCESSORY") {
                val phoneW = size.minDimension * if (compact) 0.38f else 0.34f
                val phoneH = phoneW * 1.92f
                val left = (size.width - phoneW) / 2f
                val top = (size.height - phoneH) / 2f
                val corner = CornerRadius(phoneW * 0.16f, phoneW * 0.16f)

                // Titanium frame body
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E293B), ObsidianBlack)
                    ),
                    topLeft = Offset(left, top),
                    size = Size(phoneW, phoneH),
                    cornerRadius = corner
                )
                drawRoundRect(
                    color = accent.copy(alpha = 0.75f),
                    topLeft = Offset(left, top),
                    size = Size(phoneW, phoneH),
                    cornerRadius = corner,
                    style = Stroke(width = 2.5f)
                )
                // Sleek camera island
                val camW = phoneW * 0.38f
                val camH = phoneW * 0.42f
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(left + phoneW * 0.12f, top + phoneW * 0.12f),
                    size = Size(camW, camH),
                    cornerRadius = CornerRadius(camW * 0.28f, camW * 0.28f)
                )
                // Triple pro lenses
                val lensR = camW * 0.17f
                drawCircle(
                    color = accent.copy(alpha = 0.9f),
                    radius = lensR,
                    center = Offset(left + phoneW * 0.22f, top + phoneW * 0.23f)
                )
                drawCircle(
                    color = PureWhite.copy(alpha = 0.7f),
                    radius = lensR * 0.45f,
                    center = Offset(left + phoneW * 0.22f, top + phoneW * 0.23f)
                )
                drawCircle(
                    color = accent.copy(alpha = 0.8f),
                    radius = lensR,
                    center = Offset(left + phoneW * 0.22f, top + phoneW * 0.41f)
                )
                drawCircle(
                    color = CobaltGlow.copy(alpha = 0.75f),
                    radius = lensR * 0.85f,
                    center = Offset(left + phoneW * 0.39f, top + phoneW * 0.32f)
                )
            }
        }

        if (productType == "ACCESSORY") {
            Surface(
                shape = CircleShape,
                color = ObsidianBlack.copy(alpha = 0.72f),
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.75f)),
                modifier = Modifier.size(if (compact) 54.dp else 74.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = accessoryIconForCategory(category),
                        contentDescription = category,
                        tint = PureWhite,
                        modifier = Modifier.size(if (compact) 28.dp else 38.dp)
                    )
                }
            }
        }

        // Brand watermark pill bottom-left
        Surface(
            color = ObsidianBlack.copy(alpha = 0.72f),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
        ) {
            Text(
                text = brand.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                maxLines = 1
            )
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    isWishlisted: Boolean,
    onProductClick: () -> Unit,
    onToggleWishlist: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier,
    imageHeight: Dp = 148.dp
) {
    val discountPct = discountPercentage(product.price, product.effectivePrice)

    Card(
        modifier = modifier
            .testTag("product_card_${product.id}")
            .clickable(onClick = onProductClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                ProductVisualArtwork(
                    productType = product.productType,
                    brand = product.brand,
                    category = product.category,
                    imageKey = product.imageKey,
                    photoBase64 = product.photoBase64,
                    modifier = Modifier.fillMaxSize(),
                    compact = true
                )

                // Top-left discount or pre-owned badge
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (discountPct > 0) {
                        Surface(
                            color = ElectricBlue,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "$discountPct% OFF",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (product.productType == "USED_PHONE") {
                        Surface(
                            color = AmberWarning,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = product.condition.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianBlack,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Wishlist heart button (48dp touch target)
                IconButton(
                    onClick = onToggleWishlist,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("wishlist_toggle_${product.id}")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ObsidianBlack.copy(alpha = 0.55f),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isWishlisted) "Remove from wishlist" else "Add to wishlist",
                                tint = if (isWishlisted) CrimsonSale else PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.height(36.dp)
                )

                val specLine = if (product.ram.isNotBlank() || product.storage.isNotBlank()) {
                    listOf(product.ram, product.storage).filter { it.isNotBlank() }.joinToString(" • ")
                } else {
                    product.category
                }
                Text(
                    text = specLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatInr(product.effectivePrice),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (product.hasDiscount) {
                        Text(
                            text = formatInr(product.price),
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (product.inStock) "In Stock" else "Out of Stock",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (product.inStock) EmeraldSuccess else CrimsonSale
                    )
                    Surface(
                        onClick = onAddToCart,
                        enabled = product.inStock,
                        shape = RoundedCornerShape(8.dp),
                        color = if (product.inStock) ObsidianBlack else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.testTag("quick_add_${product.id}")
                    ) {
                        Text(
                            text = "+ Cart",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (product.inStock) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = ElectricBlue
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = actionLabel,
                    tint = ElectricBlue,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status.uppercase()) {
        "APPROVED", "DELIVERED", "PAID", "VERIFIED", "ACTIVE" -> EmeraldContainer to Color(0xFF065F46)
        "PENDING", "PLACED", "CONFIRMED", "PACKED" -> AmberContainer to Color(0xFF92400E)
        "SHIPPED", "OUT_FOR_DELIVERY" -> Color(0xFFDBEAFE) to RoyalBlueDark
        "REJECTED", "CANCELLED", "INACTIVE" -> CrimsonContainer to CrimsonSale
        else -> DeepSlate to PureWhite
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Text(
            text = status.replace('_', ' '),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = ElectricBlue.copy(alpha = 0.12f),
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = ElectricBlue,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                color = ElectricBlue
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
        }
    }
}
