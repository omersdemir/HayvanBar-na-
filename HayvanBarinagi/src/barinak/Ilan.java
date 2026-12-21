package barinak;

import java.time.LocalDate;

/**
 * Hayvan sahibinin isteği: hayvanını barınağa teslim etmek (TESLIM) ya da barınaktan bağımsız
 * sahiplendirme ilanı açmak (ILAN). Her istek önce personelin onayına gider.
 * Bir ilan bir hayvan içerir (Hayvan nesnesi, barınak hayvanlarından ayrı tutulur).
 */
public class Ilan {
    public enum Tip { TESLIM, ILAN }

    public enum Durum {
        BEKLIYOR("Onay bekliyor"),
        YAYINDA("Yayında"),
        KABUL_EDILDI("Barınağa alındı"),
        REDDEDILDI("Reddedildi"),
        SAHIPLENDIRILDI("Sahiplendirildi");

        private final String ad;

        Durum(String ad) {
            this.ad = ad;
        }

        public String getAd() {
            return ad;
        }
    }

    private int id;
    private Tip tip;
    private Durum durum;
    private String sahipAd;
    private String sahipSoyad;
    private String sahipTelefon;
    private String sahipAdres;
    private String aciklama;
    private LocalDate tarih;
    private Hayvan hayvan;
    /** Teslim kabul edilince barınakta oluşan hayvan kaydı. */
    private Integer hayvanId;

    public Ilan(int id, Tip tip, Durum durum, String sahipAd, String sahipSoyad, String sahipTelefon,
            String sahipAdres, String aciklama, LocalDate tarih, Hayvan hayvan) {
        this.id = id;
        this.tip = tip;
        this.durum = durum;
        this.sahipAd = sahipAd;
        this.sahipSoyad = sahipSoyad;
        this.sahipTelefon = sahipTelefon;
        this.sahipAdres = sahipAdres;
        this.aciklama = aciklama;
        this.tarih = tarih;
        this.hayvan = hayvan;
    }

    /** Herkese açık listede sahibin adı: "Ayşe Y." */
    public String sahipKisaAd() {
        return sahipAd + (sahipSoyad == null || sahipSoyad.isEmpty() ? "" : " " + sahipSoyad.charAt(0) + ".");
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Tip getTip() { return tip; }
    public Durum getDurum() { return durum; }
    public void setDurum(Durum durum) { this.durum = durum; }
    public String getSahipAd() { return sahipAd; }
    public String getSahipSoyad() { return sahipSoyad; }
    public String getSahipTelefon() { return sahipTelefon; }
    public String getSahipAdres() { return sahipAdres; }
    public String getAciklama() { return aciklama; }
    public LocalDate getTarih() { return tarih; }
    public Hayvan getHayvan() { return hayvan; }
    public Integer getHayvanId() { return hayvanId; }
    public void setHayvanId(Integer hayvanId) { this.hayvanId = hayvanId; }
}
