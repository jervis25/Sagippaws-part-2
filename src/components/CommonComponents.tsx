import React, { useState } from 'react';
import {
  BadgeCheck,
  CloudOff,
  Download,
  Flag,
  Phone,
  PlusSquare,
  Share,
  ShieldAlert,
  Wifi,
  X,
} from 'lucide-react';
import { DirectoryData } from '../data/directoryData';
import {
  MODERATION_REASON_LABEL,
  ModerationReason,
  type EmergencyHotline,
} from '../data/models';

export const APP_EMBLEM_SRC = '/assets/images/img_launcher_sagippaws_1798126903027.jpg';
export const HERO_SANCTUARY_SRC = '/assets/images/img_hero_sanctuary_1798126902902.jpg';
export const PANTRY_HERO_SRC = '/assets/images/img_volunteer_pantry_1798126905318.jpg';

export function animalPhotoSrc(photoKey?: string | null): string {
  switch (photoKey) {
    case 'puspin_mingming':
      return '/assets/images/img_puspin_mingming_1798126905336.jpg';
    case 'hero_sanctuary':
      return HERO_SANCTUARY_SRC;
    case 'volunteer_pantry':
      return PANTRY_HERO_SRC;
    case 'aspin_bantay':
    default:
      return '/assets/images/img_aspin_bantay_1798126904223.jpg';
  }
}

export function SyncStatusPill({ isOnline }: { isOnline: boolean }) {
  return (
    <span
      className={`inline-flex items-center gap-1 rounded-full px-2 py-0.5 text-[10px] font-bold tracking-wider ${
        isOnline
          ? 'bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]'
          : 'bg-[var(--sagip-tertiary-container)] text-[var(--sagip-on-tertiary-container)]'
      }`}
    >
      {isOnline ? <Wifi className="h-3 w-3" /> : <CloudOff className="h-3 w-3" />}
      {isOnline ? 'LIVE' : 'QUEUED'}
    </span>
  );
}

export function StatusBadge({
  label,
  tone = 'primary',
}: {
  label: string;
  tone?: 'primary' | 'secondary' | 'tertiary' | 'error' | 'neutral';
}) {
  const styles: Record<string, string> = {
    primary: 'bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]',
    secondary: 'bg-[var(--sagip-secondary-container)] text-[var(--sagip-on-secondary-container)]',
    tertiary: 'bg-[var(--sagip-tertiary-container)] text-[var(--sagip-on-tertiary-container)]',
    error: 'bg-[var(--sagip-error-container)] text-[var(--sagip-on-error-container)]',
    neutral: 'bg-[var(--sagip-surface-high)] text-[var(--sagip-on-bg)]',
  };
  return (
    <span
      className={`inline-flex items-center rounded-lg px-2 py-0.5 text-[11px] font-semibold leading-tight ${styles[tone]}`}
    >
      {label}
    </span>
  );
}

export function VerifiedShelterBadge({ label = 'Verified' }: { label?: string }) {
  return (
    <span className="inline-flex items-center gap-1 text-[11px] font-semibold text-[var(--sagip-primary)]">
      <BadgeCheck className="h-3.5 w-3.5 shrink-0" />
      <span>{label}</span>
    </span>
  );
}

export function SectionHeader({
  title,
  subtitle,
  action,
}: {
  title: string;
  subtitle?: string;
  action?: React.ReactNode;
}) {
  return (
    <div className="flex items-end justify-between gap-3">
      <div className="min-w-0">
        <h2 className="font-display text-lg font-bold leading-tight text-[var(--sagip-on-bg)]">
          {title}
        </h2>
        {subtitle && (
          <p className="mt-0.5 text-xs text-[var(--sagip-muted)]">{subtitle}</p>
        )}
      </div>
      {action && <div className="shrink-0">{action}</div>}
    </div>
  );
}

