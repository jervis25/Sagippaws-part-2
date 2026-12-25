import {
  addDoc,
  collection,
  deleteDoc,
  doc,
  getDoc,
  getDocs,
  increment,
  limit,
  onSnapshot,
  query,
  runTransaction,
  serverTimestamp,
  setDoc,
  updateDoc,
  where,
  type DocumentData,
  type QuerySnapshot,
  type Unsubscribe,
} from 'firebase/firestore';
import { auth, db, handleFirestoreError, OperationType } from '../lib/firebase';
import {
  AnimalSpecies,
  AnimalStatus,
  ApplicationStatus,
  blurCoordinate,
  DonationChannel,
  evaluateKycDocumentValidity,
  generateApplicationRefId,
  HouseholdType,
  isApprovedAdminMetadata,
  isRescuerOrShelter,
  MedicalRecordType,
  ModerationReason,
  OFFICIAL_ADMIN_EMAIL,
  ReportCategory,
  RescueStatus,
  RescueUrgency,
  resolveApprovedRoles,
  ShiftCategory,
  UserPersona,
  VerificationDocType,
  type AdoptionApplication,
  type AnimalProfile,
  type ChatMessage,
  type CommunityPantry,
  type ContentReport,
  type DonationRecord,
  type LostFoundPost,
  type MedicalRecord,
  type PantryPledge,
  type ShiftSignup,
  type StrayReport,
  type UserProfile,
  type VerificationRequest,
  type VolunteerShift,
} from './models';

export const COLS = {
  USERS: 'users',
  ANIMALS: 'animals',
  STRAY_REPORTS: 'stray_reports',
  APPLICATIONS: 'adoption_applications',
  SHIFTS: 'volunteer_shifts',
  PANTRIES: 'community_pantries',
  CONTENT_REPORTS: 'content_reports',
  SHIFT_SIGNUPS: 'shift_signups',
  PANTRY_PLEDGES: 'pantry_pledges',
  LOST_FOUND: 'lost_found',
  DONATIONS: 'donations',
  MEDICAL_RECORDS: 'medical_records',
  CHAT_MESSAGES: 'chat_messages',
  VERIFICATION_REQUESTS: 'verification_requests',
} as const;

function currentUid(): string {
  const uid = auth.currentUser?.uid;
  if (!uid) throw new Error('Please sign in with Google to continue.');
  return uid;
}

function mapDocs<T extends { id: string }>(snapshot: QuerySnapshot<DocumentData>): T[] {
  return snapshot.docs.map((d) => ({ ...(d.data() as Omit<T, 'id'>), id: d.id }) as T);
}

function sortByCreatedDesc<T extends { createdAt?: { toMillis?: () => number } | null }>(
  items: T[],
): T[] {
  return [...items].sort((a, b) => (b.createdAt?.toMillis?.() ?? 0) - (a.createdAt?.toMillis?.() ?? 0));
}

function sortByCreatedAsc<T extends { createdAt?: { toMillis?: () => number } | null }>(
  items: T[],
): T[] {
  return [...items].sort((a, b) => (a.createdAt?.toMillis?.() ?? 0) - (b.createdAt?.toMillis?.() ?? 0));
}

function addIfPresent(target: Record<string, unknown>, key: string, value?: string | null): void {
  const trimmed = value?.trim();
  if (trimmed) target[key] = trimmed;
}

export function isSuperAdminSignedIn(): boolean {
  return isApprovedAdminMetadata(auth.currentUser?.email);
}

