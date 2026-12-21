package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    DailyTransaction::class,
    DeliveryOrder::class,
    CustomerDue::class,
    DuePayment::class,
    DeliveryAreaRate::class,
    ShopProfile::class,
    MonthlyExpense::class,
    DailyOtherExpense::class,
  ],
  version = 4,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun transactionDao(): DailyTransactionDao
  abstract fun deliveryOrderDao(): DeliveryOrderDao
  abstract fun customerDueDao(): CustomerDueDao
  abstract fun duePaymentDao(): DuePaymentDao
  abstract fun deliveryAreaRateDao(): DeliveryAreaRateDao
  abstract fun shopProfileDao(): ShopProfileDao
  abstract fun monthlyExpenseDao(): MonthlyExpenseDao
  abstract fun dailyOtherExpenseDao(): DailyOtherExpenseDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "barir_bazar_hisab.db",
        )
          .fallbackToDestructiveMigration(true)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
