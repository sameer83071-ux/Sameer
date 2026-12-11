package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Product
import com.example.data.StoreConstants
import com.example.data.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductCard
import com.example.ui.components.accessoryIconForCategory
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.viewmodel.ShopSection

private enum class SortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_LOW("Price: Low to High"),
    PRICE_HIGH("Price: High to Low")
}

@Composable
fun ShopScreen(
    productsState: UiState<List<Product>>,
    selectedSection: ShopSection,
    selectedBrand: String?,
    selectedAccessoryCategory: String?,
    wishlistProductIds: Set<String>,
    onSelectSection: (ShopSection) -> Unit,
    onSelectBrand: (String?) -> Unit,
    onSelectAccessoryCategory: (String?) -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleWishlist: (Product, Boolean) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    var sortOption by remember { mutableStateOf(SortOption.FEATURED) }
    var selectedCondition by remember { mutableStateOf<String?>(null) }

    val allActive = (productsState as? UiState.Success)?.data?.filter { it.active } ?: emptyList()

    val filteredProducts = remember(
        allActive, selectedSection, selectedBrand, selectedAccessoryCategory, selectedCondition, sortOption
    ) {
        val base = when (selectedSection) {
            ShopSection.NEW_PHONES -> allActive.filter { it.productType == "NEW_PHONE" }
            ShopSection.SECOND_HAND -> allActive.filter { it.productType == "USED_PHONE" }
            ShopSection.ACCESSORIES -> allActive.filter { it.productType == "ACCESSORY" }
        }.filter { product ->
            when (selectedSection) {
                ShopSection.NEW_PHONES -> selectedBrand == null || product.brand.equals(selectedBrand, ignoreCase = true)
                ShopSection.SECOND_HAND -> {
                    (selectedBrand == null || product.brand.equals(selectedBrand, ignoreCase = true)) &&
                        (selectedCondition == null || product.condition.equals(selectedCondition, ignoreCase = true))
                }
                ShopSection.ACCESSORIES -> {
                    selectedAccessoryCategory == null || product.category.equals(selectedAccessoryCategory, ignoreCase = true)
                }
            }
        }
        when (sortOption) {
            SortOption.FEATURED -> base
            SortOption.PRICE_LOW -> base.sortedBy { it.effectivePrice }
            SortOption.PRICE_HIGH -> base.sortedByDescending { it.effectivePrice }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Dark Studio Header + Section Switcher
        Surface(
            color = ObsidianBlack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Catalog",
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite
                        )
                        Text(
                            text = "${filteredProducts.size} items available",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.7f)
                        )
                    }
                    Surface(
                        onClick = {
                            val nextIdx = (sortOption.ordinal + 1) % SortOption.entries.size
                            sortOption = SortOption.entries[nextIdx]
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = PureWhite.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
                        modifier = Modifier.testTag("shop_sort_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FilterList,
                                contentDescription = "Sort",
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = sortOption.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite
                            )
                        }
                    }
                }

                // Segmented Section Tabs (New Phones / Second-Hand / Accessories)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShopSection.entries.forEach { section ->
                        val selected = selectedSection == section
                        Surface(
                            onClick = { onSelectSection(section) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) ElectricBlue else PureWhite.copy(alpha = 0.1f),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("shop_tab_${section.name}")
                        ) {
                            Text(
                                text = section.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = PureWhite,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Brand Filters (Phones) OR All 14 Accessory Categories
        if (selectedSection != ShopSection.ACCESSORIES) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedBrand == null,
                        onClick = { onSelectBrand(null) },
                        label = { Text("All Brands") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
                items(StoreConstants.PHONE_BRANDS) { brand ->
                    FilterChip(
                        selected = selectedBrand.equals(brand, ignoreCase = true),
                        onClick = { onSelectBrand(if (selectedBrand == brand) null else brand) },
                        label = { Text(brand) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }
            if (selectedSection == ShopSection.SECOND_HAND) {
                LazyRow(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCondition == null,
                            onClick = { selectedCondition = null },
                            label = { Text("All Conditions") }
                        )
                    }
                    items(StoreConstants.USED_CONDITIONS) { cond ->
                        FilterChip(
                            selected = selectedCondition == cond,
                            onClick = { selectedCondition = if (selectedCondition == cond) null else cond },
                            label = { Text(cond) }
                        )
                    }
                }
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedAccessoryCategory == null,
                        onClick = { onSelectAccessoryCategory(null) },
                        label = { Text("All 14 Categories") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
                items(StoreConstants.ACCESSORY_CATEGORIES) { category ->
                    val isSel = selectedAccessoryCategory.equals(category, ignoreCase = true)
                    FilterChip(
                        selected = isSel,
                        onClick = { onSelectAccessoryCategory(if (isSel) null else category) },
                        leadingIcon = {
                            Icon(
                                imageVector = accessoryIconForCategory(category),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = PureWhite,
                            selectedLeadingIconColor = PureWhite
                        )
                    )
                }
            }
        }

        // Responsive Product Grid
        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            val columns = if (maxWidth >= 700.dp) 3 else 2
            if (filteredProducts.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.Smartphone,
                    title = "No items in this filter",
                    subtitle = "Clear your active brand or category filter to browse all Naveen Mobiles products.",
                    actionLabel = "Reset Filters",
                    onAction = {
                        onSelectBrand(null)
                        onSelectAccessoryCategory(null)
                        selectedCondition = null
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredProducts.chunked(columns)) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { product ->
                                ProductCard(
                                    product = product,
                                    isWishlisted = product.id in wishlistProductIds,
                                    onProductClick = { onProductClick(product) },
                                    onToggleWishlist = {
                                        onToggleWishlist(product, product.id in wishlistProductIds)
                                    },
                                    onAddToCart = { onAddToCart(product) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
