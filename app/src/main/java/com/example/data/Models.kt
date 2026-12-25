package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

enum class UserPersona(val label: String, val subtitle: String) {
  ADOPTER("Adopter", "Browse Aspins & Puspins and track applications"),
  RESCUER("Field Rescuer", "Claim live stray alerts and log field rescues"),
  SHELTER_STAFF("Shelter Staff", "Manage animal intake, statuses, and pantries");

  fun isRescuerOrShelter(): Boolean = this == RESCUER || this == SHELTER_STAFF

  companion object {
    fun safeOf(raw: String): UserPersona =
      entries.firstOrNull { it.name == raw } ?: ADOPTER
  }
}

enum class AnimalSpecies(val label: String) {
  ASPIN("Aspin"),
  PUSPIN("Puspin"),
  OTHER("Other");

  companion object {
    fun safeOf(raw: String): AnimalSpecies =
      entries.firstOrNull { it.name == raw } ?: ASPIN
  }
}

enum class AnimalStatus(val label: String) {
  RESCUED("Rescued"),
  IN_TREATMENT("In Treatment"),
  AVAILABLE("Available"),
  RESERVED("Reserved"),
  ADOPTED("Adopted");

  fun nextStatus(): AnimalStatus? = when (this) {
    RESCUED -> IN_TREATMENT
    IN_TREATMENT -> AVAILABLE
    AVAILABLE -> RESERVED
    RESERVED -> ADOPTED
    ADOPTED -> null
  }

  companion object {
    fun safeOf(raw: String): AnimalStatus =
      entries.firstOrNull { it.name == raw } ?: AVAILABLE
  }
}

enum class RescueUrgency(val label: String) {
  CRITICAL("Critical"),
  URGENT("Urgent"),
  MODERATE("Moderate");

  companion object {
    fun safeOf(raw: String): RescueUrgency =
      entries.firstOrNull { it.name == raw } ?: URGENT
  }
}

enum class ReportCategory(val label: String) {
  STRAY("Stray Sighting"),
  INJURED("Injured Animal"),
  ABUSE("Suspected Abuse");

  companion object {
    fun safeOf(raw: String): ReportCategory =
      entries.firstOrNull { it.name == raw } ?: STRAY
  }
}

enum class RescueStatus(val label: String, val stepIndex: Int) {
  REPORTED("Reported", 0),
  DISPATCHED("Dispatched", 1),
  EN_ROUTE("En Route", 2),
  RESCUED("Rescued", 3),
  AT_SHELTER("At Shelter", 4);

  fun nextStep(): RescueStatus? = when (this) {
    REPORTED -> DISPATCHED
    DISPATCHED -> EN_ROUTE
    EN_ROUTE -> RESCUED
    RESCUED -> AT_SHELTER
    AT_SHELTER -> null
  }

  companion object {
    fun safeOf(raw: String): RescueStatus =
      entries.firstOrNull { it.name == raw } ?: REPORTED
  }
}

enum class ApplicationStatus(val label: String) {
  SUBMITTED("Submitted"),
  UNDER_REVIEW("Under Review"),
  INTERVIEW("Interview"),
  APPROVED("Approved"),
  DECLINED("Declined");

  companion object {
    fun safeOf(raw: String): ApplicationStatus =
      entries.firstOrNull { it.name == raw } ?: SUBMITTED
  }
}

enum class HouseholdType(val label: String) {
  HOUSE_WITH_YARD("House w/ Yard"),
  APARTMENT("Apartment"),
  CONDO("Condo"),
  OTHER("Other");

  companion object {
    fun safeOf(raw: String): HouseholdType =
      entries.firstOrNull { it.name == raw } ?: HOUSE_WITH_YARD
  }
}

enum class ShiftCategory(val label: String) {
  RESCUE_TRANSPORT("Rescue Transport"),
  FEEDING("Shelter Feeding"),
  VACCINATION("Vaccination Drive"),
  FOSTER_CARE("Foster Care");

  companion object {
    fun safeOf(raw: String): ShiftCategory =
      entries.firstOrNull { it.name == raw } ?: FEEDING
  }
}

enum class ModerationReason(val label: String) {
  FALSE_REPORT("False stray report"),
  SPAM("Spam or duplicate"),
  CRUELTY_MEDIA("Cruelty or graphic media"),
  SCAM_SUSPECTED("Suspected donation scam"),
  INAPPROPRIATE("Inappropriate content");

  companion object {
    fun safeOf(raw: String): ModerationReason =
      entries.firstOrNull { it.name == raw } ?: FALSE_REPORT
  }
}

