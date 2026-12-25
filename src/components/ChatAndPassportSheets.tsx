import React, { useEffect, useState } from 'react';
import { CheckCheck, Plus, Send, Stethoscope } from 'lucide-react';
import { DirectoryData } from '../data/directoryData';
import {
  ANIMAL_SPECIES_LABEL,
  AnimalSpecies,
  MEDICAL_RECORD_TYPE_LABEL,
  MedicalRecordType,
  safeMedicalRecordType,
  type AnimalProfile,
  type ChatMessage,
  type MedicalRecord,
} from '../data/models';
import { BottomSheet, ModalDialog, StatusBadge } from './CommonComponents';

export function LiveChatSheet({
  open,
  onClose,
  currentUserId,
  messages,
  onSendMessage,
  onMarkRead,
  initialThread = 'community-help',
}: {
  open: boolean;
  onClose: () => void;
  currentUserId: string;
  messages: ChatMessage[];
  onSendMessage: (threadKey: string, text: string) => Promise<void>;
  onMarkRead: (messageId: string) => void;
  initialThread?: string;
}) {
  const [threadKey, setThreadKey] = useState(initialThread);
  const [draft, setDraft] = useState('');
  const [sending, setSending] = useState(false);

  useEffect(() => {
    setThreadKey(initialThread);
  }, [initialThread]);

  const visibleMessages = messages.filter((m) =>
    threadKey === 'all' ? true : m.threadKey === threadKey || messages.length <= 12,
  );

  useEffect(() => {
    if (!open) return;
    visibleMessages.forEach((m) => {
      if (m.senderId !== currentUserId && !m.messageRead) {
        onMarkRead(m.id);
      }
    });
  }, [open, visibleMessages, currentUserId, onMarkRead]);

  const handleSend = async (textToSend?: string) => {
    const clean = (textToSend ?? draft).trim();
    if (!clean) return;
    setSending(true);
    try {
      await onSendMessage(threadKey, clean);
      if (!textToSend) setDraft('');
    } finally {
      setSending(false);
    }
  };

  return (
    <BottomSheet
      open={open}
      onClose={onClose}
      title="Live Messages"
      subtitle={`Thread: ${threadKey}`}
    >
      <div className="flex flex-col gap-3">
        <div className="flex gap-1.5 overflow-x-auto pb-1 no-scrollbar">
          {DirectoryData.quickChatReplies.map((reply) => (
            <button
              key={reply}
              type="button"
              onClick={() => void handleSend(reply)}
              className="shrink-0 rounded-full border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 py-1.5 text-[11px] font-medium text-[var(--sagip-on-bg)] transition active:scale-95"
            >
              {reply}
            </button>
          ))}
        </div>

        <div className="max-h-72 min-h-40 space-y-2 overflow-y-auto rounded-2xl bg-[var(--sagip-surface-low)] p-3">
          {visibleMessages.length === 0 ? (
            <p className="py-10 text-center text-xs text-[var(--sagip-muted)]">
              No messages yet. Send a quick Taglish update or question below.
            </p>
          ) : (
            visibleMessages.map((msg) => {
              const mine = msg.senderId === currentUserId;
              return (
                <div
                  key={msg.id}
                  className={`flex flex-col ${mine ? 'items-end' : 'items-start'}`}
                >
                  <div
                    className={`max-w-[85%] rounded-2xl px-3.5 py-2 text-xs leading-relaxed ${
                      mine
                        ? 'bg-[var(--sagip-primary)] text-[var(--sagip-on-primary)]'
                        : 'border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] text-[var(--sagip-on-bg)]'
                    }`}
                  >
                    {!mine && (
                      <p className="mb-0.5 text-[10px] font-bold opacity-75">{msg.senderName}</p>
                    )}
                    <p>{msg.text}</p>
                    {mine && (
                      <div className="mt-1 flex justify-end">
                        <CheckCheck
                          className={`h-3.5 w-3.5 ${msg.messageRead ? 'opacity-100' : 'opacity-50'}`}
                        />
                      </div>
                    )}
                  </div>
                </div>
              );
            })
          )}
        </div>

        <form
          onSubmit={(e) => {
            e.preventDefault();
            void handleSend();
          }}
          className="flex items-center gap-2"
        >
          <input
            type="text"
            value={draft}
            onChange={(e) => setDraft(e.target.value)}
            maxLength={600}
            placeholder="Write a message…"
            className="min-h-11 flex-1 rounded-2xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3.5 text-sm outline-none focus:border-[var(--sagip-primary)]"
          />
          <button
            type="submit"
            disabled={sending || !draft.trim()}
            aria-label="Send message"
            className="flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl bg-[var(--sagip-primary)] text-[var(--sagip-on-primary)] disabled:opacity-50"
          >
            <Send className="h-4 w-4" />
          </button>
        </form>
      </div>
    </BottomSheet>
  );
}

