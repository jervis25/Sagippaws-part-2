import type { Timestamp } from 'firebase/firestore';

export type UiState<T> =
  | { kind: 'loading' }
  | { kind: 'success'; data: T }
  | { kind: 'error'; message: string };

export enum UserPersona {
  ADOPTER = 'ADOPTER',
  RESCUER = 'RESCUER',
  SHELTER_STAFF = 'SHELTER_STAFF',
}

export const USER_PERSONA_META: Record<UserPersona, { label: string; subtitle: string }> = {
  [UserPersona.ADOPTER]: {
    label: 'Adopter',
    subtitle: 'Browse Aspins & Puspins and track applications',
  },
  [UserPersona.RESCUER]: {
    label: 'Field Rescuer',
    subtitle: 'Claim live stray alerts and log field rescues',
  },
  [UserPersona.SHELTER_STAFF]: {
    label: 'Shelter Staff',
    subtitle: 'Manage animal intake, statuses, and pantries',
  },
};

export function isRescuerOrShelter(persona: UserPersona): boolean {
  return persona === UserPersona.RESCUER || persona === UserPersona.SHELTER_STAFF;
}

export function safePersona(raw?: string | null): UserPersona {
  if (raw === UserPersona.RESCUER || raw === UserPersona.SHELTER_STAFF || raw === UserPersona.ADOPTER) {
    return raw;
  }
  return UserPersona.ADOPTER;
}

export enum AnimalSpecies {
  ASPIN = 'ASPIN',
  PUSPIN = 'PUSPIN',
  OTHER = 'OTHER',
}

export const ANIMAL_SPECIES_LABEL: Record<AnimalSpecies, string> = {
  [AnimalSpecies.ASPIN]: 'Aspin',
  [AnimalSpecies.PUSPIN]: 'Puspin',
  [AnimalSpecies.OTHER]: 'Other',
};

export function safeSpecies(raw?: string | null): AnimalSpecies {
  if (raw === AnimalSpecies.ASPIN || raw === AnimalSpecies.PUSPIN || raw === AnimalSpecies.OTHER) {
    return raw;
  }
  return AnimalSpecies.ASPIN;
}

export enum AnimalStatus {
  RESCUED = 'RESCUED',
  IN_TREATMENT = 'IN_TREATMENT',
  AVAILABLE = 'AVAILABLE',
  RESERVED = 'RESERVED',
  ADOPTED = 'ADOPTED',
}

export const ANIMAL_STATUS_LABEL: Record<AnimalStatus, string> = {
  [AnimalStatus.RESCUED]: 'Rescued',
  [AnimalStatus.IN_TREATMENT]: 'In Treatment',
  [AnimalStatus.AVAILABLE]: 'Available',
  [AnimalStatus.RESERVED]: 'Reserved',
  [AnimalStatus.ADOPTED]: 'Adopted',
};

export function nextAnimalStatus(status: AnimalStatus): AnimalStatus | null {
  switch (status) {
    case AnimalStatus.RESCUED:
      return AnimalStatus.IN_TREATMENT;
    case AnimalStatus.IN_TREATMENT:
      return AnimalStatus.AVAILABLE;
    case AnimalStatus.AVAILABLE:
      return AnimalStatus.RESERVED;
    case AnimalStatus.RESERVED:
      return AnimalStatus.ADOPTED;
    case AnimalStatus.ADOPTED:
      return null;
  }
}

export function safeAnimalStatus(raw?: string | null): AnimalStatus {
  if (raw && raw in ANIMAL_STATUS_LABEL) return raw as AnimalStatus;
  return AnimalStatus.AVAILABLE;
}

export enum RescueUrgency {
  CRITICAL = 'CRITICAL',
  URGENT = 'URGENT',
  MODERATE = 'MODERATE',
}

export const RESCUE_URGENCY_LABEL: Record<RescueUrgency, string> = {
  [RescueUrgency.CRITICAL]: 'Critical',
  [RescueUrgency.URGENT]: 'Urgent',
  [RescueUrgency.MODERATE]: 'Moderate',
};

export function safeUrgency(raw?: string | null): RescueUrgency {
  if (raw && raw in RESCUE_URGENCY_LABEL) return raw as RescueUrgency;
  return RescueUrgency.URGENT;
}

export enum ReportCategory {
  STRAY = 'STRAY',
  INJURED = 'INJURED',
  ABUSE = 'ABUSE',
}

