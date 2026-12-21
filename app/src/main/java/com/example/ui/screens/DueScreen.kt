package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.CustomerDue
import com.example.data.DuePayment
import com.example.data.DuePaymentType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.formatCountBn
import com.example.ui.formatDateTimeBn
import com.example.ui.formatTaka
import com.example.ui.openDialer
import com.example.ui.openWhatsApp
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.ExpenseRedBg
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.IncomeGreenBg
import com.example.ui.theme.WhatsAppGreen

@Composable
fun DueScreen(
  customers: List<CustomerDue>,
  allPayments: List<DuePayment>,
  searchQuery: String,
  onSearchChange: (String) -> Unit,
  onAddCustomer: () -> Unit,
  onEditCustomer: (CustomerDue) -> Unit,
  onAddDueAmount: (CustomerDue) -> Unit,
  onCollectPayment: (CustomerDue) -> Unit,
  onDeleteCustomer: (CustomerDue) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val totalDue = remember(customers) { customers.sumOf { it.totalDue } }
  val activeDebtors = remember(customers) { customers.count { it.totalDue > 0.0 } }
  var customerForHistory by remember { mutableStateOf<CustomerDue?>(null) }
  var customerPendingDelete by remember { mutableStateOf<CustomerDue?>(null) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Total Due Hero Card
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.linearGradient(
                listOf(Color(0xFF7F1D1D), Color(0xFFB91C1C), Color(0xFFD97706))
              )
            )
            .padding(20.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = "মোট পাওনা বাকি (বাকির খাতা)",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.88f),
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = formatTaka(totalDue),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "বাকি গ্রাহক: ${formatCountBn(activeDebtors)} জন • মোট তালিকা: ${formatCountBn(customers.size)} জন",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.86f),
              )
            }
            Box(
              modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.AccountBalanceWallet,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(30.dp),
              )
            }
          }
        }
      }
    }

    // Search
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        placeholder = { Text("গ্রাহকের নাম, এলাকা বা ফোন নম্বর...") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "খুঁজুন") },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchChange("") }) {
              Icon(Icons.Rounded.Close, contentDescription = "পরিষ্কার করুন")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("due_search_input"),
      )
    }

    if (customers.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Rounded.PersonAdd,
          title = "বাকির খাতা খালি আছে",
          subtitle = "নিয়মিত গ্রাহকদের বাকি ও আদায়ের হিসাব রাখতে নতুন গ্রাহক যোগ করুন।",
          action = {
            Button(onClick = onAddCustomer) {
              Text("প্রথম গ্রাহক যোগ করুন")
            }
          },
        )
      }
    } else {
      items(customers, key = { it.id }) { customer ->
        CustomerDueCard(
          customer = customer,
          onCall = { openDialer(context, customer.phone) },
          onWhatsApp = {
            val msg = "আসসালামু আলাইকুম ${customer.name}, বাড়ির বাজার অনলাইন শপ ও হাসান স্টেশনারীতে আপনার বর্তমান বকেয়া ${formatTaka(customer.totalDue)}। সুবিধামতো পরিশোধ করার অনুরোধ রইল। ধন্যবাদ!"
            openWhatsApp(context, customer.phone, msg)
          },
          onAddDue = { onAddDueAmount(customer) },
          onCollect = { onCollectPayment(customer) },
          onHistory = { customerForHistory = customer },
          onEdit = { onEditCustomer(customer) },
          onDelete = { customerPendingDelete = customer },
        )
      }
    }
  }

  customerForHistory?.let { customer ->
    val history = remember(allPayments, customer.id) {
      allPayments.filter { it.customerId == customer.id }
    }
    Dialog(onDismissRequest = { customerForHistory = null }) {
      Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.padding(20.dp)) {
          Text("${customer.name} — লেনদেন ইতিহাস", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text(
            text = "বর্তমান বাকি: ${formatTaka(customer.totalDue)}",
            style = MaterialTheme.typography.bodySmall,
            color = if (customer.totalDue > 0) ExpenseRed else IncomeGreen,
          )
          Spacer(modifier = Modifier.height(12.dp))
          if (history.isEmpty()) {
            Text("কোনো লেনদেন পাওয়া যায়নি।", style = MaterialTheme.typography.bodyMedium)
          } else {
            history.take(15).forEachIndexed { idx, p ->
              val isCollect = p.type == DuePaymentType.COLLECT
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = if (isCollect) "আদায়" else "বাকি যোগ",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isCollect) IncomeGreen else ExpenseRed,
                  )
                  Text(
                    text = buildString {
                      append(formatDateTimeBn(p.timestamp))
                      if (p.note.isNotBlank()) append(" • ${p.note}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Text(
                  text = formatTaka(p.amount),
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (isCollect) IncomeGreen else ExpenseRed,
                )
              }
              if (idx < history.lastIndex && idx < 14) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              }
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
          OutlinedButton(
            onClick = { customerForHistory = null },
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Text("বন্ধ করুন")
          }
        }
      }
    }
  }

  customerPendingDelete?.let { customer ->
    AlertDialog(
      onDismissRequest = { customerPendingDelete = null },
      title = { Text("গ্রাহক মুছে ফেলবেন?") },
      text = { Text("${customer.name} এবং তার সব লেনদেন ইতিহাস মুছে যাবে।") },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteCustomer(customer)
            customerPendingDelete = null
          }
        ) {
          Text("মুছুন", color = ExpenseRed)
        }
      },
      dismissButton = {
        TextButton(onClick = { customerPendingDelete = null }) { Text("না") }
      },
    )
  }
}

