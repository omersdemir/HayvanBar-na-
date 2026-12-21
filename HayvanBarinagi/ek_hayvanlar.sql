-- EK HAYVANLAR: boş kalan barınma yerlerine hayvan ekler. Hiçbir kaydı silmez.
-- MySQL Workbench'te açıp tamamını çalıştırın (şimşek simgesi). Sonra WebSunucu'yu yeniden başlatın:
-- sunucu açılırken yeni hayvanlara 11 haneli çip numarası verir ve doluluğu yeniden hesaplar.
--
-- Her hayvan, kendi türüne uygun İLK BOŞ yere konur (köpek kendi boyutundaki kulübeye).
-- Kuş ve tavşan yalnızca aynı cinsle (tavşanda aynı cinsiyetle de) yer paylaşır.
-- Uygun yer yoksa o hayvan eklenmez. Aynı adlı hayvan zaten varsa yeniden eklenmez,
-- bu yüzden dosyayı iki kez çalıştırmak sorun çıkarmaz.
USE barinak;

-- ---------- KEDİLER (tek kalır) ----------
INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, kisirlastirildi, barinma_yeri_id)
SELECT 'KEDI', 'Minnoş', 'Sarman', 1, 2, 'DISI', 3.40, 'Sağlıklı', CURDATE() - INTERVAL 12 DAY, 2, 9, FALSE, b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'KEDI_UNITESI'
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id)
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Minnoş' AND h.tur = 'KEDI')
ORDER BY b.id LIMIT 1;

INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, kisirlastirildi, kisirlastirma_tarihi, barinma_yeri_id)
SELECT 'KEDI', 'Tarçın', 'British Shorthair', 3, 0, 'ERKEK', 5.10, 'Sağlıklı', CURDATE() - INTERVAL 33 DAY, 1, 7, TRUE, CURDATE() - INTERVAL 20 DAY, b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'KEDI_UNITESI'
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id)
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Tarçın' AND h.tur = 'KEDI')
ORDER BY b.id LIMIT 1;

-- ---------- KÖPEKLER (tek kalır, kendi boyutundaki kulübeye) ----------
INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, boyut, barinma_yeri_id)
SELECT 'KOPEK', 'Şeker', 'Maltese', 0, 4, 'DISI', 2.80, 'Sağlıklı, yavru', CURDATE() - INTERVAL 8 DAY, 3, 9, 'KUCUK', b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'KOPEK_KULUBESI' AND b.boyut = 'KUCUK'
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id)
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Şeker' AND h.tur = 'KOPEK')
ORDER BY b.id LIMIT 1;

INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, boyut, barinma_yeri_id)
SELECT 'KOPEK', 'Bıdık', 'Pug', 2, 6, 'ERKEK', 8.00, 'Hafif solunum hassasiyeti', CURDATE() - INTERVAL 21 DAY, 2, 8, 'KUCUK', b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'KOPEK_KULUBESI' AND b.boyut = 'KUCUK'
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id)
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Bıdık' AND h.tur = 'KOPEK')
ORDER BY b.id LIMIT 1;

INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, boyut, barinma_yeri_id)
SELECT 'KOPEK', 'Çakıl', 'Beagle', 3, 0, 'DISI', 12.50, 'Sağlıklı', CURDATE() - INTERVAL 45 DAY, 3, 8, 'NORMAL', b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'KOPEK_KULUBESI' AND b.boyut = 'NORMAL'
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id)
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Çakıl' AND h.tur = 'KOPEK')
ORDER BY b.id LIMIT 1;

INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, boyut, barinma_yeri_id)
SELECT 'KOPEK', 'Badem', 'Border Collie', 1, 8, 'ERKEK', 17.00, 'Sağlıklı, çok enerjik', CURDATE() - INTERVAL 17 DAY, 4, 7, 'NORMAL', b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'KOPEK_KULUBESI' AND b.boyut = 'NORMAL'
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id)
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Badem' AND h.tur = 'KOPEK')
ORDER BY b.id LIMIT 1;

INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, boyut, barinma_yeri_id)
SELECT 'KOPEK', 'Paşa', 'Akbaş', 4, 0, 'ERKEK', 42.00, 'Sağlıklı', CURDATE() - INTERVAL 80 DAY, 3, 4, 'BUYUK', b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'KOPEK_KULUBESI' AND b.boyut = 'BUYUK'
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id)
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Paşa' AND h.tur = 'KOPEK')
ORDER BY b.id LIMIT 1;

INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, boyut, barinma_yeri_id)
SELECT 'KOPEK', 'Kont', 'Alman Çoban', 5, 0, 'ERKEK', 36.00, 'Sağlıklı, eğitimli', CURDATE() - INTERVAL 28 DAY, 3, 6, 'BUYUK', b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'KOPEK_KULUBESI' AND b.boyut = 'BUYUK'
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id)
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Kont' AND h.tur = 'KOPEK')
ORDER BY b.id LIMIT 1;

-- ---------- KUŞLAR (aynı cinsle, kapasite dolana kadar paylaşır) ----------
INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, barinma_yeri_id)
SELECT 'KUS', 'Sarı', 'Kanarya', 1, 3, 'ERKEK', 0.02, 'Sağlıklı', CURDATE() - INTERVAL 14 DAY, 1, 8, b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'KUS_KAFESI'
  AND (SELECT COUNT(*) FROM hayvan h WHERE h.barinma_yeri_id = b.id) < b.kapasite
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id AND h.cins <> 'Kanarya')
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Sarı' AND h.tur = 'KUS')
ORDER BY b.id LIMIT 1;

INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, barinma_yeri_id)
SELECT 'KUS', 'Cıvıl', 'Kanarya', 2, 0, 'DISI', 0.02, 'Sağlıklı', CURDATE() - INTERVAL 14 DAY, 1, 8, b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'KUS_KAFESI'
  AND (SELECT COUNT(*) FROM hayvan h WHERE h.barinma_yeri_id = b.id) < b.kapasite
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id AND h.cins <> 'Kanarya')
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Cıvıl' AND h.tur = 'KUS')
ORDER BY b.id LIMIT 1;

INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, barinma_yeri_id)
SELECT 'KUS', 'Bulut', 'Muhabbet', 0, 10, 'ERKEK', 0.04, 'Sağlıklı', CURDATE() - INTERVAL 6 DAY, 1, 9, b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'KUS_KAFESI'
  AND (SELECT COUNT(*) FROM hayvan h WHERE h.barinma_yeri_id = b.id) < b.kapasite
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id AND h.cins <> 'Muhabbet')
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Bulut' AND h.tur = 'KUS')
ORDER BY b.id LIMIT 1;

-- ---------- TAVŞANLAR (aynı cins ve aynı cinsiyetle paylaşır) ----------
INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, barinma_yeri_id)
SELECT 'TAVSAN', 'Kartopu', 'Angora', 1, 5, 'ERKEK', 2.60, 'Sağlıklı', CURDATE() - INTERVAL 26 DAY, 2, 7, b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'TAVSAN_KUMESI'
  AND (SELECT COUNT(*) FROM hayvan h WHERE h.barinma_yeri_id = b.id) < b.kapasite
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id AND (h.cins <> 'Angora' OR h.cinsiyet <> 'ERKEK'))
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Kartopu' AND h.tur = 'TAVSAN')
ORDER BY b.id LIMIT 1;

INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, barinma_yeri_id)
SELECT 'TAVSAN', 'Kurabiye', 'Hollanda Lop', 0, 7, 'DISI', 1.60, 'Sağlıklı', CURDATE() - INTERVAL 9 DAY, 2, 9, b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'TAVSAN_KUMESI'
  AND (SELECT COUNT(*) FROM hayvan h WHERE h.barinma_yeri_id = b.id) < b.kapasite
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id AND (h.cins <> 'Hollanda Lop' OR h.cinsiyet <> 'DISI'))
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Kurabiye' AND h.tur = 'TAVSAN')
ORDER BY b.id LIMIT 1;

-- ---------- HAMSTERLAR (tek kalır) ----------
INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, elle_tutulmaya_alismis, barinma_yeri_id)
SELECT 'HAMSTER', 'Tombik', 'Roborovski', 0, 8, 'DISI', 0.03, 'Sağlıklı', CURDATE() - INTERVAL 11 DAY, 1, 3, FALSE, b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'HAMSTER_KAFESI'
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id)
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Tombik' AND h.tur = 'HAMSTER')
ORDER BY b.id LIMIT 1;

INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, elle_tutulmaya_alismis, barinma_yeri_id)
SELECT 'HAMSTER', 'Çiko', 'Campbell cücesi', 1, 0, 'ERKEK', 0.05, 'Sağlıklı', CURDATE() - INTERVAL 19 DAY, 1, 6, TRUE, b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'HAMSTER_KAFESI'
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id)
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Çiko' AND h.tur = 'HAMSTER')
ORDER BY b.id LIMIT 1;