export const REPORT_CATEGORY_LABEL: Record<ReportCategory, string> = {
  [ReportCategory.STRAY]: 'Stray Sighting',
  [ReportCategory.INJURED]: 'Injured Animal',
  [ReportCategory.ABUSE]: 'Suspected Abuse',
};

export function safeReportCategory(raw?: string | null): ReportCategory {
  if (raw && raw in REPORT_CATEGORY_LABEL) return raw as ReportCategory;
  return ReportCategory.STRAY;
}

export enum RescueStatus {
  REPORTED = 'REPORTED',
  DISPATCHED = 'DISPATCHED',
  EN_ROUTE = 'EN_ROUTE',
  RESCUED = 'RESCUED',
  AT_SHELTER = 'AT_SHELTER',
}

export const RESCUE_STATUS_META: Record<RescueStatus, { label: string; stepIndex: number }> = {
  [RescueStatus.REPORTED]: { label: 'Reported', stepIndex: 0 },
  [RescueStatus.DISPATCHED]: { label: 'Dispatched', stepIndex: 1 },
  [RescueStatus.EN_ROUTE]: { label: 'En Route', stepIndex: 2 },
  [RescueStatus.RESCUED]: { label: 'Rescued', stepIndex: 3 },
  [RescueStatus.AT_SHELTER]: { label: 'At Shelter', stepIndex: 4 },
};

export const RESCUE_STATUS_ORDER: RescueStatus[] = [
  RescueStatus.REPORTED,
  RescueStatus.DISPATCHED,
  RescueStatus.EN_ROUTE,
  RescueStatus.RESCUED,
  RescueStatus.AT_SHELTER,
];

export function nextRescueStatus(status: RescueStatus): RescueStatus | null {
  switch (status) {
    case RescueStatus.REPORTED:
      return RescueStatus.DISPATCHED;
    case RescueStatus.DISPATCHED:
      return RescueStatus.EN_ROUTE;
    case RescueStatus.EN_ROUTE:
      return RescueStatus.RESCUED;
    case RescueStatus.RESCUED:
      return RescueStatus.AT_SHELTER;
    case RescueStatus.AT_SHELTER:
      return null;
  }
}

export function safeRescueStatus(raw?: string | null): RescueStatus {
  if (raw && raw in RESCUE_STATUS_META) return raw as RescueStatus;
  return RescueStatus.REPORTED;
}

export enum ApplicationStatus {
  SUBMITTED = 'SUBMITTED',
  UNDER_REVIEW = 'UNDER_REVIEW',
  INTERVIEW = 'INTERVIEW',
  APPROVED = 'APPROVED',
  DECLINED = 'DECLINED',
}

export const APPLICATION_STATUS_LABEL: Record<ApplicationStatus, string> = {
  [ApplicationStatus.SUBMITTED]: 'Submitted',
  [ApplicationStatus.UNDER_REVIEW]: 'Under Review',
  [ApplicationStatus.INTERVIEW]: 'Interview',
  [ApplicationStatus.APPROVED]: 'Approved',
  [ApplicationStatus.DECLINED]: 'Declined',
};

export function safeApplicationStatus(raw?: string | null): ApplicationStatus {
  if (raw && raw in APPLICATION_STATUS_LABEL) return raw as ApplicationStatus;
  return ApplicationStatus.SUBMITTED;
}

export enum HouseholdType {
  HOUSE_WITH_YARD = 'HOUSE_WITH_YARD',
  APARTMENT = 'APARTMENT',
  CONDO = 'CONDO',
  OTHER = 'OTHER',
}

export const HOUSEHOLD_TYPE_LABEL: Record<HouseholdType, string> = {
  [HouseholdType.HOUSE_WITH_YARD]: 'House w/ Yard',
  [HouseholdType.APARTMENT]: 'Apartment',
  [HouseholdType.CONDO]: 'Condo',
  [HouseholdType.OTHER]: 'Other',
};

export function safeHouseholdType(raw?: string | null): HouseholdType {
  if (raw && raw in HOUSEHOLD_TYPE_LABEL) return raw as HouseholdType;
  return HouseholdType.HOUSE_WITH_YARD;
}

export enum ShiftCategory {
  RESCUE_TRANSPORT = 'RESCUE_TRANSPORT',
  FEEDING = 'FEEDING',
  VACCINATION = 'VACCINATION',
  FOSTER_CARE = 'FOSTER_CARE',
}

