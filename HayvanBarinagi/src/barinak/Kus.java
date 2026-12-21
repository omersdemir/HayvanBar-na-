package barinak;

import java.time.LocalDate;

public class Kus extends Hayvan {

    public Kus(int id, String ad, String cins, int yas, String cinsiyet, double kilo,
            String saglikDurumu, LocalDate gelisTarihi, int gunlukIlgiSaati, int cocukUyumu) {
        super(id, ad, cins, yas, cinsiyet, kilo, saglikDurumu, gelisTarihi, gunlukIlgiSaati, cocukUyumu);
    }

    @Override
    public String getTur() {
        return "KUS";
    }

    @Override
    public String bakimBilgisi() {
        return "Her gün taze yem ve su. Kafes haftada bir temizlenmeli; günlük kafes dışı uçuş iyi gelir.";
    }

    @Override
    public String siluetYolu() {
        return "resimler/kus.png";
    }

    @Override
    public double gunlukMamaGram() {
        return 20;
    }

    @Override
    public java.util.List<String> uygunAsilar() {
        return java.util.List.of("Polyomavirüs", "İç parazit", "Dış parazit");
    }

    @Override
    public java.util.List<String> cinsler() {
        return java.util.List.of("Muhabbet", "Kanarya", "Sultan papağanı", "Cennet papağanı", "Jako papağanı", "Forpus",
                "Ara papağanı", "Zebra ispinozu", "Gould ispinozu", "Japon bülbülü");
    }

    @Override
    public java.util.Map<BakimTuru, Integer> bakimTakvimi() {
        // Kuşlarda sadece genel bakım: kafes temizliği, gaga, tırnak ve tüy kontrolü (haftalık)
        java.util.Map<BakimTuru, Integer> m = new java.util.EnumMap<>(BakimTuru.class);
        m.put(BakimTuru.GENEL, 7);
        return m;
    }
}
