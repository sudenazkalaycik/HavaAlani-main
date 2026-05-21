export default function Header() {
  return (
    <header className="relative overflow-hidden border-b border-slate-800">
      <div className="absolute inset-0 bg-gradient-to-r from-blue-950 via-slate-900 to-blue-950" />
      <div className="absolute inset-0 opacity-20 [background-image:radial-gradient(circle_at_30%_50%,#0ea5e9_0,transparent_40%),radial-gradient(circle_at_70%_50%,#1d4ed8_0,transparent_40%)]" />

      <div className="relative max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-14 lg:py-20">
        <div className="flex items-center gap-3 mb-4">
          <PlaneIcon className="w-7 h-7 text-sky-400" />
          <span className="uppercase tracking-[0.3em] text-xs text-sky-300/80">
            Havalimani Yonetim Sistemi
          </span>
        </div>

        <h1 className="text-4xl sm:text-5xl lg:text-6xl font-semibold tracking-tight text-white">
          Ucuslarinizi <span className="text-sky-400">tek panelden</span> yonetin.
        </h1>

        <p className="mt-4 max-w-2xl text-base sm:text-lg text-slate-300">
          Bilet alma, check-in ve rezervasyon islemlerinizi Facade kalibinin
          temiz arayuzuyle gerceklestirin. Ucus durum bildirimleri canli olarak
          Observer ekraninda goruntulenir.
        </p>

        <div className="mt-8 flex flex-wrap gap-3 text-xs">
          <Pill>Facade Pattern</Pill>
          <Pill>Observer Pattern</Pill>
          <Pill>Factory Method</Pill>
        </div>
      </div>
    </header>
  );
}

function Pill({ children }: { children: React.ReactNode }) {
  return (
    <span className="px-3 py-1 rounded-full border border-sky-500/30 bg-sky-500/10 text-sky-200">
      {children}
    </span>
  );
}

function PlaneIcon({ className }: { className?: string }) {
  return (
    <svg viewBox="0 0 24 24" fill="currentColor" className={className}>
      <path d="M21 16v-2l-8-5V3.5a1.5 1.5 0 0 0-3 0V9l-8 5v2l8-2.5V19l-2 1.5V22l3.5-1 3.5 1v-1.5L13 19v-5.5z" />
    </svg>
  );
}
