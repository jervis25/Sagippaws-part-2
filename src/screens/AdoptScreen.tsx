import React, { useState } from 'react';
import {
  CheckCircle2,
  Heart,
  MapPin,
  MessageCircle,
  PawPrint,
  Plus,
  Search,
  ShieldCheck,
  Stethoscope,
} from 'lucide-react';
import {
  animalPhotoSrc,
  BottomSheet,
  EmptyStateCard,
  HERO_SANCTUARY_SRC,
  StatusBadge,
  VerifiedShelterBadge,
} from '../components/CommonComponents';
import { AddLostFoundDialog, MedicalPassportSheet } from '../components/ChatAndPassportSheets';
import type { LocalizedStrings } from '../data/i18n';
import {
  ANIMAL_SPECIES_LABEL,
  ANIMAL_STATUS_LABEL,
  AnimalSpecies,
  AnimalStatus,
  APPLICATION_STATUS_LABEL,
  ApplicationStatus,
  HOUSEHOLD_TYPE_LABEL,
  HouseholdType,
  MedicalRecordType,
  nextAnimalStatus,
  safeAnimalStatus,
  safeApplicationStatus,
  safeSpecies,
  type AdoptionApplication,
  type AnimalProfile,
  type LostFoundPost,
  type MedicalRecord,
} from '../data/models';

