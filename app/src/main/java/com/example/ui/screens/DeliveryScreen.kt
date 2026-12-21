package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PostAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.DeliveryOrder
import com.example.data.OrderSource
import com.example.data.OrderStatus
import com.example.data.ShopUnit
import com.example.ui.DeliveryUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricMiniCard
import com.example.ui.components.StatusBadge
import com.example.ui.formatCountBn
import com.example.ui.formatDateTimeBn
import com.example.ui.formatTaka
import com.example.ui.openDialer
import com.example.ui.openWhatsApp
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
import com.example.ui.theme.WhatsAppGreen

@Composable
fun DeliveryScreen(
  state: DeliveryUiState,
  onStatusFilterChange: (String) -> Unit,
  onSearchChange: (String) -> Unit,
  onAddOrder: () -> Unit,
  onEditOrder: (DeliveryOrder) -> Unit,
  onAdvanceStatus: (DeliveryOrder, String) -> Unit,
  onSyncToLedger: (DeliveryOrder) -> Unit,
  onDeleteOrder: (DeliveryOrder) -> Unit,
  onOpenRateChart: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var orderPendingDelete by remember { mutableStateOf<DeliveryOrder?>(null) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Delivery Banner
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
          Image(
            painter = painterResource(id = R.drawable.img_delivery_banner),
            contentDescription = "হোম ডেলিভারি ব্যানার",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.horizontalGradient(
                  listOf(Color(0xE0073E2D), Color(0xA60B6E4F), Color(0x220B6E4F))
                )
              )
          )
          Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = "হোম ডেলিভারি ও চার্জ হিসাব",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
              Text(
                text = "রান্ধুনীবাড়ী ও আশেপাশের ৯+ এলাকায় দ্রুত ডেলিভারি ট্র্যাকিং",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f),
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Bottom,
            ) {
              Column {
                Text(
                  text = "নিট ডেলিভারি লাভ",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White.copy(alpha = 0.85f),
                )
                Text(
                  text = formatTaka(state.netDeliveryProfit, showSign = state.netDeliveryProfit > 0),
                  style = MaterialTheme.typography.headlineMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFFE599),
                )
              }
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFFFFD166),
                modifier = Modifier
                  .clip(RoundedCornerShape(999.dp))
                  .clickable(onClick = onOpenRateChart)
                  .testTag("delivery_rate_chart_button"),
              ) {
                Text(
                  text = "চার্জ তালিকা (৫-১৫ কেজি)",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF3E2200),
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
              }
            }
          }
        }
      }
    }

    // Order Counter Strip (matching user's screenshot: আজকের অর্ডার | এ মাসের অর্ডার | মোট অর্ডার)
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OrderCountPill(
          label = "আজকের অর্ডার",
          count = state.todayOrders,
          modifier = Modifier.weight(1f),
        )
        OrderCountPill(
          label = "এ মাসের অর্ডার",
          count = state.monthOrders,
          modifier = Modifier.weight(1f),
        )
        OrderCountPill(
          label = "মোট অর্ডার",
          count = state.totalOrders,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Delivery Metrics
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MetricMiniCard(
          label = "ডেলিভারি চার্জ আয়",
          value = formatTaka(state.totalDeliveryCharge),
          icon = Icons.Rounded.LocalShipping,
          containerColor = EmeraldContainer,
          contentColor = EmeraldPrimary,
          modifier = Modifier.weight(1f),
        )
        MetricMiniCard(
          label = "রাইডার/যাতায়াত খরচ",
          value = formatTaka(state.totalDeliveryCost),
          icon = Icons.Rounded.AccountBalanceWallet,
          containerColor = AmberContainer,
          contentColor = AmberSecondary,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Search
    item {
      OutlinedTextField(
        value = state.searchQuery,
        onValueChange = onSearchChange,
        placeholder = { Text("গ্রাহক, এলাকা, লোকেশন কোড বা নম্বর...") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "খুঁজুন") },
        trailingIcon = {
          if (state.searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchChange("") }) {
              Icon(Icons.Rounded.Close, contentDescription = "পরিষ্কার করুন")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("delivery_search_input"),
      )
    }

    // Status Filters
    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = state.statusFilter == "ALL",
          onClick = { onStatusFilterChange("ALL") },
          label = { Text("সব (${formatCountBn(state.totalOrders)})") },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
          ),
        )
        OrderStatus.all.forEach { st ->
          FilterChip(
            selected = state.statusFilter == st,
            onClick = { onStatusFilterChange(st) },
            label = { Text(OrderStatus.labelBn(st)) },
          )
        }
      }
    }

    if (state.filteredOrders.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Rounded.LocalShipping,
          title = "কোনো ডেলিভারি অর্ডার পাওয়া যায়নি",
          subtitle = "নতুন অর্ডার যোগ করলে এলাকা অনুযায়ী ডেলিভারি চার্জ ও রাইডার খরচ স্বয়ংক্রিয়ভাবে হিসাব হবে।",
          action = {
            Button(onClick = onAddOrder) {
              Text("নতুন অর্ডার যোগ করুন")
            }
          },
        )
      }
    } else {
      items(state.filteredOrders, key = { it.id }) { order ->
        DeliveryOrderCard(
          order = order,
          onCall = { openDialer(context, order.customerPhone) },
          onWhatsApp = {
            val msg = "আসসালামু আলাইকুম ${order.customerName}, আপনার অর্ডার (${order.orderCode}) — মোট বিল ${formatTaka(order.totalBill)} (ডেলিভারি চার্জ ${formatTaka(order.deliveryCharge)} সহ)। স্ট্যাটাস: ${OrderStatus.labelBn(order.status)}। ধন্যবাদ — বাড়ির বাজার অনলাইন শপ।"
            openWhatsApp(context, order.customerPhone, msg)
          },
          onEdit = { onEditOrder(order) },
          onDelete = { orderPendingDelete = order },
          onNextStatus = {
            val next = OrderStatus.next(order.status)
            onAdvanceStatus(order, next)
          },
          onSyncLedger = { onSyncToLedger(order) },
        )
      }
    }
  }

  orderPendingDelete?.let { order ->
    AlertDialog(
      onDismissRequest = { orderPendingDelete = null },
      title = { Text("অর্ডার মুছে ফেলবেন?") },
      text = { Text("${order.orderCode} — ${order.customerName} (${formatTaka(order.totalBill)}) মুছে যাবে।") },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteOrder(order)
            orderPendingDelete = null
          }
        ) {
          Text("মুছুন", color = ExpenseRed)
        }
      },
      dismissButton = {
        TextButton(onClick = { orderPendingDelete = null }) { Text("না") }
      },
    )
  }
}

