const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_shelter_123";
const BOB_UID = "bob_rescuer_456";
const CHARLIE_UID = "charlie_stranger_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastTs = () => new Date(Date.now() - 5000);
const futureTs = () => new Date(Date.now() + 60000);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("animals").where("visibility", "==", "COMMUNITY").get());
  await assertFails(unauthDb.collection("stray_reports").where("visibility", "==", "COMMUNITY").get());
  await assertFails(unauthDb.collection("adoption_applications").where("applicantId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("volunteer_shifts").where("visibility", "==", "COMMUNITY").get());
  await assertFails(unauthDb.collection("community_pantries").where("visibility", "==", "COMMUNITY").get());
  await assertFails(unauthDb.collection("content_reports").where("reporterId", "==", ALICE_UID).get());
});

test("User profiles enforce RA 10173 owner-only PII isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastTs();

  // Users can only create profiles as ADOPTER with default approvedRoles
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Maria Santos",
      persona: "SHELTER_STAFF",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Maria Santos",
      persona: "ADOPTER",
      approvedRoles: ["ADOPTER", "SHELTER_STAFF"],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Maria Santos",
      persona: "ADOPTER",
      approvedRoles: ["ADOPTER"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Adopter cannot bypass into RESCUER or SHELTER_STAFF or self-grant approvedRoles
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      persona: "SHELTER_STAFF",
      updatedAt: pastTs(),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      persona: "RESCUER",
      updatedAt: pastTs(),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      approvedRoles: ["ADOPTER", "SHELTER_STAFF"],
      updatedAt: pastTs(),
    })
  );

  // Owner updates private phone/barangay
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      barangay: "Brgy. UP Campus",
      city: "Quezon City",
      phone: "09171234567",
      updatedAt: pastTs(),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ phone: "09000000000", updatedAt: pastTs() }));

  // Future timestamp rejected
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Juan Cruz",
      persona: "ADOPTER",
      createdAt: futureTs(),
      updatedAt: futureTs(),
    })
  );
});

async function seedApprovedUser(uid, roles, activePersona = "ADOPTER") {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const ts = pastTs();
    await ctx.firestore().collection("users").doc(uid).set({
      userId: uid,
      displayName: uid,
      persona: activePersona,
      approvedRoles: roles,
      createdAt: ts,
      updatedAt: ts,
    });
  });
}

