package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.LocalShipping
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CustomerDue
import com.example.data.DailyTransaction
import com.example.data.DeliveryAreaRate
import com.example.data.DeliveryOrder
import com.example.data.DuePaymentType
import com.example.data.TransactionType
import com.example.ui.AppTab
import com.example.ui.AppViewModel
import com.example.ui.UiEvent
import com.example.ui.components.AreaRateDialog
import com.example.ui.components.CustomerDueDialog
import com.example.ui.components.DeliveryOrderDialog
import com.example.ui.components.DeliveryRateChartDialog
import com.example.ui.components.DueMovementDialog
import com.example.ui.components.RestoreConfirmDialog
import com.example.ui.components.ShopProfileDialog
import com.example.ui.components.TransactionEntryDialog
import com.example.ui.screens.BackupProfileScreen
import com.example.ui.screens.DeliveryScreen
import com.example.ui.screens.DueScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.theme.BarirBazarTheme

class MainActivity : ComponentActivity() {
  private val viewModel: AppViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      BarirBazarTheme {
        BarirBazarApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
private fun BarirBazarApp(viewModel: AppViewModel) {
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }

  var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
  var showTxDialog by remember { mutableStateOf(false) }
  var txDefaultType by remember { mutableStateOf(TransactionType.INCOME) }
  var editingTx by remember { mutableStateOf<DailyTransaction?>(null) }

  var showOrderDialog by remember { mutableStateOf(false) }
  var editingOrder by remember { mutableStateOf<DeliveryOrder?>(null) }

  var showCustomerDialog by remember { mutableStateOf(false) }
  var editingCustomer by remember { mutableStateOf<CustomerDue?>(null) }
  var dueMovementTarget by remember { mutableStateOf<Pair<CustomerDue, String>?>(null) }

  var showAreaDialog by remember { mutableStateOf(false) }
  var editingArea by remember { mutableStateOf<DeliveryAreaRate?>(null) }
  var showRateChartDialog by remember { mutableStateOf(false) }
  var showProfileDialog by remember { mutableStateOf(false) }

  val homeState by viewModel.homeState.collectAsStateWithLifecycle()
  val deliveryState by viewModel.deliveryState.collectAsStateWithLifecycle()
  val reportsState by viewModel.reportsState.collectAsStateWithLifecycle()
  val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
  val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
  val allCustomers by viewModel.allCustomers.collectAsStateWithLifecycle()
  val filteredCustomers by viewModel.filteredCustomers.collectAsStateWithLifecycle()
  val allDuePayments by viewModel.allDuePayments.collectAsStateWithLifecycle()
  val areaRates by viewModel.areaRates.collectAsStateWithLifecycle()
  val profile by viewModel.shopProfile.collectAsStateWithLifecycle()
  val dueSearch by viewModel.dueSearch.collectAsStateWithLifecycle()
  val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
  val hasInternalBackup by viewModel.hasInternalBackup.collectAsStateWithLifecycle()
  val restorePreview by viewModel.restorePreview.collectAsStateWithLifecycle()

  // SAF single-file Backup & Restore launchers (zero storage permissions!)
  val createBackupLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json"),
  ) { uri ->
    if (uri != null) viewModel.exportBackupToUri(uri)
  }

