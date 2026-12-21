package barinak;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AsiDAO extends Dao {

    /** Barınaktaki hayvanların aşıları, sonraki tarihe göre sıralı. */
    public List<Asi> liste() throws SQLException {
        List<Asi> liste = new ArrayList<>();
        try (Connection c = baglan();
             Statement st = c.createStatement();
             ResultSet r = st.executeQuery("SELECT a.* FROM asi a JOIN hayvan h ON h.id = a.hayvan_id "
                     + "WHERE NOT EXISTS (SELECT 1 FROM sahiplendirme s WHERE s.hayvan_id = h.id AND s.iade_tarihi IS NULL) "
                     + "ORDER BY a.sonraki_tarih IS NULL, a.sonraki_tarih, a.id")) {
            while (r.next()) {
                liste.add(new Asi(r.getInt("id"), r.getInt("hayvan_id"), r.getString("asi_adi"),
                        tarih(r.getDate("yapilma_tarihi")), tarih(r.getDate("sonraki_tarih"))));
            }
        }
        Asi.yenilenenleriIsaretle(liste);
        return liste;
    }

    public void ekle(Asi a) throws SQLException {
        if (a.getAsiAdi() == null || a.getAsiAdi().isBlank()) throw new IslemHatasi("Aşı adı boş olamaz.");
        if (a.getYapilmaTarihi() == null) throw new IslemHatasi("Yapılma tarihi gerekli.");
        if (a.getSonrakiTarih() != null && a.getSonrakiTarih().isBefore(a.getYapilmaTarihi())) {
            throw new IslemHatasi("Sonraki tarih, yapılma tarihinden önce olamaz.");
        }
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO asi (hayvan_id, asi_adi, yapilma_tarihi, sonraki_tarih) VALUES (?,?,?,?)")) {
            ps.setInt(1, a.getHayvanId());
            ps.setString(2, a.getAsiAdi().trim());
            ps.setDate(3, sqlTarih(a.getYapilmaTarihi()));
            ps.setDate(4, sqlTarih(a.getSonrakiTarih()));
            ps.executeUpdate();
        }
    }

    public void sil(int id) throws SQLException {
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement("DELETE FROM asi WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
