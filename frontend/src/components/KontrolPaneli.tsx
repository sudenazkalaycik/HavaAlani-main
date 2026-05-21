import { useState } from "react";
import BiletAlForm from "./forms/BiletAlForm";
import CheckInForm from "./forms/CheckInForm";
import RezervasyonForm from "./forms/RezervasyonForm";
import type { Islem } from "../types";

const SEKMELER = [
  { id: "bilet", baslik: "Bilet Al", aciklama: "Yeni ucus bileti olustur" },
  { id: "checkin", baslik: "Check-in", aciklama: "PNR ile check-in yap" },
  { id: "rezervasyon", baslik: "Rezervasyon", aciklama: "PNR ile rezervasyon" },
] as const;

type SekmeId = (typeof SEKMELER)[number]["id"];

interface Props {
  onIslemTamamlandi: (islem: Islem) => void;
}

export default function KontrolPaneli({ onIslemTamamlandi }: Props) {
  const [aktifSekme, setAktifSekme] = useState<SekmeId>("bilet");

  return (
    <div className="rounded-2xl border border-slate-800 bg-slate-900/60 backdrop-blur-sm shadow-2xl shadow-blue-950/30">
      <div className="px-6 pt-6">
        <h2 className="text-lg font-semibold text-white">Kontrol Paneli</h2>
        <p className="text-sm text-slate-400">
          Facade kalibi araciligiyla tum islemler tek noktadan yonetilir.
        </p>
      </div>

      <div className="px-6 mt-6">
        <div className="grid grid-cols-3 gap-2 p-1 rounded-xl bg-slate-950/60 border border-slate-800">
          {SEKMELER.map((sekme) => {
            const aktif = aktifSekme === sekme.id;
            return (
              <button
                key={sekme.id}
                onClick={() => setAktifSekme(sekme.id)}
                className={[
                  "px-3 py-2.5 rounded-lg text-sm font-medium transition-all text-left",
                  aktif
                    ? "bg-gradient-to-br from-sky-500 to-blue-600 text-white shadow-lg shadow-blue-900/40"
                    : "text-slate-300 hover:bg-slate-800/60",
                ].join(" ")}
              >
                <div className="font-semibold">{sekme.baslik}</div>
                <div
                  className={[
                    "text-[11px] mt-0.5",
                    aktif ? "text-sky-100/90" : "text-slate-500",
                  ].join(" ")}
                >
                  {sekme.aciklama}
                </div>
              </button>
            );
          })}
        </div>
      </div>

      <div className="p-6">
        {aktifSekme === "bilet" && (
          <BiletAlForm onIslemTamamlandi={onIslemTamamlandi} />
        )}
        {aktifSekme === "checkin" && (
          <CheckInForm onIslemTamamlandi={onIslemTamamlandi} />
        )}
        {aktifSekme === "rezervasyon" && (
          <RezervasyonForm onIslemTamamlandi={onIslemTamamlandi} />
        )}
      </div>
    </div>
  );
}
