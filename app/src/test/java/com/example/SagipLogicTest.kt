package com.example

import com.example.data.AnimalStatus
import com.example.data.KycSubmissionPayload
import com.example.data.OFFICIAL_ADMIN_EMAIL
import com.example.data.RescueStatus
import com.example.data.UserPersona
import com.example.data.UserProfile
import com.example.data.VerificationDocType
import com.example.data.blurCoordinate
import com.example.data.buildKycEmailBody
import com.example.data.buildKycEmailSubject
import com.example.data.evaluateKycDocumentValidity
import com.example.data.generateApplicationRefId
import com.example.data.isApprovedAdminMetadata
import com.example.data.resolveApprovedRoles
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SagipLogicTest {

  @Test
  fun `persona safe parsing and mode detection`() {
    assertEquals(UserPersona.ADOPTER, UserPersona.safeOf("UNKNOWN_ROLE"))
    assertEquals(UserPersona.RESCUER, UserPersona.safeOf("RESCUER"))
    assertEquals(UserPersona.SHELTER_STAFF, UserPersona.safeOf("SHELTER_STAFF"))

    assertFalse(UserPersona.ADOPTER.isRescuerOrShelter())
    assertTrue(UserPersona.RESCUER.isRescuerOrShelter())
    assertTrue(UserPersona.SHELTER_STAFF.isRescuerOrShelter())
  }

  @Test
  fun `animal status progression follows lifecycle`() {
    assertEquals(AnimalStatus.IN_TREATMENT, AnimalStatus.RESCUED.nextStatus())
    assertEquals(AnimalStatus.AVAILABLE, AnimalStatus.IN_TREATMENT.nextStatus())
    assertEquals(AnimalStatus.RESERVED, AnimalStatus.AVAILABLE.nextStatus())
    assertEquals(AnimalStatus.ADOPTED, AnimalStatus.RESERVED.nextStatus())
    assertNull(AnimalStatus.ADOPTED.nextStatus())
  }

  @Test
  fun `rescue dispatch progression ends at shelter`() {
    assertEquals(RescueStatus.DISPATCHED, RescueStatus.REPORTED.nextStep())
    assertEquals(RescueStatus.EN_ROUTE, RescueStatus.DISPATCHED.nextStep())
    assertEquals(RescueStatus.RESCUED, RescueStatus.EN_ROUTE.nextStep())
    assertEquals(RescueStatus.AT_SHELTER, RescueStatus.RESCUED.nextStep())
    assertNull(RescueStatus.AT_SHELTER.nextStep())
  }

  @Test
  fun `coordinate blurring enforces barangay privacy grid`() {
    assertEquals(14.64, blurCoordinate(14.638912), 0.0001)
    assertEquals(121.07, blurCoordinate(121.074421), 0.0001)
  }

  @Test
  fun `english and filipino string sets are populated and localized`() {
    val en = stringsFor(AppLanguage.EN)
    val fil = stringsFor(AppLanguage.FIL)

    assertTrue(en.reportStray.isNotBlank())
    assertTrue(fil.reportStray.isNotBlank())
    assertNotEquals(en.tabAdopt, fil.tabAdopt)
    assertNotEquals(en.activeBadge, fil.activeBadge)
    assertNotEquals(en.exitButton, fil.exitButton)
    assertNotEquals(en.pinLocationButton, fil.pinLocationButton)
    assertNotEquals(en.shareAlert, fil.shareAlert)
    assertNotEquals(en.lockedRoleBadge, fil.lockedRoleBadge)
    assertNotEquals(en.roleLockedNotice, fil.roleLockedNotice)
  }

  @Test
  fun `adopter cannot unlock rescuer or shelter roles without server approvedRoles`() {
    val adopter = UserProfile(userId = "u1", displayName = "Test Adopter")
    assertTrue(adopter.hasApprovedRole(UserPersona.ADOPTER))
    assertFalse(adopter.hasApprovedRole(UserPersona.RESCUER))
    assertFalse(adopter.hasApprovedRole(UserPersona.SHELTER_STAFF))

    assertEquals(setOf(UserPersona.ADOPTER), resolveApprovedRoles(emptyList()))
    assertEquals(setOf(UserPersona.ADOPTER), resolveApprovedRoles(listOf("ADMIN_FAKE")))
    assertEquals(
      setOf(UserPersona.ADOPTER, UserPersona.RESCUER),
      resolveApprovedRoles(listOf("RESCUER")),
    )
    assertEquals(
      setOf(UserPersona.ADOPTER, UserPersona.SHELTER_STAFF),
      resolveApprovedRoles(listOf("ADOPTER", "SHELTER_STAFF")),
    )
  }

  @Test
  fun `admin metadata check strictly allows sagippaws gmail without email verification requirement`() {
    assertEquals("sagippaws@gmail.com", OFFICIAL_ADMIN_EMAIL)
    assertTrue(isApprovedAdminMetadata("sagippaws@gmail.com"))
    assertTrue(isApprovedAdminMetadata("SAGIPPAWS@GMAIL.COM"))
    assertTrue(isApprovedAdminMetadata("  sagippaws@gmail.com "))

    assertFalse(isApprovedAdminMetadata("jervisaquino12@gmail.com"))
    assertFalse(isApprovedAdminMetadata("adopter@gmail.com"))
    assertFalse(isApprovedAdminMetadata("anyone@example.com"))
    assertFalse(isApprovedAdminMetadata(null))
  }

  @Test
  fun `application reference id encodes role prefix date and random suffix`() {
    val rescuerRef = generateApplicationRefId(UserPersona.RESCUER)
    val shelterRef = generateApplicationRefId(UserPersona.SHELTER_STAFF)
    val defaultRef = generateApplicationRefId(null)

    assertTrue(rescuerRef.matches(Regex("^SP-RSC-\\d{8}-[A-HJ-NP-Z2-9]{4}$")))
    assertTrue(shelterRef.matches(Regex("^SP-SHL-\\d{8}-[A-HJ-NP-Z2-9]{4}$")))
    assertTrue(defaultRef.matches(Regex("^SP-KYC-\\d{8}-[A-HJ-NP-Z2-9]{4}$")))

    val batch = (1..25).map { generateApplicationRefId(UserPersona.RESCUER) }.toSet()
    assertTrue("Expected distinct generated Ref IDs, got ${batch.size}", batch.size > 20)
  }

  @Test
  fun `auto validity check flags incomplete or placeholder documents while passing valid ones`() {
    val validPayload = KycSubmissionPayload(
      organizationName = "Bayanihan Animal Sanctuary",
      docType = VerificationDocType.LGU_VET,
      referenceNumber = "SEC-2026-00991",
      applicationRefId = "SP-SHL-20261225-K7M2",
      requestedRole = UserPersona.SHELTER_STAFF,
      shelterBoxPay = "GCash 0917-555-0199",
      lgu = "Quezon City Veterinary Dept",
      barangayId = "Brgy. UP Campus #118",
      notes = "Partner clinic: QC Animal Care",
    )
    val validResult = evaluateKycDocumentValidity(validPayload)
    assertEquals("VALID_FORMAT", validResult.status)
    assertTrue(validResult.summary.contains("Super Admin"))

    val placeholderPayload = validPayload.copy(
      docType = VerificationDocType.VOLUNTEER_ID,
      referenceNumber = "PENDING",
      barangayId = "",
    )
    val flaggedResult = evaluateKycDocumentValidity(placeholderPayload)
    assertEquals("NEEDS_REVIEW", flaggedResult.status)
    assertTrue(flaggedResult.summary.contains("Missing Barangay ID"))
  }

  @Test
  fun `kyc email subject and body include all filled application fields`() {
    val payload = KycSubmissionPayload(
      organizationName = "Bayanihan Animal Sanctuary",
      docType = VerificationDocType.LGU_VET,
      referenceNumber = "SEC-2026-00991",
      applicationRefId = "SP-SHL-20261225-K7M2",
      requestedRole = UserPersona.SHELTER_STAFF,
      shelterBoxPay = "GCash 0917-555-0199",
      lgu = "Quezon City Veterinary Dept",
      barangayId = "Brgy. UP Campus #118",
      notes = "Partner clinic: QC Animal Care",
    )

    val subject = buildKycEmailSubject(payload)
    val body = buildKycEmailBody(payload)

    assertTrue(subject.contains("SP-SHL-20261225-K7M2"))
    assertTrue(subject.contains("Shelter Staff"))
    assertTrue(body.contains("Application Reference ID: SP-SHL-20261225-K7M2"))
    assertTrue(body.contains("Shelter Box Pay: GCash 0917-555-0199"))
    assertTrue(body.contains("Shelter / Group / Full Name: Bayanihan Animal Sanctuary"))
    assertTrue(body.contains("LGU: Quezon City Veterinary Dept"))
    assertTrue(body.contains("Barangay ID: Brgy. UP Campus #118"))
    assertTrue(body.contains("Reference Number: SEC-2026-00991"))
    assertTrue(body.contains("Requested Role: Shelter Staff"))
    assertTrue(body.contains("Notes: Partner clinic: QC Animal Care"))
  }
}