export function MedicalPassportSheet({
  open,
  onClose,
  animal,
  records,
  onAddRecord,
}: {
  open: boolean;
  onClose: () => void;
  animal: AnimalProfile | null;
  records: MedicalRecord[];
  onAddRecord: (input: {
    animalId: string;
    animalName: string;
    recordType: MedicalRecordType;
    title: string;
    vetClinic: string;
    dateLabel: string;
    costPhp: number;
    notes?: string;
  }) => Promise<void>;
}) {
  const [adding, setAdding] = useState(false);
  const [recordType, setRecordType] = useState<MedicalRecordType>(MedicalRecordType.ANTI_RABIES);
  const [title, setTitle] = useState('');
  const [vetClinic, setVetClinic] = useState('');
  const [dateLabel, setDateLabel] = useState('');
  const [costPhp, setCostPhp] = useState('');
  const [notes, setNotes] = useState('');
  const [saving, setSaving] = useState(false);

  if (!animal) return null;
  const petRecords = records.filter(
    (r) => r.animalId === animal.id || r.animalName.toLowerCase() === animal.name.toLowerCase(),
  );

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim() || !vetClinic.trim() || !dateLabel.trim()) return;
    setSaving(true);
    try {
      await onAddRecord({
        animalId: animal.id,
        animalName: animal.name,
        recordType,
        title,
        vetClinic,
        dateLabel,
        costPhp: Number(costPhp) || 0,
        notes,
      });
      setTitle('');
      setVetClinic('');
      setDateLabel('');
      setCostPhp('');
      setNotes('');
      setAdding(false);
    } finally {
      setSaving(false);
    }
  };

  return (
    <BottomSheet
      open={open}
      onClose={onClose}
      title={`${animal.name}'s Medical Passport`}
      subtitle={`${ANIMAL_SPECIES_LABEL[animal.species as AnimalSpecies] ?? animal.species} · ${animal.shelterName}`}
    >
      <div className="space-y-3">
        <div className="flex items-center justify-between">
          <p className="text-xs font-semibold text-[var(--sagip-muted)]">
            {petRecords.length} logged record{petRecords.length === 1 ? '' : 's'}
          </p>
          <button
            type="button"
            onClick={() => setAdding((v) => !v)}
            className="inline-flex min-h-9 items-center gap-1 rounded-xl bg-[var(--sagip-primary-container)] px-3 py-1 text-xs font-semibold text-[var(--sagip-on-primary-container)]"
          >
            <Plus className="h-3.5 w-3.5" />
            {adding ? 'Hide Form' : 'Add Record'}
          </button>
        </div>

        {adding && (
          <form
            onSubmit={handleSave}
            className="space-y-2.5 rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-3.5"
          >
            <div className="flex flex-wrap gap-1.5">
              {Object.values(MedicalRecordType).map((type) => (
                <button
                  key={type}
                  type="button"
                  onClick={() => setRecordType(type)}
                  className={`rounded-lg px-2.5 py-1 text-[11px] font-semibold ${
                    recordType === type
                      ? 'bg-[var(--sagip-primary)] text-[var(--sagip-on-primary)]'
                      : 'bg-[var(--sagip-surface-container)] text-[var(--sagip-on-bg)]'
                  }`}
                >
                  {MEDICAL_RECORD_TYPE_LABEL[type]}
                </button>
              ))}
            </div>
            <input
              required
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="Title (e.g. Annual Anti-Rabies Shot)"
              className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-bg)] px-3 text-xs"
            />
            <input
              required
              value={vetClinic}
              onChange={(e) => setVetClinic(e.target.value)}
              placeholder="Vet clinic / LGU office"
              className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-bg)] px-3 text-xs"
            />
            <div className="grid grid-cols-2 gap-2">
              <input
                required
                value={dateLabel}
                onChange={(e) => setDateLabel(e.target.value)}
                placeholder="Date (e.g. Feb 2026)"
                className="min-h-10 rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-bg)] px-3 text-xs"
              />
              <input
                type="number"
                min={0}
                value={costPhp}
                onChange={(e) => setCostPhp(e.target.value)}
                placeholder="Cost PHP (0 = Free)"
                className="tabular-nums min-h-10 rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-bg)] px-3 text-xs"
              />
            </div>
            <input
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
              placeholder="Optional vet notes"
              className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-bg)] px-3 text-xs"
            />
            <button
              type="submit"
              disabled={saving}
              className="min-h-10 w-full rounded-xl bg-[var(--sagip-primary)] text-xs font-semibold text-[var(--sagip-on-primary)]"
            >
              {saving ? 'Saving…' : 'Save Medical Record'}
            </button>
          </form>
        )}

        {petRecords.length === 0 ? (
          <div className="rounded-2xl bg-[var(--sagip-surface-low)] p-6 text-center text-xs text-[var(--sagip-muted)]">
            <Stethoscope className="mx-auto mb-2 h-6 w-6 text-[var(--sagip-primary)]" />
            No medical passport entries yet for {animal.name}.
          </div>
        ) : (
          <div className="space-y-2.5">
            {petRecords.map((rec) => (
              <div
                key={rec.id}
                className="rounded-2xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-3.5"
              >
                <div className="flex items-start justify-between gap-2">
                  <StatusBadge
                    label={MEDICAL_RECORD_TYPE_LABEL[safeMedicalRecordType(rec.recordType)]}
                    tone="primary"
                  />
                  <span className="tabular-nums text-xs font-bold text-[var(--sagip-on-bg)]">
                    {rec.costPhp > 0 ? `₱${rec.costPhp.toLocaleString()}` : 'Free / LGU'}
                  </span>
                </div>
                <p className="mt-1.5 text-sm font-bold text-[var(--sagip-on-bg)]">{rec.title}</p>
                <p className="text-xs text-[var(--sagip-muted)]">
                  {rec.vetClinic} · {rec.dateLabel}
                </p>
                {rec.notes && (
                  <p className="mt-1 text-xs text-[var(--sagip-on-bg)]/80">{rec.notes}</p>
                )}
              </div>
            ))}
          </div>
        )}
      </div>
    </BottomSheet>
  );
}

