package barinak;

/**
 * Başvuranın günlük ayırabileceği süre. Puanlamada üst sınır saat olarak kullanılır:
 * hayvanın günlük ilgi ihtiyacı bu sınırı aşarsa puan düşer.
 */
public enum BosVakit {
    AZ("1 saatten az", 1),
    ORTA("1–3 saat", 3),
    COK("3 saatten fazla", 24);

    private final String ad;
    private final int saat;

    BosVakit(String ad, int saat) {
        this.ad = ad;
        this.saat = saat;
    }

    public String getAd() {
        return ad;
    }

    public int getSaat() {
        return saat;
    }

    /** Veritabanındaki saat değerinden (eski kayıtlarda serbest sayı) seçeneği bulur. */
    public static BosVakit saattan(int saat) {
        if (saat <= 1) return AZ;
        if (saat <= 3) return ORTA;
        return COK;
    }
}
