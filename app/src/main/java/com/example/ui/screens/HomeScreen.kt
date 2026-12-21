package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RemoveCircle
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyTransaction
import com.example.data.PaymentMethod
import com.example.data.ShopProfile
import com.example.data.ShopUnit
import com.example.data.TransactionCategory
import com.example.data.TransactionType
import com.example.ui.DateRangeFilter
import com.example.ui.HomeUiState
import com.example.ui.LedgerFilter
import com.example.ui.buildDailyReportText
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricMiniCard
import com.example.ui.components.QuickActionTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.formatCountBn
import com.example.ui.formatDateBn
import com.example.ui.formatDateTimeBn
import com.example.ui.formatTaka
import com.example.ui.shareText
import com.example.ui.startOfDayMillis
import com.example.ui.theme.AmberContainer
import java.util.Calendar
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.ExpenseRedBg
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.IncomeGreenBg
import com.example.ui.theme.StationeryBlue
import com.example.ui.theme.StationeryContainer

@Composable
fun HomeScreen(
  state: HomeUiState,
  profile: ShopProfile,
  onSelectDateRange: (DateRangeFilter) -> Unit,
  onSelectLedgerFilter: (LedgerFilter) -> Unit,
  onAddIncome: () -> Unit,
  onAddExpense: () -> Unit,
  onAddOrder: () -> Unit,
  onQuickBackup: () -> Unit,
  onEditTransaction: (DailyTransaction) -> Unit,
  onDeleteTransaction: (DailyTransaction) -> Unit,
  onGoToDelivery: () -> Unit,
  onGoToReports: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var txPendingDelete by remember { mutableStateOf<DailyTransaction?>(null) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Brand Hero Banner with Official Logo
    item {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = EmeraldPrimary,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(modifier = Modifier.fillMaxWidth().height(152.dp)) {
          Image(
            painter = painterResource(id = R.drawable.img_shop_banner),
            contentDescription = "বাড়ির বাজার ও হাসান স্টেশনারী ব্যানার",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.horizontalGradient(
                  colors = listOf(
                    Color(0xE6063D2C),
                    Color(0xBF0B6E4F),
                    Color(0x450B6E4F),
                  )
                )
              )
          )
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
              ) {
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = Color.White,
                  shadowElevation = 2.dp,
                  modifier = Modifier.size(54.dp),
                ) {
                  Image(
                    painter = painterResource(id = R.drawable.img_barir_bazar_logo),
                    contentDescription = "বাড়ির বাজার অনলাইন শপ লোগো",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.padding(4.dp).fillMaxSize(),
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "বাড়ির বাজার ও হাসান স্টেশনারী",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = profile.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = Color.White.copy(alpha = 0.2f),
                ) {
                  Text(
                    text = "ফোনে সেভ ✓",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
                IconButton(
                  onClick = {
                    val report = buildDailyReportText(
                      profile = profile,
                      dateLabel = state.dateRange.labelBn,
                      transactions = state.periodTransactions,
                      orders = state.periodOrders,
                      totalDueAll = state.totalDueReceivable,
                    )
                    shareText(context, "দৈনিক ব্যবসার হিসাব", report)
                  },
                  modifier = Modifier.testTag("home_share_report_button"),
                ) {
                  Box(
                    modifier = Modifier
                      .size(36.dp)
                      .clip(CircleShape)
                      .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Share,
                      contentDescription = "দৈনিক রিপোর্ট শেয়ার করুন",
                      tint = Color.White,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Bottom,
            ) {
              Column {
                Text(
                  text = "${state.dateRange.labelBn}ের নিট লাভ / ক্যাশ",
                  style = MaterialTheme.typography.labelMedium,
                  color = Color.White.copy(alpha = 0.86f),
                )
                Text(
                  text = formatTaka(state.netBalance, showSign = state.netBalance > 0),
                  style = MaterialTheme.typography.displaySmall,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
              }
              if (state.pendingOrdersCount > 0) {
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = Color(0xFFFFD166),
                  modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onGoToDelivery),
                ) {
                  Text(
                    text = "পেন্ডিং: ${formatCountBn(state.pendingOrdersCount)}টি",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2200),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  )
                }
              }
            }
          }
        }
      }
    }

    // Daily vs Monthly Income Quick Strip (taps open full Reports tab)
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onGoToReports)
            .testTag("home_daily_income_card"),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(IncomeGreenBg),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.Today, contentDescription = null, tint = IncomeGreen, modifier = Modifier.size(20.dp))
            }
            Column {
              Text("আজকের ইনকাম", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(
                text = formatTaka(state.todayIncome),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = IncomeGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        Surface(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onGoToReports)
            .testTag("home_monthly_income_card"),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(StationeryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = StationeryBlue, modifier = Modifier.size(20.dp))
            }
            Column {
              Text("মাসিক ইনকাম", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(
                text = formatTaka(state.monthIncome),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = StationeryBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }

    // Date Range Selector Chips
    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        DateRangeFilter.entries.forEach { range ->
          FilterChip(
            selected = state.dateRange == range,
            onClick = { onSelectDateRange(range) },
            label = { Text(range.labelBn) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier.testTag("date_filter_${range.name.lowercase()}"),
          )
        }
      }
    }

    // Income / Expense Summary Pair
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MetricMiniCard(
          label = "মোট আয়",
          value = formatTaka(state.totalIncome),
          icon = Icons.Rounded.TrendingUp,
          containerColor = IncomeGreenBg,
          contentColor = IncomeGreen,
          modifier = Modifier.weight(1f),
        )
        MetricMiniCard(
          label = "মোট খরচ",
          value = formatTaka(state.totalExpense),
          icon = Icons.Rounded.TrendingDown,
          containerColor = ExpenseRedBg,
          contentColor = ExpenseRed,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Shop Units & Delivery Profit Breakdown
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MetricMiniCard(
          label = "বাড়ির বাজার",
          value = formatTaka(state.grocerySales),
          icon = Icons.Rounded.ShoppingBasket,
          containerColor = EmeraldContainer,
          contentColor = EmeraldPrimary,
          modifier = Modifier.weight(1f),
        )
        MetricMiniCard(
          label = "স্টেশনারী",
          value = formatTaka(state.stationerySales),
          icon = Icons.Rounded.MenuBook,
          containerColor = StationeryContainer,
          contentColor = StationeryBlue,
          modifier = Modifier.weight(1f),
        )
        MetricMiniCard(
          label = "ডেলিভারি লাভ",
          value = formatTaka(state.deliveryFeeIncome - state.deliveryCost),
          subtitle = "চার্জ ${formatTaka(state.deliveryFeeIncome)}",
          icon = Icons.Rounded.LocalShipping,
          containerColor = AmberContainer,
          contentColor = AmberSecondary,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Quick Action Grid
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        QuickActionTile(
          label = "আয় যোগ",
          icon = Icons.Rounded.AddCircle,
          tint = IncomeGreen,
          bgColor = IncomeGreenBg,
          onClick = onAddIncome,
          modifier = Modifier.weight(1f),
          testTag = "quick_add_income",
        )
        QuickActionTile(
          label = "খরচ যোগ",
          icon = Icons.Rounded.RemoveCircle,
          tint = ExpenseRed,
          bgColor = ExpenseRedBg,
          onClick = onAddExpense,
          modifier = Modifier.weight(1f),
          testTag = "quick_add_expense",
        )
        QuickActionTile(
          label = "নতুন অর্ডার",
          icon = Icons.Rounded.LocalShipping,
          tint = AmberSecondary,
          bgColor = AmberContainer,
          onClick = onAddOrder,
          modifier = Modifier.weight(1f),
          testTag = "quick_add_order",
        )
        QuickActionTile(
          label = "১-ক্লিক ব্যাকআপ",
          icon = Icons.Rounded.Backup,
          tint = StationeryBlue,
          bgColor = StationeryContainer,
          onClick = onQuickBackup,
          modifier = Modifier.weight(1f),
          testTag = "quick_backup_button",
        )
      }
    }

    // Transaction List Section
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(
          title = "দৈনিক হিসাব খাতা",
          trailing = {
            Text(
              text = "${formatCountBn(state.filteredTransactions.size)}টি এন্ট্রি",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          LedgerFilter.entries.forEach { f ->
            FilterChip(
              selected = state.ledgerFilter == f,
              onClick = { onSelectLedgerFilter(f) },
              label = { Text(f.labelBn) },
            )
          }
        }
      }
    }

    if (state.filteredTransactions.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.AutoMirrored.Rounded.ReceiptLong,
          title = "এখনো কোনো হিসাব নেই",
          subtitle = "আজকের বাজার বিক্রি, স্টেশনারী বিক্রি, ডেলিভারি চার্জ বা খরচ যোগ করে দৈনন্দিন হিসাব শুরু করুন।",
          action = {
            Button(onClick = onAddIncome) {
              Text("প্রথম হিসাব যোগ করুন")
            }
          },
        )
      }
    } else {
      val todayStart = startOfDayMillis(0)
      val yesterdayStart = startOfDayMillis(-1)
      val groupedByDay = state.filteredTransactions.groupBy { tx ->
        Calendar.getInstance().apply {
          timeInMillis = tx.timestamp
          set(Calendar.HOUR_OF_DAY, 0)
          set(Calendar.MINUTE, 0)
          set(Calendar.SECOND, 0)
          set(Calendar.MILLISECOND, 0)
        }.timeInMillis
      }.entries.sortedByDescending { it.key }

      groupedByDay.forEach { (dayStart, dayTxs) ->
        val dayIncome = dayTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val dayExpense = dayTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val dayPrefix = when (dayStart) {
          todayStart -> "আজ • "
          yesterdayStart -> "গতকাল • "
          else -> ""
        }
        item(key = "header_$dayStart") {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "$dayPrefix${formatDateBn(dayStart)}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = "আয় ${formatTaka(dayIncome)}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = IncomeGreen,
                )
                Text(
                  text = "খরচ ${formatTaka(dayExpense)}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = ExpenseRed,
                )
              }
            }
          }
        }
        items(dayTxs, key = { it.id }) { tx ->
          AnimatedVisibility(visible = true) {
            TransactionRowCard(
              tx = tx,
              onEdit = { onEditTransaction(tx) },
              onDelete = { txPendingDelete = tx },
            )
          }
        }
      }
    }
  }

  txPendingDelete?.let { tx ->
    AlertDialog(
      onDismissRequest = { txPendingDelete = null },
      title = { Text("এন্ট্রি মুছে ফেলবেন?") },
      text = { Text("“${tx.title}” (${formatTaka(tx.amount)}) হিসাবটি স্থায়ীভাবে মুছে যাবে।") },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteTransaction(tx)
            txPendingDelete = null
          }
        ) {
          Text("মুছুন", color = ExpenseRed)
        }
      },
      dismissButton = {
        TextButton(onClick = { txPendingDelete = null }) { Text("না") }
      },
    )
  }
}

