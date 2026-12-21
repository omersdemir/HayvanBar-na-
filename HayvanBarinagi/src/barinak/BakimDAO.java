package barinak;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Periyodik bakım geçmişi (bakim tablosu). */
public class BakimDAO extends Dao {

    /** "Bakımı tamamla": bugünün tarihiyle geçmişe kaydeder, böylece sayaç sıfırlanır. */
    public void tamamla(Hayvan h, BakimTuru tur, String personel) throws SQLException {
        if (!h.bakimTakvimi().containsKey(tur)) {
            throw new IslemHatasi(tur.getAd() + " " + Hayvan.turAdi(h.getTur()).toLowerCase(java.util.Locale.forLanguageTag("tr"))
                    + " için tanımlı bir bakım değil.");
        }
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO bakim (hayvan_id, tur, tarih, personel) VALUES (?,?,?,?)")) {
            ps.setInt(1, h.getId());
            ps.setString(2, tur.name());
            ps.setDate(3, sqlTarih(LocalDate.now()));
            ps.setString(4, personel);
            ps.executeUpdate();
        }
    }

    /** hayvan id -> (bakım türü -> son yapılma tarihi) */
    public Map<Integer, Map<BakimTuru, LocalDate>> sonTarihler() throws SQLException {
        Map<Integer, Map<BakimTuru, LocalDate>> m = new HashMap<>();
        try (Connection c = baglan();
             Statement st = c.createStatement();
             ResultSet r = st.executeQuery("SELECT hayvan_id, tur, MAX(tarih) AS son FROM bakim GROUP BY hayvan_id, tur")) {
            while (r.next()) {
                m.computeIfAbsent(r.getInt("hayvan_id"), k -> new EnumMap<>(BakimTuru.class))
                        .put(BakimTuru.valueOf(r.getString("tur")), tarih(r.getDate("son")));
            }
        }
        return m;
    }

    /** Son yapılan bakımlar (en yeni önce). */
    public List<Bakim> gecmis(int enFazla) throws SQLException {
        List<Bakim> liste = new ArrayList<>();
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM bakim ORDER BY tarih DESC, id DESC LIMIT ?")) {
            ps.setInt(1, enFazla);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    liste.add(new Bakim(r.getInt("id"), r.getInt("hayvan_id"), BakimTuru.valueOf(r.getString("tur")),
                            tarih(r.getDate("tarih")), r.getString("personel")));
                }
            }
        }
        return liste;
    }
}
