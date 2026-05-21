import { useState } from "react";
import Header from "./components/Header";
import KontrolPaneli from "./components/KontrolPaneli";
import UcusBilgiEkrani from "./components/UcusBilgiEkrani";
import type { Islem } from "./types";

export default function App() {
  const [sonIslem, setSonIslem] = useState<Islem | null>(null);

  return (
    <div className="min-h-screen bg-gradient-to-b from-slate-950 via-slate-900 to-slate-950 text-slate-100">
      <Header />

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
        <div className="grid grid-cols-1 lg:grid-cols-5 gap-8">
          <section className="lg:col-span-3">
            <KontrolPaneli onIslemTamamlandi={setSonIslem} />
          </section>

          <aside className="lg:col-span-2">
            <UcusBilgiEkrani sonIslem={sonIslem} />
          </aside>
        </div>
      </main>

      <footer className="border-t border-slate-800 mt-12">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6 text-center text-sm text-slate-500">
          Havalimani Yonetim Sistemi &middot; Facade &amp; Observer Demo
        </div>
      </footer>
    </div>
  );
}
