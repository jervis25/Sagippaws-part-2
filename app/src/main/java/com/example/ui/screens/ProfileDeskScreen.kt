package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AdoptionApplication
import com.example.data.AnimalSpecies
import com.example.data.AnimalStatus
import com.example.data.ApplicationStatus
import com.example.data.ContentReport
import com.example.data.DirectoryData
import com.example.data.KycSubmissionPayload
import com.example.data.ModerationReason
import com.example.data.PantryPledge
import com.example.data.ShiftSignup
import com.example.data.StrayReport
import com.example.data.UiState
import com.example.data.UserPersona
import com.example.data.UserProfile
import com.example.data.VerificationDocType
import com.example.data.VerificationRequest
import com.example.data.generateApplicationRefId
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor

@Composable
fun ProfileDeskScreen(
  displayName: String,
  email: String,
  currentUserId: String,
  language: AppLanguage = AppLanguage.EN,
  onSelectLanguage: (AppLanguage) -> Unit = {},
  profileState: UiState<UserProfile?>,
  activePersona: UserPersona = UserPersona.safeOf(
    (profileState as? UiState.Success)?.data?.persona ?: UserPersona.ADOPTER.name
  ),
  approvedRoles: Set<UserPersona> = setOf(UserPersona.ADOPTER),
  isSuperAdmin: Boolean = false,
  pendingAdminKycCount: Int = 0,
  onOpenAdminPanel: () -> Unit = {},
  verificationRequestsState: UiState<List<VerificationRequest>> = UiState.Success(emptyList()),
  onSubmitKyc: (KycSubmissionPayload) -> Unit = {},
  myApplicationsState: UiState<List<AdoptionApplication>>,
  shelterApplicationsState: UiState<List<AdoptionApplication>>,
  straysState: UiState<List<StrayReport>>,
  shiftSignupsState: UiState<List<ShiftSignup>>,
  pledgesState: UiState<List<PantryPledge>>,
  contentReportsState: UiState<List<ContentReport>>,
  onSwitchPersona: (UserPersona) -> Unit,
  onSavePrivateInfo: (region: String, province: String, barangay: String, city: String, phone: String) -> Unit,
  onAddAnimal: (
    name: String,
    species: AnimalSpecies,
    ageLabel: String,
    gender: String,
    status: AnimalStatus,
    shelterName: String,
    region: String,
    province: String,
    barangay: String,
    city: String,
    temperament: String,
    specialNeeds: String,
    description: String,
    vaccinated: Boolean,
    neutered: Boolean,
    photoKey: String,
  ) -> Unit,
  onUpdateApplicationStatus: (String, ApplicationStatus, String?) -> Unit,
  onOpenChat: () -> Unit = {},
  onSignOut: () -> Unit,
) {
  val profile = (profileState as? UiState.Success)?.data
  val currentPersona = activePersona
  val strings = stringsFor(language)
  val kycRequests = (verificationRequestsState as? UiState.Success)?.data.orEmpty()
  val hasPendingKyc = kycRequests.any { it.status == "PENDING_REVIEW" }
  val canPublishAnimals = UserPersona.SHELTER_STAFF in approvedRoles

  var showAddPetSheet by remember { mutableStateOf(false) }
  var lockedTargetPersona by remember { mutableStateOf<UserPersona?>(null) }
  var showKycDialog by remember { mutableStateOf(false) }
  var kycTargetRole by remember { mutableStateOf(UserPersona.RESCUER) }
  var generatedRefId by remember { mutableStateOf("") }
  var region by remember(profile?.region) { mutableStateOf(profile?.region.orEmpty().ifBlank { DirectoryData.phRegions.first() }) }
  var province by remember(profile?.province) { mutableStateOf(profile?.province.orEmpty()) }
  var barangay by remember(profile?.barangay) { mutableStateOf(profile?.barangay.orEmpty()) }
  var city by remember(profile?.city) { mutableStateOf(profile?.city.orEmpty()) }
  var phone by remember(profile?.phone) { mutableStateOf(profile?.phone.orEmpty()) }

  val myAppsCount = (myApplicationsState as? UiState.Success)?.data?.size ?: 0
  val myStraysCount = (straysState as? UiState.Success)?.data?.count { it.reporterId == currentUserId } ?: 0
  val myShiftsCount = (shiftSignupsState as? UiState.Success)?.data?.size ?: 0
  val myPledgesCount = (pledgesState as? UiState.Success)?.data?.size ?: 0
  val shelterApps = (shelterApplicationsState as? UiState.Success)?.data.orEmpty()
  val myFlags = (contentReportsState as? UiState.Success)?.data.orEmpty()

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    // Account Header
    item {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(16.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = CircleShape,
            modifier = Modifier.size(52.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = displayName.firstOrNull()?.uppercase() ?: "S",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (email.isNotBlank()) {
              Text(email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
          OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier.testTag("sign_out_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(strings.exitButton)
          }
        }
      }
    }

    // Super Admin Console Entry (strictly visible to authorized pinaka-admin)
    if (isSuperAdmin) {
      item {
        Surface(
          onClick = onOpenAdminPanel,
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = MaterialTheme.shapes.large,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("desk_open_admin_panel"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp),
          ) {
            Icon(
              Icons.Outlined.AdminPanelSettings,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                strings.adminConsoleTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
              Text(
                strings.adminConsoleSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
            if (pendingAdminKycCount > 0) {
              StatusBadge(
                "$pendingAdminKycCount pending",
                MaterialTheme.colorScheme.error,
                MaterialTheme.colorScheme.onError,
              )
            }
          }
        }
      }
    }

    // Impact Counters
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        StatTile("$myStraysCount", strings.statReports, Modifier.weight(1f))
        StatTile("$myAppsCount", strings.statAdoptions, Modifier.weight(1f))
        StatTile("$myShiftsCount", strings.statShifts, Modifier.weight(1f))
        StatTile("$myPledgesCount", strings.statPledges, Modifier.weight(1f))
      }
    }

    // Language & Live Chat Quick Controls
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.weight(1f),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          ) {
            Icon(Icons.Outlined.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              AppLanguage.entries.forEach { lang ->
                FilterChip(
                  selected = language == lang,
                  onClick = { onSelectLanguage(lang) },
                  label = { Text(lang.code, style = MaterialTheme.typography.labelSmall) },
                  modifier = Modifier.testTag("desk_lang_${lang.code.lowercase()}"),
                )
              }
            }
          }
        }
        OutlinedButton(
          onClick = onOpenChat,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.testTag("desk_open_chat_button"),
        ) {
          Icon(Icons.Outlined.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text(strings.liveChatButton)
        }
      }
    }

    // Role / Persona Switcher
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(
          title = strings.workspacePersonaTitle,
          subtitle = strings.workspacePersonaSubtitle,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          UserPersona.entries.forEach { persona ->
            val unlocked = persona in approvedRoles
            val selected = persona == currentPersona && unlocked
            val personaLabel = when (persona) {
              UserPersona.ADOPTER -> strings.personaAdopterLabel
              UserPersona.RESCUER -> strings.personaRescuerLabel
              UserPersona.SHELTER_STAFF -> strings.personaShelterLabel
            }
            val personaSubtitle = when (persona) {
              UserPersona.ADOPTER -> strings.personaAdopterSubtitle
              UserPersona.RESCUER -> strings.personaRescuerSubtitle
              UserPersona.SHELTER_STAFF -> strings.personaShelterSubtitle
            }
            Surface(
              onClick = {
                if (unlocked) {
                  onSwitchPersona(persona)
                } else {
                  lockedTargetPersona = persona
                }
              },
              color = when {
                selected -> MaterialTheme.colorScheme.primaryContainer
                unlocked -> MaterialTheme.colorScheme.surfaceContainerLow
                else -> MaterialTheme.colorScheme.surfaceContainer
              },
              shape = MaterialTheme.shapes.medium,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("persona_${persona.name.lowercase()}"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!unlocked) {
                      Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = strings.lockedRoleBadge,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                    Text(
                      personaLabel,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Text(personaSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                when {
                  selected -> StatusBadge(strings.activeBadge, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
                  !unlocked -> StatusBadge(
                    if (hasPendingKyc) strings.verificationPendingBadge else strings.lockedRoleBadge,
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                    MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
          if (approvedRoles.size == 1) {
            Text(
              text = strings.roleLockedNotice,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(top = 2.dp),
            )
            OutlinedButton(
              onClick = {
                kycTargetRole = UserPersona.RESCUER
                generatedRefId = generateApplicationRefId(UserPersona.RESCUER)
                showKycDialog = true
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("desk_request_kyc_button"),
            ) {
              Icon(Icons.Outlined.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(strings.requestVerificationButton)
            }
          }
        }
      }
    }

    // Shelter Staff Action: Add Adoptable Pet (strictly gated behind server-approved SHELTER_STAFF role)
    if (canPublishAnimals) {
      item {
        Button(
          onClick = { showAddPetSheet = true },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("open_add_pet_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.publishPetButton)
        }
      }
    }

    // Incoming Adoption Applications (Shelter Staff Review)
    if (canPublishAnimals && shelterApps.isNotEmpty()) {
      item {
        SectionHeader(
          title = strings.incomingRequestsTitle,
          subtitle = strings.incomingRequestsSubtitle,
        )
      }
      items(shelterApps, key = { it.id }) { app ->
        PipelineApplicationCard(
          app = app,
          onUpdateStatus = onUpdateApplicationStatus,
        )
      }
    }

    // RA 10173 Owner-Private Contact Details
    item {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(strings.privateContactTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          }
          Text(
            strings.privateContactSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedTextField(
            value = region,
            onValueChange = { region = it.take(80) },
            label = { Text("Region") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = province,
            onValueChange = { province = it.take(80) },
            label = { Text("Province") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = barangay,
            onValueChange = { barangay = it.take(100) },
            label = { Text("Barangay") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = city,
            onValueChange = { city = it.take(100) },
            label = { Text("City / Municipality") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = phone,
            onValueChange = { phone = it.take(30) },
            label = { Text("Mobile number (private)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedButton(
            onClick = { onSavePrivateInfo(region, province, barangay, city, phone) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("save_private_profile_button"),
          ) {
            Text(strings.savePrivateProfile)
          }
        }
      }
    }

    // Submitted Moderation Reports
    if (myFlags.isNotEmpty()) {
      item {
        SectionHeader(
          title = strings.moderationReportsTitle,
          subtitle = strings.moderationReportsSubtitle,
        )
      }
      items(myFlags, key = { it.id }) { report ->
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
              Text(ModerationReason.safeOf(report.reason).label, style = MaterialTheme.typography.labelLarge)
              Text(report.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StatusBadge(
              label = strings.inReviewBadge,
              containerColor = MaterialTheme.colorScheme.tertiaryContainer,
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          }
        }
      }
    }

    item {
      Text(
        text = "SagipPaws v1.0 • Creator & Developer: Jervis Joseph Aquino",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp, bottom = 16.dp),
      )
    }
  }

  if (showAddPetSheet && canPublishAnimals) {
    AddAnimalSheet(
      onDismiss = { showAddPetSheet = false },
      onSubmit = { name, species, age, gender, status, shelter, reg, prov, brgy, cty, temp, needs, desc, vacc, neut, photoKey ->
        onAddAnimal(name, species, age, gender, status, shelter, reg, prov, brgy, cty, temp, needs, desc, vacc, neut, photoKey)
        showAddPetSheet = false
      },
    )
  }

  lockedTargetPersona?.let { target ->
    AlertDialog(
      onDismissRequest = { lockedTargetPersona = null },
      icon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
      title = { Text("${target.label} — ${strings.lockedRoleBadge}") },
      text = {
        Text(
          text = strings.roleLockedNotice,
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            val targetRole = if (target.isRescuerOrShelter()) target else UserPersona.RESCUER
            kycTargetRole = targetRole
            generatedRefId = generateApplicationRefId(targetRole)
            lockedTargetPersona = null
            showKycDialog = true
          },
          modifier = Modifier.testTag("locked_role_apply_kyc_button"),
        ) {
          Text(strings.requestVerificationButton)
        }
      },
      dismissButton = {
        TextButton(onClick = { lockedTargetPersona = null }) {
          Text("Close")
        }
      },
    )
  }

  if (showKycDialog) {
    KycApplicationDialog(
      title = strings.kycTitle,
      initialRole = kycTargetRole,
      initialRefId = generatedRefId,
      defaultDocType = VerificationDocType.VOLUNTEER_ID,
      roleChipTagPrefix = "desk_kyc_role_",
      copyButtonTag = "desk_copy_ref_id_button",
      submitButtonTag = "desk_submit_kyc_button",
      onDismiss = { showKycDialog = false },
      onSubmit = { payload ->
        onSubmitKyc(payload)
        showKycDialog = false
      },
    )
  }
}

@Composable
fun AdoptionPipelineScreen(
  shelterApplicationsState: UiState<List<AdoptionApplication>>,
  onUpdateApplicationStatus: (String, ApplicationStatus, String?) -> Unit,
  onOpenChat: (threadKey: String, title: String, otherUserId: String?) -> Unit,
) {
  val apps = (shelterApplicationsState as? UiState.Success)?.data.orEmpty()
  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      SectionHeader(
        title = "Adoption Pipeline",
        subtitle = "Review applications, schedule interviews/home visits, and approve live",
      )
    }
    if (apps.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Rounded.Pets,
          title = "No incoming adoption requests yet",
          subtitle = "Applications submitted for your shelter listings will appear here in real time.",
        )
      }
    } else {
      items(apps, key = { it.id }) { app ->
        PipelineApplicationCard(
          app = app,
          onUpdateStatus = onUpdateApplicationStatus,
          onChatApplicant = { onOpenChat("adopt_${app.animalId}", "Applicant: ${app.applicantName}", app.applicantId) },
        )
      }
    }
  }
}

@Composable
private fun PipelineApplicationCard(
  app: AdoptionApplication,
  onUpdateStatus: (String, ApplicationStatus, String?) -> Unit,
  onChatApplicant: (() -> Unit)? = null,
) {
  val status = ApplicationStatus.safeOf(app.status)
  var note by remember(app.id, app.interviewNote) { mutableStateOf(app.interviewNote) }

  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    modifier = Modifier.fillMaxWidth().testTag("pipeline_card_${app.id}"),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("${app.applicantName} → ${app.animalName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        StatusBadge(status.label, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
      }
      Text(app.experienceNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      if (status != ApplicationStatus.APPROVED && status != ApplicationStatus.DECLINED) {
        OutlinedTextField(
          value = note,
          onValueChange = { note = it.take(240) },
          label = { Text("Interview / home visit note (optional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(
            onClick = { onUpdateStatus(app.id, ApplicationStatus.UNDER_REVIEW, note) },
            modifier = Modifier.weight(1f),
          ) { Text("Review", maxLines = 1) }
          OutlinedButton(
            onClick = { onUpdateStatus(app.id, ApplicationStatus.INTERVIEW, note.ifBlank { "Home visit scheduled" }) },
            modifier = Modifier.weight(1f),
          ) { Text("Interview", maxLines = 1) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(
            onClick = { onUpdateStatus(app.id, ApplicationStatus.DECLINED, note) },
            modifier = Modifier.weight(1f),
          ) { Text("Decline") }
          Button(
            onClick = { onUpdateStatus(app.id, ApplicationStatus.APPROVED, note) },
            modifier = Modifier.weight(1f),
          ) { Text("Approve") }
        }
      }
      if (onChatApplicant != null) {
        OutlinedButton(onClick = onChatApplicant, modifier = Modifier.fillMaxWidth()) {
          Icon(Icons.Outlined.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Message Applicant")
        }
      }
    }
  }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = MaterialTheme.shapes.medium,
    modifier = modifier,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
    ) {
      Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAnimalSheet(
  onDismiss: () -> Unit,
  onSubmit: (
    String,
    AnimalSpecies,
    String,
    String,
    AnimalStatus,
    String,
    String,
    String,
    String,
    String,
    String,
    String,
    String,
    Boolean,
    Boolean,
    String,
  ) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var species by remember { mutableStateOf(AnimalSpecies.ASPIN) }
  var age by remember { mutableStateOf("1 yr") }
  var gender by remember { mutableStateOf("FEMALE") }
  var status by remember { mutableStateOf(AnimalStatus.AVAILABLE) }
  var shelterName by remember { mutableStateOf("Bayanihan Animal Sanctuary") }
  var region by remember { mutableStateOf(DirectoryData.phRegions.first()) }
  var province by remember { mutableStateOf("Metro Manila") }
  var barangay by remember { mutableStateOf("Brgy. UP Campus") }
  var city by remember { mutableStateOf("Quezon City") }
  var temperament by remember { mutableStateOf("Gentle, friendly") }
  var specialNeeds by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var vaccinated by remember { mutableStateOf(true) }
  var neutered by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(10.dp),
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
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Pets, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Spacer(Modifier.width(8.dp))
          Text("Publish Rescue Profile", style = MaterialTheme.typography.headlineSmall)
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Rounded.Close, contentDescription = "Close add pet form")
        }
      }

      OutlinedTextField(
        value = name,
        onValueChange = { name = it.take(60) },
        label = { Text("Pet name (e.g. Kiko, Brownie)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("pet_name_input"),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AnimalSpecies.entries.forEach { sp ->
          FilterChip(selected = species == sp, onClick = { species = sp }, label = { Text(sp.label) })
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        AnimalStatus.entries.filter { it != AnimalStatus.ADOPTED }.forEach { st ->
          FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.label) })
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = age,
          onValueChange = { age = it.take(40) },
          label = { Text("Age") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = city,
          onValueChange = { city = it.take(100) },
          label = { Text("City") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }
      OutlinedTextField(
        value = shelterName,
        onValueChange = { shelterName = it.take(100) },
        label = { Text("Shelter / Foster Group") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = barangay,
        onValueChange = { barangay = it.take(100) },
        label = { Text("Barangay") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = temperament,
          onValueChange = { temperament = it.take(120) },
          label = { Text("Temperament") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = specialNeeds,
          onValueChange = { specialNeeds = it.take(200) },
          label = { Text("Special needs") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }
      OutlinedTextField(
        value = description,
        onValueChange = { description = it.take(600) },
        label = { Text("Personality & rescue story") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth(),
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = vaccinated, onCheckedChange = { vaccinated = it })
        Text("Vaccinated", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.width(12.dp))
        Checkbox(checked = neutered, onCheckedChange = { neutered = it })
        Text("Kapon / Neutered", style = MaterialTheme.typography.bodyMedium)
      }

      val photoKey = if (species == AnimalSpecies.PUSPIN) "puspin_mingming" else "aspin_bantay"
      Button(
        onClick = {
          onSubmit(
            name.trim().ifBlank { "Bagong Kaibigan" },
            species,
            age.trim().ifBlank { "1 yr" },
            gender,
            status,
            shelterName.trim().ifBlank { "Community Shelter" },
            region,
            province.trim(),
            barangay.trim().ifBlank { "Brgy. UP Campus" },
            city.trim().ifBlank { "Quezon City" },
            temperament.trim(),
            specialNeeds.trim(),
            description.trim().ifBlank { "Friendly rescued pet ready to meet a caring Filipino family." },
            vaccinated,
            neutered,
            photoKey,
          )
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("publish_pet_button"),
      ) {
        Text("Publish Live to Community", fontWeight = FontWeight.Bold)
      }
    }
  }
}
