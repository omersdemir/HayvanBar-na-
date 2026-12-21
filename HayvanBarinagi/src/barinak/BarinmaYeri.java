package barinak;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Hayvanların kaldığı yer (kedi ünitesi, köpek kulübesi, kuş kafesi...).
 * Ortak kurallar burada, türe özel kurallar alt sınıflarda (ozelKural).
 */
public abstract class BarinmaYeri {
    private static final Locale TR = Locale.forLanguageTag("tr");

    private int id;
    private String ad;
    private int kapasite;
    /** Şu an burada kalan hayvanlar (DAO doldurur). */
    private List<Hayvan> hayvanlar = new ArrayList<>();

    public BarinmaYeri(int id, String ad, int kapasite) {
        this.id = id;
        this.ad = ad;
        this.kapasite = kapasite;
    }

    /** Tip koduna göre doğru alt sınıfı oluşturur. */
    public static BarinmaYeri olustur(String alanTipi, int id, String ad, int kapasite, Boyut boyut) {
        switch (alanTipi) {
            case "KEDI_UNITESI": return new KediUnitesi(id, ad, kapasite);
            case "KOPEK_KULUBESI": return new KopekKulubesi(id, ad, kapasite, boyut == null ? Boyut.NORMAL : boyut);
            case "KUS_KAFESI": return new KusKafesi(id, ad, kapasite, boyut);
            case "TAVSAN_KUMESI": return new TavsanKumesi(id, ad, kapasite, boyut);
            case "HAMSTER_KAFESI": return new HamsterKafesi(id, ad, kapasite);
            case "KAPLUMBAGA_TERARYUMU": return new KaplumbagaTeraryumu(id, ad, kapasite);
            case "KAPLUMBAGA_AKVARYUMU": return new KaplumbagaAkvaryumu(id, ad, kapasite);
            default: throw new IslemHatasi("Bilinmeyen barınma yeri tipi: " + alanTipi);
        }
    }

    public static final String[] TIPLER = {"KEDI_UNITESI", "KOPEK_KULUBESI", "KUS_KAFESI", "TAVSAN_KUMESI",
            "HAMSTER_KAFESI", "KAPLUMBAGA_TERARYUMU", "KAPLUMBAGA_AKVARYUMU"};

    /** Program için tip kodu (KUS_KAFESI gibi). */
    public abstract String getAlanTipi();

    /** Ekranda görünen tip adı. */
    public abstract String tipAdi();

    /** Bu yere hangi tür hayvan konur (KEDI, KOPEK, ...). */
    public abstract String kabulEttigiTur();

    /** Boyutu olan yerler (köpek kulübesi, kuş kafesi, tavşan kümesi) bunu ezer. */
    public Boyut getBoyut() {
        return null;
    }

    /**
     * Hayvan buraya konabilir mi? Konabilirse null, konamazsa nedenini döndürür.
     * Hayvan zaten buradaysa (güncelleme) kendisi hesaba katılmaz.
     */
    public String yerlestirmeKuralKontrol(Hayvan hayvan) {
        if (!hayvan.getTur().equals(kabulEttigiTur())) {
            return ad + " sadece " + Hayvan.turAdi(kabulEttigiTur()).toLowerCase(TR) + " içindir.";
        }
        List<Hayvan> digerleri = new ArrayList<>();
        for (Hayvan h : hayvanlar) {
            if (hayvan.getId() == 0 || h.getId() != hayvan.getId()) {
                digerleri.add(h);
            }
        }
        if (digerleri.size() >= kapasite) {
            return ad + " dolu.";
        }
        if (hayvan.tekKalir() && !digerleri.isEmpty()) {
            return Hayvan.turAdi(hayvan.getTur()) + " barınma yerinde tek kalmalı.";
        }
        for (Hayvan diger : digerleri) {
            if (!diger.getTur().equals(hayvan.getTur())) {
                return "Farklı türler aynı yerde kalamaz.";
            }
            if (!cinsAyni(diger.getCins(), hayvan.getCins())) {
                return ad + " içinde " + diger.getCins() + " cinsi var; sadece aynı cins konabilir.";
            }
        }
        return ozelKural(hayvan, digerleri);
    }

    /** Türe özel ek kural. Varsayılan: ek kural yok. */
    protected String ozelKural(Hayvan hayvan, List<Hayvan> digerleri) {
        return null;
    }

    private static boolean cinsAyni(String a, String b) {
        String x = a == null ? "" : a.trim().toLowerCase(TR);
        String y = b == null ? "" : b.trim().toLowerCase(TR);
        return x.equals(y);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public int getKapasite() { return kapasite; }
    public void setKapasite(int kapasite) { this.kapasite = kapasite; }

    public int getDoluluk() { return hayvanlar.size(); }

    public List<Hayvan> getHayvanlar() { return hayvanlar; }

    public boolean bosYerVar() { return getDoluluk() < kapasite; }
}
