package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdoptionApplication
import com.example.data.AnimalProfile
import com.example.data.AnimalSpecies
import com.example.data.AnimalStatus
import com.example.data.ApplicationStatus
import com.example.data.HouseholdType
import com.example.data.LostFoundPost
import com.example.data.MedicalRecord
import com.example.data.MedicalRecordType
import com.example.data.ModerationReason
import com.example.data.UiState
import com.example.data.UserPersona
import com.example.ui.components.AddLostFoundDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.MedicalPassportSheet
import com.example.ui.components.ModerationReportDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.VerifiedShelterBadge
import com.example.ui.components.animalPhotoRes
import com.example.ui.i18n.LocalizedStrings
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor

@Composable
fun AdoptScreen(
  animalsState: UiState<List<AnimalProfile>>,
  applicationsState: UiState<List<AdoptionApplication>>,
  lostFoundState: UiState<List<LostFoundPost>> = UiState.Success(emptyList()),
  medicalRecordsState: UiState<List<MedicalRecord>> = UiState.Success(emptyList()),
  strings: LocalizedStrings = stringsFor(AppLanguage.EN),
  activeRescueCount: Int,
  pantryCount: Int,
  currentUserId: String,
  persona: UserPersona,
  displayName: String,
  onApplyAdoption: (AnimalProfile, String, HouseholdType, String) -> Unit,
  onAdvanceAnimalStatus: (String, AnimalStatus) -> Unit,
  onSubmitFlag: (String, String, ModerationReason, String) -> Unit,
  onGoToRescue: () -> Unit,
  onAddLostFound: (String, AnimalSpecies, String, String, String, String, String, String, String) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
  onMarkReunited: (String) -> Unit = {},
  onAddMedicalRecord: (String, String, MedicalRecordType, String, String, String, Long, String) -> Unit = { _, _, _, _, _, _, _, _ -> },
  onOpenChat: (threadKey: String, title: String, otherUserId: String?) -> Unit = { _, _, _ -> },
) {
  var sectionIndex by remember { mutableIntStateOf(0) }
  var selectedFilter by remember { mutableStateOf("All") }
  var selectedAnimal by remember { mutableStateOf<AnimalProfile?>(null) }
  var passportAnimal by remember { mutableStateOf<AnimalProfile?>(null) }
  var flaggingAnimal by remember { mutableStateOf<AnimalProfile?>(null) }
  var showLostFoundDialog by remember { mutableStateOf(false) }

  val filters = listOf("All", "Aspin", "Puspin", "Available", "Reserved", "In Treatment")

  val allAnimals = (animalsState as? UiState.Success)?.data.orEmpty()
  val filteredAnimals = remember(allAnimals, selectedFilter) {
    when (selectedFilter) {
      "Aspin" -> allAnimals.filter { it.species == AnimalSpecies.ASPIN.name }
      "Puspin" -> allAnimals.filter { it.species == AnimalSpecies.PUSPIN.name }
      "Available" -> allAnimals.filter { it.status == AnimalStatus.AVAILABLE.name }
      "Reserved" -> allAnimals.filter { it.status == AnimalStatus.RESERVED.name }
      "In Treatment" -> allAnimals.filter { it.status == AnimalStatus.IN_TREATMENT.name }
      else -> allAnimals
    }
  }
  val myApps = (applicationsState as? UiState.Success)?.data.orEmpty()
  val lostFoundList = (lostFoundState as? UiState.Success)?.data.orEmpty()
  val medicalRecords = (medicalRecordsState as? UiState.Success)?.data.orEmpty()

  Column(modifier = Modifier.fillMaxSize()) {
    val sections = listOf(strings.tabAdopt, strings.lostAndFound)
    SingleChoiceSegmentedButtonRow(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
      sections.forEachIndexed { idx, label ->
        SegmentedButton(
          selected = sectionIndex == idx,
          onClick = { sectionIndex = idx },
          shape = SegmentedButtonDefaults.itemShape(index = idx, count = sections.size),
          modifier = Modifier.testTag("adopt_section_$idx"),
        ) {
          Text(label)
        }
      }
    }

    if (sectionIndex == 1) {
      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().weight(1f),
      ) {
        item {
          SectionHeader(
            title = strings.lostAndFound,
            subtitle = "Report missing or found pets by Barangay & City",
          )
        }
        item {
          Button(
            onClick = { showLostFoundDialog = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("open_lf_dialog_button"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Post Lost / Found Pet")
          }
        }
        if (lostFoundList.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Rounded.Pets,
              title = "No active Lost & Found posts",
              subtitle = "Share photos and barangay landmarks to reunite pets safely.",
            )
          }
        } else {
          items(lostFoundList, key = { it.id }) { post ->
            val isLost = post.postType == "LOST"
            val isReunited = post.status == "REUNITED"
            ElevatedCard(
              shape = MaterialTheme.shapes.medium,
              colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
              modifier = Modifier.fillMaxWidth().testTag("lf_card_${post.id}"),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(
                      label = post.postType,
                      containerColor = if (isLost) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                      contentColor = if (isLost) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    StatusBadge(
                      label = if (isReunited) "Reunited" else "Open",
                      containerColor = if (isReunited) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                      contentColor = if (isReunited) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Text(AnimalSpecies.safeOf(post.species).label, style = MaterialTheme.typography.labelSmall)
                }
                Text(post.petName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${post.barangay}, ${post.city}${if (post.province.isNotBlank()) " · ${post.province}" else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(post.description, style = MaterialTheme.typography.bodyMedium)
                Text("Contact: ${post.contactHint}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  OutlinedButton(
                    onClick = { onOpenChat("lf_${post.id}", "Lost/Found: ${post.petName}", post.ownerId) },
                    modifier = Modifier.weight(1f),
                  ) {
                    Icon(Icons.Outlined.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Message")
                  }
                  if (post.ownerId == currentUserId && !isReunited) {
                    Button(
                      onClick = { onMarkReunited(post.id) },
                      modifier = Modifier.weight(1f),
                    ) {
                      Text("Mark Reunited")
                    }
                  }
                }
              }
            }
          }
        }
      }
    } else {
  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxWidth().weight(1f),
  ) {
    // Editorial Hero Card
    item {
      HeroSanctuaryBanner(
        headline = strings.heroHeadline,
        adoptableLabel = strings.adoptableLabel,
        activeRescuesLabel = strings.activeRescuesLabel,
        pantriesLabel = strings.pantriesLabel,
        adoptableCount = allAnimals.count { it.status == AnimalStatus.AVAILABLE.name },
        activeRescueCount = activeRescueCount,
        pantryCount = pantryCount,
        persona = persona,
        onGoToRescue = onGoToRescue,
      )
    }

    // Active Adoption Applications live tracker
    if (myApps.isNotEmpty()) {
      item {
        SectionHeader(
          title = "Your Adoption Tracker",
          subtitle = "Updates appear live as shelters review your application",
        )
      }
      items(myApps, key = { it.id }) { app ->
        AdoptionTrackerCard(app)
      }
    }

    // Filter chips
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
          title = "Adoptable Aspins & Puspins",
          subtitle = "Verified Philippine partner shelters synced in real time",
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        ) {
          filters.forEach { label ->
            FilterChip(
              selected = selectedFilter == label,
              onClick = { selectedFilter = label },
              label = { Text(label) },
              modifier = Modifier.testTag("adopt_filter_${label.lowercase().replace(" ", "_")}"),
            )
          }
        }
      }
    }

    when (animalsState) {
      is UiState.Loading -> {
        item {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .fillMaxWidth()
              .padding(32.dp),
          ) {
            CircularProgressIndicator()
          }
        }
      }
      is UiState.Error -> {
        item {
          EmptyStateCard(
            icon = Icons.Rounded.Pets,
            title = "Couldn't load shelter listings",
            subtitle = animalsState.message,
          )
        }
      }
      is UiState.Success -> {
        if (filteredAnimals.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Outlined.FavoriteBorder,
              title = "No matching pets right now",
              subtitle = "Try another filter or publish a rescue from the Desk tab.",
            )
          }
        } else {
          items(filteredAnimals, key = { it.id }) { animal ->
            AnimalCard(
              animal = animal,
              onClick = { selectedAnimal = animal },
            )
          }
        }
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
    }
  }

  selectedAnimal?.let { animal ->
    val liveAnimal = allAnimals.firstOrNull { it.id == animal.id } ?: animal
    AnimalDetailSheet(
      animal = liveAnimal,
      isOwner = liveAnimal.ownerId == currentUserId,
      defaultApplicantName = displayName,
      onDismiss = { selectedAnimal = null },
      onApply = { name, household, notes ->
        onApplyAdoption(liveAnimal, name, household, notes)
        selectedAnimal = null
      },
      onAdvanceStatus = { nextStatus ->
        onAdvanceAnimalStatus(liveAnimal.id, nextStatus)
      },
      onOpenPassport = {
        selectedAnimal = null
        passportAnimal = liveAnimal
      },
      onMessageShelter = {
        selectedAnimal = null
        onOpenChat("adopt_${liveAnimal.id}", "Chat: ${liveAnimal.name}", liveAnimal.ownerId)
      },
      onFlag = {
        selectedAnimal = null
        flaggingAnimal = liveAnimal
      },
    )
  }

  passportAnimal?.let { animal ->
    MedicalPassportSheet(
      animal = animal,
      records = medicalRecords,
      canAddRecord = animal.ownerId == currentUserId || persona.isRescuerOrShelter(),
      onAddRecord = onAddMedicalRecord,
      onDismiss = { passportAnimal = null },
    )
  }

  if (showLostFoundDialog) {
    AddLostFoundDialog(
      onDismiss = { showLostFoundDialog = false },
      onSubmit = { type, sp, name, region, prov, city, brgy, desc, contact ->
        onAddLostFound(type, sp, name, region, prov, city, brgy, desc, contact)
        showLostFoundDialog = false
      },
    )
  }

  flaggingAnimal?.let { animal ->
    ModerationReportDialog(
      targetTitle = animal.name,
      onDismiss = { flaggingAnimal = null },
      onSubmit = { reason, details ->
        onSubmitFlag("ANIMAL", animal.id, reason, details)
        flaggingAnimal = null
      },
    )
  }
}

