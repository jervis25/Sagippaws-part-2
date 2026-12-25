package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val VISIBILITY_COMMUNITY = "COMMUNITY"

class SagipRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  init {
    // Enable offline disk cache explicitly so drafts & last-seen shelter data survive signal drops
    try {
      val settings = FirebaseFirestoreSettings.Builder()
        .setLocalCacheSettings(
          PersistentCacheSettings.newBuilder()
            .setSizeBytes(50L * 1024L * 1024L)
            .build()
        )
        .build()
      db.firestoreSettings = settings
    } catch (_: IllegalStateException) {
      // Already initialized with settings before first use
    }
  }

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  private fun <T> Flow<T>.logFirestoreErrors(uid: String, operation: OperationType, path: String): Flow<T> =
    catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val toLog = firestoreError ?: (error as? Exception)
      if (toLog != null && auth.currentUser?.uid == uid) {
        handleFirestoreError(toLog, operation, path)
      }
      throw error
    }

  // --- REAL-TIME STREAMS (aligned 1:1 with firestore.rules) ---

  fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
    val path = "users/$userId"
    emitAll(
      db.collection("users").document(userId)
        .snapshots()
        .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logFirestoreErrors(userId, OperationType.GET, path)
    )
  }

  fun observeAnimals(userId: String): Flow<List<AnimalProfile>> = flow {
    val path = "animals"
    emitAll(
      db.collection(path)
        .whereEqualTo("visibility", VISIBILITY_COMMUNITY)
        .snapshots()
        .map { snap ->
          snap.toObjects(AnimalProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logFirestoreErrors(userId, OperationType.LIST, path)
    )
  }

  fun observeStrayReports(userId: String): Flow<List<StrayReport>> = flow {
    val path = "stray_reports"
    emitAll(
      db.collection(path)
        .whereEqualTo("visibility", VISIBILITY_COMMUNITY)
        .snapshots()
        .map { snap ->
          snap.toObjects(StrayReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logFirestoreErrors(userId, OperationType.LIST, path)
    )
  }

  fun observeMyApplications(userId: String): Flow<List<AdoptionApplication>> = flow {
    val path = "adoption_applications"
    emitAll(
      db.collection(path)
        .whereEqualTo("applicantId", userId)
        .snapshots()
        .map { snap ->
          snap.toObjects(AdoptionApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logFirestoreErrors(userId, OperationType.LIST, path)
    )
  }

  fun observeShelterApplications(userId: String): Flow<List<AdoptionApplication>> = flow {
    val path = "adoption_applications"
    emitAll(
      db.collection(path)
        .whereEqualTo("shelterOwnerId", userId)
        .snapshots()
        .map { snap ->
          snap.toObjects(AdoptionApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logFirestoreErrors(userId, OperationType.LIST, path)
    )
  }

  fun observeVolunteerShifts(userId: String): Flow<List<VolunteerShift>> = flow {
    val path = "volunteer_shifts"
    emitAll(
      db.collection(path)
        .whereEqualTo("visibility", VISIBILITY_COMMUNITY)
        .snapshots()
        .map { snap ->
          snap.toObjects(VolunteerShift::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logFirestoreErrors(userId, OperationType.LIST, path)
    )
  }

  fun observeMyShiftSignups(userId: String): Flow<List<ShiftSignup>> = flow {
    val path = "users/$userId/shift_signups"
    emitAll(
      db.collection("users").document(userId).collection("shift_signups")
        .snapshots()
        .map { snap ->
          snap.toObjects(ShiftSignup::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logFirestoreErrors(userId, OperationType.LIST, path)
    )
  }

  fun observeCommunityPantries(userId: String): Flow<List<CommunityPantry>> = flow {
    val path = "community_pantries"
    emitAll(
      db.collection(path)
        .whereEqualTo("visibility", VISIBILITY_COMMUNITY)
        .snapshots()
        .map { snap ->
          snap.toObjects(CommunityPantry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logFirestoreErrors(userId, OperationType.LIST, path)
    )
  }

  fun observeMyPantryPledges(userId: String): Flow<List<PantryPledge>> = flow {
    val path = "users/$userId/pantry_pledges"
    emitAll(
      db.collection("users").document(userId).collection("pantry_pledges")
        .snapshots()
        .map { snap ->
          snap.toObjects(PantryPledge::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logFirestoreErrors(userId, OperationType.LIST, path)
    )
  }

  fun observeMyContentReports(userId: String): Flow<List<ContentReport>> = flow {
    val path = "content_reports"
    emitAll(
      db.collection(path)
        .whereEqualTo("reporterId", userId)
        .snapshots()
        .map { snap ->
          snap.toObjects(ContentReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logFirestoreErrors(userId, OperationType.LIST, path)
    )
  }

  fun observeLostFound(userId: String): Flow<List<LostFoundPost>> = flow {
    val path = "lost_found"
    emitAll(
      db.collection(path)
        .whereEqualTo("visibility", VISIBILITY_COMMUNITY)
        .snapshots()
        .map { snap ->
          snap.toObjects(LostFoundPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logFirestoreErrors(userId, OperationType.LIST, path)
    )
  }

  fun observeDonations(userId: String): Flow<List<DonationRecord>> = flow {
    val path = "donations"
    emitAll(
      db.collection(path)
        .whereEqualTo("visibility", VISIBILITY_COMMUNITY)
        .snapshots()
        .map { snap ->
          snap.toObjects(DonationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logFirestoreErrors(userId, OperationType.LIST, path)
    )
  }

  fun observeMedicalRecords(userId: String): Flow<List<MedicalRecord>> = flow {
    val path = "medical_records"
    emitAll(
      db.collection(path)
        .whereEqualTo("visibility", VISIBILITY_COMMUNITY)
        .snapshots()
        .map { snap ->
          snap.toObjects(MedicalRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logFirestoreErrors(userId, OperationType.LIST, path)
    )
  }

  fun observeChatMessages(userId: String): Flow<List<ChatMessage>> = flow {
    val path = "chat_messages"
    emitAll(
      db.collection(path)
        .whereArrayContains("participants", userId)
        .snapshots()
        .map { snap ->
          snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedBy { it.createdAt?.seconds ?: 0L }
        }
        .logFirestoreErrors(userId, OperationType.LIST, path)
    )
  }

  fun observeMyVerificationRequests(userId: String): Flow<List<VerificationRequest>> = flow {
    val path = "verification_requests"
    emitAll(
      db.collection(path)
        .whereEqualTo("applicantId", userId)
        .snapshots()
        .map { snap ->
          snap.toObjects(VerificationRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logFirestoreErrors(userId, OperationType.LIST, path)
    )
  }

  // --- PROFILE MUTATIONS ---

  suspend fun ensureUserProfile(displayName: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid)
      docPath = docRef.path
      val existing = docRef.get().await()
      if (!existing.exists()) {
        val cleanName = displayName.trim().take(80).ifBlank { "Community Member" }
        val payload = mapOf(
          "userId" to uid,
          "displayName" to cleanName,
          "persona" to UserPersona.ADOPTER.name,
          "approvedRoles" to listOf(UserPersona.ADOPTER.name),
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updatePersona(
    persona: UserPersona,
    fallbackDisplayName: String = "Community Member",
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid)
      docPath = docRef.path
      val existing = runCatching { docRef.get().await() }.getOrNull()
      if (existing != null && !existing.exists()) {
        if (persona != UserPersona.ADOPTER) {
          return Result.failure(
            SecurityException("Verification approval is required before switching to ${persona.label}.")
          )
        }
        val cleanName = fallbackDisplayName.trim().take(80).ifBlank { "Community Member" }
        docRef.set(
          mapOf(
            "userId" to uid,
            "displayName" to cleanName,
            "persona" to UserPersona.ADOPTER.name,
            "approvedRoles" to listOf(UserPersona.ADOPTER.name),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } else {
        docRef.update(
          mapOf(
            "persona" to persona.name,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateUserLocationAndPhone(
    region: String = "",
    province: String = "",
    barangay: String,
    city: String,
    phone: String,
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid)
      docPath = docRef.path
      val updates = buildMap<String, Any> {
        if (region.trim().isNotEmpty()) put("region", region.trim().take(80))
        if (province.trim().isNotEmpty()) put("province", province.trim().take(80))
        put("barangay", barangay.trim().take(100))
        put("city", city.trim().take(100))
        put("phone", phone.trim().take(30))
        put("updatedAt", FieldValue.serverTimestamp())
      }
      docRef.update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  // --- ANIMAL LISTINGS ---

  suspend fun addAnimal(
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
  ): Result<Unit> {
    var docPath = "animals"
    return try {
      val uid = requireUserId()
      require(name.trim().isNotEmpty()) { "Pet name is required." }
      require(shelterName.trim().isNotEmpty()) { "Shelter name is required." }
      require(barangay.trim().isNotEmpty()) { "Barangay is required." }
      require(description.trim().isNotEmpty()) { "Description is required." }
      val docRef = db.collection("animals").document()
      docPath = docRef.path
      val payload = buildMap<String, Any> {
        put("ownerId", uid)
        put("visibility", VISIBILITY_COMMUNITY)
        put("name", name.trim().take(60))
        put("species", species.name)
        put("ageLabel", ageLabel.trim().ifBlank { "1 yr" }.take(40))
        put("gender", (gender.uppercase().takeIf { it in setOf("MALE", "FEMALE", "UNKNOWN") } ?: "UNKNOWN"))
        put("status", status.name)
        put("shelterName", shelterName.trim().take(100))
        if (region.trim().isNotEmpty()) put("region", region.trim().take(80))
        if (province.trim().isNotEmpty()) put("province", province.trim().take(80))
        put("barangay", barangay.trim().take(100))
        put("city", city.trim().ifBlank { "Quezon City" }.take(100))
        if (temperament.trim().isNotEmpty()) put("temperament", temperament.trim().take(120))
        if (specialNeeds.trim().isNotEmpty()) put("specialNeeds", specialNeeds.trim().take(200))
        put("description", description.trim().take(600))
        put("vaccinated", vaccinated)
        put("neutered", neutered)
        put("shelterVerified", true)
        put("photoKey", photoKey.take(80))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
      }
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateAnimalStatus(animalId: String, newStatus: AnimalStatus): Result<Unit> {
    val docPath = "animals/$animalId"
    return try {
      requireUserId()
      require(animalId.isNotBlank()) { "Animal ID missing." }
      db.collection("animals").document(animalId)
        .update(
          mapOf(
            "status" to newStatus.name,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  // --- STRAY REPORTS ---

  suspend fun submitStrayReport(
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
  ): Result<Unit> {
    var docPath = "stray_reports"
    return try {
      val uid = requireUserId()
      require(barangay.trim().isNotEmpty()) { "Barangay is required." }
      require(landmark.trim().isNotEmpty()) { "Landmark is required." }
      require(conditionNotes.trim().isNotEmpty()) { "Condition notes are required." }
      val docRef = db.collection("stray_reports").document()
      docPath = docRef.path
      // RA 10173: Always blur coordinates to ~1.1km grid before storing publicly
      val payload = buildMap<String, Any> {
        put("reporterId", uid)
        put("visibility", VISIBILITY_COMMUNITY)
        put("animalType", animalType.name)
        put("urgency", urgency.name)
        put("status", RescueStatus.REPORTED.name)
        put("reportCategory", reportCategory.name)
        if (region.trim().isNotEmpty()) put("region", region.trim().take(80))
        if (province.trim().isNotEmpty()) put("province", province.trim().take(80))
        put("barangay", barangay.trim().take(100))
        put("city", city.trim().ifBlank { "Quezon City" }.take(100))
        put("landmark", landmark.trim().take(160))
        put("conditionNotes", conditionNotes.trim().take(500))
        put("approxLat", blurCoordinate(rawLat.coerceIn(-90.0, 90.0)))
        put("approxLng", blurCoordinate(rawLng.coerceIn(-180.0, 180.0)))
        val trimmedUri = localPhotoUri?.trim()
        if (!trimmedUri.isNullOrEmpty()) {
          put("localPhotoUri", trimmedUri.take(300))
        }
        put("flagCount", 0L)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
      }
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun claimStrayRescue(reportId: String): Result<Unit> {
    val docPath = "stray_reports/$reportId"
    return try {
      val uid = requireUserId()
      require(reportId.isNotBlank())
      db.collection("stray_reports").document(reportId)
        .update(
          mapOf(
            "rescuerId" to uid,
            "status" to RescueStatus.DISPATCHED.name,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun advanceStrayStatus(reportId: String, nextStatus: RescueStatus): Result<Unit> {
    val docPath = "stray_reports/$reportId"
    return try {
      requireUserId()
      require(reportId.isNotBlank())
      db.collection("stray_reports").document(reportId)
        .update(
          mapOf(
            "status" to nextStatus.name,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  // --- ADOPTION APPLICATIONS ---

  suspend fun submitAdoptionApplication(
    animal: AnimalProfile,
    applicantName: String,
    householdType: HouseholdType,
    experienceNotes: String,
  ): Result<Unit> {
    var docPath = "adoption_applications"
    return try {
      val uid = requireUserId()
      require(animal.id.isNotBlank()) { "Invalid animal profile." }
      require(applicantName.trim().isNotEmpty()) { "Applicant name is required." }
      require(experienceNotes.trim().isNotEmpty()) { "Please share a short note about your home." }
      val docRef = db.collection("adoption_applications").document()
      docPath = docRef.path
      val payload = mapOf(
        "applicantId" to uid,
        "shelterOwnerId" to animal.ownerId,
        "animalId" to animal.id,
        "animalName" to animal.name.take(60),
        "applicantName" to applicantName.trim().take(80),
        "householdType" to householdType.name,
        "experienceNotes" to experienceNotes.trim().take(500),
        "status" to ApplicationStatus.SUBMITTED.name,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateApplicationStatus(
    applicationId: String,
    nextStatus: ApplicationStatus,
    interviewNote: String? = null,
  ): Result<Unit> {
    val docPath = "adoption_applications/$applicationId"
    return try {
      requireUserId()
      val updates = buildMap<String, Any> {
        put("status", nextStatus.name)
        val note = interviewNote?.trim()
        if (!note.isNullOrEmpty()) {
          put("interviewNote", note.take(240))
        }
        put("updatedAt", FieldValue.serverTimestamp())
      }
      db.collection("adoption_applications").document(applicationId)
        .update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  // --- VOLUNTEER SHIFTS ---

  suspend fun toggleShiftSignup(shift: VolunteerShift, alreadyJoined: Boolean): Result<Unit> {
    val docPath = "volunteer_shifts/${shift.id}"
    return try {
      val uid = requireUserId()
      val shiftRef = db.collection("volunteer_shifts").document(shift.id)
      val signupRef = db.collection("users").document(uid).collection("shift_signups").document(shift.id)
      if (alreadyJoined) {
        signupRef.delete().await()
        if (shift.filledSlots > 0L) {
          shiftRef.update(
            mapOf(
              "filledSlots" to FieldValue.increment(-1L),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          ).await()
        }
      } else {
        require(shift.filledSlots < shift.maxSlots) { "This shift is already full." }
        signupRef.set(
          mapOf(
            "shiftId" to shift.id,
            "shiftTitle" to shift.title.take(100),
            "shelterName" to shift.shelterName.take(100),
            "scheduleLabel" to shift.scheduleLabel.take(80),
            "createdAt" to FieldValue.serverTimestamp(),
          )
        ).await()
        shiftRef.update(
          mapOf(
            "filledSlots" to FieldValue.increment(1L),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  // --- COMMUNITY PANTRIES ---

  suspend fun pledgePantrySupplies(
    pantry: CommunityPantry,
    itemSummary: String,
    quantityLabel: String,
  ): Result<Unit> {
    val docPath = "community_pantries/${pantry.id}"
    return try {
      val uid = requireUserId()
      require(itemSummary.trim().isNotEmpty()) { "Please enter items to pledge." }
      require(quantityLabel.trim().isNotEmpty()) { "Please specify quantity." }
      val pledgeRef = db.collection("users").document(uid).collection("pantry_pledges").document()
      pledgeRef.set(
        mapOf(
          "pantryId" to pantry.id,
          "pantryName" to pantry.name.take(100),
          "itemSummary" to itemSummary.trim().take(160),
          "quantityLabel" to quantityLabel.trim().take(60),
          "createdAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      val newStock = (pantry.stockPercent + 10L).coerceAtMost(100L)
      db.collection("community_pantries").document(pantry.id)
        .update(
          mapOf(
            "pledgeCount" to FieldValue.increment(1L),
            "stockPercent" to newStock,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  // --- MODERATION & COMMUNITY GUIDELINES ---

  suspend fun submitModerationReport(
    targetType: String,
    targetId: String,
    reason: ModerationReason,
    details: String,
  ): Result<Unit> {
    var docPath = "content_reports"
    return try {
      val uid = requireUserId()
      require(details.trim().isNotEmpty()) { "Please add brief context for review." }
      val reportRef = db.collection("content_reports").document()
      docPath = reportRef.path
      reportRef.set(
        mapOf(
          "reporterId" to uid,
          "targetType" to targetType,
          "targetId" to targetId.take(128),
          "reason" to reason.name,
          "details" to details.trim().take(500),
          "status" to "PENDING_REVIEW",
          "createdAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      if (targetType == "STRAY_REPORT" && targetId.isNotBlank()) {
        db.collection("stray_reports").document(targetId)
          .update(
            mapOf(
              "flagCount" to FieldValue.increment(1L),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  // --- LOST & FOUND BOARD ---

  suspend fun addLostFoundPost(
    postType: String,
    species: AnimalSpecies,
    petName: String,
    region: String = "",
    province: String = "",
    city: String,
    barangay: String,
    description: String,
    contactHint: String,
  ): Result<Unit> {
    var docPath = "lost_found"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("lost_found").document()
      docPath = docRef.path
      val safeType = if (postType == "FOUND") "FOUND" else "LOST"
      val payload = buildMap<String, Any> {
        put("ownerId", uid)
        put("visibility", VISIBILITY_COMMUNITY)
        put("postType", safeType)
        put("species", species.name)
        put("petName", petName.trim().ifBlank { "Unnamed Pet" }.take(60))
        if (region.trim().isNotEmpty()) put("region", region.trim().take(80))
        if (province.trim().isNotEmpty()) put("province", province.trim().take(80))
        put("city", city.trim().ifBlank { "Quezon City" }.take(100))
        put("barangay", barangay.trim().ifBlank { "Brgy. Poblacion" }.take(100))
        put("description", description.trim().ifBlank { "Please message if spotted nearby." }.take(400))
        put("contactHint", contactHint.trim().ifBlank { "Message via SagipPaws Chat" }.take(120))
        put("status", "OPEN")
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
      }
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun markLostFoundReunited(postId: String): Result<Unit> {
    val docPath = "lost_found/$postId"
    return try {
      requireUserId()
      db.collection("lost_found").document(postId)
        .update(
          mapOf(
            "status" to "REUNITED",
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  // --- DONATIONS (GCash / Maya / Bank Transfer / In-Kind Pledge Receipts) ---

  suspend fun submitDonation(
    donorName: String,
    shelterName: String,
    channel: DonationChannel,
    amountPhp: Long,
    purpose: String,
    referenceCode: String,
  ): Result<Unit> {
    var docPath = "donations"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("donations").document()
      docPath = docRef.path
      val payload = mapOf(
        "donorId" to uid,
        "visibility" to VISIBILITY_COMMUNITY,
        "donorName" to donorName.trim().ifBlank { "Anonymous Supporter" }.take(80),
        "shelterName" to shelterName.trim().ifBlank { "Bayanihan Animal Sanctuary" }.take(100),
        "channel" to channel.name,
        "amountPhp" to amountPhp.coerceIn(0L, 1_000_000L),
        "purpose" to purpose.trim().ifBlank { "Food, vaccine & rescue fuel" }.take(160),
        "referenceCode" to referenceCode.trim().ifBlank { "SP-${System.currentTimeMillis() % 1000000}" }.take(60),
        "status" to "PLEDGED",
        "createdAt" to FieldValue.serverTimestamp(),
      )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  // --- MEDICAL & VACCINATION PASSPORT ---

  suspend fun addMedicalRecord(
    animalId: String,
    animalName: String,
    recordType: MedicalRecordType,
    title: String,
    vetClinic: String,
    dateLabel: String,
    costPhp: Long,
    notes: String = "",
  ): Result<Unit> {
    var docPath = "medical_records"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("medical_records").document()
      docPath = docRef.path
      val payload = buildMap<String, Any> {
        put("ownerId", uid)
        put("visibility", VISIBILITY_COMMUNITY)
        put("animalId", animalId.trim().take(128))
        put("animalName", animalName.trim().ifBlank { "Rescue" }.take(60))
        put("recordType", recordType.name)
        put("title", title.trim().ifBlank { recordType.label }.take(100))
        put("vetClinic", vetClinic.trim().ifBlank { "Partner City Vet Clinic" }.take(100))
        put("dateLabel", dateLabel.trim().ifBlank { "Today" }.take(40))
        put("costPhp", costPhp.coerceIn(0L, 200_000L))
        if (notes.trim().isNotEmpty()) put("notes", notes.trim().take(300))
        put("createdAt", FieldValue.serverTimestamp())
      }
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  // --- REAL-TIME PARTICIPANT-SCOPED CHAT ---

  suspend fun sendChatMessage(
    senderName: String,
    threadKey: String,
    text: String,
    otherParticipantId: String? = null,
  ): Result<Unit> {
    var docPath = "chat_messages"
    return try {
      val uid = requireUserId()
      val cleanText = text.trim()
      require(cleanText.isNotEmpty()) { "Message cannot be empty." }
      val participants = buildList {
        add(uid)
        val other = otherParticipantId?.trim()
        if (!other.isNullOrEmpty() && other != uid) add(other)
      }.distinct().take(4)
      val docRef = db.collection("chat_messages").document()
      docPath = docRef.path
      val payload = mapOf(
        "senderId" to uid,
        "senderName" to senderName.trim().ifBlank { "Member" }.take(80),
        "threadKey" to threadKey.trim().ifBlank { "general_dispatch" }.take(128),
        "text" to cleanText.take(600),
        "participants" to participants,
        "messageRead" to false,
        "createdAt" to FieldValue.serverTimestamp(),
      )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun markMessageRead(messageId: String): Result<Unit> {
    val docPath = "chat_messages/$messageId"
    return try {
      requireUserId()
      db.collection("chat_messages").document(messageId)
        .update("messageRead", true)
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  // --- KYC VERIFICATION REQUESTS (Rescuer / Shelter Badge) ---

  suspend fun submitVerificationRequest(
    organizationName: String,
    docType: VerificationDocType,
    referenceNumber: String,
    notes: String = "",
    applicationRefId: String = "",
    requestedRole: UserPersona? = null,
    shelterBoxPay: String = "",
    lgu: String = "",
    barangayId: String = "",
  ): Result<KycValidityResult> {
    var docPath = "verification_requests"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("verification_requests").document()
      docPath = docRef.path
      val finalRefId = applicationRefId.trim().ifBlank { generateApplicationRefId(requestedRole) }.take(40)
      val safeRole = if (requestedRole == UserPersona.RESCUER || requestedRole == UserPersona.SHELTER_STAFF) {
        requestedRole
      } else {
        UserPersona.RESCUER
      }
      val normalizedOrg = organizationName.trim().ifBlank { "Community Rescuer" }.take(100)
      val normalizedRef = referenceNumber.trim().ifBlank { "PENDING-REF" }.take(80)
      val normalizedBoxPay = shelterBoxPay.trim().take(100)
      val normalizedLgu = lgu.trim().take(100)
      val normalizedBrgyId = barangayId.trim().take(80)
      val normalizedNotes = notes.trim().take(300)

      val validity = evaluateKycDocumentValidity(
        KycSubmissionPayload(
          organizationName = normalizedOrg,
          docType = docType,
          referenceNumber = normalizedRef,
          applicationRefId = finalRefId,
          requestedRole = safeRole,
          shelterBoxPay = normalizedBoxPay,
          lgu = normalizedLgu,
          barangayId = normalizedBrgyId,
          notes = normalizedNotes,
        ),
      )

      val payload = buildMap<String, Any> {
        put("applicantId", uid)
        put("organizationName", normalizedOrg)
        put("docType", docType.name)
        put("referenceNumber", normalizedRef)
        put("applicationRefId", finalRefId)
        put("requestedRole", safeRole.name)
        if (normalizedBoxPay.isNotEmpty()) put("shelterBoxPay", normalizedBoxPay)
        if (normalizedLgu.isNotEmpty()) put("lgu", normalizedLgu)
        if (normalizedBrgyId.isNotEmpty()) put("barangayId", normalizedBrgyId)
        put("validityStatus", validity.status)
        put("validitySummary", validity.summary.take(240))
        if (normalizedNotes.isNotEmpty()) put("notes", normalizedNotes)
        put("reviewInboxEmail", OFFICIAL_ADMIN_EMAIL)
        put("status", "PENDING_REVIEW")
        put("createdAt", FieldValue.serverTimestamp())
      }
      docRef.set(payload).await()
      Result.success(validity)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  // --- STARTER COMMUNITY SEEDING (non-destructive; runs only if collections are empty) ---

  suspend fun seedInitialCommunityDataIfEmpty(): Result<Unit> = try {
    val uid = requireUserId()

    val animalsEmpty = db.collection("animals")
      .whereEqualTo("visibility", VISIBILITY_COMMUNITY)
      .limit(1)
      .get().await().isEmpty
    if (animalsEmpty) {
      val starterAnimals = listOf(
        "seed_bantay" to mapOf(
          "ownerId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "name" to "Bantay",
          "species" to AnimalSpecies.ASPIN.name,
          "ageLabel" to "2 yrs",
          "gender" to "MALE",
          "status" to AnimalStatus.AVAILABLE.name,
          "shelterName" to "Bayanihan Animal Sanctuary",
          "barangay" to "Brgy. UP Campus",
          "city" to "Quezon City",
          "description" to "Gentle, loyal golden Aspin rescued near Katipunan Avenue. Fully recovered, house-trained, and wonderful with children and other dogs.",
          "vaccinated" to true,
          "neutered" to true,
          "shelterVerified" to true,
          "photoKey" to "aspin_bantay",
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        "seed_mingming" to mapOf(
          "ownerId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "name" to "Mingming",
          "species" to AnimalSpecies.PUSPIN.name,
          "ageLabel" to "1.5 yrs",
          "gender" to "FEMALE",
          "status" to AnimalStatus.AVAILABLE.name,
          "shelterName" to "Luntiang Paws Haven",
          "barangay" to "Brgy. Poblacion",
          "city" to "Makati City",
          "description" to "Calm calico Puspin who loves sunlit windowsills and quiet afternoons. Rescued from a market alley, now spayed and vaccinated.",
          "vaccinated" to true,
          "neutered" to true,
          "shelterVerified" to true,
          "photoKey" to "puspin_mingming",
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        "seed_tala" to mapOf(
          "ownerId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "name" to "Tala",
          "species" to AnimalSpecies.ASPIN.name,
          "ageLabel" to "8 mos",
          "gender" to "FEMALE",
          "status" to AnimalStatus.IN_TREATMENT.name,
          "shelterName" to "Silong Rescue Collective",
          "barangay" to "Brgy. Kapitolyo",
          "city" to "Pasig City",
          "description" to "Playful Aspin pup completing skin and vitamin recovery after barangay rescue. Open for advance adoption inquiries.",
          "vaccinated" to true,
          "neutered" to false,
          "shelterVerified" to true,
          "photoKey" to "hero_sanctuary",
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      starterAnimals.forEach { (id, data) ->
        db.collection("animals").document(id).set(data).await()
      }
    }

    val straysEmpty = db.collection("stray_reports")
      .whereEqualTo("visibility", VISIBILITY_COMMUNITY)
      .limit(1)
      .get().await().isEmpty
    if (straysEmpty) {
      val starterStrays = listOf(
        "seed_stray_qc" to mapOf(
          "reporterId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "animalType" to AnimalSpecies.ASPIN.name,
          "urgency" to RescueUrgency.URGENT.name,
          "status" to RescueStatus.REPORTED.name,
          "barangay" to "Brgy. Loyola Heights",
          "city" to "Quezon City",
          "landmark" to "Near Katipunan footbridge waiting shed",
          "conditionNotes" to "Limping lightly on back right paw, shy but accepted water and biscuits.",
          "approxLat" to 14.64,
          "approxLng" to 121.07,
          "flagCount" to 0L,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        "seed_stray_mkt" to mapOf(
          "reporterId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "animalType" to AnimalSpecies.PUSPIN.name,
          "urgency" to RescueUrgency.CRITICAL.name,
          "status" to RescueStatus.REPORTED.name,
          "barangay" to "Brgy. Malate",
          "city" to "City of Manila",
          "landmark" to "Corner Pedro Gil public plaza",
          "conditionNotes" to "Young kitten hiding under parked tricycle, looks dehydrated and needs immediate vet check.",
          "approxLat" to 14.57,
          "approxLng" to 120.99,
          "flagCount" to 0L,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      starterStrays.forEach { (id, data) ->
        db.collection("stray_reports").document(id).set(data).await()
      }
    }

    val shiftsEmpty = db.collection("volunteer_shifts")
      .whereEqualTo("visibility", VISIBILITY_COMMUNITY)
      .limit(1)
      .get().await().isEmpty
    if (shiftsEmpty) {
      val starterShifts = listOf(
        "seed_shift_kapon" to mapOf(
          "ownerId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "title" to "Weekend Barangay Kapon & Anti-Rabies Drive",
          "shelterName" to "Bayanihan Animal Sanctuary",
          "barangay" to "Brgy. UP Campus",
          "city" to "Quezon City",
          "scheduleLabel" to "Sat, 7:00 AM – 12:00 PM",
          "category" to ShiftCategory.VACCINATION.name,
          "maxSlots" to 16L,
          "filledSlots" to 9L,
          "shelterVerified" to true,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        "seed_shift_feed" to mapOf(
          "ownerId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "title" to "Evening Community Dog Feeding Route",
          "shelterName" to "Luntiang Paws Haven",
          "barangay" to "Brgy. Poblacion",
          "city" to "Makati City",
          "scheduleLabel" to "Sun, 5:30 PM – 7:30 PM",
          "category" to ShiftCategory.FEEDING.name,
          "maxSlots" to 8L,
          "filledSlots" to 3L,
          "shelterVerified" to true,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      starterShifts.forEach { (id, data) ->
        db.collection("volunteer_shifts").document(id).set(data).await()
      }
    }

    val pantriesEmpty = db.collection("community_pantries")
      .whereEqualTo("visibility", VISIBILITY_COMMUNITY)
      .limit(1)
      .get().await().isEmpty
    if (pantriesEmpty) {
      val starterPantries = listOf(
        "seed_pantry_qc" to mapOf(
          "ownerId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "name" to "Katipunan Community Pet Pantry",
          "barangay" to "Brgy. Loyola Heights",
          "city" to "Quezon City",
          "scheduleLabel" to "Daily, 7:00 AM – 7:00 PM",
          "neededItems" to "Adult dog kibble, wet cat pouches, clean water jugs, old towels",
          "stockPercent" to 42L,
          "pantryVerified" to true,
          "pledgeCount" to 14L,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        "seed_pantry_pasig" to mapOf(
          "ownerId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "name" to "Kapitolyo Bayanihan Bowl Station",
          "barangay" to "Brgy. Kapitolyo",
          "city" to "Pasig City",
          "scheduleLabel" to "Daily, 6:00 AM – 8:00 PM",
          "neededItems" to "Puppy milk replacer, flea spot-on, stainless bowls, rice & sardines",
          "stockPercent" to 68L,
          "pantryVerified" to true,
          "pledgeCount" to 21L,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      starterPantries.forEach { (id, data) ->
        db.collection("community_pantries").document(id).set(data).await()
      }
    }

    val lostFoundEmpty = db.collection("lost_found")
      .whereEqualTo("visibility", VISIBILITY_COMMUNITY)
      .limit(1)
      .get().await().isEmpty
    if (lostFoundEmpty) {
      val starterPosts = listOf(
        "seed_lf_brownie" to mapOf(
          "ownerId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "postType" to "LOST",
          "species" to AnimalSpecies.ASPIN.name,
          "petName" to "Brownie",
          "region" to "NCR (Metro Manila)",
          "province" to "Metro Manila",
          "city" to "Quezon City",
          "barangay" to "Brgy. Teachers Village",
          "description" to "Friendly brown Aspin wearing a red cloth collar. Last seen near Maginhawa food park during heavy rain.",
          "contactHint" to "Message via SagipPaws Chat",
          "status" to "OPEN",
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        "seed_lf_puti" to mapOf(
          "ownerId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "postType" to "FOUND",
          "species" to AnimalSpecies.PUSPIN.name,
          "petName" to "White Puspin",
          "region" to "NCR (Metro Manila)",
          "province" to "Metro Manila",
          "city" to "Pasig City",
          "barangay" to "Brgy. Kapitolyo",
          "description" to "Tame white cat with blue bell collar found near church patio. Safely kept in foster carrier.",
          "contactHint" to "Claim at Kapitolyo Rescue Hub",
          "status" to "OPEN",
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      starterPosts.forEach { (id, data) ->
        db.collection("lost_found").document(id).set(data).await()
      }
    }

    val donationsEmpty = db.collection("donations")
      .whereEqualTo("visibility", VISIBILITY_COMMUNITY)
      .limit(1)
      .get().await().isEmpty
    if (donationsEmpty) {
      val starterDonations = listOf(
        "seed_don_gcash" to mapOf(
          "donorId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "donorName" to "Maria S. (Sample)",
          "shelterName" to "Bayanihan Animal Sanctuary",
          "channel" to DonationChannel.GCASH.name,
          "amountPhp" to 500L,
          "purpose" to "Anti-rabies vaccines & dog kibble",
          "referenceCode" to "GC-SAMPLE-4821",
          "status" to "PLEDGED",
          "createdAt" to FieldValue.serverTimestamp(),
        ),
        "seed_don_maya" to mapOf(
          "donorId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "donorName" to "Carlo R. (Sample)",
          "shelterName" to "Luntiang Paws Haven",
          "channel" to DonationChannel.MAYA.name,
          "amountPhp" to 1200L,
          "purpose" to "Emergency kapon sponsorship for 2 Puspins",
          "referenceCode" to "MY-SAMPLE-9034",
          "status" to "PLEDGED",
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      starterDonations.forEach { (id, data) ->
        db.collection("donations").document(id).set(data).await()
      }
    }

    val medicalEmpty = db.collection("medical_records")
      .whereEqualTo("visibility", VISIBILITY_COMMUNITY)
      .limit(1)
      .get().await().isEmpty
    if (medicalEmpty) {
      val starterMedical = listOf(
        "seed_med_bantay_rabies" to mapOf(
          "ownerId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "animalId" to "seed_bantay",
          "animalName" to "Bantay",
          "recordType" to MedicalRecordType.ANTI_RABIES.name,
          "title" to "Annual Anti-Rabies Booster (RA 9482)",
          "vetClinic" to "QC Veterinary Department",
          "dateLabel" to "Sample · Jan 2025",
          "costPhp" to 0L,
          "notes" to "LGU free anti-rabies vaccination card attached at shelter desk.",
          "createdAt" to FieldValue.serverTimestamp(),
        ),
        "seed_med_bantay_kapon" to mapOf(
          "ownerId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "animalId" to "seed_bantay",
          "animalName" to "Bantay",
          "recordType" to MedicalRecordType.KAPON.name,
          "title" to "Neuter Surgery (Kapon)",
          "vetClinic" to "PAWS Rehab Center",
          "dateLabel" to "Sample · Feb 2025",
          "costPhp" to 850L,
          "notes" to "Recovered cleanly; ear-notch cleared.",
          "createdAt" to FieldValue.serverTimestamp(),
        ),
        "seed_med_mingming_vax" to mapOf(
          "ownerId" to uid,
          "visibility" to VISIBILITY_COMMUNITY,
          "animalId" to "seed_mingming",
          "animalName" to "Mingming",
          "recordType" to MedicalRecordType.DEWORMING.name,
          "title" to "Broad-Spectrum Deworming",
          "vetClinic" to "Makati Vet Clinic",
          "dateLabel" to "Sample · Mar 2025",
          "costPhp" to 250L,
          "notes" to "Next dose due in 3 months.",
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      starterMedical.forEach { (id, data) ->
        db.collection("medical_records").document(id).set(data).await()
      }
    }

    val chatsEmpty = db.collection("chat_messages")
      .whereArrayContains("participants", uid)
      .limit(1)
      .get().await().isEmpty
    if (chatsEmpty) {
      db.collection("chat_messages").document("seed_welcome_$uid").set(
        mapOf(
          "senderId" to uid,
          "senderName" to "SagipPaws Dispatch Bot",
          "threadKey" to "general_dispatch",
          "text" to "Mabuhay! Ready na ang live chat para sa adopters at rescuers. Gamitin ang quick replies sa ibaba.",
          "participants" to listOf(uid),
          "messageRead" to true,
          "createdAt" to FieldValue.serverTimestamp(),
        )
      ).await()
    }

    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    handleFirestoreError(e, OperationType.WRITE, "seed_community")
    Result.failure(e)
  }

  // --- SUPER ADMIN OBSERVERS & APPROVAL MUTATIONS (enforced server-side by isSuperAdmin()) ---

  fun observeIsSuperAdmin(email: String?): Flow<Boolean> = flow {
    emit(isApprovedAdminMetadata(email = email))
  }

  fun observeAllVerificationRequests(adminUid: String): Flow<List<VerificationRequest>> = flow {
    val path = "verification_requests"
    emitAll(
      db.collection(path)
        .snapshots()
        .map { snap ->
          snap.toObjects(VerificationRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(
              compareBy<VerificationRequest> { if (it.status == "PENDING_REVIEW") 0 else 1 }
                .thenByDescending { it.createdAt?.seconds ?: 0L }
            )
        }
        .logFirestoreErrors(adminUid, OperationType.LIST, path)
    )
  }

  fun observeAllUsersForAdmin(adminUid: String): Flow<List<UserProfile>> = flow {
    val path = "users"
    emitAll(
      db.collection(path)
        .snapshots()
        .map { snap ->
          snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedBy { it.displayName.lowercase() }
        }
        .logFirestoreErrors(adminUid, OperationType.LIST, path)
    )
  }

  fun observeAllContentReportsForAdmin(adminUid: String): Flow<List<ContentReport>> = flow {
    val path = "content_reports"
    emitAll(
      db.collection(path)
        .snapshots()
        .map { snap ->
          snap.toObjects(ContentReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(
              compareBy<ContentReport> { if (it.status == "PENDING_REVIEW") 0 else 1 }
                .thenByDescending { it.createdAt?.seconds ?: 0L }
            )
        }
        .logFirestoreErrors(adminUid, OperationType.LIST, path)
    )
  }

  suspend fun reviewVerificationRequest(
    requestId: String,
    applicantId: String,
    approveRole: UserPersona?,
    reviewNote: String,
  ): Result<Unit> {
    val reqRef = db.collection("verification_requests").document(requestId)
    return try {
      requireUserId()
      val nextStatus = if (approveRole != null) "APPROVED" else "REJECTED"
      val cleanNote = reviewNote.trim().take(240)
      db.runTransaction { txn ->
        if (approveRole != null && approveRole != UserPersona.ADOPTER) {
          val userRef = db.collection("users").document(applicantId)
          val userSnap = txn.get(userRef)
          val currentRaw = (userSnap.get("approvedRoles") as? List<*>)
            ?.filterIsInstance<String>()
            .orEmpty()
          val updatedRoles = buildSet {
            add(UserPersona.ADOPTER.name)
            addAll(currentRaw.filter { it in listOf("ADOPTER", "RESCUER", "SHELTER_STAFF") })
            add(approveRole.name)
          }.toList()
          txn.update(
            userRef,
            mapOf(
              "approvedRoles" to updatedRoles,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
        }
        txn.update(
          reqRef,
          mapOf(
            "status" to nextStatus,
            "reviewNote" to cleanNote,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
      }.await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, reqRef.path)
      Result.failure(e)
    }
  }

  suspend fun setUserApprovedRoles(
    targetUserId: String,
    nextRoles: Set<UserPersona>,
  ): Result<Unit> {
    val userRef = db.collection("users").document(targetUserId)
    return try {
      requireUserId()
      val normalized = buildSet {
        add(UserPersona.ADOPTER.name)
        nextRoles.forEach { add(it.name) }
      }.toList()
      userRef.update(
        mapOf(
          "approvedRoles" to normalized,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, userRef.path)
      Result.failure(e)
    }
  }

  suspend fun updateContentReportStatus(
    reportId: String,
    status: String,
  ): Result<Unit> {
    val ref = db.collection("content_reports").document(reportId)
    return try {
      requireUserId()
      require(status == "RESOLVED" || status == "DISMISSED") { "Invalid report status" }
      ref.update(
        mapOf(
          "status" to status,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, ref.path)
      Result.failure(e)
    }
  }
}