export function EmptyStateCard({
  icon,
  title,
  subtitle,
  action,
}: {
  icon: React.ReactNode;
  title: string;
  subtitle: string;
  action?: React.ReactNode;
}) {
  return (
    <div className="rounded-3xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] px-6 py-8 text-center">
      <div className="mx-auto mb-3 flex h-12 w-12 items-center justify-center rounded-2xl bg-[var(--sagip-surface-container)] text-[var(--sagip-primary)]">
        {icon}
      </div>
      <h3 className="font-display text-base font-bold text-[var(--sagip-on-bg)]">{title}</h3>
      <p className="mx-auto mt-1 max-w-xs text-xs leading-relaxed text-[var(--sagip-muted)]">
        {subtitle}
      </p>
      {action && <div className="mt-4">{action}</div>}
    </div>
  );
}

export function telHref(phone: string): string {
  return `tel:${phone.replace(/[^+\d]/g, '')}`;
}

export function HotlineQuickRow({ hotline }: { hotline: EmergencyHotline }) {
  return (
    <div className="flex items-center gap-3 rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-3.5">
      <div className="min-w-0 flex-1">
        <div className="flex items-center gap-1.5">
          <p className="truncate text-sm font-semibold text-[var(--sagip-on-bg)]">{hotline.name}</p>
          {hotline.verified && (
            <BadgeCheck className="h-3.5 w-3.5 shrink-0 text-[var(--sagip-primary)]" />
          )}
        </div>
        <p className="mt-0.5 text-xs text-[var(--sagip-muted)]">
          {hotline.area} · {hotline.category} · {hotline.hours}
        </p>
        <p className="tabular-nums mt-0.5 text-xs font-bold text-[var(--sagip-primary)]">
          {hotline.phone}
        </p>
      </div>
      <a
        href={telHref(hotline.phone)}
        aria-label={`Call ${hotline.name}`}
        className="flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)] transition active:scale-95"
      >
        <Phone className="h-5 w-5" />
      </a>
    </div>
  );
}

export function BottomSheet({
  open,
  onClose,
  title,
  subtitle,
  children,
}: {
  open: boolean;
  onClose: () => void;
  title: string;
  subtitle?: string;
  children: React.ReactNode;
}) {
  if (!open) return null;
  return (
    <div
      className="fixed inset-0 z-50 flex items-end justify-center bg-black/50 backdrop-blur-[2px] sm:items-center sm:p-4"
      onClick={onClose}
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-label={title}
        onClick={(e) => e.stopPropagation()}
        className="flex max-h-[92dvh] w-full max-w-lg flex-col overflow-hidden rounded-t-[28px] bg-[var(--sagip-bg)] shadow-2xl sm:rounded-[28px]"
      >
        <div className="flex items-start justify-between gap-3 border-b border-[var(--sagip-outline-variant)] px-5 pb-3 pt-4">
          <div className="min-w-0">
            <div className="mx-auto mb-2.5 h-1 w-10 rounded-full bg-[var(--sagip-outline)] sm:hidden" />
            <h2 className="font-display text-lg font-bold leading-tight text-[var(--sagip-on-bg)]">
              {title}
            </h2>
            {subtitle && (
              <p className="mt-0.5 text-xs text-[var(--sagip-muted)]">{subtitle}</p>
            )}
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close"
            className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-[var(--sagip-surface-container)] text-[var(--sagip-on-bg)]"
          >
            <X className="h-5 w-5" />
          </button>
        </div>
        <div className="pb-safe flex-1 overflow-y-auto px-5 py-4">{children}</div>
      </div>
    </div>
  );
}

