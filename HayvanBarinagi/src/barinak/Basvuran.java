package barinak;

import java.util.ArrayList;
import java.util.List;

public class Basvuran {
    private int id;
    private String ad;
    private String soyad;
    private String telefon;
    private String evTipi; // APARTMAN veya MUSTAKIL
    private boolean bahceVar;
    private int gunlukBosVakitSaat;
    private boolean cocukVar;
    /** Alerji/rahatsızlık olan türler. Boşsa "Yok". */
    private List<String> alerjiTurleri = new ArrayList<>();
    private boolean dahaOnceHayvanBakti;
    private boolean evdeBaskaHayvan;
    private String adres;
    private int yas;
    /** KADIN, ERKEK veya BELIRTILMEDI */
    private String cinsiyet;
    private int evdekiKisiSayisi;
    /** İstenen türler. Boşsa "Fark etmez". */
    private List<String> istenenTurler = new ArrayList<>();
    private YasamAlani yasamAlani;
    private boolean yalnizYasiyor;

    public Basvuran(int id, String ad, String soyad, String telefon, String evTipi, boolean bahceVar,
            int gunlukBosVakitSaat, boolean cocukVar, boolean dahaOnceHayvanBakti, boolean evdeBaskaHayvan) {
        this.id = id;
        this.ad = ad;
        this.soyad = soyad;
        this.telefon = telefon;
        this.evTipi = evTipi;
        this.bahceVar = bahceVar;
        this.gunlukBosVakitSaat = gunlukBosVakitSaat;
        this.cocukVar = cocukVar;
        this.dahaOnceHayvanBakti = dahaOnceHayvanBakti;
        this.evdeBaskaHayvan = evdeBaskaHayvan;
    }

    /** Virgüllü yazıyı ("KEDI,HAMSTER") listeye çevirir; "Yok"/"Fark etmez"/boş ise boş liste. */
    public static List<String> listeyeCevir(String yazi) {
        List<String> liste = new ArrayList<>();
        if (yazi == null) return liste;
        for (String parca : yazi.split(",")) {
            String t = parca.trim();
            for (String tur : Hayvan.TURLER) {
                if (tur.equals(t) && !liste.contains(t)) liste.add(t);
            }
        }
        return liste;
    }

    public String alerjiYazisi() {
        return alerjiTurleri.isEmpty() ? "Yok" : String.join(",", alerjiTurleri);
    }

    public String istenenTurlerYazisi() {
        return istenenTurler.isEmpty() ? "Fark etmez" : String.join(",", istenenTurler);
    }

    public boolean alerjisiVar(String tur) {
        return alerjiTurleri.contains(tur);
    }

    public boolean turIstiyor(String tur) {
        return istenenTurler.isEmpty() || istenenTurler.contains(tur);
    }

    /** Yaşam alanı; eski kayıtlarda yoksa ev tipi ve bahçeden tahmin edilir. */
    public YasamAlani getYasamAlani() {
        return yasamAlani != null ? yasamAlani : YasamAlani.eskiKayittan(evTipi, bahceVar);
    }

    /** Yaşam alanını ve ona bağlı ev tipi/bahçe bilgisini birlikte ayarlar. */
    public void setYasamAlani(YasamAlani yasamAlani) {
        this.yasamAlani = yasamAlani;
        if (yasamAlani != null) {
            this.evTipi = yasamAlani.evTipi();
            this.bahceVar = yasamAlani.bahceVar();
        }
    }

    public BosVakit getBosVakit() { return BosVakit.saattan(gunlukBosVakitSaat); }
    public boolean isYalnizYasiyor() { return yalnizYasiyor; }
    public void setYalnizYasiyor(boolean yalnizYasiyor) { this.yalnizYasiyor = yalnizYasiyor; }

    public String getAdres() { return adres; }
    public void setAdres(String adres) { this.adres = adres; }
    public int getYas() { return yas; }
    public void setYas(int yas) { this.yas = yas; }
    public String getCinsiyet() { return cinsiyet; }
    public void setCinsiyet(String cinsiyet) { this.cinsiyet = cinsiyet; }
    public int getEvdekiKisiSayisi() { return evdekiKisiSayisi; }
    public void setEvdekiKisiSayisi(int evdekiKisiSayisi) { this.evdekiKisiSayisi = evdekiKisiSayisi; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getAd() { return ad; }
    public String getSoyad() { return soyad; }
    public String getTelefon() { return telefon; }
    public String getEvTipi() { return evTipi; }
    public boolean isBahceVar() { return bahceVar; }
    public int getGunlukBosVakitSaat() { return gunlukBosVakitSaat; }
    public boolean isCocukVar() { return cocukVar; }
    public List<String> getAlerjiTurleri() { return alerjiTurleri; }
    public void setAlerjiTurleri(List<String> alerjiTurleri) { this.alerjiTurleri = alerjiTurleri; }
    public boolean isDahaOnceHayvanBakti() { return dahaOnceHayvanBakti; }
    public boolean isEvdeBaskaHayvan() { return evdeBaskaHayvan; }
    public List<String> getIstenenTurler() { return istenenTurler; }
    public void setIstenenTurler(List<String> istenenTurler) { this.istenenTurler = istenenTurler; }
}
