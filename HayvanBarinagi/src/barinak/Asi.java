package barinak;

import java.time.LocalDate;
import java.util.List;

public class Asi {
    /** Formda seçilebilen tüm aşılar. Hangi türe uygun olduğu Hayvan.uygunAsilar() ile bulunur. */
    public static final List<String> TUM_ASILAR = List.of(
            "Karma aşı", "Kuduz", "Lösemi (FeLV)", "Bronşit (Kennel)", "Leptospiroz",
            "Myxomatosis", "RHD (Viral hemorajik)", "Polyomavirüs", "İç parazit", "Dış parazit");

    private int id;
    private int hayvanId;
    private String asiAdi;
    private LocalDate yapilmaTarihi;
    private LocalDate sonrakiTarih;
    /** Aynı hayvana aynı aşı daha sonra tekrar yapıldıysa true: bu eski kayıt artık uyarı vermez. */
    private boolean yenilendi;

    public Asi(int id, int hayvanId, String asiAdi, LocalDate yapilmaTarihi, LocalDate sonrakiTarih) {
        this.id = id;
        this.hayvanId = hayvanId;
        this.asiAdi = asiAdi;
        this.yapilmaTarihi = yapilmaTarihi;
        this.sonrakiTarih = sonrakiTarih;
    }

    /** Sonraki tarih geçmiş veya 7 gün içinde mi? (panelde kırmızı). Yenilenen aşı uyarı vermez. */
    public boolean gecikmeUyarisi(LocalDate bugun) {
        return !yenilendi && sonrakiTarih != null && !sonrakiTarih.isAfter(bugun.plusDays(7));
    }

    /** Sonraki tarihi geçmiş ve henüz yenilenmemiş mi? */
    public boolean gecikti(LocalDate bugun) {
        return !yenilendi && sonrakiTarih != null && sonrakiTarih.isBefore(bugun);
    }

    /**
     * Listede aynı hayvana aynı aşının daha yeni bir kaydı varsa eski kaydı "yenilendi" olarak işaretler.
     * Böylece aşı yeniden yapılınca eski kaydın kırmızı uyarısı kalkar.
     */
    public static void yenilenenleriIsaretle(List<Asi> asilar) {
        for (Asi eski : asilar) {
            for (Asi yeni : asilar) {
                boolean ayniAsi = yeni.hayvanId == eski.hayvanId && yeni.asiAdi.equalsIgnoreCase(eski.asiAdi);
                boolean dahaYeni = yeni.yapilmaTarihi.isAfter(eski.yapilmaTarihi)
                        || (yeni.yapilmaTarihi.isEqual(eski.yapilmaTarihi) && yeni.id > eski.id);
                if (ayniAsi && dahaYeni) {
                    eski.yenilendi = true;
                    break;
                }
            }
        }
    }

    public boolean isYenilendi() { return yenilendi; }

    public int getId() { return id; }
    public int getHayvanId() { return hayvanId; }
    public String getAsiAdi() { return asiAdi; }
    public LocalDate getYapilmaTarihi() { return yapilmaTarihi; }
    public LocalDate getSonrakiTarih() { return sonrakiTarih; }
}
