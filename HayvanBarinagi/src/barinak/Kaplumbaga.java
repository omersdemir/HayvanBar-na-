package barinak;

import java.time.LocalDate;

public class Kaplumbaga extends Hayvan {

    private KaplumbagaTuru tur;

    public Kaplumbaga(int id, String ad, String cins, int yas, String cinsiyet, double kilo,
            String saglikDurumu, LocalDate gelisTarihi, int gunlukIlgiSaati, int cocukUyumu,
            KaplumbagaTuru tur) {
        super(id, ad, cins, yas, cinsiyet, kilo, saglikDurumu, gelisTarihi, gunlukIlgiSaati, cocukUyumu);
        this.tur = tur;
    }

    public KaplumbagaTuru getKaplumbagaTuru() {
        return tur;
    }

    public void setKaplumbagaTuru(KaplumbagaTuru tur) {
        this.tur = tur;
    }

    @Override
    public String getTur() {
        return "KAPLUMBAGA";
    }

    @Override
    public String bakimBilgisi() {
        if (tur == KaplumbagaTuru.SU) {
            return "Su kaplumbağası: temiz, ısıtılmış akvaryum suyu ve UV lamba. Haftada bir su değişimi.";
        }
        return "Kara kaplumbağası: kuru teraryum, UV lamba, yeşillik ağırlıklı beslenme.";
    }

    @Override
    public String siluetYolu() {
        return getKaplumbagaTuru() == KaplumbagaTuru.SU ? "resimler/kaplumbaga_su.jpg" : "resimler/kaplumbaga_kara.png";
    }

    @Override
    public double gunlukMamaGram() {
        return 30;
    }

    @Override
    public boolean tekYasamayiSever() {
        return tur == KaplumbagaTuru.SU;
    }

    @Override
    public java.util.List<String> uygunAsilar() {
        return java.util.List.of("İç parazit");
    }

    @Override
    public java.util.List<String> cinsler() {
        java.util.List<String> kara = java.util.List.of("Mahmuzlu kaplumbağa", "Rus kaplumbağası", "Hermann kaplumbağası",
                "Kenarlı kaplumbağa", "Sulcata", "Leopar kaplumbağası");
        java.util.List<String> su = java.util.List.of("Kırmızı yanaklı", "Sarı yanaklı", "Cumberland", "Benekli kaplumbağa",
                "Hazar kaplumbağası", "Harita kaplumbağası", "Misk kaplumbağası");
        // Kara kaplumbağasına sadece kara, su kaplumbağasına sadece su cinsleri seçilebilir
        if (tur == KaplumbagaTuru.KARA) return kara;
        if (tur == KaplumbagaTuru.SU) return su;
        java.util.List<String> hepsi = new java.util.ArrayList<>(kara);
        hepsi.addAll(su);
        return hepsi;
    }

    @Override
    public java.util.Map<BakimTuru, Integer> bakimTakvimi() {
        java.util.Map<BakimTuru, Integer> m = new java.util.EnumMap<>(BakimTuru.class);
        // Su kaplumbağası: haftalık su değişimi + aylık genel bakım (kabuk, gaga, tırnak); kara: aylık genel bakım
        if (tur == KaplumbagaTuru.SU) m.put(BakimTuru.SU_DEGISIMI, 7);
        m.put(BakimTuru.GENEL, 30);
        return m;
    }
}