test("Animals enforce COMMUNITY query filter, shelter RBAC, owner edits, and ADOPTED terminal lock", async () => {
  await seedApprovedUser(ALICE_UID, ["ADOPTER", "SHELTER_STAFF"], "SHELTER_STAFF");
  await seedApprovedUser(BOB_UID, ["ADOPTER"], "ADOPTER");

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastTs();

  // Adopter Bob cannot create animal listings
  await assertFails(
    bobDb.collection("animals").doc("bob_fake").set({
      ownerId: BOB_UID,
      visibility: "COMMUNITY",
      name: "Fake",
      species: "ASPIN",
      ageLabel: "1 yr",
      gender: "MALE",
      status: "AVAILABLE",
      shelterName: "Fake Shelter",
      barangay: "Brgy. Test",
      city: "QC",
      description: "Adopter bypass attempt.",
      vaccinated: false,
      neutered: false,
      shelterVerified: false,
      photoKey: "aspin_bantay",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("animals").doc("seed_bantay").set({
      ownerId: ALICE_UID,
      visibility: "COMMUNITY",
      name: "Bantay",
      species: "ASPIN",
      ageLabel: "2 yrs",
      gender: "MALE",
      status: "AVAILABLE",
      shelterName: "Bayanihan Animal Sanctuary",
      barangay: "Brgy. UP Campus",
      city: "Quezon City",
      description: "Friendly rescued Aspin.",
      vaccinated: true,
      neutered: true,
      shelterVerified: true,
      photoKey: "aspin_bantay",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Aligned query succeeds, unfiltered query fails
  await assertSucceeds(bobDb.collection("animals").where("visibility", "==", "COMMUNITY").get());
  await assertFails(bobDb.collection("animals").get());

  // Extra @DocumentId 'id' rejected
  await assertFails(
    aliceDb.collection("animals").doc("bad_doc").set({
      id: "bad_doc",
      ownerId: ALICE_UID,
      visibility: "COMMUNITY",
      name: "Bad",
      species: "ASPIN",
      ageLabel: "1 yr",
      gender: "MALE",
      status: "AVAILABLE",
      shelterName: "Test",
      barangay: "Brgy. Test",
      city: "QC",
      description: "Desc",
      vaccinated: true,
      neutered: false,
      shelterVerified: true,
      photoKey: "aspin_bantay",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Non-owner cannot change status
  await assertFails(
    bobDb.collection("animals").doc("seed_bantay").update({
      status: "ADOPTED",
      updatedAt: pastTs(),
    })
  );

  // Owner marks ADOPTED, then terminal lock blocks further updates
  await assertSucceeds(
    aliceDb.collection("animals").doc("seed_bantay").update({
      status: "ADOPTED",
      updatedAt: pastTs(),
    })
  );
  await assertFails(
    aliceDb.collection("animals").doc("seed_bantay").update({
      status: "AVAILABLE",
      updatedAt: pastTs(),
    })
  );
});

test("Stray reports support verified rescuer dispatch, adopter block, flag increment, and terminal lock", async () => {
  await seedApprovedUser(BOB_UID, ["ADOPTER", "RESCUER"], "RESCUER");
  await seedApprovedUser(CHARLIE_UID, ["ADOPTER"], "ADOPTER");

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = pastTs();

  await assertSucceeds(
    aliceDb.collection("stray_reports").doc("stray_1").set({
      reporterId: ALICE_UID,
      visibility: "COMMUNITY",
      animalType: "PUSPIN",
      urgency: "CRITICAL",
      status: "REPORTED",
      barangay: "Brgy. Malate",
      city: "City of Manila",
      landmark: "Corner Pedro Gil plaza",
      conditionNotes: "Dehydrated kitten under parked tricycle.",
      approxLat: 14.57,
      approxLng: 120.99,
      flagCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Community query matches rule
  await assertSucceeds(bobDb.collection("stray_reports").where("visibility", "==", "COMMUNITY").get());

  // Unverified Adopter Charlie CANNOT claim dispatch
  await assertFails(
    charlieDb.collection("stray_reports").doc("stray_1").update({
      rescuerId: CHARLIE_UID,
      status: "DISPATCHED",
      updatedAt: pastTs(),
    })
  );

  // Verified Field Rescuer Bob can switch persona & claim dispatch
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      persona: "RESCUER",
      updatedAt: pastTs(),
    })
  );
  await assertSucceeds(
    bobDb.collection("stray_reports").doc("stray_1").update({
      rescuerId: BOB_UID,
      status: "DISPATCHED",
      updatedAt: pastTs(),
    })
  );

  // Charlie cannot hijack Bob's assigned rescue
  await assertFails(
    charlieDb.collection("stray_reports").doc("stray_1").update({
      status: "RESCUED",
      updatedAt: pastTs(),
    })
  );

  // Charlie can flag (+1 strictly)
  await assertSucceeds(
    charlieDb.collection("stray_reports").doc("stray_1").update({
      flagCount: 1,
      updatedAt: pastTs(),
    })
  );
  await assertFails(
    charlieDb.collection("stray_reports").doc("stray_1").update({
      flagCount: 10,
      updatedAt: pastTs(),
    })
  );

  // Assigned rescuer advances to AT_SHELTER -> terminal lock activates
  await assertSucceeds(
    bobDb.collection("stray_reports").doc("stray_1").update({
      status: "AT_SHELTER",
      updatedAt: pastTs(),
    })
  );
  await assertFails(
    bobDb.collection("stray_reports").doc("stray_1").update({
      status: "EN_ROUTE",
      updatedAt: pastTs(),
    })
  );
});

test("Adoption applications isolate applicant and shelter owner only", async () => {
  await seedApprovedUser(ALICE_UID, ["ADOPTER", "SHELTER_STAFF"], "SHELTER_STAFF");
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("animals").doc("animal_1").set({
      ownerId: ALICE_UID,
      visibility: "COMMUNITY",
      name: "Mingming",
      species: "PUSPIN",
      ageLabel: "1 yr",
      gender: "FEMALE",
      status: "AVAILABLE",
      shelterName: "Haven",
      barangay: "Brgy. Poblacion",
      city: "Makati City",
      description: "Calm calico.",
      vaccinated: true,
      neutered: true,
      shelterVerified: true,
      photoKey: "puspin_mingming",
      createdAt: pastTs(),
      updatedAt: pastTs(),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = pastTs();

  await assertSucceeds(
    bobDb.collection("adoption_applications").doc("app_1").set({
      applicantId: BOB_UID,
      shelterOwnerId: ALICE_UID,
      animalId: "animal_1",
      animalName: "Mingming",
      applicantName: "Juan Cruz",
      householdType: "CONDO",
      experienceNotes: "Pet-friendly condo with screened windows.",
      status: "SUBMITTED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Applicant & Shelter Owner can read; stranger denied
  await assertSucceeds(bobDb.collection("adoption_applications").where("applicantId", "==", BOB_UID).get());
  await assertSucceeds(aliceDb.collection("adoption_applications").where("shelterOwnerId", "==", ALICE_UID).get());
  await assertFails(charlieDb.collection("adoption_applications").doc("app_1").get());

  // Shelter owner approves -> locked
  await assertSucceeds(
    aliceDb.collection("adoption_applications").doc("app_1").update({
      status: "APPROVED",
      updatedAt: pastTs(),
    })
  );
  await assertFails(
    aliceDb.collection("adoption_applications").doc("app_1").update({
      status: "DECLINED",
      updatedAt: pastTs(),
    })
  );
});

test("Shifts, pantries, and moderation reports enforce bounds and privacy", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastTs();

  await assertSucceeds(
    aliceDb.collection("volunteer_shifts").doc("shift_1").set({
      ownerId: ALICE_UID,
      visibility: "COMMUNITY",
      title: "Kapon Drive",
      shelterName: "Bayanihan",
      barangay: "Brgy. UP Campus",
      city: "QC",
      scheduleLabel: "Sat 7AM",
      category: "VACCINATION",
      maxSlots: 5,
      filledSlots: 4,
      shelterVerified: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("shift_signups").doc("shift_1").set({
      shiftId: "shift_1",
      shiftTitle: "Kapon Drive",
      shelterName: "Bayanihan",
      scheduleLabel: "Sat 7AM",
      createdAt: ts,
    })
  );
  await assertSucceeds(bobDb.collection("volunteer_shifts").doc("shift_1").update({ filledSlots: 5, updatedAt: pastTs() }));
  await assertFails(bobDb.collection("volunteer_shifts").doc("shift_1").update({ filledSlots: 6, updatedAt: pastTs() }));

  await assertSucceeds(
    aliceDb.collection("community_pantries").doc("pantry_1").set({
      ownerId: ALICE_UID,
      visibility: "COMMUNITY",
      name: "Katipunan Pantry",
      barangay: "Brgy. Loyola Heights",
      city: "QC",
      scheduleLabel: "Daily",
      neededItems: "Dog kibble",
      stockPercent: 40,
      pantryVerified: true,
      pledgeCount: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("community_pantries").doc("pantry_1").update({
      pledgeCount: 2,
      stockPercent: 50,
      updatedAt: pastTs(),
    })
  );
  await assertFails(
    bobDb.collection("community_pantries").doc("pantry_1").update({
      pledgeCount: 3,
      stockPercent: 95,
      updatedAt: pastTs(),
    })
  );

  // Content reports strictly reporter-private
  await assertSucceeds(
    bobDb.collection("content_reports").doc("flag_1").set({
      reporterId: BOB_UID,
      targetType: "OTHER",
      targetId: "general_safety",
      reason: "SPAM",
      details: "Duplicate drive post.",
      status: "PENDING_REVIEW",
      createdAt: ts,
    })
  );
  await assertFails(aliceDb.collection("content_reports").doc("flag_1").get());
});

test("Dual-interface optional fields work on existing collections (RESERVED, reportCategory, interviewNote)", async () => {
  await seedApprovedUser(ALICE_UID, ["ADOPTER", "SHELTER_STAFF"], "SHELTER_STAFF");
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastTs();

  await assertSucceeds(
    aliceDb.collection("animals").doc("animal_reserved").set({
      ownerId: ALICE_UID,
      visibility: "COMMUNITY",
      name: "Kiko",
      species: "ASPIN",
      ageLabel: "1 yr",
      gender: "MALE",
      status: "RESERVED",
      shelterName: "Bayanihan",
      region: "NCR (Metro Manila)",
      province: "Metro Manila",
      barangay: "Brgy. UP Campus",
      city: "Quezon City",
      temperament: "Playful",
      specialNeeds: "Soft food only",
      description: "Reserved for upcoming home visit.",
      vaccinated: true,
      neutered: true,
      shelterVerified: true,
      photoKey: "aspin_bantay",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("stray_reports").doc("stray_abuse").set({
      reporterId: ALICE_UID,
      visibility: "COMMUNITY",
      animalType: "ASPIN",
      urgency: "CRITICAL",
      status: "REPORTED",
      reportCategory: "ABUSE",
      region: "CALABARZON (Region IV-A)",
      province: "Cavite",
      barangay: "Brgy. Molino",
      city: "Bacoor",
      landmark: "Near public market gate",
      conditionNotes: "Suspected neglect under RA 8485.",
      approxLat: 14.45,
      approxLng: 120.97,
      flagCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    bobDb.collection("adoption_applications").doc("app_int").set({
      applicantId: BOB_UID,
      shelterOwnerId: ALICE_UID,
      animalId: "animal_reserved",
      animalName: "Kiko",
      applicantName: "Juan Cruz",
      householdType: "HOUSE_WITH_YARD",
      experienceNotes: "Fenced backyard.",
      status: "SUBMITTED",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("adoption_applications").doc("app_int").update({
      status: "INTERVIEW",
      interviewNote: "Home visit Saturday 10AM",
      updatedAt: pastTs(),
    })
  );
});

test("New collections enforce unauth denial, visibility, participant isolation, and KYC privacy", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = pastTs();

  await assertFails(unauthDb.collection("lost_found").where("visibility", "==", "COMMUNITY").get());
  await assertFails(unauthDb.collection("donations").where("visibility", "==", "COMMUNITY").get());
  await assertFails(unauthDb.collection("medical_records").where("visibility", "==", "COMMUNITY").get());
  await assertFails(unauthDb.collection("chat_messages").where("participants", "array-contains", ALICE_UID).get());
  await assertFails(unauthDb.collection("verification_requests").where("applicantId", "==", ALICE_UID).get());

  // Lost & Found
  await assertSucceeds(
    aliceDb.collection("lost_found").doc("lf_1").set({
      ownerId: ALICE_UID,
      visibility: "COMMUNITY",
      postType: "LOST",
      species: "ASPIN",
      petName: "Brownie",
      city: "Quezon City",
      barangay: "Brgy. Teachers Village",
      description: "Red collar.",
      contactHint: "Message via chat",
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(bobDb.collection("lost_found").where("visibility", "==", "COMMUNITY").get());
  await assertFails(bobDb.collection("lost_found").doc("lf_1").update({ status: "REUNITED", updatedAt: pastTs() }));
  await assertSucceeds(aliceDb.collection("lost_found").doc("lf_1").update({ status: "REUNITED", updatedAt: pastTs() }));

  // Donations
  await assertSucceeds(
    bobDb.collection("donations").doc("don_1").set({
      donorId: BOB_UID,
      visibility: "COMMUNITY",
      donorName: "Bob",
      shelterName: "Bayanihan",
      channel: "GCASH",
      amountPhp: 500,
      purpose: "Kapon drive",
      referenceCode: "GC-12345",
      status: "PLEDGED",
      createdAt: ts,
    })
  );
  await assertFails(
    bobDb.collection("donations").doc("don_bad").set({
      donorId: BOB_UID,
      visibility: "COMMUNITY",
      donorName: "Bob",
      shelterName: "Bayanihan",
      channel: "GCASH",
      amountPhp: 500,
      purpose: "Self-verified hack",
      referenceCode: "GC-99999",
      status: "VERIFIED",
      createdAt: ts,
    })
  );

  // Medical Records
  await assertSucceeds(
    aliceDb.collection("medical_records").doc("med_1").set({
      ownerId: ALICE_UID,
      visibility: "COMMUNITY",
      animalId: "seed_bantay",
      animalName: "Bantay",
      recordType: "ANTI_RABIES",
      title: "Annual Anti-Rabies",
      vetClinic: "QC Vet",
      dateLabel: "Mar 2025",
      costPhp: 0,
      createdAt: ts,
    })
  );
  await assertSucceeds(bobDb.collection("medical_records").where("visibility", "==", "COMMUNITY").get());

  // Chat Messages: participant-only read + read receipt update
  await assertSucceeds(
    aliceDb.collection("chat_messages").doc("msg_1").set({
      senderId: ALICE_UID,
      senderName: "Alice",
      threadKey: "adopt_bantay",
      text: "Available pa po si Bantay!",
      participants: [ALICE_UID, BOB_UID],
      messageRead: false,
      createdAt: ts,
    })
  );
  await assertSucceeds(bobDb.collection("chat_messages").where("participants", "array-contains", BOB_UID).get());
  await assertFails(charlieDb.collection("chat_messages").doc("msg_1").get());
  await assertSucceeds(bobDb.collection("chat_messages").doc("msg_1").update({ messageRead: true }));
  await assertFails(bobDb.collection("chat_messages").doc("msg_1").update({ text: "Tampered", messageRead: true }));

  // Verification Requests (KYC): strictly owner-private
  await assertSucceeds(
    aliceDb.collection("verification_requests").doc("kyc_1").set({
      applicantId: ALICE_UID,
      organizationName: "Bayanihan Animal Sanctuary",
      docType: "SEC_NGO",
      referenceNumber: "CN2024-99887",
      status: "PENDING_REVIEW",
      createdAt: ts,
    })
  );
  await assertFails(bobDb.collection("verification_requests").doc("kyc_1").get());
});

test("Super Admin is strictly sagippaws@gmail.com (no email verification needed); auto-validity fields never bypass approval", async () => {
  const ADMIN_UID = "dedicated_admin_001";
  const OWNER_UID = "owner_jervis_001";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("admins").doc(ADMIN_UID).set({ role: "SUPER_ADMIN" });
    const ts = pastTs();
    await ctx.firestore().collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Juan Cruz",
      persona: "ADOPTER",
      approvedRoles: ["ADOPTER"],
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const adminDocDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: "jervisaquino12@gmail.com",
    email_verified: true,
  }).firestore();
  const sagipAdminDb = testEnv.authenticatedContext("sagip_official_admin", {
    email: "sagippaws@gmail.com",
    email_verified: false,
  }).firestore();
  const sagipUpperDb = testEnv.authenticatedContext("sagip_official_upper", {
    email: "SAGIPPAWS@GMAIL.COM",
    email_verified: false,
  }).firestore();
  const roleClaimAdminDb = testEnv.authenticatedContext("claim_admin", {
    role: "admin",
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastTs();

  // Nobody can write to /admins from client
  await assertFails(bobDb.collection("admins").doc(BOB_UID).set({ role: "SUPER_ADMIN" }));
  await assertFails(sagipAdminDb.collection("admins").doc(BOB_UID).set({ role: "SUPER_ADMIN" }));
  await assertSucceeds(adminDocDb.collection("admins").doc(ADMIN_UID).get());
  await assertFails(bobDb.collection("admins").doc(ADMIN_UID).get());

  // Non-sagippaws@gmail.com accounts MUST be denied Super Admin privileges
  await assertFails(ownerDb.collection("verification_requests").get());
  await assertFails(roleClaimAdminDb.collection("verification_requests").get());
  await assertFails(adminDocDb.collection("verification_requests").get());

  // Bob submits KYC request with automatic validity metadata (spoofed inbox, bad role, bad validityStatus, and self-approve denied)
  await assertFails(
    bobDb.collection("verification_requests").doc("kyc_bad_inbox").set({
      applicantId: BOB_UID,
      organizationName: "Bad Inbox",
      docType: "VOLUNTEER_ID",
      referenceNumber: "BRGY-000",
      reviewInboxEmail: "attacker@example.com",
      status: "PENDING_REVIEW",
      createdAt: ts,
    })
  );
  await assertFails(
    bobDb.collection("verification_requests").doc("kyc_bad_role").set({
      applicantId: BOB_UID,
      organizationName: "Role Escalation Attempt",
      docType: "VOLUNTEER_ID",
      referenceNumber: "BRGY-999",
      applicationRefId: "SP-RSC-20261225-A7K9",
      requestedRole: "ADMIN",
      reviewInboxEmail: "sagippaws@gmail.com",
      status: "PENDING_REVIEW",
      createdAt: ts,
    })
  );
  await assertFails(
    bobDb.collection("verification_requests").doc("kyc_bad_validity").set({
      applicantId: BOB_UID,
      organizationName: "Bad Validity Attempt",
      docType: "VOLUNTEER_ID",
      referenceNumber: "BRGY-888",
      validityStatus: "AUTO_APPROVED",
      reviewInboxEmail: "sagippaws@gmail.com",
      status: "PENDING_REVIEW",
      createdAt: ts,
    })
  );
  await assertFails(
    bobDb.collection("verification_requests").doc("kyc_self_approve").set({
      applicantId: BOB_UID,
      organizationName: "Self Approve Attempt",
      docType: "VOLUNTEER_ID",
      referenceNumber: "BRGY-777",
      validityStatus: "VALID_FORMAT",
      reviewInboxEmail: "sagippaws@gmail.com",
      status: "APPROVED",
      createdAt: ts,
    })
  );
  await assertFails(
    bobDb.collection("verification_requests").doc("kyc_long_lgu").set({
      applicantId: BOB_UID,
      organizationName: "Long LGU Test",
      docType: "VOLUNTEER_ID",
      referenceNumber: "BRGY-111",
      applicationRefId: "SP-RSC-20261225-B8K2",
      requestedRole: "RESCUER",
      lgu: "X".repeat(120),
      reviewInboxEmail: "sagippaws@gmail.com",
      status: "PENDING_REVIEW",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("verification_requests").doc("kyc_bob").set({
      applicantId: BOB_UID,
      organizationName: "QC Stray Guardians",
      docType: "VOLUNTEER_ID",
      referenceNumber: "BRGY-2026-01",
      applicationRefId: "SP-RSC-20261225-A7K9",
      requestedRole: "RESCUER",
      shelterBoxPay: "GCash 0917-123-4567",
      lgu: "Quezon City Vet Office",
      barangayId: "Brgy. UP Campus ID #442",
      validityStatus: "VALID_FORMAT",
      validitySummary: "Auto-checked valid: Org name, Role, Ref # format, Barangay ID.",
      reviewInboxEmail: "sagippaws@gmail.com",
      status: "PENDING_REVIEW",
      createdAt: ts,
    })
  );

  // Bob CANNOT approve himself even when VALID_FORMAT
  await assertFails(
    bobDb.collection("verification_requests").doc("kyc_bob").update({
      status: "APPROVED",
      updatedAt: pastTs(),
    })
  );

  // sagippaws@gmail.com (WITHOUT email_verified) approves KYC and grants RESCUER role
  await assertSucceeds(sagipAdminDb.collection("verification_requests").get());
  await assertSucceeds(sagipUpperDb.collection("verification_requests").get());
  await assertSucceeds(
    sagipAdminDb.collection("verification_requests").doc("kyc_bob").update({
      status: "APPROVED",
      reviewNote: "Approved by Super Admin",
      updatedAt: pastTs(),
    })
  );
  await assertFails(
    ownerDb.collection("users").doc(BOB_UID).update({
      approvedRoles: ["ADOPTER", "RESCUER"],
      updatedAt: pastTs(),
    })
  );
  await assertSucceeds(
    sagipAdminDb.collection("users").doc(BOB_UID).update({
      approvedRoles: ["ADOPTER", "RESCUER"],
      updatedAt: pastTs(),
    })
  );

  // Only sagippaws@gmail.com can read all flags & resolve moderation reports
  await assertSucceeds(
    bobDb.collection("content_reports").doc("flag_mod_1").set({
      reporterId: BOB_UID,
      targetType: "OTHER",
      targetId: "post_x",
      reason: "SPAM",
      details: "Duplicate post",
      status: "PENDING_REVIEW",
      createdAt: ts,
    })
  );
  await assertFails(ownerDb.collection("content_reports").get());
  await assertSucceeds(sagipAdminDb.collection("content_reports").get());
  await assertSucceeds(
    sagipAdminDb.collection("content_reports").doc("flag_mod_1").update({
      status: "RESOLVED",
      updatedAt: pastTs(),
    })
  );
});