enum class DonationChannel(val label: String) {
  GCASH("GCash"),
  MAYA("Maya"),
  BANK_TRANSFER("Bank Transfer"),
  IN_KIND("In-Kind Goods");

  companion object {
    fun safeOf(raw: String): DonationChannel =
      entries.firstOrNull { it.name == raw } ?: GCASH
  }
}

enum class MedicalRecordType(val label: String) {
  ANTI_RABIES("Anti-Rabies"),
  DEWORMING("Deworming"),
  KAPON("Kapon / Spay-Neuter"),
  FIVE_IN_ONE("5-in-1 / Core Vax"),
  VET_CHECK("Vet Checkup");

  companion object {
    fun safeOf(raw: String): MedicalRecordType =
      entries.firstOrNull { it.name == raw } ?: VET_CHECK
  }
}

enum class VerificationDocType(val label: String) {
  SEC_NGO("SEC NGO Registration"),
  LGU_VET("LGU / City Vet Office"),
  BAI_CERT("BAI Facility Certificate"),
  VOLUNTEER_ID("Rescuer / Barangay ID");

  companion object {
    fun safeOf(raw: String): VerificationDocType =
      entries.firstOrNull { it.name == raw } ?: SEC_NGO
  }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val persona: String = UserPersona.ADOPTER.name,
  val approvedRoles: List<String> = listOf(UserPersona.ADOPTER.name),
  val region: String = "",
  val province: String = "",
  val barangay: String = "",
  val city: String = "",
  val phone: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun hasApprovedRole(role: UserPersona): Boolean =
    role == UserPersona.ADOPTER || approvedRoles.contains(role.name)
}

const val OFFICIAL_ADMIN_EMAIL = "sagippaws@gmail.com"
val APPROVED_ADMIN_EMAILS = setOf(
  OFFICIAL_ADMIN_EMAIL,
)

private const val REF_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

fun generateApplicationRefId(requestedRole: UserPersona? = null): String {
  val roleCode = when (requestedRole) {
    UserPersona.RESCUER -> "RSC"
    UserPersona.SHELTER_STAFF -> "SHL"
    else -> "KYC"
  }
  val datePart = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).apply {
    timeZone = java.util.TimeZone.getTimeZone("UTC")
  }.format(java.util.Date())
  val suffix = buildString {
    repeat(4) {
      append(REF_ALPHABET[kotlin.random.Random.nextInt(REF_ALPHABET.length)])
    }
  }
  return "SP-$roleCode-$datePart-$suffix"
}

data class KycSubmissionPayload(
  val organizationName: String,
  val docType: VerificationDocType,
  val referenceNumber: String,
  val applicationRefId: String,
  val requestedRole: UserPersona,
  val shelterBoxPay: String = "",
  val lgu: String = "",
  val barangayId: String = "",
  val notes: String = "",
)

fun buildKycEmailSubject(payload: KycSubmissionPayload): String {
  val refPrefix = if (payload.applicationRefId.isNotBlank()) "[${payload.applicationRefId}] " else ""
  val roleTag = payload.requestedRole.label
  return "${refPrefix}SagipPaws KYC ($roleTag): ${payload.organizationName}"
}

fun buildKycEmailBody(payload: KycSubmissionPayload): String = buildString {
  appendLine("SagipPaws Verified Badge (KYC) Application")
  appendLine("-----------------------------------------")
  if (payload.applicationRefId.isNotBlank()) {
    appendLine("Application Reference ID: ${payload.applicationRefId}")
  }
  appendLine("Requested Role: ${payload.requestedRole.label}")
  appendLine("Shelter / Group / Full Name: ${payload.organizationName}")
  appendLine("Shelter Box Pay: ${payload.shelterBoxPay.ifBlank { "Not provided" }}")
  appendLine("LGU: ${payload.lgu.ifBlank { "Not provided" }}")
  appendLine("Barangay ID: ${payload.barangayId.ifBlank { "Not provided" }}")
  appendLine("Document Type: ${payload.docType.label}")
  appendLine("Reference Number: ${payload.referenceNumber}")
  appendLine("Notes: ${payload.notes.ifBlank { "None" }}")
  appendLine("-----------------------------------------")
  appendLine("Please keep the Application Reference ID above and attach clear photos of your valid ID / SEC / LGU / Barangay / BAI documents.")
}

data class KycValidityResult(
  val status: String,
  val summary: String,
)

private val INVALID_REF_PLACEHOLDERS = setOf(
  "NA", "N/A", "NONE", "TBD", "PENDING", "TEST", "KYC-PENDING", "PENDING-REF", "0000", "1234", "12345",
)

