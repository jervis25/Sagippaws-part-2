package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdoptionApplication
import com.example.data.AnimalProfile
import com.example.data.AnimalSpecies
import com.example.data.AnimalStatus
import com.example.data.ApplicationStatus
import com.example.data.ChatMessage
import com.example.data.CommunityPantry
import com.example.data.ContentReport
import com.example.data.DonationChannel
import com.example.data.DonationRecord
import com.example.data.HouseholdType
import com.example.data.KycSubmissionPayload
import com.example.data.LostFoundPost
import com.example.data.MedicalRecord
import com.example.data.MedicalRecordType
import com.example.data.ModerationReason
import com.example.data.OFFICIAL_ADMIN_EMAIL
import com.example.data.PantryPledge
import com.example.data.ReportCategory
import com.example.data.RescueStatus
import com.example.data.RescueUrgency
import com.example.data.SagipRepository
import com.example.data.ShiftSignup
import com.example.data.StrayReport
import com.example.data.UiState
import com.example.data.UserPersona
import com.example.data.UserProfile
import com.example.data.VerificationDocType
import com.example.data.VerificationRequest
import com.example.data.VolunteerShift
import com.example.data.resolveApprovedRoles
import com.example.data.userFriendlyFirestoreMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "SagipVM"
private const val STOP_TIMEOUT_MILLIS = 5000L

