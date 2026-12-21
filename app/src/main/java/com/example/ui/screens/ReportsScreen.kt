package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MonthlyExpense
import com.example.data.ShopProfile
import com.example.ui.DailySummaryRow
import com.example.ui.MonthlySummaryRow
import com.example.ui.ReportsUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricMiniCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.formatCountBn
import com.example.ui.formatTaka
import com.example.ui.shareText
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.ExpenseRedBg
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.IncomeGreenBg
import com.example.ui.theme.StationeryBlue
import com.example.ui.theme.StationeryContainer
import java.util.Calendar
import kotlin.math.roundToLong

@Composable
fun ReportsScreen(
  state: ReportsUiState,
  profile: ShopProfile,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onSelectReportDay: (Long) -> Unit,
  onSaveDailyOtherExpense: (String, Double) -> Unit,
  onSaveMonthlyExpense: (MonthlyExpense) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Today vs This Month Highlight Hero
    item {
      Surface(
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.linearGradient(
                listOf(Color(0xFF0A2A4A), Color(0xFF0B6E4F), Color(0xFF15803D))
              )
            )
            .padding(18.dp),
        ) {
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "দৈনিক ও মাসিক হিসাব",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
                Text(
                  text = "বিক্রয়, ডেলিভারি লাভ ও মাসিক খরচসহ প্রকৃত লাভ",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.85f),
                )
              }
              IconButton(
                onClick = {
                  val exp = state.selectedMonthExpenseEntry
                  val report = buildString {
                    appendLine("📊 ${profile.shopName}")
                    appendLine("📍 ${profile.address}")
                    appendLine("━━━━━━━━━━━━━━━━━━")
                    appendLine("📅 দৈনিক হিসাব (${state.selectedDayLabel})")
                    appendLine("• মোট বিক্রি: ${formatTaka(state.selectedDayTotalSales)}")
                    appendLine("• ডেলিভারি লাভ: ${formatTaka(state.selectedDayDeliveryProfit)}")
                    appendLine("• বিক্রয় লাভ: ${formatTaka(state.selectedDaySalesProfit)}")
                    appendLine("• অন্যান্য খরচ: ${formatTaka(state.selectedDayOtherExpense)}")
                    appendLine("✅ দৈনিক প্রকৃত লাভ: ${formatTaka(state.selectedDayNetProfit, showSign = true)}")
                    appendLine("")
                    appendLine("📆 মাসিক হিসাব (${state.selectedMonthLabel})")
                    appendLine("• মোট বিক্রি: ${formatTaka(state.monthTotalSales)}")
                    appendLine("• ডেলিভারি লাভ: ${formatTaka(state.monthDeliveryProfit)}")
                    appendLine("• বিক্রয় লাভ: ${formatTaka(state.monthSalesProfit)}")
                    appendLine("• দোকান ভাড়া: ${formatTaka(exp.shopRent)}")
                    appendLine("• বিদ্যুৎ ও মোবাইল বিল: ${formatTaka(exp.utilityAndMobileBill)}")
                    appendLine("• ডেলিভারি বেতন: ${formatTaka(exp.deliverySalary)}")
                    appendLine("• অন্যান্য খরচ: ${formatTaka(exp.otherExpense)}")
                    appendLine("✅ মাসিক প্রকৃত লাভ: ${formatTaka(state.monthRealProfit, showSign = true)}")
                    appendLine("━━━━━━━━━━━━━━━━━━")
                    appendLine("বাড়ির বাজার অনলাইন শপ ও হাসান স্টেশনারী")
                  }
                  shareText(context, "দৈনিক ও মাসিক রিপোর্ট - ${state.selectedMonthLabel}", report)
                },
                modifier = Modifier.testTag("reports_share_button"),
              ) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = "মাসিক রিপোর্ট শেয়ার করুন",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              HeroIncomeBox(
                icon = Icons.Rounded.Today,
                label = "আজকের প্রকৃত লাভ",
                amount = formatTaka(state.todayNetProfit, showSign = false),
                sub = "বিক্রি: ${formatTaka(state.todayTotalSales)}",
                modifier = Modifier.weight(1f),
              )
              HeroIncomeBox(
                icon = Icons.Rounded.CalendarMonth,
                label = "চলতি মাসের বিক্রি",
                amount = formatTaka(state.monthTotalSales),
                sub = "মোট অর্ডার: ${formatCountBn(state.totalOrdersCount)}টি",
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }

    // Structured Daily Accounting Card (matches user screenshot)
    item {
      DailyAccountCard(
        state = state,
        onPickDate = {
          val cal = Calendar.getInstance().apply { timeInMillis = state.selectedDayMillis }
          DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
              val chosen = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, dayOfMonth)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
              }
              onSelectReportDay(chosen.timeInMillis)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
          ).show()
        },
        onSaveOtherExpense = onSaveDailyOtherExpense,
      )
    }

    // Structured Monthly Accounting Card (matches user screenshot)
    item {
      MonthlyAccountCard(
        state = state,
        onPrevMonth = onPrevMonth,
        onNextMonth = onNextMonth,
        onSaveMonthlyExpense = onSaveMonthlyExpense,
      )
    }

    // Selected Month KPI Grid
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MetricMiniCard(
          label = "মাসিক মোট আয়",
          value = formatTaka(state.monthIncome),
          subtitle = "গড়/দিন ${formatTaka(state.avgDailyIncome)}",
          icon = Icons.Rounded.TrendingUp,
          containerColor = IncomeGreenBg,
          contentColor = IncomeGreen,
          modifier = Modifier.weight(1f),
        )
        MetricMiniCard(
          label = "মাসিক মোট খরচ",
          value = formatTaka(state.monthExpense),
          subtitle = "নিট ${formatTaka(state.monthNetProfit, showSign = true)}",
          icon = Icons.Rounded.TrendingDown,
          containerColor = ExpenseRedBg,
          contentColor = ExpenseRed,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Unit Breakdown Progress Bars
    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SectionHeader(title = "শাখাভিত্তিক আয় (${state.selectedMonthLabel})")
          val totalForBars = (state.monthGroceryIncome + state.monthStationeryIncome + state.monthDeliveryCharge)
            .coerceAtLeast(1.0)
          IncomeProgressRow(
            icon = Icons.Rounded.ShoppingBasket,
            label = "বাড়ির বাজার বিক্রি",
            amount = state.monthGroceryIncome,
            fraction = (state.monthGroceryIncome / totalForBars).toFloat(),
            color = EmeraldPrimary,
            bgColor = EmeraldContainer,
          )
          IncomeProgressRow(
            icon = Icons.Rounded.MenuBook,
            label = "হাসান স্টেশনারী বিক্রি",
            amount = state.monthStationeryIncome,
            fraction = (state.monthStationeryIncome / totalForBars).toFloat(),
            color = StationeryBlue,
            bgColor = StationeryContainer,
          )
          IncomeProgressRow(
            icon = Icons.Rounded.LocalShipping,
            label = "ডেলিভারি চার্জ আয় (লাভ ${formatTaka(state.monthDeliveryCharge - state.monthDeliveryCost)})",
            amount = state.monthDeliveryCharge,
            fraction = (state.monthDeliveryCharge / totalForBars).toFloat(),
            color = AmberSecondary,
            bgColor = AmberContainer,
          )
        }
      }
    }

    // Last 7 Days Bar Chart
    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "গত ৭ দিনের আয় ও খরচ",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
              LegendDot("আয়", IncomeGreen)
              LegendDot("খরচ", ExpenseRed)
            }
          }
          Spacer(modifier = Modifier.height(14.dp))
          WeeklyIncomeExpenseChart(bars = state.last7Days)
        }
      }
    }

    // Day-by-day Income List for Selected Month
    item {
      SectionHeader(
        title = "প্রতিদিনের আয়-ব্যয়ের তালিকা",
        trailing = {
          Text(
            text = "${formatCountBn(state.dailyRows.size)} দিন",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
      )
    }

    if (state.dailyRows.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Rounded.Assessment,
          title = "${state.selectedMonthLabel}-এ এখনো কোনো হিসাব নেই",
          subtitle = "হিসাব ট্যাব থেকে দৈনিক বিক্রি, খরচ বা ডেলিভারি যুক্ত করলেই এখানে প্রতিদিনের আয়-ব্যয় স্বয়ংক্রিয়ভাবে জমা হবে।",
        )
      }
    } else {
      items(state.dailyRows, key = { it.dayStartMillis }) { row ->
        DailySummaryCard(row)
      }
    }

    // Last 6 Months Overview
    item {
      Spacer(modifier = Modifier.height(4.dp))
      SectionHeader(title = "মাসভিত্তিক ইনকাম সারাংশ (গত ৬ মাস)")
    }

    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
          state.monthlyRows.forEachIndexed { idx, m ->
            MonthlySummaryListRow(m)
            if (idx < state.monthlyRows.lastIndex) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HeroIncomeBox(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  amount: String,
  sub: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = Color.White.copy(alpha = 0.14f),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(icon, contentDescription = null, tint = Color(0xFFA7F3D0), modifier = Modifier.size(16.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = Color.White.copy(alpha = 0.88f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = amount,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = sub,
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFFFFE599),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun IncomeProgressRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  amount: Double,
  fraction: Float,
  color: Color,
  bgColor: Color,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(bgColor),
          contentAlignment = Alignment.Center,
        ) {
          Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        }
        Text(
          text = label,
          style = MaterialTheme.typography.bodySmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = formatTaka(amount),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = color,
      )
    }
    LinearProgressIndicator(
      progress = { fraction.coerceIn(0f, 1f) },
      modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
      color = color,
      trackColor = bgColor,
    )
  }
}

