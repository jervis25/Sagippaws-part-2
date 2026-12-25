import React, { useMemo, useState } from 'react';
import {
  BadgeCheck,
  CheckCircle2,
  Copy,
  FileWarning,
  ShieldCheck,
  Stethoscope,
} from 'lucide-react';
import { ModalDialog, StatusBadge } from '../components/CommonComponents';
import type { LocalizedStrings } from '../data/i18n';
import {
  AnimalStatus,
  evaluateKycDocumentValidity,
  generateApplicationRefId,
  MEDICAL_RECORD_TYPE_LABEL,
  OFFICIAL_ADMIN_EMAIL,
  safeMedicalRecordType,
  safeVerificationDocType,
  USER_PERSONA_META,
  UserPersona,
  VERIFICATION_DOC_TYPE_LABEL,
  VerificationDocType,
  type AnimalProfile,
  type DonationRecord,
  type MedicalRecord,
  type StrayReport,
  type VerificationRequest,
} from '../data/models';

export function AnalyticsKycScreen({
  strings,
  animals,
  strayReports,
  donations,
  medicalRecords,
  verificationRequests,
  onSubmitKyc,
  onToast,
}: {
  strings: LocalizedStrings;
  animals: AnimalProfile[];
  strayReports: StrayReport[];
  donations: DonationRecord[];
  medicalRecords: MedicalRecord[];
  verificationRequests: VerificationRequest[];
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
  onToast: (msg: string) => void;
}) {
  const [kycOpen, setKycOpen] = useState(false);

  const totalDonations = donations.reduce((s, d) => s + (d.amountPhp || 0), 0);
  const totalMedicalCost = medicalRecords.reduce((s, m) => s + (m.costPhp || 0), 0);
  const activeRescues = strayReports.filter((r) => r.status !== 'AT_SHELTER').length;

  const statusBuckets = [
    { label: 'Available', count: animals.filter((a) => a.status === AnimalStatus.AVAILABLE).length },
    { label: 'Reserved', count: animals.filter((a) => a.status === AnimalStatus.RESERVED).length },
    {
      label: 'In Treatment',
      count: animals.filter((a) => a.status === AnimalStatus.IN_TREATMENT).length,
    },
    { label: 'Adopted', count: animals.filter((a) => a.status === AnimalStatus.ADOPTED).length },
  ];
  const maxBucket = Math.max(1, ...statusBuckets.map((b) => b.count));

  return (
    <div className="space-y-4 pb-6">
      <div>
        <h2 className="font-display text-xl font-bold">{strings.tabAnalytics}</h2>
        <p className="text-xs text-[var(--sagip-muted)]">
          Live shelter KPIs, medical logs & KYC accreditation
        </p>
      </div>

      {/* 4 KPI Cards */}
      <div className="grid grid-cols-2 gap-2.5">
        <div className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-3.5">
          <p className="text-[11px] font-semibold text-[var(--sagip-muted)]">Listings</p>
          <p className="tabular-nums font-display mt-1 text-2xl font-bold text-[var(--sagip-primary)]">
            {animals.length}
          </p>
        </div>
        <div className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-3.5">
          <p className="text-[11px] font-semibold text-[var(--sagip-muted)]">Active Alerts</p>
          <p className="tabular-nums font-display mt-1 text-2xl font-bold text-[var(--sagip-secondary)]">
            {activeRescues}
          </p>
        </div>
        <div className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-3.5">
          <p className="text-[11px] font-semibold text-[var(--sagip-muted)]">Pledged Donations</p>
          <p className="tabular-nums font-display mt-1 text-2xl font-bold text-[var(--sagip-primary)]">
            ₱{totalDonations.toLocaleString()}
          </p>
        </div>
        <div className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-3.5">
          <p className="text-[11px] font-semibold text-[var(--sagip-muted)]">Medical Spend</p>
          <p className="tabular-nums font-display mt-1 text-2xl font-bold text-[var(--sagip-tertiary)]">
            ₱{totalMedicalCost.toLocaleString()}
          </p>
        </div>
      </div>

      {/* Animal Intake Breakdown */}
      <div className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4">
        <h3 className="font-display text-base font-bold">Animal Intake Breakdown</h3>
        <div className="mt-3 space-y-2.5">
          {statusBuckets.map((bucket) => (
            <div key={bucket.label}>
              <div className="flex justify-between text-xs font-semibold">
                <span>{bucket.label}</span>
                <span className="tabular-nums">{bucket.count}</span>
              </div>
              <div className="mt-1 h-2 w-full overflow-hidden rounded-full bg-[var(--sagip-surface-container)]">
                <div
                  style={{ width: `${Math.round((bucket.count / maxBucket) * 100)}%` }}
                  className="h-full rounded-full bg-[var(--sagip-primary)]"
                />
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* KYC Verified Badge Section */}
      <div className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4">
        <div className="flex items-start justify-between gap-2">
          <div>
            <div className="flex items-center gap-1.5">
              <BadgeCheck className="h-4.5 w-4.5 text-[var(--sagip-primary)]" />
              <h3 className="font-display text-base font-bold">{strings.kycTitle}</h3>
            </div>
            <p className="mt-0.5 text-xs text-[var(--sagip-muted)]">
              Auto-validated & reviewed by Super Admin ({OFFICIAL_ADMIN_EMAIL})
            </p>
          </div>
          <button
            type="button"
            onClick={() => setKycOpen(true)}
            className="min-h-9 shrink-0 rounded-xl bg-[var(--sagip-primary)] px-3 text-xs font-bold text-[var(--sagip-on-primary)]"
          >
            Apply
          </button>
        </div>

        {verificationRequests.length > 0 && (
          <div className="mt-3 space-y-2">
            {verificationRequests.map((req) => (
              <div
                key={req.id}
                className="rounded-xl bg-[var(--sagip-surface-low)] p-3 text-xs"
              >
                <div className="flex flex-wrap items-center justify-between gap-1.5">
                  <span className="font-bold">{req.organizationName}</span>
                  <StatusBadge
                    label={req.status.replace('_', ' ')}
                    tone={
                      req.status === 'APPROVED'
                        ? 'primary'
                        : req.status === 'REJECTED'
                          ? 'error'
                          : 'tertiary'
                    }
                  />
                </div>
                {req.applicationRefId && (
                  <p className="tabular-nums mt-1 font-mono text-[11px] font-semibold text-[var(--sagip-primary)]">
                    Ref ID: {req.applicationRefId}
                  </p>
                )}
                <p className="mt-0.5 text-[11px] text-[var(--sagip-muted)]">
                  {VERIFICATION_DOC_TYPE_LABEL[safeVerificationDocType(req.docType)]} ·{' '}
                  {req.referenceNumber}
                </p>
                {req.validitySummary && (
                  <p className="mt-1 text-[11px] text-[var(--sagip-on-bg)]/80">
                    {req.validitySummary}
                  </p>
                )}
                {req.reviewNote && (
                  <p className="mt-1 text-[11px] font-semibold text-[var(--sagip-primary)]">
                    Admin note: {req.reviewNote}
                  </p>
                )}
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Recent Medical Expense Log */}
      <div className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4">
        <div className="flex items-center gap-2">
          <Stethoscope className="h-4 w-4 text-[var(--sagip-primary)]" />
          <h3 className="font-display text-base font-bold">Recent Medical Expense Log</h3>
        </div>
        {medicalRecords.length === 0 ? (
          <p className="mt-2 text-xs text-[var(--sagip-muted)]">No vet records logged yet.</p>
        ) : (
          <div className="mt-2.5 space-y-2">
            {medicalRecords.slice(0, 6).map((rec) => (
              <div
                key={rec.id}
                className="flex items-center justify-between gap-2 rounded-xl bg-[var(--sagip-surface-low)] px-3 py-2 text-xs"
              >
                <div className="min-w-0">
                  <p className="truncate font-bold">
                    {rec.animalName}: {rec.title}
                  </p>
                  <p className="truncate text-[10px] text-[var(--sagip-muted)]">
                    {MEDICAL_RECORD_TYPE_LABEL[safeMedicalRecordType(rec.recordType)]} ·{' '}
                    {rec.vetClinic}
                  </p>
                </div>
                <span className="tabular-nums shrink-0 font-bold text-[var(--sagip-primary)]">
                  {rec.costPhp > 0 ? `₱${rec.costPhp.toLocaleString()}` : 'Free'}
                </span>
              </div>
            ))}
          </div>
        )}
      </div>

      <KycApplicationDialog
        open={kycOpen}
        onClose={() => setKycOpen(false)}
        onSubmit={onSubmitKyc}
        onToast={onToast}
      />
    </div>
  );
}

export function KycApplicationDialog({
  open,
  defaultRole = UserPersona.RESCUER,
  onClose,
  onSubmit,
  onToast,
}: {
  open: boolean;
  defaultRole?: UserPersona;
  onClose: () => void;
  onSubmit: (input: {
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
  onToast: (msg: string) => void;
}) {
  const [requestedRole, setRequestedRole] = useState<UserPersona>(
    defaultRole === UserPersona.SHELTER_STAFF ? UserPersona.SHELTER_STAFF : UserPersona.RESCUER,
  );
  const [docType, setDocType] = useState<VerificationDocType>(VerificationDocType.VOLUNTEER_ID);
  const [organizationName, setOrganizationName] = useState('');
  const [referenceNumber, setReferenceNumber] = useState('');
  const [lgu, setLgu] = useState('');
  const [barangayId, setBarangayId] = useState('');
  const [shelterBoxPay, setShelterBoxPay] = useState('');
  const [notes, setNotes] = useState('');
  const [saving, setSaving] = useState(false);

  const [refSeeds, setRefSeeds] = useState<Record<string, string>>(() => ({
    [UserPersona.RESCUER]: generateApplicationRefId(UserPersona.RESCUER),
    [UserPersona.SHELTER_STAFF]: generateApplicationRefId(UserPersona.SHELTER_STAFF),
  }));

  const applicationRefId = refSeeds[requestedRole] ?? generateApplicationRefId(requestedRole);

  const liveValidity = useMemo(
    () =>
      evaluateKycDocumentValidity({
        organizationName,
        docType,
        referenceNumber,
        applicationRefId,
        requestedRole,
        shelterBoxPay,
        lgu,
        barangayId,
        notes,
      }),
    [organizationName, docType, referenceNumber, applicationRefId, requestedRole, shelterBoxPay, lgu, barangayId, notes],
  );

  const copyRefId = async () => {
    try {
      await navigator.clipboard.writeText(applicationRefId);
      onToast(`Copied ${applicationRefId}`);
    } catch {
      onToast(applicationRefId);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!organizationName.trim() || !referenceNumber.trim()) return;
    setSaving(true);
    try {
      const result = await onSubmit({
        organizationName,
        docType,
        referenceNumber,
        requestedRole,
        applicationRefId,
        shelterBoxPay,
        lgu,
        barangayId,
        notes,
      });
      onToast(`KYC submitted! Ref: ${result.refId} (${result.validityStatus})`);
      setRefSeeds((prev) => ({
        ...prev,
        [requestedRole]: generateApplicationRefId(requestedRole),
      }));
      setOrganizationName('');
      setReferenceNumber('');
      setLgu('');
      setBarangayId('');
      setShelterBoxPay('');
      setNotes('');
      onClose();
    } finally {
      setSaving(false);
    }
  };

  return (
    <ModalDialog
      open={open}
      onClose={onClose}
      title="Apply for Verification (KYC)"
      subtitle={`Sent strictly to Super Admin (${OFFICIAL_ADMIN_EMAIL})`}
    >
      <form onSubmit={handleSubmit} className="space-y-3">
        {/* Auto-Generated Application Reference ID */}
        <div className="flex items-center justify-between gap-2 rounded-2xl border border-[var(--sagip-primary)]/30 bg-[var(--sagip-primary-container)]/60 px-3.5 py-2.5">
          <div>
            <p className="text-[10px] font-bold uppercase tracking-wider text-[var(--sagip-on-primary-container)]/75">
              Auto Application Reference ID
            </p>
            <p className="tabular-nums font-mono text-sm font-bold text-[var(--sagip-on-primary-container)]">
              {applicationRefId}
            </p>
          </div>
          <button
            type="button"
            onClick={() => void copyRefId()}
            aria-label="Copy Reference ID"
            className="flex h-9 w-9 items-center justify-center rounded-xl bg-white/80 text-[#144D3D]"
          >
            <Copy className="h-4 w-4" />
          </button>
        </div>

        {/* Requested Role */}
        <div className="grid grid-cols-2 gap-2">
          {[UserPersona.RESCUER, UserPersona.SHELTER_STAFF].map((role) => (
            <button
              key={role}
              type="button"
              onClick={() => setRequestedRole(role)}
              className={`min-h-10 rounded-xl border text-xs font-bold ${
                requestedRole === role
                  ? 'border-[var(--sagip-primary)] bg-[var(--sagip-primary)] text-[var(--sagip-on-primary)]'
                  : 'border-[var(--sagip-outline-variant)]'
              }`}
            >
              {USER_PERSONA_META[role].label}
            </button>
          ))}
        </div>

        <select
          value={docType}
          onChange={(e) => setDocType(e.target.value as VerificationDocType)}
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        >
          {Object.values(VerificationDocType).map((type) => (
            <option key={type} value={type}>
              {VERIFICATION_DOC_TYPE_LABEL[type]}
            </option>
          ))}
        </select>

        <input
          required
          value={organizationName}
          onChange={(e) => setOrganizationName(e.target.value)}
          placeholder="Shelter / rescue group / full name"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        />
        <input
          required
          value={referenceNumber}
          onChange={(e) => setReferenceNumber(e.target.value)}
          placeholder="Document Reference # (e.g. SEC-2025-1042)"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        />

        <div className="grid grid-cols-2 gap-2">
          <input
            value={lgu}
            onChange={(e) => setLgu(e.target.value)}
            placeholder="LGU / City Vet"
            className="min-h-10 rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
          />
          <input
            value={barangayId}
            onChange={(e) => setBarangayId(e.target.value)}
            placeholder="Barangay ID #"
            className="min-h-10 rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
          />
        </div>

        <input
          value={shelterBoxPay}
          onChange={(e) => setShelterBoxPay(e.target.value)}
          placeholder="Optional Shelter Box Pay / GCash merchant ref"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        />
        <textarea
          rows={2}
          value={notes}
          onChange={(e) => setNotes(e.target.value)}
          placeholder="Supporting notes for Super Admin…"
          className="w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 py-2 text-xs"
        />

        {/* Automatic KYC Validity Check Preview */}
        {(organizationName.trim() || referenceNumber.trim()) && (
          <div
            className={`flex items-start gap-2 rounded-xl p-2.5 text-[11px] ${
              liveValidity.status === 'VALID_FORMAT'
                ? 'bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]'
                : 'bg-[var(--sagip-tertiary-container)] text-[var(--sagip-on-tertiary-container)]'
            }`}
          >
            {liveValidity.status === 'VALID_FORMAT' ? (
              <CheckCircle2 className="mt-0.5 h-3.5 w-3.5 shrink-0" />
            ) : (
              <FileWarning className="mt-0.5 h-3.5 w-3.5 shrink-0" />
            )}
            <span>{liveValidity.summary}</span>
          </div>
        )}

        <button
          type="submit"
          disabled={saving}
          className="inline-flex min-h-11 w-full items-center justify-center gap-1.5 rounded-xl bg-[var(--sagip-primary)] text-xs font-bold text-[var(--sagip-on-primary)]"
        >
          <ShieldCheck className="h-4 w-4" />
          {saving ? 'Submitting KYC…' : 'Submit for Super Admin Review'}
        </button>
      </form>
    </ModalDialog>
  );
}
