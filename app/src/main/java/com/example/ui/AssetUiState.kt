package com.example.ui

import com.example.data.LandEntity
import com.example.data.ShopEntity
import com.example.data.TransactionEntity

enum class AssetTab {
    SHOPS,
    LAND,
    HOME
}

enum class ShopFilter {
    ALL,
    HAS_DUE,
    CLEAR
}

enum class TransactionFilter {
    ALL,
    INCOME,
    EXPENSE
}

data class SummaryStats(
    val totalShops: Int = 0,
    val totalMonthlyRent: Double = 0.0,
    val totalDueAmount: Double = 0.0,
    val totalAdvanceAmount: Double = 0.0,
    val shopsWithDueCount: Int = 0,
    val totalLands: Int = 0,
    val totalLandValue: Double = 0.0,
    val totalLandAreaSqFt: Double = 0.0,
    val totalLandShotangsho: Double = 0.0,
    val totalLandKatha: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0
) {
    val netBalance: Double
        get() = totalIncome - totalExpense
}

data class AssetDashboardUiState(
    val selectedTab: AssetTab = AssetTab.HOME,
    val allShops: List<ShopEntity> = emptyList(),
    val filteredShops: List<ShopEntity> = emptyList(),
    val shopSearchQuery: String = "",
    val shopFilter: ShopFilter = ShopFilter.ALL,
    val allLands: List<LandEntity> = emptyList(),
    val filteredLands: List<LandEntity> = emptyList(),
    val landSearchQuery: String = "",
    val allTransactions: List<TransactionEntity> = emptyList(),
    val filteredTransactions: List<TransactionEntity> = emptyList(),
    val transactionFilter: TransactionFilter = TransactionFilter.ALL,
    val summary: SummaryStats = SummaryStats(),
    val isLoading: Boolean = true
)
