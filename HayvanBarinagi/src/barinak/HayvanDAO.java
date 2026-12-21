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
import java.util.Locale;

public class HayvanDAO extends Dao {
    private static final Locale TR = Locale.forLanguageTag("tr");

    /** Barınakta olan hayvanlar için koşul: etkin (iade edilmemiş) bir sahiplendirmesi yok. */
    private static final String BARINAKTA =
            "NOT EXISTS (SELECT 1 FROM sahiplendirme s WHERE s.hayvan_id = h.id AND s.iade_tarihi IS NULL)";

    /**
     * hayvan ve ilan tablolarındaki ortak sütunlardan Hayvan nesnesi oluşturur.
     * tarihSutunu: hayvan tablosunda gelis_tarihi, ilan tablosunda tarih.
     */
    static Hayvan temelHayvan(ResultSet r, String idSutunu, String tarihSutunu) throws SQLException {
        String boyut = r.getString("boyut");
        String kt = r.getString("kaplumbaga_turu");
        Hayvan h = Hayvan.olustur(
                r.getString("tur"), r.getInt(idSutunu), r.getString("ad"), r.getString("cins"),
                r.getInt("yas"), r.getString("cinsiyet"), r.getDouble("kilo"),
                r.getString("saglik_durumu"), tarih(r.getDate(tarihSutunu)),
                r.getInt("gunluk_ilgi_saati"), r.getInt("cocuk_uyumu"),
                boyut == null ? null : Boyut.valueOf(boyut),
                r.getBoolean("elle_tutulmaya_alismis"),
                kt == null ? null : KaplumbagaTuru.valueOf(kt));
        h.setYasAy(r.getInt("yas_ay"));
        h.setCipNo(r.getString("cip_no"));
        h.setKisirlastirildi(r.getBoolean("kisirlastirildi"));
        h.setKisirlastirmaTarihi(tarih(r.getDate("kisirlastirma_tarihi")));
        return h;
    }

    static Hayvan satirdanOlustur(ResultSet r) throws SQLException {
        Hayvan h = temelHayvan(r, "id", "gelis_tarihi");
        int yer = r.getInt("barinma_yeri_id");
        h.setBarinmaYeriId(r.wasNull() ? null : yer);
        h.setStresSeviyesi(r.getInt("stres_seviyesi"));
        return h;
    }

    /** Barınaktaki hayvanlar. ara boş değilse ad, cins, tür veya çip numarasında arar. */
    public List<Hayvan> barinaktakiler(String ara) throws SQLException {
        List<Hayvan> liste = new ArrayList<>();
        try (Connection c = baglan();
             Statement st = c.createStatement();
             ResultSet r = st.executeQuery("SELECT * FROM hayvan h WHERE " + BARINAKTA + " ORDER BY h.id")) {
            while (r.next()) {
                liste.add(satirdanOlustur(r));
            }
        }
        if (ara == null || ara.isBlank()) return liste;
        String a = ara.trim().toLowerCase(TR);
        List<Hayvan> bulunan = new ArrayList<>();
        for (Hayvan h : liste) {
            if (h.getAd().toLowerCase(TR).contains(a)
                    || (h.getCins() != null && h.getCins().toLowerCase(TR).contains(a))
                    || Hayvan.turAdi(h.getTur()).toLowerCase(TR).contains(a)
                    || (h.getCipNo() != null && h.getCipNo().contains(a.replace(" ", "")))) {
                bulunan.add(h);
            }
        }
        return bulunan;
    }

