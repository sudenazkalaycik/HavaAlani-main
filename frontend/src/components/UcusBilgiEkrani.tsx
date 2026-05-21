import { useEffect, useState } from "react";
import type { Islem } from "../types";

const MOCK_UCUSLAR = ["TK1903", "TK2024", "TK1986", "PC2150", "AJ7741", "TK0815"];
const MOCK_DURUMLAR = [
  { ad: "Rotar Yapti", renk: "amber" },
  { ad: "Iptal Edildi", renk: "red" },
  { ad: "Zamaninda", renk: "emerald" },
  { ad: "Kapida", renk: "sky" },
  { ad: "Kapi Degisikligi", renk: "violet" },
] as const;

type Renk = (typeof MOCK_DURUMLAR)[number]["renk"];

const RENK_HARITASI: Record<Renk, string> = {
  amber: "bg-amber-500/10 text-amber-300 border-amber-500/30",
  red: "bg-red-500/10 text-red-300 border-red-500/30",
  emerald: "bg-emerald-500/10 text-emerald-300 border-emerald-500/30",
  sky: "bg-sky-500/10 text-sky-300 border-sky-500/30",
  violet: "bg-violet-500/10 text-violet-300 border-violet-500/30",
};

interface Bildirim {
  id: string;
  ucus: string;
  durum: string;
  renk: Renk;
  zaman: Date;
  sistem?: boolean;
}

function rastgele<T>(liste: readonly T[]): T {
  return liste[Math.floor(Math.random() * liste.length)];
}

function bildirimUret(): Bildirim {
  const ucus = rastgele(MOCK_UCUSLAR);
  const durum = rastgele(MOCK_DURUMLAR);
  return {
    id: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
    ucus,
    durum: durum.ad,
    renk: durum.renk,
    zaman: new Date(),
  };
}

interface Props {
  sonIslem: Islem | null;
}

export default function UcusBilgiEkrani({ sonIslem }: Props) {
  const [bildirimler, setBildirimler] = useState<Bildirim[]>(() => [
    bildirimUret(),
    bildirimUret(),
    bildirimUret(),
  ]);

  useEffect(() => {
    const id = setInterval(() => {
      setBildirimler((onceki) => [bildirimUret(), ...onceki].slice(0, 12));
    }, 4500);
    return () => clearInterval(id);
  }, []);

  useEffect(() => {
    if (!sonIslem) return;
    const yeni: Bildirim = {
      id: `islem-${Date.now()}`,
      ucus: sonIslem.ucusKodu || sonIslem.tip,
      durum: sonIslem.mesaj,
      renk: "sky",
      zaman: new Date(),
      sistem: true,
    };
    setBildirimler((onceki) => [yeni, ...onceki].slice(0, 12));
  }, [sonIslem]);

  return (
    <div className="rounded-2xl border border-slate-800 bg-slate-900/60 backdrop-blur-sm shadow-2xl shadow-blue-950/30 overflow-hidden">
      <div className="px-6 py-5 border-b border-slate-800 flex items-center justify-between bg-gradient-to-r from-slate-900 to-slate-950">
        <div>
          <h2 className="text-lg font-semibold text-white flex items-center gap-2">
            <CanliNokta />
            Ucus Bilgi Ekrani
          </h2>
          <p className="text-xs text-slate-500 mt-0.5">
            Observer kalibi ile canli bildirimler
          </p>
        </div>
        <span className="text-[11px] uppercase tracking-widest text-slate-500">
          Canli
        </span>
      </div>

      <ul className="max-h-[520px] overflow-y-auto divide-y divide-slate-800">
        {bildirimler.map((b) => (
          <li
            key={b.id}
            className="px-6 py-3 flex items-center gap-3 hover:bg-slate-800/30 transition-colors animate-[fadeIn_0.35s_ease-out]"
          >
            <div className="font-mono text-sm text-slate-300 w-20 shrink-0">
              {b.ucus}
            </div>
            <div
              className={[
                "text-xs px-2.5 py-1 rounded-full border font-medium",
                RENK_HARITASI[b.renk],
              ].join(" ")}
            >
              {b.durum}
            </div>
            <div className="ml-auto text-[11px] text-slate-500 font-mono">
              {b.zaman.toLocaleTimeString("tr-TR")}
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}

function CanliNokta() {
  return (
    <span className="relative flex w-2.5 h-2.5">
      <span className="absolute inline-flex h-full w-full rounded-full bg-emerald-400 opacity-75 animate-ping" />
      <span className="relative inline-flex rounded-full h-2.5 w-2.5 bg-emerald-400" />
    </span>
  );
}
