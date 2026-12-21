package barinak;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SahiplendirmeDAO extends Dao {
    private static final DateTimeFormatter TR_TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    /** Belge ve liste için sahiplendirme + hayvan + başvuran (+ ilandan geldiyse ilan) bir arada. */
    public record Kayit(Sahiplendirme sahiplendirme, Hayvan hayvan, Basvuran basvuran, Ilan ilan) { }

    /** İade sonucu: kayıt ve (barınak hayvanıysa) yerleştiği barınma yeri. */
    public record IadeSonucu(Kayit kayit, String yerAdi) { }

    private static Sahiplendirme satirdanOlustur(ResultSet r) throws SQLException {
        int hid = r.getInt("hayvan_id");
        Integer hayvanId = r.wasNull() ? null : hid;
        Sahiplendirme s = new Sahiplendirme(r.getInt("id"), hayvanId, r.getInt("basvuran_id"), tarih(r.getDate("tarih")));
        int iid = r.getInt("ilan_id");
        s.setIlanId(r.wasNull() ? null : iid);
        s.setIadeTarihi(tarih(r.getDate("iade_tarihi")));
        s.setIadeNedeni(r.getString("iade_nedeni"));
        return s;
    }

    private Kayit kayitOlustur(Sahiplendirme s) throws SQLException {
        Basvuran b = new BasvuranDAO().bul(s.getBasvuranId());
        if (s.getIlanId() != null) {
            Ilan i = new IlanDAO().bul(s.getIlanId());
            return new Kayit(s, i == null ? null : i.getHayvan(), b, i);
        }
        return new Kayit(s, new HayvanDAO().bul(s.getHayvanId()), b, null);
    }

    private static int sahiplendirmeEkle(Connection c, Integer hayvanId, Integer ilanId, int basvuranId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO sahiplendirme (hayvan_id, ilan_id, basvuran_id, tarih) VALUES (?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            if (hayvanId == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, hayvanId);
            if (ilanId == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, ilanId);
            ps.setInt(3, basvuranId);
            ps.setDate(4, sqlTarih(LocalDate.now()));
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                k.next();
                return k.getInt(1);
            }
        }
    }

    /**
     * Barınak hayvanı: başvuranı kaydeder, sahiplendirme kaydını oluşturur ve barınma yerini boşaltır.
     * Hepsi tek işlemde (transaction) yapılır: biri başarısız olursa hiçbiri kaydedilmez.
     */
    public int sahiplendir(Basvuran b, int hayvanId) throws SQLException {
        HayvanDAO hayvanDao = new HayvanDAO();
        if (hayvanDao.bul(hayvanId) == null) throw new IslemHatasi("Hayvan bulunamadı.");
        if (hayvanDao.sahiplendirildiMi(hayvanId)) throw new IslemHatasi("Bu hayvan zaten sahiplendirilmiş.");

        try (Connection c = baglan()) {
            c.setAutoCommit(false);
            try {
                int basvuranId = new BasvuranDAO().ekle(c, b);
                int id = sahiplendirmeEkle(c, hayvanId, null, basvuranId);
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE hayvan SET barinma_yeri_id = NULL WHERE id = ?")) {
                    ps.setInt(1, hayvanId);
                    ps.executeUpdate();
                }
                BarinmaYeriDAO.dolulukGuncelle(c);
                c.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Bağımsız ilandaki hayvanı sahiplendirir; ilan kapanır (Sahiplendirildi). */
    public int ilanSahiplendir(Basvuran b, int ilanId) throws SQLException {
        Ilan ilan = new IlanDAO().bul(ilanId);
        if (ilan == null) throw new IslemHatasi("İlan bulunamadı.");
        if (ilan.getDurum() != Ilan.Durum.YAYINDA) throw new IslemHatasi("Bu ilan artık yayında değil.");

        try (Connection c = baglan()) {
            c.setAutoCommit(false);
            try {
                int basvuranId = new BasvuranDAO().ekle(c, b);
                int id = sahiplendirmeEkle(c, null, ilanId, basvuranId);
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE ilan SET durum = 'SAHIPLENDIRILDI' WHERE id = ? AND durum = 'YAYINDA'")) {
                    ps.setInt(1, ilanId);
                    if (ps.executeUpdate() == 0) throw new IslemHatasi("Bu ilan artık yayında değil.");
                }
                c.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Kayit> liste() throws SQLException {
        List<Sahiplendirme> kayitlar = new ArrayList<>();
        try (Connection c = baglan();
             Statement st = c.createStatement();
             ResultSet r = st.executeQuery("SELECT * FROM sahiplendirme ORDER BY id DESC")) {
            while (r.next()) kayitlar.add(satirdanOlustur(r));
        }
        List<Kayit> sonuc = new ArrayList<>();
        for (Sahiplendirme s : kayitlar) sonuc.add(kayitOlustur(s));
        return sonuc;
    }

    /** Etkin (iade edilmemiş) sahiplendirme sayısı. */
    public int etkinSayisi() throws SQLException {
        try (Connection c = baglan();
             Statement st = c.createStatement();
             ResultSet r = st.executeQuery("SELECT COUNT(*) FROM sahiplendirme WHERE iade_tarihi IS NULL")) {
            r.next();
            return r.getInt(1);
        }
    }

    public Kayit bul(int id) throws SQLException {
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM sahiplendirme WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? kayitOlustur(satirdanOlustur(r)) : null;
            }
        }
    }

    /**
     * Sahiplendirme kaydını siler (yazdırma ekranı). İade edilmemiş bir barınak sahiplendirmesinde hayvan
     * artık barınakta olmadığı için hayvanın barınak kaydı da (aşı, bakım, ziyaret geçmişiyle) silinir;
     * yoksa hayvan yeri olmadan barınakta görünürdü. Başka kaydı olmayan başvuran da silinir.
     * Silinen hayvanın adını (silindiyse) döndürür.
     */
    public String sil(int id) throws SQLException {
        Kayit k = bul(id);
        if (k == null) throw new IslemHatasi("Sahiplendirme kaydı bulunamadı.");
        Sahiplendirme s = k.sahiplendirme();
        boolean hayvanSilinir = s.barinaktanMi() && !s.iadeEdildi() && s.getHayvanId() != null;

        try (Connection c = baglan()) {
            c.setAutoCommit(false);
            try {
                if (hayvanSilinir) {
                    try (PreparedStatement ps = c.prepareStatement("DELETE FROM sahiplendirme WHERE hayvan_id = ?")) {
                        ps.setInt(1, s.getHayvanId());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement("DELETE FROM hayvan WHERE id = ?")) {
                        ps.setInt(1, s.getHayvanId());
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = c.prepareStatement("DELETE FROM sahiplendirme WHERE id = ?")) {
                        ps.setInt(1, id);
                        ps.executeUpdate();
                    }
                }
                BasvuranDAO.sahipsizleriSil(c);
                BarinmaYeriDAO.dolulukGuncelle(c);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
        return hayvanSilinir && k.hayvan() != null ? k.hayvan().getAd() : null;
    }

    /** Çip numarasıyla en son sahiplendirmeyi bulur (barınak hayvanı veya ilan hayvanı). */
    public Kayit cipleBul(String cipNo) throws SQLException {
        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT s.* FROM sahiplendirme s "
                     + "LEFT JOIN hayvan h ON h.id = s.hayvan_id "
                     + "LEFT JOIN ilan i ON i.id = s.ilan_id "
                     + "WHERE h.cip_no = ? OR i.cip_no = ? ORDER BY s.id DESC LIMIT 1")) {
            ps.setString(1, cipNo);
            ps.setString(2, cipNo);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? kayitOlustur(satirdanOlustur(r)) : null;
            }
        }
    }

    /** İade edilebilir mi? Edilemiyorsa nedeni; edilebiliyorsa null. */
    public static String iadeEngeli(Kayit k, LocalDate bugun) {
        if (k == null) return "Bu çip numarasıyla bir sahiplendirme bulunamadı.";
        Sahiplendirme s = k.sahiplendirme();
        if (s.iadeEdildi()) return "Bu hayvan " + s.getIadeTarihi().format(TR_TARIH) + " tarihinde zaten iade edilmiş.";
        if (!s.iadeEdilebilir(bugun)) {
            return Sahiplendirme.IADE_SURESI_GUN + " günlük iade süresi " + s.sonIadeGunu().format(TR_TARIH)
                    + " tarihinde doldu. Lütfen barınakla iletişime geçin.";
        }
        return null;
    }

    /**
     * İade: barınak hayvanı barınağa döner (uygun boş yere yerleşir; yer yoksa yeri boş kalır),
     * ilan hayvanı eski sahibine döner ve ilan yeniden yayına girer.
     */
    public IadeSonucu iadeEt(String cipNo, String neden) throws SQLException {
        Kayit k = cipleBul(cipNo);
        String engel = iadeEngeli(k, LocalDate.now());
        if (engel != null) throw new IslemHatasi(engel);
        Sahiplendirme s = k.sahiplendirme();

        // Yer, iade öncesi barınak durumuna göre seçilir (bu hayvan henüz barınakta sayılmaz)
        BarinmaYeri yer = null;
        if (s.barinaktanMi() && k.hayvan() != null) {
            List<BarinmaYeri> uygun = Yerlestirme.uygunYerler(k.hayvan(), new BarinmaYeriDAO().hepsi());
            if (!uygun.isEmpty()) yer = uygun.get(0);
        }

        try (Connection c = baglan()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE sahiplendirme SET iade_tarihi = ?, iade_nedeni = ? WHERE id = ? AND iade_tarihi IS NULL")) {
                    ps.setDate(1, sqlTarih(LocalDate.now()));
                    ps.setString(2, neden == null || neden.isBlank() ? null : neden.trim());
                    ps.setInt(3, s.getId());
                    if (ps.executeUpdate() == 0) throw new IslemHatasi("Bu sahiplendirme zaten iade edilmiş.");
                }
                if (s.barinaktanMi()) {
                    try (PreparedStatement ps = c.prepareStatement("UPDATE hayvan SET barinma_yeri_id = ? WHERE id = ?")) {
                        if (yer == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, yer.getId());
                        ps.setInt(2, s.getHayvanId());
                        ps.executeUpdate();
                    }
                    BarinmaYeriDAO.dolulukGuncelle(c);
                } else {
                    IlanDAO.durumYaz(c, s.getIlanId(), Ilan.Durum.YAYINDA);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
        return new IadeSonucu(bul(s.getId()), yer == null ? null : yer.getAd());
    }
}
