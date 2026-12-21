package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BackupPreview(
  val version: Int,
  val exportedAt: Long,
  val shopName: String,
  val transactionCount: Int,
  val orderCount: Int,
  val customerCount: Int,
  val duePaymentCount: Int,
  val areaCount: Int,
  val rawJson: String,
  val sourceLabel: String,
)

class BackupManager(
  private val context: Context,
  private val database: AppDatabase,
) {
  companion object {
    const val BACKUP_SCHEMA_VERSION = 1
    const val INTERNAL_AUTO_BACKUP_NAME = "barir_bazar_latest_backup.json"
  }

  fun suggestBackupFileName(): String {
    val stamp = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.US).format(Date())
    return "barir_bazar_backup_$stamp.json"
  }

  suspend fun buildBackupJson(): String = withContext(Dispatchers.IO) {
    val profile = database.shopProfileDao().getProfileOnce() ?: ShopProfile()
    val transactions = database.transactionDao().getAllOnce()
    val orders = database.deliveryOrderDao().getAllOnce()
    val customers = database.customerDueDao().getAllOnce()
    val duePayments = database.duePaymentDao().getAllOnce()
    val areas = database.deliveryAreaRateDao().getAllOnce()
    val monthlyExpenses = database.monthlyExpenseDao().getAllOnce()
    val dailyOtherExpenses = database.dailyOtherExpenseDao().getAllOnce()

    val root = JSONObject().apply {
      put("app", "BarirBazarHisab")
      put("version", BACKUP_SCHEMA_VERSION)
      put("exportedAt", System.currentTimeMillis())

      put("shopProfile", JSONObject().apply {
        put("shopName", profile.shopName)
        put("proprietorName", profile.proprietorName)
        put("address", profile.address)
        put("primaryPhone", profile.primaryPhone)
        put("altPhone", profile.altPhone)
        put("facebookPage", profile.facebookPage)
      })

      put("transactions", JSONArray().apply {
        transactions.forEach { t ->
          put(JSONObject().apply {
            put("id", t.id)
            put("type", t.type)
            put("category", t.category)
            put("shopUnit", t.shopUnit)
            put("title", t.title)
            put("amount", t.amount)
            put("customerName", t.customerName)
            put("customerPhone", t.customerPhone)
            put("paymentMethod", t.paymentMethod)
            put("note", t.note)
            put("timestamp", t.timestamp)
          })
        }
      })

      put("deliveryOrders", JSONArray().apply {
        orders.forEach { o ->
          put(JSONObject().apply {
            put("id", o.id)
            put("orderCode", o.orderCode)
            put("customerName", o.customerName)
            put("customerPhone", o.customerPhone)
            put("area", o.area)
            put("locationCode", o.locationCode)
            put("addressDetail", o.addressDetail)
            put("shopUnit", o.shopUnit)
            put("itemsSummary", o.itemsSummary)
            put("weightKg", o.weightKg)
            put("purchaseAmount", o.purchaseAmount)
            put("productAmount", o.productAmount)
            put("deliveryCharge", o.deliveryCharge)
            put("deliveryCost", o.deliveryCost)
            put("paidAmount", o.paidAmount)
            put("status", o.status)
            put("deliveryPerson", o.deliveryPerson)
            put("orderSource", o.orderSource)
            put("note", o.note)
            put("timestamp", o.timestamp)
            if (o.deliveredAt != null) put("deliveredAt", o.deliveredAt) else put("deliveredAt", JSONObject.NULL)
            put("syncedToLedger", o.syncedToLedger)
          })
        }
      })

      put("customerDues", JSONArray().apply {
        customers.forEach { c ->
          put(JSONObject().apply {
            put("id", c.id)
            put("name", c.name)
            put("phone", c.phone)
            put("area", c.area)
            put("totalDue", c.totalDue)
            put("note", c.note)
            put("updatedAt", c.updatedAt)
          })
        }
      })

      put("duePayments", JSONArray().apply {
        duePayments.forEach { p ->
          put(JSONObject().apply {
            put("id", p.id)
            put("customerId", p.customerId)
            put("type", p.type)
            put("amount", p.amount)
            put("note", p.note)
            put("timestamp", p.timestamp)
          })
        }
      })

      put("deliveryAreaRates", JSONArray().apply {
        areas.forEach { a ->
          put(JSONObject().apply {
            put("id", a.id)
            put("areaName", a.areaName)
            put("defaultCharge", a.defaultCharge)
            put("extraPerKgCharge", a.extraPerKgCharge)
            put("defaultRiderCost", a.defaultRiderCost)
            put("isActive", a.isActive)
          })
        }
      })

      put("monthlyExpenses", JSONArray().apply {
        monthlyExpenses.forEach { m ->
          put(JSONObject().apply {
            put("yearMonth", m.yearMonth)
            put("shopRent", m.shopRent)
            put("utilityAndMobileBill", m.utilityAndMobileBill)
            put("deliverySalary", m.deliverySalary)
            put("otherExpense", m.otherExpense)
          })
        }
      })

      put("dailyOtherExpenses", JSONArray().apply {
        dailyOtherExpenses.forEach { d ->
          put(JSONObject().apply {
            put("dayKey", d.dayKey)
            put("otherExpense", d.otherExpense)
          })
        }
      })
    }
    root.toString(2)
  }

  private fun getInternalBackupFile(): File {
    val dir = File(context.filesDir, "backups")
    if (!dir.exists()) dir.mkdirs()
    return File(dir, INTERNAL_AUTO_BACKUP_NAME)
  }

  suspend fun saveInternalSnapshot(json: String): File = withContext(Dispatchers.IO) {
    val file = getInternalBackupFile()
    file.writeText(json, Charsets.UTF_8)
    file
  }

  fun hasInternalSnapshot(): Boolean = getInternalBackupFile().exists()

  suspend fun writeBackupToUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
      val json = buildBackupJson()
      saveInternalSnapshot(json)
      context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
        out.write(json.toByteArray(Charsets.UTF_8))
        out.flush()
      } ?: error("ফাইলটিতে লেখা সম্ভব হয়নি।")

      runCatching {
        context.contentResolver.takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
        )
      }

      val fileName = queryDisplayName(uri) ?: suggestBackupFileName()
      val current = database.shopProfileDao().getProfileOnce() ?: ShopProfile()
      database.shopProfileDao().upsert(
        current.copy(
          lastBackupAt = System.currentTimeMillis(),
          lastBackupFileName = fileName,
          lastBackupUri = uri.toString(),
          backupCount = current.backupCount + 1,
        )
      )
      fileName
    }
  }

  suspend fun saveQuickInternalBackup(): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
      val json = buildBackupJson()
      val file = saveInternalSnapshot(json)
      val current = database.shopProfileDao().getProfileOnce() ?: ShopProfile()
      val now = System.currentTimeMillis()
      val savedLabel = if (current.lastBackupUri.isNotBlank()) {
        val uri = Uri.parse(current.lastBackupUri)
        val written = runCatching {
          context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
            out.write(json.toByteArray(Charsets.UTF_8))
            out.flush()
          } != null
        }.getOrDefault(false)
        if (written) current.lastBackupFileName.ifBlank { suggestBackupFileName() } else file.name
      } else {
        file.name
      }
      database.shopProfileDao().upsert(
        current.copy(
          lastBackupAt = now,
          lastBackupFileName = savedLabel,
          backupCount = current.backupCount + 1,
        )
      )
      savedLabel
    }
  }

  suspend fun createShareBackupIntent(): Result<Intent> = withContext(Dispatchers.IO) {
    runCatching {
      val json = buildBackupJson()
      saveInternalSnapshot(json)
      val shareDir = File(context.cacheDir, "backups")
      if (!shareDir.exists()) shareDir.mkdirs()
      val fileName = suggestBackupFileName()
      val shareFile = File(shareDir, fileName)
      shareFile.writeText(json, Charsets.UTF_8)

      val current = database.shopProfileDao().getProfileOnce() ?: ShopProfile()
      database.shopProfileDao().upsert(
        current.copy(
          lastBackupAt = System.currentTimeMillis(),
          lastBackupFileName = fileName,
          backupCount = current.backupCount + 1,
        )
      )

      val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        shareFile,
      )
      Intent(Intent.ACTION_SEND).apply {
        type = "application/json"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "বাড়ির বাজার হিসাব ব্যাকআপ - $fileName")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    }
  }

  suspend fun parseBackupFromUri(uri: Uri): Result<BackupPreview> = withContext(Dispatchers.IO) {
    runCatching {
      val json = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
        it.readText()
      } ?: error("ব্যাকআপ ফাইলটি পড়া যায়নি।")
      val name = queryDisplayName(uri) ?: "নির্বাচিত ব্যাকআপ ফাইল"
      parsePreview(json, name)
    }
  }

  suspend fun parseInternalSnapshot(): Result<BackupPreview> = withContext(Dispatchers.IO) {
    runCatching {
      val file = getInternalBackupFile()
      if (!file.exists()) error("কোনো সংরক্ষিত লোকাল ব্যাকআপ পাওয়া যায়নি।")
      val json = file.readText(Charsets.UTF_8)
      parsePreview(json, file.name)
    }
  }

  private fun parsePreview(rawJson: String, sourceLabel: String): BackupPreview {
    val root = JSONObject(rawJson)
    val appTag = root.optString("app", "")
    if (appTag != "BarirBazarHisab" && !root.has("transactions")) {
      error("এটি বাড়ির বাজার হিসাব অ্যাপের সঠিক ব্যাকআপ ফাইল নয়।")
    }
    val profileObj = root.optJSONObject("shopProfile")
    return BackupPreview(
      version = root.optInt("version", 1),
      exportedAt = root.optLong("exportedAt", System.currentTimeMillis()),
      shopName = profileObj?.optString("shopName", ShopProfile.DEFAULT_SHOP_NAME)
        ?: ShopProfile.DEFAULT_SHOP_NAME,
      transactionCount = root.optJSONArray("transactions")?.length() ?: 0,
      orderCount = root.optJSONArray("deliveryOrders")?.length() ?: 0,
      customerCount = root.optJSONArray("customerDues")?.length() ?: 0,
      duePaymentCount = root.optJSONArray("duePayments")?.length() ?: 0,
      areaCount = root.optJSONArray("deliveryAreaRates")?.length() ?: 0,
      rawJson = rawJson,
      sourceLabel = sourceLabel,
    )
  }

  suspend fun restoreFromPreview(preview: BackupPreview): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      val root = JSONObject(preview.rawJson)
      val profileObj = root.optJSONObject("shopProfile")
      val existingProfile = database.shopProfileDao().getProfileOnce() ?: ShopProfile()

      val transactions = buildList {
        val arr = root.optJSONArray("transactions") ?: JSONArray()
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          add(
            DailyTransaction(
              id = o.optLong("id", 0),
              type = o.optString("type", TransactionType.INCOME),
              category = o.optString("category", TransactionCategory.GROCERY_SALE),
              shopUnit = o.optString("shopUnit", ShopUnit.BARIR_BAZAR),
              title = o.optString("title", ""),
              amount = o.optDouble("amount", 0.0),
              customerName = o.optString("customerName", ""),
              customerPhone = o.optString("customerPhone", ""),
              paymentMethod = o.optString("paymentMethod", PaymentMethod.CASH),
              note = o.optString("note", ""),
              timestamp = o.optLong("timestamp", System.currentTimeMillis()),
            )
          )
        }
      }

      val orders = buildList {
        val arr = root.optJSONArray("deliveryOrders") ?: JSONArray()
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          add(
            DeliveryOrder(
              id = o.optLong("id", 0),
              orderCode = o.optString("orderCode", "BB-${i + 1}"),
              customerName = o.optString("customerName", ""),
              customerPhone = o.optString("customerPhone", ""),
              area = o.optString("area", ""),
              locationCode = o.optString("locationCode", ""),
              addressDetail = o.optString("addressDetail", ""),
              shopUnit = o.optString("shopUnit", ShopUnit.BARIR_BAZAR),
              itemsSummary = o.optString("itemsSummary", ""),
              weightKg = o.optDouble("weightKg", 5.0),
              purchaseAmount = o.optDouble("purchaseAmount", 0.0),
              productAmount = o.optDouble("productAmount", 0.0),
              deliveryCharge = o.optDouble("deliveryCharge", 0.0),
              deliveryCost = o.optDouble("deliveryCost", 0.0),
              paidAmount = o.optDouble("paidAmount", 0.0),
              status = o.optString("status", OrderStatus.PENDING),
              deliveryPerson = o.optString("deliveryPerson", ""),
              orderSource = o.optString("orderSource", OrderSource.WHATSAPP),
              note = o.optString("note", ""),
              timestamp = o.optLong("timestamp", System.currentTimeMillis()),
              deliveredAt = if (o.isNull("deliveredAt")) null else o.optLong("deliveredAt"),
              syncedToLedger = o.optBoolean("syncedToLedger", false),
            )
          )
        }
      }

      val customers = buildList {
        val arr = root.optJSONArray("customerDues") ?: JSONArray()
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          add(
            CustomerDue(
              id = o.optLong("id", 0),
              name = o.optString("name", ""),
              phone = o.optString("phone", ""),
              area = o.optString("area", ""),
              totalDue = o.optDouble("totalDue", 0.0),
              note = o.optString("note", ""),
              updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
            )
          )
        }
      }

      val payments = buildList {
        val arr = root.optJSONArray("duePayments") ?: JSONArray()
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          add(
            DuePayment(
              id = o.optLong("id", 0),
              customerId = o.optLong("customerId", 0),
              type = o.optString("type", DuePaymentType.ADD_DUE),
              amount = o.optDouble("amount", 0.0),
              note = o.optString("note", ""),
              timestamp = o.optLong("timestamp", System.currentTimeMillis()),
            )
          )
        }
      }

      val areas = buildList {
        val arr = root.optJSONArray("deliveryAreaRates") ?: JSONArray()
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          add(
            DeliveryAreaRate(
              id = o.optLong("id", 0),
              areaName = o.optString("areaName", ""),
              defaultCharge = o.optDouble("defaultCharge", 30.0),
              extraPerKgCharge = o.optDouble("extraPerKgCharge", 6.0),
              defaultRiderCost = o.optDouble("defaultRiderCost", 15.0),
              isActive = o.optBoolean("isActive", true),
            )
          )
        }
      }

      val monthlyExpensesList = buildList {
        val arr = root.optJSONArray("monthlyExpenses") ?: JSONArray()
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          val ym = o.optString("yearMonth", "")
          if (ym.isNotBlank()) {
            add(
              MonthlyExpense(
                yearMonth = ym,
                shopRent = o.optDouble("shopRent", 0.0),
                utilityAndMobileBill = o.optDouble("utilityAndMobileBill", 0.0),
                deliverySalary = o.optDouble("deliverySalary", 0.0),
                otherExpense = o.optDouble("otherExpense", 0.0),
              )
            )
          }
        }
      }

      val dailyOtherList = buildList {
        val arr = root.optJSONArray("dailyOtherExpenses") ?: JSONArray()
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          val dk = o.optString("dayKey", "")
          if (dk.isNotBlank()) {
            add(
              DailyOtherExpense(
                dayKey = dk,
                otherExpense = o.optDouble("otherExpense", 0.0),
              )
            )
          }
        }
      }

      database.withTransaction {
        database.transactionDao().deleteAll()
        database.deliveryOrderDao().deleteAll()
        database.customerDueDao().deleteAll()
        database.duePaymentDao().deleteAll()
        database.deliveryAreaRateDao().deleteAll()
        database.monthlyExpenseDao().deleteAll()
        database.dailyOtherExpenseDao().deleteAll()

        if (transactions.isNotEmpty()) database.transactionDao().insertAll(transactions)
        if (orders.isNotEmpty()) database.deliveryOrderDao().insertAll(orders)
        if (customers.isNotEmpty()) database.customerDueDao().insertAll(customers)
        if (payments.isNotEmpty()) database.duePaymentDao().insertAll(payments)
        if (areas.isNotEmpty()) database.deliveryAreaRateDao().insertAll(areas)
        else database.deliveryAreaRateDao().insertAll(DEFAULT_DELIVERY_AREAS)
        if (monthlyExpensesList.isNotEmpty()) database.monthlyExpenseDao().insertAll(monthlyExpensesList)
        if (dailyOtherList.isNotEmpty()) database.dailyOtherExpenseDao().insertAll(dailyOtherList)

        val restoredProfile = existingProfile.copy(
          shopName = profileObj?.optString("shopName", existingProfile.shopName) ?: existingProfile.shopName,
          proprietorName = profileObj?.optString("proprietorName", existingProfile.proprietorName)
            ?: existingProfile.proprietorName,
          address = profileObj?.optString("address", existingProfile.address) ?: existingProfile.address,
          primaryPhone = profileObj?.optString("primaryPhone", existingProfile.primaryPhone)
            ?: existingProfile.primaryPhone,
          altPhone = profileObj?.optString("altPhone", existingProfile.altPhone) ?: existingProfile.altPhone,
          facebookPage = profileObj?.optString("facebookPage", existingProfile.facebookPage)
            ?: existingProfile.facebookPage,
        )
        database.shopProfileDao().upsert(restoredProfile)
      }
      saveInternalSnapshot(preview.rawJson)
      Unit
    }
  }

  private fun queryDisplayName(uri: Uri): String? {
    return runCatching {
      context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
      }
    }.getOrNull()
  }
}
