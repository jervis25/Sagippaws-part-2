import React, { useEffect, useState } from 'react';
import {
  BadgeCheck,
  Globe,
  Lock,
  LogOut,
  MessageCircle,
  Moon,
  Plus,
  ShieldCheck,
  Sun,
} from 'lucide-react';
import {
  BottomSheet,
  EmptyStateCard,
  PWAInstallCard,
  StatusBadge,
} from '../components/CommonComponents';
import { DirectoryData } from '../data/directoryData';
import { AppLanguage, type LocalizedStrings } from '../data/i18n';
import {
  AnimalSpecies,
  APPLICATION_STATUS_LABEL,
  ApplicationStatus,
  HOUSEHOLD_TYPE_LABEL,
  HouseholdType,
  MODERATION_REASON_LABEL,
  resolveApprovedRoles,
  safeApplicationStatus,
  safeModerationReason,
  USER_PERSONA_META,
  UserPersona,
  VerificationDocType,
  type AdoptionApplication,
  type ContentReport,
  type PantryPledge,
  type ShiftSignup,
  type StrayReport,
  type UserProfile,
  type VerificationRequest,
} from '../data/models';
import { KycApplicationDialog } from './AnalyticsKycScreen';

export function AdoptionPipelineScreen({
  strings,
  incomingApplications,
  onUpdateApplicationStatus,
}: {
  strings: LocalizedStrings;
  incomingApplications: AdoptionApplication[];
  onUpdateApplicationStatus: (
    applicationId: string,
    status: ApplicationStatus,
    note?: string,
  ) => Promise<void>;
}) {
  return (
    <div className="space-y-4 pb-6">
      <div>
        <h2 className="font-display text-xl font-bold">{strings.incomingRequestsTitle}</h2>
        <p className="text-xs text-[var(--sagip-muted)]">{strings.incomingRequestsSubtitle}</p>
      </div>
      {incomingApplications.length === 0 ? (
        <EmptyStateCard
          icon={<BadgeCheck className="h-6 w-6" />}
          title="No incoming applications"
          subtitle="Adoption requests submitted for your shelter animals will appear live here."
        />
      ) : (
        <div className="space-y-3">
          {incomingApplications.map((app) => {
            const status = safeApplicationStatus(app.status);
            const done = status === ApplicationStatus.APPROVED || status === ApplicationStatus.DECLINED;
            return (
              <div
                key={app.id}
                className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4"
              >
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <h3 className="font-display text-base font-bold">{app.animalName}</h3>
                    <p className="text-xs text-[var(--sagip-muted)]">
                      {app.applicantName} ·{' '}
                      {HOUSEHOLD_TYPE_LABEL[app.householdType as HouseholdType] ?? app.householdType}
                    </p>
                  </div>
                  <StatusBadge
                    label={APPLICATION_STATUS_LABEL[status]}
                    tone={
                      status === ApplicationStatus.APPROVED
                        ? 'primary'
                        : status === ApplicationStatus.DECLINED
                          ? 'error'
                          : 'tertiary'
                    }
                  />
                </div>
                <p className="mt-2 text-xs leading-relaxed text-[var(--sagip-on-bg)]/90">
                  {app.experienceNotes}
                </p>
                {!done && (
                  <div className="mt-3 grid grid-cols-3 gap-1.5">
                    <button
                      type="button"
                      onClick={() =>
                        void onUpdateApplicationStatus(
                          app.id,
                          ApplicationStatus.INTERVIEW,
                          'Scheduled for quick shelter call',
                        )
                      }
                      className="min-h-9 rounded-xl bg-[var(--sagip-tertiary-container)] text-[11px] font-bold text-[var(--sagip-on-tertiary-container)]"
                    >
                      Interview
                    </button>
                    <button
                      type="button"
                      onClick={() =>
                        void onUpdateApplicationStatus(
                          app.id,
                          ApplicationStatus.APPROVED,
                          'Application approved — ready for meet & greet!',
                        )
                      }
                      className="min-h-9 rounded-xl bg-[var(--sagip-primary)] text-[11px] font-bold text-[var(--sagip-on-primary)]"
                    >
                      Approve
                    </button>
                    <button
                      type="button"
                      onClick={() =>
                        void onUpdateApplicationStatus(
                          app.id,
                          ApplicationStatus.DECLINED,
                          'Thank you for applying',
                        )
                      }
                      className="min-h-9 rounded-xl bg-[var(--sagip-error-container)] text-[11px] font-bold text-[var(--sagip-on-error-container)]"
                    >
                      Decline
                    </button>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}

export function ProfileDeskScreen({
  strings,
  language,
  isDark,
  isSuperAdmin,
  userEmail,
  userProfile,
  activePersona,
  myReports,
  myApplications,
  shiftSignups,
  pantryPledges,
  myModerationReports,
  verificationRequests,
  canPromptInstall,
  isIOS,
  isStandalone,
  onInstallPwa,
  onToggleLanguage,
  onToggleDark,
  onSwitchPersona,
  onSavePrivateProfile,
  onPublishAnimal,
  onSubmitKyc,
  onOpenAdminPanel,
  onOpenChat,
  onSignOut,
  onToast,
}: {
  strings: LocalizedStrings;
  language: AppLanguage;
  isDark: boolean;
  isSuperAdmin: boolean;
  userEmail: string;
  userProfile: UserProfile | null;
  activePersona: UserPersona;
  myReports: StrayReport[];
  myApplications: AdoptionApplication[];
  shiftSignups: ShiftSignup[];
  pantryPledges: PantryPledge[];
  myModerationReports: ContentReport[];
  verificationRequests: VerificationRequest[];
  canPromptInstall: boolean;
  isIOS: boolean;
  isStandalone: boolean;
  onInstallPwa: () => void;
  onToggleLanguage: () => void;
  onToggleDark: () => void;
  onSwitchPersona: (persona: UserPersona) => Promise<void>;
  onSavePrivateProfile: (fields: {
    displayName: string;
    region?: string;
    city: string;
    barangay: string;
    phone: string;
  }) => Promise<void>;
  onPublishAnimal: (input: {
    name: string;
    species: AnimalSpecies;
    ageLabel: string;
    gender: 'MALE' | 'FEMALE' | 'UNKNOWN';
    shelterName: string;
    region?: string;
    barangay: string;
    city: string;
    temperament?: string;
    description: string;
    vaccinated: boolean;
    neutered: boolean;
    photoKey: string;
  }) => Promise<void>;
  onSubmitKyc: (input: {
    organizationName: string;
    docType: VerificationDocType;
    referenceNumber: string;
    requestedRole: UserPersona;
    applicationRefId: string;
    shelterBoxPay?: string;
    lgu?: string;
    barangayId?: string;
    notes?: string;
  }) => Promise<{ refId: string; validityStatus: 'VALID_FORMAT' | 'NEEDS_REVIEW'; validitySummary: string }>;
  onOpenAdminPanel: () => void;
  onOpenChat: (threadKey: string) => void;
  onSignOut: () => void;
  onToast: (msg: string) => void;
}) {
  const [displayName, setDisplayName] = useState(userProfile?.displayName ?? '');
  const [region, setRegion] = useState(userProfile?.region || DirectoryData.phRegions[0]);
  const [city, setCity] = useState(userProfile?.city ?? '');
  const [barangay, setBarangay] = useState(userProfile?.barangay ?? '');
  const [phone, setPhone] = useState(userProfile?.phone ?? '');
  const [savingProfile, setSavingProfile] = useState(false);

  const [publishOpen, setPublishOpen] = useState(false);
  const [kycOpen, setKycOpen] = useState(false);
  const [kycDefaultRole, setKycDefaultRole] = useState<UserPersona>(UserPersona.RESCUER);

  useEffect(() => {
    if (!userProfile) return;
    setDisplayName(userProfile.displayName || '');
    setRegion(userProfile.region || DirectoryData.phRegions[0]);
    setCity(userProfile.city || '');
    setBarangay(userProfile.barangay || '');
    setPhone(userProfile.phone || '');
  }, [userProfile]);

  const approvedRoles = resolveApprovedRoles(userProfile?.approvedRoles);
  const hasPendingKyc = verificationRequests.some((r) => r.status === 'PENDING_REVIEW');

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setSavingProfile(true);
    try {
      await onSavePrivateProfile({ displayName, region, city, barangay, phone });
    } finally {
      setSavingProfile(false);
    }
  };

  return (
    <div className="space-y-4 pb-8">
      {/* Account Header */}
      <div className="flex items-center justify-between gap-3 rounded-3xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4">
        <div className="min-w-0">
          <h2 className="truncate font-display text-lg font-bold">
            {userProfile?.displayName || 'Community Member'}
          </h2>
          <p className="truncate text-xs text-[var(--sagip-muted)]">{userEmail}</p>
          <div className="mt-1.5 flex flex-wrap gap-1.5">
            <StatusBadge label={USER_PERSONA_META[activePersona].label} tone="primary" />
            {isSuperAdmin && <StatusBadge label="Super Admin" tone="secondary" />}
          </div>
        </div>
        <button
          type="button"
          onClick={onSignOut}
          className="inline-flex min-h-10 shrink-0 items-center gap-1.5 rounded-xl border border-[var(--sagip-outline)] px-3 text-xs font-bold"
        >
          <LogOut className="h-3.5 w-3.5" />
          Sign Out
        </button>
      </div>

      {/* PWA Install Banner (especially helpful on iOS Safari) */}
      <PWAInstallCard
        canPromptInstall={canPromptInstall}
        isIOS={isIOS}
        isStandalone={isStandalone}
        onInstall={onInstallPwa}
      />

      {/* Super Admin Entry — STRICTLY sagippaws@gmail.com */}
      {isSuperAdmin && (
        <div className="flex items-center justify-between gap-3 rounded-2xl bg-[#144D3D] p-4 text-white">
          <div className="min-w-0">
            <div className="flex items-center gap-1.5">
              <ShieldCheck className="h-4.5 w-4.5 text-[#8CD6B9]" />
              <p className="font-display text-base font-bold">{strings.adminConsoleTitle}</p>
            </div>
            <p className="mt-0.5 text-xs text-[#CBEADB]">{strings.adminConsoleSubtitle}</p>
          </div>
          <button
            type="button"
            onClick={onOpenAdminPanel}
            className="min-h-10 shrink-0 rounded-xl bg-white px-3.5 text-xs font-bold text-[#144D3D]"
          >
            Open
          </button>
        </div>
      )}

      {/* 4 Stat Tiles */}
      <div className="grid grid-cols-4 gap-2">
        {[
          { label: strings.statReports, value: myReports.length },
          { label: strings.statAdoptions, value: myApplications.length },
          { label: strings.statShifts, value: shiftSignups.length },
          { label: strings.statPledges, value: pantryPledges.length },
        ].map((tile) => (
          <div
            key={tile.label}
            className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] px-2 py-3 text-center"
          >
            <p className="tabular-nums font-display text-xl font-bold text-[var(--sagip-primary)]">
              {tile.value}
            </p>
            <p className="mt-0.5 truncate text-[10px] font-semibold text-[var(--sagip-muted)]">
              {tile.label}
            </p>
          </div>
        ))}
      </div>

      {/* Quick Actions: Language, Dark Mode, Live Chat */}
      <div className="grid grid-cols-3 gap-2">
        <button
          type="button"
          onClick={onToggleLanguage}
          className="inline-flex min-h-11 items-center justify-center gap-1.5 rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] px-2 text-xs font-bold"
        >
          <Globe className="h-4 w-4 text-[var(--sagip-primary)]" />
          {language}
        </button>
        <button
          type="button"
          onClick={onToggleDark}
          className="inline-flex min-h-11 items-center justify-center gap-1.5 rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] px-2 text-xs font-bold"
        >
          {isDark ? (
            <Sun className="h-4 w-4 text-[var(--sagip-tertiary)]" />
          ) : (
            <Moon className="h-4 w-4 text-[var(--sagip-primary)]" />
          )}
          {isDark ? 'Light' : 'Dark'}
        </button>
        <button
          type="button"
          onClick={() => onOpenChat('community-help')}
          className="inline-flex min-h-11 items-center justify-center gap-1.5 rounded-2xl bg-[var(--sagip-primary-container)] px-2 text-xs font-bold text-[var(--sagip-on-primary-container)]"
        >
          <MessageCircle className="h-4 w-4" />
          Chat
        </button>
      </div>

      {/* Workspace Persona Switcher */}
      <div className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4">
        <h3 className="font-display text-base font-bold">{strings.workspacePersonaTitle}</h3>
        <p className="mt-0.5 text-xs text-[var(--sagip-muted)]">
          {strings.workspacePersonaSubtitle}
        </p>

        <div className="mt-3 space-y-2">
          {Object.values(UserPersona).map((persona) => {
            const approved = approvedRoles.has(persona);
            const active = activePersona === persona;
            return (
              <div
                key={persona}
                className={`flex items-center justify-between gap-2 rounded-2xl border p-3 ${
                  active
                    ? 'border-[var(--sagip-primary)] bg-[var(--sagip-primary-container)]/45'
                    : 'border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-low)]'
                }`}
              >
                <div className="min-w-0">
                  <div className="flex items-center gap-1.5">
                    <p className="text-xs font-bold">{USER_PERSONA_META[persona].label}</p>
                    {active && <StatusBadge label={strings.activeBadge} tone="primary" />}
                    {!approved && <StatusBadge label={strings.lockedRoleBadge} tone="tertiary" />}
                  </div>
                  <p className="mt-0.5 text-[11px] text-[var(--sagip-muted)]">
                    {USER_PERSONA_META[persona].subtitle}
                  </p>
                </div>
                {approved ? (
                  !active && (
                    <button
                      type="button"
                      onClick={() => void onSwitchPersona(persona)}
                      className="min-h-9 shrink-0 rounded-xl bg-[var(--sagip-primary)] px-3 text-[11px] font-bold text-[var(--sagip-on-primary)]"
                    >
                      Switch
                    </button>
                  )
                ) : (
                  <button
                    type="button"
                    onClick={() => {
                      setKycDefaultRole(persona);
                      setKycOpen(true);
                    }}
                    className="inline-flex min-h-9 shrink-0 items-center gap-1 rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-2.5 text-[11px] font-bold"
                  >
                    <Lock className="h-3 w-3" />
                    KYC
                  </button>
                )}
              </div>
            );
          })}
        </div>

        <button
          type="button"
          onClick={() => {
            setKycDefaultRole(UserPersona.RESCUER);
            setKycOpen(true);
          }}
          className="mt-3 flex min-h-10 w-full items-center justify-center gap-1.5 rounded-xl bg-[var(--sagip-surface-container)] text-xs font-bold text-[var(--sagip-primary)]"
        >
          <BadgeCheck className="h-4 w-4" />
          {hasPendingKyc ? strings.verificationPendingBadge : strings.requestVerificationButton}
        </button>
      </div>

      {/* Publish Adoptable Pet (Approved Shelter Staff only) */}
      {approvedRoles.has(UserPersona.SHELTER_STAFF) && (
        <button
          type="button"
          onClick={() => setPublishOpen(true)}
          className="flex min-h-12 w-full items-center justify-center gap-2 rounded-2xl bg-[var(--sagip-secondary)] text-sm font-bold text-[var(--sagip-on-secondary)] shadow-sm"
        >
          <Plus className="h-4.5 w-4.5" />
          {strings.publishPetButton}
        </button>
      )}

      {/* Private Contact & Home Barangay */}
      <form
        onSubmit={handleSaveProfile}
        className="space-y-2.5 rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4"
      >
        <h3 className="font-display text-base font-bold">{strings.privateContactTitle}</h3>
        <p className="text-xs text-[var(--sagip-muted)]">{strings.privateContactSubtitle}</p>
        <input
          value={displayName}
          onChange={(e) => setDisplayName(e.target.value)}
          placeholder="Display name"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-bg)] px-3 text-xs"
        />
        <select
          value={region}
          onChange={(e) => setRegion(e.target.value)}
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-bg)] px-3 text-xs"
        >
          {DirectoryData.phRegions.map((r) => (
            <option key={r} value={r}>
              {r}
            </option>
          ))}
        </select>
        <div className="grid grid-cols-2 gap-2">
          <input
            value={barangay}
            onChange={(e) => setBarangay(e.target.value)}
            placeholder="Home Barangay"
            className="min-h-10 rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-bg)] px-3 text-xs"
          />
          <input
            value={city}
            onChange={(e) => setCity(e.target.value)}
            placeholder="City"
            className="min-h-10 rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-bg)] px-3 text-xs"
          />
        </div>
        <input
          value={phone}
          onChange={(e) => setPhone(e.target.value)}
          placeholder="Private contact number"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-bg)] px-3 text-xs"
        />
        <button
          type="submit"
          disabled={savingProfile}
          className="min-h-11 w-full rounded-xl bg-[var(--sagip-primary)] text-xs font-bold text-[var(--sagip-on-primary)]"
        >
          {savingProfile ? 'Saving…' : strings.savePrivateProfile}
        </button>
      </form>

      {/* Submitted Moderation Reports */}
      {myModerationReports.length > 0 && (
        <div className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4">
          <h3 className="font-display text-base font-bold">{strings.moderationReportsTitle}</h3>
          <div className="mt-2.5 space-y-2">
            {myModerationReports.map((rep) => (
              <div
                key={rep.id}
                className="flex items-start justify-between gap-2 rounded-xl bg-[var(--sagip-surface-low)] p-3 text-xs"
              >
                <div className="min-w-0">
                  <p className="font-bold">
                    {MODERATION_REASON_LABEL[safeModerationReason(rep.reason)]}
                  </p>
                  <p className="truncate text-[11px] text-[var(--sagip-muted)]">{rep.details}</p>
                </div>
                <StatusBadge
                  label={rep.status === 'PENDING_REVIEW' ? strings.inReviewBadge : rep.status}
                  tone={rep.status === 'PENDING_REVIEW' ? 'tertiary' : 'primary'}
                />
              </div>
            ))}
          </div>
        </div>
      )}

      <PublishAnimalSheet
        open={publishOpen}
        onClose={() => setPublishOpen(false)}
        onSubmit={onPublishAnimal}
      />

      <KycApplicationDialog
        open={kycOpen}
        defaultRole={kycDefaultRole}
        onClose={() => setKycOpen(false)}
        onSubmit={onSubmitKyc}
        onToast={onToast}
      />
    </div>
  );
}

function PublishAnimalSheet({
  open,
  onClose,
  onSubmit,
}: {
  open: boolean;
  onClose: () => void;
  onSubmit: (input: {
    name: string;
    species: AnimalSpecies;
    ageLabel: string;
    gender: 'MALE' | 'FEMALE' | 'UNKNOWN';
    shelterName: string;
    region?: string;
    barangay: string;
    city: string;
    temperament?: string;
    description: string;
    vaccinated: boolean;
    neutered: boolean;
    photoKey: string;
  }) => Promise<void>;
}) {
  const [name, setName] = useState('');
  const [species, setSpecies] = useState<AnimalSpecies>(AnimalSpecies.ASPIN);
  const [ageLabel, setAgeLabel] = useState('1 yr');
  const [gender, setGender] = useState<'MALE' | 'FEMALE' | 'UNKNOWN'>('MALE');
  const [shelterName, setShelterName] = useState('');
  const [barangay, setBarangay] = useState('');
  const [city, setCity] = useState('');
  const [description, setDescription] = useState('');
  const [vaccinated, setVaccinated] = useState(true);
  const [neutered, setNeutered] = useState(true);
  const [saving, setSaving] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim() || !shelterName.trim() || !barangay.trim() || !city.trim() || !description.trim()) {
      return;
    }
    setSaving(true);
    try {
      await onSubmit({
        name,
        species,
        ageLabel,
        gender,
        shelterName,
        barangay,
        city,
        description,
        vaccinated,
        neutered,
        photoKey: species === AnimalSpecies.PUSPIN ? 'puspin_mingming' : 'aspin_bantay',
      });
      setName('');
      setDescription('');
      onClose();
    } finally {
      setSaving(false);
    }
  };

  return (
    <BottomSheet
      open={open}
      onClose={onClose}
      title="Publish Adoptable Pet"
      subtitle="Visible to all SagipPaws adopters immediately"
    >
      <form onSubmit={handleSubmit} className="space-y-3">
        <input
          required
          value={name}
          onChange={(e) => setName(e.target.value)}
          placeholder="Pet name (e.g. Bantay, Mingming)"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        />
        <div className="grid grid-cols-3 gap-1.5">
          {Object.values(AnimalSpecies).map((sp) => (
            <button
              key={sp}
              type="button"
              onClick={() => setSpecies(sp)}
              className={`min-h-9 rounded-xl border text-xs font-semibold ${
                species === sp
                  ? 'border-[var(--sagip-primary)] bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]'
                  : 'border-[var(--sagip-outline-variant)]'
              }`}
            >
              {sp}
            </button>
          ))}
        </div>
        <div className="grid grid-cols-2 gap-2">
          <input
            value={ageLabel}
            onChange={(e) => setAgeLabel(e.target.value)}
            placeholder="Age (e.g. 8 mos, 2 yrs)"
            className="min-h-10 rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
          />
          <select
            value={gender}
            onChange={(e) => setGender(e.target.value as 'MALE' | 'FEMALE' | 'UNKNOWN')}
            className="min-h-10 rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
          >
            <option value="MALE">Male</option>
            <option value="FEMALE">Female</option>
            <option value="UNKNOWN">Unknown</option>
          </select>
        </div>
        <input
          required
          value={shelterName}
          onChange={(e) => setShelterName(e.target.value)}
          placeholder="Shelter name"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        />
        <div className="grid grid-cols-2 gap-2">
          <input
            required
            value={barangay}
            onChange={(e) => setBarangay(e.target.value)}
            placeholder="Barangay"
            className="min-h-10 rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
          />
          <input
            required
            value={city}
            onChange={(e) => setCity(e.target.value)}
            placeholder="City"
            className="min-h-10 rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
          />
        </div>
        <textarea
          required
          rows={3}
          value={description}
          onChange={(e) => setDescription(e.target.value)}
          placeholder="Story, personality, medical status…"
          className="w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 py-2 text-xs"
        />
        <div className="flex gap-3 text-xs font-semibold">
          <label className="flex items-center gap-2">
            <input
              type="checkbox"
              checked={vaccinated}
              onChange={(e) => setVaccinated(e.target.checked)}
            />
            Vaccinated
          </label>
          <label className="flex items-center gap-2">
            <input
              type="checkbox"
              checked={neutered}
              onChange={(e) => setNeutered(e.target.checked)}
            />
            Kapon / Neutered
          </label>
        </div>
        <button
          type="submit"
          disabled={saving}
          className="min-h-11 w-full rounded-xl bg-[var(--sagip-primary)] text-xs font-bold text-[var(--sagip-on-primary)]"
        >
          {saving ? 'Publishing…' : 'Publish Listing'}
        </button>
      </form>
    </BottomSheet>
  );
}