export function ModalDialog({
  open,
  onClose,
  title,
  subtitle,
  children,
}: {
  open: boolean;
  onClose: () => void;
  title: string;
  subtitle?: string;
  children: React.ReactNode;
}) {
  if (!open) return null;
  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4 backdrop-blur-[2px]"
      onClick={onClose}
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-label={title}
        onClick={(e) => e.stopPropagation()}
        className="flex max-h-[90dvh] w-full max-w-md flex-col overflow-hidden rounded-[28px] bg-[var(--sagip-bg)] shadow-2xl"
      >
        <div className="flex items-start justify-between gap-3 border-b border-[var(--sagip-outline-variant)] px-5 pb-3 pt-4">
          <div className="min-w-0">
            <h2 className="font-display text-lg font-bold leading-tight text-[var(--sagip-on-bg)]">
              {title}
            </h2>
            {subtitle && (
              <p className="mt-0.5 text-xs text-[var(--sagip-muted)]">{subtitle}</p>
            )}
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close"
            className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-[var(--sagip-surface-container)] text-[var(--sagip-on-bg)]"
          >
            <X className="h-4 w-4" />
          </button>
        </div>
        <div className="flex-1 overflow-y-auto px-5 py-4">{children}</div>
      </div>
    </div>
  );
}

export function EmergencySosSheet({
  open,
  onClose,
}: {
  open: boolean;
  onClose: () => void;
}) {
  return (
    <BottomSheet
      open={open}
      onClose={onClose}
      title="Emergency Animal Hotlines"
      subtitle="Available offline · Tap the call button to dial immediately"
    >
      <div className="mb-3 flex items-start gap-2.5 rounded-2xl bg-[var(--sagip-error-container)] p-3 text-xs text-[var(--sagip-on-error-container)]">
        <ShieldAlert className="mt-0.5 h-4 w-4 shrink-0" />
        <span>
          For active cruelty or immediate danger, call <strong>911</strong> or your City Vet Office
          first. Stay safe and document landmarks.
        </span>
      </div>
      <div className="space-y-2.5">
        {DirectoryData.emergencyHotlines.map((hotline) => (
          <HotlineQuickRow key={hotline.id} hotline={hotline} />
        ))}
      </div>
    </BottomSheet>
  );
}

export function ModerationReportDialog({
  open,
  targetLabel,
  onClose,
  onSubmit,
}: {
  open: boolean;
  targetLabel: string;
  onClose: () => void;
  onSubmit: (reason: ModerationReason, details: string) => Promise<void>;
}) {
  const [reason, setReason] = useState<ModerationReason>(ModerationReason.FALSE_REPORT);
  const [details, setDetails] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await onSubmit(reason, details);
      setDetails('');
      onClose();
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <ModalDialog
      open={open}
      onClose={onClose}
      title="Flag or Report Concern"
      subtitle={targetLabel}
    >
      <form onSubmit={handleSubmit} className="space-y-3">
        <div className="space-y-1.5">
          <p className="text-xs font-semibold text-[var(--sagip-muted)]">Select reason</p>
          {Object.values(ModerationReason).map((value) => (
            <button
              key={value}
              type="button"
              onClick={() => setReason(value)}
              className={`flex w-full items-center gap-2 rounded-xl border px-3 py-2.5 text-left text-xs font-medium transition ${
                reason === value
                  ? 'border-[var(--sagip-primary)] bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]'
                  : 'border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] text-[var(--sagip-on-bg)]'
              }`}
            >
              <Flag className="h-3.5 w-3.5 shrink-0" />
              <span>{MODERATION_REASON_LABEL[value]}</span>
            </button>
          ))}
        </div>
        <div>
          <label className="mb-1 block text-xs font-semibold text-[var(--sagip-muted)]">
            Additional details
          </label>
          <textarea
            value={details}
            onChange={(e) => setDetails(e.target.value)}
            rows={3}
            maxLength={500}
            placeholder="Describe why this should be reviewed by Super Admin…"
            className="w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 py-2 text-sm text-[var(--sagip-on-bg)] outline-none focus:border-[var(--sagip-primary)]"
          />
        </div>
        <div className="flex gap-2 pt-1">
          <button
            type="button"
            onClick={onClose}
            className="min-h-11 flex-1 rounded-xl border border-[var(--sagip-outline)] text-xs font-semibold"
          >
            Cancel
          </button>
          <button
            type="submit"
            disabled={submitting}
            className="min-h-11 flex-1 rounded-xl bg-[var(--sagip-error)] text-xs font-semibold text-[var(--sagip-on-error)] disabled:opacity-60"
          >
            {submitting ? 'Submitting…' : 'Submit Flag'}
          </button>
        </div>
      </form>
    </ModalDialog>
  );
}

