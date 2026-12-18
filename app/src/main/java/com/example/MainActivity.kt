package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppDatabase
import com.example.data.AssetRepository
import com.example.data.LandEntity
import com.example.data.PhotoStorageHelper
import com.example.data.ShopEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.AssetTab
import com.example.ui.AssetViewModel
import com.example.ui.screens.AllTransactionsSheet
import com.example.ui.screens.HomeSummaryScreen
import com.example.ui.screens.LandDetailSheet
import com.example.ui.screens.LandEditorSheet
import com.example.ui.screens.LandsScreen
import com.example.ui.screens.ShopDetailSheet
import com.example.ui.screens.ShopEditorSheet
import com.example.ui.screens.ShopsScreen
import com.example.ui.screens.TransactionEditorSheet
import com.example.ui.theme.SompodHisabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SompodHisabTheme {
                SompodHisabApp()
            }
        }
    }
}

private data class TabItem(
    val tab: AssetTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val appTabs = listOf(
    TabItem(
        tab = AssetTab.SHOPS,
        label = "দোকানী",
        selectedIcon = Icons.Filled.Storefront,
        unselectedIcon = Icons.Outlined.Storefront,
        testTag = "tab_shops"
    ),
    TabItem(
        tab = AssetTab.LAND,
        label = "জমিন",
        selectedIcon = Icons.Filled.Landscape,
        unselectedIcon = Icons.Outlined.Landscape,
        testTag = "tab_land"
    ),
    TabItem(
        tab = AssetTab.HOME,
        label = "হোম",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "tab_home"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SompodHisabApp() {
    val viewModel: AssetViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = AppDatabase.getInstance(app)
                AssetViewModel(
                    repository = AssetRepository(db.assetDao()),
                    photoHelper = PhotoStorageHelper(app)
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showShopEditor by remember { mutableStateOf(false) }
    var editingShop by remember { mutableStateOf<ShopEntity?>(null) }
    var selectedShopId by remember { mutableStateOf<Long?>(null) }

    var showLandEditor by remember { mutableStateOf(false) }
    var editingLand by remember { mutableStateOf<LandEntity?>(null) }
    var selectedLandId by remember { mutableStateOf<Long?>(null) }

    var showTransactionEditor by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var defaultTransactionType by remember { mutableStateOf(TransactionType.INCOME) }
    var showAllTransactions by remember { mutableStateOf(false) }

    val selectedShop = remember(uiState.allShops, selectedShopId) {
        selectedShopId?.let { id -> uiState.allShops.firstOrNull { it.id == id } }
    }
    val selectedLand = remember(uiState.allLands, selectedLandId) {
        selectedLandId?.let { id -> uiState.allLands.firstOrNull { it.id == id } }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Return to Home tab when pressing back from Shops/Land tabs
    BackHandler(
        enabled = uiState.selectedTab != AssetTab.HOME &&
            !showShopEditor &&
            !showLandEditor &&
            !showTransactionEditor &&
            !showAllTransactions &&
            selectedShop == null &&
            selectedLand == null
    ) {
        viewModel.selectTab(AssetTab.HOME)
    }

    val topBarTitle = when (uiState.selectedTab) {
        AssetTab.SHOPS -> "দোকানী ও ভাড়ার হিসাব"
        AssetTab.LAND -> "জমিনের তালিকা"
        AssetTab.HOME -> "সম্পদ হিসাব"
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = topBarTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar {
                        appTabs.forEach { item ->
                            val selected = uiState.selectedTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                when (uiState.selectedTab) {
                    AssetTab.SHOPS -> {
                        ExtendedFloatingActionButton(
                            onClick = {
                                editingShop = null
                                showShopEditor = true
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.AddBusiness,
                                    contentDescription = null
                                )
                            },
                            text = { Text("নতুন দোকান") },
                            modifier = Modifier.testTag("fab_add_shop")
                        )
                    }
                    AssetTab.LAND -> {
                        ExtendedFloatingActionButton(
                            onClick = {
                                editingLand = null
                                showLandEditor = true
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.AddLocationAlt,
                                    contentDescription = null
                                )
                            },
                            text = { Text("নতুন জমিন") },
                            modifier = Modifier.testTag("fab_add_land")
                        )
                    }
                    AssetTab.HOME -> Unit
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        appTabs.forEach { item ->
                            val selected = uiState.selectedTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Crossfade(
                        targetState = uiState.selectedTab,
                        label = "tab_crossfade",
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxSize()
                    ) { tab ->
                        when (tab) {
                            AssetTab.SHOPS -> {
                                ShopsScreen(
                                    uiState = uiState,
                                    onSearchQueryChange = viewModel::updateShopSearchQuery,
                                    onFilterChange = viewModel::updateShopFilter,
                                    onAddShopClick = {
                                        editingShop = null
                                        showShopEditor = true
                                    },
                                    onShopClick = { shop -> selectedShopId = shop.id }
                                )
                            }
                            AssetTab.LAND -> {
                                LandsScreen(
                                    uiState = uiState,
                                    onSearchQueryChange = viewModel::updateLandSearchQuery,
                                    onAddLandClick = {
                                        editingLand = null
                                        showLandEditor = true
                                    },
                                    onLandClick = { land -> selectedLandId = land.id }
                                )
                            }
                            AssetTab.HOME -> {
                                HomeSummaryScreen(
                                    uiState = uiState,
                                    onAddShopClick = {
                                        editingShop = null
                                        showShopEditor = true
                                    },
                                    onAddLandClick = {
                                        editingLand = null
                                        showLandEditor = true
                                    },
                                    onAddIncomeClick = {
                                        editingTransaction = null
                                        defaultTransactionType = TransactionType.INCOME
                                        showTransactionEditor = true
                                    },
                                    onAddExpenseClick = {
                                        editingTransaction = null
                                        defaultTransactionType = TransactionType.EXPENSE
                                        showTransactionEditor = true
                                    },
                                    onTransactionClick = { tx ->
                                        editingTransaction = tx
                                        showTransactionEditor = true
                                    },
                                    onViewAllTransactionsClick = {
                                        showAllTransactions = true
                                    },
                                    onOpenDueShops = viewModel::openDueShops,
                                    onOpenAllShops = { viewModel.selectTab(AssetTab.SHOPS) },
                                    onOpenAllLands = { viewModel.selectTab(AssetTab.LAND) },
                                    onShopClick = { shop -> selectedShopId = shop.id },
                                    onLandClick = { land -> selectedLandId = land.id }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Shop Detail Sheet
    if (selectedShop != null) {
        ShopDetailSheet(
            shop = selectedShop,
            onEdit = {
                editingShop = selectedShop
                selectedShopId = null
                showShopEditor = true
            },
            onDelete = {
                viewModel.deleteShop(selectedShop)
                selectedShopId = null
            },
            onAddMonthlyDue = {
                viewModel.addMonthlyRentToDue(selectedShop)
            },
            onRecordPayment = { amount ->
                viewModel.recordRentPayment(selectedShop, amount)
            },
            onDismiss = { selectedShopId = null }
        )
    }

    // Shop Add/Edit Sheet
    if (showShopEditor) {
        ShopEditorSheet(
            initialShop = editingShop,
            onCopyPhoto = viewModel::copyPhotoFromUri,
            onSave = { shop, oldPhoto ->
                viewModel.saveShop(shop, oldPhoto)
                showShopEditor = false
                editingShop = null
            },
            onDismiss = {
                showShopEditor = false
                editingShop = null
            }
        )
    }

    // Land Detail Sheet
    if (selectedLand != null) {
        LandDetailSheet(
            land = selectedLand,
            onEdit = {
                editingLand = selectedLand
                selectedLandId = null
                showLandEditor = true
            },
            onDelete = {
                viewModel.deleteLand(selectedLand)
                selectedLandId = null
            },
            onDismiss = { selectedLandId = null }
        )
    }

    // Land Add/Edit Sheet
    if (showLandEditor) {
        LandEditorSheet(
            initialLand = editingLand,
            onCopyPhoto = viewModel::copyPhotoFromUri,
            onSave = { land, oldPhoto ->
                viewModel.saveLand(land, oldPhoto)
                showLandEditor = false
                editingLand = null
            },
            onDismiss = {
                showLandEditor = false
                editingLand = null
            }
        )
    }

    // All Income/Expense Transactions Sheet
    if (showAllTransactions) {
        AllTransactionsSheet(
            transactions = uiState.filteredTransactions,
            filter = uiState.transactionFilter,
            onFilterChange = viewModel::updateTransactionFilter,
            onTransactionClick = { tx ->
                showAllTransactions = false
                editingTransaction = tx
                showTransactionEditor = true
            },
            onDismiss = { showAllTransactions = false }
        )
    }

    // Income/Expense Add/Edit Sheet
    if (showTransactionEditor) {
        TransactionEditorSheet(
            initialTransaction = editingTransaction,
            defaultType = defaultTransactionType,
            onSave = { tx ->
                viewModel.saveTransaction(tx)
                showTransactionEditor = false
                editingTransaction = null
            },
            onDelete = { tx ->
                viewModel.deleteTransaction(tx)
                showTransactionEditor = false
                editingTransaction = null
            },
            onDismiss = {
                showTransactionEditor = false
                editingTransaction = null
            }
        )
    }
}