@Composable
private fun LegendDot(label: String, color: Color) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

@Composable
private fun WeeklyIncomeExpenseChart(bars: List<DailySummaryRow>) {
  val maxVal = bars.maxOfOrNull { maxOf(it.income, it.expense) }?.coerceAtLeast(100.0) ?: 100.0
  val gridColor = MaterialTheme.colorScheme.outlineVariant

  Column {
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(140.dp)
        .padding(horizontal = 4.dp),
    ) {
      val count = bars.size.coerceAtLeast(1)
      val slotWidth = size.width / count
      val barWidth = (slotWidth * 0.28f).coerceAtMost(28f)
      val gap = 4f
      val bottomY = size.height

      // Horizontal guidelines
      for (i in 0..2) {
        val y = bottomY * (i / 2f)
        drawLine(
          color = gridColor,
          start = Offset(0f, y),
          end = Offset(size.width, y),
          strokeWidth = 1f,
        )
      }

      bars.forEachIndexed { idx, row ->
        val centerX = slotWidth * idx + slotWidth / 2f
        val incH = ((row.income / maxVal).toFloat() * (size.height - 8f)).coerceAtLeast(
          if (row.income > 0) 6f else 2f
        )
        val expH = ((row.expense / maxVal).toFloat() * (size.height - 8f)).coerceAtLeast(
          if (row.expense > 0) 6f else 2f
        )
        drawRoundRect(
          color = IncomeGreen,
          topLeft = Offset(centerX - barWidth - gap / 2f, bottomY - incH),
          size = Size(barWidth, incH),
          cornerRadius = CornerRadius(6f, 6f),
        )
        drawRoundRect(
          color = ExpenseRed.copy(alpha = 0.85f),
          topLeft = Offset(centerX + gap / 2f, bottomY - expH),
          size = Size(barWidth, expH),
          cornerRadius = CornerRadius(6f, 6f),
        )
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
      bars.forEach { row ->
        Text(
          text = row.shortLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          maxLines = 1,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun DailySummaryCard(row: DailySummaryRow) {
  val profit = row.income - row.expense
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = row.dateLabel,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "অর্ডার: ${formatCountBn(row.orderCount)}টি • ডেলিভারি চার্জ: ${formatTaka(row.deliveryCharge)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        StatusBadge(
          text = "লাভ ${formatTaka(profit, showSign = true)}",
          backgroundColor = if (profit >= 0) IncomeGreenBg else ExpenseRedBg,
          contentColor = if (profit >= 0) IncomeGreen else ExpenseRed,
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "আয়: ${formatTaka(row.income)}",
          style = MaterialTheme.typography.labelLarge,
          color = IncomeGreen,
        )
        Text(
          text = "খরচ: ${formatTaka(row.expense)}",
          style = MaterialTheme.typography.labelLarge,
          color = ExpenseRed,
        )
      }
    }
  }
}

@Composable
private fun MonthlySummaryListRow(row: MonthlySummaryRow) {
  val net = row.income - row.expense
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = row.monthLabel,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
      )
      Text(
        text = "আয় ${formatTaka(row.income)} • খরচ ${formatTaka(row.expense)} • অর্ডার ${formatCountBn(row.orderCount)}টি",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Text(
      text = formatTaka(net, showSign = true),
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
      color = if (net >= 0) IncomeGreen else ExpenseRed,
    )
  }
}