export const SHIFT_CATEGORY_LABEL: Record<ShiftCategory, string> = {
  [ShiftCategory.RESCUE_TRANSPORT]: 'Rescue Transport',
  [ShiftCategory.FEEDING]: 'Shelter Feeding',
  [ShiftCategory.VACCINATION]: 'Vaccination Drive',
  [ShiftCategory.FOSTER_CARE]: 'Foster Care',
};

export function safeShiftCategory(raw?: string | null): ShiftCategory {
  if (raw && raw in SHIFT_CATEGORY_LABEL) return raw as ShiftCategory;
  return ShiftCategory.FEEDING;
}

export enum ModerationReason {
  FALSE_REPORT = 'FALSE_REPORT',
  SPAM = 'SPAM',
  CRUELTY_MEDIA = 'CRUELTY_MEDIA',
  SCAM_SUSPECTED = 'SCAM_SUSPECTED',
  INAPPROPRIATE = 'INAPPROPRIATE',
}

export const MODERATION_REASON_LABEL: Record<ModerationReason, string> = {
  [ModerationReason.FALSE_REPORT]: 'False stray report',
  [ModerationReason.SPAM]: 'Spam or duplicate',
  [ModerationReason.CRUELTY_MEDIA]: 'Cruelty or graphic media',
  [ModerationReason.SCAM_SUSPECTED]: 'Suspected donation scam',
  [ModerationReason.INAPPROPRIATE]: 'Inappropriate content',
};

export function safeModerationReason(raw?: string | null): ModerationReason {
  if (raw && raw in MODERATION_REASON_LABEL) return raw as ModerationReason;
  return ModerationReason.FALSE_REPORT;
}

export enum DonationChannel {
  GCASH = 'GCASH',
  MAYA = 'MAYA',
  BANK_TRANSFER = 'BANK_TRANSFER',
  IN_KIND = 'IN_KIND',
}

export const DONATION_CHANNEL_LABEL: Record<DonationChannel, string> = {
  [DonationChannel.GCASH]: 'GCash',
  [DonationChannel.MAYA]: 'Maya',
  [DonationChannel.BANK_TRANSFER]: 'Bank Transfer',
  [DonationChannel.IN_KIND]: 'In-Kind Goods',
};

export function safeDonationChannel(raw?: string | null): DonationChannel {
  if (raw && raw in DONATION_CHANNEL_LABEL) return raw as DonationChannel;
  return DonationChannel.GCASH;
}

export enum MedicalRecordType {
  ANTI_RABIES = 'ANTI_RABIES',
  DEWORMING = 'DEWORMING',
  KAPON = 'KAPON',
  FIVE_IN_ONE = 'FIVE_IN_ONE',
  VET_CHECK = 'VET_CHECK',
}

export const MEDICAL_RECORD_TYPE_LABEL: Record<MedicalRecordType, string> = {
  [MedicalRecordType.ANTI_RABIES]: 'Anti-Rabies',
  [MedicalRecordType.DEWORMING]: 'Deworming',
  [MedicalRecordType.KAPON]: 'Kapon / Spay-Neuter',
  [MedicalRecordType.FIVE_IN_ONE]: '5-in-1 / Core Vax',
  [MedicalRecordType.VET_CHECK]: 'Vet Checkup',
};

export function safeMedicalRecordType(raw?: string | null): MedicalRecordType {
  if (raw && raw in MEDICAL_RECORD_TYPE_LABEL) return raw as MedicalRecordType;
  return MedicalRecordType.VET_CHECK;
}

export enum VerificationDocType {
  SEC_NGO = 'SEC_NGO',
  LGU_VET = 'LGU_VET',
  BAI_CERT = 'BAI_CERT',
  VOLUNTEER_ID = 'VOLUNTEER_ID',
}

export const VERIFICATION_DOC_TYPE_LABEL: Record<VerificationDocType, string> = {
  [VerificationDocType.SEC_NGO]: 'SEC NGO Registration',
  [VerificationDocType.LGU_VET]: 'LGU / City Vet Office',
  [VerificationDocType.BAI_CERT]: 'BAI Facility Certificate',
  [VerificationDocType.VOLUNTEER_ID]: 'Rescuer / Barangay ID',
};

export function safeVerificationDocType(raw?: string | null): VerificationDocType {
  if (raw && raw in VERIFICATION_DOC_TYPE_LABEL) return raw as VerificationDocType;
  return VerificationDocType.SEC_NGO;
}

