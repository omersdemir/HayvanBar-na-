package barinak;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BarinmaYeriDAO extends Dao {

    /** Tüm barınma yerleri, içlerindeki hayvanlarla birlikte. */
    public List<BarinmaYeri> hepsi() throws SQLException {
        List<BarinmaYeri> yerler = new ArrayList<>();
        try (Connection c = baglan();
             Statement st = c.createStatement();
             ResultSet r = st.executeQuery("SELECT * FROM barinma_yeri ORDER BY id")) {
            while (r.next()) {
                String boyut = r.getString("boyut");
                yerler.add(BarinmaYeri.olustur(r.getString("alan_tipi"), r.getInt("id"), r.getString("ad"),
                        r.getInt("kapasite"), boyut == null ? null : Boyut.valueOf(boyut)));
            }
        }
        for (Hayvan h : new HayvanDAO().barinaktakiler(null)) {
            if (h.getBarinmaYeriId() == null) continue;
            for (BarinmaYeri y : yerler) {
                if (y.getId() == h.getBarinmaYeriId()) y.getHayvanlar().add(h);
            }
        }
        return yerler;
    }

    public BarinmaYeri bul(int id) throws SQLException {
        for (BarinmaYeri y : hepsi()) {
            if (y.getId() == id) return y;
        }
        return null;
    }

    public void ekle(String ad, String alanTipi, Boyut boyut, int kapasite) throws SQLException {
        if (ad == null || ad.isBlank()) throw new IslemHatasi("Barınma yeri adı boş olamaz.");
        if (kapasite < 1) throw new IslemHatasi("Kapasite en az 1 olmalı.");
        BarinmaYeri.olustur(alanTipi, 0, ad, kapasite, boyut); // geçerli tip mi kontrolü
        // Boyut sadece köpek kulübesinde girilir
        Boyut kayitBoyutu = "KOPEK_KULUBESI".equals(alanTipi) ? (boyut == null ? Boyut.NORMAL : boyut) : null;
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO barinma_yeri (ad, alan_tipi, boyut, kapasite, doluluk) VALUES (?,?,?,?,0)")) {
            ps.setString(1, ad.trim());
            ps.setString(2, alanTipi);
            ps.setString(3, kayitBoyutu == null ? null : kayitBoyutu.name());
            ps.setInt(4, kapasite);
            ps.executeUpdate();
        }
    }

    public void sil(int id) throws SQLException {
        BarinmaYeri y = bul(id);
        if (y == null) throw new IslemHatasi("Barınma yeri bulunamadı.");
        if (y.getDoluluk() > 0) throw new IslemHatasi("Önce hayvanları başka yere taşıyın.");
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement("DELETE FROM barinma_yeri WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** doluluk sütununu hayvan tablosuna göre yeniden hesaplar. */
    public static void dolulukGuncelle(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            st.executeUpdate("UPDATE barinma_yeri b SET doluluk = "
                    + "(SELECT COUNT(*) FROM hayvan h WHERE h.barinma_yeri_id = b.id)");
        }
    }
}
