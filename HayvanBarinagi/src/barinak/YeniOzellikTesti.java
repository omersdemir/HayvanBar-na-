package barinak;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 2026-12-12 özelliklerinin testleri: stres, kısırlaştırma, periyodik bakım, iade süresi, çip.
 * Veritabanı gerekmez. Çalıştır: Run As → Java Application. Hepsi "TAMAM" yazmalı.
 */
public class YeniOzellikTesti {
    private static int basarili = 0, hatali = 0;

    public static void main(String[] args) {
        // ---- Stres ----
        LocalDate pzt = LocalDate.of(2026, 12, 7); // pazartesi
        kontrol("Ziyaret yoksa stres 0", Stres.hesapla(List.of(), pzt) == 0);
        kontrol("Haftada 3 ziyaret stres artırmaz", Stres.hesapla(tekrar(pzt, 3), pzt) == 0);
        kontrol("4. ziyaret stresi +25 yapar", Stres.hesapla(tekrar(pzt, 4), pzt) == 25);
        kontrol("7 ziyaret stresi 100 yapar (kapalı)", Stres.hesapla(tekrar(pzt, 7), pzt) == 100);
        kontrol("Sakin geçen bir hafta sonra 100 -> 75 (yeniden açık)",
                Stres.hesapla(tekrar(pzt, 7), pzt.plusWeeks(2)) == 75);
        kontrol("Stres 0'ın altına düşmez", Stres.hesapla(tekrar(pzt, 4), pzt.plusWeeks(10)) == 0);
        kontrol("Hafta pazartesi başlar (pazar önceki haftadır)",
                Stres.hesapla(List.of(pzt.minusDays(1), pzt.minusDays(1), pzt, pzt, pzt), pzt) == 0);
        Kedi stresli = new Kedi(1, "Pamuk", "Tekir", 2, "DISI", 4, "", pzt, 2, 8);
        stresli.setStresSeviyesi(100);
        kontrol("Stres 75 üstünde ziyarete kapalı", !stresli.ziyaretAcik());
        stresli.setStresSeviyesi(75);
        kontrol("Stres tam 75 iken açık", stresli.ziyaretAcik());

        // ---- Kısırlaştırma ----
        LocalDate bugun = LocalDate.of(2026, 12, 12);
        Kedi yavru = new Kedi(2, "Minnoş", "Tekir", 0, "DISI", 1, "", bugun, 2, 8);
        yavru.setYasAy(3);
        kontrol("3 aylık kedi: yaşı gelmedi", yavru.kisirlastirmaDurumu(bugun) == KisirlastirmaDurumu.BEKLIYOR);
        kontrol("Aynı kedi 2 ay sonra 5 aylık: zamanı geldi",
                yavru.kisirlastirmaDurumu(bugun.plusMonths(2)) == KisirlastirmaDurumu.ZAMANI_GELDI);
        yavru.setKisirlastirildi(true);
        kontrol("Kısırlaştırılan kedi: yapıldı", yavru.kisirlastirmaDurumu(bugun) == KisirlastirmaDurumu.YAPILDI);
        kontrol("Küçük köpek 6, büyük köpek 12 ay",
                new Kopek(3, "a", "Pug", 0, "ERKEK", 5, "", bugun, 1, 5, Boyut.KUCUK).kisirlastirmaYasiAy() == 6
                && new Kopek(4, "b", "Kangal", 0, "ERKEK", 30, "", bugun, 1, 5, Boyut.BUYUK).kisirlastirmaYasiAy() == 12);
        kontrol("Dişi tavşan 5, erkek tavşan 4 ay",
                new Tavsan(5, "c", "Rex", 0, "DISI", 2, "", bugun, 1, 5).kisirlastirmaYasiAy() == 5
                && new Tavsan(6, "d", "Rex", 0, "ERKEK", 2, "", bugun, 1, 5).kisirlastirmaYasiAy() == 4);
        kontrol("Kuş, hamster, kaplumbağa: uygulanmaz",
                new Kus(7, "e", "Muhabbet", 1, "ERKEK", 0.1, "", bugun, 1, 5).kisirlastirmaDurumu(bugun) == KisirlastirmaDurumu.UYGULANMAZ
                && new Hamster(8, "f", "Suriye", 1, "ERKEK", 0.1, "", bugun, 1, 5, true).kisirlastirmaDurumu(bugun) == KisirlastirmaDurumu.UYGULANMAZ
                && new Kaplumbaga(9, "g", "Sulcata", 5, "ERKEK", 2, "", bugun, 1, 5, KaplumbagaTuru.KARA).kisirlastirmaDurumu(bugun) == KisirlastirmaDurumu.UYGULANMAZ);

        // ---- Periyodik bakım ----
        Kedi pamuk = new Kedi(10, "Pamuk", "Tekir", 2, "DISI", 4, "", bugun.minusDays(30), 2, 8);
        kontrol("Kedide 5 bakım kategorisi var", pamuk.bakimTakvimi().size() == 5);
        kontrol("Su kaplumbağası: su değişimi + genel bakım",
                new Kaplumbaga(11, "h", "Sarı yanaklı", 3, "ERKEK", 1, "", bugun, 1, 5, KaplumbagaTuru.SU).bakimTakvimi().keySet()
                        .equals(java.util.Set.of(BakimTuru.SU_DEGISIMI, BakimTuru.GENEL)));
        kontrol("Kara kaplumbağası ve kuş: sadece genel bakım",
                new Kaplumbaga(12, "i", "Sulcata", 3, "ERKEK", 1, "", bugun, 1, 5, KaplumbagaTuru.KARA).bakimTakvimi().keySet()
                        .equals(java.util.Set.of(BakimTuru.GENEL))
                && new Kus(13, "j", "Kanarya", 1, "ERKEK", 0.1, "", bugun, 1, 5).bakimTakvimi().keySet()
                        .equals(java.util.Set.of(BakimTuru.GENEL)));
        Map<BakimTuru, LocalDate> son = new EnumMap<>(BakimTuru.class);
        son.put(BakimTuru.TIRNAK, bugun.minusDays(5));
        List<BakimDurumu> durumlar = BakimDurumu.hesapla(pamuk, son);
        BakimDurumu tirnak = bul(durumlar, BakimTuru.TIRNAK), tuy = bul(durumlar, BakimTuru.TUY);
        kontrol("5 gün önce yapılan tırnak bakımı beklemiyor", !tirnak.bekliyor(bugun));
        kontrol("Hiç yapılmayan tüy bakımı (geliş 30 gün önce, 7 günde bir) bekliyor, 23 gün gecikti",
                tuy.bekliyor(bugun) && tuy.gecikmeGun(bugun) == 23);

        // ---- İade süresi ----
        Sahiplendirme s = new Sahiplendirme(1, 1, 1, bugun);
        kontrol("14. gün iade edilebilir", s.iadeEdilebilir(bugun.plusDays(14)));
        kontrol("15. gün iade edilemez", !s.iadeEdilebilir(bugun.plusDays(15)));
        s.setIadeTarihi(bugun);
        kontrol("İade edilmiş kayıt tekrar iade edilemez", !s.iadeEdilebilir(bugun));

        // ---- Çip ----
        String cip = Cip.uret();
        kontrol("Çip 11 hane ve 792 ile başlar", cip.length() == 11 && cip.startsWith("792") && cip.matches("\\d+"));
        kontrol("Çip boşluklu yazılsa da okunur", cip.equals(Cip.temizle(cip.substring(0, 3) + " " + cip.substring(3))));
        kontrol("Eksik çip reddedilir", Cip.temizle("79212345") == null);
        kontrol("Eski 15 haneli çip reddedilir", Cip.temizle("792123456789012") == null);

        System.out.println();
        System.out.println(basarili + " test geçti, " + hatali + " test başarısız.");
    }

    private static List<LocalDate> tekrar(LocalDate gun, int kez) {
        List<LocalDate> l = new ArrayList<>();
        for (int i = 0; i < kez; i++) l.add(gun);
        return l;
    }

    private static BakimDurumu bul(List<BakimDurumu> l, BakimTuru t) {
        for (BakimDurumu d : l) if (d.getTur() == t) return d;
        return null;
    }

    private static void kontrol(String ad, boolean sonuc) {
        if (sonuc) basarili++; else hatali++;
        System.out.println((sonuc ? "TAMAM  " : "HATA   ") + ad);
    }
}
