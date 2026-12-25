import { Heart, ShieldCheck, Smartphone, UserCheck } from 'lucide-react';
import { APP_EMBLEM_SRC, StatusBadge } from '../components/CommonComponents';
import type { LocalizedStrings } from '../data/i18n';
import { OFFICIAL_ADMIN_EMAIL } from '../data/models';

export function AboutScreen({ strings }: { strings: LocalizedStrings }) {
  return (
    <div className="space-y-3 pb-4">
      <div className="rounded-3xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-5 text-center">
        <img
          src={APP_EMBLEM_SRC}
          alt="SagipPaws"
          className="mx-auto h-16 w-16 rounded-2xl border border-[var(--sagip-outline-variant)] object-cover shadow-sm"
        />
        <h2 className="font-display mt-3 text-2xl font-bold text-[var(--sagip-primary)]">
          SagipPaws
        </h2>
        <p className="mt-1 text-xs font-medium text-[var(--sagip-muted)]">
          Philippine Animal Welfare & Rescue Community Platform
        </p>
        <div className="mt-3 flex justify-center gap-2">
          <StatusBadge label="Web App / PWA" tone="primary" />
          <StatusBadge label="iOS Safari Ready" tone="secondary" />
        </div>
      </div>

      <div className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4">
        <div className="flex items-center gap-2.5">
          <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]">
            <UserCheck className="h-4.5 w-4.5" />
          </div>
          <div>
            <p className="text-[11px] font-semibold text-[var(--sagip-muted)]">
              {strings.creatorLabel}
            </p>
            <p className="font-display text-base font-bold">Jervis Joseph Aquino</p>
          </div>
        </div>
        <p className="mt-2 text-xs leading-relaxed text-[var(--sagip-on-bg)]/85">
          Built to connect barangays, field rescuers, LGU veterinary offices, shelters, and loving
          adopters across the Philippines to give every Aspin and Puspin a safe home.
        </p>
      </div>

      <div className="space-y-2.5 rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4 text-xs">
        <div className="flex items-start gap-2.5">
          <ShieldCheck className="mt-0.5 h-4 w-4 shrink-0 text-[var(--sagip-primary)]" />
          <div>
            <p className="font-bold">Privacy & Security (RA 10173)</p>
            <p className="mt-0.5 text-[var(--sagip-muted)]">
              Stray report coordinates are rounded to ~1 km barangay grids. Role upgrades require
              KYC review by Super Admin ({OFFICIAL_ADMIN_EMAIL}).
            </p>
          </div>
        </div>
        <div className="flex items-start gap-2.5">
          <Smartphone className="mt-0.5 h-4 w-4 shrink-0 text-[var(--sagip-secondary)]" />
          <div>
            <p className="font-bold">Offline-Capable PWA</p>
            <p className="mt-0.5 text-[var(--sagip-muted)]">
              Powered by Cloud Firestore offline persistence and a service worker so emergency
              hotlines and cached rescues stay readable even with weak signal.
            </p>
          </div>
        </div>
        <div className="flex items-start gap-2.5">
          <Heart className="mt-0.5 h-4 w-4 shrink-0 text-[var(--sagip-tertiary)]" />
          <div>
            <p className="font-bold">Aligned with RA 8485 / RA 10631 & RA 9482</p>
            <p className="mt-0.5 text-[var(--sagip-muted)]">
              Promoting humane rescue, annual anti-rabies vaccination, kapon, and responsible
              guardianship.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
