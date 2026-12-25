import React, { useState } from 'react';
import {
  Camera,
  CheckCircle2,
  Flag,
  LocateFixed,
  MapPin,
  Plus,
  Share2,
  ShieldCheck,
  Siren,
} from 'lucide-react';
import {
  BottomSheet,
  EmptyStateCard,
  ModerationReportDialog,
  StatusBadge,
} from '../components/CommonComponents';
import { VetRescueMapCard } from '../components/VetRescueMapCard';
import { DirectoryData } from '../data/directoryData';
import type { LocalizedStrings } from '../data/i18n';
import {
  ANIMAL_SPECIES_LABEL,
  AnimalSpecies,
  blurCoordinate,
  ModerationReason,
  nextRescueStatus,
  REPORT_CATEGORY_LABEL,
  ReportCategory,
  RESCUE_STATUS_META,
  RESCUE_STATUS_ORDER,
  RESCUE_URGENCY_LABEL,
  RescueStatus,
  RescueUrgency,
  safeRescueStatus,
  safeSpecies,
  safeUrgency,
  type StrayReport,
} from '../data/models';

export function RescueScreen({
  strings,
  currentUserId,
  canDispatch,
  strayReports,
  onSubmitStrayReport,
  onClaimRescue,
  onAdvanceStatus,
  onFlagReport,
  onToast,
}: {
  strings: LocalizedStrings;
  currentUserId: string;
  canDispatch: boolean;
  strayReports: StrayReport[];
  onSubmitStrayReport: (input: {
    animalType: AnimalSpecies;
    urgency: RescueUrgency;
    reportCategory: ReportCategory;
    region?: string;
    barangay: string;
    city: string;
    landmark: string;
    conditionNotes: string;
    approxLat: number;
    approxLng: number;
    localPhotoLabel?: string;
  }) => Promise<void>;
  onClaimRescue: (reportId: string) => Promise<void>;
  onAdvanceStatus: (reportId: string, nextStatus: RescueStatus) => Promise<void>;
  onFlagReport: (reportId: string, reason: ModerationReason, details: string) => Promise<void>;
  onToast: (msg: string) => void;
}) {
  const [viewMode, setViewMode] = useState<'LIST' | 'MAP'>('LIST');
  const [urgencyFilter, setUrgencyFilter] = useState<'ALL' | RescueUrgency>('ALL');
  const [reportSheetOpen, setReportSheetOpen] = useState(false);
  const [flagTarget, setFlagTarget] = useState<StrayReport | null>(null);

  const filtered = strayReports.filter((r) =>
    urgencyFilter === 'ALL' ? true : r.urgency === urgencyFilter,
  );

  const handleShare = async (report: StrayReport) => {
    const text = `SagipPaws Stray Alert (${RESCUE_URGENCY_LABEL[safeUrgency(report.urgency)]}): ${ANIMAL_SPECIES_LABEL[safeSpecies(report.animalType)]} near ${report.landmark}, ${report.barangay}, ${report.city}. ${report.conditionNotes}`;
    try {
      if (navigator.share) {
        await navigator.share({ title: 'SagipPaws Rescue Alert', text });
      } else {
        await navigator.clipboard.writeText(text);
        onToast('Alert copied to clipboard.');
      }
    } catch {
      // User dismissed share sheet
    }
  };

  return (
    <div className="space-y-4 pb-20">
      {/* RA 10173 Privacy Banner */}
      <div className="flex items-start gap-2.5 rounded-2xl border border-[var(--sagip-primary)]/20 bg-[var(--sagip-primary-container)]/55 p-3 text-xs text-[var(--sagip-on-primary-container)]">
        <ShieldCheck className="mt-0.5 h-4 w-4 shrink-0" />
        <p className="leading-relaxed">{strings.privacyNotice}</p>
      </div>

      {/* Header + View Switch */}
      <div className="flex items-center justify-between gap-2">
        <div className="min-w-0">
          <h2 className="font-display text-xl font-bold leading-tight">
            {strings.liveRescueDispatch}
          </h2>
          <p className="text-xs text-[var(--sagip-muted)]">{strings.liveRescueSubtitle}</p>
        </div>
        <button
          type="button"
          onClick={() => setReportSheetOpen(true)}
          className="inline-flex min-h-10 shrink-0 items-center gap-1.5 rounded-xl bg-[var(--sagip-secondary)] px-3.5 text-xs font-bold text-[var(--sagip-on-secondary)] shadow-sm"
        >
          <Plus className="h-4 w-4" />
          {strings.reportStray}
        </button>
      </div>

      <div className="grid grid-cols-2 gap-1.5 rounded-2xl bg-[var(--sagip-surface-container)] p-1">
        <button
          type="button"
          onClick={() => setViewMode('LIST')}
          className={`min-h-10 rounded-xl text-xs font-bold transition ${
            viewMode === 'LIST'
              ? 'bg-[var(--sagip-surface-card)] text-[var(--sagip-primary)] shadow-sm'
              : 'text-[var(--sagip-muted)]'
          }`}
        >
          {strings.dispatchList}
        </button>
        <button
          type="button"
          onClick={() => setViewMode('MAP')}
          className={`min-h-10 rounded-xl text-xs font-bold transition ${
            viewMode === 'MAP'
              ? 'bg-[var(--sagip-surface-card)] text-[var(--sagip-primary)] shadow-sm'
              : 'text-[var(--sagip-muted)]'
          }`}
        >
          {strings.rescueMap}
        </button>
      </div>

      {viewMode === 'MAP' ? (
        <VetRescueMapCard
          strayReports={strayReports}
          onSelectReport={(report) => {
            onToast(`${report.barangay}: ${report.landmark}`);
            setViewMode('LIST');
          }}
        />
      ) : (
        <>
          <div className="flex gap-2 overflow-x-auto pb-1 no-scrollbar">
            {[
              { id: 'ALL', label: strings.filterAll },
              { id: RescueUrgency.CRITICAL, label: strings.filterCritical },
              { id: RescueUrgency.URGENT, label: strings.filterUrgent },
              { id: RescueUrgency.MODERATE, label: strings.filterModerate },
            ].map((chip) => (
              <button
                key={chip.id}
                type="button"
                onClick={() => setUrgencyFilter(chip.id as 'ALL' | RescueUrgency)}
                className={`min-h-9 shrink-0 rounded-full border px-3.5 text-xs font-semibold ${
                  urgencyFilter === chip.id
                    ? 'border-[var(--sagip-secondary)] bg-[var(--sagip-secondary)] text-[var(--sagip-on-secondary)]'
                    : 'border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)]'
                }`}
              >
                {chip.label}
              </button>
            ))}
          </div>

          {filtered.length === 0 ? (
            <EmptyStateCard
              icon={<Siren className="h-6 w-6" />}
              title={strings.noActiveStraysTitle}
              subtitle={strings.noActiveStraysSubtitle}
            />
          ) : (
            <div className="space-y-3">
              {filtered.map((report) => {
                const status = safeRescueStatus(report.status);
                const urgency = safeUrgency(report.urgency);
                const stepIndex = RESCUE_STATUS_META[status].stepIndex;
                const nextStatus = nextRescueStatus(status);
                const canClaim =
                  canDispatch && status === RescueStatus.REPORTED && !report.rescuerId;
                const canAdvance =
                  nextStatus !== null &&
                  status !== RescueStatus.AT_SHELTER &&
                  ((canDispatch && report.rescuerId === currentUserId) ||
                    report.reporterId === currentUserId);

                return (
                  <div
                    key={report.id}
                    className="rounded-[22px] border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4 shadow-sm"
                  >
                    <div className="flex items-start justify-between gap-2">
                      <div className="flex flex-wrap items-center gap-1.5">
                        <StatusBadge
                          label={RESCUE_URGENCY_LABEL[urgency]}
                          tone={
                            urgency === RescueUrgency.CRITICAL
                              ? 'error'
                              : urgency === RescueUrgency.URGENT
                                ? 'secondary'
                                : 'tertiary'
                          }
                        />
                        <StatusBadge
                          label={ANIMAL_SPECIES_LABEL[safeSpecies(report.animalType)]}
                          tone="neutral"
                        />
                        {report.reportCategory && (
                          <StatusBadge
                            label={
                              REPORT_CATEGORY_LABEL[report.reportCategory as ReportCategory] ??
                              report.reportCategory
                            }
                            tone="primary"
                          />
                        )}
                      </div>
                      <button
                        type="button"
                        onClick={() => setFlagTarget(report)}
                        aria-label="Flag report"
                        className="flex h-8 w-8 items-center justify-center rounded-full text-[var(--sagip-muted)] hover:bg-[var(--sagip-error-container)] hover:text-[var(--sagip-error)]"
                      >
                        <Flag className="h-4 w-4" />
                      </button>
                    </div>

                    <div className="mt-2.5 flex items-start gap-2">
                      <MapPin className="mt-0.5 h-4 w-4 shrink-0 text-[var(--sagip-secondary)]" />
                      <div>
                        <p className="text-sm font-bold text-[var(--sagip-on-bg)]">
                          {report.barangay}, {report.city}
                        </p>
                        <p className="text-xs text-[var(--sagip-muted)]">{report.landmark}</p>
                        <p className="tabular-nums mt-0.5 text-[10px] text-[var(--sagip-muted)]">
                          Grid: {report.approxLat.toFixed(2)}, {report.approxLng.toFixed(2)} (~1 km
                          blurred)
                        </p>
                      </div>
                    </div>

                    <p className="mt-2 text-xs leading-relaxed text-[var(--sagip-on-bg)]/90">
                      {report.conditionNotes}
                    </p>

                    {/* 5-step Rescue Stepper */}
                    <div className="mt-3 rounded-xl bg-[var(--sagip-surface-low)] p-2.5">
                      <div className="flex items-center justify-between gap-1">
                        {RESCUE_STATUS_ORDER.map((st, idx) => (
                          <div key={st} className="flex flex-1 flex-col items-center gap-1">
                            <span
                              className={`h-2 w-full rounded-full ${
                                idx <= stepIndex
                                  ? 'bg-[var(--sagip-primary)]'
                                  : 'bg-[var(--sagip-outline-variant)]'
                              }`}
                            />
                            <span
                              className={`text-[9px] font-semibold ${
                                idx === stepIndex
                                  ? 'text-[var(--sagip-primary)]'
                                  : 'text-[var(--sagip-muted)]'
                              }`}
                            >
                              {RESCUE_STATUS_META[st].label.split(' ')[0]}
                            </span>
                          </div>
                        ))}
                      </div>
                    </div>

                    <div className="mt-3 flex flex-wrap items-center gap-2">
                      {canClaim && (
                        <button
                          type="button"
                          onClick={() => void onClaimRescue(report.id)}
                          className="min-h-10 flex-1 rounded-xl bg-[var(--sagip-primary)] px-3 text-xs font-bold text-[var(--sagip-on-primary)]"
                        >
                          {strings.acceptRescueDispatch}
                        </button>
                      )}
                      {canAdvance && nextStatus && (
                        <button
                          type="button"
                          onClick={() => void onAdvanceStatus(report.id, nextStatus)}
                          className="min-h-10 flex-1 rounded-xl bg-[var(--sagip-secondary)] px-3 text-xs font-bold text-[var(--sagip-on-secondary)]"
                        >
                          Mark {RESCUE_STATUS_META[nextStatus].label}
                        </button>
                      )}
                      {status === RescueStatus.AT_SHELTER && (
                        <span className="inline-flex min-h-10 flex-1 items-center justify-center gap-1.5 rounded-xl bg-[var(--sagip-primary-container)] px-3 text-xs font-bold text-[var(--sagip-on-primary-container)]">
                          <CheckCircle2 className="h-4 w-4" />
                          {strings.safeAtShelter}
                        </span>
                      )}
                      <button
                        type="button"
                        onClick={() => void handleShare(report)}
                        className="inline-flex min-h-10 items-center gap-1.5 rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs font-semibold"
                      >
                        <Share2 className="h-3.5 w-3.5" />
                        {strings.shareAlert}
                      </button>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </>
      )}

      <ReportStraySheet
        open={reportSheetOpen}
        strings={strings}
        onClose={() => setReportSheetOpen(false)}
        onSubmit={onSubmitStrayReport}
        onToast={onToast}
      />

      <ModerationReportDialog
        open={Boolean(flagTarget)}
        targetLabel={flagTarget ? `${flagTarget.barangay}, ${flagTarget.city}` : ''}
        onClose={() => setFlagTarget(null)}
        onSubmit={async (reason, details) => {
          if (!flagTarget) return;
          await onFlagReport(flagTarget.id, reason, details);
        }}
      />
    </div>
  );
}

function ReportStraySheet({
  open,
  strings,
  onClose,
  onSubmit,
  onToast,
}: {
  open: boolean;
  strings: LocalizedStrings;
  onClose: () => void;
  onSubmit: (input: {
    animalType: AnimalSpecies;
    urgency: RescueUrgency;
    reportCategory: ReportCategory;
    region?: string;
    barangay: string;
    city: string;
    landmark: string;
    conditionNotes: string;
    approxLat: number;
    approxLng: number;
    localPhotoLabel?: string;
  }) => Promise<void>;
  onToast: (msg: string) => void;
}) {
  const [animalType, setAnimalType] = useState<AnimalSpecies>(AnimalSpecies.ASPIN);
  const [urgency, setUrgency] = useState<RescueUrgency>(RescueUrgency.URGENT);
  const [category, setCategory] = useState<ReportCategory>(ReportCategory.STRAY);
  const [region, setRegion] = useState(DirectoryData.phRegions[0]);
  const [barangay, setBarangay] = useState('');
  const [city, setCity] = useState('');
  const [landmark, setLandmark] = useState('');
  const [notes, setNotes] = useState('');
  const [lat, setLat] = useState(14.58);
  const [lng, setLng] = useState(121.05);
  const [locating, setLocating] = useState(false);
  const [photoPreview, setPhotoPreview] = useState<string | null>(null);
  const [photoLabel, setPhotoLabel] = useState<string | undefined>(undefined);
  const [submitting, setSubmitting] = useState(false);

  const pinLocation = () => {
    if (!navigator.geolocation) {
      onToast('Geolocation not available — enter barangay & landmark.');
      return;
    }
    setLocating(true);
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setLat(blurCoordinate(pos.coords.latitude));
        setLng(blurCoordinate(pos.coords.longitude));
        setLocating(false);
        onToast('Location pinned and privacy-blurred (~1 km grid).');
      },
      () => {
        setLocating(false);
        onToast('Could not access GPS — using default Metro Manila grid.');
      },
      { enableHighAccuracy: false, timeout: 8000 },
    );
  };

  const handlePhoto = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setPhotoLabel(`local:${file.name.slice(0, 120)}`);
    const reader = new FileReader();
    reader.onload = () => setPhotoPreview(typeof reader.result === 'string' ? reader.result : null);
    reader.readAsDataURL(file);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!barangay.trim() || !city.trim() || !landmark.trim() || !notes.trim()) return;
    setSubmitting(true);
    try {
      await onSubmit({
        animalType,
        urgency,
        reportCategory: category,
        region,
        barangay,
        city,
        landmark,
        conditionNotes: notes,
        approxLat: lat,
        approxLng: lng,
        localPhotoLabel: photoLabel,
      });
      setBarangay('');
      setCity('');
      setLandmark('');
      setNotes('');
      setPhotoPreview(null);
      setPhotoLabel(undefined);
      onClose();
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <BottomSheet
      open={open}
      onClose={onClose}
      title={strings.reportStrayTitle}
      subtitle="Coordinates are automatically blurred under RA 10173"
    >
      <form onSubmit={handleSubmit} className="space-y-3">
        <div className="flex gap-1.5">
          {Object.values(AnimalSpecies).map((sp) => (
            <button
              key={sp}
              type="button"
              onClick={() => setAnimalType(sp)}
              className={`min-h-9 flex-1 rounded-xl border text-xs font-semibold ${
                animalType === sp
                  ? 'border-[var(--sagip-primary)] bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]'
                  : 'border-[var(--sagip-outline-variant)]'
              }`}
            >
              {ANIMAL_SPECIES_LABEL[sp]}
            </button>
          ))}
        </div>

        <div className="flex gap-1.5">
          {Object.values(RescueUrgency).map((u) => (
            <button
              key={u}
              type="button"
              onClick={() => setUrgency(u)}
              className={`min-h-9 flex-1 rounded-xl border text-xs font-semibold ${
                urgency === u
                  ? 'border-[var(--sagip-secondary)] bg-[var(--sagip-secondary-container)] text-[var(--sagip-on-secondary-container)]'
                  : 'border-[var(--sagip-outline-variant)]'
              }`}
            >
              {RESCUE_URGENCY_LABEL[u]}
            </button>
          ))}
        </div>

        <select
          value={category}
          onChange={(e) => setCategory(e.target.value as ReportCategory)}
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        >
          {Object.values(ReportCategory).map((c) => (
            <option key={c} value={c}>
              {REPORT_CATEGORY_LABEL[c]}
            </option>
          ))}
        </select>

        <select
          value={region}
          onChange={(e) => setRegion(e.target.value)}
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        >
          {DirectoryData.phRegions.map((r) => (
            <option key={r} value={r}>
              {r}
            </option>
          ))}
        </select>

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

        <input
          required
          value={landmark}
          onChange={(e) => setLandmark(e.target.value)}
          placeholder="Nearest landmark (no private house #)"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        />

        <textarea
          required
          rows={3}
          value={notes}
          onChange={(e) => setNotes(e.target.value)}
          placeholder="Condition, injuries, demeanor, time sighted…"
          className="w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 py-2 text-xs"
        />

        <button
          type="button"
          onClick={pinLocation}
          className="flex min-h-10 w-full items-center justify-center gap-2 rounded-xl border border-[var(--sagip-primary)]/40 bg-[var(--sagip-primary-container)]/50 text-xs font-semibold text-[var(--sagip-on-primary-container)]"
        >
          <LocateFixed className="h-4 w-4" />
          {locating
            ? strings.locatingGps
            : `${strings.pinLocationButton} (${lat.toFixed(2)}, ${lng.toFixed(2)})`}
        </button>

        <label className="flex min-h-11 cursor-pointer items-center justify-center gap-2 rounded-xl border border-dashed border-[var(--sagip-outline)] bg-[var(--sagip-surface-low)] px-3 py-2 text-xs font-semibold text-[var(--sagip-muted)]">
          <Camera className="h-4 w-4" />
          <span>{photoLabel ? 'Change Photo Preview' : 'Attach Field Photo (Local Preview)'}</span>
          <input type="file" accept="image/*" onChange={handlePhoto} className="hidden" />
        </label>
        {photoPreview && (
          <img
            src={photoPreview}
            alt="Field preview"
            className="h-32 w-full rounded-xl object-cover"
          />
        )}

        <button
          type="submit"
          disabled={submitting}
          className="min-h-12 w-full rounded-xl bg-[var(--sagip-secondary)] text-sm font-bold text-[var(--sagip-on-secondary)]"
        >
          {submitting ? 'Sending Alert…' : 'Broadcast Stray Alert'}
        </button>
      </form>
    </BottomSheet>
  );
}
