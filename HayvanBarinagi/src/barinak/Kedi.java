package barinak;

import java.time.LocalDate;

public class Kedi extends Hayvan {

    public Kedi(int id, String ad, String cins, int yas, String cinsiyet, double kilo,
            String saglikDurumu, LocalDate gelisTarihi, int gunlukIlgiSaati, int cocukUyumu) {
        super(id, ad, cins, yas, cinsiyet, kilo, saglikDurumu, gelisTarihi, gunlukIlgiSaati, cocukUyumu);
    }

    @Override
    public String getTur() {
        return "KEDI";
    }

    @Override
    public String bakimBilgisi() {
        return "Günde 2-3 öğün kedi maması, temiz su ve kum kabı. Haftada bir tüy taranmalı.";
    }

    @Override
    public String siluetYolu() {
        return "resimler/kedi.webp";
    }

    @Override
    public double gunlukMamaGram() {
        return getKilo() * 25;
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
        return java.util.List.of("Karma aşı", "Kuduz", "Lösemi (FeLV)", "İç parazit", "Dış parazit");
    }

    @Override
    public java.util.List<String> cinsler() {
        return java.util.List.of("Tekir", "Sarman", "Van", "Ankara", "British Shorthair", "Scottish Fold", "İran", "Siyam",
                "Bengal", "Maine Coon", "Ragdoll", "Rus mavisi", "Norveç orman kedisi", "Sfenks", "Habeş", "Exotic Shorthair", "Melez");
    }

    @Override
    public Integer kisirlastirmaYasiAy() {
        return 5; // AAHA: kediler 5 aylık olmadan kısırlaştırılmalı
    }

    @Override
    public java.util.Map<BakimTuru, Integer> bakimTakvimi() {
        // tüy haftada bir, tırnak 3 haftada bir, banyo 3 ayda bir, göz/kulak/diş haftalık, pati ayda bir
        return takvim(7, 21, 90, 7, 30);
    }
}
