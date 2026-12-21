package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DeliveryAreaRate
import com.example.ui.formatTaka
import com.example.ui.shareText
import com.example.ui.toBnDigits
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary

@Composable
fun DeliveryRateChartDialog(
  areaRates: List<DeliveryAreaRate>,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var selectedArea by remember(areaRates) { mutableStateOf(areaRates.firstOrNull()) }
  var customWeightText by remember { mutableStateOf("5") }
  val customWeight = customWeightText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 5.0
  val area = selectedArea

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
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "ডেলিভারি চার্জ রেট চার্ট",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "প্রথম ৫ কেজি + অতিরিক্ত প্রতি কেজি হার",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন")
          }
        }

        if (area != null) {
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            areaRates.forEach { r ->
              FilterChip(
                selected = area.id == r.id && area.areaName == r.areaName,
                onClick = { selectedArea = r },
                label = { Text(r.areaName) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = EmeraldPrimary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          // Highlight Summary Strip matching the PDF header box
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = AmberContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text("প্রথম ৫ কেজির খরচ", style = MaterialTheme.typography.labelSmall, color = AmberSecondary)
                Text(
                  text = formatTaka(area.defaultCharge),
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = AmberSecondary,
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text("অতিরিক্ত প্রতি কেজি", style = MaterialTheme.typography.labelSmall, color = AmberSecondary)
                Text(
                  text = formatTaka(area.extraPerKgCharge),
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = AmberSecondary,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          // Instant Custom Weight Calculator
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedTextField(
              value = customWeightText,
              onValueChange = { customWeightText = it.filter { ch -> ch.isDigit() || ch == '.' } },
              label = { Text("ওজন লিখুন (কেজি)") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("rate_chart_weight_input"),
            )
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = EmeraldContainer,
              modifier = Modifier.weight(1f),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text("মোট ডেলিভারি চার্জ", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                Text(
                  text = formatTaka(area.calculateCharge(customWeight)),
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = EmeraldPrimary,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
          // Exact 5 kg - 15 kg Table matching the PDF
          Surface(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(AmberContainer.copy(alpha = 0.7f))
                  .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text("বাজারের ওজন", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text("বাড়িতে পৌঁছে দেওয়ার খরচ", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
              }
              (5..15).forEachIndexed { idx, kg ->
                val isEven = idx % 2 == 1
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(
                      if (isEven) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                      else MaterialTheme.colorScheme.surface
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text("${kg.toString().toBnDigits()} কেজি", style = MaterialTheme.typography.bodyMedium)
                  Text(
                    text = formatTaka(area.calculateCharge(kg.toDouble())),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldPrimary,
                  )
                }
                if (kg < 15) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "হিসাবের নিয়ম: প্রথম ৫ কেজির নির্ধারিত খরচের পর অতিরিক্ত প্রতি কেজিতে ওই এলাকার প্রতি-কেজি হার যোগ হবে।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Spacer(modifier = Modifier.height(14.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = onDismiss,
              modifier = Modifier.weight(1f).height(48.dp),
            ) {
              Text("বন্ধ করুন")
            }
            Button(
              onClick = {
                val msg = buildString {
                  appendLine("🚚 বাড়ির বাজার অনলাইন শপ")
                  appendLine("📍 এলাকা: ${area.areaName}")
                  appendLine("━━━━━━━━━━━━━━━━━━")
                  appendLine("• প্রথম ৫ কেজির খরচ: ${formatTaka(area.defaultCharge)}")
                  appendLine("• অতিরিক্ত প্রতি কেজি: ${formatTaka(area.extraPerKgCharge)}")
                  appendLine("")
                  (5..15).forEach { kg ->
                    appendLine("${kg.toString().toBnDigits()} কেজি → ${formatTaka(area.calculateCharge(kg.toDouble()))}")
                  }
                  appendLine("━━━━━━━━━━━━━━━━━━")
                  appendLine("অর্ডার: 01360014214 (কল/WhatsApp/Imo)")
                }
                shareText(context, "${area.areaName} ডেলিভারি চার্জ তালিকা", msg)
              },
              modifier = Modifier.weight(1f).height(48.dp),
            ) {
              Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("শেয়ার করুন")
            }
          }
        }
      }
    }
  }
}
