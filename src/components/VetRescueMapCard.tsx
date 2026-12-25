import { useState } from 'react';
import { ExternalLink, MapPin, ShieldCheck } from 'lucide-react';
import { DirectoryData } from '../data/directoryData';
import { RESCUE_URGENCY_LABEL, safeUrgency, type PartnerMapPin, type StrayReport } from '../data/models';
import { StatusBadge } from './CommonComponents';

export function VetRescueMapCard({
  strayReports,
  onSelectReport,
}: {
  strayReports: StrayReport[];
  onSelectReport?: (report: StrayReport) => void;
}) {
  const [selectedPin, setSelectedPin] = useState<PartnerMapPin>(DirectoryData.partnerMapPins[0]);
  const activeReports = strayReports.filter((r) => r.status !== 'AT_SHELTER').slice(0, 8);

  const projectLatLng = (lat: number, lng: number) => {
    const x = Math.min(0.88, Math.max(0.12, (lng - 120.9) / 0.25));
    const y = Math.min(0.86, Math.max(0.14, 1 - (lat - 14.48) / 0.24));
    return { xPct: Math.round(x * 100), yPct: Math.round(y * 100) };
  };

  return (
    <div className="space-y-3">
      <div className="overflow-hidden rounded-3xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)]">
        <div className="flex items-center justify-between border-b border-[var(--sagip-outline-variant)] px-4 py-2.5">
          <div>
            <p className="text-xs font-bold text-[var(--sagip-on-bg)]">Metro Manila Vet & Rescue Grid</p>
            <p className="text-[10px] text-[var(--sagip-muted)]">
              Blurred barangay grid (~1 km) · Tap pins for details
            </p>
          </div>
          <span className="inline-flex items-center gap-1 rounded-full bg-[var(--sagip-primary-container)] px-2 py-0.5 text-[10px] font-bold text-[var(--sagip-on-primary-container)]">
            <ShieldCheck className="h-3 w-3" />
            RA 10173
          </span>
        </div>

        <div className="relative h-64 w-full overflow-hidden bg-[#DCE8E1] dark:bg-[#172822]">
          <svg
            viewBox="0 0 400 260"
            className="h-full w-full"
            aria-label="Stylized Metro Manila rescue map"
          >
            {/* Manila Bay */}
            <path d="M0,0 L118,0 Q108,85 88,165 Q70,220 96,260 L0,260 Z" fill="#B6D5DC" className="dark:fill-[#1A353B]" />
            {/* Laguna de Bay */}
            <path d="M312,188 Q350,175 400,192 L400,260 L292,260 Q288,215 312,188 Z" fill="#B6D5DC" className="dark:fill-[#1A353B]" />
            {/* Land gridlines */}
            <g stroke="#B8CEC2" strokeWidth="1" strokeDasharray="3 4" className="dark:stroke-[#2A4238]">
              <line x1="120" y1="0" x2="120" y2="260" />
              <line x1="200" y1="0" x2="200" y2="260" />
              <line x1="280" y1="0" x2="280" y2="260" />
              <line x1="100" y1="65" x2="400" y2="65" />
              <line x1="100" y1="130" x2="400" y2="130" />
              <line x1="100" y1="195" x2="400" y2="195" />
            </g>
            {/* EDSA & C5 Corridors */}
            <path d="M170,24 Q205,95 212,140 Q218,185 202,245" fill="none" stroke="#FAF6F0" strokeWidth="4" strokeLinecap="round" className="dark:stroke-[#334B41]" />
            <path d="M268,26 Q292,98 286,158 Q282,195 256,245" fill="none" stroke="#EFE7DC" strokeWidth="3" strokeLinecap="round" className="dark:stroke-[#2B4037]" />
            <text x="16" y="138" fontSize="9" fill="#3C6B74" fontWeight="700" className="dark:fill-[#7BB2BE]">
              MANILA BAY
            </text>
            <text x="315" y="236" fontSize="8" fill="#3C6B74" fontWeight="700" className="dark:fill-[#7BB2BE]">
              LAGUNA DE BAY
            </text>
            <text x="192" y="128" fontSize="8" fill="#56605A" fontWeight="700" className="dark:fill-[#AAB8B0]">
              EDSA
            </text>
            <text x="292" y="124" fontSize="8" fill="#56605A" fontWeight="700" className="dark:fill-[#AAB8B0]">
              C5
            </text>
          </svg>

          {/* Blurred live stray markers */}
          {activeReports.map((report) => {
            const { xPct, yPct } = projectLatLng(report.approxLat || 14.6, report.approxLng || 121.02);
            const isCritical = safeUrgency(report.urgency) === 'CRITICAL';
            return (
              <button
                key={report.id}
                type="button"
                onClick={() => onSelectReport?.(report)}
                title={`${report.barangay}: ${RESCUE_URGENCY_LABEL[safeUrgency(report.urgency)]}`}
                style={{ left: `${xPct}%`, top: `${yPct}%` }}
                className={`absolute -translate-x-1/2 -translate-y-1/2 flex h-7 w-7 items-center justify-center rounded-full border-2 border-white/80 shadow-md transition active:scale-95 ${
                  isCritical ? 'bg-[#B3261E]/85' : 'bg-[#C85D38]/85'
                }`}
              >
                <span className="h-2.5 w-2.5 rounded-full bg-white" />
              </button>
            );
          })}

          {/* Partner pins */}
          {DirectoryData.partnerMapPins.map((pin) => {
            const active = selectedPin.id === pin.id;
            return (
              <button
                key={pin.id}
                type="button"
                onClick={() => setSelectedPin(pin)}
                style={{
                  left: `${Math.round(pin.xFraction * 100)}%`,
                  top: `${Math.round(pin.yFraction * 100)}%`,
                }}
                aria-label={pin.name}
                className={`absolute -translate-x-1/2 -translate-y-1/2 flex items-center justify-center rounded-full border-2 border-white shadow-md transition ${
                  active
                    ? 'z-20 h-9 w-9 bg-[var(--sagip-primary)] text-[var(--sagip-on-primary)] scale-110'
                    : 'z-10 h-7 w-7 bg-[#144D3D] text-white'
                }`}
              >
                <MapPin className="h-4 w-4" />
              </button>
            );
          })}
        </div>

        {/* Selected Pin Detail */}
        <div className="p-4">
          <div className="flex items-start justify-between gap-2">
            <div className="min-w-0">
              <StatusBadge label={selectedPin.category} tone="primary" />
              <h3 className="mt-1.5 font-display text-base font-bold text-[var(--sagip-on-bg)]">
                {selectedPin.name}
              </h3>
              <p className="text-xs font-medium text-[var(--sagip-muted)]">{selectedPin.address}</p>
            </div>
            <a
              href={`https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(`${selectedPin.name}, ${selectedPin.address}`)}`}
              target="_blank"
              rel="noopener noreferrer"
              className="inline-flex min-h-9 shrink-0 items-center gap-1 rounded-xl bg-[var(--sagip-primary-container)] px-3 py-1.5 text-xs font-semibold text-[var(--sagip-on-primary-container)]"
            >
              Maps
              <ExternalLink className="h-3 w-3" />
            </a>
          </div>
          <p className="mt-2 text-xs leading-relaxed text-[var(--sagip-on-bg)]/85">
            {selectedPin.details}
          </p>
        </div>
      </div>
    </div>
  );
}
