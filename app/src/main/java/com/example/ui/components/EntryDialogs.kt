package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BackupPreview
import com.example.data.CustomerDue
import com.example.data.DailyTransaction
import com.example.data.DeliveryAreaRate
import com.example.data.DuePaymentType
import com.example.data.PaymentMethod
import com.example.data.ShopProfile
import com.example.data.ShopUnit
import com.example.data.TransactionCategory
import com.example.data.TransactionType
import com.example.ui.formatCountBn
import com.example.ui.formatDateTimeBn
import com.example.ui.formatTaka
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen

@Composable
fun TransactionEntryDialog(
  initial: DailyTransaction? = null,
  defaultType: String = TransactionType.INCOME,
  defaultCategory: String? = null,
  onDismiss: () -> Unit,
  onSave: (DailyTransaction) -> Unit,
) {
  var type by remember { mutableStateOf(initial?.type ?: defaultType) }
  var category by remember {
    mutableStateOf(
      initial?.category ?: defaultCategory ?: if (type == TransactionType.INCOME) {
        TransactionCategory.GROCERY_SALE
      } else {
        TransactionCategory.PURCHASE
      }
    )
  }
  var shopUnit by remember { mutableStateOf(initial?.shopUnit ?: ShopUnit.BARIR_BAZAR) }
  var title by remember { mutableStateOf(initial?.title ?: "") }
  var amountText by remember {
    mutableStateOf(initial?.amount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "")
  }
  var customerName by remember { mutableStateOf(initial?.customerName ?: "") }
  var customerPhone by remember { mutableStateOf(initial?.customerPhone ?: "") }
  var paymentMethod by remember { mutableStateOf(initial?.paymentMethod ?: PaymentMethod.CASH) }
  var note by remember { mutableStateOf(initial?.note ?: "") }
  var errorText by remember { mutableStateOf<String?>(null) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 20.dp),
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (initial == null) "নতুন হিসাব যোগ করুন" else "হিসাব সম্পাদনা",
            style = MaterialTheme.typography.titleLarge,
          )
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন")
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          FilterChip(
            selected = type == TransactionType.INCOME,
            onClick = {
              type = TransactionType.INCOME
              if (category !in TransactionCategory.incomeCategories) {
                category = TransactionCategory.GROCERY_SALE
              }
            },
            label = { Text("আয় / বিক্রি") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = IncomeGreen.copy(alpha = 0.16f),
              selectedLabelColor = IncomeGreen,
            ),
            modifier = Modifier.weight(1f).testTag("tx_type_income"),
          )
          FilterChip(
            selected = type == TransactionType.EXPENSE,
            onClick = {
              type = TransactionType.EXPENSE
              if (category !in TransactionCategory.expenseCategories) {
                category = TransactionCategory.PURCHASE
              }
            },
            label = { Text("খরচ / ক্রয়") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = ExpenseRed.copy(alpha = 0.16f),
              selectedLabelColor = ExpenseRed,
            ),
            modifier = Modifier.weight(1f).testTag("tx_type_expense"),
          )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text("ব্যবসায়িক শাখা", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(ShopUnit.BARIR_BAZAR, ShopUnit.HASAN_STATIONERY).forEach { unit ->
            FilterChip(
              selected = shopUnit == unit,
              onClick = {
                shopUnit = unit
                if (type == TransactionType.INCOME &&
                  (category == TransactionCategory.GROCERY_SALE || category == TransactionCategory.STATIONERY_SALE)
                ) {
                  category = if (unit == ShopUnit.HASAN_STATIONERY) {
                    TransactionCategory.STATIONERY_SALE
                  } else {
                    TransactionCategory.GROCERY_SALE
                  }
                }
              },
              label = { Text(ShopUnit.labelBn(unit)) },
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text("ক্যাটাগরি", style = MaterialTheme.typography.labelLarge)
        val cats = if (type == TransactionType.INCOME) {
          TransactionCategory.incomeCategories
        } else {
          TransactionCategory.expenseCategories
        }
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          cats.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(TransactionCategory.labelBn(cat)) },
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = amountText,
          onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
          label = { Text("টাকার পরিমাণ (৳) *") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("tx_amount_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("বিবরণ / শিরোনাম") },
          placeholder = { Text("যেমন: কাঁচাবাজার বিক্রি, খাতা বিক্রি") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("tx_title_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))
        Text("পেমেন্ট মাধ্যম", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          PaymentMethod.all.forEach { pm ->
            FilterChip(
              selected = paymentMethod == pm,
              onClick = { paymentMethod = pm },
              label = { Text(PaymentMethod.labelBn(pm)) },
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = customerName,
            onValueChange = { customerName = it },
            label = { Text("গ্রাহকের নাম") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = customerPhone,
            onValueChange = { customerPhone = it },
            label = { Text("মোবাইল") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("নোট (ঐচ্ছিক)") },
          modifier = Modifier.fillMaxWidth(),
        )

        if (errorText != null) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = errorText!!,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
          )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text("বাতিল")
          }
          Button(
            onClick = {
              val amount = amountText.toDoubleOrNull()
              if (amount == null || amount <= 0.0) {
                errorText = "সঠিক টাকার পরিমাণ লিখুন"
                return@Button
              }
              val finalTitle = title.trim().ifBlank { TransactionCategory.labelBn(category) }
              onSave(
                DailyTransaction(
                  id = initial?.id ?: 0L,
                  type = type,
                  category = category,
                  shopUnit = shopUnit,
                  title = finalTitle,
                  amount = amount,
                  customerName = customerName.trim(),
                  customerPhone = customerPhone.trim(),
                  paymentMethod = paymentMethod,
                  note = note.trim(),
                  timestamp = initial?.timestamp ?: System.currentTimeMillis(),
                )
              )
            },
            modifier = Modifier.weight(1f).height(48.dp).testTag("tx_save_button"),
          ) {
            Text("সংরক্ষণ")
          }
        }
      }
    }
  }
}

@Composable
fun CustomerDueDialog(
  initial: CustomerDue? = null,
  areaRates: List<DeliveryAreaRate>,
  onDismiss: () -> Unit,
  onSave: (CustomerDue, String) -> Unit,
) {
  var name by remember { mutableStateOf(initial?.name ?: "") }
  var phone by remember { mutableStateOf(initial?.phone ?: "") }
  var area by remember { mutableStateOf(initial?.area ?: areaRates.firstOrNull()?.areaName ?: "") }
  var dueText by remember {
    mutableStateOf(
      if (initial == null) "" else if (initial.totalDue % 1.0 == 0.0) initial.totalDue.toLong().toString() else initial.totalDue.toString()
    )
  }
  var note by remember { mutableStateOf(initial?.note ?: "") }
  var errorText by remember { mutableStateOf<String?>(null) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      ) {
        Text(
          text = if (initial == null) "নতুন বাকি গ্রাহক" else "গ্রাহকের তথ্য সম্পাদনা",
          style = MaterialTheme.typography.titleLarge,
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("গ্রাহকের নাম *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("due_customer_name_input"),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("মোবাইল নম্বর") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text("এলাকা নির্বাচন করুন", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          areaRates.forEach { r ->
            FilterChip(
              selected = area == r.areaName,
              onClick = { area = r.areaName },
              label = { Text(r.areaName) },
            )
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = dueText,
          onValueChange = { dueText = it.filter { ch -> ch.isDigit() || ch == '.' } },
          label = { Text(if (initial == null) "প্রাথমিক বাকি (৳)" else "মোট বাকি (৳)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("নোট / ঠিকানা") },
          modifier = Modifier.fillMaxWidth(),
        )
        if (errorText != null) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) { Text("বাতিল") }
          Button(
            onClick = {
              if (name.trim().isBlank()) {
                errorText = "গ্রাহকের নাম লিখুন"
                return@Button
              }
              val dueVal = dueText.toDoubleOrNull() ?: 0.0
              onSave(
                CustomerDue(
                  id = initial?.id ?: 0L,
                  name = name.trim(),
                  phone = phone.trim(),
                  area = area.trim(),
                  totalDue = dueVal.coerceAtLeast(0.0),
                  note = note.trim(),
                ),
                note.trim().ifBlank { "প্রাথমিক বাকি" },
              )
            },
            modifier = Modifier.weight(1f).height(48.dp).testTag("due_customer_save_button"),
          ) {
            Text("সেভ করুন")
          }
        }
      }
    }
  }
}

@Composable
fun DueMovementDialog(
  customer: CustomerDue,
  type: String,
  onDismiss: () -> Unit,
  onConfirm: (amount: Double, note: String, postToLedger: Boolean) -> Unit,
) {
  var amountText by remember { mutableStateOf("") }
  var note by remember { mutableStateOf("") }
  var postToLedger by remember { mutableStateOf(type == DuePaymentType.COLLECT) }
  var errorText by remember { mutableStateOf<String?>(null) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text(
          text = if (type == DuePaymentType.COLLECT) "বাকি টাকা আদায়" else "নতুন বাকি যোগ",
          style = MaterialTheme.typography.titleLarge,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "${customer.name} • বর্তমান বাকি: ${formatTaka(customer.totalDue)}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
          value = amountText,
          onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
          label = { Text("টাকার পরিমাণ (৳) *") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("due_movement_amount_input"),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("নোট (যেমন: চাল বাবদ / আংশিক পরিশোধ)") },
          modifier = Modifier.fillMaxWidth(),
        )
        if (type == DuePaymentType.COLLECT) {
          Spacer(modifier = Modifier.height(8.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = postToLedger, onCheckedChange = { postToLedger = it })
            Text(
              text = "আজকের দৈনিক আয়ে যুক্ত করুন",
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
        if (errorText != null) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) { Text("বাতিল") }
          Button(
            onClick = {
              val value = amountText.toDoubleOrNull()
              if (value == null || value <= 0.0) {
                errorText = "সঠিক টাকার পরিমাণ লিখুন"
                return@Button
              }
              onConfirm(value, note.trim(), postToLedger)
            },
            colors = if (type == DuePaymentType.COLLECT) {
              ButtonDefaults.buttonColors(containerColor = IncomeGreen)
            } else {
              ButtonDefaults.buttonColors(containerColor = ExpenseRed)
            },
            modifier = Modifier.weight(1f).height(48.dp).testTag("due_movement_confirm_button"),
          ) {
            Text(if (type == DuePaymentType.COLLECT) "আদায় করুন" else "যোগ করুন")
          }
        }
      }
    }
  }
}

