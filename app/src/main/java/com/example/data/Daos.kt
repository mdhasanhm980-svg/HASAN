package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyTransactionDao {
  @Query("SELECT * FROM daily_transactions ORDER BY timestamp DESC, id DESC")
  fun observeAll(): Flow<List<DailyTransaction>>

  @Query("SELECT * FROM daily_transactions ORDER BY timestamp DESC, id DESC")
  suspend fun getAllOnce(): List<DailyTransaction>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(item: DailyTransaction): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<DailyTransaction>)

  @Update
  suspend fun update(item: DailyTransaction)

  @Delete
  suspend fun delete(item: DailyTransaction)

  @Query("DELETE FROM daily_transactions")
  suspend fun deleteAll()
}

@Dao
interface DeliveryOrderDao {
  @Query("SELECT * FROM delivery_orders ORDER BY timestamp DESC, id DESC")
  fun observeAll(): Flow<List<DeliveryOrder>>

  @Query("SELECT * FROM delivery_orders ORDER BY timestamp DESC, id DESC")
  suspend fun getAllOnce(): List<DeliveryOrder>

  @Query("SELECT COUNT(*) FROM delivery_orders")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(order: DeliveryOrder): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(orders: List<DeliveryOrder>)

  @Update
  suspend fun update(order: DeliveryOrder)

  @Delete
  suspend fun delete(order: DeliveryOrder)

  @Query("DELETE FROM delivery_orders")
  suspend fun deleteAll()
}

@Dao
interface CustomerDueDao {
  @Query("SELECT * FROM customer_dues ORDER BY totalDue DESC, updatedAt DESC")
  fun observeAll(): Flow<List<CustomerDue>>

  @Query("SELECT * FROM customer_dues ORDER BY updatedAt DESC")
  suspend fun getAllOnce(): List<CustomerDue>

  @Query("SELECT * FROM customer_dues WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): CustomerDue?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(customer: CustomerDue): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(customers: List<CustomerDue>)

  @Update
  suspend fun update(customer: CustomerDue)

  @Delete
  suspend fun delete(customer: CustomerDue)

  @Query("DELETE FROM customer_dues")
  suspend fun deleteAll()
}

@Dao
interface DuePaymentDao {
  @Query("SELECT * FROM due_payments ORDER BY timestamp DESC, id DESC")
  fun observeAll(): Flow<List<DuePayment>>

  @Query("SELECT * FROM due_payments WHERE customerId = :customerId ORDER BY timestamp DESC, id DESC")
  fun observeForCustomer(customerId: Long): Flow<List<DuePayment>>

  @Query("SELECT * FROM due_payments ORDER BY timestamp DESC, id DESC")
  suspend fun getAllOnce(): List<DuePayment>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(payment: DuePayment): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(payments: List<DuePayment>)

  @Query("DELETE FROM due_payments WHERE customerId = :customerId")
  suspend fun deleteForCustomer(customerId: Long)

  @Query("DELETE FROM due_payments")
  suspend fun deleteAll()
}

@Dao
interface DeliveryAreaRateDao {
  @Query("SELECT * FROM delivery_area_rates ORDER BY defaultCharge ASC, areaName ASC")
  fun observeAll(): Flow<List<DeliveryAreaRate>>

  @Query("SELECT * FROM delivery_area_rates ORDER BY defaultCharge ASC, areaName ASC")
  suspend fun getAllOnce(): List<DeliveryAreaRate>

  @Query("SELECT COUNT(*) FROM delivery_area_rates")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(rate: DeliveryAreaRate): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(rates: List<DeliveryAreaRate>)

  @Update
  suspend fun update(rate: DeliveryAreaRate)

  @Delete
  suspend fun delete(rate: DeliveryAreaRate)

  @Query("DELETE FROM delivery_area_rates")
  suspend fun deleteAll()
}

@Dao
interface ShopProfileDao {
  @Query("SELECT * FROM shop_profile WHERE id = 1 LIMIT 1")
  fun observeProfile(): Flow<ShopProfile?>

  @Query("SELECT * FROM shop_profile WHERE id = 1 LIMIT 1")
  suspend fun getProfileOnce(): ShopProfile?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(profile: ShopProfile)
}

@Dao
interface MonthlyExpenseDao {
  @Query("SELECT * FROM monthly_expenses")
  fun observeAll(): Flow<List<MonthlyExpense>>

  @Query("SELECT * FROM monthly_expenses")
  suspend fun getAllOnce(): List<MonthlyExpense>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(item: MonthlyExpense)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<MonthlyExpense>)

  @Query("DELETE FROM monthly_expenses")
  suspend fun deleteAll()
}

@Dao
interface DailyOtherExpenseDao {
  @Query("SELECT * FROM daily_other_expenses")
  fun observeAll(): Flow<List<DailyOtherExpense>>

  @Query("SELECT * FROM daily_other_expenses")
  suspend fun getAllOnce(): List<DailyOtherExpense>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(item: DailyOtherExpense)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<DailyOtherExpense>)

  @Query("DELETE FROM daily_other_expenses")
  suspend fun deleteAll()
}