fun evaluateKycDocumentValidity(payload: KycSubmissionPayload): KycValidityResult {
  val issues = mutableListOf<String>()
  val passed = mutableListOf<String>()

  val org = payload.organizationName.trim()
  if (org.length >= 3) {
    passed.add("Org name")
  } else {
    issues.add("Org name too short")
  }

  if (payload.requestedRole.isRescuerOrShelter()) {
    passed.add("Role")
  } else {
    issues.add("Invalid role")
  }

  val ref = payload.referenceNumber.trim().uppercase()
  val hasDigit = ref.any { it.isDigit() }
  val validChars = ref.matches(Regex("^[A-Z0-9\\-/\\s]{5,80}$"))
  val isPlaceholder = INVALID_REF_PLACEHOLDERS.contains(ref) || ref.all { it == ref.firstOrNull() }
  val minLen = if (payload.docType == VerificationDocType.SEC_NGO) 6 else 5
  if (ref.length >= minLen && hasDigit && validChars && !isPlaceholder) {
    passed.add("Ref # format")
  } else {
    issues.add("Ref # needs closer review")
  }

  when (payload.docType) {
    VerificationDocType.LGU_VET -> {
      if (payload.lgu.trim().length >= 3) passed.add("LGU") else issues.add("Missing LGU")
    }
    VerificationDocType.VOLUNTEER_ID -> {
      if (payload.barangayId.trim().length >= 3) passed.add("Barangay ID") else issues.add("Missing Barangay ID")
    }
    else -> {
      if (payload.lgu.trim().isNotEmpty()) passed.add("LGU")
      if (payload.barangayId.trim().isNotEmpty()) passed.add("Barangay ID")
    }
  }

  if (payload.shelterBoxPay.trim().length >= 5) {
    passed.add("Box Pay")
  }

  return if (issues.isEmpty()) {
    KycValidityResult(
      status = "VALID_FORMAT",
      summary = "Auto-checked valid: ${passed.joinToString(", ")}. Awaiting Super Admin final approval.",
    )
  } else {
    KycValidityResult(
      status = "NEEDS_REVIEW",
      summary = "Flagged: ${issues.joinToString(", ")}. Awaiting Super Admin review.",
    )
  }
}

fun isApprovedAdminMetadata(
  email: String?,
): Boolean {
  val normalizedEmail = email?.trim()?.lowercase() ?: return false
  return APPROVED_ADMIN_EMAILS.contains(normalizedEmail)
}

fun resolveApprovedRoles(raw: List<String>?): Set<UserPersona> = buildSet {
  add(UserPersona.ADOPTER)
  raw.orEmpty().forEach { entry ->
    UserPersona.entries.firstOrNull { it.name == entry }?.let { add(it) }
  }
}

