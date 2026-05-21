export const API_BASE = "http://localhost:8080";

export interface BiletYaniti {
  ok: true;
  ucusKodu: string;
  kalkis: string;
  varis: string;
  fiyat: number;
  avantajlar: string;
  yurtDisi: boolean;
  tip: number;
}

export interface IslemYaniti {
  ok: true;
  pnr: string;
  mesaj: string;
}

export interface HataYaniti {
  ok: false;
  hata: string;
}

async function gonder<T>(yol: string, payload: unknown): Promise<T | HataYaniti> {
  try {
    const yanit = await fetch(`${API_BASE}${yol}`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
    return (await yanit.json()) as T | HataYaniti;
  } catch (e) {
    return {
      ok: false,
      hata: `Sunucuya baglanilamadi (${API_BASE}). BiletApiServer calisiyor mu?`,
    };
  }
}

export const apiBilet = (payload: {
  tip: number;
  ucusKodu: string;
  kalkis: string;
  varis: string;
  yurtDisi: boolean;
}) => gonder<BiletYaniti>("/api/bilet", payload);

export const apiCheckIn = (pnr: string) =>
  gonder<IslemYaniti>("/api/checkin", { pnr });

export const apiRezervasyon = (pnr: string) =>
  gonder<IslemYaniti>("/api/rezervasyon", { pnr });
