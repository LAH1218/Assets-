package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LandEntity
import com.example.data.ShopEntity
import com.example.data.TransactionEntity
import com.example.ui.AssetDashboardUiState
import com.example.ui.FormattingUtils
import com.example.ui.components.AssetPhotoDisplay
import com.example.ui.theme.BrassSecondary
import com.example.ui.theme.DueCrimson
import com.example.ui.theme.DueCrimsonContainer
import com.example.ui.theme.DueOnCrimsonContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PaidEmerald
import com.example.ui.theme.PaidEmeraldContainer
import com.example.ui.theme.PaidOnEmeraldContainer
import com.example.ui.theme.TealTertiary

@Composable
fun HomeSummaryScreen(
    uiState: AssetDashboardUiState,
    onAddShopClick: () -> Unit,
    onAddLandClick: () -> Unit,
    onAddIncomeClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onViewAllTransactionsClick: () -> Unit,
    onOpenDueShops: () -> Unit,
    onOpenAllShops: () -> Unit,
    onOpenAllLands: () -> Unit,
    onShopClick: (ShopEntity) -> Unit,
    onLandClick: (LandEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = uiState.summary
    val dueShops = uiState.allShops
        .filter { it.dueAmount > 0.0 }
        .sortedByDescending { it.dueAmount }
        .take(4)
    val recentLands = uiState.allLands.take(3)
    val recentTransactions = uiState.allTransactions.take(4)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_summary_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Portfolio Overview Card
        item {
            HeroAssetBannerCard(
                totalLandValue = summary.totalLandValue,
                totalMonthlyRent = summary.totalMonthlyRent,
                totalShops = summary.totalShops,
                totalLands = summary.totalLands
            )
        }

        // 1B. Income & Expense (আয় ও ব্যয়) Ledger Summary Card
        item {
            IncomeExpenseSummaryCard(
                totalIncome = summary.totalIncome,
                totalExpense = summary.totalExpense,
                netBalance = summary.netBalance,
                recentTransactions = recentTransactions,
                totalTransactionCount = uiState.allTransactions.size,
                onAddIncomeClick = onAddIncomeClick,
                onAddExpenseClick = onAddExpenseClick,
                onTransactionClick = onTransactionClick,
                onViewAllClick = onViewAllTransactionsClick
            )
        }

        // 2. Quick Actions Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilledTonalButton(
                    onClick = onAddShopClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("home_add_shop_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddBusiness,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("নতুন দোকান", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                FilledTonalButton(
                    onClick = onAddLandClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("home_add_land_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddLocationAlt,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("নতুন জমিন", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // 3. KPI Summary Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryKpiCard(
                        title = "মোট দোকান",
                        value = "${summary.totalShops} টি",
                        subtitle = "মাসিক ভাড়া ${FormattingUtils.formatTaka(summary.totalMonthlyRent)}",
                        icon = Icons.Outlined.Storefront,
                        accentColor = EmeraldPrimary,
                        onClick = onOpenAllShops,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_total_shops")
                    )

                    SummaryKpiCard(
                        title = "মোট বকেয়া",
                        value = FormattingUtils.formatTaka(summary.totalDueAmount),
                        subtitle = if (summary.shopsWithDueCount > 0) {
                            "${summary.shopsWithDueCount} জন দোকানীর বকেয়া"
                        } else {
                            "কোনো বকেয়া নেই"
                        },
                        icon = Icons.Outlined.WarningAmber,
                        accentColor = if (summary.totalDueAmount > 0.0) DueCrimson else PaidEmerald,
                        onClick = onOpenDueShops,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_total_due")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryKpiCard(
                        title = "মোট অগ্রিম জমা",
                        value = FormattingUtils.formatTaka(summary.totalAdvanceAmount),
                        subtitle = "দোকানীদের জামানত/অগ্রিম",
                        icon = Icons.Outlined.AccountBalanceWallet,
                        accentColor = BrassSecondary,
                        onClick = onOpenAllShops,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_total_advance")
                    )

                    SummaryKpiCard(
                        title = "মোট জমিন",
                        value = "${summary.totalLands} টি প্লট",
                        subtitle = "${FormattingUtils.formatNumber(summary.totalLandShotangsho)} শতাংশ (${FormattingUtils.formatNumber(summary.totalLandAreaSqFt)} বর্গফুট)",
                        icon = Icons.Outlined.Landscape,
                        accentColor = TealTertiary,
                        onClick = onOpenAllLands,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_total_lands")
                    )
                }
            }
        }

        // 4. Visual Cashflow & Dues Ratio Chart
        item {
            ShopFinancialBreakdownCard(
                monthlyRent = summary.totalMonthlyRent,
                totalDue = summary.totalDueAmount,
                totalAdvance = summary.totalAdvanceAmount
            )
        }

        // 5. Pending Dues Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "বকেয়া তালিকা",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (uiState.allShops.isNotEmpty()) {
                    TextButton(onClick = onOpenDueShops) {
                        Text("সব দেখুন")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        if (dueShops.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PaidEmeraldContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Payments,
                            contentDescription = null,
                            tint = PaidOnEmeraldContainer
                        )
                        Text(
                            text = if (uiState.allShops.isEmpty()) {
                                "এখনো কোনো দোকান যোগ করা হয়নি। উপরের 'নতুন দোকান' বাটনে চাপুন।"
                            } else {
                                "সব দোকানীর ভাড়া পরিশোধিত আছে — কোনো বকেয়া নেই।"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = PaidOnEmeraldContainer
                        )
                    }
                }
            }
        } else {
            items(dueShops, key = { "due_${it.id}" }) { shop ->
                DueHighlightRow(shop = shop, onClick = { onShopClick(shop) })
            }
        }

        // 6. Recent Land Plots Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "সাম্প্রতিক জমির তালিকা",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (uiState.allLands.isNotEmpty()) {
                    TextButton(onClick = onOpenAllLands) {
                        Text("সব জমিন")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        if (recentLands.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Landscape,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "জমির হিসাব রাখতে 'নতুন জমিন' বাটনে চাপ দিয়ে জমির ছবি, দৈর্ঘ্য, প্রস্থ ও দাম লিখুন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(recentLands, key = { "land_${it.id}" }) { land ->
                RecentLandRow(land = land, onClick = { onLandClick(land) })
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun HeroAssetBannerCard(
    totalLandValue: Double,
    totalMonthlyRent: Double,
    totalShops: Int,
    totalLands: Int
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_home_banner),
                contentDescription = "সম্পদের সারসংক্ষেপ ব্যানার",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC062818),
                                Color(0xEA0B3B24)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "সম্পদের সারসংক্ষেপ",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "$totalShops দোকান • $totalLands জমিন",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0x33FBBF24)
                    ) {
                        Text(
                            text = "লাইভ হিসাব",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFDE68A),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "মোট জমির ক্রয়মূল্য",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = FormattingUtils.formatTaka(totalLandValue),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(44.dp)
                            .background(Color.White.copy(alpha = 0.25f))
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "মাসিক মোট ভাড়া",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = FormattingUtils.formatTaka(totalMonthlyRent),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDE68A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ShopFinancialBreakdownCard(
    monthlyRent: Double,
    totalDue: Double,
    totalAdvance: Double
) {
    val total = monthlyRent + totalDue + totalAdvance
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "দোকান হিসাবের অনুপাত",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val trackColor = Color(0xFFE6E2D8)
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(24f, 24f)
                )
                if (total > 0.0) {
                    val rentWidth = ((monthlyRent / total).toFloat() * size.width)
                    val dueWidth = ((totalDue / total).toFloat() * size.width)
                    val advWidth = (size.width - rentWidth - dueWidth).coerceAtLeast(0f)

                    var currentX = 0f
                    if (rentWidth > 0f) {
                        drawRoundRect(
                            color = EmeraldPrimary,
                            topLeft = Offset(currentX, 0f),
                            size = Size(rentWidth, size.height),
                            cornerRadius = CornerRadius(24f, 24f)
                        )
                        currentX += rentWidth
                    }
                    if (dueWidth > 0f) {
                        drawRect(
                            color = DueCrimson,
                            topLeft = Offset(currentX, 0f),
                            size = Size(dueWidth, size.height)
                        )
                        currentX += dueWidth
                    }
                    if (advWidth > 0f) {
                        drawRoundRect(
                            color = BrassSecondary,
                            topLeft = Offset(currentX, 0f),
                            size = Size(advWidth, size.height),
                            cornerRadius = CornerRadius(24f, 24f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegendChip(
                    color = EmeraldPrimary,
                    label = "মাসিক ভাড়া",
                    amount = FormattingUtils.formatCompactTaka(monthlyRent)
                )
                LegendChip(
                    color = DueCrimson,
                    label = "বকেয়া",
                    amount = FormattingUtils.formatCompactTaka(totalDue)
                )
                LegendChip(
                    color = BrassSecondary,
                    label = "অগ্রিম",
                    amount = FormattingUtils.formatCompactTaka(totalAdvance)
                )
            }
        }
    }
}

@Composable
private fun LegendChip(
    color: Color,
    label: String,
    amount: String
) {
    Column(horizontalAlignment = Alignment.Start) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = amount,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun DueHighlightRow(
    shop: ShopEntity,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AssetPhotoDisplay(
                photoPath = shop.photoPath,
                placeholderRes = R.drawable.img_shop_placeholder,
                contentDescription = "${shop.tenantName}-এর দোকানের ছবি",
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = shop.tenantName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        if (shop.shopName.isNotBlank()) {
                            append(shop.shopName)
                            append(" • ")
                        }
                        append("মাসিক ${FormattingUtils.formatTaka(shop.monthlyRent)}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = DueCrimsonContainer
            ) {
                Text(
                    text = "বকেয়া ${FormattingUtils.formatTaka(shop.dueAmount)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = DueOnCrimsonContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun RecentLandRow(
    land: LandEntity,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AssetPhotoDisplay(
                photoPath = land.photoPath,
                placeholderRes = R.drawable.img_land_placeholder,
                contentDescription = "${land.title}-এর ছবি",
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = land.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${FormattingUtils.formatNumber(land.lengthFt)} × ${FormattingUtils.formatNumber(land.widthFt)} ফুট (${FormattingUtils.formatNumber(land.areaShotangsho)} শতাংশ)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = FormattingUtils.formatTaka(land.purchasePrice),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun IncomeExpenseSummaryCard(
    totalIncome: Double,
    totalExpense: Double,
    netBalance: Double,
    recentTransactions: List<TransactionEntity>,
    totalTransactionCount: Int,
    onAddIncomeClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onViewAllClick: () -> Unit
) {
    val totalVolume = totalIncome + totalExpense
    val isPositive = netBalance >= 0.0

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_income_expense_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "আয় ও ব্যয়ের হিসাব",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "মোট জমা, খরচ ও নিট ব্যালেন্স",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isPositive) PaidEmeraldContainer else DueCrimsonContainer
                ) {
                    Text(
                        text = "নিট: ${FormattingUtils.formatTaka(netBalance)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isPositive) PaidOnEmeraldContainer else DueOnCrimsonContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Total Income & Total Expense Side-by-Side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PaidEmeraldContainer.copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "মোট আয়",
                            style = MaterialTheme.typography.labelMedium,
                            color = PaidOnEmeraldContainer
                        )
                        Text(
                            text = FormattingUtils.formatTaka(totalIncome),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PaidEmerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DueCrimsonContainer.copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "মোট ব্যয়",
                            style = MaterialTheme.typography.labelMedium,
                            color = DueOnCrimsonContainer
                        )
                        Text(
                            text = FormattingUtils.formatTaka(totalExpense),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DueCrimson,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Income vs Expense Ratio Bar
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            ) {
                drawRoundRect(
                    color = Color(0xFFE6E2D8),
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(20f, 20f)
                )
                if (totalVolume > 0.0) {
                    val incomeWidth = ((totalIncome / totalVolume).toFloat() * size.width)
                    val expenseWidth = (size.width - incomeWidth).coerceAtLeast(0f)
                    if (incomeWidth > 0f) {
                        drawRoundRect(
                            color = PaidEmerald,
                            topLeft = Offset.Zero,
                            size = Size(incomeWidth, size.height),
                            cornerRadius = CornerRadius(20f, 20f)
                        )
                    }
                    if (expenseWidth > 0f) {
                        drawRoundRect(
                            color = DueCrimson,
                            topLeft = Offset(incomeWidth, 0f),
                            size = Size(expenseWidth, size.height),
                            cornerRadius = CornerRadius(20f, 20f)
                        )
                    }
                }
            }

            // Quick Add Income & Expense Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onAddIncomeClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_add_income_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddCircleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = PaidEmerald
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("আয় যোগ", color = PaidEmerald, fontWeight = FontWeight.SemiBold)
                }

                FilledTonalButton(
                    onClick = onAddExpenseClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_add_expense_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RemoveCircleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = DueCrimson
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ব্যয় যোগ", color = DueCrimson, fontWeight = FontWeight.SemiBold)
                }
            }

            if (recentTransactions.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "সাম্প্রতিক লেনদেন",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (totalTransactionCount > 3) {
                        TextButton(
                            onClick = onViewAllClick,
                            modifier = Modifier.testTag("view_all_tx_button")
                        ) {
                            Text("সব দেখুন ($totalTransactionCount)")
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recentTransactions.forEach { tx ->
                        TransactionListItem(
                            transaction = tx,
                            onClick = { onTransactionClick(tx) }
                        )
                    }
                }
            }
        }
    }
}

