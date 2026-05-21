export type IslemTipi = "Bilet" | "Check-in" | "Rezervasyon";

export interface Islem {
  tip: IslemTipi;
  ucusKodu: string;
  mesaj: string;
}
