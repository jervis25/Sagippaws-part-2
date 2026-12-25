import { useState } from 'react';
import {
  ArrowLeft,
  CheckCircle2,
  Flag,
  Search,
  ShieldAlert,
  ShieldCheck,
  Users,
  XCircle,
} from 'lucide-react';
import { EmptyStateCard, StatusBadge } from '../components/CommonComponents';
import {
  MODERATION_REASON_LABEL,
  OFFICIAL_ADMIN_EMAIL,
  resolveApprovedRoles,
  safeModerationReason,
  safeVerificationDocType,
  UserPersona,
  VERIFICATION_DOC_TYPE_LABEL,
  type ContentReport,
  type UserProfile,
  type VerificationRequest,
} from '../data/models';

export function AdminPanelScreen({
  isSuperAdmin,
  verificationRequests,
  allUsers,
  moderationReports,
  onBack,
  onReviewKyc,
  onSetUserRoles,
  onResolveFlag,
}: {
  isSuperAdmin: boolean;
  verificationRequests: VerificationRequest[];
  allUsers: UserProfile[];
  moderationReports: ContentReport[];
  onBack: () => void;
  onReviewKyc: (input: {
    requestId: string;
    applicantId: string;
    decision: 'APPROVED' | 'REJECTED';
    grantRole?: UserPersona;
    reviewNote: string;
  }) => Promise<void>;
  onSetUserRoles: (targetUserId: string, roles: UserPersona[]) => Promise<void>;
  onResolveFlag: (reportId: string, decision: 'RESOLVED' | 'DISMISSED') => Promise<void>;
}) {
  const [tab, setTab] = useState<'KYC' | 'USERS' | 'FLAGS'>('KYC');
  const [statusFilter, setStatusFilter] = useState<'ALL' | 'PENDING_REVIEW' | 'APPROVED' | 'REJECTED'>('PENDING_REVIEW');
  const [searchQuery, setSearchQuery] = useState('');

  if (!isSuperAdmin) {
    return (
      <div className="space-y-4 pb-6">
        <button
          type="button"
          onClick={onBack}
          className="inline-flex min-h-10 items-center gap-1.5 rounded-xl bg-[var(--sagip-surface-container)] px-3 text-xs font-bold"
        >
          <ArrowLeft className="h-4 w-4" />
          Back to Desk
        </button>
        <EmptyStateCard
          icon={<ShieldAlert className="h-6 w-6 text-[var(--sagip-error)]" />}
          title="Super Admin Only"
          subtitle={`Only ${OFFICIAL_ADMIN_EMAIL} is authorized to access this console.`}
        />
      </div>
    );
  }

  const pendingKycCount = verificationRequests.filter((r) => r.status === 'PENDING_REVIEW').length;
  const pendingFlagCount = moderationReports.filter((r) => r.status === 'PENDING_REVIEW').length;

  const filteredKyc = verificationRequests.filter((req) => {
    const matchesStatus = statusFilter === 'ALL' ? true : req.status === statusFilter;
    const q = searchQuery.trim().toLowerCase();
    const matchesSearch =
      !q ||
      (req.applicationRefId ?? '').toLowerCase().includes(q) ||
      req.organizationName.toLowerCase().includes(q) ||
      req.referenceNumber.toLowerCase().includes(q);
    return matchesStatus && matchesSearch;
  });

  return (
    <div className="space-y-4 pb-8">
      <div className="flex items-center justify-between gap-2">
        <button
          type="button"
          onClick={onBack}
          className="inline-flex min-h-10 items-center gap-1.5 rounded-xl bg-[var(--sagip-surface-container)] px-3 text-xs font-bold"
        >
          <ArrowLeft className="h-4 w-4" />
          Desk
        </button>
        <StatusBadge label={OFFICIAL_ADMIN_EMAIL} tone="primary" />
      </div>

      {/* Stats */}
      <div className="grid grid-cols-3 gap-2">
        <div className="rounded-2xl bg-[var(--sagip-surface-card)] border border-[var(--sagip-outline-variant)] p-3 text-center">
          <p className="tabular-nums font-display text-xl font-bold text-[var(--sagip-tertiary)]">
            {pendingKycCount}
          </p>
          <p className="text-[10px] font-semibold text-[var(--sagip-muted)]">Pending KYC</p>
        </div>
        <div className="rounded-2xl bg-[var(--sagip-surface-card)] border border-[var(--sagip-outline-variant)] p-3 text-center">
          <p className="tabular-nums font-display text-xl font-bold text-[var(--sagip-primary)]">
            {allUsers.length}
          </p>
          <p className="text-[10px] font-semibold text-[var(--sagip-muted)]">Users</p>
        </div>
        <div className="rounded-2xl bg-[var(--sagip-surface-card)] border border-[var(--sagip-outline-variant)] p-3 text-center">
          <p className="tabular-nums font-display text-xl font-bold text-[var(--sagip-error)]">
            {pendingFlagCount}
          </p>
          <p className="text-[10px] font-semibold text-[var(--sagip-muted)]">Open Flags</p>
        </div>
      </div>

      {/* Sub-tabs */}
      <div className="grid grid-cols-3 gap-1.5 rounded-2xl bg-[var(--sagip-surface-container)] p-1">
        {[
          { id: 'KYC', label: `KYC (${pendingKycCount})` },
          { id: 'USERS', label: `Roles (${allUsers.length})` },
          { id: 'FLAGS', label: `Flags (${pendingFlagCount})` },
        ].map((item) => (
          <button
            key={item.id}
            type="button"
            onClick={() => setTab(item.id as 'KYC' | 'USERS' | 'FLAGS')}
            className={`min-h-9 rounded-xl text-xs font-bold ${
              tab === item.id
                ? 'bg-[var(--sagip-surface-card)] text-[var(--sagip-primary)] shadow-sm'
                : 'text-[var(--sagip-muted)]'
            }`}
          >
            {item.label}
          </button>
        ))}
      </div>

      {tab === 'KYC' && (
        <div className="space-y-3">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-[var(--sagip-muted)]" />
            <input
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search Ref ID (SP-RSC-…), org, or doc #"
              className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] pl-9 pr-3 text-xs"
            />
          </div>

          <div className="flex gap-1.5 overflow-x-auto pb-1 no-scrollbar">
            {(['PENDING_REVIEW', 'APPROVED', 'REJECTED', 'ALL'] as const).map((st) => (
              <button
                key={st}
                type="button"
                onClick={() => setStatusFilter(st)}
                className={`min-h-8 shrink-0 rounded-full border px-3 text-[11px] font-semibold ${
                  statusFilter === st
                    ? 'border-[var(--sagip-primary)] bg-[var(--sagip-primary)] text-[var(--sagip-on-primary)]'
                    : 'border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)]'
                }`}
              >
                {st === 'PENDING_REVIEW' ? 'Pending' : st === 'ALL' ? 'All' : st}
              </button>
            ))}
          </div>

          {filteredKyc.length === 0 ? (
            <EmptyStateCard
              icon={<ShieldCheck className="h-6 w-6" />}
              title="No matching KYC requests"
              subtitle="All applications in this filter have been processed."
            />
          ) : (
            filteredKyc.map((req) => (
              <div
                key={req.id}
                className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4"
              >
                <div className="flex flex-wrap items-start justify-between gap-2">
                  <div>
                    <h3 className="font-display text-base font-bold">{req.organizationName}</h3>
                    {req.applicationRefId && (
                      <p className="tabular-nums font-mono text-xs font-bold text-[var(--sagip-primary)]">
                        {req.applicationRefId}
                      </p>
                    )}
                  </div>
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
                <p className="mt-1.5 text-xs text-[var(--sagip-muted)]">
                  {VERIFICATION_DOC_TYPE_LABEL[safeVerificationDocType(req.docType)]} · Ref:{' '}
                  {req.referenceNumber}
                </p>
                {req.requestedRole && (
                  <p className="mt-0.5 text-xs">
                    Requested Role: <strong>{req.requestedRole}</strong>
                  </p>
                )}
                {req.validitySummary && (
                  <p
                    className={`mt-2 rounded-xl px-2.5 py-1.5 text-[11px] font-medium ${
                      req.validityStatus === 'VALID_FORMAT'
                        ? 'bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]'
                        : 'bg-[var(--sagip-tertiary-container)] text-[var(--sagip-on-tertiary-container)]'
                    }`}
                  >
                    {req.validitySummary}
                  </p>
                )}
                {req.notes && (
                  <p className="mt-1.5 text-xs text-[var(--sagip-on-bg)]/85">{req.notes}</p>
                )}

                {req.status === 'PENDING_REVIEW' && (
                  <div className="mt-3 grid grid-cols-3 gap-1.5">
                    <button
                      type="button"
                      onClick={() =>
                        void onReviewKyc({
                          requestId: req.id,
                          applicantId: req.applicantId,
                          decision: 'APPROVED',
                          grantRole: UserPersona.RESCUER,
                          reviewNote: 'Approved as Verified Field Rescuer',
                        })
                      }
                      className="min-h-10 rounded-xl bg-[var(--sagip-primary)] px-2 text-[11px] font-bold text-[var(--sagip-on-primary)]"
                    >
                      Approve Rescuer
                    </button>
                    <button
                      type="button"
                      onClick={() =>
                        void onReviewKyc({
                          requestId: req.id,
                          applicantId: req.applicantId,
                          decision: 'APPROVED',
                          grantRole: UserPersona.SHELTER_STAFF,
                          reviewNote: 'Approved as Verified Shelter Staff',
                        })
                      }
                      className="min-h-10 rounded-xl bg-[var(--sagip-secondary)] px-2 text-[11px] font-bold text-[var(--sagip-on-secondary)]"
                    >
                      Approve Shelter
                    </button>
                    <button
                      type="button"
                      onClick={() =>
                        void onReviewKyc({
                          requestId: req.id,
                          applicantId: req.applicantId,
                          decision: 'REJECTED',
                          reviewNote: 'Documents require resubmission',
                        })
                      }
                      className="min-h-10 rounded-xl bg-[var(--sagip-error-container)] px-2 text-[11px] font-bold text-[var(--sagip-on-error-container)]"
                    >
                      Reject
                    </button>
                  </div>
                )}
              </div>
            ))
          )}
        </div>
      )}

      {tab === 'USERS' && (
        <div className="space-y-2.5">
          {allUsers.length === 0 ? (
            <EmptyStateCard
              icon={<Users className="h-6 w-6" />}
              title="No users loaded"
              subtitle="Community profiles will appear here."
            />
          ) : (
            allUsers.map((user) => {
              const roles = resolveApprovedRoles(user.approvedRoles);
              const toggleRole = (role: UserPersona) => {
                const next = new Set(roles);
                if (next.has(role)) next.delete(role);
                else next.add(role);
                next.add(UserPersona.ADOPTER);
                void onSetUserRoles(user.id, Array.from(next));
              };
              return (
                <div
                  key={user.id}
                  className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-3.5"
                >
                  <p className="text-sm font-bold">{user.displayName}</p>
                  <p className="text-[11px] text-[var(--sagip-muted)]">
                    Active: {user.persona} · ID: {user.id.slice(0, 8)}…
                  </p>
                  <div className="mt-2.5 flex flex-wrap gap-1.5">
                    <StatusBadge label="ADOPTER (Base)" tone="neutral" />
                    {[UserPersona.RESCUER, UserPersona.SHELTER_STAFF].map((role) => {
                      const active = roles.has(role);
                      return (
                        <button
                          key={role}
                          type="button"
                          onClick={() => toggleRole(role)}
                          className={`min-h-8 rounded-lg border px-2.5 text-[11px] font-bold transition ${
                            active
                              ? 'border-[var(--sagip-primary)] bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]'
                              : 'border-[var(--sagip-outline)] text-[var(--sagip-muted)]'
                          }`}
                        >
                          {active ? '✓ ' : '+ '}
                          {role === UserPersona.RESCUER ? 'RESCUER' : 'SHELTER_STAFF'}
                        </button>
                      );
                    })}
                  </div>
                </div>
              );
            })
          )}
        </div>
      )}

      {tab === 'FLAGS' && (
        <div className="space-y-2.5">
          {moderationReports.length === 0 ? (
            <EmptyStateCard
              icon={<Flag className="h-6 w-6" />}
              title="No moderation flags"
              subtitle="Submitted community safety reports appear here."
            />
          ) : (
            moderationReports.map((flag) => (
              <div
                key={flag.id}
                className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-3.5"
              >
                <div className="flex items-start justify-between gap-2">
                  <StatusBadge
                    label={MODERATION_REASON_LABEL[safeModerationReason(flag.reason)]}
                    tone="error"
                  />
                  <StatusBadge
                    label={flag.status.replace('_', ' ')}
                    tone={flag.status === 'PENDING_REVIEW' ? 'tertiary' : 'primary'}
                  />
                </div>
                <p className="mt-1.5 text-xs text-[var(--sagip-muted)]">
                  Target: {flag.targetType} ({flag.targetId.slice(0, 8)}…)
                </p>
                <p className="mt-1 text-xs">{flag.details}</p>
                {flag.status === 'PENDING_REVIEW' && (
                  <div className="mt-2.5 flex gap-2">
                    <button
                      type="button"
                      onClick={() => void onResolveFlag(flag.id, 'RESOLVED')}
                      className="inline-flex min-h-9 flex-1 items-center justify-center gap-1 rounded-xl bg-[var(--sagip-primary)] text-xs font-bold text-[var(--sagip-on-primary)]"
                    >
                      <CheckCircle2 className="h-3.5 w-3.5" />
                      Resolve
                    </button>
                    <button
                      type="button"
                      onClick={() => void onResolveFlag(flag.id, 'DISMISSED')}
                      className="inline-flex min-h-9 flex-1 items-center justify-center gap-1 rounded-xl border border-[var(--sagip-outline)] text-xs font-bold"
                    >
                      <XCircle className="h-3.5 w-3.5" />
                      Dismiss
                    </button>
                  </div>
                )}
              </div>
            ))
          )}
        </div>
      )}
    </div>
  );
}