@Composable
private fun DeliveryOrderCard(
  order: DeliveryOrder,
  onCall: () -> Unit,
  onWhatsApp: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onNextStatus: () -> Unit,
  onSyncLedger: () -> Unit,
) {
  val (statusBg, statusFg) = when (order.status) {
    OrderStatus.DELIVERED -> IncomeGreenBg to IncomeGreen
    OrderStatus.CANCELLED -> ExpenseRedBg to ExpenseRed
    OrderStatus.OUT_FOR_DELIVERY -> StationeryContainer to StationeryBlue
    OrderStatus.PACKING -> AmberContainer to AmberSecondary
    else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
  }

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onEdit),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    shadowElevation = 2.dp,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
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
          StatusBadge(
            text = order.orderCode,
            backgroundColor = EmeraldContainer,
            contentColor = EmeraldPrimary,
          )
          StatusBadge(
            text = OrderSource.labelBn(order.orderSource),
            backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          StatusBadge(
            text = "${if (order.weightKg % 1.0 == 0.0) order.weightKg.toInt().toString() else order.weightKg.toString()} কেজি",
            backgroundColor = AmberContainer,
            contentColor = AmberSecondary,
          )
          if (order.syncedToLedger) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = "হিসাবে যুক্ত",
              tint = IncomeGreen,
              modifier = Modifier.size(18.dp),
            )
          }
        }
        StatusBadge(
          text = OrderStatus.labelBn(order.status),
          backgroundColor = statusBg,
          contentColor = statusFg,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = order.customerName,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.LocationOn,
          contentDescription = null,
          tint = AmberSecondary,
          modifier = Modifier.size(15.dp),
        )
        Text(
          text = buildString {
            append(order.area)
            if (order.locationCode.isNotBlank()) append(" • কোড: ${order.locationCode}")
            if (order.addressDetail.isNotBlank()) append(" • ${order.addressDetail}")
          },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "${ShopUnit.labelBn(order.shopUnit)}: ${order.itemsSummary}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = formatDateTimeBn(order.timestamp) +
          if (order.deliveryPerson.isNotBlank()) " • রাইডার: ${order.deliveryPerson}" else "",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(10.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        BillColumn(
          label = if (order.purchaseAmount > 0.0) "বিক্রয় (ক্রয় ${formatTaka(order.purchaseAmount)})" else "পণ্য মূল্য",
          value = formatTaka(order.productAmount),
        )
        BillColumn(label = "ডেলিভারি চার্জ", value = formatTaka(order.deliveryCharge), valueColor = AmberSecondary)
        BillColumn(
          label = if (order.purchaseAmount > 0.0) "মোট লাভ" else "ডেলিভারি লাভ",
          value = formatTaka(order.totalProfit, showSign = order.totalProfit > 0),
          valueColor = if (order.totalProfit >= 0) IncomeGreen else ExpenseRed,
        )
        BillColumn(
          label = if (order.dueAmount > 0) "বাকি" else "মোট বিল",
          value = if (order.dueAmount > 0) formatTaka(order.dueAmount) else formatTaka(order.totalBill),
          valueColor = if (order.dueAmount > 0) ExpenseRed else MaterialTheme.colorScheme.primary,
          alignEnd = true,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row {
          IconButton(onClick = onCall) {
            Icon(Icons.Rounded.Call, contentDescription = "কল করুন", tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
          }
          IconButton(onClick = onWhatsApp) {
            Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp বার্তা", tint = WhatsAppGreen, modifier = Modifier.size(20.dp))
          }
          IconButton(onClick = onEdit) {
            Icon(Icons.Rounded.Edit, contentDescription = "সম্পাদনা", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
          }
          IconButton(onClick = onDelete) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = "মুছুন", tint = ExpenseRed.copy(alpha = 0.8f), modifier = Modifier.size(19.dp))
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          if (order.status != OrderStatus.DELIVERED && order.status != OrderStatus.CANCELLED) {
            FilledTonalButton(
              onClick = onNextStatus,
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            ) {
              Text(
                text = when (order.status) {
                  OrderStatus.PENDING -> "প্যাকিং"
                  OrderStatus.PACKING -> "পাঠান"
                  else -> "সম্পন্ন"
                },
                style = MaterialTheme.typography.labelMedium,
              )
            }
          }
          if (!order.syncedToLedger && order.status != OrderStatus.CANCELLED) {
            Button(
              onClick = onSyncLedger,
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Icon(Icons.Rounded.PostAdd, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("হিসাবে তুলুন", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BillColumn(
  label: String,
  value: String,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
  alignEnd: Boolean = false,
) {
  Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
      color = valueColor,
    )
  }
}

@Composable
private fun OrderCountPill(
  label: String,
  count: Int,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = formatCountBn(count),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
