package barinak;

/** Periyodik bakım kategorileri. Her tür, Hayvan.bakimTakvimi() ile hangilerini kullandığını söyler. */
public enum BakimTuru {
    TUY("Tüy bakımı"),
    TIRNAK("Tırnak bakımı"),
    BANYO("Banyo ve temizlik"),
    HIJYEN("Genel hijyenik bakım"),
    PATI("Pati bakımı"),
    SU_DEGISIMI("Su değişimi"),
    GENEL("Genel bakım");

    private final String ad;

    BakimTuru(String ad) {
        this.ad = ad;
    }

    /** Ekranda görünen ad. */
    public String getAd() {
        return ad;
    }
}
