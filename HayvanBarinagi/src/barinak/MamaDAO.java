package barinak;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MamaDAO extends Dao {

    /** Her tür için stok; günlük tüketim barınaktaki hayvanlara göre hesaplanmış olarak. */
    public List<MamaStogu> liste() throws SQLException {
        List<MamaStogu> liste = new ArrayList<>();
        try (Connection c = baglan();
             Statement st = c.createStatement();
             ResultSet r = st.executeQuery("SELECT * FROM mama_stogu")) {
            while (r.next()) {
                liste.add(new MamaStogu(r.getString("tur"), r.getInt("stok_gram")));
            }
        }
        // Tür sırasını sabitle
        liste.sort((a, b) -> sira(a.getTur()) - sira(b.getTur()));
        List<Hayvan> hayvanlar = new HayvanDAO().barinaktakiler(null);
        for (MamaStogu m : liste) {
            m.tuketimHesapla(hayvanlar);
        }
        return liste;
    }

    private static int sira(String tur) {
        for (int i = 0; i < Hayvan.TURLER.length; i++) {
            if (Hayvan.TURLER[i].equals(tur)) return i;
        }
        return 99;
    }

    /** Stoka gram ekler (eksi değer düzeltme içindir; stok eksiye düşemez). */
    public void ekle(String tur, int gram) throws SQLException {
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE mama_stogu SET stok_gram = GREATEST(0, stok_gram + ?) WHERE tur = ?")) {
            ps.setInt(1, gram);
            ps.setString(2, tur);
            if (ps.executeUpdate() == 0) throw new IslemHatasi("Bilinmeyen mama türü: " + tur);
        }
    }
}