-- ---------- KAPLUMBAĞALAR (kara teraryumda, su akvaryumda; aynı cinsle paylaşır) ----------
INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, kaplumbaga_turu, barinma_yeri_id)
SELECT 'KAPLUMBAGA', 'Kaya', 'Mahmuzlu kaplumbağa', 8, 0, 'ERKEK', 1.70, 'Sağlıklı', CURDATE() - INTERVAL 50 DAY, 1, 8, 'KARA', b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'KAPLUMBAGA_TERARYUMU'
  AND (SELECT COUNT(*) FROM hayvan h WHERE h.barinma_yeri_id = b.id) < b.kapasite
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id AND h.cins <> 'Mahmuzlu kaplumbağa')
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Kaya' AND h.tur = 'KAPLUMBAGA')
ORDER BY b.id LIMIT 1;

INSERT INTO hayvan (tur, ad, cins, yas, yas_ay, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu, kaplumbaga_turu, barinma_yeri_id)
SELECT 'KAPLUMBAGA', 'Dalga', 'Kırmızı yanaklı', 4, 0, 'DISI', 0.90, 'Sağlıklı', CURDATE() - INTERVAL 35 DAY, 1, 6, 'SU', b.id
FROM barinma_yeri b
WHERE b.alan_tipi = 'KAPLUMBAGA_AKVARYUMU'
  AND (SELECT COUNT(*) FROM hayvan h WHERE h.barinma_yeri_id = b.id) < b.kapasite
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.barinma_yeri_id = b.id AND h.cins <> 'Kırmızı yanaklı')
  AND NOT EXISTS (SELECT 1 FROM hayvan h WHERE h.ad = 'Dalga' AND h.tur = 'KAPLUMBAGA')
ORDER BY b.id LIMIT 1;

-- ---------- Doluluğu düzelt ----------
-- (WHERE b.id > 0: Workbench'in "safe update" ayarı WHERE'siz UPDATE'e izin vermez)
UPDATE barinma_yeri b SET doluluk = (SELECT COUNT(*) FROM hayvan h WHERE h.barinma_yeri_id = b.id) WHERE b.id > 0;

-- ---------- Birkaç aşı (yalnızca yukarıda eklenen hayvanlar için, tekrar eklemez) ----------
INSERT INTO asi (hayvan_id, asi_adi, yapilma_tarihi, sonraki_tarih)
SELECT h.id, 'Karma aşı', CURDATE() - INTERVAL 30 DAY, CURDATE() + INTERVAL 335 DAY FROM hayvan h
WHERE h.ad = 'Tarçın' AND h.tur = 'KEDI'
  AND NOT EXISTS (SELECT 1 FROM asi a WHERE a.hayvan_id = h.id AND a.asi_adi = 'Karma aşı');

INSERT INTO asi (hayvan_id, asi_adi, yapilma_tarihi, sonraki_tarih)
SELECT h.id, 'Karma aşı', CURDATE() - INTERVAL 25 DAY, CURDATE() + INTERVAL 3 DAY FROM hayvan h
WHERE h.ad = 'Şeker' AND h.tur = 'KOPEK'
  AND NOT EXISTS (SELECT 1 FROM asi a WHERE a.hayvan_id = h.id AND a.asi_adi = 'Karma aşı');

INSERT INTO asi (hayvan_id, asi_adi, yapilma_tarihi, sonraki_tarih)
SELECT h.id, 'Kuduz', CURDATE() - INTERVAL 368 DAY, CURDATE() - INTERVAL 3 DAY FROM hayvan h
WHERE h.ad = 'Paşa' AND h.tur = 'KOPEK'
  AND NOT EXISTS (SELECT 1 FROM asi a WHERE a.hayvan_id = h.id AND a.asi_adi = 'Kuduz');

INSERT INTO asi (hayvan_id, asi_adi, yapilma_tarihi, sonraki_tarih)
SELECT h.id, 'Myxomatosis', CURDATE() - INTERVAL 20 DAY, CURDATE() + INTERVAL 160 DAY FROM hayvan h
WHERE h.ad = 'Kartopu' AND h.tur = 'TAVSAN'
  AND NOT EXISTS (SELECT 1 FROM asi a WHERE a.hayvan_id = h.id AND a.asi_adi = 'Myxomatosis');

-- Ne eklendiğini görmek için:
SELECT b.ad AS barinma_yeri, b.kapasite, b.doluluk, GROUP_CONCAT(h.ad SEPARATOR ', ') AS hayvanlar
FROM barinma_yeri b LEFT JOIN hayvan h ON h.barinma_yeri_id = b.id
GROUP BY b.id, b.ad, b.kapasite, b.doluluk ORDER BY b.id;
