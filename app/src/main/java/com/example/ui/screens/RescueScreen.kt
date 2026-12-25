package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AnimalSpecies
import com.example.data.DirectoryData
import com.example.data.ModerationReason
import com.example.data.ReportCategory
import com.example.data.RescueStatus
import com.example.data.RescueUrgency
import com.example.data.StrayReport
import com.example.data.UiState
import com.example.data.blurCoordinate
import com.example.data.fetchCoarseLocation
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ModerationReportDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.VetRescueMapCard
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalizedStrings
import com.example.ui.i18n.stringsFor
import kotlinx.coroutines.launch

@Composable
fun RescueScreen(
  straysState: UiState<List<StrayReport>>,
  currentUserId: String,
  canClaimRescue: Boolean = false,
  strings: LocalizedStrings = stringsFor(AppLanguage.EN),
  onSubmitStray: (
    animalType: AnimalSpecies,
    urgency: RescueUrgency,
    reportCategory: ReportCategory,
    region: String,
    province: String,
    barangay: String,
    city: String,
    landmark: String,
    conditionNotes: String,
    rawLat: Double,
    rawLng: Double,
    localPhotoUri: String?,
  ) -> Unit,
  onClaimRescue: (String) -> Unit,
  onAdvanceStatus: (String, RescueStatus) -> Unit,
  onFlagReport: (String, String, ModerationReason, String) -> Unit,
) {
  var viewMode by remember { mutableIntStateOf(0) }
  var selectedUrgency by remember { mutableStateOf("All") }
  var showReportSheet by remember { mutableStateOf(false) }
  var flaggingReport by remember { mutableStateOf<StrayReport?>(null) }

  val allReports = (straysState as? UiState.Success)?.data.orEmpty()
  val filtered = remember(allReports, selectedUrgency) {
    when (selectedUrgency) {
      "Critical" -> allReports.filter { it.urgency == RescueUrgency.CRITICAL.name }
      "Urgent" -> allReports.filter { it.urgency == RescueUrgency.URGENT.name }
      "Moderate" -> allReports.filter { it.urgency == RescueUrgency.MODERATE.name }
      else -> allReports
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      modifier = Modifier.fillMaxSize(),
    ) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.PrivacyTip,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
              text = strings.privacyNotice,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      item {
        val options = listOf(strings.dispatchList, strings.rescueMap)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          options.forEachIndexed { idx, label ->
            SegmentedButton(
              selected = viewMode == idx,
              onClick = { viewMode = idx },
              shape = SegmentedButtonDefaults.itemShape(index = idx, count = options.size),
              modifier = Modifier.testTag("rescue_mode_$idx"),
            ) { Text(label) }
          }
        }
      }

      if (viewMode == 1) {
        item {
          VetRescueMapCard(
            strayReports = allReports,
            title = strings.rescueMap,
          )
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SectionHeader(
            title = strings.liveRescueDispatch,
            subtitle = strings.liveRescueSubtitle,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
          ) {
            val filters = listOf(
              "All" to strings.filterAll,
              "Critical" to strings.filterCritical,
              "Urgent" to strings.filterUrgent,
              "Moderate" to strings.filterModerate,
            )
            filters.forEach { (key, label) ->
              FilterChip(
                selected = selectedUrgency == key,
                onClick = { selectedUrgency = key },
                label = { Text(label) },
              )
            }
          }
        }
      }

      when (straysState) {
        is UiState.Loading -> {
          item {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            ) { CircularProgressIndicator() }
          }
        }
        is UiState.Error -> {
          item {
            EmptyStateCard(
              icon = Icons.Rounded.HealthAndSafety,
              title = strings.rescueUnavailableTitle,
              subtitle = straysState.message,
            )
          }
        }
        is UiState.Success -> {
          if (filtered.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Rounded.HealthAndSafety,
                title = strings.noActiveStraysTitle,
                subtitle = strings.noActiveStraysSubtitle,
              )
            }
          } else {
            items(filtered, key = { it.id }) { report ->
              StrayReportCard(
                report = report,
                currentUserId = currentUserId,
                canClaimRescue = canClaimRescue,
                strings = strings,
                onClaim = { onClaimRescue(report.id) },
                onAdvance = { next -> onAdvanceStatus(report.id, next) },
                onFlag = { flaggingReport = report },
              )
            }
          }
        }
      }
    }

    ExtendedFloatingActionButton(
      onClick = { showReportSheet = true },
      icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
      text = { Text(strings.reportStray) },
      containerColor = MaterialTheme.colorScheme.secondary,
      contentColor = MaterialTheme.colorScheme.onSecondary,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(16.dp)
        .testTag("report_stray_fab"),
    )
  }

  if (showReportSheet) {
    ReportStraySheet(
      strings = strings,
      onDismiss = { showReportSheet = false },
      onSubmit = { type, urgency, category, region, province, barangay, city, landmark, notes, lat, lng, uri ->
        onSubmitStray(type, urgency, category, region, province, barangay, city, landmark, notes, lat, lng, uri)
        showReportSheet = false
      },
    )
  }

  flaggingReport?.let { report ->
    ModerationReportDialog(
      targetTitle = "${report.animalType} at ${report.barangay}",
      onDismiss = { flaggingReport = null },
      onSubmit = { reason, details ->
        onFlagReport("STRAY_REPORT", report.id, reason, details)
        flaggingReport = null
      },
    )
  }
}

