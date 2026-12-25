package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CommunityPantry
import com.example.data.DonationChannel
import com.example.data.DonationRecord
import com.example.data.ShiftSignup
import com.example.data.UiState
import com.example.data.VolunteerShift
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge

@Composable
fun DonateHubScreen(
  donationsState: UiState<List<DonationRecord>>,
  shiftsState: UiState<List<VolunteerShift>>,
  mySignupsState: UiState<List<ShiftSignup>>,
  pantriesState: UiState<List<CommunityPantry>>,
  defaultDonorName: String,
  onSubmitDonation: (String, String, DonationChannel, Long, String, String) -> Unit,
  onToggleShift: (VolunteerShift, Boolean) -> Unit,
  onPledgePantry: (CommunityPantry, String, String) -> Unit,
) {
  var selectedSection by remember { mutableIntStateOf(0) }
  var showDonateDialog by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxSize()) {
    val options = listOf("Donation Hub", "Shifts & Pantries")
    SingleChoiceSegmentedButtonRow(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
      options.forEachIndexed { index, label ->
        SegmentedButton(
          selected = selectedSection == index,
          onClick = { selectedSection = index },
          shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
          modifier = Modifier.testTag("donate_hub_segment_$index"),
        ) {
          Text(label)
        }
      }
    }

    if (selectedSection == 1) {
      VolunteerScreen(
        shiftsState = shiftsState,
        mySignupsState = mySignupsState,
        pantriesState = pantriesState,
        onToggleShift = onToggleShift,
        onPledgePantry = onPledgePantry,
      )
    } else {
      val list = (donationsState as? UiState.Success)?.data.orEmpty()
      val totalPhp = remember(list) { list.sumOf { it.amountPhp } }

      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
      ) {
        item {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  Icons.Outlined.AccountBalanceWallet,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  "Transparent PH Shelter Giving",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
              Text(
                text = "₱$totalPhp",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "Logged across ${list.size} GCash, Maya, Bank Transfer & In-Kind pledges. Always verify recipient shelter credentials before sending funds.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Spacer(Modifier.height(4.dp))
              Button(
                onClick = { showDonateDialog = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("open_donate_dialog_button"),
              ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Log GCash / Maya / Bank Pledge")
              }
            }
          }
        }

        // Sample Local Payment Channels Guide
        item {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            PaymentChannelChip("GCash", "Instant e-Wallet", Modifier.weight(1f))
            PaymentChannelChip("Maya", "QR / Mobile", Modifier.weight(1f))
            PaymentChannelChip("InstaPay", "Bank Transfer", Modifier.weight(1f))
          }
        }

        item {
          SectionHeader(
            title = "Live Transparency Receipts",
            subtitle = "Community pledges synced in real time to shelter analytics",
          )
        }

        when (donationsState) {
          is UiState.Loading -> item { CircularProgressIndicator() }
          is UiState.Error -> item {
            EmptyStateCard(
              icon = Icons.Outlined.ReceiptLong,
              title = "Couldn't load donations",
              subtitle = donationsState.message,
            )
          }
          is UiState.Success -> {
            if (list.isEmpty()) {
              item {
                EmptyStateCard(
                  icon = Icons.Outlined.ReceiptLong,
                  title = "No pledges yet",
                  subtitle = "Be the first to support kapon, food, or vet recovery.",
                )
              }
            } else {
              items(list, key = { it.id }) { don ->
                DonationReceiptCard(don)
              }
            }
          }
        }

        item { Spacer(Modifier.height(12.dp)) }
      }
    }
  }

  if (showDonateDialog) {
    AddDonationDialog(
      defaultDonorName = defaultDonorName,
      onDismiss = { showDonateDialog = false },
      onSubmit = { donor, shelter, channel, amount, purpose, ref ->
        onSubmitDonation(donor, shelter, channel, amount, purpose, ref)
        showDonateDialog = false
      },
    )
  }
}

@Composable
private fun PaymentChannelChip(title: String, subtitle: String, modifier: Modifier = Modifier) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = MaterialTheme.shapes.medium,
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
      Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
private fun DonationReceiptCard(don: DonationRecord) {
  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    modifier = Modifier.fillMaxWidth().testTag("donation_card_${don.id}"),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        StatusBadge(
          label = DonationChannel.safeOf(don.channel).label,
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        Text(
          text = if (don.amountPhp > 0L) "₱${don.amountPhp}" else "In-Kind",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      Text(don.shelterName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      Text(don.purpose, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
      Text(
        "From: ${don.donorName} • Ref: ${don.referenceCode} • ${don.status}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun AddDonationDialog(
  defaultDonorName: String,
  onDismiss: () -> Unit,
  onSubmit: (String, String, DonationChannel, Long, String, String) -> Unit,
) {
  var donorName by remember { mutableStateOf(defaultDonorName) }
  var shelterName by remember { mutableStateOf("Bayanihan Animal Sanctuary") }
  var channel by remember { mutableStateOf(DonationChannel.GCASH) }
  var amountText by remember { mutableStateOf("500") }
  var purpose by remember { mutableStateOf("Low-cost kapon & dog kibble") }
  var refCode by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Log Donation Pledge") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          "Record your GCash, Maya, Bank Transfer, or In-Kind pledge reference for transparency. No live bank credentials are collected here.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
          DonationChannel.entries.forEach { ch ->
            FilterChip(
              selected = channel == ch,
              onClick = { channel = ch },
              label = { Text(ch.label, style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
        OutlinedTextField(
          value = shelterName,
          onValueChange = { shelterName = it.take(100) },
          label = { Text("Partner Shelter") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter(Char::isDigit).take(7) },
            label = { Text("Amount (₱)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("donation_amount_input"),
          )
          OutlinedTextField(
            value = refCode,
            onValueChange = { refCode = it.take(60) },
            label = { Text("Ref # (optional)") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        OutlinedTextField(
          value = purpose,
          onValueChange = { purpose = it.take(160) },
          label = { Text("Purpose (e.g. Kapon, Food)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = donorName,
          onValueChange = { donorName = it.take(80) },
          label = { Text("Display name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSubmit(
            donorName.trim().ifBlank { "Community Donor" },
            shelterName.trim().ifBlank { "Bayanihan Animal Sanctuary" },
            channel,
            amountText.toLongOrNull() ?: 0L,
            purpose.trim().ifBlank { "Rescue & vet support" },
            refCode.trim().ifBlank { "${channel.name.take(2)}-${System.currentTimeMillis() % 100000}" },
          )
        },
        modifier = Modifier.testTag("submit_donation_button"),
      ) {
        Text("Log Receipt")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
