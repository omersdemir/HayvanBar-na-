package barinak;

import java.time.LocalDate;

public class Tavsan extends Hayvan {

    public Tavsan(int id, String ad, String cins, int yas, String cinsiyet, double kilo,
            String saglikDurumu, LocalDate gelisTarihi, int gunlukIlgiSaati, int cocukUyumu) {
        super(id, ad, cins, yas, cinsiyet, kilo, saglikDurumu, gelisTarihi, gunlukIlgiSaati, cocukUyumu);
    }

    @Override
    public String getTur() {
        return "TAVSAN";
    }

    @Override
    public String bakimBilgisi() {
        return "Sınırsız kuru ot, günlük taze yeşillik ve temiz su. Tırnakları ayda bir kontrol edilmeli.";
    }

    @Override
    public String siluetYolu() {
        return "resimler/tavsan.png";
    }

    @Override
    public double gunlukMamaGram() {
        return 100;
    }

    @Override
    public java.util.List<String> uygunAsilar() {
        return java.util.List.of("Myxomatosis", "RHD (Viral hemorajik)", "İç parazit", "Dış parazit");
    }

    @Override
    public java.util.List<String> cinsler() {
        return java.util.List.of("Hollanda Lop", "Mini Lop", "Fransız Lop", "Aslan başlı", "Angora", "Rex", "Hollanda cüce",
                "Hollanda tavşanı", "Flaman devi", "Kaliforniya", "Yeni Zelanda", "Hotot", "Melez");
    }

    @Override
    public Integer kisirlastirmaYasiAy() {
        // House Rabbit Society: erkek yaklaşık 4 ay, dişi en erken 5 ay
        return "DISI".equals(getCinsiyet()) ? 5 : 4;
    }

    @Override
    public java.util.Map<BakimTuru, Integer> bakimTakvimi() {
        // Tavşan suyla yıkanmaz: "banyo ve temizlik" kafes, kum ve leke temizliğidir (haftalık). Tırnak 6 haftada bir.
        return takvim(7, 42, 7, 7, 30);
    }
}
