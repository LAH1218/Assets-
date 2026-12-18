package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AssetRepository
import com.example.data.LandEntity
import com.example.data.PhotoStorageHelper
import com.example.data.ShopEntity
import com.example.data.TransactionEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AssetViewModel(
    private val repository: AssetRepository,
    private val photoHelper: PhotoStorageHelper
) : ViewModel() {

    private val selectedTab = MutableStateFlow(AssetTab.HOME)
    private val shopSearchQuery = MutableStateFlow("")
    private val shopFilter = MutableStateFlow(ShopFilter.ALL)
    private val landSearchQuery = MutableStateFlow("")
    private val transactionFilter = MutableStateFlow(TransactionFilter.ALL)

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    val uiState: StateFlow<AssetDashboardUiState> = combine(
        selectedTab,
        repository.shopsFlow,
        shopSearchQuery,
        shopFilter,
        repository.landsFlow,
        landSearchQuery,
        repository.transactionsFlow,
        transactionFilter
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val tab = values[0] as AssetTab
        @Suppress("UNCHECKED_CAST")
        val shops = values[1] as List<ShopEntity>
        val shopQuery = values[2] as String
        val sFilter = values[3] as ShopFilter
        @Suppress("UNCHECKED_CAST")
        val lands = values[4] as List<LandEntity>
        val landQuery = values[5] as String
        @Suppress("UNCHECKED_CAST")
        val transactions = values[6] as List<TransactionEntity>
        val tFilter = values[7] as TransactionFilter

        val filteredShops = shops.filter { shop ->
            val matchesQuery = shopQuery.isBlank() ||
                shop.tenantName.contains(shopQuery, ignoreCase = true) ||
                shop.shopName.contains(shopQuery, ignoreCase = true) ||
                shop.phone.contains(shopQuery, ignoreCase = true)
            val matchesFilter = when (sFilter) {
                ShopFilter.ALL -> true
                ShopFilter.HAS_DUE -> shop.dueAmount > 0.0
                ShopFilter.CLEAR -> shop.dueAmount <= 0.0
            }
            matchesQuery && matchesFilter
        }

        val filteredLands = lands.filter { land ->
            landQuery.isBlank() ||
                land.title.contains(landQuery, ignoreCase = true) ||
                land.location.contains(landQuery, ignoreCase = true)
        }

        val filteredTransactions = transactions.filter { tx ->
            when (tFilter) {
                TransactionFilter.ALL -> true
                TransactionFilter.INCOME -> tx.isIncome
                TransactionFilter.EXPENSE -> !tx.isIncome
            }
        }

        val totalAreaSqFt = lands.sumOf { it.areaSqFt }
        val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount }
        val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount }

        val summary = SummaryStats(
            totalShops = shops.size,
            totalMonthlyRent = shops.sumOf { it.monthlyRent },
            totalDueAmount = shops.sumOf { it.dueAmount },
            totalAdvanceAmount = shops.sumOf { it.advanceAmount },
            shopsWithDueCount = shops.count { it.dueAmount > 0.0 },
            totalLands = lands.size,
            totalLandValue = lands.sumOf { it.purchasePrice },
            totalLandAreaSqFt = totalAreaSqFt,
            totalLandShotangsho = totalAreaSqFt / 435.6,
            totalLandKatha = totalAreaSqFt / 720.0,
            totalIncome = totalIncome,
            totalExpense = totalExpense
        )

        AssetDashboardUiState(
            selectedTab = tab,
            allShops = shops,
            filteredShops = filteredShops,
            shopSearchQuery = shopQuery,
            shopFilter = sFilter,
            allLands = lands,
            filteredLands = filteredLands,
            landSearchQuery = landQuery,
            allTransactions = transactions,
            filteredTransactions = filteredTransactions,
            transactionFilter = tFilter,
            summary = summary,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = AssetDashboardUiState()
    )

    fun selectTab(tab: AssetTab) {
        selectedTab.value = tab
    }

    fun openDueShops() {
        shopFilter.value = ShopFilter.HAS_DUE
        selectedTab.value = AssetTab.SHOPS
    }

    fun updateShopSearchQuery(query: String) {
        shopSearchQuery.value = query
    }

    fun updateShopFilter(filter: ShopFilter) {
        shopFilter.value = filter
    }

    fun updateLandSearchQuery(query: String) {
        landSearchQuery.value = query
    }

    fun updateTransactionFilter(filter: TransactionFilter) {
        transactionFilter.value = filter
    }

    suspend fun copyPhotoFromUri(uri: Uri): String? {
        return photoHelper.savePickedPhoto(uri)
    }

    fun saveShop(shop: ShopEntity, oldPhotoPathToDelete: String? = null) {
        viewModelScope.launch {
            val isNew = shop.id == 0L
            repository.saveShop(shop)
            if (oldPhotoPathToDelete != null && oldPhotoPathToDelete != shop.photoPath) {
                photoHelper.deletePhoto(oldPhotoPathToDelete)
            }
            _snackbarMessages.emit(
                if (isNew) "নতুন দোকান সফলভাবে যোগ হয়েছে" else "দোকানের তথ্য আপডেট হয়েছে"
            )
        }
    }

    fun deleteShop(shop: ShopEntity) {
        viewModelScope.launch {
            repository.deleteShop(shop)
            photoHelper.deletePhoto(shop.photoPath)
            _snackbarMessages.emit("দোকানের হিসাব মুছে ফেলা হয়েছে")
        }
    }

    fun addMonthlyRentToDue(shop: ShopEntity) {
        viewModelScope.launch {
            repository.addMonthlyRentToDue(shop)
            _snackbarMessages.emit("${shop.tenantName}-এর বকেয়ায় মাসিক ভাড়া যোগ হয়েছে")
        }
    }

    fun recordRentPayment(shop: ShopEntity, paidAmount: Double) {
        viewModelScope.launch {
            repository.recordPayment(shop, paidAmount)
            _snackbarMessages.emit("${FormattingUtils.formatTaka(paidAmount)} ভাড়া আদায় ও আয় হিসেবে যোগ হয়েছে")
        }
    }

    fun saveLand(land: LandEntity, oldPhotoPathToDelete: String? = null) {
        viewModelScope.launch {
            val isNew = land.id == 0L
            repository.saveLand(land)
            if (oldPhotoPathToDelete != null && oldPhotoPathToDelete != land.photoPath) {
                photoHelper.deletePhoto(oldPhotoPathToDelete)
            }
            _snackbarMessages.emit(
                if (isNew) "নতুন জমিন তালিকায় যোগ হয়েছে" else "জমিনের তথ্য আপডেট হয়েছে"
            )
        }
    }

    fun deleteLand(land: LandEntity) {
        viewModelScope.launch {
            repository.deleteLand(land)
            photoHelper.deletePhoto(land.photoPath)
            _snackbarMessages.emit("জমিনের তথ্য মুছে ফেলা হয়েছে")
        }
    }

    fun saveTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            val isNew = transaction.id == 0L
            repository.saveTransaction(transaction)
            val typeLabel = if (transaction.isIncome) "আয়" else "ব্যয়"
            _snackbarMessages.emit(
                if (isNew) "নতুন $typeLabel সংরক্ষণ করা হয়েছে" else "$typeLabel-এর হিসাব আপডেট হয়েছে"
            )
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
            _snackbarMessages.emit("লেনদেনের হিসাব মুছে ফেলা হয়েছে")
        }
    }
}
