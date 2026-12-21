# 🐾 PatiNest — Hayvan Barınağı Yönetim Sistemi

PatiNest, bir hayvan barınağının günlük işlerini yöneten ve hayvanlara yeni yuva bulmayı kolaylaştıran bir web uygulamasıdır. **Java** ve **MySQL** ile yazıldı ve **Nesne Yönelimli Programlama** dersi projesi olarak hazırlandı.

Barınakta kedi, köpek, kuş, tavşan, hamster ve kaplumbağa var. Sahiplenmek isteyen kişi kısa bir form doldurur, sistem de ona en uygun hayvanları puanlayarak önerir. Personel ise hayvanları, barınma yerlerini, aşıları, mamayı ve bakımları tek bir panelden takip eder.

![Ana sayfa](ekran-goruntuleri/anasayfa.png)

---

## Program ne yapıyor?

### 🏠 Sahiplenmek isteyenler için
Sol üstteki menüden tüm işlemlere ulaşılır.

![Menü](ekran-goruntuleri/menu.png)

**1. Başvuru formu:** Kişi evini (bahçeli ev, küçük daire, öğrenci evi...), günlük ne kadar vakit ayırabileceğini, evde çocuk ya da başka hayvan olup olmadığını, alerjilerini ve hangi türleri istediğini yazar.

![Başvuru formu](ekran-goruntuleri/sahiplen.png)

**2. Puanlı öneriler:** Her hayvan 100 puanla başlar. Kişinin yaşam şekline uymayan her özellik için puan düşer. Örneğin büyük bir köpek küçük dairede daha düşük puan alır, çok ilgi isteyen bir hayvan da vakti az olan birine daha az önerilir. Uygun hayvanlar üstte görünür. Önerilmeyenler soluk renkte ve altta durur ama yine de seçilebilir: **son karar her zaman başvuranındır.**

![Öneriler](ekran-goruntuleri/oneriler.png)

**3. Diğer işlemler**
- **Hayvanımı sahiplendir:** Hayvanına bakamayan biri onu barınağa teslim edebilir ya da bağımsız bir ilan açabilir. İstek önce personel onayına gider.
- **Ziyaret et:** Salı–Pazar günleri için randevu alınır. Bir hafta içinde çok ziyaret edilen hayvanın "stres puanı" yükselir. Stresi çok yükselen hayvan bir süre ziyarete kapanır.
- **İade et:** Sahiplenilen hayvan 14 gün içinde çip numarasıyla iade edilebilir.

![Hayvanımı sahiplendir](ekran-goruntuleri/ilan-ver.png)

![Ziyaret](ekran-goruntuleri/ziyaret.png)

### 🔐 Barınak personeli için (kullanıcı adı ve şifreyle giriş)
- **Hayvanlar:** ekleme, güncelleme, silme ve arama. Yeni hayvan eklenince sistem uygun boş barınma yerini önerir.
- **Yerleştirme kuralları:** Farklı türler aynı yere konmaz. Kedi, köpek ve hamster tek kalır. Aynı yerdeki hayvanların cinsi aynı olmalıdır. Dişi ve erkek tavşan birlikte kalmaz. Köpek kendi boyutundaki kulübeye konur.
- **Aşılar:** Her hayvanın aşı geçmişi tutulur. Zamanı gelen ya da geçen aşılar kırmızı görünür.
- **Mama:** Her türün stoğu gram olarak girilir. Sistem, stoğun kaç gün yeteceğini hesaplar ve 7 günden az kaldıysa uyarır.
- **Bakım ve kısırlaştırma:** Tüy, tırnak, banyo gibi bakımların zamanı türe göre takip edilir. Kısırlaştırma zamanı gelen hayvanlar listelenir.
- **İstekler ve ziyaretler:** Teslim ve ilan isteklerinin onaylanması, randevuların takibi.
- **Yazdırma:** Hayvan listesi ve sahiplendirme belgesi.

---

## Nesne yönelimli tasarım
- `Hayvan` soyut bir sınıftır. `Kedi`, `Kopek`, `Kus`, `Tavsan`, `Hamster` ve `Kaplumbaga` ondan türer. Her biri `bakimBilgisi()`, `uygunAsilar()`, `bakimTakvimi()` ve `kisirlastirmaYasiAy()` metotlarını kendine göre uygular (**çok biçimlilik**).
- `BarinmaYeri` soyut bir sınıftır. `KediUnitesi`, `KopekKulubesi`, `KusKafesi`, `TavsanKumesi`, `HamsterKafesi`, `KaplumbagaTeraryumu` ve `KaplumbagaAkvaryumu` ondan türer. Her biri kendi yerleştirme kuralını `yerlestirmeKuralKontrol()` metodunda uygular.
- Veritabanı işlemleri DAO sınıflarında yapılır (`HayvanDAO`, `AsiDAO`, `IlanDAO`...).
- Sabit seçenekler `enum` olarak tutulur: `Boyut`, `KaplumbagaTuru`, `BakimTuru`...

## Kullanılan teknolojiler
- **Java** (JDK 21 ve üstü)
- **MySQL 8** + JDBC (MySQL Connector/J)
- Web sunucusu: JDK'nın içindeki `com.sun.net.httpserver` (ek kütüphane gerekmez)
- Arayüz: HTML, CSS, JavaScript

## Kurulum
1. MySQL'de `veritabani.sql` dosyasını çalıştırın. Deneme verisi isterseniz `HayvanBarinagi/ornek_veri.sql` ve `HayvanBarinagi/ek_hayvanlar.sql` dosyalarını da çalıştırabilirsiniz.
2. `HayvanBarinagi/veritabani.properties.ornek` dosyasını `veritabani.properties` adıyla kopyalayın ve kendi MySQL kullanıcı adınızı ve şifrenizi yazın.
3. Eclipse'te `HayvanBarinagi` projesini açın. `lib/mysql-connector-j-26.10.0.jar` dosyası Build Path'te olmalı.
4. `barinak.WebSunucu` sınıfını çalıştırın (Run As → Java Application). Tarayıcıda http://localhost:8080 kendiliğinden açılır.
## Hazırlayanlar
Menşure Duygu
Ömer Salih Demir
