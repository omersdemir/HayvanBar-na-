package barinak;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Tarayıcının çağırdığı /api/... adresleri. Her adres bir işlem yapar ve JSON döndürür.
 * Hata olursa {"hata": "..."} döner, arayüz bunu kullanıcıya gösterir.
 */
public class Api implements HttpHandler {
    private static final Locale TR = Locale.forLanguageTag("tr");

    private final HayvanDAO hayvanDao = new HayvanDAO();
    private final BarinmaYeriDAO yerDao = new BarinmaYeriDAO();
    private final MamaDAO mamaDao = new MamaDAO();
    private final AsiDAO asiDao = new AsiDAO();
    private final SahiplendirmeDAO sahiplendirmeDao = new SahiplendirmeDAO();
    private final IlanDAO ilanDao = new IlanDAO();
    private final BakimDAO bakimDao = new BakimDAO();
    private final ZiyaretDAO ziyaretDao = new ZiyaretDAO();
    private final Yerlestirme yerlestirme = new Yerlestirme();

    /** Giriş yapmadan kullanılabilen adresler (ziyaretçi, başvuran, hayvan sahibi ve ana sayfa için). */
    private static final List<String> HERKESE_ACIK = List.of("giris", "cikis", "oturum", "vitrin", "oneriler", "sahiplen",
            "cinsler", "ilan/gonder", "ilan/durum", "iade/sorgula", "iade",
            "ziyaret/hayvanlar", "ziyaret/saatler", "ziyaret/al");

