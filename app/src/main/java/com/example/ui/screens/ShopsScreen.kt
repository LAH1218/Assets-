package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ShopEntity
import com.example.ui.AssetDashboardUiState
import com.example.ui.FormattingUtils
import com.example.ui.ShopFilter
import com.example.ui.components.AssetPhotoDisplay
import com.example.ui.theme.BrassSecondary
import com.example.ui.theme.DueCrimson
import com.example.ui.theme.DueCrimsonContainer
import com.example.ui.theme.DueOnCrimsonContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PaidEmeraldContainer
import com.example.ui.theme.PaidOnEmeraldContainer

@Composable
fun ShopsScreen(
    uiState: AssetDashboardUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (ShopFilter) -> Unit,
    onAddShopClick: () -> Unit,
    onShopClick: (ShopEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = uiState.summary

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("shops_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Compact Shop Summary Banner
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ShopSummaryMiniStat(
                            label = "দোকান",
                            value = "${summary.totalShops} টি",
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        ShopSummaryMiniStat(
                            label = "মাসিক ভাড়া",
                            value = FormattingUtils.formatCompactTaka(summary.totalMonthlyRent),
                            color = EmeraldPrimary
                        )
                        ShopSummaryMiniStat(
                            label = "মোট বকেয়া",
                            value = FormattingUtils.formatCompactTaka(summary.totalDueAmount),
                            color = DueCrimson
                        )
                        ShopSummaryMiniStat(
                            label = "মোট অগ্রিম",
                            value = FormattingUtils.formatCompactTaka(summary.totalAdvanceAmount),
                            color = BrassSecondary
                        )
                    }
                }
            }

            // Search Input
            item {
                OutlinedTextField(
                    value = uiState.shopSearchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("ভাড়াটিয়া বা দোকানের নাম খুঁজুন...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (uiState.shopSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "সার্চ মুছুন"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shops_search_input")
                )
            }

            // Filter Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.shopFilter == ShopFilter.ALL,
                        onClick = { onFilterChange(ShopFilter.ALL) },
                        label = { Text("সব (${uiState.allShops.size})") },
                        modifier = Modifier.testTag("filter_shops_all")
                    )
                    FilterChip(
                        selected = uiState.shopFilter == ShopFilter.HAS_DUE,
                        onClick = { onFilterChange(ShopFilter.HAS_DUE) },
                        label = { Text("বকেয়া (${summary.shopsWithDueCount})") },
                        modifier = Modifier.testTag("filter_shops_due")
                    )
                    FilterChip(
                        selected = uiState.shopFilter == ShopFilter.CLEAR,
                        onClick = { onFilterChange(ShopFilter.CLEAR) },
                        label = { Text("পরিশোধিত") },
                        modifier = Modifier.testTag("filter_shops_clear")
                    )
                }
            }

            if (uiState.filteredShops.isEmpty()) {
                item {
                    EmptyShopsCard(
                        hasAnyShops = uiState.allShops.isNotEmpty(),
                        onAddShopClick = onAddShopClick
                    )
                }
            } else {
                items(uiState.filteredShops, key = { it.id }) { shop ->
                    ShopItemCard(
                        shop = shop,
                        onClick = { onShopClick(shop) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun ShopSummaryMiniStat(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun ShopItemCard(
    shop: ShopEntity,
    onClick: () -> Unit
) {
    val hasDue = shop.dueAmount > 0.0
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_card_${shop.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssetPhotoDisplay(
                    photoPath = shop.photoPath,
                    placeholderRes = R.drawable.img_shop_placeholder,
                    contentDescription = "${shop.tenantName}-এর দোকানের ছবি",
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = shop.tenantName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (hasDue) DueCrimsonContainer else PaidEmeraldContainer
                        ) {
                            Text(
                                text = if (hasDue) "বকেয়া আছে" else "পরিশোধিত",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (hasDue) DueOnCrimsonContainer else PaidOnEmeraldContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (shop.shopName.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Storefront,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = shop.shopName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (shop.phone.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Phone,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = shop.phone,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 3 Financial Columns: মাসিক ভাড়া | বকেয়া | অগ্রিম
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ShopMetricBlock(
                    label = "মাসিক ভাড়া",
                    value = FormattingUtils.formatTaka(shop.monthlyRent),
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                ShopMetricBlock(
                    label = "বকেয়া",
                    value = FormattingUtils.formatTaka(shop.dueAmount),
                    valueColor = if (hasDue) DueCrimson else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                ShopMetricBlock(
                    label = "অগ্রিম",
                    value = FormattingUtils.formatTaka(shop.advanceAmount),
                    valueColor = BrassSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ShopMetricBlock(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptyShopsCard(
    hasAnyShops: Boolean,
    onAddShopClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_shop_placeholder),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Text(
                text = if (hasAnyShops) "খুঁজে পাওয়া যায়নি" else "এখনো কোনো দোকান যোগ করা হয়নি",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (hasAnyShops) {
                    "অন্য নাম বা ফিল্টার দিয়ে আবার চেষ্টা করুন।"
                } else {
                    "দোকান কার কাছে ভাড়া দেওয়া, মাসিক ভাড়া, বকেয়া, অগ্রিম ও দোকানের ছবি সংরক্ষণ করুন।"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (!hasAnyShops) {
                Button(
                    onClick = onAddShopClick,
                    modifier = Modifier.testTag("empty_add_shop_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddBusiness,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("নতুন দোকান যোগ করুন")
                }
            }
        }
    }
}
