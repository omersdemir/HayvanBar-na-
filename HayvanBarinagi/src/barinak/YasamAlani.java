package barinak;

/** Başvuranın yaşam alanı (sahiplenme formu). */
public enum YasamAlani {
    BAHCELI_EV("Bahçeli ev"),
    GENIS_DAIRE("Geniş daire"),
    KUCUK_DAIRE("Küçük apartman dairesi"),
    OGRENCI_EVI("Öğrenci evi");

    private final String ad;

    YasamAlani(String ad) {
        this.ad = ad;
    }

    public String getAd() {
        return ad;
    }

    /** Eski kayıtlar için ev tipi (APARTMAN/MUSTAKIL) karşılığı. */
    public String evTipi() {
        return this == BAHCELI_EV ? "MUSTAKIL" : "APARTMAN";
    }

    public boolean bahceVar() {
        return this == BAHCELI_EV;
    }

    /** Küçük yaşam alanı: normal boy köpek için dar. */
    public boolean dar() {
        return this == KUCUK_DAIRE || this == OGRENCI_EVI;
    }

    /** Yeni sütun eklenmeden önceki kayıtlar: ev tipi + bahçeden tahmin edilir. */
    public static YasamAlani eskiKayittan(String evTipi, boolean bahceVar) {
        return "MUSTAKIL".equals(evTipi) && bahceVar ? BAHCELI_EV : GENIS_DAIRE;
    }
}