export function AdoptScreen({
  strings,
  currentUserId,
  displayName,
  animals,
  myApplications,
  lostFoundPosts,
  medicalRecords,
  activeRescueCount,
  pantryCount,
  canManageShelter,
  onSubmitApplication,
  onUpdateAnimalStatus,
  onAddMedicalRecord,
  onSubmitLostFound,
  onMarkReunited,
  onOpenChat,
}: {
  strings: LocalizedStrings;
  currentUserId: string;
  displayName: string;
  animals: AnimalProfile[];
  myApplications: AdoptionApplication[];
  lostFoundPosts: LostFoundPost[];
  medicalRecords: MedicalRecord[];
  activeRescueCount: number;
  pantryCount: number;
  canManageShelter: boolean;
  onSubmitApplication: (input: {
    animal: AnimalProfile;
    applicantName: string;
    householdType: HouseholdType;
    experienceNotes: string;
  }) => Promise<void>;
  onUpdateAnimalStatus: (animalId: string, nextStatus: AnimalStatus) => Promise<void>;
  onAddMedicalRecord: (input: {
    animalId: string;
    animalName: string;
    recordType: MedicalRecordType;
    title: string;
    vetClinic: string;
    dateLabel: string;
    costPhp: number;
    notes?: string;
  }) => Promise<void>;
  onSubmitLostFound: (input: {
    postType: 'LOST' | 'FOUND';
    species: AnimalSpecies;
    petName: string;
    region?: string;
    city: string;
    barangay: string;
    description: string;
    contactHint: string;
  }) => Promise<void>;
  onMarkReunited: (postId: string) => Promise<void>;
  onOpenChat: (threadKey: string) => void;
}) {
  const [segment, setSegment] = useState<'ADOPT' | 'LOST_FOUND'>('ADOPT');
  const [speciesFilter, setSpeciesFilter] = useState<'ALL' | AnimalSpecies>('ALL');
  const [selectedAnimal, setSelectedAnimal] = useState<AnimalProfile | null>(null);
  const [passportAnimal, setPassportAnimal] = useState<AnimalProfile | null>(null);
  const [lostFoundDialogOpen, setLostFoundDialogOpen] = useState(false);

  const filteredAnimals = animals.filter((a) =>
    speciesFilter === 'ALL' ? true : a.species === speciesFilter,
  );
  const adoptableCount = animals.filter((a) => a.status === AnimalStatus.AVAILABLE).length;

  return (
    <div className="space-y-4 pb-6">
      {/* Segmented Switch */}
      <div className="grid grid-cols-2 gap-1.5 rounded-2xl bg-[var(--sagip-surface-container)] p-1">
        <button
          type="button"
          onClick={() => setSegment('ADOPT')}
          className={`min-h-10 rounded-xl text-xs font-bold transition ${
            segment === 'ADOPT'
              ? 'bg-[var(--sagip-surface-card)] text-[var(--sagip-primary)] shadow-sm'
              : 'text-[var(--sagip-muted)]'
          }`}
        >
          {strings.tabAdopt}
        </button>
        <button
          type="button"
          onClick={() => setSegment('LOST_FOUND')}
          className={`min-h-10 rounded-xl text-xs font-bold transition ${
            segment === 'LOST_FOUND'
              ? 'bg-[var(--sagip-surface-card)] text-[var(--sagip-primary)] shadow-sm'
              : 'text-[var(--sagip-muted)]'
          }`}
        >
          {strings.lostAndFound}
        </button>
      </div>

      {segment === 'ADOPT' ? (
        <>
          {/* Hero Sanctuary Banner */}
          <div className="relative overflow-hidden rounded-[26px] bg-[#144D3D] text-white shadow-sm">
            <img
              src={HERO_SANCTUARY_SRC}
              alt="Sanctuary rescues"
              className="h-44 w-full object-cover opacity-50"
            />
            <div className="absolute inset-0 bg-gradient-to-t from-[#0D382C] via-[#144D3D]/65 to-transparent p-4 flex flex-col justify-end">
              <p className="text-[11px] font-semibold uppercase tracking-wider text-[#CBEADB]">
                SagipPaws Sanctuary
              </p>
              <h2 className="font-display mt-0.5 text-xl font-bold leading-snug">
                {strings.heroHeadline}
              </h2>
              <div className="mt-3 grid grid-cols-3 gap-2">
                <div className="rounded-xl bg-white/15 px-2.5 py-1.5 backdrop-blur-sm">
                  <p className="tabular-nums text-base font-bold leading-tight">{adoptableCount}</p>
                  <p className="text-[10px] text-[#CBEADB]">{strings.adoptableLabel}</p>
                </div>
                <div className="rounded-xl bg-white/15 px-2.5 py-1.5 backdrop-blur-sm">
                  <p className="tabular-nums text-base font-bold leading-tight">
                    {activeRescueCount}
                  </p>
                  <p className="text-[10px] text-[#CBEADB]">{strings.activeRescuesLabel}</p>
                </div>
                <div className="rounded-xl bg-white/15 px-2.5 py-1.5 backdrop-blur-sm">
                  <p className="tabular-nums text-base font-bold leading-tight">{pantryCount}</p>
                  <p className="text-[10px] text-[#CBEADB]">{strings.pantriesLabel}</p>
                </div>
              </div>
            </div>
          </div>

          {/* Live Adoption Tracker */}
          {myApplications.length > 0 && (
            <div className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-3.5">
              <p className="text-xs font-bold text-[var(--sagip-on-bg)]">Your Adoption Tracker</p>
              <div className="mt-2 space-y-2">
                {myApplications.slice(0, 3).map((app) => (
                  <div
                    key={app.id}
                    className="flex items-center justify-between gap-2 rounded-xl bg-[var(--sagip-surface-low)] px-3 py-2"
                  >
                    <div className="min-w-0">
                      <p className="truncate text-xs font-bold">{app.animalName}</p>
                      <p className="truncate text-[10px] text-[var(--sagip-muted)]">
                        {app.interviewNote || HOUSEHOLD_TYPE_LABEL[app.householdType as HouseholdType] || app.householdType}
                      </p>
                    </div>
                    <StatusBadge
                      label={APPLICATION_STATUS_LABEL[safeApplicationStatus(app.status)]}
                      tone={
                        app.status === ApplicationStatus.APPROVED
                          ? 'primary'
                          : app.status === ApplicationStatus.DECLINED
                            ? 'error'
                            : 'tertiary'
                      }
                    />
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Species Filter Chips */}
          <div className="flex gap-2 overflow-x-auto pb-1 no-scrollbar">
            {[
              { id: 'ALL', label: strings.filterAll },
              { id: AnimalSpecies.ASPIN, label: 'Aspin' },
              { id: AnimalSpecies.PUSPIN, label: 'Puspin' },
              { id: AnimalSpecies.OTHER, label: 'Other' },
            ].map((chip) => {
              const active = speciesFilter === chip.id;
              return (
                <button
                  key={chip.id}
                  type="button"
                  onClick={() => setSpeciesFilter(chip.id as 'ALL' | AnimalSpecies)}
                  className={`min-h-9 shrink-0 rounded-full border px-3.5 text-xs font-semibold transition ${
                    active
                      ? 'border-[var(--sagip-primary)] bg-[var(--sagip-primary)] text-[var(--sagip-on-primary)]'
                      : 'border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] text-[var(--sagip-on-bg)]'
                  }`}
                >
                  {chip.label}
                </button>
              );
            })}
          </div>

          {/* Animal Cards */}
          {filteredAnimals.length === 0 ? (
            <EmptyStateCard
              icon={<PawPrint className="h-6 w-6" />}
              title="No adoptable listings yet"
              subtitle="Verified shelter staff can publish Aspins and Puspins from the Desk tab."
            />
          ) : (
            <div className="grid gap-3 sm:grid-cols-2">
              {filteredAnimals.map((animal) => {
                const status = safeAnimalStatus(animal.status);
                return (
                  <button
                    key={animal.id}
                    type="button"
                    onClick={() => setSelectedAnimal(animal)}
                    className="group overflow-hidden rounded-[22px] border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] text-left shadow-sm transition active:scale-[0.99]"
                  >
                    <div className="relative h-44 w-full overflow-hidden bg-[var(--sagip-surface-container)]">
                      <img
                        src={animalPhotoSrc(animal.photoKey)}
                        alt={animal.name}
                        className="h-full w-full object-cover transition duration-300 group-hover:scale-105"
                      />
                      <div className="absolute left-3 top-3">
                        <StatusBadge
                          label={ANIMAL_STATUS_LABEL[status]}
                          tone={
                            status === AnimalStatus.AVAILABLE
                              ? 'primary'
                              : status === AnimalStatus.RESERVED
                                ? 'tertiary'
                                : 'neutral'
                          }
                        />
                      </div>
                    </div>
                    <div className="p-3.5">
                      <div className="flex items-center justify-between gap-2">
                        <h3 className="font-display text-lg font-bold text-[var(--sagip-on-bg)]">
                          {animal.name}
                        </h3>
                        <span className="text-[11px] font-semibold text-[var(--sagip-muted)]">
                          {ANIMAL_SPECIES_LABEL[safeSpecies(animal.species)]} · {animal.ageLabel}
                        </span>
                      </div>
                      <p className="mt-1 flex items-center gap-1 text-xs text-[var(--sagip-muted)]">
                        <MapPin className="h-3.5 w-3.5 shrink-0" />
                        <span className="truncate">
                          {animal.barangay}, {animal.city}
                        </span>
                      </p>
                      <div className="mt-2.5 flex flex-wrap items-center gap-1.5">
                        {animal.shelterVerified && <VerifiedShelterBadge />}
                        {animal.vaccinated && <StatusBadge label="Vaxxed" tone="primary" />}
                        {animal.neutered && <StatusBadge label="Kapon" tone="secondary" />}
                      </div>
                    </div>
                  </button>
                );
              })}
            </div>
          )}
        </>
      ) : (
        /* Lost & Found Tab */
        <div className="space-y-3">
          <div className="flex items-center justify-between gap-3">
            <div>
              <h2 className="font-display text-lg font-bold">{strings.lostAndFound}</h2>
              <p className="text-xs text-[var(--sagip-muted)]">
                Reunite missing pets with their barangay families
              </p>
            </div>
            <button
              type="button"
              onClick={() => setLostFoundDialogOpen(true)}
              className="inline-flex min-h-10 shrink-0 items-center gap-1.5 rounded-xl bg-[var(--sagip-primary)] px-3.5 text-xs font-semibold text-[var(--sagip-on-primary)]"
            >
              <Plus className="h-4 w-4" />
              Post
            </button>
          </div>

          {lostFoundPosts.length === 0 ? (
            <EmptyStateCard
              icon={<Search className="h-6 w-6" />}
              title="No lost or found posts"
              subtitle="Post a missing Aspin or Puspin so nearby barangay volunteers can help watch out."
            />
          ) : (
            <div className="space-y-2.5">
              {lostFoundPosts.map((post) => (
                <div
                  key={post.id}
                  className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4"
                >
                  <div className="flex items-start justify-between gap-2">
                    <div className="flex items-center gap-1.5">
                      <StatusBadge
                        label={post.postType === 'LOST' ? 'LOST' : 'FOUND'}
                        tone={post.postType === 'LOST' ? 'error' : 'primary'}
                      />
                      <StatusBadge
                        label={ANIMAL_SPECIES_LABEL[safeSpecies(post.species)]}
                        tone="neutral"
                      />
                    </div>
                    <StatusBadge
                      label={post.status === 'REUNITED' ? 'Reunited' : 'Open'}
                      tone={post.status === 'REUNITED' ? 'primary' : 'tertiary'}
                    />
                  </div>
                  <h3 className="mt-2 font-display text-base font-bold">{post.petName}</h3>
                  <p className="text-xs text-[var(--sagip-muted)]">
                    {post.barangay}, {post.city}
                  </p>
                  <p className="mt-1.5 text-xs leading-relaxed text-[var(--sagip-on-bg)]/90">
                    {post.description}
                  </p>
                  <div className="mt-3 flex flex-wrap items-center justify-between gap-2">
                    <span className="text-[11px] font-medium text-[var(--sagip-muted)]">
                      {post.contactHint}
                    </span>
                    <div className="flex gap-2">
                      <button
                        type="button"
                        onClick={() => onOpenChat(`lost-${post.id.slice(0, 6)}`)}
                        className="inline-flex min-h-9 items-center gap-1 rounded-xl bg-[var(--sagip-surface-container)] px-3 text-xs font-semibold"
                      >
                        <MessageCircle className="h-3.5 w-3.5" />
                        Message
                      </button>
                      {post.ownerId === currentUserId && post.status === 'OPEN' && (
                        <button
                          type="button"
                          onClick={() => void onMarkReunited(post.id)}
                          className="inline-flex min-h-9 items-center gap-1 rounded-xl bg-[var(--sagip-primary-container)] px-3 text-xs font-semibold text-[var(--sagip-on-primary-container)]"
                        >
                          <CheckCircle2 className="h-3.5 w-3.5" />
                          Reunited
                        </button>
                      )}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Animal Detail Sheet */}
      <AnimalDetailSheet
        animal={selectedAnimal}
        currentUserId={currentUserId}
        displayName={displayName}
        canManageShelter={canManageShelter}
        onClose={() => setSelectedAnimal(null)}
        onOpenPassport={(animal) => {
          setSelectedAnimal(null);
          setPassportAnimal(animal);
        }}
        onOpenChat={(animal) => {
          setSelectedAnimal(null);
          onOpenChat(`adopt-${animal.name.toLowerCase().replace(/\s+/g, '-')}`);
        }}
        onAdvanceStatus={async (animal) => {
          const next = nextAnimalStatus(safeAnimalStatus(animal.status));
          if (!next) return;
          await onUpdateAnimalStatus(animal.id, next);
          setSelectedAnimal({ ...animal, status: next });
        }}
        onSubmitApplication={onSubmitApplication}
      />

      <MedicalPassportSheet
        open={Boolean(passportAnimal)}
        onClose={() => setPassportAnimal(null)}
        animal={passportAnimal}
        records={medicalRecords}
        onAddRecord={onAddMedicalRecord}
      />

      <AddLostFoundDialog
        open={lostFoundDialogOpen}
        onClose={() => setLostFoundDialogOpen(false)}
        onSubmit={onSubmitLostFound}
      />
    </div>
  );
}

function AnimalDetailSheet({
  animal,
  currentUserId,
  displayName,
  canManageShelter,
  onClose,
  onOpenPassport,
  onOpenChat,
  onAdvanceStatus,
  onSubmitApplication,
}: {
  animal: AnimalProfile | null;
  currentUserId: string;
  displayName: string;
  canManageShelter: boolean;
  onClose: () => void;
  onOpenPassport: (animal: AnimalProfile) => void;
  onOpenChat: (animal: AnimalProfile) => void;
  onAdvanceStatus: (animal: AnimalProfile) => Promise<void>;
  onSubmitApplication: (input: {
    animal: AnimalProfile;
    applicantName: string;
    householdType: HouseholdType;
    experienceNotes: string;
  }) => Promise<void>;
}) {
  const [applicantName, setApplicantName] = useState(displayName);
  const [householdType, setHouseholdType] = useState<HouseholdType>(HouseholdType.HOUSE_WITH_YARD);
  const [experienceNotes, setExperienceNotes] = useState('');
  const [submitting, setSubmitting] = useState(false);

  if (!animal) return null;
  const status = safeAnimalStatus(animal.status);
  const nextStatus = nextAnimalStatus(status);
  const isOwnerShelter = canManageShelter && animal.ownerId === currentUserId;

  const handleApply = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!experienceNotes.trim()) return;
    setSubmitting(true);
    try {
      await onSubmitApplication({
        animal,
        applicantName: applicantName.trim() || displayName,
        householdType,
        experienceNotes,
      });
      setExperienceNotes('');
      onClose();
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <BottomSheet
      open={Boolean(animal)}
      onClose={onClose}
      title={animal.name}
      subtitle={`${ANIMAL_SPECIES_LABEL[safeSpecies(animal.species)]} · ${animal.ageLabel} · ${animal.gender}`}
    >
      <div className="space-y-4">
        <div className="overflow-hidden rounded-2xl">
          <img
            src={animalPhotoSrc(animal.photoKey)}
            alt={animal.name}
            className="h-52 w-full object-cover"
          />
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <StatusBadge label={ANIMAL_STATUS_LABEL[status]} tone="primary" />
          {animal.vaccinated && <StatusBadge label="Vaccinated" tone="primary" />}
          {animal.neutered && <StatusBadge label="Kapon / Neutered" tone="secondary" />}
          {animal.shelterVerified && <VerifiedShelterBadge label="Verified Shelter" />}
        </div>

        <p className="text-sm leading-relaxed text-[var(--sagip-on-bg)]">{animal.description}</p>

        <div className="rounded-2xl bg-[var(--sagip-surface-low)] p-3 text-xs">
          <p className="font-bold text-[var(--sagip-on-bg)]">{animal.shelterName}</p>
          <p className="text-[var(--sagip-muted)]">
            {animal.barangay}, {animal.city}
          </p>
          {animal.temperament && (
            <p className="mt-1 text-[var(--sagip-on-bg)]/80">Temperament: {animal.temperament}</p>
          )}
        </div>

        <div className="grid grid-cols-2 gap-2">
          <button
            type="button"
            onClick={() => onOpenPassport(animal)}
            className="inline-flex min-h-11 items-center justify-center gap-1.5 rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] text-xs font-semibold"
          >
            <Stethoscope className="h-4 w-4 text-[var(--sagip-primary)]" />
            Medical Card
          </button>
          <button
            type="button"
            onClick={() => onOpenChat(animal)}
            className="inline-flex min-h-11 items-center justify-center gap-1.5 rounded-xl bg-[var(--sagip-primary-container)] text-xs font-semibold text-[var(--sagip-on-primary-container)]"
          >
            <MessageCircle className="h-4 w-4" />
            Chat Shelter
          </button>
        </div>

        {isOwnerShelter && nextStatus && (
          <button
            type="button"
            onClick={() => void onAdvanceStatus(animal)}
            className="inline-flex min-h-11 w-full items-center justify-center gap-1.5 rounded-xl bg-[var(--sagip-secondary)] text-xs font-bold text-[var(--sagip-on-secondary)]"
          >
            <ShieldCheck className="h-4 w-4" />
            Advance Status to {ANIMAL_STATUS_LABEL[nextStatus]}
          </button>
        )}

        {status === AnimalStatus.AVAILABLE && (
          <form
            onSubmit={handleApply}
            className="space-y-2.5 rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-3.5"
          >
            <p className="text-xs font-bold text-[var(--sagip-on-bg)]">
              Apply to Adopt {animal.name}
            </p>
            <input
              required
              value={applicantName}
              onChange={(e) => setApplicantName(e.target.value)}
              placeholder="Your full name"
              className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-bg)] px-3 text-xs"
            />
            <div className="grid grid-cols-2 gap-1.5">
              {Object.values(HouseholdType).map((type) => (
                <button
                  key={type}
                  type="button"
                  onClick={() => setHouseholdType(type)}
                  className={`rounded-xl border px-2 py-2 text-[11px] font-semibold ${
                    householdType === type
                      ? 'border-[var(--sagip-primary)] bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]'
                      : 'border-[var(--sagip-outline-variant)]'
                  }`}
                >
                  {HOUSEHOLD_TYPE_LABEL[type]}
                </button>
              ))}
            </div>
            <textarea
              required
              rows={3}
              value={experienceNotes}
              onChange={(e) => setExperienceNotes(e.target.value)}
              placeholder="Tell the shelter about your home, fence, and pet care experience…"
              className="w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-bg)] px-3 py-2 text-xs"
            />
            <button
              type="submit"
              disabled={submitting}
              className="inline-flex min-h-11 w-full items-center justify-center gap-1.5 rounded-xl bg-[var(--sagip-primary)] text-xs font-bold text-[var(--sagip-on-primary)]"
            >
              <Heart className="h-4 w-4" />
              {submitting ? 'Submitting…' : 'Submit Adoption Application'}
            </button>
          </form>
        )}
      </div>
    </BottomSheet>
  );
}
