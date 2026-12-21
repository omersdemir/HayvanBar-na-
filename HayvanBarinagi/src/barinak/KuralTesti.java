package barinak;

import java.time.LocalDate;

/**
 * Yerleştirme kuralları, puanlama ve mama hesabı testleri. Veritabanı gerekmez.
 * Çalıştır: Run As → Java Application. Hepsi "TAMAM" yazmalı.
 */
public class KuralTesti {
    private static int basarili = 0, hatali = 0;

    public static void main(String[] args) {
        LocalDate b = LocalDate.now();

        // ---- Yerleştirme ----
        Kopek buyukKopek = new Kopek(1, "Karabaş", "Kangal", 3, "ERKEK", 45, "", b, 3, 6, Boyut.BUYUK);
        kontrol("Büyük köpek büyük kulübeye girer",
                new KopekKulubesi(1, "BK", 1, Boyut.BUYUK).yerlestirmeKuralKontrol(buyukKopek) == null);
        kontrol("Büyük köpek küçük kulübeye girmez",
                new KopekKulubesi(2, "KK", 1, Boyut.KUCUK).yerlestirmeKuralKontrol(buyukKopek) != null);

        Kedi kedi = new Kedi(2, "Pamuk", "Tekir", 2, "DISI", 4, "", b, 2, 8);
        kontrol("Kedi köpek kulübesine girmez",
                new KopekKulubesi(1, "BK", 1, Boyut.BUYUK).yerlestirmeKuralKontrol(kedi) != null);

        KediUnitesi unite = new KediUnitesi(3, "KU", 2);
        unite.getHayvanlar().add(new Kedi(9, "Duman", "Tekir", 1, "ERKEK", 3, "", b, 1, 7));
        kontrol("Kedi tek kalır (kapasite 2 olsa bile)", unite.yerlestirmeKuralKontrol(kedi) != null);

        KusKafesi kafes = new KusKafesi(4, "Kuş Kafesi", 3, Boyut.BUYUK);
        kafes.getHayvanlar().add(new Kus(10, "Maviş", "Muhabbet", 1, "ERKEK", 0.04, "", b, 1, 9));
        kontrol("Muhabbet kuşu muhabbetle kalır",
                kafes.yerlestirmeKuralKontrol(new Kus(11, "Sarı", "muhabbet", 1, "DISI", 0.04, "", b, 1, 9)) == null);
        kontrol("Muhabbet kuşu kanaryayla kalmaz",
                kafes.yerlestirmeKuralKontrol(new Kus(12, "Limon", "Kanarya", 1, "DISI", 0.02, "", b, 1, 9)) != null);
        kontrol("Hayvan kendi yerinde güncellenebilir (kendini saymaz)",
                kafes.yerlestirmeKuralKontrol(kafes.getHayvanlar().get(0)) == null);

        KusKafesi dolu = new KusKafesi(5, "Küçük Kafes", 1, Boyut.NORMAL);
        dolu.getHayvanlar().add(new Kus(13, "A", "Muhabbet", 1, "ERKEK", 0.04, "", b, 1, 9));
        kontrol("Dolu kafese konmaz",
                dolu.yerlestirmeKuralKontrol(new Kus(14, "B", "Muhabbet", 1, "ERKEK", 0.04, "", b, 1, 9)) != null);

        TavsanKumesi kumes = new TavsanKumesi(6, "Kümes", 2, Boyut.BUYUK);
        kumes.getHayvanlar().add(new Tavsan(15, "Pofuduk", "Hollanda Lop", 1, "DISI", 2, "", b, 2, 8));
        kontrol("Dişi tavşan dişiyle kalır",
                kumes.yerlestirmeKuralKontrol(new Tavsan(16, "Boncuk", "Hollanda Lop", 1, "DISI", 2, "", b, 2, 8)) == null);
        kontrol("Dişi ve erkek tavşan aynı kümeste kalmaz",
                kumes.yerlestirmeKuralKontrol(new Tavsan(17, "Bıdık", "Hollanda Lop", 1, "ERKEK", 2, "", b, 2, 8)) != null);

        Kaplumbaga su = new Kaplumbaga(18, "Tosbik", "Kırmızı yanaklı", 5, "ERKEK", 1, "", b, 1, 6, KaplumbagaTuru.SU);
        kontrol("Su kaplumbağası akvaryuma girer", new KaplumbagaAkvaryumu(7, "Akv", 3).yerlestirmeKuralKontrol(su) == null);
        kontrol("Su kaplumbağası teraryuma girmez", new KaplumbagaTeraryumu(8, "Ter", 3).yerlestirmeKuralKontrol(su) != null);

        // ---- Puanlama ----
        // Günde 1 saatten az vakit (sınır 1 saat), geniş daire (bahçesiz)
        Basvuran apartman = new Basvuran(0, "Ali", "Yılmaz", "05550000000", "APARTMAN", false, 1, true, false, true);
        PuanSonucu p = Puanlama.puanla(apartman, buyukKopek);
        // -30 (3 saat > 1 saat), -25 (büyük köpek bahçesiz), -15 (ilk kez, saat>=3) = 30; çocuk uyumu 6 >= 5
        kontrol("Büyük köpek apartmanda puanı 30", p.getPuan() == 30);
        kontrol("Puanı 70 altı önerilmez", !p.onerilen());

        PuanSonucu pk = Puanlama.puanla(apartman, kedi);
        // -30 (2 saat ilgi > 1 saatten az), -10 (evde başka hayvan, kedi tek yaşamayı sever) = 60
        kontrol("1 saatten az vakitte kedi puanı 60, önerilmez", pk.getPuan() == 60 && !pk.onerilen());
        Basvuran vaktiOrta = new Basvuran(0, "Ali", "Yılmaz", "05550000000", "APARTMAN", false, BosVakit.ORTA.getSaat(), true, false, true);
        PuanSonucu pk2 = Puanlama.puanla(vaktiOrta, kedi);
        kontrol("1-3 saat vakitte kedi puanı 90 ve önerilir", pk2.getPuan() == 90 && pk2.onerilen());

        // Yeni form seçenekleri: yaşam alanı ve ayırabileceği süre
        Basvuran bahceli = new Basvuran(0, "Ece", "Ak", "05550000001", "APARTMAN", false, BosVakit.COK.getSaat(), false, true, false);
        bahceli.setYasamAlani(YasamAlani.BAHCELI_EV);
        kontrol("Bahçeli evde, vakti çok olana büyük köpek 100", Puanlama.puanla(bahceli, buyukKopek).getPuan() == 100);
        Kopek normalKopek = new Kopek(3, "Fıstık", "Golden", 2, "DISI", 25, "", b, 2, 9, Boyut.NORMAL);
        Basvuran ogrenci = new Basvuran(0, "Can", "Er", "05550000002", "APARTMAN", false, BosVakit.ORTA.getSaat(), false, true, false);
        ogrenci.setYasamAlani(YasamAlani.OGRENCI_EVI);
        kontrol("Öğrenci evinde normal köpek -10", Puanlama.puanla(ogrenci, normalKopek).getPuan() == 90);
        ogrenci.setYasamAlani(YasamAlani.GENIS_DAIRE);
        kontrol("Geniş dairede normal köpek ceza almaz", Puanlama.puanla(ogrenci, normalKopek).getPuan() == 100);
        kontrol("1-3 saat vakit 3 saat ilgiyi karşılar", Puanlama.puanla(ogrenci, buyukKopek).getNedenler().stream()
                .noneMatch(n -> n.contains("ilgi ister")));
        kontrol("Bahçeli ev müstakil ve bahçeli sayılır", "MUSTAKIL".equals(bahceli.getEvTipi()) && bahceli.isBahceVar());

        apartman.setAlerjiTurleri(Basvuran.listeyeCevir("KEDI"));
        kontrol("Alerji varsa kedi önerilmez (gri)", !Puanlama.puanla(apartman, kedi).onerilen());

        // ---- Mama ----
        MamaStogu mama = new MamaStogu("KOPEK", 7875);
        mama.tuketimHesapla(java.util.List.of(buyukKopek, kedi)); // 45 kg * 25 = 1125 g/gün
        kontrol("Köpek maması 7 gün yeter", Math.abs(mama.kalanGun() - 7.0) < 0.001 && !mama.uyariVar());
        mama.setStokGram(1000);
        kontrol("7 günden az kalınca uyarı", mama.uyariVar());

        // ---- Aşı ----
        kontrol("5 gün sonraki aşı kırmızı", new Asi(1, 1, "Kuduz", b.minusYears(1), b.plusDays(5)).gecikmeUyarisi(b));
        kontrol("30 gün sonraki aşı normal", !new Asi(1, 1, "Kuduz", b, b.plusDays(30)).gecikmeUyarisi(b));

        Asi eskiKuduz = new Asi(1, 3, "Kuduz", b.minusYears(1), b.minusDays(5));
        Asi yeniKuduz = new Asi(2, 3, "Kuduz", b, b.plusYears(1));
        Asi baskaHayvan = new Asi(3, 4, "Kuduz", b.minusYears(1), b.minusDays(5));
        kontrol("Gecikmiş aşı kırmızı", eskiKuduz.gecikmeUyarisi(b));
        Asi.yenilenenleriIsaretle(java.util.List.of(eskiKuduz, yeniKuduz, baskaHayvan));
        kontrol("Aşı yeniden yapılınca eski kayıt kırmızı olmaz", !eskiKuduz.gecikmeUyarisi(b) && eskiKuduz.isYenilendi());
        kontrol("Başka hayvanın gecikmiş aşısı kırmızı kalır", baskaHayvan.gecikmeUyarisi(b));

        kontrol("Kediye köpek cinsi seçilemez", !kedi.cinsler().contains("Golden"));
        kontrol("Su kaplumbağasına kara cinsi seçilemez", !su.cinsler().contains("Rus kaplumbağası") && su.cinsler().contains("Kırmızı yanaklı"));

        System.out.println();
        System.out.println(basarili + " test başarılı, " + hatali + " test hatalı.");
    }

    private static void kontrol(String ad, boolean sonuc) {
        System.out.println((sonuc ? "TAMAM  " : "HATALI ") + ad);
        if (sonuc) basarili++; else hatali++;
    }
}
