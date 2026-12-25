package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AnimalProfile
import com.example.data.AnimalStatus
import com.example.data.DonationRecord
import com.example.data.KycSubmissionPayload
import com.example.data.MedicalRecord
import com.example.data.OFFICIAL_ADMIN_EMAIL
import com.example.data.RescueStatus
import com.example.data.StrayReport
import com.example.data.UiState
import com.example.data.UserPersona
import com.example.data.VerificationDocType
import com.example.data.VerificationRequest
import com.example.data.generateApplicationRefId
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge

@Composable
fun AnalyticsKycScreen(
  animalsState: UiState<List<AnimalProfile>>,
  straysState: UiState<List<StrayReport>>,
  donationsState: UiState<List<DonationRecord>>,
  medicalState: UiState<List<MedicalRecord>>,
  verificationRequestsState: UiState<List<VerificationRequest>>,
  onSubmitKyc: (KycSubmissionPayload) -> Unit,
) {
  val context = LocalContext.current
  var showKycDialog by remember { mutableStateOf(false) }

  val animals = (animalsState as? UiState.Success)?.data.orEmpty()
  val strays = (straysState as? UiState.Success)?.data.orEmpty()
  val donations = (donationsState as? UiState.Success)?.data.orEmpty()
  val medicals = (medicalState as? UiState.Success)?.data.orEmpty()
  val kycs = (verificationRequestsState as? UiState.Success)?.data.orEmpty()

  val totalDonationsPhp = remember(donations) { donations.sumOf { it.amountPhp } }
  val totalMedicalPhp = remember(medicals) { medicals.sumOf { it.costPhp } }
  val adoptedCount = animals.count { it.status == AnimalStatus.ADOPTED.name }
  val adoptionRate = if (animals.isNotEmpty()) ((adoptedCount * 100f) / animals.size).toInt() else 0
  val rescuedCount = strays.count {
    it.status == RescueStatus.RESCUED.name || it.status == RescueStatus.AT_SHELTER.name
  }

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      SectionHeader(
        title = "Shelter Analytics & Finance",
        subtitle = "Live donations, medical expenses, adoption conversion & KYC status",
      )
    }

    // Primary KPI cards
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        KpiCard("₱$totalDonationsPhp", "Total Donations", "${donations.size} receipts", Modifier.weight(1f))
        KpiCard("₱$totalMedicalPhp", "Medical Spend", "${medicals.size} vet logs", Modifier.weight(1f))
      }
    }
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        KpiCard("$adoptionRate%", "Adoption Rate", "$adoptedCount / ${animals.size} pets", Modifier.weight(1f))
        KpiCard("$rescuedCount", "Rescued / Safe", "${strays.size} total alerts", Modifier.weight(1f))
      }
    }

    // Animal pipeline breakdown
    item {
      ElevatedCard(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Analytics, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text("Animal Intake & Status Breakdown", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          }
          AnimalStatus.entries.forEach { st ->
            val count = animals.count { it.status == st.name }
            val fraction = if (animals.isNotEmpty()) count.toFloat() / animals.size.toFloat() else 0f
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(st.label, style = MaterialTheme.typography.labelMedium)
                Text("$count", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
              }
              LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(7.dp)
                  .clip(RoundedCornerShape(50)),
              )
            }
          }
        }
      }
    }

    // KYC Verified Badge Section
    item {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(
              "NGO / Rescuer Verified Badge (KYC)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
          }
          Text(
            "Submit your SEC NGO registration, LGU City Vet ID, BAI facility cert, or volunteer ID reference to earn the Verified trust badge. Requests stay owner-private.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Button(
            onClick = { showKycDialog = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("open_kyc_dialog_button"),
          ) {
            Text("Submit KYC Verification Request")
          }
        }
      }
    }

    if (kycs.isNotEmpty()) {
      item {
        Text("Your Submitted KYC Requests", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      }
      items(kycs, key = { it.id }) { req ->
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Column(modifier = Modifier.weight(1f)) {
                Text(req.organizationName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                  "${VerificationDocType.safeOf(req.docType).label} • Ref: ${req.referenceNumber}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              StatusBadge(
                label = when (req.status) {
                  "APPROVED" -> "Approved"
                  "REJECTED" -> "Rejected"
                  else -> "Pending"
                },
                containerColor = when (req.status) {
                  "APPROVED" -> MaterialTheme.colorScheme.primaryContainer
                  "REJECTED" -> MaterialTheme.colorScheme.errorContainer
                  else -> MaterialTheme.colorScheme.tertiaryContainer
                },
                contentColor = when (req.status) {
                  "APPROVED" -> MaterialTheme.colorScheme.primary
                  "REJECTED" -> MaterialTheme.colorScheme.error
                  else -> MaterialTheme.colorScheme.onTertiaryContainer
                },
              )
            }
            if (req.applicationRefId.isNotBlank()) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                  modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Application Ref ID: ${req.applicationRefId}",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    if (req.requestedRole.isNotBlank()) {
                      Text(
                        text = "Role: ${UserPersona.safeOf(req.requestedRole).label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                      )
                    }
                  }
                  IconButton(
                    onClick = { copyRefIdToClipboard(context, req.applicationRefId) },
                    modifier = Modifier.testTag("copy_kyc_ref_${req.id}"),
                  ) {
                    Icon(
                      Icons.Outlined.ContentCopy,
                      contentDescription = "Copy reference ID",
                      tint = MaterialTheme.colorScheme.onSecondaryContainer,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
            if (req.shelterBoxPay.isNotBlank()) {
              Text(
                "Shelter Box Pay: ${req.shelterBoxPay}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (req.lgu.isNotBlank() || req.barangayId.isNotBlank()) {
              val locDetails = listOfNotNull(
                req.lgu.takeIf { it.isNotBlank() }?.let { "LGU: $it" },
                req.barangayId.takeIf { it.isNotBlank() }?.let { "Brgy ID: $it" },
              ).joinToString(" • ")
              Text(
                locDetails,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (req.validityStatus.isNotBlank() || req.validitySummary.isNotBlank()) {
              val isValidFormat = req.validityStatus == "VALID_FORMAT"
              Surface(
                color = if (isValidFormat) {
                  MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                } else {
                  MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = if (isValidFormat) "Auto-Check: Valid Format" else "Auto-Check: Needs Review",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isValidFormat) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onTertiaryContainer,
                  )
                  if (req.validitySummary.isNotBlank()) {
                    Text(
                      text = req.validitySummary,
                      style = MaterialTheme.typography.bodySmall,
                      color = if (isValidFormat) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // Recent Medical Expense Log
    if (medicals.isNotEmpty()) {
      item {
        SectionHeader(
          title = "Recent Medical Expense Log",
          subtitle = "Synced live from Animal Medical Passports",
        )
      }
      items(medicals.take(6), key = { it.id }) { rec ->
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("${rec.animalName} — ${rec.title}", style = MaterialTheme.typography.labelLarge)
              Text("${rec.vetClinic} • ${rec.dateLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
              text = if (rec.costPhp > 0L) "₱${rec.costPhp}" else "Free",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }

    item { Spacer(Modifier.height(16.dp)) }
  }

  if (showKycDialog) {
    KycApplicationDialog(
      title = "Request Verified Badge",
      initialRole = UserPersona.RESCUER,
      onDismiss = { showKycDialog = false },
      onSubmit = { payload ->
        onSubmitKyc(payload)
        showKycDialog = false
      },
    )
  }
}

@Composable
private fun KpiCard(value: String, title: String, subtitle: String, modifier: Modifier = Modifier) {
  ElevatedCard(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
      Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
      Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
internal fun KycApplicationDialog(
  title: String,
  initialRole: UserPersona = UserPersona.RESCUER,
  initialRefId: String = "",
  defaultDocType: VerificationDocType = VerificationDocType.SEC_NGO,
  requireFields: Boolean = true,
  roleChipTagPrefix: String = "kyc_role_",
  copyButtonTag: String = "kyc_dialog_copy_ref_button",
  submitButtonTag: String = "submit_kyc_button",
  onDismiss: () -> Unit,
  onSubmit: (KycSubmissionPayload) -> Unit,
) {
  val context = LocalContext.current
  val safeInitialRole = if (initialRole.isRescuerOrShelter()) initialRole else UserPersona.RESCUER
  var requestedRole by remember(safeInitialRole) { mutableStateOf(safeInitialRole) }
  var applicationRefId by remember(initialRefId, safeInitialRole) {
    mutableStateOf(initialRefId.ifBlank { generateApplicationRefId(safeInitialRole) })
  }
  var docType by remember(applicationRefId) { mutableStateOf(defaultDocType) }
  var orgName by remember(applicationRefId) { mutableStateOf("") }
  var shelterBoxPay by remember(applicationRefId) { mutableStateOf("") }
  var lgu by remember(applicationRefId) { mutableStateOf("") }
  var barangayId by remember(applicationRefId) { mutableStateOf("") }
  var refNumber by remember(applicationRefId) { mutableStateOf("") }
  var notes by remember(applicationRefId) { mutableStateOf("") }

  val canSubmit = !requireFields || (orgName.isNotBlank() && refNumber.isNotBlank())

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("$title (${requestedRole.label})") },
    text = {
      Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.verticalScroll(rememberScrollState()),
      ) {
        Text("Requested Role", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(UserPersona.RESCUER, UserPersona.SHELTER_STAFF).forEach { role ->
            FilterChip(
              selected = requestedRole == role,
              onClick = {
                if (requestedRole != role) {
                  requestedRole = role
                  applicationRefId = generateApplicationRefId(role)
                }
              },
              label = { Text(role.label, style = MaterialTheme.typography.labelSmall) },
              modifier = Modifier.testTag("$roleChipTagPrefix${role.name.lowercase()}"),
            )
          }
        }
        ApplicationRefIdBanner(
          refId = applicationRefId,
          roleLabel = requestedRole.label,
          onCopy = { copyRefIdToClipboard(context, applicationRefId) },
          copyButtonTag = copyButtonTag,
        )
        Text("Document Type", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
          VerificationDocType.entries.forEach { t ->
            FilterChip(
              selected = docType == t,
              onClick = { docType = t },
              label = { Text(t.label.substringBefore(" "), style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
        OutlinedTextField(
          value = orgName,
          onValueChange = { orgName = it.take(100) },
          label = { Text("Shelter / Group / Full Name *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("kyc_org_input"),
        )
        OutlinedTextField(
          value = shelterBoxPay,
          onValueChange = { shelterBoxPay = it.take(100) },
          label = { Text("Shelter Box Pay (GCash / Maya / Bank)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("kyc_box_pay_input"),
        )
        OutlinedTextField(
          value = lgu,
          onValueChange = { lgu = it.take(100) },
          label = { Text("LGU (City / Municipality / Vet Office)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("kyc_lgu_input"),
        )
        OutlinedTextField(
          value = barangayId,
          onValueChange = { barangayId = it.take(80) },
          label = { Text("Barangay ID") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("kyc_barangay_id_input"),
        )
        OutlinedTextField(
          value = refNumber,
          onValueChange = { refNumber = it.take(80) },
          label = { Text("Reference Number (SEC / LGU / ID #) *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("kyc_ref_input"),
        )
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it.take(300) },
          label = { Text("Notes (partner vet / experience)") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("kyc_notes_input"),
        )
        Text(
          text = "No email needed. Documents are automatically checked for validity upon submission; final approval is exclusive to Super Admin ($OFFICIAL_ADMIN_EMAIL).",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSubmit(
            KycSubmissionPayload(
              organizationName = orgName.trim().ifBlank { "Community Rescue Volunteer" },
              docType = docType,
              referenceNumber = refNumber.trim().ifBlank { "KYC-PENDING" },
              applicationRefId = applicationRefId,
              requestedRole = requestedRole,
              shelterBoxPay = shelterBoxPay.trim(),
              lgu = lgu.trim(),
              barangayId = barangayId.trim(),
              notes = notes.trim(),
            ),
          )
        },
        enabled = canSubmit,
        modifier = Modifier.testTag(submitButtonTag),
      ) {
        Text("Submit for Verification")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
internal fun ApplicationRefIdBanner(
  refId: String,
  roleLabel: String = "",
  onCopy: () -> Unit,
  copyButtonTag: String = "copy_ref_id_button",
) {
  Surface(
    color = MaterialTheme.colorScheme.primaryContainer,
    shape = RoundedCornerShape(10.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = if (roleLabel.isNotBlank()) "Application Reference ID · $roleLabel" else "Application Reference ID",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
          text = refId,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      IconButton(
        onClick = onCopy,
        modifier = Modifier.testTag(copyButtonTag),
      ) {
        Icon(
          imageVector = Icons.Outlined.ContentCopy,
          contentDescription = "Copy Application Reference ID",
          tint = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

internal fun copyRefIdToClipboard(context: Context, refId: String) {
  val clipboard = context.getSystemService(ClipboardManager::class.java)
  clipboard?.setPrimaryClip(ClipData.newPlainText("SagipPaws Reference ID", refId))
  Toast.makeText(context, "Ref ID copied: $refId", Toast.LENGTH_SHORT).show()
}
