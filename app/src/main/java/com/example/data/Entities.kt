package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object TransactionType {
  const val INCOME = "INCOME"
  const val EXPENSE = "EXPENSE"
}

object TransactionCategory {
  const val GROCERY_SALE = "GROCERY_SALE"
  const val STATIONERY_SALE = "STATIONERY_SALE"
  const val DELIVERY_FEE = "DELIVERY_FEE"
  const val DUE_COLLECTION = "DUE_COLLECTION"
  const val OTHER_INCOME = "OTHER_INCOME"
  const val PURCHASE = "PURCHASE"
  const val DELIVERY_COST = "DELIVERY_COST"
  const val SHOP_EXPENSE = "SHOP_EXPENSE"
  const val OTHER_EXPENSE = "OTHER_EXPENSE"

  fun labelBn(code: String): String = when (code) {
    GROCERY_SALE -> "বাজার বিক্রি"
    STATIONERY_SALE -> "স্টেশনারী বিক্রি"
    DELIVERY_FEE -> "ডেলিভারি চার্জ আয়"
    DUE_COLLECTION -> "বাকি আদায়"
    OTHER_INCOME -> "অন্যান্য আয়"
    PURCHASE -> "পণ্য ক্রয়"
    DELIVERY_COST -> "ডেলিভারি খরচ"
    SHOP_EXPENSE -> "দোকান খরচ"
    OTHER_EXPENSE -> "অন্যান্য খরচ"
    else -> code
  }

  val incomeCategories = listOf(GROCERY_SALE, STATIONERY_SALE, DELIVERY_FEE, DUE_COLLECTION, OTHER_INCOME)
  val expenseCategories = listOf(PURCHASE, DELIVERY_COST, SHOP_EXPENSE, OTHER_EXPENSE)
}

object ShopUnit {
  const val BARIR_BAZAR = "BARIR_BAZAR"
  const val HASAN_STATIONERY = "HASAN_STATIONERY"
  const val BOTH = "BOTH"

  fun labelBn(code: String): String = when (code) {
    BARIR_BAZAR -> "বাড়ির বাজার"
    HASAN_STATIONERY -> "হাসান স্টেশনারী"
    BOTH -> "বাজার ও স্টেশনারী"
    else -> code
  }
}

object PaymentMethod {
  const val CASH = "CASH"
  const val BKASH = "BKASH"
  const val NAGAD = "NAGAD"
  const val DUE = "DUE"

  fun labelBn(code: String): String = when (code) {
    CASH -> "নগদ"
    BKASH -> "বিকাশ"
    NAGAD -> "নগদ/Nagad"
    DUE -> "বাকি"
    else -> code
  }

  val all = listOf(CASH, BKASH, NAGAD, DUE)
}

object OrderStatus {
  const val PENDING = "PENDING"
  const val PACKING = "PACKING"
  const val OUT_FOR_DELIVERY = "OUT_FOR_DELIVERY"
  const val DELIVERED = "DELIVERED"
  const val CANCELLED = "CANCELLED"

  fun labelBn(code: String): String = when (code) {
    PENDING -> "পেন্ডিং"
    PACKING -> "প্যাকিং চলছে"
    OUT_FOR_DELIVERY -> "পথে আছে"
    DELIVERED -> "ডেলিভারি সম্পন্ন"
    CANCELLED -> "বাতিল"
    else -> code
  }

  fun next(code: String): String = when (code) {
    PENDING -> PACKING
    PACKING -> OUT_FOR_DELIVERY
    OUT_FOR_DELIVERY -> DELIVERED
    DELIVERED -> DELIVERED
    CANCELLED -> PENDING
    else -> PENDING
  }

  val all = listOf(PENDING, PACKING, OUT_FOR_DELIVERY, DELIVERED, CANCELLED)
}

object OrderSource {
  const val PHONE = "PHONE"
  const val WHATSAPP = "WHATSAPP"
  const val IMO = "IMO"
  const val FACEBOOK = "FACEBOOK"
  const val DIRECT = "DIRECT"

  fun labelBn(code: String): String = when (code) {
    PHONE -> "ফোন কল"
    WHATSAPP -> "WhatsApp"
    IMO -> "Imo"
    FACEBOOK -> "Facebook"
    DIRECT -> "সরাসরি"
    else -> code
  }

  val all = listOf(PHONE, WHATSAPP, IMO, FACEBOOK, DIRECT)
}

object DuePaymentType {
  const val ADD_DUE = "ADD_DUE"
  const val COLLECT = "COLLECT"
}

@Entity(tableName = "daily_transactions")
data class DailyTransaction(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val type: String,
  val category: String,
  val shopUnit: String,
  val title: String,
  val amount: Double,
  val customerName: String = "",
  val customerPhone: String = "",
  val paymentMethod: String = PaymentMethod.CASH,
  val note: String = "",
  val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "delivery_orders")
data class DeliveryOrder(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val orderCode: String,
  val customerName: String,
  val customerPhone: String = "",
  val area: String,
  val locationCode: String = "",
  val addressDetail: String = "",
  val shopUnit: String = ShopUnit.BARIR_BAZAR,
  val itemsSummary: String,
  val weightKg: Double = 5.0,
  val purchaseAmount: Double = 0.0,
  val productAmount: Double,
  val deliveryCharge: Double,
  val deliveryCost: Double = 0.0,
  val paidAmount: Double = 0.0,
  val status: String = OrderStatus.PENDING,
  val deliveryPerson: String = "",
  val orderSource: String = OrderSource.WHATSAPP,
  val note: String = "",
  val timestamp: Long = System.currentTimeMillis(),
  val deliveredAt: Long? = null,
  val syncedToLedger: Boolean = false,
) {
  val totalBill: Double get() = productAmount + deliveryCharge
  val dueAmount: Double get() = (totalBill - paidAmount).coerceAtLeast(0.0)
  val netDeliveryProfit: Double get() = deliveryCharge - deliveryCost
  val productProfit: Double get() = productAmount - purchaseAmount
  val totalProfit: Double get() = (if (purchaseAmount > 0.0) productProfit else 0.0) + netDeliveryProfit
}

