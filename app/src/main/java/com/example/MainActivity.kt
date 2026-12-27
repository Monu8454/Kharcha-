package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.BudgetPreferences
import com.example.data.local.KharchaDatabase
import com.example.data.local.TransactionEntity
import com.example.data.repository.KharchaRepository
import com.example.ui.components.AddEditTransactionSheet
import com.example.ui.screens.HisaabScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.KharchaBookTheme
import com.example.ui.viewmodel.KharchaViewModel
import com.example.ui.viewmodel.UiEvent

private enum class KharchaTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HISAAB(R.string.nav_hisaab, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_hisaab"),
    REPORT(R.string.nav_report, Icons.Rounded.PieChart, Icons.Outlined.PieChart, "nav_report"),
    SETTINGS(R.string.nav_budget, Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = KharchaDatabase.getInstance(applicationContext)
        val preferences = BudgetPreferences(applicationContext)
        val repository = KharchaRepository(database.transactionDao(), preferences)
        val factory = KharchaViewModel.Factory(repository)

        setContent {
            KharchaBookTheme {
                val kharchaViewModel: KharchaViewModel = viewModel(factory = factory)
                KharchaBookApp(viewModel = kharchaViewModel)
            }
        }
    }
}

@Composable
private fun KharchaBookApp(viewModel: KharchaViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by remember { mutableStateOf(KharchaTab.HISAAB) }
    var showSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    val undoLabel = stringResource(R.string.action_undo)

    // Back button returns to Hisaab tab from secondary tabs
    BackHandler(enabled = currentTab != KharchaTab.HISAAB) {
        currentTab = KharchaTab.HISAAB
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Short
                    )
                }

                is UiEvent.ShowUndoDelete -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Long
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restoreTransaction(event.deleted)
                    }
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (currentTab != KharchaTab.SETTINGS) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            editingTransaction = null
                            showSheet = true
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_add_entry)
                            )
                        },
                        text = { Text(stringResource(R.string.action_add)) },
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_transaction")
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        KharchaTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        KharchaTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)

                    when (currentTab) {
                        KharchaTab.HISAAB -> HisaabScreen(
                            uiState = uiState,
                            onPreviousMonth = { viewModel.changeMonth(-1) },
                            onNextMonth = { viewModel.changeMonth(1) },
                            onJumpToCurrent = { viewModel.jumpToCurrentMonth() },
                            onFilterChange = { viewModel.setFilter(it) },
                            onSearchToggle = { viewModel.setSearchActive(it) },
                            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                            onAddClick = {
                                editingTransaction = null
                                showSheet = true
                            },
                            onEditTransaction = { tx ->
                                editingTransaction = tx
                                showSheet = true
                            },
                            onDeleteTransaction = { tx ->
                                viewModel.deleteTransaction(tx)
                            },
                            modifier = contentModifier
                        )

                        KharchaTab.REPORT -> ReportScreen(
                            uiState = uiState,
                            onPreviousMonth = { viewModel.changeMonth(-1) },
                            onNextMonth = { viewModel.changeMonth(1) },
                            onJumpToCurrent = { viewModel.jumpToCurrentMonth() },
                            modifier = contentModifier
                        )

                        KharchaTab.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            onSaveBudget = { viewModel.saveMonthlyBudget(it) },
                            onClearBudget = { viewModel.clearMonthlyBudget() },
                            onClearAllData = { viewModel.clearAllData() },
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }

    if (showSheet) {
        AddEditTransactionSheet(
            editingTransaction = editingTransaction,
            onDismiss = {
                showSheet = false
                editingTransaction = null
            },
            onSave = { existingId, amount, type, category, paymentMode, note, timestamp ->
                viewModel.saveTransaction(
                    existingId = existingId,
                    amount = amount,
                    type = type,
                    category = category,
                    paymentMode = paymentMode,
                    note = note,
                    timestamp = timestamp
                )
            },
            onDelete = if (editingTransaction != null) {
                { tx -> viewModel.deleteTransaction(tx) }
            } else null
        )
    }
}
