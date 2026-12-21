package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BackupManager
import com.example.data.BackupPreview
import com.example.data.BusinessRepository
import com.example.data.CustomerDue
import com.example.data.DailyOtherExpense
import com.example.data.DailyTransaction
import com.example.data.DeliveryAreaRate
import com.example.data.DeliveryOrder
import com.example.data.DuePayment
import com.example.data.DuePaymentType
import com.example.data.MonthlyExpense
import com.example.data.OrderStatus
import com.example.data.ShopProfile
import com.example.data.ShopUnit
import com.example.data.TransactionCategory
import com.example.data.TransactionType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AppTab(val labelBn: String) {
  HOME("হিসাব"),
  DELIVERY("ডেলিভারি"),
  REPORTS("রিপোর্ট"),
  DUE("বাকি"),
  BACKUP("ব্যাকআপ"),
}

enum class DateRangeFilter(val labelBn: String) {
  TODAY("আজ"),
  YESTERDAY("গতকাল"),
  THIS_MONTH("এই মাস"),
  ALL("সব"),
}

enum class LedgerFilter(val labelBn: String) {
  ALL("সব"),
  INCOME("আয়"),
  EXPENSE("খরচ"),
  GROCERY("বাড়ির বাজার"),
  STATIONERY("স্টেশনারী"),
  DELIVERY("ডেলিভারি"),
}

data class DailySummaryRow(
  val dayStartMillis: Long,
  val dateLabel: String,
  val shortLabel: String,
  val income: Double,
  val expense: Double,
  val deliveryCharge: Double,
  val orderCount: Int,
)

data class MonthlySummaryRow(
  val year: Int,
  val month: Int,
  val monthLabel: String,
  val income: Double,
  val expense: Double,
  val orderCount: Int,
)

data class ReportsUiState(
  val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
  val selectedMonth: Int = Calendar.getInstance().get(Calendar.MONTH),
  val selectedMonthKey: String = "",
  val selectedMonthLabel: String = "",
  val canGoNextMonth: Boolean = false,
  val selectedDayMillis: Long = startOfDayMillis(0),
  val selectedDayKey: String = "",
  val selectedDayLabel: String = "",
  val selectedDayOrdersCount: Int = 0,
  val selectedDayTotalSales: Double = 0.0,
  val selectedDayDeliveryProfit: Double = 0.0,
  val selectedDaySalesProfit: Double = 0.0,
  val selectedDayOtherExpense: Double = 0.0,
  val selectedDayNetProfit: Double = 0.0,
  val selectedMonthExpenseEntry: MonthlyExpense = MonthlyExpense(yearMonth = ""),
  val monthDailyOtherExpensesTotal: Double = 0.0,
  val todayIncome: Double = 0.0,
  val todayExpense: Double = 0.0,
  val todayTotalSales: Double = 0.0,
  val todayDeliveryProfit: Double = 0.0,
  val todaySalesProfit: Double = 0.0,
  val todayOtherExpense: Double = 0.0,
  val todayNetProfit: Double = 0.0,
  val todayOrdersCount: Int = 0,
  val currentMonthIncome: Double = 0.0,
  val currentMonthExpense: Double = 0.0,
  val currentMonthOrdersCount: Int = 0,
  val monthIncome: Double = 0.0,
  val monthExpense: Double = 0.0,
  val monthNetProfit: Double = 0.0,
  val monthTotalSales: Double = 0.0,
  val monthDeliveryProfit: Double = 0.0,
  val monthSalesProfit: Double = 0.0,
  val monthOtherExpense: Double = 0.0,
  val monthRealProfit: Double = 0.0,
  val avgDailyIncome: Double = 0.0,
  val activeDaysCount: Int = 0,
  val monthGroceryIncome: Double = 0.0,
  val monthStationeryIncome: Double = 0.0,
  val monthDeliveryCharge: Double = 0.0,
  val monthDeliveryCost: Double = 0.0,
  val totalOrdersCount: Int = 0,
  val last7Days: List<DailySummaryRow> = emptyList(),
  val dailyRows: List<DailySummaryRow> = emptyList(),
  val monthlyRows: List<MonthlySummaryRow> = emptyList(),
)

