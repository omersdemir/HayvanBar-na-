package barinak;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Başvurana göre hayvanları puanlar. Sistem sadece önerir; hiçbir hayvan gizlenmez. */
public class Puanlama {

    public static PuanSonucu puanla(Basvuran b, Hayvan h) {
        PuanSonucu s = new PuanSonucu(h);

        if (b.alerjisiVar(h.getTur())) {
            s.alerjiVar();
        }
        BosVakit vakit = b.getBosVakit();
        if (h.getGunlukIlgiSaati() > vakit.getSaat()) {
            s.dus(30, "Günde " + h.getGunlukIlgiSaati() + " saat ilgi ister, ayırabileceğiniz süre "
                    + vakit.getAd().toLowerCase(java.util.Locale.forLanguageTag("tr")));
        }
        YasamAlani alan = b.getYasamAlani();
        if (h instanceof Kopek k) {
            if (k.getBoyut() == Boyut.BUYUK && alan != YasamAlani.BAHCELI_EV) {
                s.dus(25, "Büyük köpek için bahçeli ev gerekir");
            } else if (k.getBoyut() == Boyut.NORMAL && alan.dar()) {
                s.dus(10, "Normal boy köpek için " + alan.getAd().toLowerCase(java.util.Locale.forLanguageTag("tr")) + " dar kalır");
            }
        }
        if (b.isCocukVar() && h.getCocukUyumu() < 5) {
            s.dus(20, "Çocuklarla uyumu düşük (" + h.getCocukUyumu() + "/10)");
        }
        if (!b.isDahaOnceHayvanBakti() && h.getGunlukIlgiSaati() >= 3) {
            s.dus(15, "İlk kez bakacak biri için ilgi ihtiyacı yüksek");
        }
        if (b.isEvdeBaskaHayvan() && h.tekYasamayiSever()) {
            s.dus(10, "Evde başka hayvan olmasını sevmez");
        }
        return s;
    }

    /** Tüm hayvanları puanlar: önerilenler üstte, sonra puana göre azalan. */
    public static List<PuanSonucu> sirala(Basvuran b, List<Hayvan> hayvanlar) {
        List<PuanSonucu> sonuc = new ArrayList<>();
        for (Hayvan h : hayvanlar) {
            sonuc.add(puanla(b, h));
        }
        sonuc.sort(Comparator.comparing((PuanSonucu s) -> !s.onerilen())
                .thenComparing(PuanSonucu::getPuan, Comparator.reverseOrder())
                .thenComparing(s -> s.getHayvan().getAd()));
        return sonuc;
    }
}
