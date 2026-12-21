package barinak;

import java.time.LocalDate;

/**
 * Bir sahiplendirme kaydı. Hayvan ya barınaktandır (hayvanId) ya da bağımsız bir ilandandır (ilanId).
 * Sahiplendirmeden sonra 14 gün içinde çip numarasıyla iade edilebilir.
 */
public class Sahiplendirme {
    public static final int IADE_SURESI_GUN = 14;

    private int id;
    private Integer hayvanId;
    private int basvuranId;
    private LocalDate tarih;
    private Integer ilanId;
    private LocalDate iadeTarihi;
    private String iadeNedeni;

    public Sahiplendirme(int id, Integer hayvanId, int basvuranId, LocalDate tarih) {
        this.id = id;
        this.hayvanId = hayvanId;
        this.basvuranId = basvuranId;
        this.tarih = tarih;
    }

    /** İade edilebilecek son gün. */
    public LocalDate sonIadeGunu() {
        return tarih.plusDays(IADE_SURESI_GUN);
    }

    public boolean iadeEdildi() {
        return iadeTarihi != null;
    }

    public boolean iadeEdilebilir(LocalDate bugun) {
        return !iadeEdildi() && !bugun.isAfter(sonIadeGunu());
    }

    public boolean barinaktanMi() {
        return ilanId == null;
    }

    public int getId() { return id; }
    public Integer getHayvanId() { return hayvanId; }
    public int getBasvuranId() { return basvuranId; }
    public LocalDate getTarih() { return tarih; }
    public Integer getIlanId() { return ilanId; }
    public void setIlanId(Integer ilanId) { this.ilanId = ilanId; }
    public LocalDate getIadeTarihi() { return iadeTarihi; }
    public void setIadeTarihi(LocalDate iadeTarihi) { this.iadeTarihi = iadeTarihi; }
    public String getIadeNedeni() { return iadeNedeni; }
    public void setIadeNedeni(String iadeNedeni) { this.iadeNedeni = iadeNedeni; }
}