data class HomeUiState(
  val dateRange: DateRangeFilter = DateRangeFilter.TODAY,
  val ledgerFilter: LedgerFilter = LedgerFilter.ALL,
  val totalIncome: Double = 0.0,
  val totalExpense: Double = 0.0,
  val netBalance: Double = 0.0,
  val todayIncome: Double = 0.0,
  val monthIncome: Double = 0.0,
  val grocerySales: Double = 0.0,
  val stationerySales: Double = 0.0,
  val deliveryFeeIncome: Double = 0.0,
  val deliveryCost: Double = 0.0,
  val periodOrdersCount: Int = 0,
  val pendingOrdersCount: Int = 0,
  val totalDueReceivable: Double = 0.0,
  val filteredTransactions: List<DailyTransaction> = emptyList(),
  val periodTransactions: List<DailyTransaction> = emptyList(),
  val periodOrders: List<DeliveryOrder> = emptyList(),
)

data class DeliveryUiState(
  val statusFilter: String = "ALL",
  val areaFilter: String = "ALL",
  val searchQuery: String = "",
  val todayOrders: Int = 0,
  val monthOrders: Int = 0,
  val totalOrders: Int = 0,
  val pendingOrders: Int = 0,
  val completedOrders: Int = 0,
  val totalDeliveryCharge: Double = 0.0,
  val totalDeliveryCost: Double = 0.0,
  val netDeliveryProfit: Double = 0.0,
  val filteredOrders: List<DeliveryOrder> = emptyList(),
)

sealed interface UiEvent {
  data class Message(val text: String) : UiEvent
  data class LaunchShare(val intent: Intent) : UiEvent
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
  private val database = AppDatabase.getInstance(application)
  private val backupManager = BackupManager(application, database)
  val repository = BusinessRepository(database, backupManager)

  private val _dateRange = MutableStateFlow(DateRangeFilter.TODAY)
  private val _ledgerFilter = MutableStateFlow(LedgerFilter.ALL)
  private val _orderStatusFilter = MutableStateFlow("ALL")
  private val _orderSearch = MutableStateFlow("")
  private val _dueSearch = MutableStateFlow("")
  private val _monthOffset = MutableStateFlow(0)
  private val _selectedReportDayMillis = MutableStateFlow(startOfDayMillis(0))
  private val _isBusy = MutableStateFlow(false)
  private val _restorePreview = MutableStateFlow<BackupPreview?>(null)
  private val _hasInternalBackup = MutableStateFlow(false)
  private val _events = MutableSharedFlow<UiEvent>()

  val events = _events.asSharedFlow()
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()
  val restorePreview: StateFlow<BackupPreview?> = _restorePreview.asStateFlow()
  val hasInternalBackup: StateFlow<Boolean> = _hasInternalBackup.asStateFlow()
  val dueSearch: StateFlow<String> = _dueSearch.asStateFlow()
  val orderSearch: StateFlow<String> = _orderSearch.asStateFlow()