@Composable
private fun HeroSanctuaryBanner(
  headline: String,
  adoptableLabel: String,
  activeRescuesLabel: String,
  pantriesLabel: String,
  adoptableCount: Int,
  activeRescueCount: Int,
  pantryCount: Int,
  persona: UserPersona,
  onGoToRescue: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(MaterialTheme.shapes.extraLarge),
  ) {
    LocalDrawableImage(
      resId = R.drawable.img_hero_sanctuary_1798126902902,
      contentDescription = "Sunlit Philippine animal sanctuary with Aspin and Puspin",
      modifier = Modifier
        .fillMaxWidth()
        .height(210.dp),
    )
    Box(
      modifier = Modifier
        .matchParentSize()
        .background(
          Brush.verticalGradient(
            listOf(
              Color.Black.copy(alpha = 0.25f),
              Color(0xFF0A2E23).copy(alpha = 0.88f),
            )
          )
        )
    )
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
    ) {
      Surface(
        color = Color.White.copy(alpha = 0.20f),
        shape = RoundedCornerShape(50),
      ) {
        Text(
          text = "${persona.label} view",
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
      Spacer(Modifier.height(14.dp))
      Text(
        text = headline,
        style = MaterialTheme.typography.headlineMedium,
        color = Color.White,
      )
      Spacer(Modifier.height(14.dp))
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        HeroMetricPill("$adoptableCount", adoptableLabel, Modifier.weight(1f))
        HeroMetricPill("$activeRescueCount", activeRescuesLabel, Modifier.weight(1f).clickable(onClick = onGoToRescue))
        HeroMetricPill("$pantryCount", pantriesLabel, Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun HeroMetricPill(value: String, label: String, modifier: Modifier = Modifier) {
  Surface(
    color = Color.White.copy(alpha = 0.16f),
    shape = RoundedCornerShape(14.dp),
    modifier = modifier,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.9f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun AnimalCard(
  animal: AnimalProfile,
  onClick: () -> Unit,
) {
  val statusEnum = AnimalStatus.safeOf(animal.status)
  val (statusBg, statusFg) = when (statusEnum) {
    AnimalStatus.AVAILABLE -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    AnimalStatus.RESERVED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    AnimalStatus.IN_TREATMENT -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    AnimalStatus.RESCUED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    AnimalStatus.ADOPTED -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
  }

  ElevatedCard(
    onClick = onClick,
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.elevatedCardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("animal_card_${animal.id}"),
  ) {
    Column {
      Box {
        LocalDrawableImage(
          resId = animalPhotoRes(animal.photoKey),
          contentDescription = "${animal.name}, ${animal.species} at ${animal.shelterName}",
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f),
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(12.dp),
        ) {
          StatusBadge(
            label = AnimalSpecies.safeOf(animal.species).label,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
            contentColor = MaterialTheme.colorScheme.onSurface,
          )
          StatusBadge(
            label = statusEnum.label,
            containerColor = statusBg,
            contentColor = statusFg,
          )
        }
      }

      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "${animal.name} • ${animal.ageLabel}",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (animal.shelterVerified) {
            VerifiedShelterBadge()
          }
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.LocationOn,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = "${animal.shelterName} · ${animal.barangay}, ${animal.city}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(Modifier.height(8.dp))
        Text(
          text = animal.description,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (animal.vaccinated) {
            StatusBadge(
              label = "Vaccinated",
              containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          if (animal.neutered) {
            StatusBadge(
              label = "Kapon / Neutered",
              containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AdoptionTrackerCard(app: AdoptionApplication) {
  val status = ApplicationStatus.safeOf(app.status)
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(14.dp),
    ) {
      Icon(
        imageVector = if (status == ApplicationStatus.APPROVED) Icons.Rounded.CheckCircle else Icons.Outlined.HealthAndSafety,
        contentDescription = null,
        tint = if (status == ApplicationStatus.APPROVED) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(24.dp),
      )
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = app.animalName,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${HouseholdType.safeOf(app.householdType).label} · ${app.experienceNotes}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (app.interviewNote.isNotBlank()) {
          Text(
            text = "Shelter note: ${app.interviewNote}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
      Spacer(Modifier.width(8.dp))
      StatusBadge(
        label = status.label,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnimalDetailSheet(
  animal: AnimalProfile,
  isOwner: Boolean,
  defaultApplicantName: String,
  onDismiss: () -> Unit,
  onApply: (String, HouseholdType, String) -> Unit,
  onAdvanceStatus: (AnimalStatus) -> Unit,
  onOpenPassport: () -> Unit,
  onMessageShelter: () -> Unit,
  onFlag: () -> Unit,
) {
  val statusEnum = AnimalStatus.safeOf(animal.status)
  var showApplyForm by remember { mutableStateOf(false) }
  var applicantName by remember { mutableStateOf(defaultApplicantName) }
  var householdType by remember { mutableStateOf(HouseholdType.HOUSE_WITH_YARD) }
  var experienceNotes by remember { mutableStateOf("") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
  ) {
    Column(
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
        Text(
          text = animal.name,
          style = MaterialTheme.typography.headlineMedium,
        )
        Row {
          IconButton(onClick = onFlag) {
            Icon(
              Icons.Outlined.Flag,
              contentDescription = "Report listing",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Close pet details")
          }
        }
      }

      LocalDrawableImage(
        resId = animalPhotoRes(animal.photoKey),
        contentDescription = animal.name,
        modifier = Modifier
          .fillMaxWidth()
          .height(200.dp)
          .clip(MaterialTheme.shapes.large),
      )

      Spacer(Modifier.height(14.dp))
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        StatusBadge(
          label = AnimalSpecies.safeOf(animal.species).label,
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        StatusBadge(
          label = statusEnum.label,
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        if (animal.shelterVerified) VerifiedShelterBadge()
      }

      Spacer(Modifier.height(10.dp))
      Text(
        text = "${animal.shelterName} • ${animal.barangay}, ${animal.city}",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = animal.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (animal.temperament.isNotBlank() || animal.specialNeeds.isNotBlank()) {
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (animal.temperament.isNotBlank()) {
            StatusBadge("Temperament: ${animal.temperament}", MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.colorScheme.onSurface)
          }
          if (animal.specialNeeds.isNotBlank()) {
            StatusBadge("Care: ${animal.specialNeeds}", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
          }
        }
      }

      Spacer(Modifier.height(12.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
          onClick = onOpenPassport,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).testTag("open_passport_button"),
        ) {
          Icon(Icons.Outlined.MedicalServices, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Medical Card")
        }
        OutlinedButton(
          onClick = onMessageShelter,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).testTag("message_shelter_button"),
        ) {
          Icon(Icons.Outlined.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Chat Shelter")
        }
      }

      // Shelter Staff live status control (only visible for owner to align with zero-trust rules)
      if (isOwner) {
        statusEnum.nextStatus()?.let { nextStatus ->
          Spacer(Modifier.height(14.dp))
          OutlinedButton(
            onClick = { onAdvanceStatus(nextStatus) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("advance_animal_status_button"),
          ) {
            Text("Shelter Update: Mark as ${nextStatus.label}")
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
          }
        }
      }

      Spacer(Modifier.height(16.dp))
      if (statusEnum != AnimalStatus.ADOPTED) {
        AnimatedVisibility(visible = !showApplyForm) {
          Button(
            onClick = { showApplyForm = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("open_apply_adoption_button"),
          ) {
            Text("Apply to Adopt ${animal.name}")
          }
        }

        AnimatedVisibility(visible = showApplyForm) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Adoption Application",
              style = MaterialTheme.typography.titleMedium,
            )
            OutlinedTextField(
              value = applicantName,
              onValueChange = { applicantName = it.take(80) },
              label = { Text("Your full name") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
              HouseholdType.entries.forEach { type ->
                FilterChip(
                  selected = householdType == type,
                  onClick = { householdType = type },
                  label = { Text(type.label) },
                )
              }
            }
            OutlinedTextField(
              value = experienceNotes,
              onValueChange = { experienceNotes = it.take(500) },
              label = { Text("Tell the shelter about your home & pet experience") },
              minLines = 2,
              maxLines = 4,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("adoption_notes_input"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              TextButton(onClick = { showApplyForm = false }) {
                Text("Cancel")
              }
              Button(
                onClick = {
                  onApply(
                    applicantName.trim().ifBlank { "Community Adopter" },
                    householdType,
                    experienceNotes.trim().ifBlank { "Ready to provide a loving indoor home." },
                  )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .weight(1f)
                  .testTag("submit_adoption_button"),
              ) {
                Text("Submit Application")
              }
            }
          }
        }
      }
    }
  }
}
