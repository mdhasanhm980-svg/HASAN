package com.example.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DeliveryAreaRate
import com.example.data.DeliveryOrder
import com.example.data.OrderSource
import com.example.data.OrderStatus
import com.example.data.ShopUnit
import com.example.ui.formatTaka
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun DeliveryOrderDialog(
  initial: DeliveryOrder? = null,
  areaRates: List<DeliveryAreaRate>,
  onDismiss: () -> Unit,
  onSave: (order: DeliveryOrder, autoSyncIfDelivered: Boolean) -> Unit,
) {
  val context = LocalContext.current
  val firstArea = areaRates.firstOrNull()
  var orderDateMillis by remember { mutableLongStateOf(initial?.timestamp ?: System.currentTimeMillis()) }
  var customerName by remember { mutableStateOf(initial?.customerName ?: "") }
  var customerPhone by remember { mutableStateOf(initial?.customerPhone ?: "") }
  var area by remember { mutableStateOf(initial?.area ?: firstArea?.areaName ?: "রান্ধুনীবাড়ী") }
  var locationCode by remember { mutableStateOf(initial?.locationCode ?: "") }
  var addressDetail by remember { mutableStateOf(initial?.addressDetail ?: "") }
  var shopUnit by remember { mutableStateOf(initial?.shopUnit ?: ShopUnit.BARIR_BAZAR) }
  var itemsSummary by remember { mutableStateOf(initial?.itemsSummary ?: "") }
  var weightKgText by remember {
    mutableStateOf(initial?.weightKg?.let { cleanNum(it) } ?: "5")
  }
  var purchaseAmountText by remember {
    mutableStateOf(initial?.purchaseAmount?.takeIf { it > 0.0 }?.let { cleanNum(it) } ?: "")
  }
  var productAmountText by remember {
    mutableStateOf(initial?.productAmount?.takeIf { it > 0.0 }?.let { cleanNum(it) } ?: "")
  }
  var deliveryChargeText by remember {
    mutableStateOf(
      initial?.deliveryCharge?.let { cleanNum(it) }
        ?: cleanNum(firstArea?.calculateCharge(5.0) ?: 30.0)
    )
  }
  var deliveryCostText by remember {
    mutableStateOf(initial?.deliveryCost?.let { cleanNum(it) } ?: cleanNum(firstArea?.defaultRiderCost ?: 15.0))
  }
  var paidText by remember { mutableStateOf(initial?.paidAmount?.takeIf { it > 0.0 }?.let { cleanNum(it) } ?: "") }
  var status by remember { mutableStateOf(initial?.status ?: OrderStatus.PENDING) }
  var deliveryPerson by remember { mutableStateOf(initial?.deliveryPerson ?: "") }
  var source by remember { mutableStateOf(initial?.orderSource ?: OrderSource.WHATSAPP) }
  var note by remember { mutableStateOf(initial?.note ?: "") }
  var autoSync by remember { mutableStateOf(initial?.syncedToLedger == false || initial == null) }
  var errorText by remember { mutableStateOf<String?>(null) }

  val weightVal = weightKgText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 5.0
  val selectedRate = areaRates.firstOrNull { it.areaName == area }
  val buyVal = purchaseAmountText.toDoubleOrNull() ?: 0.0
  val saleVal = productAmountText.toDoubleOrNull() ?: 0.0
  val chargeVal = deliveryChargeText.toDoubleOrNull() ?: 0.0
  val costVal = deliveryCostText.toDoubleOrNull() ?: 0.0
  val totalBill = saleVal + chargeVal
  val deliveryProfit = chargeVal - costVal
  val productProfit = if (buyVal > 0.0) saleVal - buyVal else 0.0
  val totalProfit = productProfit + deliveryProfit

  val dateLabel = remember(orderDateMillis) {
    SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date(orderDateMillis))
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 18.dp),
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
            text = if (initial == null) "+ নতুন অর্ডার" else "অর্ডার সম্পাদনা (${initial.orderCode})",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন")
          }
        }

        Spacer(modifier = Modifier.height(6.dp))
        // Order Date Picker Field
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable {
              val cal = Calendar.getInstance().apply { timeInMillis = orderDateMillis }
              DatePickerDialog(
                context,
                { _, y, m, d ->
                  val picked = Calendar.getInstance().apply {
                    set(Calendar.YEAR, y)
                    set(Calendar.MONTH, m)
                    set(Calendar.DAY_OF_MONTH, d)
                  }
                  orderDateMillis = picked.timeInMillis
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH),
              ).show()
            },
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text("তারিখ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(dateLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Icon(Icons.Rounded.CalendarMonth, contentDescription = "তারিখ নির্বাচন করুন", tint = MaterialTheme.colorScheme.primary)
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = customerName,
            onValueChange = { customerName = it },
            label = { Text("কাস্টমারের নাম *") },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("order_customer_name_input"),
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

        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = locationCode,
            onValueChange = { locationCode = it },
            label = { Text("লোকেশন কোড") },
            placeholder = { Text("যেমন CR 12") },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("order_location_code_input"),
          )
          OutlinedTextField(
            value = addressDetail,
            onValueChange = { addressDetail = it },
            label = { Text("বাড়ির বিবরণ") },
            singleLine = true,
            modifier = Modifier.weight(1.2f),
          )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text("ডেলিভারি এলাকা (ওজন অনুযায়ী চার্জ স্বয়ংক্রিয়)", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          areaRates.forEach { rate ->
            FilterChip(
              selected = area == rate.areaName,
              onClick = {
                area = rate.areaName
                deliveryChargeText = cleanNum(rate.calculateCharge(weightVal))
                deliveryCostText = cleanNum(rate.defaultRiderCost)
              },
              label = { Text("${rate.areaName} (${formatTaka(rate.defaultCharge)} + ${formatTaka(rate.extraPerKgCharge)}/কেজি)") },
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = weightKgText,
            onValueChange = { raw ->
              val cleaned = raw.filter { ch -> ch.isDigit() || ch == '.' }
              weightKgText = cleaned
              val w = cleaned.toDoubleOrNull() ?: 5.0
              selectedRate?.let { deliveryChargeText = cleanNum(it.calculateCharge(w)) }
            },
            label = { Text("বাজারের ওজন (কেজি)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("order_weight_input"),
          )
          if (selectedRate != null) {
            val extraKg = kotlin.math.ceil((weightVal - 5.0).coerceAtLeast(0.0)).toInt()
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
              modifier = Modifier.weight(1.2f),
            ) {
              Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                Text(
                  text = if (extraKg > 0) {
                    "৫ কেজি ${formatTaka(selectedRate.defaultCharge)} + $extraKg × ${formatTaka(selectedRate.extraPerKgCharge)}"
                  } else {
                    "প্রথম ৫ কেজি ফিক্সড"
                  },
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                  text = "চার্জ: ${formatTaka(selectedRate.calculateCharge(weightVal))}",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf(5, 6, 7, 8, 10, 12, 15).forEach { kg ->
            FilterChip(
              selected = weightVal == kg.toDouble(),
              onClick = {
                weightKgText = kg.toString()
                selectedRate?.let { deliveryChargeText = cleanNum(it.calculateCharge(kg.toDouble())) }
              },
              label = { Text("$kg কেজি") },
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = itemsSummary,
          onValueChange = { itemsSummary = it },
          label = { Text("পণ্যের তালিকা (ঐচ্ছিক / বিবরণ)") },
          placeholder = { Text("যেমন: চাল ৫ কেজি, তেল ১ লিটার, খাতা ৬টি") },
          modifier = Modifier.fillMaxWidth().testTag("order_items_input"),
          minLines = 2,
        )

        Spacer(modifier = Modifier.height(8.dp))
        // Buy Price & Sale Price side-by-side (matching user's screenshot!)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = purchaseAmountText,
            onValueChange = { purchaseAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text("ক্রয় মূল্য (৳)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("order_buy_amount_input"),
          )
          OutlinedTextField(
            value = productAmountText,
            onValueChange = { productAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text("বিক্রয় মূল্য (৳) *") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("order_product_amount_input"),
          )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = deliveryChargeText,
            onValueChange = { deliveryChargeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text("ডেলিভারি চার্জ (৳)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("order_delivery_charge_input"),
          )
          OutlinedTextField(
            value = deliveryCostText,
            onValueChange = { deliveryCostText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text("রাইডার খরচ (৳)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = paidText,
          onValueChange = { paidText = it.filter { ch -> ch.isDigit() || ch == '.' } },
          label = { Text("পরিশোধিত (৳)") },
          placeholder = { Text("ফাঁকা রাখলে মোট বিল ধরা হবে (${cleanNum(totalBill)})") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(10.dp))
        // Total Bill & Live Profit Bar (exact style from user's screenshot!)
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text("মোট বিল", style = MaterialTheme.typography.labelSmall)
              Text(
                formatTaka(totalBill),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
            }
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = if (buyVal > 0.0) "মোট লাভ (বিক্রয়+ডেলিভারি)" else "ডেলিভারি লাভ",
                style = MaterialTheme.typography.labelSmall,
              )
              Text(
                formatTaka(totalProfit, showSign = totalProfit > 0),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (totalProfit >= 0) IncomeGreen else ExpenseRed,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text("শাখা", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(ShopUnit.BARIR_BAZAR, ShopUnit.HASAN_STATIONERY, ShopUnit.BOTH).forEach { unit ->
            FilterChip(
              selected = shopUnit == unit,
              onClick = { shopUnit = unit },
              label = { Text(ShopUnit.labelBn(unit)) },
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text("অর্ডার মাধ্যম", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OrderSource.all.forEach { src ->
            FilterChip(
              selected = source == src,
              onClick = { source = src },
              label = { Text(OrderSource.labelBn(src)) },
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text("স্ট্যাটাস", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OrderStatus.all.forEach { st ->
            FilterChip(
              selected = status == st,
              onClick = { status = st },
              label = { Text(OrderStatus.labelBn(st)) },
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = deliveryPerson,
          onValueChange = { deliveryPerson = it },
          label = { Text("ডেলিভারিম্যানের নাম (ঐচ্ছিক)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("অতিরিক্ত নোট") },
          modifier = Modifier.fillMaxWidth(),
        )

        if (status == OrderStatus.DELIVERED && initial?.syncedToLedger != true) {
          Spacer(modifier = Modifier.height(6.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = autoSync, onCheckedChange = { autoSync = it })
            Text(
              text = "বিক্রয়, ক্রয়, ডেলিভারি চার্জ ও খরচ দৈনিক হিসাবে যুক্ত করুন",
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }

        if (errorText != null) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(50.dp)) { Text("বাতিল") }
          Button(
            onClick = {
              if (customerName.trim().isBlank()) {
                errorText = "কাস্টমারের নাম লিখুন"
                return@Button
              }
              val finalItems = itemsSummary.trim().ifBlank { "বাজার অর্ডার" }
              val paidVal = if (paidText.isBlank()) {
                if (status == OrderStatus.DELIVERED) totalBill else 0.0
              } else {
                paidText.toDoubleOrNull() ?: 0.0
              }
              onSave(
                DeliveryOrder(
                  id = initial?.id ?: 0L,
                  orderCode = initial?.orderCode ?: "",
                  customerName = customerName.trim(),
                  customerPhone = customerPhone.trim(),
                  area = area.trim(),
                  locationCode = locationCode.trim(),
                  addressDetail = addressDetail.trim(),
                  shopUnit = shopUnit,
                  itemsSummary = finalItems,
                  weightKg = weightVal,
                  purchaseAmount = buyVal,
                  productAmount = saleVal,
                  deliveryCharge = chargeVal,
                  deliveryCost = costVal,
                  paidAmount = paidVal.coerceAtLeast(0.0),
                  status = status,
                  deliveryPerson = deliveryPerson.trim(),
                  orderSource = source,
                  note = note.trim(),
                  timestamp = orderDateMillis,
                  deliveredAt = if (status == OrderStatus.DELIVERED) {
                    initial?.deliveredAt ?: orderDateMillis
                  } else {
                    initial?.deliveredAt
                  },
                  syncedToLedger = initial?.syncedToLedger ?: false,
                ),
                autoSync,
              )
            },
            modifier = Modifier.weight(1f).height(50.dp).testTag("order_save_button"),
          ) {
            Text("সেভ করুন")
          }
        }
      }
    }
  }
}

private fun cleanNum(v: Double): String = if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()
