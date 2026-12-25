import React, { useState } from 'react';
import { Banknote, HandHeart, Plus, Receipt, ShieldCheck } from 'lucide-react';
import { EmptyStateCard, ModalDialog, StatusBadge } from '../components/CommonComponents';
import type { LocalizedStrings } from '../data/i18n';
import {
  DONATION_CHANNEL_LABEL,
  DonationChannel,
  safeDonationChannel,
  type CommunityPantry,
  type DonationRecord,
  type PantryPledge,
  type ShiftSignup,
  type VolunteerShift,
} from '../data/models';
import { VolunteerScreen } from './VolunteerScreen';

export function DonateHubScreen({
  strings,
  displayName,
  donations,
  shifts,
  shiftSignups,
  pantries,
  pantryPledges,
  onSubmitDonation,
  onJoinShift,
  onLeaveShift,
  onPledgePantry,
}: {
  strings: LocalizedStrings;
  displayName: string;
  donations: DonationRecord[];
  shifts: VolunteerShift[];
  shiftSignups: ShiftSignup[];
  pantries: CommunityPantry[];
  pantryPledges: PantryPledge[];
  onSubmitDonation: (input: {
    donorName: string;
    shelterName: string;
    channel: DonationChannel;
    amountPhp: number;
    purpose: string;
    referenceCode: string;
  }) => Promise<void>;
  onJoinShift: (shift: VolunteerShift) => Promise<void>;
  onLeaveShift: (shiftId: string) => Promise<void>;
  onPledgePantry: (pantry: CommunityPantry, itemSummary: string, quantityLabel: string) => Promise<void>;
}) {
  const [segment, setSegment] = useState<'DONATE' | 'VOLUNTEER'>('DONATE');
  const [dialogOpen, setDialogOpen] = useState(false);

  const totalPhp = donations.reduce((sum, d) => sum + (d.amountPhp || 0), 0);

  return (
    <div className="space-y-4 pb-6">
      <div className="grid grid-cols-2 gap-1.5 rounded-2xl bg-[var(--sagip-surface-container)] p-1">
        <button
          type="button"
          onClick={() => setSegment('DONATE')}
          className={`min-h-10 rounded-xl text-xs font-bold transition ${
            segment === 'DONATE'
              ? 'bg-[var(--sagip-surface-card)] text-[var(--sagip-primary)] shadow-sm'
              : 'text-[var(--sagip-muted)]'
          }`}
        >
          {strings.donationHub}
        </button>
        <button
          type="button"
          onClick={() => setSegment('VOLUNTEER')}
          className={`min-h-10 rounded-xl text-xs font-bold transition ${
            segment === 'VOLUNTEER'
              ? 'bg-[var(--sagip-surface-card)] text-[var(--sagip-primary)] shadow-sm'
              : 'text-[var(--sagip-muted)]'
          }`}
        >
          Shifts & Pantries
        </button>
      </div>

      {segment === 'DONATE' ? (
        <>
          {/* Total Pledged Card */}
          <div className="rounded-[26px] bg-gradient-to-br from-[#144D3D] to-[#0E3A2E] p-5 text-white shadow-sm">
            <div className="flex items-start justify-between gap-2">
              <div>
                <p className="text-[11px] font-semibold uppercase tracking-wider text-[#CBEADB]">
                  Community Transparency Ledger
                </p>
                <p className="tabular-nums font-display mt-1 text-3xl font-bold">
                  ₱{totalPhp.toLocaleString()}
                </p>
                <p className="mt-1 text-xs text-[#E2EFE8]">
                  {donations.length} logged support pledge{donations.length === 1 ? '' : 's'}
                </p>
              </div>
              <button
                type="button"
                onClick={() => setDialogOpen(true)}
                className="inline-flex min-h-10 shrink-0 items-center gap-1.5 rounded-xl bg-white px-3.5 text-xs font-bold text-[#144D3D]"
              >
                <Plus className="h-4 w-4" />
                Log Pledge
              </button>
            </div>
          </div>

          {/* Supported Channels */}
          <div className="grid grid-cols-3 gap-2">
            {[
              { name: 'GCash', note: 'Instant QR' },
              { name: 'Maya', note: 'Wallet' },
              { name: 'InstaPay', note: 'Bank Transfer' },
            ].map((ch) => (
              <div
                key={ch.name}
                className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-3 text-center"
              >
                <Banknote className="mx-auto h-4 w-4 text-[var(--sagip-primary)]" />
                <p className="mt-1 text-xs font-bold">{ch.name}</p>
                <p className="text-[10px] text-[var(--sagip-muted)]">{ch.note}</p>
              </div>
            ))}
          </div>

          <div className="flex items-start gap-2 rounded-2xl bg-[var(--sagip-tertiary-container)]/70 p-3 text-xs text-[var(--sagip-on-tertiary-container)]">
            <ShieldCheck className="mt-0.5 h-4 w-4 shrink-0" />
            <span>
              Always confirm official SEC-registered or LGU shelter details before transferring
              funds. Flag suspicious drives immediately.
            </span>
          </div>

          {/* Live Receipts */}
          <div className="space-y-2.5">
            <h3 className="font-display text-base font-bold">Live Transparency Receipts</h3>
            {donations.length === 0 ? (
              <EmptyStateCard
                icon={<HandHeart className="h-6 w-6" />}
                title="No donation pledges logged yet"
                subtitle="Log a pledge or in-kind supply drop to build transparent shelter records."
              />
            ) : (
              donations.map((rec) => (
                <div
                  key={rec.id}
                  className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-3.5"
                >
                  <div className="flex items-start justify-between gap-2">
                    <div className="min-w-0">
                      <p className="truncate text-sm font-bold">{rec.shelterName}</p>
                      <p className="text-xs text-[var(--sagip-muted)]">
                        {rec.donorName} · {DONATION_CHANNEL_LABEL[safeDonationChannel(rec.channel)]}
                      </p>
                    </div>
                    <span className="tabular-nums shrink-0 text-sm font-bold text-[var(--sagip-primary)]">
                      {rec.amountPhp > 0 ? `₱${rec.amountPhp.toLocaleString()}` : 'In-Kind'}
                    </span>
                  </div>
                  <p className="mt-1.5 text-xs text-[var(--sagip-on-bg)]/90">{rec.purpose}</p>
                  <div className="mt-2 flex items-center justify-between gap-2">
                    <span className="inline-flex items-center gap-1 text-[10px] font-semibold text-[var(--sagip-muted)]">
                      <Receipt className="h-3 w-3" />
                      Ref: {rec.referenceCode}
                    </span>
                    <StatusBadge
                      label={rec.status === 'VERIFIED' ? 'Verified' : 'Pledged'}
                      tone={rec.status === 'VERIFIED' ? 'primary' : 'tertiary'}
                    />
                  </div>
                </div>
              ))
            )}
          </div>

          <AddDonationDialog
            open={dialogOpen}
            defaultDonorName={displayName}
            onClose={() => setDialogOpen(false)}
            onSubmit={onSubmitDonation}
          />
        </>
      ) : (
        <VolunteerScreen
          shifts={shifts}
          shiftSignups={shiftSignups}
          pantries={pantries}
          pantryPledges={pantryPledges}
          onJoinShift={onJoinShift}
          onLeaveShift={onLeaveShift}
          onPledgePantry={onPledgePantry}
        />
      )}
    </div>
  );
}

