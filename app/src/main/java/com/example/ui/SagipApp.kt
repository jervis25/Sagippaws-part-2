package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.signOutSafely
import com.example.data.RescueStatus
import com.example.data.SagipRepository
import com.example.data.UiState
import com.example.data.UserPersona
import com.example.data.observeNetworkConnectivity
import com.example.ui.components.EmergencySosSheet
import com.example.ui.components.SyncStatusPill
import com.example.ui.screens.AboutAppContent
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AdoptScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ProfileDeskScreen
import com.example.ui.screens.RescueScreen
import com.example.ui.screens.SafetyScreen
import com.example.ui.screens.VolunteerScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

import android.content.Context
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material3.AssistChip
import com.example.ui.components.LiveChatSheet
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalizedStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AdoptionPipelineScreen
import com.example.ui.screens.AnalyticsKycScreen
import com.example.ui.screens.DonateHubScreen

private enum class SagipTab(
  val activeIcon: ImageVector,
  val inactiveIcon: ImageVector,
) {
  ADOPT(Icons.Rounded.Pets, Icons.Outlined.Pets),
  RESCUE(Icons.Rounded.HealthAndSafety, Icons.Outlined.HealthAndSafety),
  VOLUNTEER(Icons.Rounded.VolunteerActivism, Icons.Outlined.VolunteerActivism),
  SAFETY(Icons.Rounded.Shield, Icons.Outlined.Shield),
  PIPELINE(Icons.Rounded.AssignmentTurnedIn, Icons.Outlined.AssignmentTurnedIn),
  ANALYTICS(Icons.Rounded.Analytics, Icons.Outlined.Analytics),
  DESK(Icons.Rounded.Person, Icons.Outlined.Person),
}

private fun SagipTab.localizedLabel(s: LocalizedStrings, isRescuer: Boolean): String = when (this) {
  SagipTab.ADOPT -> if (isRescuer) s.tabAnimals else s.tabAdopt
  SagipTab.RESCUE -> if (isRescuer) s.tabDispatch else s.tabRescue
  SagipTab.VOLUNTEER -> s.donationHub.substringBefore(" ")
  SagipTab.SAFETY -> s.tabSafety
  SagipTab.PIPELINE -> s.tabPipeline
  SagipTab.ANALYTICS -> s.tabAnalytics
  SagipTab.DESK -> s.tabDesk
}

