package com.example.data

import android.content.Intent
import android.net.Uri
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

class BusinessRepository(
  private val database: AppDatabase,
  val backupManager: BackupManager,
) {
  private val txDao = database.transactionDao()
  private val orderDao = database.deliveryOrderDao()
  private val dueDao = database.customerDueDao()
  private val paymentDao = database.duePaymentDao()
  private val areaDao = database.deliveryAreaRateDao()
  private val profileDao = database.shopProfileDao()
  private val monthlyExpenseDao = database.monthlyExpenseDao()
  private val dailyOtherExpenseDao = database.dailyOtherExpenseDao()

  val transactions: Flow<List<DailyTransaction>> = txDao.observeAll()
  val deliveryOrders: Flow<List<DeliveryOrder>> = orderDao.observeAll()
  val customerDues: Flow<List<CustomerDue>> = dueDao.observeAll()
  val duePayments: Flow<List<DuePayment>> = paymentDao.observeAll()
  val areaRates: Flow<List<DeliveryAreaRate>> = areaDao.observeAll()
  val shopProfile: Flow<ShopProfile?> = profileDao.observeProfile()
  val monthlyExpenses: Flow<List<MonthlyExpense>> = monthlyExpenseDao.observeAll()
  val dailyOtherExpenses: Flow<List<DailyOtherExpense>> = dailyOtherExpenseDao.observeAll()

  suspend fun ensureSeededDefaults() {
    if (profileDao.getProfileOnce() == null) {
      profileDao.upsert(ShopProfile())
    }
    if (areaDao.count() == 0) {
      areaDao.insertAll(DEFAULT_DELIVERY_AREAS)
    }
  }

  suspend fun resetAreasToOfficialRates() {
    database.withTransaction {
      areaDao.deleteAll()
      areaDao.insertAll(DEFAULT_DELIVERY_AREAS)
    }
  }

  suspend fun saveTransaction(tx: DailyTransaction) {
    if (tx.id == 0L) txDao.insert(tx) else txDao.update(tx)
  }

  suspend fun deleteTransaction(tx: DailyTransaction) = txDao.delete(tx)

  suspend fun saveDeliveryOrder(order: DeliveryOrder): Long {
    return if (order.id == 0L) {
      val nextNum = orderDao.count() + 1001
      val coded = if (order.orderCode.isBlank()) "BB-$nextNum" else order.orderCode
      orderDao.insert(order.copy(orderCode = coded))
    } else {
      orderDao.update(order)
      order.id
    }
  }

  suspend fun deleteDeliveryOrder(order: DeliveryOrder) = orderDao.delete(order)

  suspend fun syncOrderToLedger(order: DeliveryOrder) {
    if (order.syncedToLedger) return
    database.withTransaction {
      val now = order.deliveredAt ?: System.currentTimeMillis()
      val unit = if (order.shopUnit == ShopUnit.HASAN_STATIONERY) {
        ShopUnit.HASAN_STATIONERY
      } else {
        ShopUnit.BARIR_BAZAR
      }
      val productCategory = if (order.shopUnit == ShopUnit.HASAN_STATIONERY) {
        TransactionCategory.STATIONERY_SALE
      } else {
        TransactionCategory.GROCERY_SALE
      }
      if (order.productAmount > 0.0) {
        txDao.insert(
          DailyTransaction(
            type = TransactionType.INCOME,
            category = productCategory,
            shopUnit = unit,
            title = "অর্ডার ${order.orderCode}: ${order.customerName}",
            amount = order.productAmount,
            customerName = order.customerName,
            customerPhone = order.customerPhone,
            paymentMethod = if (order.dueAmount > 0.0) PaymentMethod.DUE else PaymentMethod.CASH,
            note = buildString {
              append(order.area)
              if (order.locationCode.isNotBlank()) append(" (${order.locationCode})")
              if (order.itemsSummary.isNotBlank()) append(" — ${order.itemsSummary}")
            },
            timestamp = now,
          )
        )
      }
      if (order.purchaseAmount > 0.0) {
        txDao.insert(
          DailyTransaction(
            type = TransactionType.EXPENSE,
            category = TransactionCategory.PURCHASE,
            shopUnit = unit,
            title = "ক্রয় মূল্য (${order.orderCode}): ${order.customerName}",
            amount = order.purchaseAmount,
            customerName = order.customerName,
            paymentMethod = PaymentMethod.CASH,
            note = order.area,
            timestamp = now,
          )
        )
      }
      if (order.deliveryCharge > 0.0) {
        txDao.insert(
          DailyTransaction(
            type = TransactionType.INCOME,
            category = TransactionCategory.DELIVERY_FEE,
            shopUnit = ShopUnit.BARIR_BAZAR,
            title = "ডেলিভারি চার্জ (${order.area})",
            amount = order.deliveryCharge,
            customerName = order.customerName,
            customerPhone = order.customerPhone,
            paymentMethod = PaymentMethod.CASH,
            note = "অর্ডার ${order.orderCode}",
            timestamp = now,
          )
        )
      }
      if (order.deliveryCost > 0.0) {
        txDao.insert(
          DailyTransaction(
            type = TransactionType.EXPENSE,
            category = TransactionCategory.DELIVERY_COST,
            shopUnit = ShopUnit.BARIR_BAZAR,
            title = "ডেলিভারি খরচ (${order.area})",
            amount = order.deliveryCost,
            customerName = order.deliveryPerson,
            paymentMethod = PaymentMethod.CASH,
            note = "অর্ডার ${order.orderCode}",
            timestamp = now,
          )
        )
      }
      orderDao.update(order.copy(syncedToLedger = true))
    }
  }

  suspend fun saveCustomerDue(customer: CustomerDue, initialDueNote: String = "প্রাথমিক বাকি"): Long {
    return database.withTransaction {
      if (customer.id == 0L) {
        val id = dueDao.insert(customer.copy(updatedAt = System.currentTimeMillis()))
        if (customer.totalDue > 0.0) {
          paymentDao.insert(
            DuePayment(
              customerId = id,
              type = DuePaymentType.ADD_DUE,
              amount = customer.totalDue,
              note = initialDueNote,
            )
          )
        }
        id
      } else {
        dueDao.update(customer.copy(updatedAt = System.currentTimeMillis()))
        customer.id
      }
    }
  }

  suspend fun recordDueMovement(
    customer: CustomerDue,
    type: String,
    amount: Double,
    note: String,
    postToDailyLedger: Boolean,
  ) {
    if (amount <= 0.0) return
    database.withTransaction {
      val updatedDue = if (type == DuePaymentType.ADD_DUE) {
        customer.totalDue + amount
      } else {
        (customer.totalDue - amount).coerceAtLeast(0.0)
      }
      val now = System.currentTimeMillis()
      dueDao.update(customer.copy(totalDue = updatedDue, updatedAt = now))
      paymentDao.insert(
        DuePayment(
          customerId = customer.id,
          type = type,
          amount = amount,
          note = note,
          timestamp = now,
        )
      )
      if (postToDailyLedger && type == DuePaymentType.COLLECT) {
        txDao.insert(
          DailyTransaction(
            type = TransactionType.INCOME,
            category = TransactionCategory.DUE_COLLECTION,
            shopUnit = ShopUnit.BARIR_BAZAR,
            title = "বাকি আদায়: ${customer.name}",
            amount = amount,
            customerName = customer.name,
            customerPhone = customer.phone,
            paymentMethod = PaymentMethod.CASH,
            note = note.ifBlank { customer.area },
            timestamp = now,
          )
        )
      }
    }
  }

  suspend fun deleteCustomerDue(customer: CustomerDue) {
    database.withTransaction {
      paymentDao.deleteForCustomer(customer.id)
      dueDao.delete(customer)
    }
  }

  suspend fun saveAreaRate(rate: DeliveryAreaRate) {
    if (rate.id == 0L) areaDao.insert(rate) else areaDao.update(rate)
  }

  suspend fun deleteAreaRate(rate: DeliveryAreaRate) = areaDao.delete(rate)

  suspend fun saveShopProfile(profile: ShopProfile) = profileDao.upsert(profile)

  suspend fun saveMonthlyExpense(item: MonthlyExpense) = monthlyExpenseDao.upsert(item)
  suspend fun saveDailyOtherExpense(item: DailyOtherExpense) = dailyOtherExpenseDao.upsert(item)

  suspend fun exportBackupToUri(uri: Uri): Result<String> = backupManager.writeBackupToUri(uri)
  suspend fun quickInternalBackup(): Result<String> = backupManager.saveQuickInternalBackup()
  suspend fun shareBackupIntent(): Result<Intent> = backupManager.createShareBackupIntent()
  suspend fun parseBackupUri(uri: Uri): Result<BackupPreview> = backupManager.parseBackupFromUri(uri)
  suspend fun parseInternalSnapshot(): Result<BackupPreview> = backupManager.parseInternalSnapshot()
  suspend fun restoreBackup(preview: BackupPreview): Result<Unit> = backupManager.restoreFromPreview(preview)
  fun suggestBackupFileName(): String = backupManager.suggestBackupFileName()
  fun hasInternalSnapshot(): Boolean = backupManager.hasInternalSnapshot()
}
