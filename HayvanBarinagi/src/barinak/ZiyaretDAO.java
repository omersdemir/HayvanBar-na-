package barinak;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Ziyaret randevuları ve ziyaretlere göre stres hesabı. */
public class ZiyaretDAO extends Dao {
    private static final DateTimeFormatter TR_TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private static Ziyaret satirdanOlustur(ResultSet r) throws SQLException {
        Time t = r.getTime("saat");
        return new Ziyaret(r.getInt("id"), r.getInt("hayvan_id"), r.getString("ad"), r.getString("soyad"),
                r.getString("telefon"), tarih(r.getDate("tarih")), t == null ? null : t.toLocalTime());
    }

    /** Bir hayvanın tüm ziyaret tarihleri. */
    public List<LocalDate> tarihler(int hayvanId) throws SQLException {
        List<LocalDate> liste = new ArrayList<>();
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement("SELECT tarih FROM ziyaret WHERE hayvan_id = ?")) {
            ps.setInt(1, hayvanId);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) liste.add(tarih(r.getDate(1)));
            }
        }
        return liste;
    }

    /** O gün o hayvan için dolu olan saatler. */
    public List<LocalTime> doluSaatler(int hayvanId, LocalDate gun) throws SQLException {
        List<LocalTime> liste = new ArrayList<>();
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement("SELECT saat FROM ziyaret WHERE hayvan_id = ? AND tarih = ?")) {
            ps.setInt(1, hayvanId);
            ps.setDate(2, sqlTarih(gun));
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) liste.add(r.getTime(1).toLocalTime());
            }
        }
        return liste;
    }

    /** Seçilebilecek saatler: ziyaret saatleri içinden dolu olmayanlar ve (bugünse) geçmemiş olanlar. */
    public List<LocalTime> bosSaatler(int hayvanId, LocalDate gun) throws SQLException {
        List<LocalTime> bos = new ArrayList<>();
        if (!Ziyaret.gunAcik(gun)) return bos;
        List<LocalTime> dolu = doluSaatler(hayvanId, gun);
        LocalDateTime simdi = LocalDateTime.now();
        for (LocalTime s : Ziyaret.SAATLER) {
            if (!dolu.contains(s) && gun.atTime(s).isAfter(simdi)) bos.add(s);
        }
        return bos;
    }

    /** Randevu alır. Kurallar: barınaktaki hayvan, 14 gün içinde, açık gün ve boş saat, stres sınırı. */
    public void ekle(Ziyaret z) throws SQLException {
        Hayvan h = new HayvanDAO().bul(z.getHayvanId());
        if (h == null || new HayvanDAO().sahiplendirildiMi(h.getId())) throw new IslemHatasi("Hayvan barınakta değil.");
        LocalDate bugun = LocalDate.now();
        if (z.getTarih() == null) throw new IslemHatasi("Ziyaret tarihi seçilmeli.");
        if (z.getTarih().isBefore(bugun)) throw new IslemHatasi("Geçmiş bir güne randevu alınamaz.");
        if (z.getTarih().isAfter(bugun.plusDays(Ziyaret.EN_FAZLA_GUN))) {
            throw new IslemHatasi("En fazla " + Ziyaret.EN_FAZLA_GUN + " gün sonrasına randevu alınabilir.");
        }
        if (!Ziyaret.gunAcik(z.getTarih())) throw new IslemHatasi("Barınak pazartesi günleri ziyarete kapalıdır.");
        if (z.getSaat() == null || !bosSaatler(h.getId(), z.getTarih()).contains(z.getSaat())) {
            throw new IslemHatasi("Seçilen saat dolu ya da ziyaret saatleri dışında. Başka bir saat seçin.");
        }

        List<LocalDate> tarihler = tarihler(h.getId());
        int simdiki = Stres.hesapla(tarihler, bugun);
        if (simdiki > Stres.KAPALI_SINIRI) {
            throw new IslemHatasi(h.getAd() + " şu an yüksek stres altında (" + simdiki + "/100). Ziyarete geçici olarak kapalı.");
        }
        tarihler.add(z.getTarih());
        int sonra = Stres.hesapla(tarihler, z.getTarih());
        if (sonra > Stres.KAPALI_SINIRI) {
            throw new IslemHatasi(h.getAd() + " o hafta çok fazla ziyaret aldı. Bu randevuyla stresi " + sonra
                    + "/100 olur; başka bir hafta seçin.");
        }

        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO ziyaret (hayvan_id, ad, soyad, telefon, tarih, saat) VALUES (?,?,?,?,?,?)")) {
            ps.setInt(1, h.getId());
            ps.setString(2, z.getAd());
            ps.setString(3, z.getSoyad());
            ps.setString(4, z.getTelefon());
            ps.setDate(5, sqlTarih(z.getTarih()));
            ps.setTime(6, Time.valueOf(z.getSaat()));
            ps.executeUpdate();
        }
        stresleriGuncelle();
    }

    /** Bugünden sonraki (bugün dahil) randevular, tarihe göre. */
    public List<Ziyaret> yaklasanlar() throws SQLException {
        List<Ziyaret> liste = new ArrayList<>();
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM ziyaret WHERE tarih >= ? ORDER BY tarih, saat, id")) {
            ps.setDate(1, sqlTarih(LocalDate.now()));
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) liste.add(satirdanOlustur(r));
            }
        }
        return liste;
    }

    public void sil(int id) throws SQLException {
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement("DELETE FROM ziyaret WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
        stresleriGuncelle();
    }

    /** Tüm hayvanların stres seviyesini ziyaretlere göre bugün için yeniden hesaplar ve kaydeder. */
    public void stresleriGuncelle() throws SQLException {
        Map<Integer, List<LocalDate>> ziyaretler = new HashMap<>();
        Map<Integer, Integer> kayitli = new HashMap<>();
        try (Connection c = baglan(); Statement st = c.createStatement()) {
            try (ResultSet r = st.executeQuery("SELECT hayvan_id, tarih FROM ziyaret")) {
                while (r.next()) ziyaretler.computeIfAbsent(r.getInt(1), k -> new ArrayList<>()).add(tarih(r.getDate(2)));
            }
            try (ResultSet r = st.executeQuery("SELECT id, stres_seviyesi FROM hayvan")) {
                while (r.next()) kayitli.put(r.getInt(1), r.getInt(2));
            }
            LocalDate bugun = LocalDate.now();
            try (PreparedStatement ps = c.prepareStatement("UPDATE hayvan SET stres_seviyesi = ? WHERE id = ?")) {
                for (Map.Entry<Integer, Integer> e : kayitli.entrySet()) {
                    int yeni = Stres.hesapla(ziyaretler.getOrDefault(e.getKey(), List.of()), bugun);
                    if (yeni != e.getValue()) {
                        ps.setInt(1, yeni);
                        ps.setInt(2, e.getKey());
                        ps.executeUpdate();
                    }
                }
            }
        }
    }

    static String tarihYaz(LocalDate d) {
        return d.format(TR_TARIH);
    }
}
