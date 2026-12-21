package barinak;

import java.time.LocalDate;

public class Kopek extends Hayvan {

    private Boyut boyut;

    public Kopek(int id, String ad, String cins, int yas, String cinsiyet, double kilo,
                 String saglikDurumu, LocalDate gelisTarihi, int gunlukIlgiSaati, int cocukUyumu,
                 Boyut boyut) {
        super(id, ad, cins, yas, cinsiyet, kilo, saglikDurumu, gelisTarihi, gunlukIlgiSaati, cocukUyumu);
        this.boyut = boyut;
    }

    public Boyut getBoyut() {
        return boyut;
    }

    public void setBoyut(Boyut boyut) {
        this.boyut = boyut;
    }

    @Override
    public String getTur() {
        return "KOPEK";
    }

    @Override
    public String bakimBilgisi() {
        return "Günde 2 öğün köpek maması ve temiz su. Her gün yürüyüşe çıkarılmalı. "
                + "Boyutu: " + boyut + ".";
    }

    @Override
    public String siluetYolu() {
        return "resimler/kopek.jpg";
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
    public java.util.List<String> uygunAsilar() {
        return java.util.List.of("Karma aşı", "Kuduz", "Bronşit (Kennel)", "Leptospiroz", "İç parazit", "Dış parazit");
    }

    @Override
    public java.util.List<String> cinsler() {
        return java.util.List.of("Golden", "Labrador", "Kangal", "Akbaş", "Terrier", "Yorkshire Terrier", "Jack Russell Terrier",
                "Pug", "Beagle", "Poodle", "Alman Çoban", "Husky", "Chihuahua", "Pomeranian", "Doberman", "Rottweiler", "Boxer",
                "Dalmaçyalı", "Border Collie", "Fransız Bulldog", "Shih Tzu", "Cocker Spaniel", "Maltese", "Melez");
    }

    @Override
    public Integer kisirlastirmaYasiAy() {
        // AAHA: küçük ırk 6 ay; büyük ırk büyüme bitince (9-15 ay)
        switch (boyut) {
            case KUCUK: return 6;
            case BUYUK: return 12;
            default: return 9;
        }
    }

    @Override
    public java.util.Map<BakimTuru, Integer> bakimTakvimi() {
        // tüy haftada bir, tırnak ayda bir, banyo ayda bir, kulak/diş haftalık, pati 2 haftada bir
        return takvim(7, 30, 30, 7, 14);
    }
}