@Composable
private fun DailyAccountCard(
  state: ReportsUiState,
  onPickDate: () -> Unit,
  onSaveOtherExpense: (String, Double) -> Unit,
) {
  var otherText by remember(state.selectedDayKey) {
    mutableStateOf(formatEditableAmount(state.selectedDayOtherExpense))
  }

  LaunchedEffect(state.selectedDayKey, state.selectedDayOtherExpense) {
    val currentParsed = parseFlexibleDouble(otherText)
    if (kotlin.math.abs(currentParsed - state.selectedDayOtherExpense) > 0.001) {
      otherText = formatEditableAmount(state.selectedDayOtherExpense)
    }
  }

  val otherAmount = parseFlexibleDouble(otherText)
  val grossProfit = state.selectedDaySalesProfit + state.selectedDayDeliveryProfit
  val netProfit = grossProfit - otherAmount

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
    shadowElevation = 2.dp,
    modifier = Modifier.fillMaxWidth().testTag("daily_account_card"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(EmeraldContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Today,
              contentDescription = null,
              tint = EmeraldPrimary,
              modifier = Modifier.size(19.dp),
            )
          }
          Column {
            Text(
              text = "দৈনিক হিসাব",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "অর্ডার: ${formatCountBn(state.selectedDayOrdersCount)}টি",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onPickDate)
            .testTag("daily_report_date_picker"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = state.selectedDayLabel,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Icon(
              imageVector = Icons.Rounded.CalendarToday,
              contentDescription = "তারিখ পরিবর্তন করুন",
              tint = EmeraldPrimary,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

      AccountStatRow(label = "মোট বিক্রি", value = formatTaka(state.selectedDayTotalSales))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
      AccountStatRow(label = "ডেলিভারি লাভ", value = formatTaka(state.selectedDayDeliveryProfit))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
      AccountStatRow(label = "বিক্রয় লাভ", value = formatTaka(state.selectedDaySalesProfit))

      AccountHighlightPill(
        label = "বিক্রয় + ডেলিভারি লাভ",
        value = formatTaka(grossProfit, showSign = grossProfit < 0),
      )

      AccountEditableRow(
        label = "অন্যান্য খরচ",
        valueText = otherText,
        testTag = "daily_other_expense_input",
        onValueChange = { raw ->
          val cleaned = sanitizeDecimalInput(raw)
          otherText = cleaned
          onSaveOtherExpense(state.selectedDayKey, parseFlexibleDouble(cleaned))
        },
      )

      AccountNetProfitPill(
        label = "প্রকৃত লাভ",
        amount = netProfit,
        testTag = "daily_net_profit_pill",
      )
    }
  }
}

@Composable
private fun MonthlyAccountCard(
  state: ReportsUiState,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onSaveMonthlyExpense: (MonthlyExpense) -> Unit,
) {
  val entry = state.selectedMonthExpenseEntry
  var rentText by remember(state.selectedMonthKey) { mutableStateOf(formatEditableAmount(entry.shopRent)) }
  var billText by remember(state.selectedMonthKey) { mutableStateOf(formatEditableAmount(entry.utilityAndMobileBill)) }
  var salaryText by remember(state.selectedMonthKey) { mutableStateOf(formatEditableAmount(entry.deliverySalary)) }
  var otherText by remember(state.selectedMonthKey) { mutableStateOf(formatEditableAmount(entry.otherExpense)) }

  LaunchedEffect(state.selectedMonthKey, entry) {
    if (kotlin.math.abs(parseFlexibleDouble(rentText) - entry.shopRent) > 0.001) {
      rentText = formatEditableAmount(entry.shopRent)
    }
    if (kotlin.math.abs(parseFlexibleDouble(billText) - entry.utilityAndMobileBill) > 0.001) {
      billText = formatEditableAmount(entry.utilityAndMobileBill)
    }
    if (kotlin.math.abs(parseFlexibleDouble(salaryText) - entry.deliverySalary) > 0.001) {
      salaryText = formatEditableAmount(entry.deliverySalary)
    }
    if (kotlin.math.abs(parseFlexibleDouble(otherText) - entry.otherExpense) > 0.001) {
      otherText = formatEditableAmount(entry.otherExpense)
    }
  }

  fun persist(rent: String = rentText, bill: String = billText, salary: String = salaryText, other: String = otherText) {
    onSaveMonthlyExpense(
      MonthlyExpense(
        yearMonth = state.selectedMonthKey,
        shopRent = parseFlexibleDouble(rent),
        utilityAndMobileBill = parseFlexibleDouble(bill),
        deliverySalary = parseFlexibleDouble(salary),
        otherExpense = parseFlexibleDouble(other),
      )
    )
  }

  val totalFixedExpense = parseFlexibleDouble(rentText) +
    parseFlexibleDouble(billText) +
    parseFlexibleDouble(salaryText) +
    parseFlexibleDouble(otherText)
  val grossProfit = state.monthSalesProfit + state.monthDeliveryProfit
  val realProfit = grossProfit - totalFixedExpense

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
    shadowElevation = 2.dp,
    modifier = Modifier.fillMaxWidth().testTag("monthly_account_card"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(StationeryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.CalendarMonth,
              contentDescription = null,
              tint = StationeryBlue,
              modifier = Modifier.size(19.dp),
            )
          }
          Column {
            Text(
              text = "মাসিক হিসাব",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "সক্রিয় দিন: ${formatCountBn(state.activeDaysCount)} দিন",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onPrevMonth,
              modifier = Modifier.testTag("reports_prev_month"),
            ) {
              Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "আগের মাস",
                modifier = Modifier.size(20.dp),
              )
            }
            Text(
              text = state.selectedMonthLabel,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.widthIn(max = 120.dp),
              textAlign = TextAlign.Center,
            )
            IconButton(
              onClick = onNextMonth,
              enabled = state.canGoNextMonth,
              modifier = Modifier.testTag("reports_next_month"),
            ) {
              Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "পরের মাস",
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

      AccountStatRow(label = "মোট বিক্রি", value = formatTaka(state.monthTotalSales))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
      AccountStatRow(label = "ডেলিভারি লাভ", value = formatTaka(state.monthDeliveryProfit))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
      AccountStatRow(label = "বিক্রয় লাভ", value = formatTaka(state.monthSalesProfit))

      AccountHighlightPill(
        label = "বিক্রয় + ডেলিভারি লাভ",
        value = formatTaka(grossProfit, showSign = grossProfit < 0),
      )

      AccountEditableRow(
        label = "দোকান ভাড়া",
        valueText = rentText,
        testTag = "monthly_rent_input",
        onValueChange = { raw ->
          val cleaned = sanitizeDecimalInput(raw)
          rentText = cleaned
          persist(rent = cleaned)
        },
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
      AccountEditableRow(
        label = "বিদ্যুৎ ও মোবাইল বিল",
        valueText = billText,
        testTag = "monthly_bill_input",
        onValueChange = { raw ->
          val cleaned = sanitizeDecimalInput(raw)
          billText = cleaned
          persist(bill = cleaned)
        },
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
      AccountEditableRow(
        label = "ডেলিভারি বেতন",
        valueText = salaryText,
        testTag = "monthly_salary_input",
        onValueChange = { raw ->
          val cleaned = sanitizeDecimalInput(raw)
          salaryText = cleaned
          persist(salary = cleaned)
        },
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
      AccountEditableRow(
        label = "অন্যান্য খরচ",
        valueText = otherText,
        testTag = "monthly_other_expense_input",
        onValueChange = { raw ->
          val cleaned = sanitizeDecimalInput(raw)
          otherText = cleaned
          persist(other = cleaned)
        },
      )

      if (state.monthDailyOtherExpensesTotal > 0.0) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "এ মাসের দৈনিক অন্যান্য খরচ যোগফল: ${formatTaka(state.monthDailyOtherExpensesTotal)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = AmberContainer,
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(999.dp))
              .clickable {
                val filled = formatEditableAmount(state.monthDailyOtherExpensesTotal)
                otherText = filled
                persist(other = filled)
              }
              .padding(horizontal = 2.dp),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
              Text(
                text = "বসান",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = AmberSecondary,
              )
            }
          }
        }
      }

      AccountNetProfitPill(
        label = "প্রকৃত লাভ",
        amount = realProfit,
        testTag = "monthly_net_profit_pill",
      )
    }
  }
}

