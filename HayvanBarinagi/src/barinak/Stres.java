package barinak;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Ziyaretlere göre stres hesabı.
 * - Hafta pazartesi başlar. Bir haftada ESIK'ten (3) fazla ziyaret varsa, fazla olan her ziyaret için stres +25.
 * - Fazla ziyaret olmayan her geçmiş hafta için stres -25 (en az 0). Stres en fazla 100 olur.
 * - Stres 75'in üzerindeyse hayvan "Yüksek Stres - Ziyarete Kapalı" olur.
 */
public class Stres {
    public static final int ESIK = 3;
    public static final int ARTIS = 25;
    public static final int AZALIS = 25;
    public static final int KAPALI_SINIRI = 75;
    public static final int EN_FAZLA = 100;

    public static LocalDate haftaBasi(LocalDate gun) {
        return gun.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** Verilen günün haftası sonundaki stres seviyesi (o haftaki ziyaretler dahil). */
    public static int hesapla(List<LocalDate> ziyaretTarihleri, LocalDate gun) {
        LocalDate hedef = haftaBasi(gun);
        Map<LocalDate, Integer> haftalik = new TreeMap<>();
        for (LocalDate z : ziyaretTarihleri) {
            LocalDate h = haftaBasi(z);
            if (!h.isAfter(hedef)) haftalik.merge(h, 1, Integer::sum);
        }
        if (haftalik.isEmpty()) return 0;

        int stres = 0;
        LocalDate ilk = haftalik.keySet().iterator().next();
        for (LocalDate h = ilk; !h.isAfter(hedef); h = h.plusWeeks(1)) {
            int sayi = haftalik.getOrDefault(h, 0);
            if (sayi > ESIK) {
                stres = Math.min(EN_FAZLA, stres + ARTIS * (sayi - ESIK));
            } else if (h.isBefore(hedef)) {
                stres = Math.max(0, stres - AZALIS); // sakin geçen hafta: stres düşer
            }
        }
        return stres;
    }
}
