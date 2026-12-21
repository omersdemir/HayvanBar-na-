package barinak;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Bir hayvanın bir bakım kategorisindeki durumu: son yapılma ve sonraki tarih.
 * Hiç yapılmadıysa sayaç barınağa geliş tarihinden başlar.
 */
public class BakimDurumu {
    private final Hayvan hayvan;
    private final BakimTuru tur;
    private final int aralikGun;
    private final LocalDate sonTarih;
    private final LocalDate sonrakiTarih;

    public BakimDurumu(Hayvan hayvan, BakimTuru tur, int aralikGun, LocalDate sonTarih) {
        this.hayvan = hayvan;
        this.tur = tur;
        this.aralikGun = aralikGun;
        this.sonTarih = sonTarih;
        LocalDate baslangic = sonTarih != null ? sonTarih
                : hayvan.getGelisTarihi() != null ? hayvan.getGelisTarihi() : LocalDate.now();
        this.sonrakiTarih = baslangic.plusDays(aralikGun);
    }

    /** Süresi doldu mu? (sonraki tarih bugün veya daha önce) */
    public boolean bekliyor(LocalDate bugun) {
        return !sonrakiTarih.isAfter(bugun);
    }

    /** Kaç gün gecikti (bugün dolduysa 0). */
    public long gecikmeGun(LocalDate bugun) {
        return Math.max(0, ChronoUnit.DAYS.between(sonrakiTarih, bugun));
    }

    /** Hayvanın tüm bakım kategorileri için durumlar. son: kategori -> son yapılma tarihi. */
    public static List<BakimDurumu> hesapla(Hayvan h, Map<BakimTuru, LocalDate> son) {
        List<BakimDurumu> liste = new ArrayList<>();
        for (Map.Entry<BakimTuru, Integer> e : h.bakimTakvimi().entrySet()) {
            liste.add(new BakimDurumu(h, e.getKey(), e.getValue(), son == null ? null : son.get(e.getKey())));
        }
        return liste;
    }

    public Hayvan getHayvan() { return hayvan; }
    public BakimTuru getTur() { return tur; }
    public int getAralikGun() { return aralikGun; }
    public LocalDate getSonTarih() { return sonTarih; }
    public LocalDate getSonrakiTarih() { return sonrakiTarih; }
}