@Composable
private fun TransactionRowCard(
  tx: DailyTransaction,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val isIncome = tx.type == TransactionType.INCOME
  val accentColor = if (isIncome) IncomeGreen else ExpenseRed
  val bgTint = if (isIncome) IncomeGreenBg else ExpenseRedBg
  val unitBadgeBg = if (tx.shopUnit == ShopUnit.HASAN_STATIONERY) StationeryContainer else EmeraldContainer
  val unitBadgeFg = if (tx.shopUnit == ShopUnit.HASAN_STATIONERY) StationeryBlue else EmeraldPrimary

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onEdit),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(bgTint),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = when (tx.category) {
            TransactionCategory.DELIVERY_FEE, TransactionCategory.DELIVERY_COST -> Icons.Rounded.LocalShipping
            TransactionCategory.STATIONERY_SALE -> Icons.Rounded.MenuBook
            TransactionCategory.GROCERY_SALE -> Icons.Rounded.ShoppingBasket
            else -> if (isIncome) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown
          },
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = tx.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          StatusBadge(
            text = ShopUnit.labelBn(tx.shopUnit),
            backgroundColor = unitBadgeBg,
            contentColor = unitBadgeFg,
          )
          Text(
            text = "${PaymentMethod.labelBn(tx.paymentMethod)} • ${formatDateTimeBn(tx.timestamp)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (tx.note.isNotBlank()) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = tx.note,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      Spacer(modifier = Modifier.width(6.dp))
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = formatTaka(if (isIncome) tx.amount else -tx.amount, showSign = true),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = accentColor,
        )
        Row {
          IconButton(onClick = onEdit) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = "সম্পাদনা করুন",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(onClick = onDelete) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "মুছে ফেলুন",
              tint = ExpenseRed.copy(alpha = 0.8f),
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}