private fun shareRescueAlert(context: Context, report: StrayReport) {
  val urgency = RescueUrgency.safeOf(report.urgency).label.uppercase()
  val species = AnimalSpecies.safeOf(report.animalType).label
  val category = ReportCategory.safeOf(report.reportCategory).label
  val mapsUrl = "https://maps.google.com/?q=${"%.2f".format(report.approxLat)},${"%.2f".format(report.approxLng)}"
  val summary = buildString {
    appendLine("SagipPaws Rescue Alert [$urgency]")
    appendLine("$category · $species")
    appendLine("Location: ${report.barangay}, ${report.city}")
    appendLine("Landmark: ${report.landmark}")
    appendLine("Notes: ${report.conditionNotes}")
    appendLine("Approx. Barangay Pin (RA 10173 blurred): $mapsUrl")
  }
  val shareIntent = Intent(Intent.ACTION_SEND).apply {
    putExtra(Intent.EXTRA_SUBJECT, "SagipPaws [$urgency]: $species at ${report.barangay}")
    putExtra(Intent.EXTRA_TEXT, summary)
    if (report.localPhotoUri.isNotBlank()) {
      runCatching {
        val uri = Uri.parse(report.localPhotoUri)
        type = "image/*"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }.onFailure {
        type = "text/plain"
      }
    } else {
      type = "text/plain"
    }
  }
  runCatching {
    context.startActivity(Intent.createChooser(shareIntent, "Share Rescue Alert"))
  }
}

