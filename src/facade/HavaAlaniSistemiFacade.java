package facade;
import bilet.Bilet;
import biletcreator.*;
import islemcreator.*;


public class HavaAlaniSistemiFacade {
    public void biletSatinAl(int tip, String kod, String kalkis, String varis, boolean yurtDisi) {
        BiletCreator creator;
        try {
            creator = creatorSec(tip);
        } catch (IllegalArgumentException e) {
            System.out.println("Hata: Geçersiz tarife!");
            return;
        }
        creator.biletHazirla(kod, kalkis, varis, yurtDisi);
    }

    public Bilet biletOlustur(int tip, String kod, String kalkis, String varis, boolean yurtDisi) {
        BiletCreator creator = creatorSec(tip);
        return creator.biletOlustur(kod, kalkis, varis, yurtDisi);
    }

    public void rezervasyonYap(String pnr) {
        IslemCreator creator = new RezervasyonCreator();
        creator.baslat(pnr);
    }

    public void checkInYap(String pnr) {
        IslemCreator creator = new CheckInCreator();
        creator.baslat(pnr);
    }

    private BiletCreator creatorSec(int tip) {
        switch (tip) {
            case 1: return new EkonomikBiletCreator();
            case 2: return new PlusBiletCreator();
            case 3: return new BusinessBiletCreator();
            default: throw new IllegalArgumentException("Geçersiz tarife: " + tip);
        }
    }
}