  val allTransactions: StateFlow<List<DailyTransaction>> = repository.transactions
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allOrders: StateFlow<List<DeliveryOrder>> = repository.deliveryOrders
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allCustomers: StateFlow<List<CustomerDue>> = repository.customerDues
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allDuePayments: StateFlow<List<DuePayment>> = repository.duePayments
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val areaRates: StateFlow<List<DeliveryAreaRate>> = repository.areaRates
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val monthlyExpenses: StateFlow<List<MonthlyExpense>> = repository.monthlyExpenses
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val dailyOtherExpenses: StateFlow<List<DailyOtherExpense>> = repository.dailyOtherExpenses
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val shopProfile: StateFlow<ShopProfile> = repository.shopProfile
    .combine(MutableStateFlow(Unit)) { p, _ -> p ?: ShopProfile() }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShopProfile())

  val homeState: StateFlow<HomeUiState> = combine(
    allTransactions,
    allOrders,
    allCustomers,
    _dateRange,
    _ledgerFilter,
  ) { txs, orders, customers, range, filter ->
    val periodTxs = filterByRange(txs, range) { it.timestamp }
    val periodOrders = filterByRange(orders, range) { it.timestamp }

    val income = periodTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val expense = periodTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val grocery = periodTxs
      .filter { it.type == TransactionType.INCOME && it.category == TransactionCategory.GROCERY_SALE }
      .sumOf { it.amount }
    val stationery = periodTxs
      .filter { it.type == TransactionType.INCOME && it.category == TransactionCategory.STATIONERY_SALE }
      .sumOf { it.amount }
    val delFee = periodTxs
      .filter { it.type == TransactionType.INCOME && it.category == TransactionCategory.DELIVERY_FEE }
      .sumOf { it.amount }
    val delCost = periodTxs
      .filter { it.type == TransactionType.EXPENSE && it.category == TransactionCategory.DELIVERY_COST }
      .sumOf { it.amount }

    val filtered = periodTxs.filter { tx ->
      when (filter) {
        LedgerFilter.ALL -> true
        LedgerFilter.INCOME -> tx.type == TransactionType.INCOME
        LedgerFilter.EXPENSE -> tx.type == TransactionType.EXPENSE
        LedgerFilter.GROCERY -> tx.shopUnit == ShopUnit.BARIR_BAZAR
        LedgerFilter.STATIONERY -> tx.shopUnit == ShopUnit.HASAN_STATIONERY
        LedgerFilter.DELIVERY -> tx.category == TransactionCategory.DELIVERY_FEE || tx.category == TransactionCategory.DELIVERY_COST
      }
    }

    val todayStart = startOfDayMillis(0)
    val monthStart = startOfMonthMillis()
    val todayInc = txs.filter { it.timestamp >= todayStart && it.type == TransactionType.INCOME }.sumOf { it.amount }
    val monthInc = txs.filter { it.timestamp >= monthStart && it.type == TransactionType.INCOME }.sumOf { it.amount }

    HomeUiState(
      dateRange = range,
      ledgerFilter = filter,
      totalIncome = income,
      totalExpense = expense,
      netBalance = income - expense,
      todayIncome = todayInc,
      monthIncome = monthInc,
      grocerySales = grocery,
      stationerySales = stationery,
      deliveryFeeIncome = delFee,
      deliveryCost = delCost,
      periodOrdersCount = periodOrders.size,
      pendingOrdersCount = orders.count {
        it.status == OrderStatus.PENDING || it.status == OrderStatus.PACKING || it.status == OrderStatus.OUT_FOR_DELIVERY
      },
      totalDueReceivable = customers.sumOf { it.totalDue },
      filteredTransactions = filtered,
      periodTransactions = periodTxs,
      periodOrders = periodOrders,
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

  private val reportDateFilters = combine(_monthOffset, _selectedReportDayMillis) { offset, dayMillis ->
    offset to dayMillis
  }

  private val reportExpenseData = combine(monthlyExpenses, dailyOtherExpenses) { mExp, dExp ->
    mExp to dExp
  }

  val reportsState: StateFlow<ReportsUiState> = combine(
    allTransactions,
    allOrders,
    reportDateFilters,
    reportExpenseData,
  ) { txs, orders, dateFilters, expenseData ->
    val offset = dateFilters.first
    val selDayStartInput = dateFilters.second
    val mExpList = expenseData.first
    val dExpList = expenseData.second

    val bnLocale = Locale("bn", "BD")
    val monthFmt = SimpleDateFormat("MMMM yyyy", bnLocale)
    val fullDayFmt = SimpleDateFormat("dd MMM, EEE", bnLocale)
    val shortDayFmt = SimpleDateFormat("dd", bnLocale)
    val monthKeyFmt = SimpleDateFormat("yyyy-MM", Locale.US)
    val dayKeyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val dayInputFmt = SimpleDateFormat("dd/MM/yyyy", Locale.US)

    val nowCal = Calendar.getInstance()
    val todayStart = startOfDayMillis(0)
    val currentMonthStart = startOfMonthMillis()

    val selectedDayCal = Calendar.getInstance().apply {
      timeInMillis = selDayStartInput
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val selDayStart = selectedDayCal.timeInMillis
    val selDayEnd = (selectedDayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }.timeInMillis
    val selDayKey = dayKeyFmt.format(Date(selDayStart))
    val selDayLabel = dayInputFmt.format(Date(selDayStart))

    val selectedCal = Calendar.getInstance().apply {
      set(Calendar.DAY_OF_MONTH, 1)
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
      add(Calendar.MONTH, offset)
    }
    val selYear = selectedCal.get(Calendar.YEAR)
    val selMonth = selectedCal.get(Calendar.MONTH)
    val selMonthStart = selectedCal.timeInMillis
    val selMonthEnd = (selectedCal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }.timeInMillis
    val selMonthKey = monthKeyFmt.format(Date(selMonthStart))

    val todayTxs = txs.filter { it.timestamp >= todayStart }
    val curMonthTxs = txs.filter { it.timestamp >= currentMonthStart }
    val selDayTxs = txs.filter { it.timestamp in selDayStart until selDayEnd }
    val selDayOrders = orders.filter { it.timestamp in selDayStart until selDayEnd && it.status != OrderStatus.CANCELLED }
    val monthTxs = txs.filter { it.timestamp in selMonthStart until selMonthEnd }
    val monthOrders = orders.filter { it.timestamp in selMonthStart until selMonthEnd && it.status != OrderStatus.CANCELLED }

    val mIncome = monthTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val mExpense = monthTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val mGrocery = monthTxs.filter { it.type == TransactionType.INCOME && it.category == TransactionCategory.GROCERY_SALE }.sumOf { it.amount }
    val mStationery = monthTxs.filter { it.type == TransactionType.INCOME && it.category == TransactionCategory.STATIONERY_SALE }.sumOf { it.amount }
    val mDelCharge = monthTxs.filter { it.type == TransactionType.INCOME && it.category == TransactionCategory.DELIVERY_FEE }.sumOf { it.amount }
    val mDelCost = monthTxs.filter { it.type == TransactionType.EXPENSE && it.category == TransactionCategory.DELIVERY_COST }.sumOf { it.amount }

    fun dayBucket(ts: Long): Long {
      val c = Calendar.getInstance().apply {
        timeInMillis = ts
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
      return c.timeInMillis
    }

    val txByDay = monthTxs.groupBy { dayBucket(it.timestamp) }
    val ordersByDay = monthOrders.groupBy { dayBucket(it.timestamp) }
    val activeDayKeys = (txByDay.keys + ordersByDay.keys).sortedDescending()
    val dailyRows = activeDayKeys.map { dayStart ->
      val dTxs = txByDay[dayStart].orEmpty()
      val dOrders = ordersByDay[dayStart].orEmpty()
      DailySummaryRow(
        dayStartMillis = dayStart,
        dateLabel = fullDayFmt.format(Date(dayStart)).toBnDigits(),
        shortLabel = shortDayFmt.format(Date(dayStart)).toBnDigits(),
        income = dTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
        expense = dTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
        deliveryCharge = dOrders.sumOf { it.deliveryCharge },
        orderCount = dOrders.size,
      )
    }

    val last7Days = (-6..0).map { d ->
      val dStart = startOfDayMillis(d)
      val dEnd = startOfDayMillis(d + 1)
      val dTxs = txs.filter { it.timestamp in dStart until dEnd }
      val dOrders = orders.filter { it.timestamp in dStart until dEnd && it.status != OrderStatus.CANCELLED }
      DailySummaryRow(
        dayStartMillis = dStart,
        dateLabel = fullDayFmt.format(Date(dStart)).toBnDigits(),
        shortLabel = shortDayFmt.format(Date(dStart)).toBnDigits(),
        income = dTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
        expense = dTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
        deliveryCharge = dOrders.sumOf { it.deliveryCharge },
        orderCount = dOrders.size,
      )
    }

    val monthlyRows = (0 downTo -5).map { back ->
      val c = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.MONTH, back)
      }
      val ms = c.timeInMillis
      val me = (c.clone() as Calendar).apply { add(Calendar.MONTH, 1) }.timeInMillis
      val mT = txs.filter { it.timestamp in ms until me }
      val mO = orders.filter { it.timestamp in ms until me && it.status != OrderStatus.CANCELLED }
      MonthlySummaryRow(
        year = c.get(Calendar.YEAR),
        month = c.get(Calendar.MONTH),
        monthLabel = monthFmt.format(Date(ms)).toBnDigits(),
        income = mT.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
        expense = mT.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
        orderCount = mO.size,
      )
    }

    val daysInMonthDivisor = if (selYear == nowCal.get(Calendar.YEAR) && selMonth == nowCal.get(Calendar.MONTH)) {
      nowCal.get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
    } else {
      selectedCal.getActualMaximum(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
    }

    val todayOrdersList = orders.filter { it.timestamp >= todayStart && it.status != OrderStatus.CANCELLED }
    val curMonthOrdersList = orders.filter { it.timestamp >= currentMonthStart && it.status != OrderStatus.CANCELLED }

    val todayKey = dayKeyFmt.format(Date(todayStart))
    val tSavedOther = dExpList.firstOrNull { it.dayKey == todayKey }?.otherExpense ?: 0.0
    val tSales = todayOrdersList.sumOf { it.productAmount } +
      todayTxs.filter { it.type == TransactionType.INCOME && (it.category == TransactionCategory.GROCERY_SALE || it.category == TransactionCategory.STATIONERY_SALE) && !it.title.startsWith("অর্ডার ") }.sumOf { it.amount }
    val tDelProfit = todayOrdersList.sumOf { it.netDeliveryProfit }
    val tSalesProfit = todayOrdersList.filter { it.purchaseAmount > 0.0 }.sumOf { it.productProfit }

    val selDaySavedOther = dExpList.firstOrNull { it.dayKey == selDayKey }?.otherExpense ?: 0.0
    val selDaySales = selDayOrders.sumOf { it.productAmount } +
      selDayTxs.filter { it.type == TransactionType.INCOME && (it.category == TransactionCategory.GROCERY_SALE || it.category == TransactionCategory.STATIONERY_SALE) && !it.title.startsWith("অর্ডার ") }.sumOf { it.amount }
    val selDayDelProfit = selDayOrders.sumOf { it.netDeliveryProfit }
    val selDaySalesProfit = selDayOrders.filter { it.purchaseAmount > 0.0 }.sumOf { it.productProfit }

    val selMonthExpEntry = mExpList.firstOrNull { it.yearMonth == selMonthKey } ?: MonthlyExpense(yearMonth = selMonthKey)
    val monthDailyOtherSum = dExpList.filter { it.dayKey.startsWith("$selMonthKey-") }.sumOf { it.otherExpense }

    val mSales = monthOrders.sumOf { it.productAmount } +
      monthTxs.filter { it.type == TransactionType.INCOME && (it.category == TransactionCategory.GROCERY_SALE || it.category == TransactionCategory.STATIONERY_SALE) && !it.title.startsWith("অর্ডার ") }.sumOf { it.amount }
    val mDelProfit = monthOrders.sumOf { it.netDeliveryProfit }
    val mSalesProfit = monthOrders.filter { it.purchaseAmount > 0.0 }.sumOf { it.productProfit }
    val mFixedExpTotal = selMonthExpEntry.total

    ReportsUiState(
      selectedYear = selYear,
      selectedMonth = selMonth,
      selectedMonthKey = selMonthKey,
      selectedMonthLabel = monthFmt.format(Date(selMonthStart)).toBnDigits(),
      canGoNextMonth = offset < 0,
      selectedDayMillis = selDayStart,
      selectedDayKey = selDayKey,
      selectedDayLabel = selDayLabel,
      selectedDayOrdersCount = selDayOrders.size,
      selectedDayTotalSales = selDaySales,
      selectedDayDeliveryProfit = selDayDelProfit,
      selectedDaySalesProfit = selDaySalesProfit,
      selectedDayOtherExpense = selDaySavedOther,
      selectedDayNetProfit = (selDaySalesProfit + selDayDelProfit) - selDaySavedOther,
      selectedMonthExpenseEntry = selMonthExpEntry,
      monthDailyOtherExpensesTotal = monthDailyOtherSum,
      todayIncome = todayTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
      todayExpense = todayTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
      todayTotalSales = tSales,
      todayDeliveryProfit = tDelProfit,
      todaySalesProfit = tSalesProfit,
      todayOtherExpense = tSavedOther,
      todayNetProfit = (tSalesProfit + tDelProfit) - tSavedOther,
      todayOrdersCount = todayOrdersList.size,
      currentMonthIncome = curMonthTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
      currentMonthExpense = curMonthTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
      currentMonthOrdersCount = curMonthOrdersList.size,
      monthIncome = mIncome,
      monthExpense = mExpense,
      monthNetProfit = mIncome - mExpense,
      monthTotalSales = mSales,
      monthDeliveryProfit = mDelProfit,
      monthSalesProfit = mSalesProfit,
      monthOtherExpense = mFixedExpTotal,
      monthRealProfit = (mSalesProfit + mDelProfit) - mFixedExpTotal,
      avgDailyIncome = mIncome / daysInMonthDivisor,
      activeDaysCount = dailyRows.size,
      monthGroceryIncome = mGrocery,
      monthStationeryIncome = mStationery,
      monthDeliveryCharge = mDelCharge,
      monthDeliveryCost = mDelCost,
      totalOrdersCount = orders.count { it.status != OrderStatus.CANCELLED },
      last7Days = last7Days,
      dailyRows = dailyRows,
      monthlyRows = monthlyRows,
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReportsUiState())

  val deliveryState: StateFlow<DeliveryUiState> = combine(
    allOrders,
    _orderStatusFilter,
    _orderSearch,
  ) { orders, status, query ->
    val q = query.trim().lowercase()
    val filtered = orders.filter { o ->
      val statusOk = status == "ALL" || o.status == status
      val queryOk = q.isBlank() ||
        o.customerName.lowercase().contains(q) ||
        o.area.lowercase().contains(q) ||
        o.locationCode.lowercase().contains(q) ||
        o.orderCode.lowercase().contains(q) ||
        o.customerPhone.contains(q) ||
        o.itemsSummary.lowercase().contains(q)
      statusOk && queryOk
    }
    val todayStart = startOfDayMillis(0)
    val monthStart = startOfMonthMillis()
    val active = orders.filter { it.status != OrderStatus.CANCELLED }
    val chargeSum = active.sumOf { it.deliveryCharge }
    val costSum = active.sumOf { it.deliveryCost }
    DeliveryUiState(
      statusFilter = status,
      searchQuery = query,
      todayOrders = orders.count { it.timestamp >= todayStart && it.status != OrderStatus.CANCELLED },
      monthOrders = orders.count { it.timestamp >= monthStart && it.status != OrderStatus.CANCELLED },
      totalOrders = orders.size,
      pendingOrders = orders.count {
        it.status == OrderStatus.PENDING || it.status == OrderStatus.PACKING || it.status == OrderStatus.OUT_FOR_DELIVERY
      },
      completedOrders = orders.count { it.status == OrderStatus.DELIVERED },
      totalDeliveryCharge = chargeSum,
      totalDeliveryCost = costSum,
      netDeliveryProfit = chargeSum - costSum,
      filteredOrders = filtered,
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DeliveryUiState())

  val filteredCustomers: StateFlow<List<CustomerDue>> = combine(
    allCustomers,
    _dueSearch,
  ) { list, query ->
    val q = query.trim().lowercase()
    if (q.isBlank()) list
    else list.filter {
      it.name.lowercase().contains(q) || it.area.lowercase().contains(q) || it.phone.contains(q)
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  init {
    viewModelScope.launch {
      repository.ensureSeededDefaults()
      _hasInternalBackup.value = repository.hasInternalSnapshot()
    }
  }

  fun setDateRange(range: DateRangeFilter) {
    _dateRange.value = range
  }

  fun setLedgerFilter(filter: LedgerFilter) {
    _ledgerFilter.value = filter
  }

  fun setOrderStatusFilter(status: String) {
    _orderStatusFilter.value = status
  }

  fun setOrderSearch(query: String) {
    _orderSearch.value = query
  }

  fun setDueSearch(query: String) {
    _dueSearch.value = query
  }

  fun selectPrevReportMonth() {
    _monthOffset.value = _monthOffset.value - 1
  }

  fun selectNextReportMonth() {
    if (_monthOffset.value < 0) _monthOffset.value = _monthOffset.value + 1
  }

  fun setSelectedReportDay(millis: Long) {
    _selectedReportDayMillis.value = millis
  }

  fun saveDailyOtherExpense(dayKey: String, amount: Double) {
    if (dayKey.isBlank()) return
    viewModelScope.launch {
      repository.saveDailyOtherExpense(DailyOtherExpense(dayKey = dayKey, otherExpense = amount.coerceAtLeast(0.0)))
    }
  }

  fun saveMonthlyExpense(item: MonthlyExpense) {
    if (item.yearMonth.isBlank()) return
    viewModelScope.launch {
      repository.saveMonthlyExpense(item)
    }
  }

  fun saveTransaction(tx: DailyTransaction) {
    viewModelScope.launch {
      repository.saveTransaction(tx)
      _events.emit(UiEvent.Message("হিসাব সংরক্ষণ করা হয়েছে"))
    }
  }

  fun deleteTransaction(tx: DailyTransaction) {
    viewModelScope.launch {
      repository.deleteTransaction(tx)
      _events.emit(UiEvent.Message("এন্ট্রি মুছে ফেলা হয়েছে"))
    }
  }

  fun saveDeliveryOrder(order: DeliveryOrder, autoSyncIfDelivered: Boolean) {
    viewModelScope.launch {
      val id = repository.saveDeliveryOrder(order)
      if (autoSyncIfDelivered && order.status == OrderStatus.DELIVERED && !order.syncedToLedger) {
        val code = if (order.orderCode.isBlank()) "BB-${1000 + id}" else order.orderCode
        repository.syncOrderToLedger(
          order.copy(id = id, orderCode = code, deliveredAt = order.deliveredAt ?: System.currentTimeMillis())
        )
        _events.emit(UiEvent.Message("অর্ডার সেভ হয়েছে ও দৈনিক হিসাবে যুক্ত হয়েছে"))
      } else {
        _events.emit(UiEvent.Message("ডেলিভারি অর্ডার সংরক্ষণ করা হয়েছে"))
      }
    }
  }

  fun updateOrderStatus(order: DeliveryOrder, newStatus: String) {
    viewModelScope.launch {
      val deliveredTime = if (newStatus == OrderStatus.DELIVERED) System.currentTimeMillis() else order.deliveredAt
      val updated = order.copy(status = newStatus, deliveredAt = deliveredTime)
      repository.saveDeliveryOrder(updated)
      _events.emit(UiEvent.Message("স্ট্যাটাস: ${OrderStatus.labelBn(newStatus)}"))
    }
  }

  fun syncOrderToLedger(order: DeliveryOrder) {
    viewModelScope.launch {
      if (order.syncedToLedger) {
        _events.emit(UiEvent.Message("এই অর্ডার আগেই হিসাবে যুক্ত আছে"))
        return@launch
      }
      repository.syncOrderToLedger(order)
      _events.emit(UiEvent.Message("পণ্য ও ডেলিভারি চার্জ দৈনিক হিসাবে যুক্ত হয়েছে"))
    }
  }

  fun deleteDeliveryOrder(order: DeliveryOrder) {
    viewModelScope.launch {
      repository.deleteDeliveryOrder(order)
      _events.emit(UiEvent.Message("অর্ডার মুছে ফেলা হয়েছে"))
    }
  }

  fun saveCustomerDue(customer: CustomerDue, initialNote: String = "প্রাথমিক বাকি") {
    viewModelScope.launch {
      repository.saveCustomerDue(customer, initialNote)
      _events.emit(UiEvent.Message("গ্রাহকের তথ্য সংরক্ষিত হয়েছে"))
    }
  }

  fun recordDueMovement(
    customer: CustomerDue,
    type: String,
    amount: Double,
    note: String,
    postToDailyLedger: Boolean,
  ) {
    viewModelScope.launch {
      repository.recordDueMovement(customer, type, amount, note, postToDailyLedger)
      val msg = if (type == DuePaymentType.COLLECT) {
        if (postToDailyLedger) "বাকি আদায় হয়েছে ও দৈনিক আয়ে যুক্ত হয়েছে" else "বাকি আদায় সংরক্ষিত হয়েছে"
      } else {
        "নতুন বাকি যোগ করা হয়েছে"
      }
      _events.emit(UiEvent.Message(msg))
    }
  }

  fun deleteCustomerDue(customer: CustomerDue) {
    viewModelScope.launch {
      repository.deleteCustomerDue(customer)
      _events.emit(UiEvent.Message("গ্রাহক মুছে ফেলা হয়েছে"))
    }
  }

  fun saveAreaRate(rate: DeliveryAreaRate) {
    viewModelScope.launch {
      repository.saveAreaRate(rate)
      _events.emit(UiEvent.Message("এলাকা ও ডেলিভারি চার্জ সেভ হয়েছে"))
    }
  }

  fun deleteAreaRate(rate: DeliveryAreaRate) {
    viewModelScope.launch {
      repository.deleteAreaRate(rate)
      _events.emit(UiEvent.Message("এলাকা মুছে ফেলা হয়েছে"))
    }
  }

  fun saveShopProfile(profile: ShopProfile) {
    viewModelScope.launch {
      repository.saveShopProfile(profile)
      _events.emit(UiEvent.Message("প্রতিষ্ঠানের তথ্য আপডেট হয়েছে"))
    }
  }

  fun suggestBackupFileName(): String = repository.suggestBackupFileName()

  fun exportBackupToUri(uri: Uri) {
    viewModelScope.launch {
      _isBusy.value = true
      repository.exportBackupToUri(uri)
        .onSuccess { fileName ->
          _hasInternalBackup.value = true
          _events.emit(UiEvent.Message("ব্যাকআপ সংরক্ষিত হয়েছে: $fileName"))
        }
        .onFailure { e ->
          _events.emit(UiEvent.Message("ব্যাকআপ ব্যর্থ হয়েছে: ${e.message ?: "অজানা ত্রুটি"}"))
        }
      _isBusy.value = false
    }
  }

  fun quickOneClickBackup() {
    viewModelScope.launch {
      _isBusy.value = true
      repository.quickInternalBackup()
        .onSuccess { name ->
          _hasInternalBackup.value = true
          _events.emit(UiEvent.Message("১-ক্লিক ব্যাকআপ সম্পন্ন হয়েছে ($name)"))
        }
        .onFailure { e ->
          _events.emit(UiEvent.Message("ব্যাকআপ ব্যর্থ হয়েছে: ${e.message ?: "অজানা ত্রুটি"}"))
        }
      _isBusy.value = false
    }
  }

  fun shareBackupFile() {
    viewModelScope.launch {
      _isBusy.value = true
      repository.shareBackupIntent()
        .onSuccess { intent ->
          _hasInternalBackup.value = true
          _events.emit(UiEvent.LaunchShare(intent))
        }
        .onFailure { e ->
          _events.emit(UiEvent.Message("শেয়ার ব্যাকআপ ব্যর্থ হয়েছে: ${e.message ?: "অজানা ত্রুটি"}"))
        }
      _isBusy.value = false
    }
  }

  fun prepareRestoreFromUri(uri: Uri) {
    viewModelScope.launch {
      _isBusy.value = true
      repository.parseBackupUri(uri)
        .onSuccess { preview -> _restorePreview.value = preview }
        .onFailure { e ->
          _events.emit(UiEvent.Message("ফাইল পড়া যায়নি: ${e.message ?: "ভুল ফাইল"}"))
        }
      _isBusy.value = false
    }
  }

  fun prepareRestoreFromQuickSnapshot() {
    viewModelScope.launch {
      _isBusy.value = true
      repository.parseInternalSnapshot()
        .onSuccess { preview -> _restorePreview.value = preview }
        .onFailure { e ->
          _events.emit(UiEvent.Message(e.message ?: "কোনো সংরক্ষিত ব্যাকআপ নেই"))
        }
      _isBusy.value = false
    }
  }

  fun confirmRestore() {
    val preview = _restorePreview.value ?: return
    viewModelScope.launch {
      _isBusy.value = true
      repository.restoreBackup(preview)
        .onSuccess {
          _restorePreview.value = null
          _hasInternalBackup.value = true
          _events.emit(UiEvent.Message("ব্যাকআপ সফলভাবে ফিরিয়ে আনা হয়েছে!"))
        }
        .onFailure { e ->
          _events.emit(UiEvent.Message("রিস্টোর ব্যর্থ হয়েছে: ${e.message ?: "অজানা ত্রুটি"}"))
        }
      _isBusy.value = false
    }
  }

  fun dismissRestorePreview() {
    _restorePreview.value = null
  }

  private fun <T> filterByRange(
    items: List<T>,
    range: DateRangeFilter,
    timestampSelector: (T) -> Long,
  ): List<T> {
    val todayStart = startOfDayMillis(0)
    val yesterdayStart = startOfDayMillis(-1)
    val monthStart = startOfMonthMillis()
    return when (range) {
      DateRangeFilter.TODAY -> items.filter { timestampSelector(it) >= todayStart }
      DateRangeFilter.YESTERDAY -> items.filter {
        val ts = timestampSelector(it)
        ts in yesterdayStart until todayStart
      }
      DateRangeFilter.THIS_MONTH -> items.filter { timestampSelector(it) >= monthStart }
      DateRangeFilter.ALL -> items
    }
  }
}
