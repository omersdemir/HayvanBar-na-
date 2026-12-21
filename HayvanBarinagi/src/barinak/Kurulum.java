package barinak;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Sunucu açılırken veritabanını son hale getirir (eksik tablo/sütun ekleme, doluluk düzeltme). */
public class Kurulum extends Dao {

    /** Personel kullanıcıları: ad, tuz, şifre özeti (şifrenin kendisi saklanmaz). */
    private static final String[][] KULLANICILAR = {
            {"Mensure_Duygu", "2579e6c0e7ea2baaa1c03489fbb30762", "6174c49195b6a3ac1cea64bace12a8e9aa82f35e24b5eef60c8156cc49c170d3"},
            {"omer_demir", "18306ca00fa6fb452754cfaae071de94", "8a13dee7300f11e206da01b0540f155d7b6833902c3824264da7b4754eb6c138"},
    };

    public void hazirla() throws SQLException {
        try (Connection c = baglan(); Statement st = c.createStatement()) {
            sutunEkle(c, "basvuran", "istenen_turler", "VARCHAR(100) DEFAULT 'Fark etmez'");
            sutunEkle(c, "basvuran", "adres", "VARCHAR(255)");
            sutunEkle(c, "basvuran", "yas", "INT");
            sutunEkle(c, "basvuran", "cinsiyet", "VARCHAR(20)");
            sutunEkle(c, "basvuran", "evdeki_kisi_sayisi", "INT");
            // 2026-12-13: yeni sahiplenme formu (yaşam alanı, yalnız yaşıyor)
            sutunEkle(c, "basvuran", "yasam_alani", "VARCHAR(20)");
            sutunEkle(c, "basvuran", "yalniz_yasiyor", "BOOLEAN NOT NULL DEFAULT FALSE");

            // 2026-12-12: çip, yaş (ay), kısırlaştırma, stres
            sutunEkle(c, "hayvan", "cip_no", "VARCHAR(15)");
            sutunEkle(c, "hayvan", "yas_ay", "INT NOT NULL DEFAULT 0");
            if (sutunEkle(c, "hayvan", "kisirlastirildi", "BOOLEAN NOT NULL DEFAULT FALSE")) {
                // Eski kayıtlarda sağlık durumuna "kısırlaştırılmış" yazılmışsa işaretlenir
                st.executeUpdate("UPDATE hayvan SET kisirlastirildi = TRUE "
                        + "WHERE saglik_durumu LIKE '%kısırlaştırıl%' AND tur IN ('KEDI','KOPEK','TAVSAN')");
            }
            sutunEkle(c, "hayvan", "kisirlastirma_tarihi", "DATE");
            sutunEkle(c, "hayvan", "stres_seviyesi", "INT NOT NULL DEFAULT 0");

            // Hayvan sahiplerinin teslim istekleri ve bağımsız ilanlar
            st.executeUpdate("CREATE TABLE IF NOT EXISTS ilan ("
                    + "id INT PRIMARY KEY AUTO_INCREMENT, "
                    + "tip VARCHAR(10) NOT NULL, "
                    + "durum VARCHAR(20) NOT NULL, "
                    + "sahip_ad VARCHAR(50) NOT NULL, "
                    + "sahip_soyad VARCHAR(50) NOT NULL, "
                    + "sahip_telefon VARCHAR(15) NOT NULL, "
                    + "sahip_adres VARCHAR(255), "
                    + "aciklama VARCHAR(500), "
                    + "tarih DATE NOT NULL, "
                    + "tur VARCHAR(20) NOT NULL, "
                    + "ad VARCHAR(50) NOT NULL, "
                    + "cins VARCHAR(30), "
                    + "yas INT, "
                    + "yas_ay INT NOT NULL DEFAULT 0, "
                    + "cinsiyet VARCHAR(10), "
                    + "kilo DECIMAL(5,2), "
                    + "saglik_durumu VARCHAR(100), "
                    + "gunluk_ilgi_saati INT, "
                    + "cocuk_uyumu INT, "
                    + "boyut VARCHAR(10), "
                    + "elle_tutulmaya_alismis BOOLEAN, "
                    + "kaplumbaga_turu VARCHAR(10), "
                    + "kisirlastirildi BOOLEAN NOT NULL DEFAULT FALSE, "
                    + "kisirlastirma_tarihi DATE, "
                    + "cip_no VARCHAR(15), "
                    + "hayvan_id INT, "
                    + "FOREIGN KEY (hayvan_id) REFERENCES hayvan(id) ON DELETE SET NULL)");

            // Sahiplendirme: ilandan da olabilir (hayvan_id boş), 14 gün içinde iade edilebilir
            sutunNullYap(c, "sahiplendirme", "hayvan_id", "INT NULL");
            sutunEkle(c, "sahiplendirme", "ilan_id", "INT NULL, ADD CONSTRAINT fk_sahiplendirme_ilan "
                    + "FOREIGN KEY (ilan_id) REFERENCES ilan(id)");
            sutunEkle(c, "sahiplendirme", "iade_tarihi", "DATE");
            sutunEkle(c, "sahiplendirme", "iade_nedeni", "VARCHAR(255)");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS bakim ("
                    + "id INT PRIMARY KEY AUTO_INCREMENT, "
                    + "hayvan_id INT NOT NULL, "
                    + "tur VARCHAR(20) NOT NULL, "
                    + "tarih DATE NOT NULL, "
                    + "personel VARCHAR(50), "
                    + "FOREIGN KEY (hayvan_id) REFERENCES hayvan(id) ON DELETE CASCADE)");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS ziyaret ("
                    + "id INT PRIMARY KEY AUTO_INCREMENT, "
                    + "hayvan_id INT NOT NULL, "
                    + "ad VARCHAR(50) NOT NULL, "
                    + "soyad VARCHAR(50) NOT NULL, "
                    + "telefon VARCHAR(15) NOT NULL, "
                    + "tarih DATE NOT NULL, "
                    + "saat TIME NOT NULL, "
                    + "FOREIGN KEY (hayvan_id) REFERENCES hayvan(id) ON DELETE CASCADE)");

            HayvanDAO.eksikCipleriDoldur(c);

            st.executeUpdate("CREATE TABLE IF NOT EXISTS kullanici ("
                    + "id INT PRIMARY KEY AUTO_INCREMENT, "
                    + "kullanici_adi VARCHAR(50) NOT NULL UNIQUE, "
                    + "tuz VARCHAR(64) NOT NULL, "
                    + "sifre_ozeti VARCHAR(128) NOT NULL)");
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT IGNORE INTO kullanici (kullanici_adi, tuz, sifre_ozeti) VALUES (?,?,?)")) {
                for (String[] k : KULLANICILAR) {
                    ps.setString(1, k[0]);
                    ps.setString(2, k[1]);
                    ps.setString(3, k[2]);
                    ps.executeUpdate();
                }
            }
            BarinmaYeriDAO.dolulukGuncelle(c);
        }
        new ZiyaretDAO().stresleriGuncelle();
    }

    /** Sütun NOT NULL ise boş bırakılabilir yapar. */
    private void sutunNullYap(Connection c, String tablo, String sutun, String tanim) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT IS_NULLABLE FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?")) {
            ps.setString(1, tablo);
            ps.setString(2, sutun);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next() || "YES".equals(r.getString(1))) return;
            }
        }
        try (Statement st = c.createStatement()) {
            st.executeUpdate("ALTER TABLE " + tablo + " MODIFY " + sutun + " " + tanim);
            System.out.println(tablo + "." + sutun + " artık boş bırakılabilir.");
        }
    }

    /** Sütun yoksa ekler; eklediyse true döner. */
    private boolean sutunEkle(Connection c, String tablo, String sutun, String tanim) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?")) {
            ps.setString(1, tablo);
            ps.setString(2, sutun);
            try (ResultSet r = ps.executeQuery()) {
                r.next();
                if (r.getInt(1) > 0) return false;
            }
        }
        try (Statement st = c.createStatement()) {
            st.executeUpdate("ALTER TABLE " + tablo + " ADD COLUMN " + sutun + " " + tanim);
            System.out.println(tablo + "." + sutun + " sütunu eklendi.");
        }
        return true;
    }
}