@Composable
fun SagipApp() {
  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth ->
      currentUser = auth.currentUser
    }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  val user = currentUser
  if (user == null) {
    AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
  } else {
    val uid = user.uid
    key(uid) {
      SagipAuthenticatedShell(
        currentUserId = uid,
        displayName = user.displayName.orEmpty().ifBlank { "Community Member" },
        email = user.email.orEmpty(),
        onSignedOut = { currentUser = null },
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SagipAuthenticatedShell(
  currentUserId: String,
  displayName: String,
  email: String,
  onSignedOut: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val prefs = remember(context) { context.getSharedPreferences("sagip_prefs", Context.MODE_PRIVATE) }

  var language by remember {
    val saved = prefs.getString("app_lang", AppLanguage.EN.name)
    mutableStateOf(if (saved == AppLanguage.FIL.name) AppLanguage.FIL else AppLanguage.EN)
  }
  val strings = stringsFor(language)

  fun setAppLanguage(next: AppLanguage) {
    language = next
    prefs.edit().putString("app_lang", next.name).apply()
  }

  val viewModel: SagipViewModel = viewModel(
    key = currentUserId,
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) {
          "APPLICATION_KEY missing from CreationExtras"
        }
        val databaseId = app.getString(R.string.firestore_database_id)
        val db = FirebaseFirestore.getInstance(databaseId)
        val appPrefs = app.getSharedPreferences("sagip_prefs", Context.MODE_PRIVATE)
        val savedPersona = UserPersona.safeOf(
          appPrefs.getString("active_persona_$currentUserId", UserPersona.ADOPTER.name).orEmpty()
        )
        val currentFbUser = Firebase.auth.currentUser
        SagipViewModel(
          repository = SagipRepository(db),
          currentUserId = currentUserId,
          initialDisplayName = displayName,
          userEmail = currentFbUser?.email ?: email,
          initialPersona = savedPersona,
          onPersonaPersisted = { persona ->
            appPrefs.edit().putString("active_persona_$currentUserId", persona.name).apply()
          },
        )
      }
    },
  )

  val isOnline by remember(context) {
    context.observeNetworkConnectivity()
  }.collectAsStateWithLifecycle(initialValue = true)

  val userProfileState by viewModel.userProfile.collectAsStateWithLifecycle()
  val animalsState by viewModel.animals.collectAsStateWithLifecycle()
  val straysState by viewModel.strayReports.collectAsStateWithLifecycle()
  val myAppsState by viewModel.myApplications.collectAsStateWithLifecycle()
  val shelterAppsState by viewModel.shelterApplications.collectAsStateWithLifecycle()
  val shiftsState by viewModel.volunteerShifts.collectAsStateWithLifecycle()
  val mySignupsState by viewModel.myShiftSignups.collectAsStateWithLifecycle()
  val pantriesState by viewModel.pantries.collectAsStateWithLifecycle()
  val myPledgesState by viewModel.myPledges.collectAsStateWithLifecycle()
  val myFlagsState by viewModel.myContentReports.collectAsStateWithLifecycle()
  val lostFoundState by viewModel.lostFoundPosts.collectAsStateWithLifecycle()
  val donationsState by viewModel.donations.collectAsStateWithLifecycle()
  val medicalState by viewModel.medicalRecords.collectAsStateWithLifecycle()
  val chatState by viewModel.chatMessages.collectAsStateWithLifecycle()
  val kycState by viewModel.verificationRequests.collectAsStateWithLifecycle()

  val activePersona by viewModel.activePersona.collectAsStateWithLifecycle()
  val approvedRoles by viewModel.approvedRoles.collectAsStateWithLifecycle()
  val isSuperAdmin by viewModel.isSuperAdmin.collectAsStateWithLifecycle()
  val adminKycState by viewModel.adminVerificationRequests.collectAsStateWithLifecycle()
  val adminUsersState by viewModel.adminAllUsers.collectAsStateWithLifecycle()
  val adminReportsState by viewModel.adminContentReports.collectAsStateWithLifecycle()
  val pendingAdminKycCount = (adminKycState as? UiState.Success)?.data
    ?.count { it.status == "PENDING_REVIEW" } ?: 0
  val isRescuerMode = activePersona.isRescuerOrShelter() && activePersona in approvedRoles

  val visibleTabs = remember(isRescuerMode) {
    if (isRescuerMode) {
      listOf(SagipTab.RESCUE, SagipTab.ADOPT, SagipTab.PIPELINE, SagipTab.ANALYTICS, SagipTab.DESK)
    } else {
      listOf(SagipTab.ADOPT, SagipTab.RESCUE, SagipTab.VOLUNTEER, SagipTab.SAFETY, SagipTab.DESK)
    }
  }

  var currentTab by rememberSaveable { mutableStateOf(SagipTab.ADOPT) }
  var showAboutScreen by rememberSaveable { mutableStateOf(false) }
  var showAdminPanel by rememberSaveable { mutableStateOf(false) }
  var showSosSheet by remember { mutableStateOf(false) }
  var chatTarget by remember { mutableStateOf<Triple<String, String, String?>?>(null) }
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(visibleTabs) {
    if (currentTab !in visibleTabs) {
      currentTab = visibleTabs.first()
    }
  }

  LaunchedEffect(isSuperAdmin) {
    if (!isSuperAdmin && showAdminPanel) {
      showAdminPanel = false
    }
  }

  BackHandler(enabled = showAdminPanel || showAboutScreen || currentTab != visibleTabs.first()) {
    when {
      showAdminPanel -> showAdminPanel = false
      showAboutScreen -> showAboutScreen = false
      else -> currentTab = visibleTabs.first()
    }
  }

  LaunchedEffect(viewModel) {
    viewModel.messages.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  val activeRescueCount = (straysState as? UiState.Success)?.data
    ?.count { it.status != RescueStatus.AT_SHELTER.name } ?: 0
  val pantryCount = (pantriesState as? UiState.Success)?.data?.size ?: 0
  val chatList = (chatState as? UiState.Success)?.data.orEmpty()

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useRail) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
          Spacer(Modifier.size(16.dp))
          visibleTabs.forEach { tab ->
            val selected = !showAboutScreen && currentTab == tab
            val label = tab.localizedLabel(strings, isRescuerMode)
            NavigationRailItem(
              selected = selected,
              onClick = {
                showAboutScreen = false
                currentTab = tab
              },
              icon = { Icon(if (selected) tab.activeIcon else tab.inactiveIcon, contentDescription = label) },
              label = { Text(label) },
              modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
            )
          }
        }
      }

      Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
          TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
              titleContentColor = MaterialTheme.colorScheme.onBackground,
            ),
            navigationIcon = {
              if (showAboutScreen) {
                IconButton(
                  onClick = { showAboutScreen = false },
                  modifier = Modifier.testTag("about_back_button"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                  )
                }
              }
            },
            title = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = if (showAboutScreen) strings.aboutTitle else "SagipPaws",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
                if (!showAboutScreen) {
                  Spacer(Modifier.width(6.dp))
                  SyncStatusPill(isOnline = isOnline)
                }
              }
            },
            actions = {
              if (!showAboutScreen) {
                AssistChip(
                  onClick = {
                    setAppLanguage(if (language == AppLanguage.EN) AppLanguage.FIL else AppLanguage.EN)
                  },
                  label = { Text(language.code, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                  modifier = Modifier.testTag("top_lang_toggle"),
                )
                IconButton(
                  onClick = { chatTarget = Triple("general_dispatch", strings.chatTitle, null) },
                  modifier = Modifier.testTag("top_chat_button"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Chat,
                    contentDescription = strings.chatTitle,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
                IconButton(
                  onClick = { showAboutScreen = true },
                  modifier = Modifier.testTag("top_about_button"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "App information and creator credits",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              IconButton(
                onClick = { showSosSheet = true },
                modifier = Modifier.testTag("top_sos_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Emergency,
                  contentDescription = "Emergency animal welfare hotlines",
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            },
          )
        },
        bottomBar = {
          if (!useRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
              visibleTabs.forEach { tab ->
                val selected = !showAboutScreen && currentTab == tab
                val label = tab.localizedLabel(strings, isRescuerMode)
                NavigationBarItem(
                  selected = selected,
                  onClick = {
                    showAboutScreen = false
                    currentTab = tab
                  },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                      contentDescription = label,
                    )
                  },
                  label = { Text(label, maxLines = 1) },
                  modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                )
              }
            }
          }
        },
        modifier = Modifier.weight(1f),
      ) { innerPadding ->
        Box(
          contentAlignment = Alignment.TopCenter,
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 760.dp),
          ) {
            if (showAdminPanel && isSuperAdmin) {
              AdminPanelScreen(
                allKycState = adminKycState,
                allUsersState = adminUsersState,
                allReportsState = adminReportsState,
                onReviewKyc = { reqId, applicantId, role, note ->
                  viewModel.reviewVerificationRequest(reqId, applicantId, role, note)
                },
                onSetUserRoles = { uid, roles ->
                  viewModel.setUserApprovedRoles(uid, roles)
                },
                onUpdateReportStatus = { reportId, status ->
                  viewModel.updateContentReportStatus(reportId, status)
                },
                onBack = { showAdminPanel = false },
              )
            } else if (showAboutScreen) {
              AboutAppContent()
            } else Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
              when (tab) {
                SagipTab.ADOPT -> AdoptScreen(
                  animalsState = animalsState,
                  applicationsState = myAppsState,
                  lostFoundState = lostFoundState,
                  medicalRecordsState = medicalState,
                  strings = strings,
                  activeRescueCount = activeRescueCount,
                  pantryCount = pantryCount,
                  currentUserId = currentUserId,
                  persona = activePersona,
                  displayName = displayName,
                  onApplyAdoption = { animal, name, house, notes ->
                    viewModel.submitAdoption(animal, name, house, notes)
                  },
                  onAdvanceAnimalStatus = { id, next ->
                    viewModel.advanceAnimalStatus(id, next)
                  },
                  onSubmitFlag = { type, id, reason, details ->
                    viewModel.submitModerationReport(type, id, reason, details)
                  },
                  onGoToRescue = { currentTab = SagipTab.RESCUE },
                  onAddLostFound = { type, sp, name, reg, prov, city, brgy, desc, contact ->
                    viewModel.addLostFoundPost(type, sp, name, reg, prov, city, brgy, desc, contact)
                  },
                  onMarkReunited = { id -> viewModel.markLostFoundReunited(id) },
                  onAddMedicalRecord = { aid, aname, type, title, clinic, date, cost, notes ->
                    viewModel.addMedicalRecord(aid, aname, type, title, clinic, date, cost, notes)
                  },
                  onOpenChat = { key, title, otherId -> chatTarget = Triple(key, title, otherId) },
                )

                SagipTab.RESCUE -> RescueScreen(
                  straysState = straysState,
                  currentUserId = currentUserId,
                  canClaimRescue = UserPersona.RESCUER in approvedRoles || UserPersona.SHELTER_STAFF in approvedRoles,
                  strings = strings,
                  onSubmitStray = { type, urgency, category, reg, prov, brgy, city, landmark, notes, lat, lng, uri ->
                    viewModel.submitStrayReport(type, urgency, category, reg, prov, brgy, city, landmark, notes, lat, lng, uri)
                  },
                  onClaimRescue = { id -> viewModel.claimRescue(id) },
                  onAdvanceStatus = { id, next -> viewModel.advanceRescueStatus(id, next) },
                  onFlagReport = { type, id, reason, details ->
                    viewModel.submitModerationReport(type, id, reason, details)
                  },
                )

                SagipTab.VOLUNTEER -> DonateHubScreen(
                  donationsState = donationsState,
                  shiftsState = shiftsState,
                  mySignupsState = mySignupsState,
                  pantriesState = pantriesState,
                  defaultDonorName = displayName,
                  onSubmitDonation = { donor, shelter, channel, amount, purpose, ref ->
                    viewModel.submitDonation(donor, shelter, channel, amount, purpose, ref)
                  },
                  onToggleShift = { shift, joined -> viewModel.toggleShift(shift, joined) },
                  onPledgePantry = { pantry, items, qty -> viewModel.pledgePantry(pantry, items, qty) },
                )

                SagipTab.SAFETY -> SafetyScreen(
                  isOnline = isOnline,
                  language = language,
                  onSubmitGeneralReport = { type, id, reason, details ->
                    viewModel.submitModerationReport(type, id, reason, details)
                  },
                )

                SagipTab.PIPELINE -> AdoptionPipelineScreen(
                  shelterApplicationsState = shelterAppsState,
                  onUpdateApplicationStatus = { id, next, note ->
                    viewModel.updateApplicationStatus(id, next, note)
                  },
                  onOpenChat = { key, title, otherId -> chatTarget = Triple(key, title, otherId) },
                )

                SagipTab.ANALYTICS -> AnalyticsKycScreen(
                  animalsState = animalsState,
                  straysState = straysState,
                  donationsState = donationsState,
                  medicalState = medicalState,
                  verificationRequestsState = kycState,
                  onSubmitKyc = { payload ->
                    viewModel.submitVerificationRequest(payload)
                  },
                )

                SagipTab.DESK -> ProfileDeskScreen(
                  displayName = displayName,
                  email = email,
                  currentUserId = currentUserId,
                  language = language,
                  onSelectLanguage = ::setAppLanguage,
                  profileState = userProfileState,
                  activePersona = activePersona,
                  approvedRoles = approvedRoles,
                  isSuperAdmin = isSuperAdmin,
                  pendingAdminKycCount = pendingAdminKycCount,
                  onOpenAdminPanel = { showAdminPanel = true },
                  verificationRequestsState = kycState,
                  onSubmitKyc = { payload ->
                    viewModel.submitVerificationRequest(payload)
                  },
                  myApplicationsState = myAppsState,
                  shelterApplicationsState = shelterAppsState,
                  straysState = straysState,
                  shiftSignupsState = mySignupsState,
                  pledgesState = myPledgesState,
                  contentReportsState = myFlagsState,
                  onSwitchPersona = { viewModel.switchPersona(it) },
                  onSavePrivateInfo = { reg, prov, brgy, city, phone ->
                    viewModel.saveProfileDetails(reg, prov, brgy, city, phone)
                  },
                  onAddAnimal = { name, sp, age, gender, status, shelter, reg, prov, brgy, city, temp, needs, desc, vacc, neut, photo ->
                    viewModel.addAdoptablePet(name, sp, age, gender, status, shelter, reg, prov, brgy, city, temp, needs, desc, vacc, neut, photo)
                  },
                  onUpdateApplicationStatus = { id, next, note ->
                    viewModel.updateApplicationStatus(id, next, note)
                  },
                  onOpenChat = { chatTarget = Triple("general_dispatch", strings.chatTitle, null) },
                  onSignOut = {
                    signOutSafely(credentialManager, scope, onSignOutComplete = onSignedOut)
                  },
                )
              }
            }
          }
        }
      }
    }
  }

  chatTarget?.let { (threadKey, title, otherId) ->
    LiveChatSheet(
      messages = chatList,
      currentUserId = currentUserId,
      currentUserName = displayName,
      threadTitle = title,
      threadKey = threadKey,
      otherParticipantId = otherId,
      onSendMessage = { sender, key, text, other ->
        viewModel.sendChatMessage(sender, key, text, other)
      },
      onMarkRead = { viewModel.markMessageRead(it) },
      onDismiss = { chatTarget = null },
    )
  }

  if (showSosSheet) {
    EmergencySosSheet(
      context = context,
      onDismiss = { showSosSheet = false },
    )
  }
}