function AddDonationDialog({
  open,
  defaultDonorName,
  onClose,
  onSubmit,
}: {
  open: boolean;
  defaultDonorName: string;
  onClose: () => void;
  onSubmit: (input: {
    donorName: string;
    shelterName: string;
    channel: DonationChannel;
    amountPhp: number;
    purpose: string;
    referenceCode: string;
  }) => Promise<void>;
}) {
  const [donorName, setDonorName] = useState(defaultDonorName);
  const [shelterName, setShelterName] = useState('SagipPaws Emergency Vet Fund');
  const [channel, setChannel] = useState<DonationChannel>(DonationChannel.GCASH);
  const [amountPhp, setAmountPhp] = useState('500');
  const [purpose, setPurpose] = useState('');
  const [referenceCode, setReferenceCode] = useState('');
  const [saving, setSaving] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!shelterName.trim() || !purpose.trim() || !referenceCode.trim()) return;
    setSaving(true);
    try {
      await onSubmit({
        donorName: donorName.trim() || 'Anonymous Donor',
        shelterName,
        channel,
        amountPhp: channel === DonationChannel.IN_KIND ? 0 : Number(amountPhp) || 0,
        purpose,
        referenceCode,
      });
      setPurpose('');
      setReferenceCode('');
      onClose();
    } finally {
      setSaving(false);
    }
  };

  return (
    <ModalDialog
      open={open}
      onClose={onClose}
      title="Log Donation Pledge"
      subtitle="Recorded publicly in the transparency ledger"
    >
      <form onSubmit={handleSubmit} className="space-y-3">
        <input
          value={donorName}
          onChange={(e) => setDonorName(e.target.value)}
          placeholder="Donor name (or Anonymous)"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        />
        <input
          required
          value={shelterName}
          onChange={(e) => setShelterName(e.target.value)}
          placeholder="Shelter or rescue fund"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        />
        <div className="grid grid-cols-2 gap-1.5">
          {Object.values(DonationChannel).map((ch) => (
            <button
              key={ch}
              type="button"
              onClick={() => setChannel(ch)}
              className={`min-h-9 rounded-xl border text-xs font-semibold ${
                channel === ch
                  ? 'border-[var(--sagip-primary)] bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]'
                  : 'border-[var(--sagip-outline-variant)]'
              }`}
            >
              {DONATION_CHANNEL_LABEL[ch]}
            </button>
          ))}
        </div>
        {channel !== DonationChannel.IN_KIND && (
          <input
            type="number"
            min={0}
            value={amountPhp}
            onChange={(e) => setAmountPhp(e.target.value)}
            placeholder="Amount (PHP)"
            className="tabular-nums min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
          />
        )}
        <input
          required
          value={purpose}
          onChange={(e) => setPurpose(e.target.value)}
          placeholder="Purpose (e.g. Kapon transport, anti-rabies)"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        />
        <input
          required
          value={referenceCode}
          onChange={(e) => setReferenceCode(e.target.value)}
          placeholder="Reference / receipt code"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        />
        <button
          type="submit"
          disabled={saving}
          className="min-h-11 w-full rounded-xl bg-[var(--sagip-primary)] text-xs font-bold text-[var(--sagip-on-primary)]"
        >
          {saving ? 'Logging…' : 'Submit Pledge Receipt'}
        </button>
      </form>
    </ModalDialog>
  );
}