@Composable
private fun CustomerDueCard(
  customer: CustomerDue,
  onCall: () -> Unit,
  onWhatsApp: () -> Unit,
  onAddDue: () -> Unit,
  onCollect: () -> Unit,
  onHistory: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onHistory),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    shadowElevation = 2.dp,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = customer.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = buildString {
              if (customer.area.isNotBlank()) append(customer.area)
              if (customer.phone.isNotBlank()) {
                if (isNotEmpty()) append(" • ")
                append(customer.phone)
              }
            }.ifBlank { "ঠিকানা যোগ করা হয়নি" },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "আপডেট: ${formatDateTimeBn(customer.updatedAt)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        StatusBadge(
          text = if (customer.totalDue > 0) "বাকি ${formatTaka(customer.totalDue)}" else "পরিশোধিত",
          backgroundColor = if (customer.totalDue > 0) ExpenseRedBg else IncomeGreenBg,
          contentColor = if (customer.totalDue > 0) ExpenseRed else IncomeGreen,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilledTonalButton(
          onClick = onAddDue,
          modifier = Modifier.weight(1f).height(44.dp),
          contentPadding = PaddingValues(horizontal = 8.dp),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("বাকি যোগ", style = MaterialTheme.typography.labelMedium)
        }
        Button(
          onClick = onCollect,
          colors = ButtonDefaults.buttonColors(containerColor = IncomeGreen),
          modifier = Modifier.weight(1f).height(44.dp),
          contentPadding = PaddingValues(horizontal = 8.dp),
        ) {
          Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("টাকা আদায়", style = MaterialTheme.typography.labelMedium)
        }
      }

      Spacer(modifier = Modifier.height(4.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        IconButton(onClick = onHistory) {
          Icon(Icons.Rounded.History, contentDescription = "লেনদেন ইতিহাস", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        }
        IconButton(onClick = onCall) {
          Icon(Icons.Rounded.Call, contentDescription = "কল করুন", tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
        }
        IconButton(onClick = onWhatsApp) {
          Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp রিমাইন্ডার", tint = WhatsAppGreen, modifier = Modifier.size(20.dp))
        }
        IconButton(onClick = onEdit) {
          Icon(Icons.Rounded.Edit, contentDescription = "সম্পাদনা", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
        }
        IconButton(onClick = onDelete) {
          Icon(Icons.Rounded.DeleteOutline, contentDescription = "মুছুন", tint = ExpenseRed.copy(alpha = 0.8f), modifier = Modifier.size(19.dp))
        }
      }
    }
  }
}
