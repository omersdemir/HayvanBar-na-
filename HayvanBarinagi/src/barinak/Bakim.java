package barinak;

import java.time.LocalDate;

/** Yapılmış bir bakımın geçmiş kaydı. */
public class Bakim {
    private int id;
    private int hayvanId;
    private BakimTuru tur;
    private LocalDate tarih;
    private String personel;

    public Bakim(int id, int hayvanId, BakimTuru tur, LocalDate tarih, String personel) {
        this.id = id;
        this.hayvanId = hayvanId;
        this.tur = tur;
        this.tarih = tarih;
        this.personel = personel;
    }

    public int getId() { return id; }
    public int getHayvanId() { return hayvanId; }
    public BakimTuru getTur() { return tur; }
    public LocalDate getTarih() { return tarih; }
    public String getPersonel() { return personel; }
}
