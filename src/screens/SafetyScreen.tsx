import { useState } from 'react';
import { BookOpen, CloudOff, Flag, ShieldCheck, Wifi } from 'lucide-react';
import {
  HotlineQuickRow,
  ModerationReportDialog,
  StatusBadge,
} from '../components/CommonComponents';
import { DirectoryData } from '../data/directoryData';
import { AppLanguage, type LocalizedStrings } from '../data/i18n';
import type { ModerationReason } from '../data/models';
import { AboutScreen } from './AboutScreen';

export function SafetyScreen({
  strings,
  language,
  isOnline,
  onSubmitModerationReport,
}: {
  strings: LocalizedStrings;
  language: AppLanguage;
  isOnline: boolean;
  onSubmitModerationReport: (input: {
    targetType: 'STRAY_REPORT' | 'ANIMAL' | 'PANTRY' | 'OTHER';
    targetId: string;
    reason: ModerationReason;
    details: string;
  }) => Promise<void>;
}) {
  const [segment, setSegment] = useState<'EDU' | 'HOTLINES' | 'ABOUT'>('EDU');
  const [reportOpen, setReportOpen] = useState(false);

  return (
    <div className="space-y-4 pb-6">
      <div className="grid grid-cols-3 gap-1.5 rounded-2xl bg-[var(--sagip-surface-container)] p-1">
        {[
          { id: 'EDU', label: strings.eduHub },
          { id: 'HOTLINES', label: 'Hotlines' },
          { id: 'ABOUT', label: strings.aboutTitle },
        ].map((tab) => (
          <button
            key={tab.id}
            type="button"
            onClick={() => setSegment(tab.id as 'EDU' | 'HOTLINES' | 'ABOUT')}
            className={`min-h-10 rounded-xl px-1 text-xs font-bold transition ${
              segment === tab.id
                ? 'bg-[var(--sagip-surface-card)] text-[var(--sagip-primary)] shadow-sm'
                : 'text-[var(--sagip-muted)]'
            }`}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {segment === 'EDU' && (
        <div className="space-y-3">
          {DirectoryData.eduGuides.map((guide) => (
            <div
              key={guide.id}
              className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4"
            >
              <div className="flex items-center gap-2">
                <BookOpen className="h-4 w-4 text-[var(--sagip-primary)]" />
                <StatusBadge label={guide.tag} tone="primary" />
              </div>
              <h3 className="font-display mt-2 text-base font-bold">
                {language === AppLanguage.FIL ? guide.titleFil : guide.titleEn}
              </h3>
              <p className="mt-1.5 text-xs leading-relaxed text-[var(--sagip-on-bg)]/85">
                {language === AppLanguage.FIL ? guide.bodyFil : guide.bodyEn}
              </p>
            </div>
          ))}

          {/* Verification Standards */}
          <div className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4">
            <div className="flex items-center gap-2">
              <ShieldCheck className="h-4 w-4 text-[var(--sagip-primary)]" />
              <h3 className="font-display text-base font-bold">Verification Standards</h3>
            </div>
            <ul className="mt-2 space-y-1.5 text-xs text-[var(--sagip-on-bg)]/85">
              {DirectoryData.verificationStandards.map((item) => (
                <li key={item} className="flex items-start gap-2">
                  <span className="mt-1.5 h-1.5 w-1.5 shrink-0 rounded-full bg-[var(--sagip-primary)]" />
                  <span>{item}</span>
                </li>
              ))}
            </ul>
          </div>

          <button
            type="button"
            onClick={() => setReportOpen(true)}
            className="flex min-h-11 w-full items-center justify-center gap-2 rounded-2xl border border-[var(--sagip-error)]/40 bg-[var(--sagip-error-container)]/50 text-xs font-bold text-[var(--sagip-on-error-container)]"
          >
            <Flag className="h-4 w-4" />
            Report Safety or Scam Concern
          </button>
        </div>
      )}

      {segment === 'HOTLINES' && (
        <div className="space-y-3">
          <div
            className={`flex items-center gap-2.5 rounded-2xl p-3 text-xs font-medium ${
              isOnline
                ? 'bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]'
                : 'bg-[var(--sagip-tertiary-container)] text-[var(--sagip-on-tertiary-container)]'
            }`}
          >
            {isOnline ? (
              <Wifi className="h-4 w-4 shrink-0" />
            ) : (
              <CloudOff className="h-4 w-4 shrink-0" />
            )}
            <span>
              {isOnline
                ? 'Online & synced — hotlines are also cached locally for offline emergencies.'
                : 'Offline mode active — emergency hotlines remain available below.'}
            </span>
          </div>

          <div className="space-y-2.5">
            {DirectoryData.emergencyHotlines.map((hotline) => (
              <HotlineQuickRow key={hotline.id} hotline={hotline} />
            ))}
          </div>
        </div>
      )}

      {segment === 'ABOUT' && <AboutScreen strings={strings} />}

      <ModerationReportDialog
        open={reportOpen}
        targetLabel="General Safety / Community Concern"
        onClose={() => setReportOpen(false)}
        onSubmit={async (reason, details) => {
          await onSubmitModerationReport({
            targetType: 'OTHER',
            targetId: 'community-safety',
            reason,
            details,
          });
        }}
      />
    </div>
  );
}