export const OFFICIAL_ADMIN_EMAIL = 'sagippaws@gmail.com';
export const APPROVED_ADMIN_EMAILS = new Set([OFFICIAL_ADMIN_EMAIL]);

export function isApprovedAdminMetadata(email?: string | null): boolean {
  const normalized = email?.trim().toLowerCase();
  if (!normalized) return false;
  return APPROVED_ADMIN_EMAILS.has(normalized);
}

export function resolveApprovedRoles(raw?: string[] | null): Set<UserPersona> {
  const result = new Set<UserPersona>([UserPersona.ADOPTER]);
  (raw ?? []).forEach((entry) => {
    if (entry === UserPersona.RESCUER || entry === UserPersona.SHELTER_STAFF || entry === UserPersona.ADOPTER) {
      result.add(entry);
    }
  });
  return result;
}

const REF_ALPHABET = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';

export function generateApplicationRefId(requestedRole?: UserPersona | null): string {
  const roleCode =
    requestedRole === UserPersona.RESCUER
      ? 'RSC'
      : requestedRole === UserPersona.SHELTER_STAFF
        ? 'SHL'
        : 'KYC';
  const now = new Date();
  const y = now.getUTCFullYear();
  const m = String(now.getUTCMonth() + 1).padStart(2, '0');
  const d = String(now.getUTCDate()).padStart(2, '0');
  const datePart = `${y}${m}${d}`;
  let suffix = '';
  for (let i = 0; i < 4; i++) {
    suffix += REF_ALPHABET[Math.floor(Math.random() * REF_ALPHABET.length)];
  }
  return `SP-${roleCode}-${datePart}-${suffix}`;
}

export interface KycSubmissionPayload {
  organizationName: string;
  docType: VerificationDocType;
  referenceNumber: string;
  applicationRefId: string;
  requestedRole: UserPersona;
  shelterBoxPay?: string;
  lgu?: string;
  barangayId?: string;
  notes?: string;
}

export interface KycValidityResult {
  status: 'VALID_FORMAT' | 'NEEDS_REVIEW';
  summary: string;
}

const INVALID_REF_PLACEHOLDERS = new Set([
  'NA',
  'N/A',
  'NONE',
  'TBD',
  'PENDING',
  'TEST',
  'KYC-PENDING',
  'PENDING-REF',
  '0000',
  '1234',
  '12345',
]);

export function evaluateKycDocumentValidity(payload: KycSubmissionPayload): KycValidityResult {
  const issues: string[] = [];
  const passed: string[] = [];

  const org = payload.organizationName.trim();
  if (org.length >= 3) passed.push('Org name');
  else issues.push('Org name too short');

  if (isRescuerOrShelter(payload.requestedRole)) passed.push('Role');
  else issues.push('Invalid role');

  const ref = payload.referenceNumber.trim().toUpperCase();
  const hasDigit = /\d/.test(ref);
  const validChars = /^[A-Z0-9\-/\s]{5,80}$/.test(ref);
  const allSameChar = ref.length > 0 && ref.split('').every((ch) => ch === ref[0]);
  const isPlaceholder = INVALID_REF_PLACEHOLDERS.has(ref) || allSameChar;
  const minLen = payload.docType === VerificationDocType.SEC_NGO ? 6 : 5;

  if (ref.length >= minLen && hasDigit && validChars && !isPlaceholder) {
    passed.push('Ref # format');
  } else {
    issues.push('Ref # needs closer review');
  }

  const lgu = (payload.lgu ?? '').trim();
  const barangayId = (payload.barangayId ?? '').trim();
  const shelterBoxPay = (payload.shelterBoxPay ?? '').trim();

  if (payload.docType === VerificationDocType.LGU_VET) {
    if (lgu.length >= 3) passed.push('LGU');
    else issues.push('Missing LGU');
  } else if (payload.docType === VerificationDocType.VOLUNTEER_ID) {
    if (barangayId.length >= 3) passed.push('Barangay ID');
    else issues.push('Missing Barangay ID');
  } else {
    if (lgu.length > 0) passed.push('LGU');
    if (barangayId.length > 0) passed.push('Barangay ID');
  }

  if (shelterBoxPay.length >= 5) {
    passed.push('Box Pay');
  }

  if (issues.length === 0) {
    return {
      status: 'VALID_FORMAT',
      summary: `Auto-checked valid: ${passed.join(', ')}. Awaiting Super Admin final approval.`,
    };
  }
  return {
    status: 'NEEDS_REVIEW',
    summary: `Flagged: ${issues.join(', ')}. Awaiting Super Admin review.`,
  };
}