export function AddLostFoundDialog({
  open,
  onClose,
  onSubmit,
}: {
  open: boolean;
  onClose: () => void;
  onSubmit: (input: {
    postType: 'LOST' | 'FOUND';
    species: AnimalSpecies;
    petName: string;
    region?: string;
    city: string;
    barangay: string;
    description: string;
    contactHint: string;
  }) => Promise<void>;
}) {
  const [postType, setPostType] = useState<'LOST' | 'FOUND'>('LOST');
  const [species, setSpecies] = useState<AnimalSpecies>(AnimalSpecies.ASPIN);
  const [petName, setPetName] = useState('');
  const [region, setRegion] = useState(DirectoryData.phRegions[0]);
  const [city, setCity] = useState('');
  const [barangay, setBarangay] = useState('');
  const [description, setDescription] = useState('');
  const [contactHint, setContactHint] = useState('');
  const [saving, setSaving] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!petName.trim() || !city.trim() || !barangay.trim() || !description.trim()) return;
    setSaving(true);
    try {
      await onSubmit({
        postType,
        species,
        petName,
        region,
        city,
        barangay,
        description,
        contactHint: contactHint.trim() || 'Message via SagipPaws Live Chat',
      });
      setPetName('');
      setCity('');
      setBarangay('');
      setDescription('');
      setContactHint('');
      onClose();
    } finally {
      setSaving(false);
    }
  };

  return (
    <ModalDialog
      open={open}
      onClose={onClose}
      title="Post Lost or Found Pet"
      subtitle="Shared with nearby barangay volunteers"
    >
      <form onSubmit={handleSubmit} className="space-y-3">
        <div className="grid grid-cols-2 gap-2 rounded-2xl bg-[var(--sagip-surface-container)] p-1">
          {(['LOST', 'FOUND'] as const).map((t) => (
            <button
              key={t}
              type="button"
              onClick={() => setPostType(t)}
              className={`min-h-9 rounded-xl text-xs font-bold ${
                postType === t
                  ? 'bg-[var(--sagip-surface-card)] text-[var(--sagip-primary)] shadow-sm'
                  : 'text-[var(--sagip-muted)]'
              }`}
            >
              {t === 'LOST' ? 'Lost Pet' : 'Found Pet'}
            </button>
          ))}
        </div>

        <div className="flex gap-1.5">
          {Object.values(AnimalSpecies).map((sp) => (
            <button
              key={sp}
              type="button"
              onClick={() => setSpecies(sp)}
              className={`flex-1 rounded-xl border py-2 text-xs font-semibold ${
                species === sp
                  ? 'border-[var(--sagip-primary)] bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]'
                  : 'border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)]'
              }`}
            >
              {ANIMAL_SPECIES_LABEL[sp]}
            </button>
          ))}
        </div>

        <input
          required
          value={petName}
          onChange={(e) => setPetName(e.target.value)}
          placeholder="Pet name or collar description"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-sm"
        />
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
        <textarea
          required
          rows={3}
          value={description}
          onChange={(e) => setDescription(e.target.value)}
          placeholder="Markings, collar color, last seen landmark…"
          className="w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 py-2 text-xs"
        />
        <input
          value={contactHint}
          onChange={(e) => setContactHint(e.target.value)}
          placeholder="Safe contact hint (avoid public phone)"
          className="min-h-10 w-full rounded-xl border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-3 text-xs"
        />
        <button
          type="submit"
          disabled={saving}
          className="min-h-11 w-full rounded-xl bg-[var(--sagip-primary)] text-xs font-semibold text-[var(--sagip-on-primary)]"
        >
          {saving ? 'Posting…' : 'Publish Lost & Found Post'}
        </button>
      </form>
    </ModalDialog>
  );
}