@Keep
@IgnoreExtraProperties
data class AnimalProfile(
  @DocumentId val id: String = "",
  val ownerId: String = "",
  val visibility: String = "COMMUNITY",
  val name: String = "",
  val species: String = AnimalSpecies.ASPIN.name,
  val ageLabel: String = "",
  val gender: String = "UNKNOWN",
  val status: String = AnimalStatus.AVAILABLE.name,
  val shelterName: String = "",
  val region: String = "",
  val province: String = "",
  val barangay: String = "",
  val city: String = "",
  val temperament: String = "",
  val specialNeeds: String = "",
  val description: String = "",
  val vaccinated: Boolean = false,
  val neutered: Boolean = false,
  val shelterVerified: Boolean = false,
  val photoKey: String = "aspin_bantay",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StrayReport(
  @DocumentId val id: String = "",
  val reporterId: String = "",
  val rescuerId: String = "",
  val visibility: String = "COMMUNITY",
  val animalType: String = AnimalSpecies.ASPIN.name,
  val urgency: String = RescueUrgency.URGENT.name,
  val status: String = RescueStatus.REPORTED.name,
  val reportCategory: String = ReportCategory.STRAY.name,
  val region: String = "",
  val province: String = "",
  val barangay: String = "",
  val city: String = "",
  val landmark: String = "",
  val conditionNotes: String = "",
  val approxLat: Double = 14.60,
  val approxLng: Double = 120.98,
  val localPhotoUri: String = "",
  val flagCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdoptionApplication(
  @DocumentId val id: String = "",
  val applicantId: String = "",
  val shelterOwnerId: String = "",
  val animalId: String = "",
  val animalName: String = "",
  val applicantName: String = "",
  val householdType: String = HouseholdType.HOUSE_WITH_YARD.name,
  val experienceNotes: String = "",
  val interviewNote: String = "",
  val status: String = ApplicationStatus.SUBMITTED.name,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VolunteerShift(
  @DocumentId val id: String = "",
  val ownerId: String = "",
  val visibility: String = "COMMUNITY",
  val title: String = "",
  val shelterName: String = "",
  val barangay: String = "",
  val city: String = "",
  val scheduleLabel: String = "",
  val category: String = ShiftCategory.FEEDING.name,
  val maxSlots: Long = 10L,
  val filledSlots: Long = 0L,
  val shelterVerified: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ShiftSignup(
  @DocumentId val id: String = "",
  val shiftId: String = "",
  val shiftTitle: String = "",
  val shelterName: String = "",
  val scheduleLabel: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CommunityPantry(
  @DocumentId val id: String = "",
  val ownerId: String = "",
  val visibility: String = "COMMUNITY",
  val name: String = "",
  val barangay: String = "",
  val city: String = "",
  val scheduleLabel: String = "",
  val neededItems: String = "",
  val stockPercent: Long = 50L,
  val pantryVerified: Boolean = false,
  val pledgeCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PantryPledge(
  @DocumentId val id: String = "",
  val pantryId: String = "",
  val pantryName: String = "",
  val itemSummary: String = "",
  val quantityLabel: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ContentReport(
  @DocumentId val id: String = "",
  val reporterId: String = "",
  val targetType: String = "STRAY_REPORT",
  val targetId: String = "",
  val reason: String = ModerationReason.FALSE_REPORT.name,
  val details: String = "",
  val status: String = "PENDING_REVIEW",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LostFoundPost(
  @DocumentId val id: String = "",
  val ownerId: String = "",
  val visibility: String = "COMMUNITY",
  val postType: String = "LOST",
  val species: String = AnimalSpecies.ASPIN.name,
  val petName: String = "",
  val region: String = "",
  val province: String = "",
  val city: String = "",
  val barangay: String = "",
  val description: String = "",
  val contactHint: String = "",
  val status: String = "OPEN",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DonationRecord(
  @DocumentId val id: String = "",
  val donorId: String = "",
  val visibility: String = "COMMUNITY",
  val donorName: String = "",
  val shelterName: String = "",
  val channel: String = DonationChannel.GCASH.name,
  val amountPhp: Long = 0L,
  val purpose: String = "",
  val referenceCode: String = "",
  val status: String = "PLEDGED",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MedicalRecord(
  @DocumentId val id: String = "",
  val ownerId: String = "",
  val visibility: String = "COMMUNITY",
  val animalId: String = "",
  val animalName: String = "",
  val recordType: String = MedicalRecordType.VET_CHECK.name,
  val title: String = "",
  val vetClinic: String = "",
  val dateLabel: String = "",
  val costPhp: Long = 0L,
  val notes: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
  @DocumentId val id: String = "",
  val senderId: String = "",
  val senderName: String = "",
  val threadKey: String = "",
  val text: String = "",
  val participants: List<String> = emptyList(),
  val messageRead: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VerificationRequest(
  @DocumentId val id: String = "",
  val applicantId: String = "",
  val organizationName: String = "",
  val docType: String = VerificationDocType.SEC_NGO.name,
  val referenceNumber: String = "",
  val applicationRefId: String = "",
  val requestedRole: String = "",
  val shelterBoxPay: String = "",
  val lgu: String = "",
  val barangayId: String = "",
  val validityStatus: String = "",
  val validitySummary: String = "",
  val notes: String = "",
  val reviewInboxEmail: String = OFFICIAL_ADMIN_EMAIL,
  val reviewNote: String = "",
  val status: String = "PENDING_REVIEW",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class EmergencyHotline(
  val id: String,
  val name: String,
  val area: String,
  val category: String,
  val phone: String,
  val hours: String,
  val verified: Boolean = true,
)

data class PartnerMapPin(
  val id: String,
  val name: String,
  val category: String,
  val address: String,
  val lat: Double,
  val lng: Double,
  val xFraction: Float,
  val yFraction: Float,
  val details: String,
)

data class EduGuide(
  val id: String,
  val tag: String,
  val titleEn: String,
  val titleFil: String,
  val bodyEn: String,
  val bodyFil: String,
)

/**
 * RA 10173 Data Privacy helper: rounds GPS coordinates to 2 decimal places (~1.1 km grid)
 * so exact home/street addresses of reporters are never exposed publicly.
 */
fun blurCoordinate(raw: Double): Double = kotlin.math.round(raw * 100.0) / 100.0
