package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ContentReport
import com.example.data.ModerationReason
import com.example.data.UiState
import com.example.data.UserPersona
import com.example.data.UserProfile
import com.example.data.VerificationDocType
import com.example.data.VerificationRequest
import com.example.data.resolveApprovedRoles
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
  allKycState: UiState<List<VerificationRequest>>,
  allUsersState: UiState<List<UserProfile>>,
  allReportsState: UiState<List<ContentReport>>,
  onReviewKyc: (requestId: String, applicantId: String, approveRole: UserPersona?, note: String) -> Unit,
  onSetUserRoles: (userId: String, nextRoles: Set<UserPersona>) -> Unit,
  onUpdateReportStatus: (reportId: String, status: String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  var selectedSection by remember { mutableIntStateOf(0) }
  var kycQuery by remember { mutableStateOf("") }
  var kycFilter by remember { mutableStateOf("ALL") }

  val kycList = (allKycState as? UiState.Success)?.data.orEmpty()
  val filteredKycList = remember(kycList, kycQuery, kycFilter) {
    val q = kycQuery.trim().lowercase()
    kycList.filter { req ->
      val matchesFilter = when (kycFilter) {
        "PENDING" -> req.status == "PENDING_REVIEW"
        "VALID" -> req.validityStatus == "VALID_FORMAT"
        "REVIEW" -> req.validityStatus == "NEEDS_REVIEW"
        else -> true
      }
      val matchesQuery = q.isEmpty() ||
        req.applicationRefId.lowercase().contains(q) ||
        req.organizationName.lowercase().contains(q) ||
        req.referenceNumber.lowercase().contains(q) ||
        req.requestedRole.lowercase().contains(q) ||
        req.shelterBoxPay.lowercase().contains(q) ||
        req.lgu.lowercase().contains(q) ||
        req.barangayId.lowercase().contains(q) ||
        req.validityStatus.lowercase().contains(q)
      matchesFilter && matchesQuery
    }
  }
  val usersList = (allUsersState as? UiState.Success)?.data.orEmpty()
  val reportsList = (allReportsState as? UiState.Success)?.data.orEmpty()

  val pendingKycCount = kycList.count { it.status == "PENDING_REVIEW" }
  val pendingFlagsCount = reportsList.count { it.status == "PENDING_REVIEW" }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Outlined.AdminPanelSettings,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(8.dp))
            Text("Super Admin Console", fontWeight = FontWeight.Bold)
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Desk")
          }
        },
      )
    },
  ) { innerPadding ->
    LazyColumn(
      contentPadding = PaddingValues(
        start = 16.dp,
        end = 16.dp,
        top = innerPadding.calculateTopPadding() + 12.dp,
        bottom = innerPadding.calculateBottomPadding() + 24.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize(),
    ) {
      item {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          AdminStatCard("$pendingKycCount", "Pending KYC", Modifier.weight(1f))
          AdminStatCard("${usersList.size}", "Accounts", Modifier.weight(1f))
          AdminStatCard("$pendingFlagsCount", "Open Flags", Modifier.weight(1f))
        }
      }

      item {
        val sections = listOf("KYC Queue", "User Roles", "Flags")
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          sections.forEachIndexed { idx, label ->
            SegmentedButton(
              selected = selectedSection == idx,
              onClick = { selectedSection = idx },
              shape = SegmentedButtonDefaults.itemShape(index = idx, count = sections.size),
              modifier = Modifier.testTag("admin_section_$idx"),
            ) {
              Text(label)
            }
          }
        }
      }

      when (selectedSection) {
        0 -> {
          item {
            SectionHeader(
              title = "Rescuer & Shelter KYC Queue",
              subtitle = "Documents are auto-checked for validity · Final approval exclusive to sagippaws@gmail.com",
            )
          }
          item {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
              listOf(
                "ALL" to "All",
                "PENDING" to "Pending",
                "VALID" to "Valid Format",
                "REVIEW" to "Needs Review",
              ).forEach { (key, label) ->
                FilterChip(
                  selected = kycFilter == key,
                  onClick = { kycFilter = key },
                  label = { Text(label) },
                  modifier = Modifier.testTag("admin_kyc_filter_${key.lowercase()}"),
                )
              }
            }
          }
          item {
            OutlinedTextField(
              value = kycQuery,
              onValueChange = { kycQuery = it.take(60) },
              placeholder = { Text("Search by Ref ID (SP-RSC-...), name, or role") },
              leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
              trailingIcon = {
                if (kycQuery.isNotEmpty()) {
                  IconButton(onClick = { kycQuery = "" }) {
                    Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_kyc_search"),
            )
          }
          if (filteredKycList.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Outlined.VerifiedUser,
                title = if (kycQuery.isBlank()) "No KYC applications yet" else "No matching Reference ID",
                subtitle = if (kycQuery.isBlank()) {
                  "Requests from applicants tapping Apply for Verification will appear here."
                } else {
                  "Try another SP-RSC / SP-SHL reference ID or organization name."
                },
              )
            }
          } else {
            items(filteredKycList, key = { it.id }) { req ->
              AdminKycCard(
                req = req,
                onApproveRescuer = {
                  onReviewKyc(req.id, req.applicantId, UserPersona.RESCUER, "Approved as Field Rescuer")
                },
                onApproveShelter = {
                  onReviewKyc(req.id, req.applicantId, UserPersona.SHELTER_STAFF, "Approved as Shelter Staff")
                },
                onReject = {
                  onReviewKyc(req.id, req.applicantId, null, "Insufficient documentation")
                },
              )
            }
          }
        }

        1 -> {
          item {
            SectionHeader(
              title = "Manage Account Roles",
              subtitle = "Toggle verified roles directly for any registered SagipPaws account",
            )
          }
          if (usersList.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Outlined.AdminPanelSettings,
                title = "No user profiles loaded",
                subtitle = "Ensure you are signed in with the authorized Super Admin account.",
              )
            }
          } else {
            items(usersList, key = { it.userId.ifBlank { it.id } }) { user ->
              val uid = user.userId.ifBlank { user.id }
              val currentRoles = resolveApprovedRoles(user.approvedRoles)
              ElevatedCard(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(user.displayName.ifBlank { "Community Member" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                      Text("ID: ${uid.take(12)}… · Active: ${user.persona}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                  }
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    FilterChip(
                      selected = true,
                      onClick = {},
                      label = { Text("Adopter") },
                    )
                    FilterChip(
                      selected = UserPersona.RESCUER in currentRoles,
                      onClick = {
                        val next = currentRoles.toMutableSet().apply {
                          if (!add(UserPersona.RESCUER)) remove(UserPersona.RESCUER)
                        }
                        onSetUserRoles(uid, next)
                      },
                      label = { Text("Field Rescuer") },
                      modifier = Modifier.testTag("admin_toggle_rescuer_$uid"),
                    )
                    FilterChip(
                      selected = UserPersona.SHELTER_STAFF in currentRoles,
                      onClick = {
                        val next = currentRoles.toMutableSet().apply {
                          if (!add(UserPersona.SHELTER_STAFF)) remove(UserPersona.SHELTER_STAFF)
                        }
                        onSetUserRoles(uid, next)
                      },
                      label = { Text("Shelter Staff") },
                      modifier = Modifier.testTag("admin_toggle_shelter_$uid"),
                    )
                  }
                }
              }
            }
          }
        }

        2 -> {
          item {
            SectionHeader(
              title = "Moderation Reports",
              subtitle = "Review spam, scam, or abuse flags submitted by the community",
            )
          }
          if (reportsList.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Outlined.Flag,
                title = "No moderation flags",
                subtitle = "All clear! Submitted safety flags will appear here.",
              )
            }
          } else {
            items(reportsList, key = { it.id }) { report ->
              ElevatedCard(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(ModerationReason.safeOf(report.reason).label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    StatusBadge(
                      label = report.status,
                      containerColor = if (report.status == "PENDING_REVIEW") MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                      contentColor = if (report.status == "PENDING_REVIEW") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    )
                  }
                  Text("${report.targetType} · ${report.targetId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(report.details, style = MaterialTheme.typography.bodyMedium)
                  if (report.status == "PENDING_REVIEW") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                      Button(
                        onClick = { onUpdateReportStatus(report.id, "RESOLVED") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                      ) { Text("Resolve") }
                      OutlinedButton(
                        onClick = { onUpdateReportStatus(report.id, "DISMISSED") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                      ) { Text("Dismiss") }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AdminStatCard(value: String, label: String, modifier: Modifier = Modifier) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = MaterialTheme.shapes.medium,
    modifier = modifier,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
    ) {
      Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
private fun AdminKycCard(
  req: VerificationRequest,
  onApproveRescuer: () -> Unit,
  onApproveShelter: () -> Unit,
  onReject: () -> Unit,
) {
  val context = LocalContext.current
  val isPending = req.status == "PENDING_REVIEW"
  val requestedRoleLabel = if (req.requestedRole.isNotBlank()) {
    UserPersona.safeOf(req.requestedRole).label
  } else {
    ""
  }
  ElevatedCard(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("admin_kyc_${req.id}"),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f)) {
          Text(req.organizationName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text(
            "${VerificationDocType.safeOf(req.docType).label} · Doc Ref: ${req.referenceNumber}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        StatusBadge(
          label = req.status,
          containerColor = when (req.status) {
            "APPROVED" -> MaterialTheme.colorScheme.primaryContainer
            "REJECTED" -> MaterialTheme.colorScheme.errorContainer
            else -> MaterialTheme.colorScheme.secondaryContainer
          },
          contentColor = when (req.status) {
            "APPROVED" -> MaterialTheme.colorScheme.primary
            "REJECTED" -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSecondaryContainer
          },
        )
      }
      if (req.applicationRefId.isNotBlank()) {
        ApplicationRefIdBanner(
          refId = req.applicationRefId,
          roleLabel = requestedRoleLabel,
          onCopy = { copyRefIdToClipboard(context, req.applicationRefId) },
          copyButtonTag = "admin_copy_ref_${req.id}",
        )
      } else if (requestedRoleLabel.isNotBlank()) {
        Text(
          text = "Applied for: $requestedRoleLabel",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      if (req.shelterBoxPay.isNotBlank()) {
        Text(
          text = "Shelter Box Pay: ${req.shelterBoxPay}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (req.lgu.isNotBlank() || req.barangayId.isNotBlank()) {
        val locDetails = listOfNotNull(
          req.lgu.takeIf { it.isNotBlank() }?.let { "LGU: $it" },
          req.barangayId.takeIf { it.isNotBlank() }?.let { "Brgy ID: $it" },
        ).joinToString(" · ")
        Text(
          text = locDetails,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (req.validityStatus.isNotBlank() || req.validitySummary.isNotBlank()) {
        val isValidFormat = req.validityStatus == "VALID_FORMAT"
        Surface(
          color = if (isValidFormat) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
          } else {
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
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
      if (req.notes.isNotBlank()) {
        Text(req.notes, style = MaterialTheme.typography.bodyMedium)
      }
      if (req.reviewNote.isNotBlank()) {
        Text("Admin note: ${req.reviewNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      if (isPending) {
        Spacer(Modifier.height(2.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          Button(
            onClick = onApproveRescuer,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("approve_rescuer_${req.id}"),
          ) { Text("Rescuer") }
          Button(
            onClick = onApproveShelter,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("approve_shelter_${req.id}"),
          ) { Text("Shelter") }
          OutlinedButton(
            onClick = onReject,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("reject_kyc_${req.id}"),
          ) { Text("Reject") }
        }
      }
    }
  }
}