export function IOSInstallSheet({
  open,
  onClose,
}: {
  open: boolean;
  onClose: () => void;
}) {
  return (
    <ModalDialog
      open={open}
      onClose={onClose}
      title="Install SagipPaws on iPhone"
      subtitle="Add to your iOS Home Screen for full-screen app experience"
    >
      <div className="space-y-3 text-sm text-[var(--sagip-on-bg)]">
        <div className="flex items-start gap-3 rounded-2xl bg-[var(--sagip-surface-low)] p-3">
          <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-[var(--sagip-primary)] text-xs font-bold text-[var(--sagip-on-primary)]">
            1
          </span>
          <p className="text-xs leading-relaxed">
            Open this page in <strong>Safari</strong> on your iPhone or iPad.
          </p>
        </div>
        <div className="flex items-start gap-3 rounded-2xl bg-[var(--sagip-surface-low)] p-3">
          <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-[var(--sagip-primary)] text-xs font-bold text-[var(--sagip-on-primary)]">
            2
          </span>
          <p className="flex flex-wrap items-center gap-1 text-xs leading-relaxed">
            Tap the <strong>Share</strong> icon <Share className="inline h-3.5 w-3.5 text-[var(--sagip-primary)]" /> in the Safari toolbar.
          </p>
        </div>
        <div className="flex items-start gap-3 rounded-2xl bg-[var(--sagip-surface-low)] p-3">
          <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-[var(--sagip-primary)] text-xs font-bold text-[var(--sagip-on-primary)]">
            3
          </span>
          <p className="flex flex-wrap items-center gap-1 text-xs leading-relaxed">
            Scroll down and choose <strong>Add to Home Screen</strong>{' '}
            <PlusSquare className="inline h-3.5 w-3.5 text-[var(--sagip-primary)]" /> then tap <strong>Add</strong>.
          </p>
        </div>
        <button
          type="button"
          onClick={onClose}
          className="mt-2 min-h-11 w-full rounded-xl bg-[var(--sagip-primary)] text-xs font-semibold text-[var(--sagip-on-primary)]"
        >
          Got it
        </button>
      </div>
    </ModalDialog>
  );
}

export function PWAInstallCard({
  canPromptInstall,
  isIOS,
  isStandalone,
  onInstall,
}: {
  canPromptInstall: boolean;
  isIOS: boolean;
  isStandalone: boolean;
  onInstall: () => void;
}) {
  const [iosGuideOpen, setIosGuideOpen] = useState(false);

  if (isStandalone) return null;

  return (
    <>
      <div className="flex items-center justify-between gap-3 rounded-2xl border border-[var(--sagip-primary)]/25 bg-[var(--sagip-primary-container)]/60 p-3.5">
        <div className="flex min-w-0 items-center gap-3">
          <img
            src={APP_EMBLEM_SRC}
            alt="SagipPaws"
            className="h-10 w-10 shrink-0 rounded-xl object-cover"
          />
          <div className="min-w-0">
            <p className="truncate text-xs font-bold text-[var(--sagip-on-primary-container)]">
              Install SagipPaws App
            </p>
            <p className="text-[11px] text-[var(--sagip-on-primary-container)]/80">
              {isIOS
                ? 'Save to iOS Home Screen for offline access'
                : 'Install for quick offline rescue & hotline access'}
            </p>
          </div>
        </div>
        <button
          type="button"
          onClick={() => (canPromptInstall ? onInstall() : setIosGuideOpen(true))}
          className="inline-flex min-h-9 shrink-0 items-center gap-1.5 rounded-xl bg-[var(--sagip-primary)] px-3 py-1.5 text-xs font-semibold text-[var(--sagip-on-primary)]"
        >
          <Download className="h-3.5 w-3.5" />
          Install
        </button>
      </div>
      <IOSInstallSheet open={iosGuideOpen} onClose={() => setIosGuideOpen(false)} />
    </>
  );
}
