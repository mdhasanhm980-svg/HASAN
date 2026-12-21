package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeliveryAreaRate
import com.example.data.ShopProfile
import com.example.ui.components.SectionHeader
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
import com.example.ui.theme.StationeryBlue
import com.example.ui.theme.StationeryContainer
import com.example.ui.theme.WhatsAppGreen

@Composable
fun BackupProfileScreen(
  profile: ShopProfile,
  areaRates: List<DeliveryAreaRate>,
  transactionCount: Int,
  orderCount: Int,
  customerCount: Int,
  hasInternalBackup: Boolean,
  isBusy: Boolean,
  onOneClickSaveToFile: () -> Unit,
  onQuickInternalBackup: () -> Unit,
  onOneClickRestoreFromFile: () -> Unit,
  onQuickRestoreFromSnapshot: () -> Unit,
  onShareBackupFile: () -> Unit,
  onAddArea: () -> Unit,
  onEditArea: (DeliveryAreaRate) -> Unit,
  onDeleteArea: (DeliveryAreaRate) -> Unit,
  onOpenRateChart: () -> Unit,
  onEditProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var areaPendingDelete by remember { mutableStateOf<DeliveryAreaRate?>(null) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 1-Click Backup & Restore Hero Card
    item {
      Surface(
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                Brush.linearGradient(
                  listOf(Color(0xFF0A2A4A), Color(0xFF0B6E4F))
                )
              )
              .padding(20.dp),
          ) {
            Column {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CloudDone,
                  contentDescription = null,
                  tint = Color(0xFFA7F3D0),
                  modifier = Modifier.size(30.dp),
                )
                Column {
                  Text(
                    text = "এক-ক্লিকে ব্যাকআপ ও রিস্টোর",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                  )
                  Text(
                    text = "সব হিসাব, ডেলিভারি ও বাকি একটি JSON ফাইলে সুরক্ষিত রাখুন",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.86f),
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                BackupCountChip(label = "হিসাব", value = formatCountBn(transactionCount), modifier = Modifier.weight(1f))
                BackupCountChip(label = "অর্ডার", value = formatCountBn(orderCount), modifier = Modifier.weight(1f))
                BackupCountChip(label = "বাকি গ্রাহক", value = formatCountBn(customerCount), modifier = Modifier.weight(1f))
              }

              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = if (profile.lastBackupAt != null) {
                  "সর্বশেষ ব্যাকআপ: ${formatDateTimeBn(profile.lastBackupAt)}" +
                    if (profile.lastBackupFileName.isNotBlank()) " (${profile.lastBackupFileName})" else ""
                } else {
                  "এখনো কোনো ব্যাকআপ নেওয়া হয়নি — এখনই ১টি ফাইল সেভ করুন।"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFFFE599),
              )
            }
          }

          if (isBusy) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
          }

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(MaterialTheme.colorScheme.surface)
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            // Primary 1-Click Backup to single file
            Button(
              onClick = onOneClickSaveToFile,
              enabled = !isBusy,
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("backup_save_file_button"),
              shape = RoundedCornerShape(14.dp),
            ) {
              Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("এক ক্লিকে ব্যাকআপ ফাইল সেভ করুন", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }

            // Primary 1-Click Restore from single file
            OutlinedButton(
              onClick = onOneClickRestoreFromFile,
              enabled = !isBusy,
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("backup_restore_file_button"),
              shape = RoundedCornerShape(14.dp),
            ) {
              Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("ফাইল থেকে ব্যাকআপ ফিরিয়ে আনুন", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }

            // Secondary instant snapshot & share
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilledTonalButton(
                onClick = onQuickInternalBackup,
                enabled = !isBusy,
                modifier = Modifier.weight(1f).height(48.dp).testTag("backup_quick_snapshot_button"),
                shape = RoundedCornerShape(12.dp),
              ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("কুইক ব্যাকআপ", style = MaterialTheme.typography.labelLarge)
              }
              FilledTonalButton(
                onClick = onShareBackupFile,
                enabled = !isBusy,
                colors = ButtonDefaults.filledTonalButtonColors(
                  containerColor = StationeryContainer,
                  contentColor = StationeryBlue,
                ),
                modifier = Modifier.weight(1f).height(48.dp).testTag("backup_share_file_button"),
                shape = RoundedCornerShape(12.dp),
              ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("শেয়ার করুন", style = MaterialTheme.typography.labelLarge)
              }
            }

            if (hasInternalBackup) {
              TextButton(
                onClick = onQuickRestoreFromSnapshot,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("backup_quick_restore_button"),
              ) {
                Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("শেষ সংরক্ষিত ব্যাকআপ থেকে ১-ক্লিকে রিস্টোর করুন")
              }
            }
          }
        }
      }
    }

    // Shop Profile Card with Official Barir Bazar Logo
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.size(62.dp),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.img_barir_bazar_logo),
                  contentDescription = "বাড়ির বাজার অনলাইন শপের লোগো",
                  contentScale = ContentScale.Fit,
                  modifier = Modifier.padding(4.dp).fillMaxSize(),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = profile.shopName,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "প্রোপ্রাইটর: ${profile.proprietorName}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            IconButton(onClick = onEditProfile) {
              Icon(Icons.Rounded.Edit, contentDescription = "প্রতিষ্ঠানের তথ্য সম্পাদনা")
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Spacer(modifier = Modifier.height(10.dp))

          ProfileInfoRow(Icons.Rounded.LocationOn, "ঠিকানা", profile.address)
          Spacer(modifier = Modifier.height(6.dp))
          ProfileInfoRow(Icons.Rounded.Call, "প্রধান (কল/WhatsApp/Imo)", profile.primaryPhone)
          Spacer(modifier = Modifier.height(6.dp))
          ProfileInfoRow(Icons.Rounded.Person, "বিকল্প নম্বর", profile.altPhone)
          Spacer(modifier = Modifier.height(6.dp))
          ProfileInfoRow(Icons.Rounded.Public, "ফেসবুক পেজ", profile.facebookPage)

          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { openDialer(context, profile.primaryPhone) },
              modifier = Modifier.weight(1f).height(46.dp),
            ) {
              Icon(Icons.Rounded.Call, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("কল")
            }
            OutlinedButton(
              onClick = { openWhatsApp(context, profile.primaryPhone, "আসসালামু আলাইকুম, বাড়ির বাজার অনলাইন শপ!") },
              modifier = Modifier.weight(1f).height(46.dp),
            ) {
              Icon(Icons.Rounded.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("WhatsApp")
            }
          }
        }
      }
    }

    // Delivery Areas & Charge Rates Header
    item {
      SectionHeader(
        title = "ডেলিভারি এলাকা ও চার্জ (${formatCountBn(areaRates.size)})",
        trailing = {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(
              onClick = onOpenRateChart,
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Text("চার্ট", style = MaterialTheme.typography.labelMedium)
            }
            FilledTonalButton(
              onClick = onAddArea,
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("যোগ", style = MaterialTheme.typography.labelMedium)
            }
          }
        },
      )
    }

    items(areaRates, key = { it.id }) { rate ->
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = rate.areaName,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              StatusBadge(
                text = "৫ কেজি: ${formatTaka(rate.defaultCharge)}",
                backgroundColor = EmeraldContainer,
                contentColor = EmeraldPrimary,
              )
              StatusBadge(
                text = "+কেজি: ${formatTaka(rate.extraPerKgCharge)}",
                backgroundColor = AmberContainer,
                contentColor = AmberSecondary,
              )
              StatusBadge(
                text = "খরচ: ${formatTaka(rate.defaultRiderCost)}",
                backgroundColor = StationeryContainer,
                contentColor = StationeryBlue,
              )
            }
          }
          Row {
            IconButton(onClick = { onEditArea(rate) }) {
              Icon(Icons.Rounded.Edit, contentDescription = "সম্পাদনা", modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = { areaPendingDelete = rate }) {
              Icon(Icons.Rounded.DeleteOutline, contentDescription = "মুছুন", tint = ExpenseRed.copy(alpha = 0.8f), modifier = Modifier.size(19.dp))
            }
          }
        }
      }
    }
  }

  areaPendingDelete?.let { rate ->
    AlertDialog(
      onDismissRequest = { areaPendingDelete = null },
      title = { Text("এলাকা মুছে ফেলবেন?") },
      text = { Text("“${rate.areaName}” তালিকা থেকে মুছে যাবে।") },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteArea(rate)
            areaPendingDelete = null
          }
        ) {
          Text("মুছুন", color = ExpenseRed)
        }
      },
      dismissButton = {
        TextButton(onClick = { areaPendingDelete = null }) { Text("না") }
      },
    )
  }
}

@Composable
private fun BackupCountChip(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = Color.White.copy(alpha = 0.14f),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
      Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.82f))
    }
  }
}

@Composable
private fun ProfileInfoRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  value: String,
) {
  Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = EmeraldPrimary,
      modifier = Modifier.padding(top = 2.dp).size(18.dp),
    )
    Column {
      Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
  }
}
