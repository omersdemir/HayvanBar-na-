package barinak;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Bir hayvan için alınmış ziyaret randevusu. */
public class Ziyaret {
    /** Ziyaret saatleri (Salı-Pazar 10:00-18:00, her randevu 1 saat). */
    public static final List<LocalTime> SAATLER = List.of(
            LocalTime.of(10, 0), LocalTime.of(11, 0), LocalTime.of(12, 0), LocalTime.of(13, 0),
            LocalTime.of(14, 0), LocalTime.of(15, 0), LocalTime.of(16, 0), LocalTime.of(17, 0));
    /** En fazla kaç gün sonrasına randevu alınabilir. */
    public static final int EN_FAZLA_GUN = 14;

    private int id;
    private int hayvanId;
    private String ad;
    private String soyad;
    private String telefon;
    private LocalDate tarih;
    private LocalTime saat;

    public Ziyaret(int id, int hayvanId, String ad, String soyad, String telefon, LocalDate tarih, LocalTime saat) {
        this.id = id;
        this.hayvanId = hayvanId;
        this.ad = ad;
        this.soyad = soyad;
        this.telefon = telefon;
        this.tarih = tarih;
        this.saat = saat;
    }

    /** Barınak pazartesi kapalıdır. */
    public static boolean gunAcik(LocalDate gun) {
        return gun.getDayOfWeek() != DayOfWeek.MONDAY;
    }

    public int getId() { return id; }
    public int getHayvanId() { return hayvanId; }
    public String getAd() { return ad; }
    public String getSoyad() { return soyad; }
    public String getTelefon() { return telefon; }
    public LocalDate getTarih() { return tarih; }
    public LocalTime getSaat() { return saat; }
}
