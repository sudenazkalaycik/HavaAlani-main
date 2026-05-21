import { useState } from "react";
import FormAlani from "../ui/FormAlani";
import Buton from "../ui/Buton";
import type { Islem } from "../../types";
import { apiRezervasyon } from "../../api";

interface Props {
  onIslemTamamlandi: (islem: Islem) => void;
}

export default function RezervasyonForm({ onIslemTamamlandi }: Props) {
  const [pnr, setPnr] = useState("");
  const [yukleniyor, setYukleniyor] = useState(false);

  const gonder = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setYukleniyor(true);
    const yanit = await apiRezervasyon(pnr);
    setYukleniyor(false);

    onIslemTamamlandi({
      tip: "Rezervasyon",
      ucusKodu: pnr,
      mesaj: yanit.ok ? yanit.mesaj : `Hata: ${yanit.hata}`,
    });
    if (yanit.ok) setPnr("");
  };

  return (
    <form onSubmit={gonder} className="space-y-5">
      <FormAlani
        etiket="PNR Numarasi"
        aciklama="Rezervasyonunuzu yapmak icin PNR kodunu giriniz."
      >
        <input
          required
          minLength={4}
          value={pnr}
          onChange={(e) => setPnr(e.target.value.toUpperCase())}
          placeholder="XYZ789"
          className="form-input tracking-widest text-center text-lg font-mono"
        />
      </FormAlani>

      <Buton type="submit">
        {yukleniyor ? "Islem yapiliyor..." : "Rezervasyon Olustur"}
      </Buton>
    </form>
  );
}