@OptIn(ExperimentalCoroutinesApi::class)
class SagipViewModel(
  private val repository: SagipRepository,
  val currentUserId: String,
  private val initialDisplayName: String,
  userEmail: String? = null,
  initialPersona: UserPersona = UserPersona.ADOPTER,
  private val onPersonaPersisted: (UserPersona) -> Unit = {},
) : ViewModel() {

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val messages = _messages.asSharedFlow()

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  // Never trust locally cached elevated persona until server approvedRoles confirms it
  private val _activePersona = MutableStateFlow(UserPersona.ADOPTER)
  val activePersona: StateFlow<UserPersona> = _activePersona.asStateFlow()

  private val _approvedRoles = MutableStateFlow<Set<UserPersona>>(setOf(UserPersona.ADOPTER))
  val approvedRoles: StateFlow<Set<UserPersona>> = _approvedRoles.asStateFlow()

  private var personaWriteInFlight: Boolean = false
  private var hasLocalPersonaChoice: Boolean = false

  private fun <T> Flow<T>.toUiStateFlow(): StateFlow<UiState<T>> =
    map<T, UiState<T>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Stream error", rootError)
        emit(UiState.Error(userFriendlyFirestoreMessage(rootError)))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val userProfile: StateFlow<UiState<UserProfile?>> =
    repository.observeUserProfile(currentUserId).toUiStateFlow()

  val animals: StateFlow<UiState<List<AnimalProfile>>> =
    repository.observeAnimals(currentUserId).toUiStateFlow()

  val strayReports: StateFlow<UiState<List<StrayReport>>> =
    repository.observeStrayReports(currentUserId).toUiStateFlow()

  val myApplications: StateFlow<UiState<List<AdoptionApplication>>> =
    repository.observeMyApplications(currentUserId).toUiStateFlow()

  val shelterApplications: StateFlow<UiState<List<AdoptionApplication>>> =
    repository.observeShelterApplications(currentUserId).toUiStateFlow()

  val volunteerShifts: StateFlow<UiState<List<VolunteerShift>>> =
    repository.observeVolunteerShifts(currentUserId).toUiStateFlow()

  val myShiftSignups: StateFlow<UiState<List<ShiftSignup>>> =
    repository.observeMyShiftSignups(currentUserId).toUiStateFlow()

  val pantries: StateFlow<UiState<List<CommunityPantry>>> =
    repository.observeCommunityPantries(currentUserId).toUiStateFlow()

  val myPledges: StateFlow<UiState<List<PantryPledge>>> =
    repository.observeMyPantryPledges(currentUserId).toUiStateFlow()

  val myContentReports: StateFlow<UiState<List<ContentReport>>> =
    repository.observeMyContentReports(currentUserId).toUiStateFlow()

  val lostFoundPosts: StateFlow<UiState<List<LostFoundPost>>> =
    repository.observeLostFound(currentUserId).toUiStateFlow()

  val donations: StateFlow<UiState<List<DonationRecord>>> =
    repository.observeDonations(currentUserId).toUiStateFlow()

  val medicalRecords: StateFlow<UiState<List<MedicalRecord>>> =
    repository.observeMedicalRecords(currentUserId).toUiStateFlow()

  val chatMessages: StateFlow<UiState<List<ChatMessage>>> =
    repository.observeChatMessages(currentUserId).toUiStateFlow()

  val verificationRequests: StateFlow<UiState<List<VerificationRequest>>> =
    repository.observeMyVerificationRequests(currentUserId).toUiStateFlow()

  val isSuperAdmin: StateFlow<Boolean> =
    repository.observeIsSuperAdmin(userEmail)
      .catch { emit(false) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = false,
      )

  val adminVerificationRequests: StateFlow<UiState<List<VerificationRequest>>> =
    isSuperAdmin.flatMapLatest { admin ->
      if (admin) repository.observeAllVerificationRequests(currentUserId) else flowOf(emptyList())
    }.toUiStateFlow()

  val adminAllUsers: StateFlow<UiState<List<UserProfile>>> =
    isSuperAdmin.flatMapLatest { admin ->
      if (admin) repository.observeAllUsersForAdmin(currentUserId) else flowOf(emptyList())
    }.toUiStateFlow()

  val adminContentReports: StateFlow<UiState<List<ContentReport>>> =
    isSuperAdmin.flatMapLatest { admin ->
      if (admin) repository.observeAllContentReportsForAdmin(currentUserId) else flowOf(emptyList())
    }.toUiStateFlow()

  init {
    viewModelScope.launch {
      repository.ensureUserProfile(initialDisplayName)
      repository.seedInitialCommunityDataIfEmpty()
    }
    viewModelScope.launch {
      userProfile.collect { state ->
        val profile = (state as? UiState.Success)?.data ?: return@collect
        val serverApproved = resolveApprovedRoles(profile.approvedRoles)
        _approvedRoles.value = serverApproved

        if (!serverApproved.contains(_activePersona.value)) {
          _activePersona.value = UserPersona.ADOPTER
          onPersonaPersisted(UserPersona.ADOPTER)
        }

        val remotePersonaRaw = profile.persona
        if (!remotePersonaRaw.isNullOrBlank() && !personaWriteInFlight && !hasLocalPersonaChoice) {
          val remotePersona = UserPersona.safeOf(remotePersonaRaw)
          val effectivePersona = if (serverApproved.contains(remotePersona)) remotePersona else UserPersona.ADOPTER
          _activePersona.value = effectivePersona
          onPersonaPersisted(effectivePersona)
        }
      }
    }
  }

  private fun emitResult(result: Result<Unit>, successMessage: String) {
    result.onSuccess {
      _messages.tryEmit(successMessage)
    }.onFailure { err ->
      _messages.tryEmit(userFriendlyFirestoreMessage(err))
    }
  }

  fun switchPersona(persona: UserPersona) {
    if (!_approvedRoles.value.contains(persona)) {
      _messages.tryEmit(
        "Access locked: KYC verification approval is required to switch to ${persona.label}."
      )
      return
    }
    val previousPersona = _activePersona.value
    hasLocalPersonaChoice = true
    personaWriteInFlight = true
    _activePersona.value = persona
    viewModelScope.launch {
      val result = repository.updatePersona(persona, initialDisplayName)
      personaWriteInFlight = false
      result.onSuccess {
        onPersonaPersisted(persona)
        _messages.tryEmit("Switched view to ${persona.label}")
      }.onFailure { err ->
        _activePersona.value = previousPersona
        onPersonaPersisted(previousPersona)
        _messages.tryEmit(
          "Cannot switch to ${persona.label}: ${userFriendlyFirestoreMessage(err)}"
        )
      }
    }
  }

  fun saveProfileDetails(
    region: String = "",
    province: String = "",
    barangay: String,
    city: String,
    phone: String,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.updateUserLocationAndPhone(region, province, barangay, city, phone)
      _isBusy.value = false
      emitResult(res, "Profile updated privately (RA 10173 protected)")
    }
  }

  fun submitStrayReport(
    animalType: AnimalSpecies,
    urgency: RescueUrgency,
    reportCategory: ReportCategory = ReportCategory.STRAY,
    region: String = "",
    province: String = "",
    barangay: String,
    city: String,
    landmark: String,
    conditionNotes: String,
    rawLat: Double,
    rawLng: Double,
    localPhotoUri: String?,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.submitStrayReport(
        animalType = animalType,
        urgency = urgency,
        reportCategory = reportCategory,
        region = region,
        province = province,
        barangay = barangay,
        city = city,
        landmark = landmark,
        conditionNotes = conditionNotes,
        rawLat = rawLat,
        rawLng = rawLng,
        localPhotoUri = localPhotoUri,
      )
      _isBusy.value = false
      emitResult(res, "Stray alert broadcast live! Address blurred publicly.")
    }
  }

  fun claimRescue(reportId: String) {
    viewModelScope.launch {
      emitResult(repository.claimStrayRescue(reportId), "Rescue claimed — status set to Dispatched")
    }
  }

  fun advanceRescueStatus(reportId: String, nextStatus: RescueStatus) {
    viewModelScope.launch {
      emitResult(repository.advanceStrayStatus(reportId, nextStatus), "Updated live to ${nextStatus.label}")
    }
  }

  fun addAdoptablePet(
    name: String,
    species: AnimalSpecies,
    ageLabel: String,
    gender: String,
    status: AnimalStatus,
    shelterName: String,
    region: String = "",
    province: String = "",
    barangay: String,
    city: String,
    temperament: String = "",
    specialNeeds: String = "",
    description: String,
    vaccinated: Boolean,
    neutered: Boolean,
    photoKey: String,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.addAnimal(
        name = name,
        species = species,
        ageLabel = ageLabel,
        gender = gender,
        status = status,
        shelterName = shelterName,
        region = region,
        province = province,
        barangay = barangay,
        city = city,
        temperament = temperament,
        specialNeeds = specialNeeds,
        description = description,
        vaccinated = vaccinated,
        neutered = neutered,
        photoKey = photoKey,
      )
      _isBusy.value = false
      emitResult(res, "$name published to the live community adoption board")
    }
  }

  fun advanceAnimalStatus(animalId: String, newStatus: AnimalStatus) {
    viewModelScope.launch {
      emitResult(repository.updateAnimalStatus(animalId, newStatus), "Pet status synced live to ${newStatus.label}")
    }
  }

  fun submitAdoption(
    animal: AnimalProfile,
    applicantName: String,
    householdType: HouseholdType,
    experienceNotes: String,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.submitAdoptionApplication(animal, applicantName, householdType, experienceNotes)
      _isBusy.value = false
      emitResult(res, "Application sent for ${animal.name}! Track it live below.")
    }
  }

  fun updateApplicationStatus(
    applicationId: String,
    nextStatus: ApplicationStatus,
    interviewNote: String? = null,
  ) {
    viewModelScope.launch {
      emitResult(
        repository.updateApplicationStatus(applicationId, nextStatus, interviewNote),
        "Application updated to ${nextStatus.label}",
      )
    }
  }

  fun toggleShift(shift: VolunteerShift, alreadyJoined: Boolean) {
    viewModelScope.launch {
      val msg = if (alreadyJoined) "Removed from ${shift.title}" else "You're registered for ${shift.title}!"
      emitResult(repository.toggleShiftSignup(shift, alreadyJoined), msg)
    }
  }

  fun pledgePantry(pantry: CommunityPantry, itemSummary: String, quantityLabel: String) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.pledgePantrySupplies(pantry, itemSummary, quantityLabel)
      _isBusy.value = false
      emitResult(res, "Salamat! Pledge logged for ${pantry.name}")
    }
  }

  fun submitModerationReport(
    targetType: String,
    targetId: String,
    reason: ModerationReason,
    details: String,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.submitModerationReport(targetType, targetId, reason, details)
      _isBusy.value = false
      emitResult(res, "Report submitted to moderation team for review")
    }
  }

  fun addLostFoundPost(
    postType: String,
    species: AnimalSpecies,
    petName: String,
    region: String,
    province: String,
    city: String,
    barangay: String,
    description: String,
    contactHint: String,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.addLostFoundPost(postType, species, petName, region, province, city, barangay, description, contactHint)
      _isBusy.value = false
      emitResult(res, "Posted to the live Lost & Found board")
    }
  }

  fun markLostFoundReunited(postId: String) {
    viewModelScope.launch {
      emitResult(repository.markLostFoundReunited(postId), "Marked as Reunited! Salamat sa komunidad.")
    }
  }

  fun submitDonation(
    donorName: String,
    shelterName: String,
    channel: DonationChannel,
    amountPhp: Long,
    purpose: String,
    referenceCode: String,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.submitDonation(donorName, shelterName, channel, amountPhp, purpose, referenceCode)
      _isBusy.value = false
      emitResult(res, "Salamat! Donation receipt logged via ${channel.label}")
    }
  }

  fun addMedicalRecord(
    animalId: String,
    animalName: String,
    recordType: MedicalRecordType,
    title: String,
    vetClinic: String,
    dateLabel: String,
    costPhp: Long,
    notes: String,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.addMedicalRecord(animalId, animalName, recordType, title, vetClinic, dateLabel, costPhp, notes)
      _isBusy.value = false
      emitResult(res, "Medical passport updated for $animalName")
    }
  }

  fun sendChatMessage(
    senderName: String,
    threadKey: String,
    text: String,
    otherParticipantId: String? = null,
  ) {
    viewModelScope.launch {
      val res = repository.sendChatMessage(senderName, threadKey, text, otherParticipantId)
      res.onFailure { err -> _messages.tryEmit(userFriendlyFirestoreMessage(err)) }
    }
  }

  fun markMessageRead(messageId: String) {
    viewModelScope.launch {
      repository.markMessageRead(messageId)
    }
  }

  private fun requireSuperAdmin(): Boolean {
    if (!isSuperAdmin.value) {
      _messages.tryEmit("Access denied: Admin privileges required.")
      return false
    }
    return true
  }

  fun submitVerificationRequest(payload: KycSubmissionPayload) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.submitVerificationRequest(
        organizationName = payload.organizationName,
        docType = payload.docType,
        referenceNumber = payload.referenceNumber,
        notes = payload.notes,
        applicationRefId = payload.applicationRefId,
        requestedRole = payload.requestedRole,
        shelterBoxPay = payload.shelterBoxPay,
        lgu = payload.lgu,
        barangayId = payload.barangayId,
      )
      _isBusy.value = false
      res.onSuccess { validity ->
        val label = if (validity.status == "VALID_FORMAT") "Valid Format" else "Needs Review"
        val refSuffix = if (payload.applicationRefId.isNotBlank()) " (${payload.applicationRefId})" else ""
        _messages.tryEmit("Submitted$refSuffix · Auto-check: $label · Pending Super Admin approval")
      }.onFailure { err ->
        _messages.tryEmit(userFriendlyFirestoreMessage(err))
      }
    }
  }

  fun reviewVerificationRequest(
    requestId: String,
    applicantId: String,
    approveRole: UserPersona?,
    reviewNote: String,
  ) {
    if (!requireSuperAdmin()) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.reviewVerificationRequest(requestId, applicantId, approveRole, reviewNote)
      _isBusy.value = false
      val label = approveRole?.let { "Approved as ${it.label}" } ?: "Verification request rejected"
      emitResult(res, label)
    }
  }

  fun setUserApprovedRoles(
    targetUserId: String,
    nextRoles: Set<UserPersona>,
  ) {
    if (!requireSuperAdmin()) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.setUserApprovedRoles(targetUserId, nextRoles)
      _isBusy.value = false
      emitResult(res, "Account roles updated")
    }
  }

  fun updateContentReportStatus(
    reportId: String,
    status: String,
  ) {
    if (!requireSuperAdmin()) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.updateContentReportStatus(reportId, status)
      _isBusy.value = false
      emitResult(res, "Moderation report marked $status")
    }
  }
}
