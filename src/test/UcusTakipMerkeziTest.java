package test;

import observer.Observer;
import observer.Subject;
import observer.UcusTakipMerkezi;
import observer.Yolcu;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Observer Pattern Testleri")
class UcusTakipMerkeziTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outContent;

    @BeforeEach
    void setUp() {
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    static class KayitTutanGozlemci implements Observer {
        final List<String> gelenBildirimler = new ArrayList<>();

        @Override
        public void update(String ucusKodu, String yeniDurum) {
            gelenBildirimler.add(ucusKodu + "=" + yeniDurum);
        }
    }

    @Nested
    @DisplayName("Subject (UcusTakipMerkezi) Davranisi")
    class SubjectTest {

        @Test
        @DisplayName("attach ile eklenen gozlemci durum guncellemesi aldiginda update tetiklenmeli")
        void attach_gozlemciyiBildirimAkisinaEkler() {
            UcusTakipMerkezi merkez = new UcusTakipMerkezi();
            KayitTutanGozlemci gozlemci = new KayitTutanGozlemci();

            merkez.attach(gozlemci);
            merkez.durumGuncelle("TK1903", "Rotar");

            assertEquals(1, gozlemci.gelenBildirimler.size());
            assertEquals("TK1903=Rotar", gozlemci.gelenBildirimler.get(0));
        }

        @Test
        @DisplayName("detach edilen gozlemci sonraki bildirimleri almamali")
        void detach_gozlemciyiBildirimAkisindanCikarir() {
            UcusTakipMerkezi merkez = new UcusTakipMerkezi();
            KayitTutanGozlemci gozlemci = new KayitTutanGozlemci();

            merkez.attach(gozlemci);
            merkez.durumGuncelle("TK1903", "Rotar");
            merkez.detach(gozlemci);
            merkez.durumGuncelle("TK1903", "Iptal");

            assertEquals(1, gozlemci.gelenBildirimler.size());
            assertEquals("TK1903=Rotar", gozlemci.gelenBildirimler.get(0));
        }

        @Test
        @DisplayName("Birden fazla gozlemci ayni guncellemeyi almali (broadcast)")
        void notifyObservers_tumAbonelereBildirir() {
            UcusTakipMerkezi merkez = new UcusTakipMerkezi();
            KayitTutanGozlemci g1 = new KayitTutanGozlemci();
            KayitTutanGozlemci g2 = new KayitTutanGozlemci();
            KayitTutanGozlemci g3 = new KayitTutanGozlemci();

            merkez.attach(g1);
            merkez.attach(g2);
            merkez.attach(g3);
            merkez.durumGuncelle("TK2024", "Zamaninda");

            assertEquals("TK2024=Zamaninda", g1.gelenBildirimler.get(0));
            assertEquals("TK2024=Zamaninda", g2.gelenBildirimler.get(0));
            assertEquals("TK2024=Zamaninda", g3.gelenBildirimler.get(0));
        }

        @Test
        @DisplayName("Ayni gozlemci iki kez attach edilse bile tek bildirim almali")
        void attach_ayniGozlemciyiTekrarEklemez() {
            UcusTakipMerkezi merkez = new UcusTakipMerkezi();
            KayitTutanGozlemci gozlemci = new KayitTutanGozlemci();

            merkez.attach(gozlemci);
            merkez.attach(gozlemci);
            merkez.durumGuncelle("TK1986", "Rotar");

            assertEquals(1, gozlemci.gelenBildirimler.size());
        }

        @Test
        @DisplayName("durumGuncelle ayni durumla cagrildiginda bildirim gondermemeli")
        void durumGuncelle_ayniDurumIcinBildirimGondermez() {
            UcusTakipMerkezi merkez = new UcusTakipMerkezi();
            KayitTutanGozlemci gozlemci = new KayitTutanGozlemci();

            merkez.attach(gozlemci);
            merkez.durumGuncelle("TK1903", "Rotar");
            merkez.durumGuncelle("TK1903", "Rotar");

            assertEquals(1, gozlemci.gelenBildirimler.size());
        }

        @Test
        @DisplayName("durumGuncelle farkli durumla cagrildiginda yeni bildirim gondermeli")
        void durumGuncelle_farkliDurumIcinYeniBildirim() {
            UcusTakipMerkezi merkez = new UcusTakipMerkezi();
            KayitTutanGozlemci gozlemci = new KayitTutanGozlemci();

            merkez.attach(gozlemci);
            merkez.durumGuncelle("TK1903", "Rotar");
            merkez.durumGuncelle("TK1903", "Iptal");

            assertEquals(2, gozlemci.gelenBildirimler.size());
            assertEquals("TK1903=Rotar", gozlemci.gelenBildirimler.get(0));
            assertEquals("TK1903=Iptal", gozlemci.gelenBildirimler.get(1));
        }

        @Test
        @DisplayName("getDurum en son guncellenen durumu donmeli")
        void getDurum_sonGuncellemeyiDoner() {
            UcusTakipMerkezi merkez = new UcusTakipMerkezi();

            assertNull(merkez.getDurum("TK1903"));

            merkez.durumGuncelle("TK1903", "Rotar");
            assertEquals("Rotar", merkez.getDurum("TK1903"));

            merkez.durumGuncelle("TK1903", "Iptal");
            assertEquals("Iptal", merkez.getDurum("TK1903"));
        }

        @Test
        @DisplayName("UcusTakipMerkezi Subject arayuzunu implemente etmeli")
        void ucusTakipMerkezi_subjectArayuzunuKarsilar() {
            UcusTakipMerkezi merkez = new UcusTakipMerkezi();
            assertTrue(merkez instanceof Subject);
        }
    }

    @Nested
    @DisplayName("Concrete Observer (Yolcu) Davranisi")
    class YolcuTest {

        @Test
        @DisplayName("Yolcu sadece takip ettigi ucusun bildirimini ekrana yansitmali")
        void yolcu_sadeceTakipEttigiUcusaTepkiVerir() {
            UcusTakipMerkezi merkez = new UcusTakipMerkezi();
            Yolcu ahmet = new Yolcu("Ahmet", "TK1903");
            merkez.attach(ahmet);

            merkez.durumGuncelle("TK1903", "Rotar");
            merkez.durumGuncelle("TK2024", "Zamaninda");

            String output = outContent.toString();
            assertTrue(output.contains("Yolcu Ahmet bilgilendirildi: TK1903"));
            assertTrue(output.contains("Rotar"));
            assertFalse(output.contains("Yolcu Ahmet bilgilendirildi: TK2024"));
        }

        @Test
        @DisplayName("Farkli ucuslar icin farkli yolcular bildirim almali")
        void yolcular_kendiUcuslarinaGoreFiltrelenir() {
            UcusTakipMerkezi merkez = new UcusTakipMerkezi();
            Yolcu ahmet = new Yolcu("Ahmet", "TK1903");
            Yolcu mehmet = new Yolcu("Mehmet", "TK2024");
            merkez.attach(ahmet);
            merkez.attach(mehmet);

            merkez.durumGuncelle("TK1903", "Iptal");
            merkez.durumGuncelle("TK2024", "Zamaninda");

            String output = outContent.toString();
            assertTrue(output.contains("Yolcu Ahmet bilgilendirildi: TK1903"));
            assertTrue(output.contains("Iptal"));
            assertTrue(output.contains("Yolcu Mehmet bilgilendirildi: TK2024"));
            assertTrue(output.contains("Zamaninda"));
            assertFalse(output.contains("Yolcu Ahmet bilgilendirildi: TK2024"));
            assertFalse(output.contains("Yolcu Mehmet bilgilendirildi: TK1903"));
        }

        @Test
        @DisplayName("Ayni ucusu takip eden iki yolcu da ayni anda bilgilendirilmeli")
        void ayniUcusuTakipEdenYolcular_hepsiBilgilenir() {
            UcusTakipMerkezi merkez = new UcusTakipMerkezi();
            Yolcu ahmet = new Yolcu("Ahmet", "TK1903");
            Yolcu zeynep = new Yolcu("Zeynep", "TK1903");
            merkez.attach(ahmet);
            merkez.attach(zeynep);

            merkez.durumGuncelle("TK1903", "Rotar");

            String output = outContent.toString();
            assertTrue(output.contains("Yolcu Ahmet bilgilendirildi"));
            assertTrue(output.contains("Yolcu Zeynep bilgilendirildi"));
        }

        @Test
        @DisplayName("detach edilen yolcu sonraki bildirimlerde ekrana hic yansimamali")
        void detachEdilenYolcu_artikBildirimAlmaz() {
            UcusTakipMerkezi merkez = new UcusTakipMerkezi();
            Yolcu ahmet = new Yolcu("Ahmet", "TK1903");
            merkez.attach(ahmet);

            merkez.durumGuncelle("TK1903", "Rotar");
            merkez.detach(ahmet);

            outContent.reset();
            merkez.durumGuncelle("TK1903", "Iptal");

            String output = outContent.toString();
            assertFalse(output.contains("Yolcu Ahmet bilgilendirildi"));
        }
    }
}
