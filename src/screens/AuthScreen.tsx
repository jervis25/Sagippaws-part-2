import { ArrowRight, HeartHandshake, Phone, ShieldCheck, Siren } from 'lucide-react';
import { APP_EMBLEM_SRC, HERO_SANCTUARY_SRC } from '../components/CommonComponents';

export function AuthScreen({
  isBusy,
  errorMessage,
  onSignIn,
  onOpenEmergencyHotlines,
}: {
  isBusy: boolean;
  errorMessage: string | null;
  onSignIn: () => void;
  onOpenEmergencyHotlines: () => void;
}) {
  return (
    <div className="relative flex min-h-[100dvh] flex-col overflow-hidden bg-[#0D2F26] text-white">
      <img
        src={HERO_SANCTUARY_SRC}
        alt="SagipPaws Philippine animal sanctuary"
        className="absolute inset-0 h-full w-full object-cover opacity-55"
      />
      <div className="absolute inset-0 bg-gradient-to-b from-[#0A261E]/70 via-[#0E382D]/82 to-[#091F19]/96" />

      <div className="pt-safe pb-safe relative z-10 mx-auto flex w-full max-w-md flex-1 flex-col justify-between px-6 py-8">
        <div className="flex items-center gap-3">
          <img
            src={APP_EMBLEM_SRC}
            alt="SagipPaws emblem"
            className="h-12 w-12 rounded-2xl border border-white/25 object-cover shadow-lg"
          />
          <div>
            <h1 className="font-display text-2xl font-bold tracking-tight">SagipPaws</h1>
            <p className="text-xs font-medium text-[#CBEADB]">
              Philippine Community Rescue Network
            </p>
          </div>
        </div>

        <div className="my-8 space-y-5">
          <div>
            <h2 className="font-display text-[32px] font-bold leading-[1.12] tracking-tight">
              Every Aspin & Puspin deserves a safe barangay.
            </h2>
            <p className="mt-3 text-sm leading-relaxed text-[#E2EFE8]">
              Coordinate real-time stray rescues, track adoptions, join shelter feeding shifts, and
              protect community animal welfare under RA 8485 & RA 10173.
            </p>
          </div>

          <div className="grid gap-2.5">
            <div className="flex items-center gap-3 rounded-2xl border border-white/15 bg-white/10 px-3.5 py-2.5 backdrop-blur-sm">
              <Siren className="h-4.5 w-4.5 shrink-0 text-[#FFB59A]" />
              <span className="text-xs font-medium">Real-time stray dispatch & Vet Map</span>
            </div>
            <div className="flex items-center gap-3 rounded-2xl border border-white/15 bg-white/10 px-3.5 py-2.5 backdrop-blur-sm">
              <HeartHandshake className="h-4.5 w-4.5 shrink-0 text-[#8CD6B9]" />
              <span className="text-xs font-medium">Verified adoption & Bayanihan pantries</span>
            </div>
            <div className="flex items-center gap-3 rounded-2xl border border-white/15 bg-white/10 px-3.5 py-2.5 backdrop-blur-sm">
              <ShieldCheck className="h-4.5 w-4.5 shrink-0 text-[#F6C26B]" />
              <span className="text-xs font-medium">RA 10173 privacy-blurred locations</span>
            </div>
          </div>
        </div>

        <div className="space-y-3">
          {errorMessage && (
            <div className="rounded-2xl bg-[#B3261E]/90 px-4 py-2.5 text-xs font-medium text-white">
              {errorMessage}
            </div>
          )}

          <button
            type="button"
            onClick={onSignIn}
            disabled={isBusy}
            className="flex min-h-13 w-full items-center justify-center gap-2.5 rounded-2xl bg-white px-5 py-3.5 text-sm font-bold text-[#144D3D] shadow-lg transition active:scale-[0.98] disabled:opacity-70"
          >
            {isBusy ? (
              <span>Signing in…</span>
            ) : (
              <>
                <span>Continue with Google</span>
                <ArrowRight className="h-4 w-4" />
              </>
            )}
          </button>

          <button
            type="button"
            onClick={onOpenEmergencyHotlines}
            className="flex min-h-11 w-full items-center justify-center gap-2 rounded-2xl border border-white/25 bg-white/10 px-4 py-2.5 text-xs font-semibold text-white backdrop-blur-sm transition active:scale-[0.98]"
          >
            <Phone className="h-4 w-4 text-[#FFB59A]" />
            <span>Emergency Animal Hotlines (Offline)</span>
          </button>

          <p className="pt-1 text-center text-[11px] text-[#CBEADB]/75">
            Created & developed by Jervis Joseph Aquino
          </p>
        </div>
      </div>
    </div>
  );
}