@Composable
private fun StrayReportCard(
  report: StrayReport,
  currentUserId: String,
  canClaimRescue: Boolean,
  strings: LocalizedStrings,
  onClaim: () -> Unit,
  onAdvance: (RescueStatus) -> Unit,
  onFlag: () -> Unit,
) {
  val context = LocalContext.current
  val urgency = RescueUrgency.safeOf(report.urgency)
  val status = RescueStatus.safeOf(report.status)
  val (urgencyBg, urgencyFg) = when (urgency) {
    RescueUrgency.CRITICAL -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
    RescueUrgency.URGENT -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    RescueUrgency.MODERATE -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
  }

  val isAssignedToMe = report.rescuerId == currentUserId
  val isReporter = report.reporterId == currentUserId

  ElevatedCard(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.elevatedCardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("stray_card_${report.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
        ) {
          StatusBadge(urgency.label.uppercase(), urgencyBg, urgencyFg)
          StatusBadge(
            ReportCategory.safeOf(report.reportCategory).label,
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurface,
          )
          StatusBadge(
            AnimalSpecies.safeOf(report.animalType).label,
            MaterialTheme.colorScheme.surfaceContainer,
            MaterialTheme.colorScheme.onSurface,
          )
        }
        IconButton(onClick = onFlag) {
          Icon(
            Icons.Outlined.Flag,
            contentDescription = "Flag stray report",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Text(
        text = "${report.barangay}, ${report.city}",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(Modifier.height(4.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          Icons.Outlined.LocationOn,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
          text = "${report.landmark} · Pin ~${"%.2f".format(report.approxLat)}, ${"%.2f".format(report.approxLng)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(Modifier.height(8.dp))
      Text(
        text = report.conditionNotes,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      if (report.localPhotoUri.isNotBlank()) {
        Spacer(Modifier.height(10.dp))
        AsyncImage(
          model = Uri.parse(report.localPhotoUri),
          contentDescription = "Attached stray photo",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(MaterialTheme.shapes.medium),
        )
      }

      Spacer(Modifier.height(12.dp))
      RescueStepperBar(currentStep = status.stepIndex)

      Spacer(Modifier.height(12.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        when {
          status == RescueStatus.AT_SHELTER -> {
            StatusBadge(
              label = strings.safeAtShelter,
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          status == RescueStatus.REPORTED -> {
            if (canClaimRescue) {
              Button(
                onClick = onClaim,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                  .weight(1f)
                  .testTag("claim_rescue_${report.id}"),
              ) {
                Text(strings.acceptRescueDispatch)
              }
            } else {
              StatusBadge(
                label = strings.lockedRoleBadge,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          isAssignedToMe || isReporter -> {
            status.nextStep()?.let { next ->
              Button(
                onClick = { onAdvance(next) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .weight(1f)
                  .testTag("advance_rescue_${report.id}"),
              ) {
                Text("Mark as ${next.label}")
              }
            }
          }
          else -> {
            StatusBadge(
              label = "Rescuer active: ${status.label}",
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
        IconButton(
          onClick = { shareRescueAlert(context, report) },
          modifier = Modifier.testTag("share_rescue_${report.id}"),
        ) {
          Icon(
            Icons.Outlined.Share,
            contentDescription = strings.shareAlert,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
        if (report.flagCount > 0L) {
          StatusBadge(
            label = "${report.flagCount} flag",
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}

@Composable
private fun RescueStepperBar(currentStep: Int) {
  val steps = RescueStatus.entries
  Column {
    Row(
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      steps.forEach { step ->
        val active = step.stepIndex <= currentStep
        Box(
          modifier = Modifier
            .weight(1f)
            .height(6.dp)
            .clip(CircleShape)
            .background(
              if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
            )
        )
      }
    }
    Spacer(Modifier.height(4.dp))
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text("Reported", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(
        steps.getOrNull(currentStep)?.label ?: "Reported",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text("At Shelter", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportStraySheet(
  strings: LocalizedStrings,
  onDismiss: () -> Unit,
  onSubmit: (
    AnimalSpecies,
    RescueUrgency,
    ReportCategory,
    String,
    String,
    String,
    String,
    String,
    String,
    Double,
    Double,
    String?,
  ) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var animalType by remember { mutableStateOf(AnimalSpecies.ASPIN) }
  var urgency by remember { mutableStateOf(RescueUrgency.URGENT) }
  var category by remember { mutableStateOf(ReportCategory.STRAY) }
  var region by remember { mutableStateOf(DirectoryData.phRegions.first()) }
  var province by remember { mutableStateOf("Metro Manila") }
  var barangay by remember { mutableStateOf("Brgy. Loyola Heights") }
  var city by remember { mutableStateOf("Quezon City") }
  var landmark by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var lat by remember { mutableDoubleStateOf(14.63) }
  var lng by remember { mutableDoubleStateOf(121.07) }
  var gpsNote by remember { mutableStateOf("Default Metro Manila grid (blurred)") }
  var isLocatingGps by remember { mutableStateOf(false) }
  var photoUri by remember { mutableStateOf<Uri?>(null) }

  // Zero-permission Android Photo Picker (Play Policy compliant)
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri -> photoUri = uri }

  val locationLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      isLocatingGps = true
      gpsNote = strings.locatingGps
      scope.launch {
        val coords = fetchCoarseLocation(context)
        isLocatingGps = false
        if (coords != null) {
          lat = coords.first
          lng = coords.second
          gpsNote = "Blurred GPS: ~${"%.2f".format(blurCoordinate(lat))}, ${"%.2f".format(blurCoordinate(lng))}"
        } else {
          gpsNote = "Coarse GPS unavailable — enter Barangay & landmark below"
        }
      }
    } else {
      gpsNote = "Location skipped — manual Barangay pin will be used"
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 32.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(strings.reportStrayTitle, style = MaterialTheme.typography.headlineSmall)
        IconButton(onClick = onDismiss) {
          Icon(Icons.Rounded.Close, contentDescription = "Close report form")
        }
      }

      Text("Animal Type", style = MaterialTheme.typography.labelMedium)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AnimalSpecies.entries.forEach { sp ->
          FilterChip(
            selected = animalType == sp,
            onClick = { animalType = sp },
            label = { Text(sp.label) },
          )
        }
      }

      Text("Incident Category", style = MaterialTheme.typography.labelMedium)
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState()),
      ) {
        ReportCategory.entries.forEach { cat ->
          FilterChip(
            selected = category == cat,
            onClick = { category = cat },
            label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
          )
        }
      }

      Text("Urgency Level", style = MaterialTheme.typography.labelMedium)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        RescueUrgency.entries.forEach { u ->
          FilterChip(
            selected = urgency == u,
            onClick = { urgency = u },
            label = { Text(u.label) },
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = province,
          onValueChange = { province = it.take(80) },
          label = { Text("Province") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = city,
          onValueChange = { city = it.take(100) },
          label = { Text("City / Town") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }
      OutlinedTextField(
        value = barangay,
        onValueChange = { barangay = it.take(100) },
        label = { Text("Barangay") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = landmark,
        onValueChange = { landmark = it.take(160) },
        label = { Text("Nearest landmark (no private home address)") },
        placeholder = { Text("e.g. Beside jeepney terminal or chapel") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("stray_landmark_input"),
      )

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it.take(500) },
        label = { Text("Condition & safety notes") },
        placeholder = { Text("Injured paw, collar color, temperament...") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("stray_notes_input"),
      )

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        OutlinedButton(
          onClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Outlined.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(if (photoUri == null) "Attach Photo" else "Photo Ready")
        }
        OutlinedButton(
          onClick = { locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
          enabled = !isLocatingGps,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("use_gps_button"),
        ) {
          if (isLocatingGps) {
            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
          } else {
            Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
          }
          Spacer(Modifier.width(6.dp))
          Text(if (isLocatingGps) "GPS…" else strings.pinLocationButton)
        }
      }

      Text(
        text = "$gpsNote • Exact location stays private under RA 10173",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      photoUri?.let { uri ->
        AsyncImage(
          model = uri,
          contentDescription = "Selected stray photo preview",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(MaterialTheme.shapes.medium),
        )
      }

      Button(
        onClick = {
          onSubmit(
            animalType,
            urgency,
            category,
            region,
            province.trim(),
            barangay.trim().ifBlank { "Brgy. Loyola Heights" },
            city.trim().ifBlank { "Quezon City" },
            landmark.trim().ifBlank { "Near Barangay Hall" },
            notes.trim().ifBlank { "Stray spotted needing welfare check." },
            lat,
            lng,
            photoUri?.toString(),
          )
        },
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("submit_stray_report_button"),
      ) {
        Text("Broadcast Live Rescue Alert", fontWeight = FontWeight.Bold)
      }
    }
  }
}
