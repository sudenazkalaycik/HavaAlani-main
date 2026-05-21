package test;

import bilet.Bilet;
import bilet.BusinessBilet;
import bilet.EkonimikBilet;
import bilet.PlusBilet;
import biletcreator.BiletCreator;
import biletcreator.BusinessBiletCreator;
import biletcreator.EkonomikBiletCreator;
import biletcreator.PlusBiletCreator;
import facade.HavaAlaniSistemiFacade;
import islem.CheckInIslemi;
import islem.HavaAlaniIslemleri;
import islem.RezervasyonIslemi;
import islemcreator.CheckInCreator;
import islemcreator.IslemCreator;
import islemcreator.RezervasyonCreator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HavaAlaniSistemiTest {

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

    @Nested
    @DisplayName("Bilet Factory Testleri")
    class BiletFactoryTest {

        @Test
        @DisplayName("EkonomikBiletCreator EkonimikBilet üretmeli ve fiyat 1000 olmalı (yurt içi)")
        void ekonomikBiletCreator_yurtIciBiletUretir() {
            BiletCreator creator = new EkonomikBiletCreator();

            Bilet bilet = creator.biletOlustur("TK101", "Istanbul", "Ankara", false);

            assertNotNull(bilet);
            assertInstanceOf(EkonimikBilet.class, bilet);
            assertEquals(1000.0, bilet.fiyatHesapla());
            assertEquals("15 kilogram bagaj hakkınız mevcut", bilet.getAvantajlar());
        }

        @Test
        @DisplayName("EkonomikBiletCreator yurt dışı biletinde vergi eklemeli (1000 + 2000)")
        void ekonomikBiletCreator_yurtDisiBiletindeVergiEkler() {
            BiletCreator creator = new EkonomikBiletCreator();

            Bilet bilet = creator.biletOlustur("TK202", "Istanbul", "Paris", true);

            assertEquals(3000.0, bilet.fiyatHesapla());
        }

        @Test
        @DisplayName("PlusBiletCreator PlusBilet üretmeli ve fiyat 1500 olmalı (yurt içi)")
        void plusBiletCreator_yurtIciBiletUretir() {
            BiletCreator creator = new PlusBiletCreator();

            Bilet bilet = creator.biletOlustur("TK303", "Izmir", "Antalya", false);

            assertNotNull(bilet);
            assertInstanceOf(PlusBilet.class, bilet);
            assertEquals(1500.0, bilet.fiyatHesapla());
            assertEquals("20kg Bagaj + İçecek İkramı", bilet.getAvantajlar());
        }

        @Test
        @DisplayName("PlusBiletCreator yurt dışı biletinde vergi eklemeli (1500 + 2000)")
        void plusBiletCreator_yurtDisiBiletindeVergiEkler() {
            BiletCreator creator = new PlusBiletCreator();

            Bilet bilet = creator.biletOlustur("TK404", "Istanbul", "Londra", true);

            assertEquals(3500.0, bilet.fiyatHesapla());
        }

        @Test
        @DisplayName("BusinessBiletCreator BusinessBilet üretmeli ve fiyat 2500 olmalı (yurt içi)")
        void businessBiletCreator_yurtIciBiletUretir() {
            BiletCreator creator = new BusinessBiletCreator();

            Bilet bilet = creator.biletOlustur("TK505", "Ankara", "Istanbul", false);

            assertNotNull(bilet);
            assertInstanceOf(BusinessBilet.class, bilet);
            assertEquals(2500.0, bilet.fiyatHesapla());
            assertEquals("30kg Bagaj + VIP Yemek + Konforlu Koltuk", bilet.getAvantajlar());
        }

        @Test
        @DisplayName("BusinessBiletCreator yurt dışı biletinde vergi eklemeli (2500 + 2000)")
        void businessBiletCreator_yurtDisiBiletindeVergiEkler() {
            BiletCreator creator = new BusinessBiletCreator();

            Bilet bilet = creator.biletOlustur("TK606", "Istanbul", "New York", true);

            assertEquals(4500.0, bilet.fiyatHesapla());
        }

        @Test
        @DisplayName("biletHazirla bilet detaylarını konsola yazdırmalı")
        void biletHazirla_biletDetaylariniYazdirir() {
            BiletCreator creator = new EkonomikBiletCreator();

            creator.biletHazirla("TK707", "Istanbul", "Ankara", false);

            String output = outContent.toString();
            assertTrue(output.contains("TK707"));
            assertTrue(output.contains("Istanbul"));
            assertTrue(output.contains("Ankara"));
            assertTrue(output.contains("1000.0"));
            assertTrue(output.contains("15 kilogram bagaj"));
        }
    }

    @Nested
    @DisplayName("Islem Factory Testleri")
    class IslemFactoryTest {

        @Test
        @DisplayName("RezervasyonCreator RezervasyonIslemi üretmeli")
        void rezervasyonCreator_rezervasyonIslemiUretir() {
            IslemCreator creator = new RezervasyonCreator();

            HavaAlaniIslemleri islem = creator.IslemOlustur("PNR123");

            assertNotNull(islem);
            assertInstanceOf(RezervasyonIslemi.class, islem);
        }

        @Test
        @DisplayName("CheckInCreator CheckInIslemi üretmeli")
        void checkInCreator_checkInIslemiUretir() {
            IslemCreator creator = new CheckInCreator();

            HavaAlaniIslemleri islem = creator.IslemOlustur("PNR456");

            assertNotNull(islem);
            assertInstanceOf(CheckInIslemi.class, islem);
        }

        @Test
        @DisplayName("RezervasyonCreator.baslat çağrıldığında PNR ile ön rezervasyon yapmalı")
        void rezervasyonCreator_baslatPNRiKullanir() {
            IslemCreator creator = new RezervasyonCreator();

            creator.baslat("PNR789");

            String output = outContent.toString();
            assertTrue(output.contains("PNR789"));
            assertTrue(output.contains("ön rezervasyon"));
        }

        @Test
        @DisplayName("CheckInCreator.baslat çağrıldığında PNR ile check-in yapmalı")
        void checkInCreator_baslatPNRiKullanir() {
            IslemCreator creator = new CheckInCreator();

            creator.baslat("PNR321");

            String output = outContent.toString();
            assertTrue(output.contains("PNR321"));
            assertTrue(output.contains("Check-in tamamlandı"));
            assertTrue(output.contains("Koltuğunuz: 12"));
        }
    }

    @Nested
    @DisplayName("HavaAlaniSistemiFacade Testleri")
    class FacadeTest {

        private HavaAlaniSistemiFacade facade;

        @BeforeEach
        void facadeKur() {
            facade = new HavaAlaniSistemiFacade();
        }

        @Test
        @DisplayName("biletSatinAl tip=1 ile ekonomik bilet üretmeli")
        void biletSatinAl_tip1_ekonomikBiletUretir() {
            facade.biletSatinAl(1, "TK111", "Istanbul", "Ankara", false);

            String output = outContent.toString();
            assertTrue(output.contains("TK111"));
            assertTrue(output.contains("1000.0"));
            assertTrue(output.contains("15 kilogram bagaj"));
        }

        @Test
        @DisplayName("biletSatinAl tip=2 ile plus bilet üretmeli")
        void biletSatinAl_tip2_plusBiletUretir() {
            facade.biletSatinAl(2, "TK222", "Istanbul", "Izmir", false);

            String output = outContent.toString();
            assertTrue(output.contains("TK222"));
            assertTrue(output.contains("1500.0"));
            assertTrue(output.contains("İçecek İkramı"));
        }

        @Test
        @DisplayName("biletSatinAl tip=3 ile business bilet üretmeli")
        void biletSatinAl_tip3_businessBiletUretir() {
            facade.biletSatinAl(3, "TK333", "Istanbul", "Berlin", true);

            String output = outContent.toString();
            assertTrue(output.contains("TK333"));
            assertTrue(output.contains("4500.0"));
            assertTrue(output.contains("VIP Yemek"));
        }

        @Test
        @DisplayName("biletSatinAl geçersiz tip ile hata mesajı vermeli")
        void biletSatinAl_gecersizTip_hataMesajiVerir() {
            facade.biletSatinAl(99, "TK999", "Istanbul", "Ankara", false);

            String output = outContent.toString();
            assertTrue(output.contains("Hata"));
            assertTrue(output.contains("Geçersiz tarife"));
            assertFalse(output.contains("Toplam Fiyat"));
        }

        @Test
        @DisplayName("rezervasyonYap PNR ile rezervasyon başlatmalı")
        void rezervasyonYap_PNRiKullanir() {
            facade.rezervasyonYap("ABC123");

            String output = outContent.toString();
            assertTrue(output.contains("ABC123"));
            assertTrue(output.contains("ön rezervasyon"));
        }

        @Test
        @DisplayName("checkInYap PNR ile check-in başlatmalı")
        void checkInYap_PNRiKullanir() {
            facade.checkInYap("XYZ789");

            String output = outContent.toString();
            assertTrue(output.contains("XYZ789"));
            assertTrue(output.contains("Check-in tamamlandı"));
        }

        @Test
        @DisplayName("Facade biletSatinAl, rezervasyonYap, checkInYap akışını sırayla yürütebilmeli")
        void facade_tumAkisi_calistirir() {
            facade.biletSatinAl(2, "TK888", "Istanbul", "Roma", true);
            facade.rezervasyonYap("PNR-FULL");
            facade.checkInYap("PNR-FULL");

            String output = outContent.toString();
            assertTrue(output.contains("TK888"));
            assertTrue(output.contains("3500.0"));
            assertTrue(output.contains("PNR-FULL"));
            assertTrue(output.contains("ön rezervasyon"));
            assertTrue(output.contains("Check-in tamamlandı"));
        }
    }
}
