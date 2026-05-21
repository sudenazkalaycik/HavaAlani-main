import { useState } from "react";
import FormAlani from "../ui/FormAlani";
import Buton from "../ui/Buton";
import type { Islem } from "../../types";
import { apiBilet } from "../../api";

const TARIFELER = [
  { id: 1, ad: "Ekonomik", renk: "from-slate-600 to-slate-700" },
  { id: 2, ad: "Plus", renk: "from-sky-500 to-blue-600" },
  { id: 3, ad: "Business", renk: "from-amber-500 to-orange-600" },
] as const;

interface FormState {
  ucusKodu: string;
  kalkis: string;
  varis: string;
  yurtDisi: boolean;
  tarife: number;
}

interface Props {
  onIslemTamamlandi: (islem: Islem) => void;
}

export default function BiletAlForm({ onIslemTamamlandi }: Props) {
  const [form, setForm] = useState<FormState>({
    ucusKodu: "",
    kalkis: "",
    varis: "",
    yurtDisi: false,
    tarife: 1,
  });

  const guncelle = <K extends keyof FormState>(alan: K, deger: FormState[K]) =>
    setForm((onceki) => ({ ...onceki, [alan]: deger }));

  const [yukleniyor, setYukleniyor] = useState(false);

  const gonder = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setYukleniyor(true);
    const tarifeAdi = TARIFELER.find((t) => t.id === form.tarife)?.ad;
    const yanit = await apiBilet({
      tip: form.tarife,
      ucusKodu: form.ucusKodu,
      kalkis: form.kalkis,
      varis: form.varis,
      yurtDisi: form.yurtDisi,
    });
    setYukleniyor(false);

    if (!yanit.ok) {
      onIslemTamamlandi({
        tip: "Bilet",
        ucusKodu: form.ucusKodu,
        mesaj: `Hata: ${yanit.hata}`,
      });
      return;
    }

    onIslemTamamlandi({
      tip: "Bilet",
      ucusKodu: yanit.ucusKodu,
      mesaj: `${yanit.ucusKodu} (${tarifeAdi}) ${yanit.kalkis} -> ${yanit.varis} | Toplam: ${yanit.fiyat} TL${yanit.yurtDisi ? " (yurt disi)" : ""}`,
    });
  };

  return (
    <form onSubmit={gonder} className="space-y-5">
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <FormAlani etiket="Ucus Kodu">
          <input
            required
            value={form.ucusKodu}
            onChange={(e) => guncelle("ucusKodu", e.target.value.toUpperCase())}
            placeholder="TK1903"
            className="form-input"
          />
        </FormAlani>

        <FormAlani etiket="Tarife">
          <div className="grid grid-cols-3 gap-2">
            {TARIFELER.map((t) => {
              const aktif = form.tarife === t.id;
              return (
                <button
                  key={t.id}
                  type="button"
                  onClick={() => guncelle("tarife", t.id)}
                  className={[
                    "px-2 py-2 rounded-lg text-xs font-semibold transition-all border",
                    aktif
                      ? `bg-gradient-to-br ${t.renk} text-white border-transparent shadow-lg`
                      : "bg-slate-950/40 border-slate-800 text-slate-300 hover:border-slate-700",
                  ].join(" ")}
                >
                  {t.ad}
                </button>
              );
            })}
          </div>
        </FormAlani>

        <FormAlani etiket="Kalkis Yeri">
          <input
            required
            value={form.kalkis}
            onChange={(e) => guncelle("kalkis", e.target.value)}
            placeholder="Istanbul"
            className="form-input"
          />
        </FormAlani>

        <FormAlani etiket="Varis Yeri">
          <input
            required
            value={form.varis}
            onChange={(e) => guncelle("varis", e.target.value)}
            placeholder="Londra"
            className="form-input"
          />
        </FormAlani>
      </div>

      <label className="flex items-center justify-between gap-4 px-4 py-3 rounded-xl bg-slate-950/40 border border-slate-800 cursor-pointer hover:border-slate-700 transition">
        <div>
          <div className="text-sm font-medium text-slate-100">Yurt Disi Ucus</div>
          <div className="text-xs text-slate-500">
            Aktif edildiginde yurt disi vergisi uygulanir
          </div>
        </div>
        <Switch
          aktif={form.yurtDisi}
          onChange={() => guncelle("yurtDisi", !form.yurtDisi)}
        />
      </label>

      <Buton type="submit">{yukleniyor ? "Hesaplaniyor..." : "Bilet Olustur"}</Buton>
    </form>
  );
}

function Switch({ aktif, onChange }: { aktif: boolean; onChange: () => void }) {
  return (
    <button
      type="button"
      onClick={onChange}
      className={[
        "relative w-11 h-6 rounded-full transition-colors",
        aktif ? "bg-sky-500" : "bg-slate-700",
      ].join(" ")}
    >
      <span
        className={[
          "absolute top-0.5 left-0.5 w-5 h-5 rounded-full bg-white transition-transform",
          aktif ? "translate-x-5" : "translate-x-0",
        ].join(" ")}
      />
    </button>
  );
}
