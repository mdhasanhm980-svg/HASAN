package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.DailyTransaction
import com.example.data.DeliveryOrder
import com.example.data.OrderStatus
import com.example.data.ShopProfile
import com.example.data.TransactionType
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val BN_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

fun String.toBnDigits(): String = buildString(length) {
  for (ch in this@toBnDigits) {
    if (ch in '0'..'9') append(BN_DIGITS[ch - '0']) else append(ch)
  }
}

fun formatTaka(amount: Double, showSign: Boolean = false): String {
  val absVal = kotlin.math.abs(amount)
  val pattern = if (absVal % 1.0 == 0.0) "#,##0" else "#,##0.00"
  val formatted = DecimalFormat(pattern).format(absVal).toBnDigits()
  return when {
    amount < 0 -> "-৳$formatted"
    showSign && amount > 0 -> "+৳$formatted"
    else -> "৳$formatted"
  }
}

fun formatCountBn(count: Int): String = count.toString().toBnDigits()

fun formatDateBn(timestamp: Long): String {
  val sdf = SimpleDateFormat("dd MMM yyyy", Locale("bn", "BD"))
  return sdf.format(Date(timestamp)).toBnDigits()
}

fun formatDateTimeBn(timestamp: Long): String {
  val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale("bn", "BD"))
  return sdf.format(Date(timestamp)).toBnDigits()
}

fun formatTimeBn(timestamp: Long): String {
  val sdf = SimpleDateFormat("hh:mm a", Locale("bn", "BD"))
  return sdf.format(Date(timestamp)).toBnDigits()
}

fun startOfDayMillis(offsetDays: Int = 0): Long {
  val cal = Calendar.getInstance()
  cal.add(Calendar.DAY_OF_YEAR, offsetDays)
  cal.set(Calendar.HOUR_OF_DAY, 0)
  cal.set(Calendar.MINUTE, 0)
  cal.set(Calendar.SECOND, 0)
  cal.set(Calendar.MILLISECOND, 0)
  return cal.timeInMillis
}

fun startOfMonthMillis(): Long {
  val cal = Calendar.getInstance()
  cal.set(Calendar.DAY_OF_MONTH, 1)
  cal.set(Calendar.HOUR_OF_DAY, 0)
  cal.set(Calendar.MINUTE, 0)
  cal.set(Calendar.SECOND, 0)
  cal.set(Calendar.MILLISECOND, 0)
  return cal.timeInMillis
}

fun openDialer(context: Context, phone: String) {
  val clean = phone.filter { it.isDigit() || it == '+' }
  if (clean.isBlank()) {
    Toast.makeText(context, "ফোন নম্বর পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
    return
  }
  runCatching {
    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
  }.onFailure {
    Toast.makeText(context, "ডায়ালার খোলা সম্ভব হয়নি", Toast.LENGTH_SHORT).show()
  }
}

fun openWhatsApp(context: Context, phone: String, message: String = "") {
  var digits = phone.filter { it.isDigit() }
  if (digits.isBlank()) {
    Toast.makeText(context, "WhatsApp নম্বর পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
    return
  }
  if (digits.length == 11 && digits.startsWith("0")) {
    digits = "88$digits"
  }
  val url = if (message.isNotBlank()) {
    "https://wa.me/$digits?text=${Uri.encode(message)}"
  } else {
    "https://wa.me/$digits"
  }
  runCatching {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
  }.onFailure {
    Toast.makeText(context, "WhatsApp খোলা সম্ভব হয়নি", Toast.LENGTH_SHORT).show()
  }
}

fun shareText(context: Context, subject: String, text: String) {
  val intent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, subject)
    putExtra(Intent.EXTRA_TEXT, text)
  }
  runCatching {
    context.startActivity(Intent.createChooser(intent, subject))
  }.onFailure {
    Toast.makeText(context, "শেয়ার করা সম্ভব হয়নি", Toast.LENGTH_SHORT).show()
  }
}

fun buildDailyReportText(
  profile: ShopProfile,
  dateLabel: String,
  transactions: List<DailyTransaction>,
  orders: List<DeliveryOrder>,
  totalDueAll: Double,
): String {
  val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
  val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
  val net = income - expense
  val deliveryFeeIncome = orders.filter { it.status != OrderStatus.CANCELLED }.sumOf { it.deliveryCharge }
  val deliveryRiderCost = orders.filter { it.status != OrderStatus.CANCELLED }.sumOf { it.deliveryCost }
  val deliveryProfit = deliveryFeeIncome - deliveryRiderCost
  val completedOrders = orders.count { it.status == OrderStatus.DELIVERED }
  val pendingOrders = orders.count {
    it.status == OrderStatus.PENDING || it.status == OrderStatus.PACKING || it.status == OrderStatus.OUT_FOR_DELIVERY
  }

  return buildString {
    appendLine("📒 ${profile.shopName}")
    appendLine("📍 ${profile.address}")
    appendLine("👤 ${profile.proprietorName} • ${profile.primaryPhone}")
    appendLine("━━━━━━━━━━━━━━━━━━")
    appendLine("📅 রিপোর্ট: $dateLabel (${formatDateBn(System.currentTimeMillis())})")
    appendLine("")
    appendLine("💰 মোট আয়: ${formatTaka(income)}")
    appendLine("💸 মোট খরচ: ${formatTaka(expense)}")
    appendLine("✅ নিট লাভ/ক্যাশ: ${formatTaka(net, showSign = true)}")
    appendLine("")
    appendLine("🚚 ডেলিভারি হিসাব:")
    appendLine("• মোট অর্ডার: ${formatCountBn(orders.size)}টি (সম্পন্ন: ${formatCountBn(completedOrders)}, চলমান: ${formatCountBn(pendingOrders)})")
    appendLine("• ডেলিভারি চার্জ আয়: ${formatTaka(deliveryFeeIncome)}")
    appendLine("• ডেলিভারি খরচ: ${formatTaka(deliveryRiderCost)}")
    appendLine("• নিট ডেলিভারি লাভ: ${formatTaka(deliveryProfit, showSign = true)}")
    appendLine("")
    appendLine("📌 মোট পাওনা বাকি: ${formatTaka(totalDueAll)}")
    appendLine("━━━━━━━━━━━━━━━━━━")
    appendLine("ফেসবুক পেজ: ${profile.facebookPage}")
  }
}
