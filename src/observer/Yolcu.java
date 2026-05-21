package observer;

public class Yolcu implements Observer {
    private final String ad;
    private final String takipEdilenUcus;

    public Yolcu(String ad, String takipEdilenUcus) {
        this.ad = ad;
        this.takipEdilenUcus = takipEdilenUcus;
    }

    @Override
    public void update(String ucusKodu, String yeniDurum) {
        if (takipEdilenUcus.equals(ucusKodu)) {
            System.out.println("  -> Yolcu " + ad + " bilgilendirildi: "
                    + ucusKodu + " uçuşunun yeni durumu: " + yeniDurum);
        }
    }

    public String getAd() {
        return ad;
    }
}
