package observer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UcusTakipMerkezi implements Subject {
    private final List<Observer> gozlemciler = new ArrayList<>();
    private final Map<String, String> ucusDurumlari = new HashMap<>();

    private String sonGuncellenenUcus;
    private String sonGuncellenenDurum;

    @Override
    public void attach(Observer gozlemci) {
        if (!gozlemciler.contains(gozlemci)) {
            gozlemciler.add(gozlemci);
        }
    }

    @Override
    public void detach(Observer gozlemci) {
        gozlemciler.remove(gozlemci);
    }

    @Override
    public void notifyObservers() {
        for (Observer gozlemci : gozlemciler) {
            gozlemci.update(sonGuncellenenUcus, sonGuncellenenDurum);
        }
    }

    public void durumGuncelle(String ucusKodu, String yeniDurum) {
        String oncekiDurum = ucusDurumlari.get(ucusKodu);
        if (yeniDurum.equals(oncekiDurum)) {
            return;
        }
        ucusDurumlari.put(ucusKodu, yeniDurum);
        this.sonGuncellenenUcus = ucusKodu;
        this.sonGuncellenenDurum = yeniDurum;
        System.out.println("[UcusTakipMerkezi] " + ucusKodu + " uçuşunun durumu '" + yeniDurum + "' olarak güncellendi.");
        notifyObservers();
    }

    public String getDurum(String ucusKodu) {
        return ucusDurumlari.get(ucusKodu);
    }
}
