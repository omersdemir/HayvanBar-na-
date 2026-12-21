package barinak;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Hayvan sahiplerinin teslim istekleri ve barınaktan bağımsız ilanlar (ilan tablosu). */
public class IlanDAO extends Dao {

    static Ilan satirdanOlustur(ResultSet r) throws SQLException {
        Hayvan h = HayvanDAO.temelHayvan(r, "id", "tarih");
        Ilan i = new Ilan(r.getInt("id"), Ilan.Tip.valueOf(r.getString("tip")), Ilan.Durum.valueOf(r.getString("durum")),
                r.getString("sahip_ad"), r.getString("sahip_soyad"), r.getString("sahip_telefon"),
                r.getString("sahip_adres"), r.getString("aciklama"), tarih(r.getDate("tarih")), h);
        int hid = r.getInt("hayvan_id");
        i.setHayvanId(r.wasNull() ? null : hid);
        return i;
    }

    /**
     * Çip numarası şu an kullanılıyor mu: onay bekleyen/yayındaki bir ilanda ya da barınaktaki bir hayvanda.
     * (Sahiplendirilmiş bir hayvan aynı çiple yeniden teslim edilebilir.)
     */
    private static boolean cipKullaniliyor(Connection c, String cip) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT (SELECT COUNT(*) FROM ilan WHERE cip_no = ? AND durum IN ('BEKLIYOR','YAYINDA')) "
                + "+ (SELECT COUNT(*) FROM hayvan h WHERE h.cip_no = ? AND NOT EXISTS ("
                + "SELECT 1 FROM sahiplendirme s WHERE s.hayvan_id = h.id AND s.iade_tarihi IS NULL))")) {
            ps.setString(1, cip);
            ps.setString(2, cip);
            try (ResultSet r = ps.executeQuery()) {
                r.next();
                return r.getInt(1) > 0;
            }
        }
    }

    /**
     * Yeni isteği "Onay bekliyor" durumunda kaydeder, numarasını döndürür. Hayvanın çip numarası yoksa
     * sistem üretir (sahip, isteğinin durumunu bu çip numarası ve telefonuyla sorgular).
     */
    public int ekle(Ilan i) throws SQLException {
        Hayvan h = i.getHayvan();
        try (Connection c = baglan()) {
            if (h.getCipNo() == null) {
                h.setCipNo(yeniCipNo(c));
            } else if (cipKullaniliyor(c, h.getCipNo())) {
                throw new IslemHatasi("Bu çip numarasıyla zaten bekleyen veya yayında bir istek ya da barınakta bir hayvan var.");
            }
            return ekle(c, i, h);
        }
    }

    private int ekle(Connection c, Ilan i, Hayvan h) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO ilan (tip, durum, sahip_ad, sahip_soyad, sahip_telefon, sahip_adres, aciklama, tarih, "
                     + "tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gunluk_ilgi_saati, cocuk_uyumu, "
                     + "boyut, elle_tutulmaya_alismis, kaplumbaga_turu, kisirlastirildi, cip_no) "
                     + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, i.getTip().name());
            ps.setString(2, Ilan.Durum.BEKLIYOR.name());
            ps.setString(3, i.getSahipAd());
            ps.setString(4, i.getSahipSoyad());
            ps.setString(5, i.getSahipTelefon());
            ps.setString(6, i.getSahipAdres());
            ps.setString(7, i.getAciklama());
            ps.setDate(8, sqlTarih(LocalDate.now()));
            ps.setString(9, h.getTur());
            ps.setString(10, h.getAd());
            ps.setString(11, h.getCins());
            ps.setInt(12, h.getYas());
            ps.setInt(13, h.getYasAy());
            ps.setString(14, h.getCinsiyet());
            ps.setDouble(15, h.getKilo());
            ps.setString(16, h.getSaglikDurumu());
            ps.setInt(17, h.getGunlukIlgiSaati());
            ps.setInt(18, h.getCocukUyumu());
            ps.setString(19, h instanceof Kopek k ? k.getBoyut().name() : null);
            if (h instanceof Hamster hm) ps.setBoolean(20, hm.isElleTutulmayaAlismis());
            else ps.setNull(20, Types.BOOLEAN);
            ps.setString(21, h instanceof Kaplumbaga kp ? kp.getKaplumbagaTuru().name() : null);
            ps.setBoolean(22, h.isKisirlastirildi() && h.kisirlastirmaYasiAy() != null);
            ps.setString(23, h.getCipNo());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                k.next();
                i.setId(k.getInt(1));
                return i.getId();
            }
        }
    }

    /** durum null ise hepsi; en yeniler önce. */
    public List<Ilan> liste(Ilan.Durum durum) throws SQLException {
        List<Ilan> liste = new ArrayList<>();
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement(durum == null
                     ? "SELECT * FROM ilan ORDER BY id DESC"
                     : "SELECT * FROM ilan WHERE durum = ? ORDER BY id DESC")) {
            if (durum != null) ps.setString(1, durum.name());
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) liste.add(satirdanOlustur(r));
            }
        }
        return liste;
    }

    /** Çip numarasıyla en son isteği bulur (sahibin durum sorgusu). */
    public Ilan cipleBul(String cip) throws SQLException {
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM ilan WHERE cip_no = ? ORDER BY id DESC LIMIT 1")) {
            ps.setString(1, cip);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? satirdanOlustur(r) : null;
            }
        }
    }

    public Ilan bul(int id) throws SQLException {
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM ilan WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? satirdanOlustur(r) : null;
            }
        }
    }

    static void durumYaz(Connection c, int id, Ilan.Durum durum) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE ilan SET durum = ? WHERE id = ?")) {
            ps.setString(1, durum.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private Ilan bekleyeniBul(int id) throws SQLException {
        Ilan i = bul(id);
        if (i == null) throw new IslemHatasi("İstek bulunamadı.");
        if (i.getDurum() != Ilan.Durum.BEKLIYOR) {
            throw new IslemHatasi("Bu istek zaten sonuçlanmış (" + i.getDurum().getAd() + ").");
        }
        return i;
    }

    /**
     * Personel onayı. İlan ise çip numarası verilir ve yayına girer.
     * Teslim ise hayvan barınağa kaydedilir (uygun yer yoksa "Barınakta yer yok", istek beklemede kalır).
     */
    public Ilan onayla(int id, Integer yerId) throws SQLException {
        Ilan i = bekleyeniBul(id);
        if (i.getTip() == Ilan.Tip.ILAN) {
            try (Connection c = baglan();
                 PreparedStatement ps = c.prepareStatement(
                         "UPDATE ilan SET durum = 'YAYINDA', cip_no = COALESCE(cip_no, ?) WHERE id = ? AND durum = 'BEKLIYOR'")) {
                ps.setString(1, yeniCipNo(c));
                ps.setInt(2, id);
                ps.executeUpdate();
            }
        } else {
            Hayvan h = i.getHayvan();
            h.setId(0);
            h.setGelisTarihi(LocalDate.now());
            new Yerlestirme().kaydet(h, yerId);
            try (Connection c = baglan();
                 PreparedStatement ps = c.prepareStatement(
                         "UPDATE ilan SET durum = 'KABUL_EDILDI', hayvan_id = ?, cip_no = ? WHERE id = ?")) {
                ps.setInt(1, h.getId());
                ps.setString(2, h.getCipNo());
                ps.setInt(3, id);
                ps.executeUpdate();
            }
        }
        return bul(id);
    }

    public void reddet(int id) throws SQLException {
        bekleyeniBul(id);
        try (Connection c = baglan()) {
            durumYaz(c, id, Ilan.Durum.REDDEDILDI);
        }
    }
}