/**
 * RA 10173 Data Privacy helper: rounds GPS coordinates to 2 decimal places (~1.1 km grid)
 */
export function blurCoordinate(raw: number): number {
  return Math.round(raw * 100) / 100;
}

export interface UserProfile {
  id: string;
  userId: string;
  displayName: string;
  persona: string;
  approvedRoles?: string[];
  region?: string;
  province?: string;
  barangay?: string;
  city?: string;
  phone?: string;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface AnimalProfile {
  id: string;
  ownerId: string;
  visibility: string;
  name: string;
  species: string;
  ageLabel: string;
  gender: string;
  status: string;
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
  shelterVerified: boolean;
  photoKey: string;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface StrayReport {
  id: string;
  reporterId: string;
  rescuerId?: string;
  visibility: string;
  animalType: string;
  urgency: string;
  status: string;
  reportCategory?: string;
  region?: string;
  province?: string;
  barangay: string;
  city: string;
  landmark: string;
  conditionNotes: string;
  approxLat: number;
  approxLng: number;
  localPhotoUri?: string;
  flagCount: number;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface AdoptionApplication {
  id: string;
  applicantId: string;
  shelterOwnerId: string;
  animalId: string;
  animalName: string;
  applicantName: string;
  householdType: string;
  experienceNotes: string;
  interviewNote?: string;
  status: string;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface VolunteerShift {
  id: string;
  ownerId: string;
  visibility: string;
  title: string;
  shelterName: string;
  barangay: string;
  city: string;
  scheduleLabel: string;
  category: string;
  maxSlots: number;
  filledSlots: number;
  shelterVerified: boolean;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface ShiftSignup {
  id: string;
  shiftId: string;
  shiftTitle: string;
  shelterName: string;
  scheduleLabel: string;
  createdAt?: Timestamp | null;
}

export interface CommunityPantry {
  id: string;
  ownerId: string;
  visibility: string;
  name: string;
  barangay: string;
  city: string;
  scheduleLabel: string;
  neededItems: string;
  stockPercent: number;
  pantryVerified: boolean;
  pledgeCount: number;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface PantryPledge {
  id: string;
  pantryId: string;
  pantryName: string;
  itemSummary: string;
  quantityLabel: string;
  createdAt?: Timestamp | null;
}

export interface ContentReport {
  id: string;
  reporterId: string;
  targetType: string;
  targetId: string;
  reason: string;
  details: string;
  status: string;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface LostFoundPost {
  id: string;
  ownerId: string;
  visibility: string;
  postType: string;
  species: string;
  petName: string;
  region?: string;
  province?: string;
  city: string;
  barangay: string;
  description: string;
  contactHint: string;
  status: string;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface DonationRecord {
  id: string;
  donorId: string;
  visibility: string;
  donorName: string;
  shelterName: string;
  channel: string;
  amountPhp: number;
  purpose: string;
  referenceCode: string;
  status: string;
  createdAt?: Timestamp | null;
}

export interface MedicalRecord {
  id: string;
  ownerId: string;
  visibility: string;
  animalId: string;
  animalName: string;
  recordType: string;
  title: string;
  vetClinic: string;
  dateLabel: string;
  costPhp: number;
  notes?: string;
  createdAt?: Timestamp | null;
}

export interface ChatMessage {
  id: string;
  senderId: string;
  senderName: string;
  threadKey: string;
  text: string;
  participants: string[];
  messageRead: boolean;
  createdAt?: Timestamp | null;
}

export interface VerificationRequest {
  id: string;
  applicantId: string;
  organizationName: string;
  docType: string;
  referenceNumber: string;
  applicationRefId?: string;
  requestedRole?: string;
  shelterBoxPay?: string;
  lgu?: string;
  barangayId?: string;
  validityStatus?: string;
  validitySummary?: string;
  notes?: string;
  reviewInboxEmail?: string;
  reviewNote?: string;
  status: string;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface EmergencyHotline {
  id: string;
  name: string;
  area: string;
  category: string;
  phone: string;
  hours: string;
  verified?: boolean;
}

export interface PartnerMapPin {
  id: string;
  name: string;
  category: string;
  address: string;
  lat: number;
  lng: number;
  xFraction: number;
  yFraction: number;
  details: string;
}

export interface EduGuide {
  id: string;
  tag: string;
  titleEn: string;
  titleFil: string;
  bodyEn: string;
  bodyFil: string;
}