    @Override
    public void handle(HttpExchange ex) throws IOException {
        int durum = 200;
        Object cevap;
        try {
            Istek i = new Istek(ex);
            String yol = ex.getRequestURI().getPath().substring("/api/".length());
            boolean post = "POST".equals(ex.getRequestMethod());
            String anahtar = cerezOku(ex);
            String kullanici = Oturum.kullanici(anahtar);

            if (yol.equals("giris") && post) {
                cevap = giris(ex, i);
            } else if (yol.equals("cikis") && post) {
                Oturum.kapat(anahtar);
                ex.getResponseHeaders().add("Set-Cookie", Oturum.CEREZ_ADI + "=; Path=/; HttpOnly; SameSite=Strict; Max-Age=0");
                cevap = tamam("Çıkış yapıldı.");
            } else if (yol.equals("oturum")) {
                cevap = Json.nesne("girisYapildi", kullanici != null, "kullanici", kullanici);
            } else if (kullanici == null && !HERKESE_ACIK.contains(yol)) {
                durum = 401;
                cevap = Json.nesne("hata", "Bu sayfa için personel girişi gerekiyor.", "girisGerekli", true);
            } else {
                cevap = calistir(yol, post, i, kullanici);
            }
            if (cevap == null) {
                durum = 404;
                cevap = Json.nesne("hata", "Bilinmeyen istek: " + yol);
            }
        } catch (IslemHatasi e) {
            durum = 400;
            cevap = Json.nesne("hata", e.getMessage());
        } catch (SQLException e) {
            durum = 500;
            cevap = Json.nesne("hata", "Veritabanı hatası: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            durum = 500;
            cevap = Json.nesne("hata", "Beklenmeyen hata: " + e);
        }
        byte[] b = Json.yaz(cevap).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(durum, b.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(b);
        }
    }

    private static String cerezOku(HttpExchange ex) {
        String cerezler = ex.getRequestHeaders().getFirst("Cookie");
        if (cerezler == null) return null;
        for (String c : cerezler.split(";")) {
            String t = c.trim();
            if (t.startsWith(Oturum.CEREZ_ADI + "=")) return t.substring(Oturum.CEREZ_ADI.length() + 1);
        }
        return null;
    }

    private Object giris(HttpExchange ex, Istek i) throws SQLException {
        String kullanici = new KullaniciDAO().dogrula(i.metin("kullaniciAdi"), i.metin("sifre"));
        if (kullanici == null) {
            try {
                Thread.sleep(700); // art arda şifre denemeyi yavaşlatır
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            throw new IslemHatasi("Kullanıcı adı veya şifre hatalı.");
        }
        String anahtar = Oturum.ac(kullanici);
        ex.getResponseHeaders().add("Set-Cookie", Oturum.CEREZ_ADI + "=" + anahtar
                + "; Path=/; HttpOnly; SameSite=Strict; Max-Age=" + Oturum.SURE_SANIYE);
        Map<String, Object> c = tamam("Hoş geldiniz, " + kullanici + ".");
        c.put("kullanici", kullanici);
        return c;
    }

    private Object calistir(String yol, boolean post, Istek i, String kullanici) throws SQLException {
        if (!post) {
            switch (yol) {
                case "vitrin": return vitrin();
                case "asi-adlari": return Asi.TUM_ASILAR;
                case "cinsler": return cinsListesi();
                case "ozet": return ozet();
                case "hayvanlar": return hayvanListesi(i.metin("ara"));
                case "yer-oner": return yerOner(i);
                case "yerler": return yerler();
                case "mama": return mama();
                case "asilar": return asilar();
                case "sahiplendirmeler": return sahiplendirmeler();
                case "sahiplendirme": return sahiplendirme(i.sayi("id", 0));
                case "istekler": return istekler();
                case "ilan/durum": return ilanDurumu(i);
                case "bakimlar": return bakimlar();
                case "kisirlastirma": return kisirlastirma();
                case "ziyaret/hayvanlar": return ziyaretHayvanlari();
                case "ziyaret/saatler": return ziyaretSaatleri(i);
                case "ziyaretler": return ziyaretler();
                case "iade/sorgula": return iadeSorgula(i);
                default: return null;
            }
        }
        switch (yol) {
            case "hayvan/kaydet": return hayvanKaydet(i);
            case "hayvan/sil":
                hayvanDao.sil(i.sayi("id", 0));
                return tamam("Hayvan silindi.");
            case "yer/ekle":
                yerDao.ekle(i.metin("ad"), i.metin("alanTipi"),
                        i.var("boyut") ? i.secim("boyut", Boyut.class, "Boyut") : null,
                        i.sayi("kapasite", "Kapasite", 1, 50));
                return tamam("Barınma yeri eklendi.");
            case "yer/sil":
                yerDao.sil(i.sayi("id", 0));
                return tamam("Barınma yeri silindi.");
            case "mama/ekle":
                mamaDao.ekle(i.metin("tur"), i.sayi("gram", "Miktar", -1_000_000, 1_000_000));
                return tamam("Stok güncellendi.");
            case "asi/ekle": return asiEkle(i);
            case "asi/sil":
                asiDao.sil(i.sayi("id", 0));
                return tamam("Aşı silindi.");
            case "oneriler": return oneriler(i);
            case "sahiplen": return sahiplen(i);
            case "ilan/gonder": return ilanGonder(i);
            case "istek/onayla": return istekOnayla(i);
            case "istek/reddet":
                ilanDao.reddet(i.sayi("id", 0));
                return tamam("İstek reddedildi.");
            case "bakim/tamamla": return bakimTamamla(i, kullanici);
            case "kisirlastir":
                hayvanDao.kisirlastir(i.sayi("id", 0), i.tarih("tarih", "Kısırlaştırma tarihi"));
                return tamam("Kısırlaştırma kaydedildi.");
            case "ziyaret/al": return ziyaretAl(i);
            case "ziyaret/sil":
                ziyaretDao.sil(i.sayi("id", 0));
                return tamam("Ziyaret randevusu iptal edildi.");
            case "iade": return iade(i);
            case "sahiplendirme/sil": {
                String silinenHayvan = sahiplendirmeDao.sil(i.sayi("id", 0));
                return tamam(silinenHayvan == null ? "Sahiplendirme kaydı silindi."
                        : "Sahiplendirme kaydı ve " + silinenHayvan + " adlı hayvanın barınak kaydı silindi.");
            }
            default: return null;
        }
    }

    private static Map<String, Object> tamam(String mesaj) {
        return Json.nesne("tamam", true, "mesaj", mesaj);
    }

    private static String turKucuk(String tur) {
        return Hayvan.turAdi(tur).toLowerCase(TR);
    }

    private static String telefonKontrol(Istek i, String alan, String alanAdi) {
        String telefon = i.zorunluMetin(alan, alanAdi);
        if (!telefon.matches("[0-9 +()-]{7,15}")) throw new IslemHatasi(alanAdi + " geçersiz.");
        return telefon;
    }

    private static String sadeceRakam(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    // ---------------- Hayvanlar ----------------

    private Map<Integer, String> yerAdlari() throws SQLException {
        Map<Integer, String> m = new HashMap<>();
        for (BarinmaYeri y : yerDao.hepsi()) m.put(y.getId(), y.getAd());
        return m;
    }

    static Map<String, Object> hayvanJson(Hayvan h, Map<Integer, String> yerAdlari) {
        LocalDate bugun = LocalDate.now();
        KisirlastirmaDurumu kd = h.kisirlastirmaDurumu(bugun);
        return Json.nesne(
                "id", h.getId(),
                "tur", h.getTur(),
                "turAdi", Hayvan.turAdi(h.getTur()),
                "ad", h.getAd(),
                "cins", h.getCins(),
                "yas", h.getYas(),
                "yasAy", h.getYasAy(),
                "cinsiyet", h.getCinsiyet(),
                "kilo", h.getKilo(),
                "saglikDurumu", h.getSaglikDurumu(),
                "gelisTarihi", h.getGelisTarihi(),
                "gunlukIlgiSaati", h.getGunlukIlgiSaati(),
                "cocukUyumu", h.getCocukUyumu(),
                "boyut", h instanceof Kopek k ? k.getBoyut() : null,
                "elleTutulmayaAlismis", h instanceof Hamster hm ? hm.isElleTutulmayaAlismis() : null,
                "kaplumbagaTuru", h instanceof Kaplumbaga kp ? kp.getKaplumbagaTuru() : null,
                "barinmaYeriId", h.getBarinmaYeriId(),
                "barinmaYeri", yerAdlari == null || h.getBarinmaYeriId() == null ? null : yerAdlari.get(h.getBarinmaYeriId()),
                "cipNo", h.getCipNo(),
                "kisirlastirildi", h.isKisirlastirildi(),
                "kisirlastirmaTarihi", h.getKisirlastirmaTarihi(),
                "kisirlastirmaDurumu", kd,
                "kisirlastirmaDurumuAdi", kd.getAd(),
                "kisirlastirmaYasiAy", h.kisirlastirmaYasiAy(),
                "guncelYasAy", h.guncelYasAy(bugun),
                "stres", h.getStresSeviyesi(),
                "ziyaretAcik", h.ziyaretAcik(),
                "bakimBilgisi", h.bakimBilgisi(),
                "siluet", h.siluetYolu(),
                "gunlukMama", h.gunlukMamaGram(),
                "uygunAsilar", h.uygunAsilar());
    }

    /**
     * Herkese açık listelerde çip numarası gösterilmez: iade çip numarasıyla yapıldığı için
     * çip numarasını sadece sahiplenen kişi (belgesinde) ve personel bilir.
     */
    static Map<String, Object> acikHayvanJson(Hayvan h) {
        Map<String, Object> m = hayvanJson(h, null);
        m.remove("cipNo");
        m.remove("barinmaYeriId");
        return m;
    }

    private Object hayvanListesi(String ara) throws SQLException {
        ziyaretDao.stresleriGuncelle();
        Map<Integer, String> adlar = yerAdlari();
        List<Object> liste = new ArrayList<>();
        for (Hayvan h : hayvanDao.barinaktakiler(ara)) liste.add(hayvanJson(h, adlar));
        return liste;
    }

    /**
     * Formdaki hayvan bilgilerinden Hayvan nesnesi oluşturur ve doğrular (personel formu ve hayvan sahibi formu).
     * eskiCins: güncellemede eski kayıttaki cins (listede olmasa da değiştirilmediyse kabul edilir).
     */
    private Hayvan formdanHayvan(Istek i, String tur, int id, String eskiCins) {
        boolean turGecerli = false;
        for (String t : Hayvan.TURLER) if (t.equals(tur)) turGecerli = true;
        if (!turGecerli) throw new IslemHatasi("Tür seçilmeli.");

        Boyut boyut = "KOPEK".equals(tur) ? i.secim("boyut", Boyut.class, "Köpek boyutu") : null;
        KaplumbagaTuru kt = "KAPLUMBAGA".equals(tur) ? i.secim("kaplumbagaTuru", KaplumbagaTuru.class, "Kaplumbağa türü") : null;
        String cinsiyet = i.metin("cinsiyet");
        if (!cinsiyet.equals("ERKEK") && !cinsiyet.equals("DISI")) throw new IslemHatasi("Cinsiyet seçilmeli.");
        LocalDate gelis = i.tarih("gelisTarihi", "Geliş tarihi");
        if (gelis != null && gelis.isAfter(LocalDate.now())) throw new IslemHatasi("Geliş tarihi ileri bir tarih olamaz.");
        String cins = i.zorunluMetin("cins", "Cins");
        String ad = i.zorunluMetin("ad", "Ad");
        if (ad.length() > 50) throw new IslemHatasi("Ad en fazla 50 karakter olabilir.");
        String saglik = i.metin("saglikDurumu");
        if (saglik.length() > 100) throw new IslemHatasi("Sağlık durumu en fazla 100 karakter olabilir.");
        Hayvan h = Hayvan.olustur(tur, id, ad, cins,
                i.sayi("yas", "Yaş (yıl)", 0, 100),
                cinsiyet,
                i.ondalik("kilo", "Kilo", 0.01, 200),
                saglik,
                gelis == null ? LocalDate.now() : gelis,
                i.sayi("gunlukIlgiSaati", "Günlük ilgi saati", 0, 24),
                i.sayi("cocukUyumu", "Çocuk uyumu", 1, 10),
                boyut, i.evet("elleTutulmayaAlismis"), kt);
        h.setYasAy(i.var("yasAy") ? i.sayi("yasAy", "Yaş (ay)", 0, 11) : 0);
        h.setKisirlastirildi(i.evet("kisirlastirildi") && h.kisirlastirmaYasiAy() != null);
        // Cins, hayvanın kendi türünün listesinden olmalı
        if (!h.cinsler().contains(cins) && !cins.equals(eskiCins)) {
            String turYazisi = turKucuk(tur);
            if (kt != null) turYazisi = (kt == KaplumbagaTuru.KARA ? "kara" : "su") + " kaplumbağası";
            throw new IslemHatasi("“" + cins + "” bir " + turYazisi + " cinsi değil. Listeden bir cins seçin.");
        }
        return h;
    }

    /** Personel formu. siki=false ise eksik alanlara izin verir (yer önerisi için). */
    private Hayvan hayvanFormdan(Istek i, boolean siki) throws SQLException {
        int id = i.sayi("id", 0);
        String tur = i.metin("tur");
        Hayvan eski = null;
        if (id != 0) {
            eski = hayvanDao.bul(id);
            if (eski == null) throw new IslemHatasi("Hayvan bulunamadı.");
            tur = eski.getTur(); // tür sonradan değiştirilemez
        }
        if (!siki) {
            boolean turGecerli = false;
            for (String t : Hayvan.TURLER) if (t.equals(tur)) turGecerli = true;
            if (!turGecerli) throw new IslemHatasi("Tür seçilmeli.");
            Boyut boyut = "KOPEK".equals(tur) ? i.secim("boyut", Boyut.class, "Köpek boyutu") : null;
            KaplumbagaTuru kt = "KAPLUMBAGA".equals(tur) ? i.secim("kaplumbagaTuru", KaplumbagaTuru.class, "Kaplumbağa türü") : null;
            return Hayvan.olustur(tur, id, "?", i.metin("cins"), 0, i.metin("cinsiyet"), 0, "", null, 0, 5,
                    boyut, false, kt);
        }
        Hayvan h = formdanHayvan(i, tur, id, eski == null ? null : eski.getCins());
        if (eski != null) h.setCipNo(eski.getCipNo());
        return h;
    }

    /** Her tür için seçilebilen cinsler (forma liste olarak gelir). */
    private Object cinsListesi() {
        Map<String, Object> m = new LinkedHashMap<>();
        for (String t : Hayvan.TURLER) {
            m.put(t, Hayvan.olustur(t, 0, "", "", 0, "", 0, "", null, 0, 5, null, false, null).cinsler());
        }
        // Kaplumbağada liste kara/su türüne göre değişir (ör. KAPLUMBAGA_KARA)
        for (KaplumbagaTuru kt : KaplumbagaTuru.values()) {
            m.put("KAPLUMBAGA_" + kt.name(),
                    Hayvan.olustur("KAPLUMBAGA", 0, "", "", 0, "", 0, "", null, 0, 5, null, false, kt).cinsler());
        }
        return m;
    }

    private Object yerOner(Istek i) throws SQLException {
        Hayvan h = hayvanFormdan(i, false);
        List<Object> liste = new ArrayList<>();
        for (BarinmaYeri y : yerlestirme.uygunYerler(h)) {
            boolean simdiki = h.getId() != 0 && y.getHayvanlar().stream().anyMatch(x -> x.getId() == h.getId());
            liste.add(Json.nesne("id", y.getId(), "ad", y.getAd(),
                    "doluluk", y.getDoluluk() - (simdiki ? 1 : 0), "kapasite", y.getKapasite(), "simdiki", simdiki));
        }
        return liste;
    }

    private Object hayvanKaydet(Istek i) throws SQLException {
        Hayvan h = hayvanFormdan(i, true);
        Integer yerId = i.var("barinmaYeriId") ? i.sayi("barinmaYeriId", 0) : null;
        boolean yeni = h.getId() == 0;
        yerlestirme.kaydet(h, yerId);
        Map<String, Object> c = tamam(yeni ? h.getAd() + " kaydedildi." : h.getAd() + " güncellendi.");
        c.put("hayvan", hayvanJson(h, yerAdlari()));
        return c;
    }

    // ---------------- Barınma yerleri ----------------

    private Object yerler() throws SQLException {
        List<Object> liste = new ArrayList<>();
        for (BarinmaYeri y : yerDao.hepsi()) {
            List<Object> hayvanlar = new ArrayList<>();
            for (Hayvan h : y.getHayvanlar()) {
                hayvanlar.add(Json.nesne("id", h.getId(), "ad", h.getAd(), "cins", h.getCins(),
                        "cinsiyet", h.getCinsiyet(), "siluet", h.siluetYolu()));
            }
            liste.add(Json.nesne("id", y.getId(), "ad", y.getAd(), "alanTipi", y.getAlanTipi(),
                    "tipAdi", y.tipAdi(), "tur", y.kabulEttigiTur(), "boyut", y.getBoyut(),
                    "kapasite", y.getKapasite(), "doluluk", y.getDoluluk(), "hayvanlar", hayvanlar));
        }
        return liste;
    }

    // ---------------- Mama ----------------

    private Object mama() throws SQLException {
        List<Object> liste = new ArrayList<>();
        for (MamaStogu m : mamaDao.liste()) {
            liste.add(Json.nesne("tur", m.getTur(), "turAdi", Hayvan.turAdi(m.getTur()),
                    "stokGram", m.getStokGram(), "gunlukTuketim", m.getGunlukTuketim(),
                    "kalanGun", m.kalanGun() < 0 ? null : m.kalanGun(), "uyari", m.uyariVar()));
        }
        return liste;
    }

    // ---------------- Aşılar ----------------

    private Object asiEkle(Istek i) throws SQLException {
        int hayvanId = i.sayi("hayvanId", 0);
        Hayvan h = hayvanDao.bul(hayvanId);
        if (h == null) throw new IslemHatasi("Hayvan seçilmeli.");
        String asiAdi = i.zorunluMetin("asiAdi", "Aşı");
        if (!h.uygunAsilar().contains(asiAdi)) {
            throw new IslemHatasi("“" + asiAdi + "” aşısı " + turKucuk(h.getTur())
                    + " için uygun değil. Uygun aşılar: " + String.join(", ", h.uygunAsilar()) + ".");
        }
        asiDao.ekle(new Asi(0, hayvanId, asiAdi,
                i.tarih("yapilmaTarihi", "Yapılma tarihi"), i.tarih("sonrakiTarih", "Sonraki tarih")));
        return tamam("Aşı kaydedildi.");
    }

    private Object asilar() throws SQLException {
        Map<Integer, Hayvan> hayvanlar = new HashMap<>();
        for (Hayvan h : hayvanDao.barinaktakiler(null)) hayvanlar.put(h.getId(), h);
        LocalDate bugun = LocalDate.now();
        List<Object> liste = new ArrayList<>();
        for (Asi a : asiDao.liste()) {
            Hayvan h = hayvanlar.get(a.getHayvanId());
            liste.add(Json.nesne("id", a.getId(), "hayvanId", a.getHayvanId(),
                    "hayvanAd", h == null ? "?" : h.getAd(),
                    "hayvanTur", h == null ? "" : Hayvan.turAdi(h.getTur()),
                    "asiAdi", a.getAsiAdi(), "yapilmaTarihi", a.getYapilmaTarihi(),
                    "sonrakiTarih", a.getSonrakiTarih(), "uyari", a.gecikmeUyarisi(bugun),
                    "gecmis", a.gecikti(bugun), "yenilendi", a.isYenilendi()));
        }
        return liste;
    }

    // ---------------- Periyodik bakım ----------------

    private Object bakimlar() throws SQLException {
        LocalDate bugun = LocalDate.now();
        List<Hayvan> hayvanlar = hayvanDao.barinaktakiler(null);
        Map<Integer, Map<BakimTuru, LocalDate>> son = bakimDao.sonTarihler();
        Map<Integer, String> adlar = new HashMap<>();
        List<Object> bekleyenler = new ArrayList<>();
        List<Object> takvim = new ArrayList<>();
        for (Hayvan h : hayvanlar) {
            adlar.put(h.getId(), h.getAd());
            List<Object> geciken = new ArrayList<>();
            List<Object> hepsi = new ArrayList<>();
            for (BakimDurumu d : BakimDurumu.hesapla(h, son.get(h.getId()))) {
                Map<String, Object> m = Json.nesne("tur", d.getTur(), "ad", d.getTur().getAd(),
                        "aralikGun", d.getAralikGun(), "sonTarih", d.getSonTarih(),
                        "sonrakiTarih", d.getSonrakiTarih(), "bekliyor", d.bekliyor(bugun),
                        "gecikmeGun", d.gecikmeGun(bugun));
                hepsi.add(m);
                if (d.bekliyor(bugun)) geciken.add(m);
            }
            Map<String, Object> hj = Json.nesne("id", h.getId(), "ad", h.getAd(), "tur", h.getTur(),
                    "turAdi", Hayvan.turAdi(h.getTur()), "cins", h.getCins());
            takvim.add(Json.nesne("hayvan", hj, "bakimlar", hepsi));
            if (!geciken.isEmpty()) bekleyenler.add(Json.nesne("hayvan", hj, "bakimlar", geciken));
        }
        List<Object> gecmis = new ArrayList<>();
        for (Bakim b : bakimDao.gecmis(40)) {
            String ad = adlar.get(b.getHayvanId());
            if (ad == null) {
                Hayvan h = hayvanDao.bul(b.getHayvanId());
                ad = h == null ? "?" : h.getAd();
            }
            gecmis.add(Json.nesne("id", b.getId(), "hayvanAd", ad, "tur", b.getTur(), "ad", b.getTur().getAd(),
                    "tarih", b.getTarih(), "personel", b.getPersonel()));
        }
        return Json.nesne("bekleyenler", bekleyenler, "takvim", takvim, "gecmis", gecmis);
    }

    private Object bakimTamamla(Istek i, String kullanici) throws SQLException {
        Hayvan h = hayvanDao.bul(i.sayi("hayvanId", 0));
        if (h == null || hayvanDao.sahiplendirildiMi(h.getId())) throw new IslemHatasi("Hayvan barınakta değil.");
        BakimTuru tur = i.secim("tur", BakimTuru.class, "Bakım türü");
        bakimDao.tamamla(h, tur, kullanici);
        return tamam(h.getAd() + ": " + tur.getAd() + " tamamlandı, sayaç sıfırlandı.");
    }

    // ---------------- Kısırlaştırma ----------------

    private Object kisirlastirma() throws SQLException {
        LocalDate bugun = LocalDate.now();
        List<Hayvan> hayvanlar = new ArrayList<>(hayvanDao.barinaktakiler(null));
        // Sıra: zamanı gelenler, yaşı gelmeyenler, yapılanlar, uygulanmayanlar
        List<KisirlastirmaDurumu> sira = List.of(KisirlastirmaDurumu.ZAMANI_GELDI, KisirlastirmaDurumu.BEKLIYOR,
                KisirlastirmaDurumu.YAPILDI, KisirlastirmaDurumu.UYGULANMAZ);
        hayvanlar.sort(Comparator.comparing((Hayvan h) -> sira.indexOf(h.kisirlastirmaDurumu(bugun)))
                .thenComparing(Hayvan::getAd));
        List<Object> liste = new ArrayList<>();
        for (Hayvan h : hayvanlar) {
            Map<String, Object> m = hayvanJson(h, null);
            Integer sinir = h.kisirlastirmaYasiAy();
            m.put("kalanAy", sinir == null ? null : Math.max(0, sinir - h.guncelYasAy(bugun)));
            liste.add(m);
        }
        return liste;
    }

    // ---------------- Ziyaret ----------------

    private Object ziyaretHayvanlari() throws SQLException {
        ziyaretDao.stresleriGuncelle();
        List<Object> liste = new ArrayList<>();
        for (Hayvan h : hayvanDao.barinaktakiler(null)) liste.add(acikHayvanJson(h));
        return liste;
    }

    private Object ziyaretSaatleri(Istek i) throws SQLException {
        LocalDate gun = i.tarih("tarih", "Tarih");
        if (gun == null) throw new IslemHatasi("Tarih seçilmeli.");
        List<String> saatler = new ArrayList<>();
        for (LocalTime t : ziyaretDao.bosSaatler(i.sayi("hayvanId", 0), gun)) saatler.add(t.toString());
        return Json.nesne("gunAcik", Ziyaret.gunAcik(gun), "saatler", saatler);
    }

    private Object ziyaretAl(Istek i) throws SQLException {
        String ad = i.zorunluMetin("ad", "Ad");
        String soyad = i.zorunluMetin("soyad", "Soyad");
        if (ad.length() > 50 || soyad.length() > 50) throw new IslemHatasi("Ad ve soyad en fazla 50 karakter olabilir.");
        String telefon = telefonKontrol(i, "telefon", "Telefon");
        LocalTime saat;
        try {
            saat = LocalTime.parse(i.zorunluMetin("saat", "Saat"));
        } catch (DateTimeParseException e) {
            throw new IslemHatasi("Saat seçilmeli.");
        }
        Ziyaret z = new Ziyaret(0, i.sayi("hayvanId", 0), ad, soyad, telefon, i.tarih("tarih", "Tarih"), saat);
        ziyaretDao.ekle(z);
        Hayvan h = hayvanDao.bul(z.getHayvanId());
        return tamam("Randevunuz alındı: " + h.getAd() + ", " + ZiyaretDAO.tarihYaz(z.getTarih()) + " saat " + saat + ".");
    }

    private Object ziyaretler() throws SQLException {
        ziyaretDao.stresleriGuncelle();
        Map<Integer, Hayvan> hayvanlar = new HashMap<>();
        for (Hayvan h : hayvanDao.barinaktakiler(null)) hayvanlar.put(h.getId(), h);
        List<Object> randevular = new ArrayList<>();
        for (Ziyaret z : ziyaretDao.yaklasanlar()) {
            Hayvan h = hayvanlar.get(z.getHayvanId());
            if (h == null) continue; // sahiplendirilmiş hayvanın eski randevusu
            randevular.add(Json.nesne("id", z.getId(), "tarih", z.getTarih(), "saat", z.getSaat().toString(),
                    "hayvanId", h.getId(), "hayvanAd", h.getAd(), "tur", h.getTur(), "turAdi", Hayvan.turAdi(h.getTur()), "siluet", h.siluetYolu(),
                    "ad", z.getAd(), "soyad", z.getSoyad(), "telefon", z.getTelefon()));
        }
        List<Object> stres = new ArrayList<>();
        List<Hayvan> sirali = new ArrayList<>(hayvanlar.values());
        sirali.sort(Comparator.comparing(Hayvan::getStresSeviyesi, Comparator.reverseOrder()).thenComparing(Hayvan::getAd));
        for (Hayvan h : sirali) {
            stres.add(Json.nesne("id", h.getId(), "ad", h.getAd(), "tur", h.getTur(), "turAdi", Hayvan.turAdi(h.getTur()), "siluet", h.siluetYolu(),
                    "stres", h.getStresSeviyesi(), "ziyaretAcik", h.ziyaretAcik()));
        }
        return Json.nesne("randevular", randevular, "stres", stres,
                "esik", Stres.ESIK, "artis", Stres.ARTIS, "sinir", Stres.KAPALI_SINIRI);
    }

    // ---------------- Hayvanını sahiplendir (teslim / bağımsız ilan) ----------------

    private Object ilanGonder(Istek i) {
        String tipYazi = i.metin("tip");
        Ilan.Tip tip;
        try {
            tip = Ilan.Tip.valueOf(tipYazi);
        } catch (IllegalArgumentException e) {
            throw new IslemHatasi("Barınağa teslim mi, bağımsız ilan mı istediğinizi seçin.");
        }
        String ad = i.zorunluMetin("sahipAd", "Adınız");
        String soyad = i.zorunluMetin("sahipSoyad", "Soyadınız");
        if (ad.length() > 50 || soyad.length() > 50) throw new IslemHatasi("Ad ve soyad en fazla 50 karakter olabilir.");
        String telefon = telefonKontrol(i, "sahipTelefon", "Telefon numaranız");
        String adres = i.zorunluMetin("sahipAdres", "Adresiniz");
        if (adres.length() > 255) throw new IslemHatasi("Adres en fazla 255 karakter olabilir.");
        String aciklama = i.metin("aciklama");
        if (aciklama.length() > 500) throw new IslemHatasi("Açıklama en fazla 500 karakter olabilir.");

        Hayvan h = formdanHayvan(i, i.metin("tur"), 0, null);
        // Çip numarası isteğe bağlı: yazılmadıysa sistem üretir
        if (!i.metin("cip").isBlank()) {
            String cip = Cip.temizle(i.metin("cip"));
            if (cip == null) throw new IslemHatasi("Çip numarası " + Cip.HANE + " rakamdan oluşmalı. Çipi yoksa boş bırakın.");
            h.setCipNo(cip);
        }
        Ilan ilan = new Ilan(0, tip, Ilan.Durum.BEKLIYOR, ad, soyad, telefon, adres, aciklama, LocalDate.now(), h);
        try {
            int id = ilanDao.ekle(ilan);
            Map<String, Object> c = tamam(tip == Ilan.Tip.TESLIM
                    ? "Teslim isteğiniz personele iletildi. Onaylanınca sizi arayacağız."
                    : "İlan isteğiniz personele iletildi. Onaylanınca ilanınız yayına girer.");
            c.put("id", id);
            c.put("cipNo", h.getCipNo());
            return c;
        } catch (SQLException e) {
            throw new IslemHatasi("İstek kaydedilemedi: " + e.getMessage());
        }
    }

    /** Hayvan sahibi isteğinin durumunu hayvanın çip numarası + telefonla sorgular. */
    private Object ilanDurumu(Istek i) throws SQLException {
        String cip = Cip.temizle(i.metin("cip"));
        if (cip == null) throw new IslemHatasi("Çip numarası " + Cip.HANE + " rakamdan oluşmalı.");
        Ilan ilan = ilanDao.cipleBul(cip);
        if (ilan == null || sadeceRakam(i.metin("telefon")).isEmpty()
                || !sadeceRakam(ilan.getSahipTelefon()).equals(sadeceRakam(i.metin("telefon")))) {
            throw new IslemHatasi("Bu çip numarası ve telefonla bir istek bulunamadı.");
        }
        return Json.nesne("id", ilan.getId(), "tip", ilan.getTip(), "durum", ilan.getDurum(),
                "durumAdi", ilan.getDurum().getAd(), "tarih", ilan.getTarih(), "hayvanAd", ilan.getHayvan().getAd());
    }

    private Map<String, Object> ilanJson(Ilan ilan, boolean personel) {
        Map<String, Object> m = personel ? hayvanJson(ilan.getHayvan(), null) : acikHayvanJson(ilan.getHayvan());
        m.put("ilanId", ilan.getId());
        m.put("kaynak", "ILAN");
        m.put("anahtar", "I" + ilan.getId());
        m.put("ilanTarihi", ilan.getTarih());
        m.put("aciklama", ilan.getAciklama());
        m.put("sahipKisaAd", ilan.sahipKisaAd());
        if (personel) {
            m.put("tip", ilan.getTip());
            m.put("durum", ilan.getDurum());
            m.put("durumAdi", ilan.getDurum().getAd());
            m.put("sahip", Json.nesne("ad", ilan.getSahipAd(), "soyad", ilan.getSahipSoyad(),
                    "telefon", ilan.getSahipTelefon(), "adres", ilan.getSahipAdres()));
            m.put("barinakHayvanId", ilan.getHayvanId());
        }
        return m;
    }

    private Object istekler() throws SQLException {
        List<Object> liste = new ArrayList<>();
        for (Ilan ilan : ilanDao.liste(null)) liste.add(ilanJson(ilan, true));
        return liste;
    }

    private Object istekOnayla(Istek i) throws SQLException {
        Integer yerId = i.var("barinmaYeriId") ? i.sayi("barinmaYeriId", 0) : null;
        Ilan ilan = ilanDao.onayla(i.sayi("id", 0), yerId);
        if (ilan.getTip() == Ilan.Tip.TESLIM) {
            Hayvan h = hayvanDao.bul(ilan.getHayvanId());
            return tamam(h.getAd() + " barınağa kaydedildi. Yeri: " + yerAdlari().get(h.getBarinmaYeriId())
                    + ". Çip no: " + h.getCipNo());
        }
        return tamam("İlan yayına alındı. Çip no: " + ilan.getHayvan().getCipNo());
    }

    // ---------------- Özet (yönetim ekranı üst kartları) ----------------

    private Object ozet() throws SQLException {
        LocalDate bugun = LocalDate.now();
        List<BarinmaYeri> yerler = yerDao.hepsi();
        int bos = 0;
        for (BarinmaYeri y : yerler) bos += y.getKapasite() - y.getDoluluk();
        int mamaUyari = 0;
        for (MamaStogu m : mamaDao.liste()) if (m.uyariVar()) mamaUyari++;
        int asiUyari = 0;
        for (Asi a : asiDao.liste()) if (a.gecikmeUyarisi(bugun)) asiUyari++;
        List<Hayvan> hayvanlar = hayvanDao.barinaktakiler(null);
        Map<Integer, Map<BakimTuru, LocalDate>> son = bakimDao.sonTarihler();
        int bakim = 0, kisir = 0, stres = 0;
        for (Hayvan h : hayvanlar) {
            for (BakimDurumu d : BakimDurumu.hesapla(h, son.get(h.getId()))) if (d.bekliyor(bugun)) bakim++;
            if (h.kisirlastirmaDurumu(bugun) == KisirlastirmaDurumu.ZAMANI_GELDI) kisir++;
            if (!h.ziyaretAcik()) stres++;
        }
        return Json.nesne("hayvanSayisi", hayvanlar.size(),
                "bosYer", bos, "yerSayisi", yerler.size(),
                "bekleyenIstek", ilanDao.liste(Ilan.Durum.BEKLIYOR).size(),
                "bakimBekleyen", bakim, "kisirlastirmaZamani", kisir, "yuksekStres", stres,
                "mamaUyari", mamaUyari, "asiUyari", asiUyari,
                "sahiplendirmeSayisi", sahiplendirmeDao.etkinSayisi());
    }

    // ---------------- Ana sayfa (herkese açık, kişisel bilgi içermez) ----------------

    private Object vitrin() throws SQLException {
        Map<String, Object> turler = new LinkedHashMap<>();
        for (String t : Hayvan.TURLER) turler.put(t, 0);
        List<Hayvan> hayvanlar = hayvanDao.barinaktakiler(null);
        for (Hayvan h : hayvanlar) turler.put(h.getTur(), (Integer) turler.get(h.getTur()) + 1);
        return Json.nesne("hayvanSayisi", hayvanlar.size(), "turler", turler,
                "ilanSayisi", ilanDao.liste(Ilan.Durum.YAYINDA).size(),
                "sahiplendirmeSayisi", sahiplendirmeDao.etkinSayisi());
    }

    // ---------------- Sahiplenme ----------------

    private Basvuran basvuranFormdan(Istek i) {
        YasamAlani alan = i.secim("yasamAlani", YasamAlani.class, "Yaşam alanı");
        BosVakit vakit = i.secim("bosVakit", BosVakit.class, "Günlük ayırabileceğiniz süre");
        if (!i.var("tecrube")) throw new IslemHatasi("Tecrübe seçilmeli.");
        boolean tecrubeli = "TECRUBELI".equals(i.metin("tecrube"));
        boolean yalniz = i.evet("yalnizYasiyor");
        boolean cocuk = i.evet("cocukVar");
        if (yalniz && cocuk) throw new IslemHatasi("\"Yalnız yaşıyor\" ile \"Küçük çocuk var\" birlikte seçilemez.");
        String telefon = telefonKontrol(i, "telefon", "Telefon numarası");
        String cinsiyet = i.metin("cinsiyet");
        if (!List.of("KADIN", "ERKEK", "BELIRTILMEDI").contains(cinsiyet)) throw new IslemHatasi("Cinsiyet seçilmeli.");
        String adres = i.zorunluMetin("adres", "Adres");
        if (adres.length() > 255) throw new IslemHatasi("Adres en fazla 255 karakter olabilir.");
        int yas = i.sayi("yas", "Yaş", 0, 120);
        if (yas < 18) throw new IslemHatasi("Sahiplenmek için 18 yaşından büyük olmalısınız.");

        Basvuran b = new Basvuran(0,
                i.zorunluMetin("ad", "Ad"), i.zorunluMetin("soyad", "Soyad"), telefon, alan.evTipi(),
                alan.bahceVar(), vakit.getSaat(), cocuk, tecrubeli, i.evet("evdeBaskaHayvan"));
        b.setYasamAlani(alan);
        b.setYalnizYasiyor(yalniz);
        b.setAdres(adres);
        b.setYas(yas);
        b.setCinsiyet(cinsiyet);
        int kisi = i.sayi("evdekiKisiSayisi", "Evde yaşayan kişi sayısı", 1, 30);
        if (yalniz && kisi != 1) throw new IslemHatasi("Yalnız yaşıyorsanız evde yaşayan kişi sayısı 1 olmalı.");
        if (!yalniz && kisi == 1 && cocuk) throw new IslemHatasi("Evde çocuk varsa evde yaşayan kişi sayısı 1'den fazla olmalı.");
        b.setEvdekiKisiSayisi(kisi);
        b.setAlerjiTurleri(i.turListesi("alerji"));
        b.setIstenenTurler(i.turListesi("istenenTurler"));
        return b;
    }

    /** Barınaktaki hayvanlar ve yayındaki bağımsız ilanlar birlikte puanlanır. */
    private Object oneriler(Istek i) throws SQLException {
        Basvuran b = basvuranFormdan(i);
        List<Hayvan> hayvanlar = new ArrayList<>(hayvanDao.barinaktakiler(null));
        Map<Hayvan, Ilan> ilanlar = new IdentityHashMap<>();
        for (Ilan ilan : ilanDao.liste(Ilan.Durum.YAYINDA)) {
            hayvanlar.add(ilan.getHayvan());
            ilanlar.put(ilan.getHayvan(), ilan);
        }
        List<Object> liste = new ArrayList<>();
        for (PuanSonucu s : Puanlama.sirala(b, hayvanlar)) {
            Ilan ilan = ilanlar.get(s.getHayvan());
            Map<String, Object> m;
            if (ilan != null) {
                m = ilanJson(ilan, false);
            } else {
                m = acikHayvanJson(s.getHayvan());
                m.put("kaynak", "BARINAK");
                m.put("anahtar", "B" + s.getHayvan().getId());
            }
            m.put("puan", s.getPuan());
            m.put("nedenler", s.getNedenler());
            m.put("onerilen", s.onerilen());
            m.put("alerji", s.isAlerji());
            liste.add(m);
        }
        return liste;
    }

    private Object sahiplen(Istek i) throws SQLException {
        Basvuran b = basvuranFormdan(i);
        int id = i.var("ilanId")
                ? sahiplendirmeDao.ilanSahiplendir(b, i.sayi("ilanId", 0))
                : sahiplendirmeDao.sahiplendir(b, i.sayi("hayvanId", 0));
        Map<String, Object> c = tamam("Sahiplendirme tamamlandı.");
        c.put("id", id);
        // Başvuran giriş yapmadan kendi belgesini yazdırabilsin diye belge bilgisi de döner
        c.put("belge", sahiplendirmeJson(sahiplendirmeDao.bul(id)));
        return c;
    }

    private Object sahiplendirmeJson(SahiplendirmeDAO.Kayit k) {
        Basvuran b = k.basvuran();
        Sahiplendirme s = k.sahiplendirme();
        Ilan ilan = k.ilan();
        return Json.nesne("id", s.getId(), "tarih", s.getTarih(),
                "kaynak", s.barinaktanMi() ? "BARINAK" : "ILAN",
                "hayvan", k.hayvan() == null ? null : hayvanJson(k.hayvan(), null),
                "oncekiSahip", ilan == null ? null : Json.nesne("ad", ilan.getSahipAd(), "soyad", ilan.getSahipSoyad(),
                        "telefon", ilan.getSahipTelefon()),
                "sonIadeGunu", s.sonIadeGunu(), "iadeTarihi", s.getIadeTarihi(), "iadeNedeni", s.getIadeNedeni(),
                "iadeEdilebilir", s.iadeEdilebilir(LocalDate.now()),
                "basvuran", Json.nesne("ad", b.getAd(), "soyad", b.getSoyad(), "telefon", b.getTelefon(),
                        "adres", b.getAdres(), "yas", b.getYas(), "cinsiyet", b.getCinsiyet(),
                        "evdekiKisiSayisi", b.getEvdekiKisiSayisi(),
                        "evTipi", b.getEvTipi(), "bahceVar", b.isBahceVar(),
                        "yasamAlaniAdi", b.getYasamAlani().getAd(), "bosVakitAdi", b.getBosVakit().getAd(),
                        "yalnizYasiyor", b.isYalnizYasiyor(), "cocukVar", b.isCocukVar(),
                        "evdeBaskaHayvan", b.isEvdeBaskaHayvan(), "tecrubeli", b.isDahaOnceHayvanBakti()));
    }

    private Object sahiplendirmeler() throws SQLException {
        List<Object> liste = new ArrayList<>();
        for (SahiplendirmeDAO.Kayit k : sahiplendirmeDao.liste()) liste.add(sahiplendirmeJson(k));
        return liste;
    }

    private Object sahiplendirme(int id) throws SQLException {
        SahiplendirmeDAO.Kayit k = sahiplendirmeDao.bul(id);
        if (k == null) throw new IslemHatasi("Sahiplendirme kaydı bulunamadı.");
        return sahiplendirmeJson(k);
    }

    // ---------------- İade ----------------

    private String cipOku(Istek i) {
        String cip = Cip.temizle(i.metin("cip"));
        if (cip == null) throw new IslemHatasi("Çip numarası " + Cip.HANE + " rakamdan oluşmalı (belgenizde yazar).");
        return cip;
    }

    /** Çip numarasıyla iade bilgisini gösterir (kişisel bilgi döndürmez). */
    private Object iadeSorgula(Istek i) throws SQLException {
        SahiplendirmeDAO.Kayit k = sahiplendirmeDao.cipleBul(cipOku(i));
        if (k == null) throw new IslemHatasi("Bu çip numarasıyla bir sahiplendirme bulunamadı.");
        Sahiplendirme s = k.sahiplendirme();
        Hayvan h = k.hayvan();
        return Json.nesne("hayvan", Json.nesne("ad", h.getAd(), "tur", h.getTur(), "turAdi", Hayvan.turAdi(h.getTur()), "siluet", h.siluetYolu(),
                        "cins", h.getCins()),
                "kaynak", s.barinaktanMi() ? "BARINAK" : "ILAN",
                "tarih", s.getTarih(), "sonIadeGunu", s.sonIadeGunu(),
                "engel", SahiplendirmeDAO.iadeEngeli(k, LocalDate.now()));
    }

    private Object iade(Istek i) throws SQLException {
        String neden = i.metin("neden");
        if (neden.length() > 255) throw new IslemHatasi("İade nedeni en fazla 255 karakter olabilir.");
        SahiplendirmeDAO.IadeSonucu sonuc = sahiplendirmeDao.iadeEt(cipOku(i), neden);
        SahiplendirmeDAO.Kayit k = sonuc.kayit();
        String mesaj;
        if (k.sahiplendirme().barinaktanMi()) {
            mesaj = k.hayvan().getAd() + " barınağa geri alındı. Lütfen onu barınağımıza getirin"
                    + (sonuc.yerAdi() == null ? "; personel ona uygun bir yer hazırlayacak." : " (yeri: " + sonuc.yerAdi() + ").");
        } else {
            Ilan ilan = k.ilan();
            mesaj = k.hayvan().getAd() + " eski sahibine geri verilecek: " + ilan.getSahipAd() + " " + ilan.getSahipSoyad()
                    + ", telefon " + ilan.getSahipTelefon() + ". İlan yeniden yayına alındı.";
        }
        return tamam(mesaj);
    }
}