@Composable
fun AreaRateDialog(
  initial: DeliveryAreaRate? = null,
  onDismiss: () -> Unit,
  onSave: (DeliveryAreaRate) -> Unit,
) {
  var name by remember { mutableStateOf(initial?.areaName ?: "") }
  var chargeText by remember {
    mutableStateOf(initial?.defaultCharge?.toLong()?.toString() ?: "")
  }
  var extraPerKgText by remember {
    mutableStateOf(initial?.extraPerKgCharge?.toLong()?.toString() ?: "")
  }
  var costText by remember {
    mutableStateOf(initial?.defaultRiderCost?.toLong()?.toString() ?: "")
  }
  var errorText by remember { mutableStateOf<String?>(null) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text(
          text = if (initial == null) "নতুন ডেলিভারি এলাকা" else "এলাকার চার্জ পরিবর্তন",
          style = MaterialTheme.typography.titleLarge,
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("এলাকার নাম *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = chargeText,
            onValueChange = { chargeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text("প্রথম ৫ কেজি (৳)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = extraPerKgText,
            onValueChange = { extraPerKgText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text("অতিরিক্ত/কেজি (৳)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = costText,
          onValueChange = { costText = it.filter { ch -> ch.isDigit() || ch == '.' } },
          label = { Text("রাইডার/যাতায়াত খরচ (৳)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        if (errorText != null) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) { Text("বাতিল") }
          Button(
            onClick = {
              if (name.trim().isBlank()) {
                errorText = "এলাকার নাম লিখুন"
                return@Button
              }
              onSave(
                DeliveryAreaRate(
                  id = initial?.id ?: 0L,
                  areaName = name.trim(),
                  defaultCharge = chargeText.toDoubleOrNull() ?: 0.0,
                  extraPerKgCharge = extraPerKgText.toDoubleOrNull() ?: 0.0,
                  defaultRiderCost = costText.toDoubleOrNull() ?: 0.0,
                )
              )
            },
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text("সেভ করুন")
          }
        }
      }
    }
  }
}

@Composable
fun ShopProfileDialog(
  initial: ShopProfile,
  onDismiss: () -> Unit,
  onSave: (ShopProfile) -> Unit,
) {
  var shopName by remember { mutableStateOf(initial.shopName) }
  var proprietor by remember { mutableStateOf(initial.proprietorName) }
  var address by remember { mutableStateOf(initial.address) }
  var phone1 by remember { mutableStateOf(initial.primaryPhone) }
  var phone2 by remember { mutableStateOf(initial.altPhone) }
  var fb by remember { mutableStateOf(initial.facebookPage) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
    ) {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("প্রতিষ্ঠানের তথ্য সম্পাদনা", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("প্রতিষ্ঠানের নাম") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = proprietor, onValueChange = { proprietor = it }, label = { Text("প্রোপ্রাইটর") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("ঠিকানা") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = phone1,
            onValueChange = { phone1 = it },
            label = { Text("প্রধান নম্বর") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = phone2,
            onValueChange = { phone2 = it },
            label = { Text("বিকল্প নম্বর") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.weight(1f),
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = fb, onValueChange = { fb = it }, label = { Text("ফেসবুক পেজ") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) { Text("বাতিল") }
          Button(
            onClick = {
              onSave(
                initial.copy(
                  shopName = shopName.trim().ifBlank { ShopProfile.DEFAULT_SHOP_NAME },
                  proprietorName = proprietor.trim(),
                  address = address.trim(),
                  primaryPhone = phone1.trim(),
                  altPhone = phone2.trim(),
                  facebookPage = fb.trim(),
                )
              )
            },
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text("আপডেট করুন")
          }
        }
      }
    }
  }
}

@Composable
fun RestoreConfirmDialog(
  preview: BackupPreview,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text("ব্যাকআপ ফিরিয়ে আনবেন?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "ফাইল: ${preview.sourceLabel}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "তারিখ: ${formatDateTimeBn(preview.exportedAt)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("• দৈনিক হিসাব এন্ট্রি: ${formatCountBn(preview.transactionCount)}টি", style = MaterialTheme.typography.bodyMedium)
            Text("• ডেলিভারি অর্ডার: ${formatCountBn(preview.orderCount)}টি", style = MaterialTheme.typography.bodyMedium)
            Text("• বাকি গ্রাহক: ${formatCountBn(preview.customerCount)} জন", style = MaterialTheme.typography.bodyMedium)
            Text("• ডেলিভারি এলাকা: ${formatCountBn(preview.areaCount)}টি", style = MaterialTheme.typography.bodyMedium)
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "সতর্কতা: বর্তমান অ্যাপের হিসাবগুলো এই ব্যাকআপ ফাইলের তথ্য দিয়ে প্রতিস্থাপিত হবে।",
          style = MaterialTheme.typography.bodySmall,
          color = ExpenseRed,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) { Text("না") }
          Button(
            onClick = onConfirm,
            modifier = Modifier.weight(1f).height(48.dp).testTag("restore_confirm_button"),
          ) {
            Spacer(modifier = Modifier.width(2.dp))
            Text("ফিরিয়ে আনুন")
          }
        }
      }
    }
  }
}
