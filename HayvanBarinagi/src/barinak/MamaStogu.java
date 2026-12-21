package barinak;

public class MamaStogu {
    public static final int UYARI_GUN = 7;

    private String tur;
    private int stokGram;
    /** Bu türdeki barınaktaki hayvanların günlük toplam tüketimi (gram). */
    private double gunlukTuketim;

    public MamaStogu(String tur, int stokGram) {
        this.tur = tur;
        this.stokGram = stokGram;
    }

    /** Kalan gün = stok / günlük toplam tüketim. Tüketim yoksa -1 (hesaplanamaz). */
    public double kalanGun() {
        if (gunlukTuketim <= 0) return -1;
        return stokGram / gunlukTuketim;
    }

    public boolean uyariVar() {
        return gunlukTuketim > 0 && kalanGun() < UYARI_GUN;
    }

    public String getTur() { return tur; }
    public int getStokGram() { return stokGram; }
    public void setStokGram(int stokGram) { this.stokGram = stokGram; }
    public double getGunlukTuketim() { return gunlukTuketim; }

    /** Hayvan listesinden bu türün günlük tüketimini hesaplar. */
    public void tuketimHesapla(java.util.List<Hayvan> hayvanlar) {
        double toplam = 0;
        for (Hayvan h : hayvanlar) {
            if (h.getTur().equals(tur)) toplam += h.gunlukMamaGram();
        }
        gunlukTuketim = toplam;
    }
}