export const SagipRepository = {
  // --- Auth User Profile ---
  async ensureUserProfile(displayName?: string | null): Promise<UserProfile> {
    const uid = currentUid();
    const ref = doc(db, COLS.USERS, uid);
    try {
      const snap = await getDoc(ref);
      if (snap.exists()) {
        return { ...(snap.data() as Omit<UserProfile, 'id'>), id: snap.id };
      }
      const cleanName = (displayName?.trim() || auth.currentUser?.displayName?.trim() || 'Community Member').slice(0, 80);
      const payload = {
        userId: uid,
        displayName: cleanName,
        persona: UserPersona.ADOPTER,
        approvedRoles: [UserPersona.ADOPTER],
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      };
      await setDoc(ref, payload);
      return {
        id: uid,
        userId: uid,
        displayName: cleanName,
        persona: UserPersona.ADOPTER,
        approvedRoles: [UserPersona.ADOPTER],
      };
    } catch (error) {
      handleFirestoreError(error, OperationType.WRITE, `${COLS.USERS}/${uid}`);
      throw error;
    }
  },

  observeUserProfile(
    uid: string,
    onData: (profile: UserProfile | null) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    return onSnapshot(
      doc(db, COLS.USERS, uid),
      (snap) => {
        onData(snap.exists() ? { ...(snap.data() as Omit<UserProfile, 'id'>), id: snap.id } : null);
      },
      (err) => {
        handleFirestoreError(err, OperationType.GET, `${COLS.USERS}/${uid}`);
        onError(err);
      },
    );
  },

  async updateUserPersona(persona: UserPersona, approvedRoles?: string[]): Promise<void> {
    const uid = currentUid();
    const allowed = resolveApprovedRoles(approvedRoles);
    if (!allowed.has(persona)) {
      throw new Error('Role locked. Submit KYC verification for Super Admin approval.');
    }
    try {
      await updateDoc(doc(db, COLS.USERS, uid), {
        persona,
        updatedAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.UPDATE, `${COLS.USERS}/${uid}`);
      throw error;
    }
  },

  async updatePrivateProfile(fields: {
    displayName: string;
    region?: string;
    province?: string;
    city: string;
    barangay: string;
    phone: string;
  }): Promise<void> {
    const uid = currentUid();
    const update: Record<string, unknown> = {
      displayName: (fields.displayName.trim() || 'Community Member').slice(0, 80),
      region: fields.region?.trim().slice(0, 80) ?? '',
      province: fields.province?.trim().slice(0, 80) ?? '',
      city: fields.city.trim().slice(0, 100),
      barangay: fields.barangay.trim().slice(0, 100),
      phone: fields.phone.trim().slice(0, 30),
      updatedAt: serverTimestamp(),
    };
    try {
      await updateDoc(doc(db, COLS.USERS, uid), update);
    } catch (error) {
      handleFirestoreError(error, OperationType.UPDATE, `${COLS.USERS}/${uid}`);
      throw error;
    }
  },

  // --- Community Animals ---
  observeAnimals(
    onData: (items: AnimalProfile[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    const q = query(collection(db, COLS.ANIMALS), where('visibility', '==', 'COMMUNITY'), limit(100));
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<AnimalProfile>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.ANIMALS);
        onError(err);
      },
    );
  },

  async createAnimal(input: {
    name: string;
    species: AnimalSpecies;
    ageLabel: string;
    gender: 'MALE' | 'FEMALE' | 'UNKNOWN';
    shelterName: string;
    region?: string;
    province?: string;
    barangay: string;
    city: string;
    temperament?: string;
    specialNeeds?: string;
    description: string;
    vaccinated: boolean;
    neutered: boolean;
    photoKey: string;
  }): Promise<string> {
    const uid = currentUid();
    const payload: Record<string, unknown> = {
      ownerId: uid,
      visibility: 'COMMUNITY',
      name: input.name.trim().slice(0, 60),
      species: input.species,
      ageLabel: input.ageLabel.trim().slice(0, 40) || '1 yr',
      gender: input.gender,
      status: AnimalStatus.AVAILABLE,
      shelterName: input.shelterName.trim().slice(0, 100),
      barangay: input.barangay.trim().slice(0, 100),
      city: input.city.trim().slice(0, 100),
      description: input.description.trim().slice(0, 600),
      vaccinated: input.vaccinated,
      neutered: input.neutered,
      shelterVerified: true,
      photoKey: input.photoKey || 'aspin_bantay',
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    };
    addIfPresent(payload, 'region', input.region?.slice(0, 80));
    addIfPresent(payload, 'province', input.province?.slice(0, 80));
    addIfPresent(payload, 'temperament', input.temperament?.slice(0, 120));
    addIfPresent(payload, 'specialNeeds', input.specialNeeds?.slice(0, 200));
    try {
      const ref = await addDoc(collection(db, COLS.ANIMALS), payload);
      return ref.id;
    } catch (error) {
      handleFirestoreError(error, OperationType.CREATE, COLS.ANIMALS);
      throw error;
    }
  },

  async updateAnimalStatus(animalId: string, status: AnimalStatus): Promise<void> {
    try {
      await updateDoc(doc(db, COLS.ANIMALS, animalId), {
        status,
        updatedAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.UPDATE, `${COLS.ANIMALS}/${animalId}`);
      throw error;
    }
  },

  // --- Stray Reports ---
  observeStrayReports(
    onData: (items: StrayReport[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    const q = query(
      collection(db, COLS.STRAY_REPORTS),
      where('visibility', '==', 'COMMUNITY'),
      limit(100),
    );
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<StrayReport>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.STRAY_REPORTS);
        onError(err);
      },
    );
  },

  async submitStrayReport(input: {
    animalType: AnimalSpecies;
    urgency: RescueUrgency;
    reportCategory: ReportCategory;
    region?: string;
    province?: string;
    barangay: string;
    city: string;
    landmark: string;
    conditionNotes: string;
    approxLat: number;
    approxLng: number;
    localPhotoLabel?: string;
  }): Promise<string> {
    const uid = currentUid();
    const payload: Record<string, unknown> = {
      reporterId: uid,
      visibility: 'COMMUNITY',
      animalType: input.animalType,
      urgency: input.urgency,
      status: RescueStatus.REPORTED,
      reportCategory: input.reportCategory,
      barangay: input.barangay.trim().slice(0, 100),
      city: input.city.trim().slice(0, 100),
      landmark: input.landmark.trim().slice(0, 160),
      conditionNotes: input.conditionNotes.trim().slice(0, 500),
      approxLat: blurCoordinate(input.approxLat),
      approxLng: blurCoordinate(input.approxLng),
      flagCount: 0,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    };
    addIfPresent(payload, 'region', input.region?.slice(0, 80));
    addIfPresent(payload, 'province', input.province?.slice(0, 80));
    if (input.localPhotoLabel && input.localPhotoLabel.trim().length <= 300) {
      payload.localPhotoUri = input.localPhotoLabel.trim();
    }
    try {
      const ref = await addDoc(collection(db, COLS.STRAY_REPORTS), payload);
      return ref.id;
    } catch (error) {
      handleFirestoreError(error, OperationType.CREATE, COLS.STRAY_REPORTS);
      throw error;
    }
  },

  async claimRescueDispatch(reportId: string): Promise<void> {
    const uid = currentUid();
    try {
      await updateDoc(doc(db, COLS.STRAY_REPORTS, reportId), {
        rescuerId: uid,
        status: RescueStatus.DISPATCHED,
        updatedAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.UPDATE, `${COLS.STRAY_REPORTS}/${reportId}`);
      throw error;
    }
  },

  async advanceRescueStatus(reportId: string, nextStatus: RescueStatus): Promise<void> {
    try {
      await updateDoc(doc(db, COLS.STRAY_REPORTS, reportId), {
        status: nextStatus,
        updatedAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.UPDATE, `${COLS.STRAY_REPORTS}/${reportId}`);
      throw error;
    }
  },

  async flagStrayReport(
    reportId: string,
    reason: ModerationReason,
    details: string,
  ): Promise<void> {
    const uid = currentUid();
    try {
      await updateDoc(doc(db, COLS.STRAY_REPORTS, reportId), {
        flagCount: increment(1),
        updatedAt: serverTimestamp(),
      });
      await addDoc(collection(db, COLS.CONTENT_REPORTS), {
        reporterId: uid,
        targetType: 'STRAY_REPORT',
        targetId: reportId,
        reason,
        details: (details.trim() || reason).slice(0, 500),
        status: 'PENDING_REVIEW',
        createdAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.CREATE, COLS.CONTENT_REPORTS);
      throw error;
    }
  },

  // --- Adoption Applications ---
  observeMyApplications(
    uid: string,
    onData: (items: AdoptionApplication[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    const q = query(collection(db, COLS.APPLICATIONS), where('applicantId', '==', uid), limit(50));
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<AdoptionApplication>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.APPLICATIONS);
        onError(err);
      },
    );
  },

  observeShelterIncomingApplications(
    uid: string,
    onData: (items: AdoptionApplication[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    const q = query(collection(db, COLS.APPLICATIONS), where('shelterOwnerId', '==', uid), limit(50));
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<AdoptionApplication>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.APPLICATIONS);
        onError(err);
      },
    );
  },

  async submitAdoptionApplication(input: {
    animal: AnimalProfile;
    applicantName: string;
    householdType: HouseholdType;
    experienceNotes: string;
  }): Promise<string> {
    const uid = currentUid();
    const payload = {
      applicantId: uid,
      shelterOwnerId: input.animal.ownerId,
      animalId: input.animal.id,
      animalName: input.animal.name.slice(0, 60),
      applicantName: input.applicantName.trim().slice(0, 80),
      householdType: input.householdType,
      experienceNotes: input.experienceNotes.trim().slice(0, 500),
      status: ApplicationStatus.SUBMITTED,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    };
    try {
      const ref = await addDoc(collection(db, COLS.APPLICATIONS), payload);
      return ref.id;
    } catch (error) {
      handleFirestoreError(error, OperationType.CREATE, COLS.APPLICATIONS);
      throw error;
    }
  },

  async updateApplicationStatus(
    applicationId: string,
    status: ApplicationStatus,
    interviewNote?: string,
  ): Promise<void> {
    const update: Record<string, unknown> = {
      status,
      updatedAt: serverTimestamp(),
    };
    if (interviewNote?.trim()) {
      update.interviewNote = interviewNote.trim().slice(0, 240);
    }
    try {
      await updateDoc(doc(db, COLS.APPLICATIONS, applicationId), update);
    } catch (error) {
      handleFirestoreError(error, OperationType.UPDATE, `${COLS.APPLICATIONS}/${applicationId}`);
      throw error;
    }
  },

  // --- Volunteer Shifts ---
  observeVolunteerShifts(
    onData: (items: VolunteerShift[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    const q = query(collection(db, COLS.SHIFTS), where('visibility', '==', 'COMMUNITY'), limit(50));
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<VolunteerShift>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.SHIFTS);
        onError(err);
      },
    );
  },

  observeMyShiftSignups(
    uid: string,
    onData: (items: ShiftSignup[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    const q = query(collection(db, COLS.USERS, uid, COLS.SHIFT_SIGNUPS), limit(50));
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<ShiftSignup>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, `${COLS.USERS}/${uid}/${COLS.SHIFT_SIGNUPS}`);
        onError(err);
      },
    );
  },

  async joinShift(shift: VolunteerShift): Promise<void> {
    const uid = currentUid();
    try {
      await setDoc(doc(db, COLS.USERS, uid, COLS.SHIFT_SIGNUPS, shift.id), {
        shiftId: shift.id,
        shiftTitle: shift.title.slice(0, 100),
        shelterName: shift.shelterName.slice(0, 100),
        scheduleLabel: shift.scheduleLabel.slice(0, 80),
        createdAt: serverTimestamp(),
      });
      await updateDoc(doc(db, COLS.SHIFTS, shift.id), {
        filledSlots: increment(1),
        updatedAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.WRITE, `${COLS.SHIFTS}/${shift.id}`);
      throw error;
    }
  },

  async leaveShift(shiftId: string): Promise<void> {
    const uid = currentUid();
    try {
      await deleteDoc(doc(db, COLS.USERS, uid, COLS.SHIFT_SIGNUPS, shiftId));
      await updateDoc(doc(db, COLS.SHIFTS, shiftId), {
        filledSlots: increment(-1),
        updatedAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.DELETE, `${COLS.USERS}/${uid}/${COLS.SHIFT_SIGNUPS}/${shiftId}`);
      throw error;
    }
  },

  // --- Community Pantries ---
  observePantries(
    onData: (items: CommunityPantry[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    const q = query(collection(db, COLS.PANTRIES), where('visibility', '==', 'COMMUNITY'), limit(50));
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<CommunityPantry>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.PANTRIES);
        onError(err);
      },
    );
  },

  observeMyPantryPledges(
    uid: string,
    onData: (items: PantryPledge[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    const q = query(collection(db, COLS.USERS, uid, COLS.PANTRY_PLEDGES), limit(50));
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<PantryPledge>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, `${COLS.USERS}/${uid}/${COLS.PANTRY_PLEDGES}`);
        onError(err);
      },
    );
  },

  async pledgeToPantry(
    pantry: CommunityPantry,
    itemSummary: string,
    quantityLabel: string,
  ): Promise<void> {
    const uid = currentUid();
    const nextStock = Math.min(100, pantry.stockPercent + 8);
    try {
      await addDoc(collection(db, COLS.USERS, uid, COLS.PANTRY_PLEDGES), {
        pantryId: pantry.id,
        pantryName: pantry.name.slice(0, 100),
        itemSummary: itemSummary.trim().slice(0, 160),
        quantityLabel: quantityLabel.trim().slice(0, 60),
        createdAt: serverTimestamp(),
      });
      await updateDoc(doc(db, COLS.PANTRIES, pantry.id), {
        pledgeCount: increment(1),
        stockPercent: nextStock,
        updatedAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.UPDATE, `${COLS.PANTRIES}/${pantry.id}`);
      throw error;
    }
  },

  // --- Moderation Content Reports ---
  observeMyModerationReports(
    uid: string,
    onData: (items: ContentReport[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    const q = query(collection(db, COLS.CONTENT_REPORTS), where('reporterId', '==', uid), limit(50));
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<ContentReport>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.CONTENT_REPORTS);
        onError(err);
      },
    );
  },

  async submitModerationReport(input: {
    targetType: 'STRAY_REPORT' | 'ANIMAL' | 'PANTRY' | 'OTHER';
    targetId: string;
    reason: ModerationReason;
    details: string;
  }): Promise<void> {
    const uid = currentUid();
    try {
      await addDoc(collection(db, COLS.CONTENT_REPORTS), {
        reporterId: uid,
        targetType: input.targetType,
        targetId: input.targetId.slice(0, 128),
        reason: input.reason,
        details: (input.details.trim() || input.reason).slice(0, 500),
        status: 'PENDING_REVIEW',
        createdAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.CREATE, COLS.CONTENT_REPORTS);
      throw error;
    }
  },

  // --- Lost & Found ---
  observeLostFoundPosts(
    onData: (items: LostFoundPost[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    const q = query(collection(db, COLS.LOST_FOUND), where('visibility', '==', 'COMMUNITY'), limit(50));
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<LostFoundPost>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.LOST_FOUND);
        onError(err);
      },
    );
  },

  async submitLostFoundPost(input: {
    postType: 'LOST' | 'FOUND';
    species: AnimalSpecies;
    petName: string;
    region?: string;
    province?: string;
    city: string;
    barangay: string;
    description: string;
    contactHint: string;
  }): Promise<void> {
    const uid = currentUid();
    const payload: Record<string, unknown> = {
      ownerId: uid,
      visibility: 'COMMUNITY',
      postType: input.postType,
      species: input.species,
      petName: input.petName.trim().slice(0, 60),
      city: input.city.trim().slice(0, 100),
      barangay: input.barangay.trim().slice(0, 100),
      description: input.description.trim().slice(0, 400),
      contactHint: input.contactHint.trim().slice(0, 120),
      status: 'OPEN',
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    };
    addIfPresent(payload, 'region', input.region?.slice(0, 80));
    addIfPresent(payload, 'province', input.province?.slice(0, 80));
    try {
      await addDoc(collection(db, COLS.LOST_FOUND), payload);
    } catch (error) {
      handleFirestoreError(error, OperationType.CREATE, COLS.LOST_FOUND);
      throw error;
    }
  },

  async markLostFoundReunited(postId: string): Promise<void> {
    try {
      await updateDoc(doc(db, COLS.LOST_FOUND, postId), {
        status: 'REUNITED',
        updatedAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.UPDATE, `${COLS.LOST_FOUND}/${postId}`);
      throw error;
    }
  },

  // --- Donations ---
  observeDonations(
    onData: (items: DonationRecord[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    const q = query(collection(db, COLS.DONATIONS), where('visibility', '==', 'COMMUNITY'), limit(100));
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<DonationRecord>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.DONATIONS);
        onError(err);
      },
    );
  },

  async submitDonation(input: {
    donorName: string;
    shelterName: string;
    channel: DonationChannel;
    amountPhp: number;
    purpose: string;
    referenceCode: string;
  }): Promise<void> {
    const uid = currentUid();
    try {
      await addDoc(collection(db, COLS.DONATIONS), {
        donorId: uid,
        visibility: 'COMMUNITY',
        donorName: (input.donorName.trim() || 'Anonymous Donor').slice(0, 80),
        shelterName: input.shelterName.trim().slice(0, 100),
        channel: input.channel,
        amountPhp: Math.max(0, Math.min(1000000, Math.round(input.amountPhp))),
        purpose: input.purpose.trim().slice(0, 160),
        referenceCode: input.referenceCode.trim().slice(0, 60),
        status: 'PLEDGED',
        createdAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.CREATE, COLS.DONATIONS);
      throw error;
    }
  },

  // --- Medical Records ---
  observeMedicalRecords(
    onData: (items: MedicalRecord[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    const q = query(
      collection(db, COLS.MEDICAL_RECORDS),
      where('visibility', '==', 'COMMUNITY'),
      limit(100),
    );
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<MedicalRecord>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.MEDICAL_RECORDS);
        onError(err);
      },
    );
  },

  async addMedicalRecord(input: {
    animalId: string;
    animalName: string;
    recordType: MedicalRecordType;
    title: string;
    vetClinic: string;
    dateLabel: string;
    costPhp: number;
    notes?: string;
  }): Promise<void> {
    const uid = currentUid();
    const payload: Record<string, unknown> = {
      ownerId: uid,
      visibility: 'COMMUNITY',
      animalId: input.animalId,
      animalName: input.animalName.trim().slice(0, 60),
      recordType: input.recordType,
      title: input.title.trim().slice(0, 100),
      vetClinic: input.vetClinic.trim().slice(0, 100),
      dateLabel: input.dateLabel.trim().slice(0, 40),
      costPhp: Math.max(0, Math.min(200000, Math.round(input.costPhp))),
      createdAt: serverTimestamp(),
    };
    addIfPresent(payload, 'notes', input.notes?.slice(0, 300));
    try {
      await addDoc(collection(db, COLS.MEDICAL_RECORDS), payload);
    } catch (error) {
      handleFirestoreError(error, OperationType.CREATE, COLS.MEDICAL_RECORDS);
      throw error;
    }
  },

  // --- Live Chat ---
  observeChatMessages(
    uid: string,
    onData: (items: ChatMessage[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    const q = query(
      collection(db, COLS.CHAT_MESSAGES),
      where('participants', 'array-contains', uid),
      limit(100),
    );
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedAsc(mapDocs<ChatMessage>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.CHAT_MESSAGES);
        onError(err);
      },
    );
  },

  async sendChatMessage(input: {
    senderName: string;
    threadKey: string;
    text: string;
    otherParticipantId?: string;
  }): Promise<void> {
    const uid = currentUid();
    const participants = Array.from(
      new Set(input.otherParticipantId ? [uid, input.otherParticipantId] : [uid]),
    ).slice(0, 4);
    try {
      await addDoc(collection(db, COLS.CHAT_MESSAGES), {
        senderId: uid,
        senderName: (input.senderName.trim() || 'Community Member').slice(0, 80),
        threadKey: input.threadKey.trim().slice(0, 128),
        text: input.text.trim().slice(0, 600),
        participants,
        messageRead: false,
        createdAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.CREATE, COLS.CHAT_MESSAGES);
      throw error;
    }
  },

  async markMessageRead(messageId: string): Promise<void> {
    try {
      await updateDoc(doc(db, COLS.CHAT_MESSAGES, messageId), { messageRead: true });
    } catch (error) {
      handleFirestoreError(error, OperationType.UPDATE, `${COLS.CHAT_MESSAGES}/${messageId}`);
    }
  },

  // --- KYC Verification Requests ---
  observeMyVerificationRequests(
    uid: string,
    onData: (items: VerificationRequest[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    const q = query(
      collection(db, COLS.VERIFICATION_REQUESTS),
      where('applicantId', '==', uid),
      limit(30),
    );
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<VerificationRequest>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.VERIFICATION_REQUESTS);
        onError(err);
      },
    );
  },

  async submitVerificationRequest(input: {
    organizationName: string;
    docType: VerificationDocType;
    referenceNumber: string;
    requestedRole: UserPersona;
    applicationRefId?: string;
    shelterBoxPay?: string;
    lgu?: string;
    barangayId?: string;
    notes?: string;
  }): Promise<{ refId: string; validityStatus: 'VALID_FORMAT' | 'NEEDS_REVIEW'; validitySummary: string }> {
    const uid = currentUid();
    const role = isRescuerOrShelter(input.requestedRole) ? input.requestedRole : UserPersona.RESCUER;
    const refId = input.applicationRefId?.trim() || generateApplicationRefId(role);
    const validity = evaluateKycDocumentValidity({
      organizationName: input.organizationName,
      docType: input.docType,
      referenceNumber: input.referenceNumber,
      applicationRefId: refId,
      requestedRole: role,
      shelterBoxPay: input.shelterBoxPay,
      lgu: input.lgu,
      barangayId: input.barangayId,
      notes: input.notes,
    });
    const payload: Record<string, unknown> = {
      applicantId: uid,
      organizationName: input.organizationName.trim().slice(0, 100),
      docType: input.docType,
      referenceNumber: input.referenceNumber.trim().slice(0, 80),
      applicationRefId: refId.slice(0, 40),
      requestedRole: role,
      validityStatus: validity.status,
      validitySummary: validity.summary.slice(0, 240),
      reviewInboxEmail: OFFICIAL_ADMIN_EMAIL,
      status: 'PENDING_REVIEW',
      createdAt: serverTimestamp(),
    };
    addIfPresent(payload, 'shelterBoxPay', input.shelterBoxPay?.slice(0, 100));
    addIfPresent(payload, 'lgu', input.lgu?.slice(0, 100));
    addIfPresent(payload, 'barangayId', input.barangayId?.slice(0, 80));
    addIfPresent(payload, 'notes', input.notes?.slice(0, 300));
    try {
      await addDoc(collection(db, COLS.VERIFICATION_REQUESTS), payload);
      return { refId, validityStatus: validity.status, validitySummary: validity.summary };
    } catch (error) {
      handleFirestoreError(error, OperationType.CREATE, COLS.VERIFICATION_REQUESTS);
      throw error;
    }
  },

  // --- Super Admin Operations (strictly sagippaws@gmail.com) ---
  observeAllVerificationRequests(
    onData: (items: VerificationRequest[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    if (!isSuperAdminSignedIn()) {
      onData([]);
      return () => undefined;
    }
    const q = query(collection(db, COLS.VERIFICATION_REQUESTS), limit(100));
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<VerificationRequest>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.VERIFICATION_REQUESTS);
        onError(err);
      },
    );
  },

  observeAllUsers(
    onData: (items: UserProfile[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    if (!isSuperAdminSignedIn()) {
      onData([]);
      return () => undefined;
    }
    const q = query(collection(db, COLS.USERS), limit(100));
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<UserProfile>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.USERS);
        onError(err);
      },
    );
  },

  observeAllModerationReports(
    onData: (items: ContentReport[]) => void,
    onError: (err: unknown) => void,
  ): Unsubscribe {
    if (!isSuperAdminSignedIn()) {
      onData([]);
      return () => undefined;
    }
    const q = query(collection(db, COLS.CONTENT_REPORTS), limit(100));
    return onSnapshot(
      q,
      (snap) => onData(sortByCreatedDesc(mapDocs<ContentReport>(snap))),
      (err) => {
        handleFirestoreError(err, OperationType.LIST, COLS.CONTENT_REPORTS);
        onError(err);
      },
    );
  },

  async reviewVerificationRequest(input: {
    requestId: string;
    applicantId: string;
    decision: 'APPROVED' | 'REJECTED';
    grantRole?: UserPersona;
    reviewNote: string;
  }): Promise<void> {
    if (!isSuperAdminSignedIn()) {
      throw new Error(`Only Super Admin (${OFFICIAL_ADMIN_EMAIL}) can review KYC requests.`);
    }
    const reqRef = doc(db, COLS.VERIFICATION_REQUESTS, input.requestId);
    const userRef = doc(db, COLS.USERS, input.applicantId);
    try {
      await runTransaction(db, async (tx) => {
        const userSnap = await tx.get(userRef);
        if (input.decision === 'APPROVED' && input.grantRole && isRescuerOrShelter(input.grantRole)) {
          if (userSnap.exists()) {
            const currentRoles = resolveApprovedRoles(userSnap.data().approvedRoles as string[] | undefined);
            currentRoles.add(input.grantRole);
            tx.update(userRef, {
              approvedRoles: Array.from(currentRoles),
              updatedAt: serverTimestamp(),
            });
          }
        }
        tx.update(reqRef, {
          status: input.decision,
          reviewNote: (input.reviewNote.trim() || input.decision).slice(0, 240),
          updatedAt: serverTimestamp(),
        });
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.WRITE, `${COLS.VERIFICATION_REQUESTS}/${input.requestId}`);
      throw error;
    }
  },

  async setUserApprovedRoles(targetUserId: string, roles: UserPersona[]): Promise<void> {
    if (!isSuperAdminSignedIn()) {
      throw new Error(`Only Super Admin (${OFFICIAL_ADMIN_EMAIL}) can manage user roles.`);
    }
    const unique = Array.from(new Set([UserPersona.ADOPTER, ...roles]));
    try {
      await updateDoc(doc(db, COLS.USERS, targetUserId), {
        approvedRoles: unique,
        updatedAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.UPDATE, `${COLS.USERS}/${targetUserId}`);
      throw error;
    }
  },

  async resolveModerationReport(
    reportId: string,
    decision: 'RESOLVED' | 'DISMISSED',
  ): Promise<void> {
    if (!isSuperAdminSignedIn()) {
      throw new Error(`Only Super Admin (${OFFICIAL_ADMIN_EMAIL}) can resolve moderation reports.`);
    }
    try {
      await updateDoc(doc(db, COLS.CONTENT_REPORTS, reportId), {
        status: decision,
        updatedAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.UPDATE, `${COLS.CONTENT_REPORTS}/${reportId}`);
      throw error;
    }
  },

  // --- Idempotent Starter Seed (safely guarded per collection) ---
  async seedInitialCommunityDataIfEmpty(): Promise<void> {
    const uid = auth.currentUser?.uid;
    if (!uid) return;

    const trySeed = async (colName: string, fn: () => Promise<void>) => {
      try {
        const snap = await getDocs(query(collection(db, colName), where('visibility', '==', 'COMMUNITY'), limit(1)));
        if (snap.empty) {
          await fn();
        }
      } catch {
        // Silently ignore seed permission errors for non-shelter accounts or offline first run.
      }
    };

    await trySeed(COLS.STRAY_REPORTS, async () => {
      await addDoc(collection(db, COLS.STRAY_REPORTS), {
        reporterId: uid,
        visibility: 'COMMUNITY',
        animalType: AnimalSpecies.ASPIN,
        urgency: RescueUrgency.URGENT,
        status: RescueStatus.REPORTED,
        reportCategory: ReportCategory.INJURED,
        region: 'NCR (Metro Manila)',
        barangay: 'Brgy. Kapitolyo',
        city: 'Pasig City',
        landmark: 'Near West Capitol Drive bakery',
        conditionNotes: 'Limping hind leg, shy but approachable with food.',
        approxLat: 14.57,
        approxLng: 121.06,
        flagCount: 0,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    });

    await trySeed(COLS.SHIFTS, async () => {
      await addDoc(collection(db, COLS.SHIFTS), {
        ownerId: uid,
        visibility: 'COMMUNITY',
        title: 'Saturday Morning Shelter Feeding',
        shelterName: 'PAWS Animal Rehabilitation Center',
        barangay: 'Loyola Heights',
        city: 'Quezon City',
        scheduleLabel: 'Sat · 8:00 AM – 11:00 AM',
        category: ShiftCategory.FEEDING,
        maxSlots: 12,
        filledSlots: 4,
        shelterVerified: true,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    });

    await trySeed(COLS.PANTRIES, async () => {
      await addDoc(collection(db, COLS.PANTRIES), {
        ownerId: uid,
        visibility: 'COMMUNITY',
        name: 'Kapitolyo Community Pet Pantry',
        barangay: 'Brgy. Kapitolyo',
        city: 'Pasig City',
        scheduleLabel: 'Daily · 7:00 AM – 9:00 PM',
        neededItems: 'Dry dog kibble, canned cat food, clean bowls',
        stockPercent: 52,
        pantryVerified: true,
        pledgeCount: 14,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    });

    await trySeed(COLS.LOST_FOUND, async () => {
      await addDoc(collection(db, COLS.LOST_FOUND), {
        ownerId: uid,
        visibility: 'COMMUNITY',
        postType: 'LOST',
        species: AnimalSpecies.ASPIN,
        petName: 'Brownie',
        region: 'NCR (Metro Manila)',
        city: 'Quezon City',
        barangay: 'Brgy. Teachers Village',
        description: 'Tan short-haired Aspin wearing a faded blue collar. Friendly and responds to whistle.',
        contactHint: 'Message via SagipPaws Live Chat',
        status: 'OPEN',
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    });

    await trySeed(COLS.DONATIONS, async () => {
      await addDoc(collection(db, COLS.DONATIONS), {
        donorId: uid,
        visibility: 'COMMUNITY',
        donorName: 'Barangay Bayanihan Circle',
        shelterName: 'SagipPaws Emergency Vet Fund',
        channel: DonationChannel.GCASH,
        amountPhp: 1500,
        purpose: 'Anti-rabies vaccines and kapon transport',
        referenceCode: 'SP-SEED-001',
        status: 'PLEDGED',
        createdAt: serverTimestamp(),
      });
    });

    await trySeed(COLS.MEDICAL_RECORDS, async () => {
      await addDoc(collection(db, COLS.MEDICAL_RECORDS), {
        ownerId: uid,
        visibility: 'COMMUNITY',
        animalId: 'seed_bantay',
        animalName: 'Bantay',
        recordType: MedicalRecordType.ANTI_RABIES,
        title: 'Annual Anti-Rabies Booster',
        vetClinic: 'QC Veterinary Department',
        dateLabel: 'Jan 2026',
        costPhp: 0,
        notes: 'Cleared for adoption.',
        createdAt: serverTimestamp(),
      });
    });
  },
};
