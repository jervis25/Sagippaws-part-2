import React, { useState } from 'react';
import { Calendar, HeartHandshake, MapPin, PackageCheck, Users } from 'lucide-react';
import {
  BottomSheet,
  EmptyStateCard,
  PANTRY_HERO_SRC,
  StatusBadge,
  VerifiedShelterBadge,
} from '../components/CommonComponents';
import {
  SHIFT_CATEGORY_LABEL,
  safeShiftCategory,
  type CommunityPantry,
  type PantryPledge,
  type ShiftSignup,
  type VolunteerShift,
} from '../data/models';

export function VolunteerScreen({
  shifts,
  shiftSignups,
  pantries,
  pantryPledges,
  onJoinShift,
  onLeaveShift,
  onPledgePantry,
}: {
  shifts: VolunteerShift[];
  shiftSignups: ShiftSignup[];
  pantries: CommunityPantry[];
  pantryPledges: PantryPledge[];
  onJoinShift: (shift: VolunteerShift) => Promise<void>;
  onLeaveShift: (shiftId: string) => Promise<void>;
  onPledgePantry: (pantry: CommunityPantry, itemSummary: string, quantityLabel: string) => Promise<void>;
}) {
  const [segment, setSegment] = useState<'SHIFTS' | 'PANTRIES'>('SHIFTS');
  const [pledgeTarget, setPledgeTarget] = useState<CommunityPantry | null>(null);
  const signedUpIds = new Set(shiftSignups.map((s) => s.shiftId));

  return (
    <div className="space-y-4">
      {/* Bayanihan Hero */}
      <div className="relative overflow-hidden rounded-[26px] bg-[#144D3D] text-white">
        <img
          src={PANTRY_HERO_SRC}
          alt="Bayanihan volunteers and pantry"
          className="h-36 w-full object-cover opacity-50"
        />
        <div className="absolute inset-0 flex flex-col justify-end bg-gradient-to-t from-[#0D382C] via-[#144D3D]/60 to-transparent p-4">
          <p className="text-[11px] font-semibold uppercase tracking-wider text-[#CBEADB]">
            Bayanihan Hub
          </p>
          <h2 className="font-display text-xl font-bold leading-tight">
            Lend a hand or share kibble
          </h2>
          <p className="tabular-nums mt-0.5 text-xs text-[#E2EFE8]">
            {shiftSignups.length} joined shift{shiftSignups.length === 1 ? '' : 's'} ·{' '}
            {pantryPledges.length} pantry pledge{pantryPledges.length === 1 ? '' : 's'}
          </p>
        </div>
      </div>

      <div className="grid grid-cols-2 gap-1.5 rounded-2xl bg-[var(--sagip-surface-container)] p-1">
        <button
          type="button"
          onClick={() => setSegment('SHIFTS')}
          className={`min-h-9 rounded-xl text-xs font-bold ${
            segment === 'SHIFTS'
              ? 'bg-[var(--sagip-surface-card)] text-[var(--sagip-primary)] shadow-sm'
              : 'text-[var(--sagip-muted)]'
          }`}
        >
          Volunteer Shifts
        </button>
        <button
          type="button"
          onClick={() => setSegment('PANTRIES')}
          className={`min-h-9 rounded-xl text-xs font-bold ${
            segment === 'PANTRIES'
              ? 'bg-[var(--sagip-surface-card)] text-[var(--sagip-primary)] shadow-sm'
              : 'text-[var(--sagip-muted)]'
          }`}
        >
          Pet Pantries
        </button>
      </div>

      {segment === 'SHIFTS' ? (
        shifts.length === 0 ? (
          <EmptyStateCard
            icon={<Users className="h-6 w-6" />}
            title="No volunteer shifts open"
            subtitle="Check back soon for feeding drives, vaccination days, and transport runs."
          />
        ) : (
          <div className="space-y-3">
            {shifts.map((shift) => {
              const joined = signedUpIds.has(shift.id);
              const pct = Math.min(
                100,
                Math.round((shift.filledSlots / Math.max(1, shift.maxSlots)) * 100),
              );
              const isFull = shift.filledSlots >= shift.maxSlots && !joined;
              return (
                <div
                  key={shift.id}
                  className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4"
                >
                  <div className="flex items-start justify-between gap-2">
                    <StatusBadge
                      label={SHIFT_CATEGORY_LABEL[safeShiftCategory(shift.category)]}
                      tone="primary"
                    />
                    {shift.shelterVerified && <VerifiedShelterBadge />}
                  </div>
                  <h3 className="mt-2 font-display text-base font-bold">{shift.title}</h3>
                  <p className="text-xs font-semibold text-[var(--sagip-muted)]">
                    {shift.shelterName}
                  </p>
                  <div className="mt-2 flex flex-wrap gap-x-4 gap-y-1 text-xs text-[var(--sagip-muted)]">
                    <span className="inline-flex items-center gap-1">
                      <Calendar className="h-3.5 w-3.5" />
                      {shift.scheduleLabel}
                    </span>
                    <span className="inline-flex items-center gap-1">
                      <MapPin className="h-3.5 w-3.5" />
                      {shift.barangay}, {shift.city}
                    </span>
                  </div>

                  <div className="mt-3">
                    <div className="flex justify-between text-[11px] font-semibold">
                      <span>Slots Filled</span>
                      <span className="tabular-nums">
                        {shift.filledSlots} / {shift.maxSlots}
                      </span>
                    </div>
                    <div className="mt-1 h-2 w-full overflow-hidden rounded-full bg-[var(--sagip-surface-container)]">
                      <div
                        style={{ width: `${pct}%` }}
                        className="h-full rounded-full bg-[var(--sagip-primary)] transition-all"
                      />
                    </div>
                  </div>

                  <button
                    type="button"
                    disabled={isFull}
                    onClick={() =>
                      joined ? void onLeaveShift(shift.id) : void onJoinShift(shift)
                    }
                    className={`mt-3 min-h-10 w-full rounded-xl text-xs font-bold transition ${
                      joined
                        ? 'border border-[var(--sagip-outline)] bg-[var(--sagip-surface-low)] text-[var(--sagip-on-bg)]'
                        : 'bg-[var(--sagip-primary)] text-[var(--sagip-on-primary)] disabled:opacity-50'
                    }`}
                  >
                    {joined ? 'Leave Shift' : isFull ? 'Shift Full' : 'Join Shift'}
                  </button>
                </div>
              );
            })}
          </div>
        )
      ) : pantries.length === 0 ? (
        <EmptyStateCard
          icon={<PackageCheck className="h-6 w-6" />}
          title="No pet pantries listed"
          subtitle="Community supply drop-offs will appear here."
        />
      ) : (
        <div className="space-y-3">
          {pantries.map((pantry) => (
            <div
              key={pantry.id}
              className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-4"
            >
              <div className="flex items-start justify-between gap-2">
                <h3 className="font-display text-base font-bold">{pantry.name}</h3>
                {pantry.pantryVerified && <VerifiedShelterBadge />}
              </div>
              <p className="mt-0.5 flex items-center gap-1 text-xs text-[var(--sagip-muted)]">
                <MapPin className="h-3.5 w-3.5" />
                {pantry.barangay}, {pantry.city} · {pantry.scheduleLabel}
              </p>
              <p className="mt-2 rounded-xl bg-[var(--sagip-surface-low)] px-3 py-2 text-xs">
                <span className="font-bold">Needed:</span> {pantry.neededItems}
              </p>
              <div className="mt-3">
                <div className="flex justify-between text-[11px] font-semibold">
                  <span>Stock Level</span>
                  <span className="tabular-nums">
                    {pantry.stockPercent}% · {pantry.pledgeCount} pledges
                  </span>
                </div>
                <div className="mt-1 h-2 w-full overflow-hidden rounded-full bg-[var(--sagip-surface-container)]">
                  <div
                    style={{ width: `${Math.min(100, pantry.stockPercent)}%` }}
                    className={`h-full rounded-full ${
                      pantry.stockPercent < 40
                        ? 'bg-[var(--sagip-secondary)]'
                        : 'bg-[var(--sagip-primary)]'
                    }`}
                  />
                </div>
              </div>
              <button
                type="button"
                onClick={() => setPledgeTarget(pantry)}
                className="mt-3 inline-flex min-h-10 w-full items-center justify-center gap-1.5 rounded-xl bg-[var(--sagip-primary)] text-xs font-bold text-[var(--sagip-on-primary)]"
              >
                <HeartHandshake className="h-4 w-4" />
                Pledge Supplies
              </button>
            </div>
          ))}
        </div>
      )}

      <PledgeSuppliesSheet
        pantry={pledgeTarget}
        onClose={() => setPledgeTarget(null)}
        onSubmit={onPledgePantry}
      />
    </div>
  );
}