    public Hayvan bul(int id) throws SQLException {
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM hayvan WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? satirdanOlustur(r) : null;
            }
        }
    }

    /** Şu an sahiplendirilmiş mi? (iade edilen sahiplendirme sayılmaz) */
    public boolean sahiplendirildiMi(int id) throws SQLException {
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT 1 FROM sahiplendirme WHERE hayvan_id = ? AND iade_tarihi IS NULL")) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                return r.next();
            }
        }
    }

    /** id 0 ise ekler (yeni id'yi ve çip numarasını hayvana yazar), değilse günceller. */
    public void kaydet(Hayvan h) throws SQLException {
        try (Connection c = baglan()) {
            kaydet(c, h);
        }
    }

    /** Aynı bağlantı (işlem) içinde kaydeder. */
    public void kaydet(Connection c, Hayvan h) throws SQLException {
        boolean yeni = h.getId() == 0;
        if (yeni && h.getCipNo() == null) h.setCipNo(yeniCipNo(c));
        // Çip numarası ve stres sonradan formdan değişmez; kısırlaştırma tarihi işaret kalkınca silinir
        String sql = yeni
                ? "INSERT INTO hayvan (tur, ad, cins, yas, cinsiyet, kilo, saglik_durumu, gelis_tarihi, "
                  + "gunluk_ilgi_saati, cocuk_uyumu, boyut, elle_tutulmaya_alismis, kaplumbaga_turu, barinma_yeri_id, "
                  + "yas_ay, kisirlastirildi, kisirlastirma_tarihi, cip_no) "
                  + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"
                : "UPDATE hayvan SET tur=?, ad=?, cins=?, yas=?, cinsiyet=?, kilo=?, saglik_durumu=?, gelis_tarihi=?, "
                  + "gunluk_ilgi_saati=?, cocuk_uyumu=?, boyut=?, elle_tutulmaya_alismis=?, kaplumbaga_turu=?, "
                  + "barinma_yeri_id=?, yas_ay=?, kisirlastirildi=?, "
                  + "kisirlastirma_tarihi=IF(?, COALESCE(?, kisirlastirma_tarihi), NULL) WHERE id=?";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, h.getTur());
            ps.setString(2, h.getAd());
            ps.setString(3, h.getCins());
            ps.setInt(4, h.getYas());
            ps.setString(5, h.getCinsiyet());
            ps.setDouble(6, h.getKilo());
            ps.setString(7, h.getSaglikDurumu());
            ps.setDate(8, sqlTarih(h.getGelisTarihi()));
            ps.setInt(9, h.getGunlukIlgiSaati());
            ps.setInt(10, h.getCocukUyumu());
            // Türe özel sütunlar: diğer türlerde NULL
            ps.setString(11, h instanceof Kopek k ? k.getBoyut().name() : null);
            if (h instanceof Hamster hm) ps.setBoolean(12, hm.isElleTutulmayaAlismis());
            else ps.setNull(12, Types.BOOLEAN);
            ps.setString(13, h instanceof Kaplumbaga kp ? kp.getKaplumbagaTuru().name() : null);
            if (h.getBarinmaYeriId() == null) ps.setNull(14, Types.INTEGER);
            else ps.setInt(14, h.getBarinmaYeriId());
            ps.setInt(15, h.getYasAy());
            boolean kisir = h.isKisirlastirildi() && h.kisirlastirmaYasiAy() != null;
            ps.setBoolean(16, kisir);
            if (yeni) {
                ps.setDate(17, kisir ? sqlTarih(h.getKisirlastirmaTarihi()) : null);
                ps.setString(18, h.getCipNo());
            } else {
                ps.setBoolean(17, kisir);
                ps.setDate(18, sqlTarih(h.getKisirlastirmaTarihi()));
                ps.setInt(19, h.getId());
            }
            ps.executeUpdate();
            if (yeni) {
                try (ResultSet k = ps.getGeneratedKeys()) {
                    if (k.next()) h.setId(k.getInt(1));
                }
            }
        }
        BarinmaYeriDAO.dolulukGuncelle(c);
    }

    /** Kısırlaştırma kaydı (Kısırlaştırma panelinden). */
    public void kisirlastir(int id, LocalDate tarih) throws SQLException {
        Hayvan h = bul(id);
        if (h == null) throw new IslemHatasi("Hayvan bulunamadı.");
        if (h.kisirlastirmaYasiAy() == null) {
            throw new IslemHatasi(Hayvan.turAdi(h.getTur()) + " türünde kısırlaştırma uygulanmaz.");
        }
        if (tarih == null) tarih = LocalDate.now();
        if (tarih.isAfter(LocalDate.now())) throw new IslemHatasi("Kısırlaştırma tarihi ileri bir tarih olamaz.");
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE hayvan SET kisirlastirildi = TRUE, kisirlastirma_tarihi = ? WHERE id = ?")) {
            ps.setDate(1, sqlTarih(tarih));
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void sil(int id) throws SQLException {
        try (Connection c = baglan()) {
            try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM sahiplendirme WHERE hayvan_id = ?")) {
                ps.setInt(1, id);
                try (ResultSet r = ps.executeQuery()) {
                    if (r.next()) {
                        throw new IslemHatasi("Sahiplendirme geçmişi olan hayvan silinemez (belge kaydı korunur).");
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE ilan SET hayvan_id = NULL WHERE hayvan_id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM hayvan WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            BarinmaYeriDAO.dolulukGuncelle(c);
        }
    }

    /**
     * Çip numarası olmayan ya da eski biçimde (11 hane dışında) olan kayıtlara yeni 11 haneli numara verir
     * (Kurulum çağırır). Barınağa teslim edilmiş ilanlar, barınaktaki hayvanla aynı numarayı alır.
     */
    static void eksikCipleriDoldur(Connection c) throws SQLException {
        String eksik = "(cip_no IS NULL OR CHAR_LENGTH(cip_no) <> " + Cip.HANE + ")";
        List<Integer> idler = new ArrayList<>();
        try (Statement st = c.createStatement();
             ResultSet r = st.executeQuery("SELECT id FROM hayvan WHERE " + eksik)) {
            while (r.next()) idler.add(r.getInt(1));
        }
        try (PreparedStatement ps = c.prepareStatement("UPDATE hayvan SET cip_no = ? WHERE id = ?")) {
            for (int id : idler) {
                ps.setString(1, yeniCipNo(c));
                ps.setInt(2, id);
                ps.executeUpdate();
            }
        }
        try (Statement st = c.createStatement()) {
            st.executeUpdate("UPDATE ilan i JOIN hayvan h ON h.id = i.hayvan_id SET i.cip_no = h.cip_no "
                    + "WHERE i.cip_no IS NULL OR i.cip_no <> h.cip_no");
        }
        idler.clear();
        try (Statement st = c.createStatement();
             ResultSet r = st.executeQuery("SELECT id FROM ilan WHERE " + eksik)) {
            while (r.next()) idler.add(r.getInt(1));
        }
        try (PreparedStatement ps = c.prepareStatement("UPDATE ilan SET cip_no = ? WHERE id = ?")) {
            for (int id : idler) {
                ps.setString(1, yeniCipNo(c));
                ps.setInt(2, id);
                ps.executeUpdate();
            }
        }
        if (!idler.isEmpty()) System.out.println(idler.size() + " ilana 11 haneli çip numarası verildi.");
    }
}