@Composable
private fun AccountStatRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun AccountHighlightPill(label: String, value: String) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = StationeryContainer.copy(alpha = 0.65f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = StationeryBlue,
      )
    }
  }
}

@Composable
private fun AccountEditableRow(
  label: String,
  valueText: String,
  testTag: String,
  onValueChange: (String) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(1f),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.width(124.dp).heightIn(min = 48.dp),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
      ) {
        Text(
          text = "৳",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Box(
          modifier = Modifier.weight(1f),
          contentAlignment = Alignment.CenterEnd,
        ) {
          if (valueText.isEmpty()) {
            Text(
              text = "০",
              style = MaterialTheme.typography.titleSmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                textAlign = TextAlign.End,
              ),
              modifier = Modifier.fillMaxWidth(),
            )
          }
          BasicTextField(
            value = valueText,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            cursorBrush = SolidColor(EmeraldPrimary),
            textStyle = TextStyle(
              color = MaterialTheme.colorScheme.onSurface,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.End,
              fontSize = MaterialTheme.typography.titleSmall.fontSize,
              fontFamily = MaterialTheme.typography.titleSmall.fontFamily,
            ),
            modifier = Modifier.fillMaxWidth().testTag(testTag),
          )
        }
      }
    }
  }
}

@Composable
private fun AccountNetProfitPill(
  label: String,
  amount: Double,
  testTag: String,
) {
  val bgBrush = if (amount >= 0) {
    Brush.horizontalGradient(listOf(Color(0xFF0A2E5C), EmeraldPrimary))
  } else {
    Brush.horizontalGradient(listOf(Color(0xFF7F1D1D), ExpenseRed))
  }
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(bgBrush)
      .padding(horizontal = 16.dp, vertical = 14.dp)
      .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White,
      )
      Text(
        text = formatTaka(amount, showSign = amount < 0),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White,
      )
    }
  }
}

private fun sanitizeDecimalInput(raw: String): String {
  val ascii = raw.map { ch ->
    when (ch) {
      '০' -> '0'
      '১' -> '1'
      '২' -> '2'
      '৩' -> '3'
      '৪' -> '4'
      '৫' -> '5'
      '৬' -> '6'
      '৭' -> '7'
      '৮' -> '8'
      '৯' -> '9'
      else -> ch
    }
  }.joinToString("")
  val filtered = StringBuilder()
  var dotSeen = false
  for (ch in ascii) {
    if (ch in '0'..'9') {
      filtered.append(ch)
    } else if (ch == '.' && !dotSeen) {
      filtered.append(ch)
      dotSeen = true
    }
  }
  return filtered.toString().take(10)
}

private fun parseFlexibleDouble(input: String): Double {
  return sanitizeDecimalInput(input).toDoubleOrNull() ?: 0.0
}

private fun formatEditableAmount(value: Double): String {
  if (value <= 0.0) return ""
  val rounded = value.roundToLong()
  return if (kotlin.math.abs(value - rounded) < 0.001) rounded.toString() else value.toString()
}

