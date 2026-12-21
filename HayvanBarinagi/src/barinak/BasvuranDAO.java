package barinak;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class BasvuranDAO extends Dao {

    /** Aynı bağlantı (işlem/transaction) içinde ekler, yeni id'yi döndürür. */
    public int ekle(Connection c, Basvuran b) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO basvuran (ad, soyad, telefon, ev_tipi, bahce_var, gunluk_bos_vakit_saat, cocuk_var, "
                + "alerji_veya_rahatsizlik, daha_once_hayvan_bakti, evde_baska_hayvan, istenen_turler, "
                + "adres, yas, cinsiyet, evdeki_kisi_sayisi, yasam_alani, yalniz_yasiyor) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getAd());
            ps.setString(2, b.getSoyad());
            ps.setString(3, b.getTelefon());
            ps.setString(4, b.getEvTipi());
            ps.setBoolean(5, b.isBahceVar());
            ps.setInt(6, b.getGunlukBosVakitSaat());
            ps.setBoolean(7, b.isCocukVar());
            ps.setString(8, b.alerjiYazisi());
            ps.setBoolean(9, b.isDahaOnceHayvanBakti());
            ps.setBoolean(10, b.isEvdeBaskaHayvan());
            ps.setString(11, b.istenenTurlerYazisi());
            ps.setString(12, b.getAdres());
            ps.setInt(13, b.getYas());
            ps.setString(14, b.getCinsiyet());
            ps.setInt(15, b.getEvdekiKisiSayisi());
            ps.setString(16, b.getYasamAlani().name());
            ps.setBoolean(17, b.isYalnizYasiyor());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                k.next();
                b.setId(k.getInt(1));
                return b.getId();
            }
        }
    }

    public Basvuran bul(int id) throws SQLException {
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM basvuran WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) return null;
                Basvuran b = new Basvuran(r.getInt("id"), r.getString("ad"), r.getString("soyad"),
                        r.getString("telefon"), r.getString("ev_tipi"), r.getBoolean("bahce_var"),
                        r.getInt("gunluk_bos_vakit_saat"), r.getBoolean("cocuk_var"),
                        r.getBoolean("daha_once_hayvan_bakti"), r.getBoolean("evde_baska_hayvan"));
                b.setAlerjiTurleri(Basvuran.listeyeCevir(r.getString("alerji_veya_rahatsizlik")));
                b.setIstenenTurler(Basvuran.listeyeCevir(r.getString("istenen_turler")));
                b.setAdres(r.getString("adres"));
                b.setYas(r.getInt("yas"));
                b.setCinsiyet(r.getString("cinsiyet"));
                b.setEvdekiKisiSayisi(r.getInt("evdeki_kisi_sayisi"));
                String alan = r.getString("yasam_alani");
                if (alan != null) b.setYasamAlani(YasamAlani.valueOf(alan));
                b.setYalnizYasiyor(r.getBoolean("yalniz_yasiyor"));
                return b;
            }
        }
    }

    /** Hiçbir sahiplendirmede kullanılmayan başvuran kayıtlarını siler. */
    static void sahipsizleriSil(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            st.executeUpdate("DELETE FROM basvuran WHERE id NOT IN (SELECT basvuran_id FROM sahiplendirme)");
        }
    }
}