  val openBackupLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) viewModel.prepareRestoreFromUri(uri)
  }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      when (event) {
        is UiEvent.Message -> snackbarHostState.showSnackbar(event.text)
        is UiEvent.LaunchShare -> {
          runCatching {
            context.startActivity(Intent.createChooser(event.intent, "ব্যাকআপ ফাইল শেয়ার করুন"))
          }.onFailure {
            snackbarHostState.showSnackbar("শেয়ার করার অ্যাপ পাওয়া যায়নি")
          }
        }
      }
    }
  }

  // Handle back press on secondary tabs -> return to Home tab
  BackHandler(enabled = currentTab != AppTab.HOME) {
    currentTab = AppTab.HOME
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(
            windowInsets = WindowInsets.navigationBars,
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            AppTab.entries.forEach { tab ->
              val selected = currentTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { currentTab = tab },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.labelBn,
                  )
                },
                label = { Text(tab.labelBn) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
              )
            }
          }
        }
      },
      floatingActionButton = {
        when (currentTab) {
          AppTab.HOME -> ExtendedFloatingActionButton(
            onClick = {
              editingTx = null
              txDefaultType = TransactionType.INCOME
              showTxDialog = true
            },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text("হিসাব যোগ") },
            modifier = Modifier.testTag("fab_add_tx"),
          )
          AppTab.DELIVERY -> ExtendedFloatingActionButton(
            onClick = {
              editingOrder = null
              showOrderDialog = true
            },
            icon = { Icon(Icons.Rounded.LocalShipping, contentDescription = null) },
            text = { Text("নতুন অর্ডার") },
            modifier = Modifier.testTag("fab_add_order"),
          )
          AppTab.DUE -> ExtendedFloatingActionButton(
            onClick = {
              editingCustomer = null
              showCustomerDialog = true
            },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text("নতুন গ্রাহক") },
            modifier = Modifier.testTag("fab_add_customer"),
          )
          AppTab.REPORTS, AppTab.BACKUP -> Unit
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useNavRail) {
          NavigationRail(
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            AppTab.entries.forEach { tab ->
              val selected = currentTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { currentTab = tab },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.labelBn,
                  )
                },
                label = { Text(tab.labelBn) },
              )
            }
          }
        }

        Box(
          modifier = Modifier.weight(1f).fillMaxSize(),
          contentAlignment = Alignment.TopCenter,
        ) {
          Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxSize()) {
            Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
              when (tab) {
                AppTab.HOME -> HomeScreen(
                  state = homeState,
                  profile = profile,
                  onSelectDateRange = viewModel::setDateRange,
                  onSelectLedgerFilter = viewModel::setLedgerFilter,
                  onAddIncome = {
                    editingTx = null
                    txDefaultType = TransactionType.INCOME
                    showTxDialog = true
                  },
                  onAddExpense = {
                    editingTx = null
                    txDefaultType = TransactionType.EXPENSE
                    showTxDialog = true
                  },
                  onAddOrder = {
                    editingOrder = null
                    showOrderDialog = true
                  },
                  onQuickBackup = { viewModel.quickOneClickBackup() },
                  onEditTransaction = {
                    editingTx = it
                    showTxDialog = true
                  },
                  onDeleteTransaction = viewModel::deleteTransaction,
                  onGoToDelivery = { currentTab = AppTab.DELIVERY },
                  onGoToReports = { currentTab = AppTab.REPORTS },
                )

                AppTab.REPORTS -> ReportsScreen(
                  state = reportsState,
                  profile = profile,
                  onPrevMonth = viewModel::selectPrevReportMonth,
                  onNextMonth = viewModel::selectNextReportMonth,
                  onSelectReportDay = viewModel::setSelectedReportDay,
                  onSaveDailyOtherExpense = viewModel::saveDailyOtherExpense,
                  onSaveMonthlyExpense = viewModel::saveMonthlyExpense,
                )

                AppTab.DELIVERY -> DeliveryScreen(
                  state = deliveryState,
                  onStatusFilterChange = viewModel::setOrderStatusFilter,
                  onSearchChange = viewModel::setOrderSearch,
                  onAddOrder = {
                    editingOrder = null
                    showOrderDialog = true
                  },
                  onEditOrder = {
                    editingOrder = it
                    showOrderDialog = true
                  },
                  onAdvanceStatus = viewModel::updateOrderStatus,
                  onSyncToLedger = viewModel::syncOrderToLedger,
                  onDeleteOrder = viewModel::deleteDeliveryOrder,
                  onOpenRateChart = { showRateChartDialog = true },
                )

                AppTab.DUE -> DueScreen(
                  customers = filteredCustomers,
                  allPayments = allDuePayments,
                  searchQuery = dueSearch,
                  onSearchChange = viewModel::setDueSearch,
                  onAddCustomer = {
                    editingCustomer = null
                    showCustomerDialog = true
                  },
                  onEditCustomer = {
                    editingCustomer = it
                    showCustomerDialog = true
                  },
                  onAddDueAmount = { dueMovementTarget = it to DuePaymentType.ADD_DUE },
                  onCollectPayment = { dueMovementTarget = it to DuePaymentType.COLLECT },
                  onDeleteCustomer = viewModel::deleteCustomerDue,
                )

                AppTab.BACKUP -> BackupProfileScreen(
                  profile = profile,
                  areaRates = areaRates,
                  transactionCount = allTransactions.size,
                  orderCount = allOrders.size,
                  customerCount = allCustomers.size,
                  hasInternalBackup = hasInternalBackup,
                  isBusy = isBusy,
                  onOneClickSaveToFile = {
                    createBackupLauncher.launch(viewModel.suggestBackupFileName())
                  },
                  onQuickInternalBackup = viewModel::quickOneClickBackup,
                  onOneClickRestoreFromFile = {
                    openBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                  },
                  onQuickRestoreFromSnapshot = viewModel::prepareRestoreFromQuickSnapshot,
                  onShareBackupFile = viewModel::shareBackupFile,
                  onAddArea = {
                    editingArea = null
                    showAreaDialog = true
                  },
                  onEditArea = {
                    editingArea = it
                    showAreaDialog = true
                  },
                  onDeleteArea = viewModel::deleteAreaRate,
                  onOpenRateChart = { showRateChartDialog = true },
                  onEditProfile = { showProfileDialog = true },
                )
              }
            }
          }
        }
      }
    }
  }

  // Modal Dialogs
  if (showTxDialog) {
    TransactionEntryDialog(
      initial = editingTx,
      defaultType = txDefaultType,
      onDismiss = { showTxDialog = false },
      onSave = { tx ->
        viewModel.saveTransaction(tx)
        showTxDialog = false
      },
    )
  }

  if (showOrderDialog) {
    DeliveryOrderDialog(
      initial = editingOrder,
      areaRates = areaRates,
      onDismiss = { showOrderDialog = false },
      onSave = { order, autoSync ->
        viewModel.saveDeliveryOrder(order, autoSync)
        showOrderDialog = false
      },
    )
  }

  if (showCustomerDialog) {
    CustomerDueDialog(
      initial = editingCustomer,
      areaRates = areaRates,
      onDismiss = { showCustomerDialog = false },
      onSave = { customer, initialNote ->
        viewModel.saveCustomerDue(customer, initialNote)
        showCustomerDialog = false
      },
    )
  }

  dueMovementTarget?.let { (customer, type) ->
    DueMovementDialog(
      customer = customer,
      type = type,
      onDismiss = { dueMovementTarget = null },
      onConfirm = { amount, note, postToLedger ->
        viewModel.recordDueMovement(customer, type, amount, note, postToLedger)
        dueMovementTarget = null
      },
    )
  }

  if (showAreaDialog) {
    AreaRateDialog(
      initial = editingArea,
      onDismiss = { showAreaDialog = false },
      onSave = { rate ->
        viewModel.saveAreaRate(rate)
        showAreaDialog = false
      },
    )
  }

  if (showProfileDialog) {
    ShopProfileDialog(
      initial = profile,
      onDismiss = { showProfileDialog = false },
      onSave = { updated ->
        viewModel.saveShopProfile(updated)
        showProfileDialog = false
      },
    )
  }

  restorePreview?.let { preview ->
    RestoreConfirmDialog(
      preview = preview,
      onDismiss = viewModel::dismissRestorePreview,
      onConfirm = viewModel::confirmRestore,
    )
  }

  if (showRateChartDialog) {
    DeliveryRateChartDialog(
      areaRates = areaRates,
      onDismiss = { showRateChartDialog = false },
    )
  }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
  AppTab.HOME -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
  AppTab.DELIVERY -> if (selected) Icons.Rounded.LocalShipping else Icons.Outlined.LocalShipping
  AppTab.REPORTS -> if (selected) Icons.Rounded.Assessment else Icons.Outlined.Assessment
  AppTab.DUE -> if (selected) Icons.Rounded.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
  AppTab.BACKUP -> if (selected) Icons.Rounded.Backup else Icons.Outlined.Backup
}
