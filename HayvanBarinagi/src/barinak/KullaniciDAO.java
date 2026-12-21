package barinak;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Personel kullanıcılarını doğrular. */
public class KullaniciDAO extends Dao {

    /** Kullanıcı adı ve şifre doğruysa kullanıcı adını, değilse null döndürür. */
    public String dogrula(String kullaniciAdi, String sifre) throws SQLException {
        if (kullaniciAdi == null || sifre == null || kullaniciAdi.isBlank() || sifre.isEmpty()) return null;
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT kullanici_adi, tuz, sifre_ozeti FROM kullanici WHERE kullanici_adi = ?")) {
            ps.setString(1, kullaniciAdi.trim());
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) return null;
                return Sifre.dogruMu(sifre, r.getString("tuz"), r.getString("sifre_ozeti"))
                        ? r.getString("kullanici_adi") : null;
            }
        }
    }
}
