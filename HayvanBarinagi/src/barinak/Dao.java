package barinak;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;

/** DAO sınıflarının ortak yardımcıları. */
public abstract class Dao {

    protected Connection baglan() throws SQLException {
        try {
            return Baglanti.baglan();
        } catch (IOException e) {
            throw new SQLException("veritabani.properties dosyası okunamadı: " + e.getMessage());
        }
    }

    protected static LocalDate tarih(Date d) {
        return d == null ? null : d.toLocalDate();
    }

    protected static Date sqlTarih(LocalDate t) {
        return t == null ? null : Date.valueOf(t);
    }

    /** Hayvan ve ilan tablolarında kullanılmamış yeni bir çip numarası. */
    protected static String yeniCipNo(Connection c) throws SQLException {
        while (true) {
            String cip = Cip.uret();
            try (java.sql.PreparedStatement ps = c.prepareStatement(
                    "SELECT (SELECT COUNT(*) FROM hayvan WHERE cip_no = ?) + (SELECT COUNT(*) FROM ilan WHERE cip_no = ?)")) {
                ps.setString(1, cip);
                ps.setString(2, cip);
                try (java.sql.ResultSet r = ps.executeQuery()) {
                    r.next();
                    if (r.getInt(1) == 0) return cip;
                }
            }
        }
    }
}
