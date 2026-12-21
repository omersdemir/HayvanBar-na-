package barinak;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.Map;

/**
 * Tüm hayvanların ortak özellikleri. Soyut sınıftır: doğrudan "Hayvan" oluşturulamaz,
 * Kedi, Kopek, Kus, Tavsan, Hamster veya Kaplumbaga oluşturulur.
 */
public abstract class Hayvan {
    private int id;
    private String ad;
    private String cins;
    private int yas;
    private String cinsiyet;
    private double kilo;
    private String saglikDurumu;
    private LocalDate gelisTarihi;
    private int gunlukIlgiSaati;
    private int cocukUyumu;
    private Integer barinmaYeriId;
    /** 11 haneli çip numarası (sistem üretir ya da hayvan sahibi yazar, ör. 79212345678). */
    private String cipNo;
    /** Yaşın yıl dışındaki ay kısmı (0-11). Kayıttaki yaş = yas yıl + yasAy ay. */
    private int yasAy;
    private boolean kisirlastirildi;
    private LocalDate kisirlastirmaTarihi;
    /** 0-100 arası stres puanı; ziyaretlere göre Stres sınıfı hesaplar. */
    private int stresSeviyesi;

    public Hayvan(int id, String ad, String cins, int yas, String cinsiyet, double kilo,
            String saglikDurumu, LocalDate gelisTarihi, int gunlukIlgiSaati, int cocukUyumu) {
        this.id = id;
        this.ad = ad;
        this.cins = cins;
        this.yas = yas;
        this.cinsiyet = cinsiyet;
        this.kilo = kilo;
        this.saglikDurumu = saglikDurumu;
        this.gelisTarihi = gelisTarihi;
        this.gunlukIlgiSaati = gunlukIlgiSaati;
        this.cocukUyumu = cocukUyumu;
    }

    /** Tek bir yerden tür koduna göre doğru alt sınıfı oluşturur. */
    public static Hayvan olustur(String tur, int id, String ad, String cins, int yas, String cinsiyet,
            double kilo, String saglikDurumu, LocalDate gelisTarihi, int gunlukIlgiSaati, int cocukUyumu,
            Boyut boyut, boolean elleTutulmayaAlismis, KaplumbagaTuru kaplumbagaTuru) {
        switch (tur) {
            case "KEDI":
                return new Kedi(id, ad, cins, yas, cinsiyet, kilo, saglikDurumu, gelisTarihi, gunlukIlgiSaati, cocukUyumu);
            case "KOPEK":
                return new Kopek(id, ad, cins, yas, cinsiyet, kilo, saglikDurumu, gelisTarihi, gunlukIlgiSaati, cocukUyumu,
                        boyut == null ? Boyut.NORMAL : boyut);
            case "KUS":
                return new Kus(id, ad, cins, yas, cinsiyet, kilo, saglikDurumu, gelisTarihi, gunlukIlgiSaati, cocukUyumu);
            case "TAVSAN":
                return new Tavsan(id, ad, cins, yas, cinsiyet, kilo, saglikDurumu, gelisTarihi, gunlukIlgiSaati, cocukUyumu);
            case "HAMSTER":
                return new Hamster(id, ad, cins, yas, cinsiyet, kilo, saglikDurumu, gelisTarihi, gunlukIlgiSaati, cocukUyumu,
                        elleTutulmayaAlismis);
            case "KAPLUMBAGA":
                return new Kaplumbaga(id, ad, cins, yas, cinsiyet, kilo, saglikDurumu, gelisTarihi, gunlukIlgiSaati, cocukUyumu,
                        kaplumbagaTuru == null ? KaplumbagaTuru.KARA : kaplumbagaTuru);
            default:
                throw new IslemHatasi("Bilinmeyen hayvan türü: " + tur);
        }
    }

    /** Tür kodunun ekranda görünen adı. */
    public static String turAdi(String tur) {
        switch (tur) {
            case "KEDI": return "Kedi";
            case "KOPEK": return "Köpek";
            case "KUS": return "Kuş";
            case "TAVSAN": return "Tavşan";
            case "HAMSTER": return "Hamster";
            case "KAPLUMBAGA": return "Kaplumbağa";
            default: return tur;
        }
    }

    public static final String[] TURLER = {"KEDI", "KOPEK", "KUS", "TAVSAN", "HAMSTER", "KAPLUMBAGA"};

    // ---- Alt sınıfların farklı uyguladığı metotlar ----

    /** Veritabanındaki tür kodu (KEDI, KOPEK, ...). */
    public abstract String getTur();

    public abstract String bakimBilgisi();

    public abstract String siluetYolu();

    /** Bu türe yapılan aşılar (Asi.TUM_ASILAR içinden). */
    public abstract java.util.List<String> uygunAsilar();

    /** Bu türün seçilebilen cinsleri. Başka türün cinsi seçilemez. */
    public abstract java.util.List<String> cinsler();

    /** Günlük mama ihtiyacı (gram). */
    public abstract double gunlukMamaGram();

