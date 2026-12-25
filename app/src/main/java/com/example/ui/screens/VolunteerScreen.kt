package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CommunityPantry
import com.example.data.ShiftCategory
import com.example.data.ShiftSignup
import com.example.data.UiState
import com.example.data.VolunteerShift
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.VerifiedShelterBadge

@Composable
fun VolunteerScreen(
  shiftsState: UiState<List<VolunteerShift>>,
  mySignupsState: UiState<List<ShiftSignup>>,
  pantriesState: UiState<List<CommunityPantry>>,
  onToggleShift: (VolunteerShift, Boolean) -> Unit,
  onPledgePantry: (CommunityPantry, String, String) -> Unit,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var pledgingPantry by remember { mutableStateOf<CommunityPantry?>(null) }

  val joinedShiftIds = remember(mySignupsState) {
    (mySignupsState as? UiState.Success)?.data?.map { it.shiftId }?.toSet().orEmpty()
  }

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(172.dp)
          .clip(MaterialTheme.shapes.extraLarge),
      ) {
        LocalDrawableImage(
          resId = R.drawable.img_volunteer_pantry_1798126905318,
          contentDescription = "Barangay community pet pantry station in the Philippines",
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .matchParentSize()
            .background(
              Brush.verticalGradient(
                listOf(Color.Black.copy(alpha = 0.2f), Color(0xFF0A2E23).copy(alpha = 0.85f))
              )
            )
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(18.dp),
        ) {
          Text(
            text = "Bayanihan Hub",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
          )
          Text(
            text = "Join barangay rescue shifts or stock a neighborhood pet pantry.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.92f),
          )
        }
      }
    }

    item {
      val options = listOf("Volunteer Shifts", "Pet Pantries")
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, label ->
          SegmentedButton(
            selected = selectedTab == index,
            onClick = { selectedTab = index },
            shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
            modifier = Modifier.testTag("volunteer_segment_$index"),
          ) {
            Text(label)
          }
        }
      }
    }

    if (selectedTab == 0) {
      item {
        SectionHeader(
          title = "Upcoming Rescue & Care Shifts",
          subtitle = "Live slot counts update immediately when volunteers join",
        )
      }
      when (shiftsState) {
        is UiState.Loading -> item {
          Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        }
        is UiState.Error -> item {
          EmptyStateCard(
            icon = Icons.Rounded.VolunteerActivism,
            title = "Couldn't load shifts",
            subtitle = shiftsState.message,
          )
        }
        is UiState.Success -> {
          if (shiftsState.data.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Rounded.VolunteerActivism,
                title = "No shifts scheduled yet",
                subtitle = "Partner shelters will post feeding and kapon drives here.",
              )
            }
          } else {
            items(shiftsState.data, key = { it.id }) { shift ->
              val isJoined = shift.id in joinedShiftIds
              ShiftCard(
                shift = shift,
                isJoined = isJoined,
                onToggle = { onToggleShift(shift, isJoined) },
              )
            }
          }
        }
      }
    } else {
      item {
        SectionHeader(
          title = "Community Pet Pantries",
          subtitle = "Verified barangay stations tracking food & supply levels live",
        )
      }
      when (pantriesState) {
        is UiState.Loading -> item {
          Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        }
        is UiState.Error -> item {
          EmptyStateCard(
            icon = Icons.Outlined.Inventory2,
            title = "Couldn't load pantries",
            subtitle = pantriesState.message,
          )
        }
        is UiState.Success -> {
          if (pantriesState.data.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Outlined.Inventory2,
                title = "No community pantries listed",
                subtitle = "Check back as local barangays verify drop-off stations.",
              )
            }
          } else {
            items(pantriesState.data, key = { it.id }) { pantry ->
              PantryCard(
                pantry = pantry,
                onPledge = { pledgingPantry = pantry },
              )
            }
          }
        }
      }
    }

    item { Spacer(Modifier.height(16.dp)) }
  }

  pledgingPantry?.let { pantry ->
    PledgeSuppliesSheet(
      pantry = pantry,
      onDismiss = { pledgingPantry = null },
      onSubmit = { items, qty ->
        onPledgePantry(pantry, items, qty)
        pledgingPantry = null
      },
    )
  }
}