function PledgeSuppliesSheet({
  pantry,
  onClose,
  onSubmit,
}: {
  pantry: CommunityPantry | null;
  onClose: () => void;
  onSubmit: (pantry: CommunityPantry, itemSummary: string, quantityLabel: string) => Promise<void>;
}) {
  const [itemSummary, setItemSummary] = useState('');
  const [quantityLabel, setQuantityLabel] = useState('');
  const [saving, setSaving] = useState(false);

  if (!pantry) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!itemSummary.trim() || !quantityLabel.trim()) return;
    setSaving(true);
    try {
      await onSubmit(pantry, itemSummary, quantityLabel);
      setItemSummary('');
      setQuantityLabel('');
      onClose();
    } finally {
      setSaving(false);
    }
  };

  return (
    <BottomSheet
      open={Boolean(pantry)}
      onClose={onClose}
      title={`Pledge to ${pantry.name}`}
      subtitle={`Suggested: ${pantry.neededItems}`}
    >
      <form onSubmit={handleSubmit} className="space-y-3">
        <input
          required
          value={itemSummary}
          onChange={(e) => setItemSummary(e.target.value)}
          placeholder="Item (e.g. Dry dog kibble, canned cat food)"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        />
        <input
          required
          value={quantityLabel}
          onChange={(e) => setQuantityLabel(e.target.value)}
          placeholder="Quantity (e.g. 2 bags / 6 cans)"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        />
        <button
          type="submit"
          disabled={saving}
          className="min-h-11 w-full rounded-xl bg-[var(--sagip-primary)] text-xs font-bold text-[var(--sagip-on-primary)]"
        >
          {saving ? 'Recording Pledge…' : 'Confirm Supply Pledge'}
        </button>
      </form>
    </BottomSheet>
  );
}
