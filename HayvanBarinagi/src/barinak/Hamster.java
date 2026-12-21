package barinak;

import java.time.LocalDate;

public class Hamster extends Hayvan {

    private boolean elleTutulmayaAlismis;

    public Hamster(int id, String ad, String cins, int yas, String cinsiyet, double kilo,
            String saglikDurumu, LocalDate gelisTarihi, int gunlukIlgiSaati, int cocukUyumu,
            boolean elleTutulmayaAlismis) {
        super(id, ad, cins, yas, cinsiyet, kilo, saglikDurumu, gelisTarihi, gunlukIlgiSaati, cocukUyumu);
        this.elleTutulmayaAlismis = elleTutulmayaAlismis;
    }

    public boolean isElleTutulmayaAlismis() {
        return elleTutulmayaAlismis;
    }

    public void setElleTutulmayaAlismis(boolean elleTutulmayaAlismis) {
        this.elleTutulmayaAlismis = elleTutulmayaAlismis;
    }

    @Override
    public String getTur() {
        return "HAMSTER";
    }

    @Override
    public String bakimBilgisi() {
        return "Hamster yemi, taze su ve koşu tekerleği. Gece aktiftir, gündüz uyutulmalı. "
                + (elleTutulmayaAlismis ? "Elle tutulmaya alışkın." : "Elle tutulmaya alışkın değil, yavaş alıştırılmalı.");
    }

    @Override
    public String siluetYolu() {
        return "resimler/hamster.png";
    }

    @Override
    public double gunlukMamaGram() {
        return 15;
    }

    @Override
    public boolean tekKalir() {
        return true;
    }

    @Override
    public boolean tekYasamayiSever() {
        return true;
    }

    @Override
    public java.util.List<String> uygunAsilar() {
        return java.util.List.of("İç parazit", "Dış parazit");
    }

    @Override
    public java.util.List<String> cinsler() {
        return java.util.List.of("Suriye", "Suriye (uzun tüylü)", "Roborovski", "Campbell cücesi", "Kış beyazı cücesi", "Çin hamsteri");
    }

    @Override
    public java.util.Map<BakimTuru, Integer> bakimTakvimi() {
        // Hamster suyla yıkanmaz: "banyo ve temizlik" kum banyosu ve kafes temizliğidir (haftalık)
        return takvim(30, 60, 7, 7, 30);
    }
}