@Composable
private fun ShiftCard(
  shift: VolunteerShift,
  isJoined: Boolean,
  onToggle: () -> Unit,
) {
  val progress = if (shift.maxSlots > 0L) {
    (shift.filledSlots.toFloat() / shift.maxSlots.toFloat()).coerceIn(0f, 1f)
  } else 0f
  val isFull = shift.filledSlots >= shift.maxSlots && !isJoined

  ElevatedCard(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.elevatedCardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("shift_card_${shift.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        StatusBadge(
          label = ShiftCategory.safeOf(shift.category).label,
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        if (shift.shelterVerified) VerifiedShelterBadge()
      }
      Spacer(Modifier.height(8.dp))
      Text(
        text = shift.title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Spacer(Modifier.height(4.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(4.dp))
        Text(shift.scheduleLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Spacer(Modifier.height(2.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(4.dp))
        Text("${shift.shelterName} · ${shift.barangay}, ${shift.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      Spacer(Modifier.height(12.dp))
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("Volunteer slots", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("${shift.filledSlots} / ${shift.maxSlots} filled", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
      }
      Spacer(Modifier.height(6.dp))
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(7.dp)
          .clip(RoundedCornerShape(50)),
      )

      Spacer(Modifier.height(12.dp))
      if (isJoined) {
        OutlinedButton(
          onClick = onToggle,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("leave_shift_${shift.id}"),
        ) {
          Text("Joined • Tap to Leave Shift")
        }
      } else {
        Button(
          onClick = onToggle,
          enabled = !isFull,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("join_shift_${shift.id}"),
        ) {
          Text(if (isFull) "Shift Full" else "Join Volunteer Shift")
        }
      }
    }
  }
}

@Composable
private fun PantryCard(
  pantry: CommunityPantry,
  onPledge: () -> Unit,
) {
  val stockFraction = (pantry.stockPercent.toFloat() / 100f).coerceIn(0f, 1f)
  val lowStock = pantry.stockPercent < 50L

  ElevatedCard(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.elevatedCardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("pantry_card_${pantry.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        StatusBadge(
          label = if (lowStock) "Needs Restock" else "Well Stocked",
          containerColor = if (lowStock) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
          contentColor = if (lowStock) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
        )
        if (pantry.pantryVerified) VerifiedShelterBadge()
      }
      Spacer(Modifier.height(8.dp))
      Text(pantry.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text(
        text = "${pantry.barangay}, ${pantry.city} • ${pantry.scheduleLabel}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(10.dp))
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Needed: ${pantry.neededItems}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(10.dp),
        )
      }
      Spacer(Modifier.height(12.dp))
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("Stock level (${pantry.pledgeCount} pledges)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("${pantry.stockPercent}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
      }
      Spacer(Modifier.height(6.dp))
      LinearProgressIndicator(
        progress = { stockFraction },
        color = if (lowStock) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
        modifier = Modifier
          .fillMaxWidth()
          .height(7.dp)
          .clip(RoundedCornerShape(50)),
      )
      Spacer(Modifier.height(12.dp))
      Button(
        onClick = onPledge,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("pledge_pantry_${pantry.id}"),
      ) {
        Text("Pledge Food or Supplies")
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PledgeSuppliesSheet(
  pantry: CommunityPantry,
  onDismiss: () -> Unit,
  onSubmit: (String, String) -> Unit,
) {
  var itemsText by remember { mutableStateOf("Adult dog kibble & clean water") }
  var qtyText by remember { mutableStateOf("2 kg bag") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 32.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Pledge to Pantry", style = MaterialTheme.typography.headlineSmall)
          Text(pantry.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Rounded.Close, contentDescription = "Close pledge sheet")
        }
      }
      OutlinedTextField(
        value = itemsText,
        onValueChange = { itemsText = it.take(160) },
        label = { Text("Items you'll drop off") },
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = qtyText,
        onValueChange = { qtyText = it.take(60) },
        label = { Text("Quantity") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      Button(
        onClick = {
          onSubmit(
            itemsText.trim().ifBlank { "Pet food supplies" },
            qtyText.trim().ifBlank { "1 pack" },
          )
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("submit_pledge_button"),
      ) {
        Text("Confirm Supply Pledge", fontWeight = FontWeight.Bold)
      }
    }
  }
}