@Entity(tableName = "customer_dues")
data class CustomerDue(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val phone: String = "",
  val area: String = "",
  val totalDue: Double = 0.0,
  val note: String = "",
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "due_payments")
data class DuePayment(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val customerId: Long,
  val type: String,
  val amount: Double,
  val note: String = "",
  val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "delivery_area_rates")
data class DeliveryAreaRate(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val areaName: String,
  val defaultCharge: Double,
  val extraPerKgCharge: Double = 0.0,
  val defaultRiderCost: Double = 0.0,
  val isActive: Boolean = true,
) {
  /**
   * PDF এর নিয়ম: প্রথম ৫ কেজির নির্ধারিত খরচের পর
   * অতিরিক্ত প্রতি কেজিতে ওই এলাকার প্রতি-কেজি হার যোগ হবে।
   */
  fun calculateCharge(weightKg: Double): Double {
    val safeWeight = weightKg.coerceAtLeast(0.0)
    if (safeWeight <= 5.0) return defaultCharge
    val extraKg = kotlin.math.ceil(safeWeight - 5.0)
    return defaultCharge + (extraKg * extraPerKgCharge)
  }
}

@Entity(tableName = "shop_profile")
data class ShopProfile(
  @PrimaryKey val id: Int = 1,
  val shopName: String = DEFAULT_SHOP_NAME,
  val proprietorName: String = DEFAULT_PROPRIETOR,
  val address: String = DEFAULT_ADDRESS,
  val primaryPhone: String = DEFAULT_PHONE_PRIMARY,
  val altPhone: String = DEFAULT_PHONE_ALT,
  val facebookPage: String = DEFAULT_FACEBOOK,
  val lastBackupAt: Long? = null,
  val lastBackupFileName: String = "",
  val lastBackupUri: String = "",
  val backupCount: Int = 0,
) {
  companion object {
    const val DEFAULT_SHOP_NAME = "বাড়ির বাজার অনলাইন শপ ও হাসান স্টেশনারী এন্ড লাইব্রেরী"
    const val DEFAULT_PROPRIETOR = "মোঃ আলী হাসান"
    const val DEFAULT_ADDRESS = "রান্ধুনীবাড়ী বাজার, বেলকুচি, সিরাজগঞ্জ"
    const val DEFAULT_PHONE_PRIMARY = "01360014214"
    const val DEFAULT_PHONE_ALT = "01849292500"
    const val DEFAULT_FACEBOOK = "বাড়ির বাজার অনলাইন শপ"
  }
}

@Entity(tableName = "monthly_expenses")
data class MonthlyExpense(
  @PrimaryKey val yearMonth: String, // e.g., "2026-12"
  val shopRent: Double = 0.0,
  val utilityAndMobileBill: Double = 0.0,
  val deliverySalary: Double = 0.0,
  val otherExpense: Double = 0.0,
) {
  val total: Double get() = shopRent + utilityAndMobileBill + deliverySalary + otherExpense
}

@Entity(tableName = "daily_other_expenses")
data class DailyOtherExpense(
  @PrimaryKey val dayKey: String, // e.g., "2026-12-21"
  val otherExpense: Double = 0.0,
)

// বেলকুচি ও রান্ধুনীবাড়ী এলাকার ডেলিভারি চার্জ তালিকা (PDF থেকে সংগৃহীত)
// নিয়ম: প্রথম ৫ কেজির নির্ধারিত খরচের পর অতিরিক্ত প্রতি কেজিতে নির্ধারিত হার যোগ হবে।
val DEFAULT_DELIVERY_AREAS = listOf(
  DeliveryAreaRate(areaName = "রান্ধুনীবাড়ী", defaultCharge = 30.0, extraPerKgCharge = 6.0, defaultRiderCost = 15.0),
  DeliveryAreaRate(areaName = "মাইঝাইল", defaultCharge = 35.0, extraPerKgCharge = 7.0, defaultRiderCost = 18.0),
  DeliveryAreaRate(areaName = "গাছাবাড়ী", defaultCharge = 35.0, extraPerKgCharge = 7.0, defaultRiderCost = 18.0),
  DeliveryAreaRate(areaName = "সারোটিয়া", defaultCharge = 35.0, extraPerKgCharge = 7.0, defaultRiderCost = 18.0),
  DeliveryAreaRate(areaName = "চর রান্ধুনীবাড়ী", defaultCharge = 45.0, extraPerKgCharge = 9.0, defaultRiderCost = 22.0),
  DeliveryAreaRate(areaName = "পঞ্চসোনা", defaultCharge = 50.0, extraPerKgCharge = 10.0, defaultRiderCost = 25.0),
  DeliveryAreaRate(areaName = "চর দক্ষিণপাড়া / খাঁ পাড়া", defaultCharge = 50.0, extraPerKgCharge = 10.0, defaultRiderCost = 25.0),
  DeliveryAreaRate(areaName = "চর কোনাবাড়ী", defaultCharge = 55.0, extraPerKgCharge = 11.0, defaultRiderCost = 28.0),
  DeliveryAreaRate(areaName = "ইকোনমিক জোনের আশেপাশে", defaultCharge = 60.0, extraPerKgCharge = 12.0, defaultRiderCost = 30.0),
)