    /** Barınma yerinde tek mi kalmalı? (kedi, köpek, hamster) */
    public boolean tekKalir() {
        return false;
    }

    /** Evde başka hayvan istemez mi? (puanlamada kullanılır: kedi, hamster, su kaplumbağası) */
    public boolean tekYasamayiSever() {
        return false;
    }

    /**
     * Kısırlaştırma için önerilen en erken yaş (ay). null: bu türde rutin kısırlaştırma yapılmaz.
     * Kaynak: AAHA (kedi 5 ay; küçük köpek 6 ay, büyük köpek büyüme bitince 9-15 ay),
     * House Rabbit Society (tavşan: erkek ~4 ay, dişi ~5 ay). Kuş, hamster ve kaplumbağada ameliyat riski yüksektir.
     */
    public Integer kisirlastirmaYasiAy() {
        return null;
    }

    /** Bu türün periyodik bakımları ve kaç günde bir yapılacakları. */
    public abstract Map<BakimTuru, Integer> bakimTakvimi();

    /** 5 temel bakımı (tüy, tırnak, banyo, hijyen, pati) olan türler için kısa yol. */
    protected static Map<BakimTuru, Integer> takvim(int tuy, int tirnak, int banyo, int hijyen, int pati) {
        Map<BakimTuru, Integer> m = new EnumMap<>(BakimTuru.class);
        m.put(BakimTuru.TUY, tuy);
        m.put(BakimTuru.TIRNAK, tirnak);
        m.put(BakimTuru.BANYO, banyo);
        m.put(BakimTuru.HIJYEN, hijyen);
        m.put(BakimTuru.PATI, pati);
        return m;
    }

    /** Bugünkü yaşı (ay): kayıttaki yaş + geliş tarihinden bu yana geçen aylar. */
    public int guncelYasAy(LocalDate bugun) {
        int ay = yas * 12 + yasAy;
        if (gelisTarihi != null && gelisTarihi.isBefore(bugun)) {
            ay += (int) ChronoUnit.MONTHS.between(gelisTarihi, bugun);
        }
        return ay;
    }

    public KisirlastirmaDurumu kisirlastirmaDurumu(LocalDate bugun) {
        Integer sinir = kisirlastirmaYasiAy();
        if (sinir == null) return KisirlastirmaDurumu.UYGULANMAZ;
        if (kisirlastirildi) return KisirlastirmaDurumu.YAPILDI;
        return guncelYasAy(bugun) >= sinir ? KisirlastirmaDurumu.ZAMANI_GELDI : KisirlastirmaDurumu.BEKLIYOR;
    }

    /** Stres sınırı aşıldıysa hayvan ziyarete kapalıdır. */
    public boolean ziyaretAcik() {
        return stresSeviyesi <= Stres.KAPALI_SINIRI;
    }

    // ---- Getter / setter ----

    public String getCipNo() { return cipNo; }
    public void setCipNo(String cipNo) { this.cipNo = cipNo; }

    public int getYasAy() { return yasAy; }
    public void setYasAy(int yasAy) { this.yasAy = yasAy; }

    public boolean isKisirlastirildi() { return kisirlastirildi; }
    public void setKisirlastirildi(boolean kisirlastirildi) { this.kisirlastirildi = kisirlastirildi; }

    public LocalDate getKisirlastirmaTarihi() { return kisirlastirmaTarihi; }
    public void setKisirlastirmaTarihi(LocalDate kisirlastirmaTarihi) { this.kisirlastirmaTarihi = kisirlastirmaTarihi; }

    public int getStresSeviyesi() { return stresSeviyesi; }
    public void setStresSeviyesi(int stresSeviyesi) { this.stresSeviyesi = stresSeviyesi; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getCins() { return cins; }
    public void setCins(String cins) { this.cins = cins; }

    public int getYas() { return yas; }
    public void setYas(int yas) { this.yas = yas; }

    public String getCinsiyet() { return cinsiyet; }
    public void setCinsiyet(String cinsiyet) { this.cinsiyet = cinsiyet; }

    public double getKilo() { return kilo; }
    public void setKilo(double kilo) { this.kilo = kilo; }

    public String getSaglikDurumu() { return saglikDurumu; }
    public void setSaglikDurumu(String saglikDurumu) { this.saglikDurumu = saglikDurumu; }

    public LocalDate getGelisTarihi() { return gelisTarihi; }
    public void setGelisTarihi(LocalDate gelisTarihi) { this.gelisTarihi = gelisTarihi; }

    public int getGunlukIlgiSaati() { return gunlukIlgiSaati; }
    public void setGunlukIlgiSaati(int gunlukIlgiSaati) { this.gunlukIlgiSaati = gunlukIlgiSaati; }

    public int getCocukUyumu() { return cocukUyumu; }
    public void setCocukUyumu(int cocukUyumu) { this.cocukUyumu = cocukUyumu; }

    public Integer getBarinmaYeriId() { return barinmaYeriId; }
    public void setBarinmaYeriId(Integer barinmaYeriId) { this.barinmaYeriId = barinmaYeriId; }
}
