-- İSTEĞE BAĞLI örnek veri: denemek için birkaç hayvan, aşı ve mama stoğu ekler.
-- veritabani.sql'i çalıştırdıktan HEMEN SONRA, bir kez çalıştırın (barınma yeri id'leri 1-17 varsayılır).
-- İki kez çalıştırırsanız hayvanlar iki kez eklenir.
USE barinak;

INSERT INTO hayvan (tur, ad, cins, yas, cinsiyet, kilo, saglik_durumu, gelis_tarihi, gunluk_ilgi_saati, cocuk_uyumu,
                    boyut, elle_tutulmaya_alismis, kaplumbaga_turu, barinma_yeri_id) VALUES
('KEDI',       'Pamuk',   'Tekir',           2,  'DISI',  4.00, 'Sağlıklı, kısırlaştırılmış', CURDATE() - INTERVAL 40 DAY, 2, 8,  NULL,     NULL, NULL,  1),
('KEDI',       'Duman',   'Van',             4,  'ERKEK', 5.20, 'Sağlıklı',                  CURDATE() - INTERVAL 15 DAY, 1, 4,  NULL,     NULL, NULL,  2),
('KOPEK',      'Karabaş', 'Kangal',          3,  'ERKEK', 45.00,'Sağlıklı',                  CURDATE() - INTERVAL 60 DAY, 3, 6,  'BUYUK',  NULL, NULL,  8),
('KOPEK',      'Fıstık',  'Terrier',         1,  'DISI',  6.00, 'Sağlıklı',                  CURDATE() - INTERVAL 10 DAY, 2, 9,  'KUCUK',  NULL, NULL,  4),
('KOPEK',      'Zeytin',  'Golden',          2,  'ERKEK', 30.00,'Sağlıklı, eğitimli',        CURDATE() - INTERVAL 25 DAY, 3, 10, 'NORMAL', NULL, NULL,  6),
('KUS',        'Maviş',   'Muhabbet',        1,  'ERKEK', 0.04, 'Sağlıklı',                  CURDATE() - INTERVAL 30 DAY, 1, 9,  NULL,     NULL, NULL, 11),
('KUS',        'Limon',   'Muhabbet',        1,  'DISI',  0.04, 'Sağlıklı',                  CURDATE() - INTERVAL 30 DAY, 1, 9,  NULL,     NULL, NULL, 11),
('TAVSAN',     'Pofuduk', 'Hollanda Lop',    1,  'DISI',  1.80, 'Sağlıklı',                  CURDATE() - INTERVAL 20 DAY, 2, 8,  NULL,     NULL, NULL, 13),
('HAMSTER',    'Boncuk',  'Suriye',          1,  'ERKEK', 0.15, 'Sağlıklı',                  CURDATE() - INTERVAL 5 DAY,  1, 6,  NULL,     TRUE, NULL, 14),
('KAPLUMBAGA', 'Tosbik',  'Kırmızı yanaklı', 6,  'ERKEK', 1.20, 'Sağlıklı',                  CURDATE() - INTERVAL 90 DAY, 1, 5,  NULL,     NULL, 'SU', 17),
('KAPLUMBAGA', 'Tıpış',   'Mahmuzlu kaplumbağa', 10, 'DISI',  1.50, 'Kabuğunda eski çatlak',     CURDATE() - INTERVAL 70 DAY, 1, 7,  NULL,     NULL, 'KARA', 16);

UPDATE barinma_yeri b SET doluluk = (SELECT COUNT(*) FROM hayvan h WHERE h.barinma_yeri_id = b.id);

INSERT INTO asi (hayvan_id, asi_adi, yapilma_tarihi, sonraki_tarih) VALUES
(1, 'Karma aşı', CURDATE() - INTERVAL 361 DAY, CURDATE() + INTERVAL 4 DAY),
(3, 'Kuduz',     CURDATE() - INTERVAL 370 DAY, CURDATE() - INTERVAL 5 DAY),
(5, 'Kuduz',     CURDATE() - INTERVAL 20 DAY,  CURDATE() + INTERVAL 345 DAY),
(4, 'İç parazit',CURDATE() - INTERVAL 10 DAY,  CURDATE() + INTERVAL 80 DAY);

UPDATE mama_stogu SET stok_gram = 5000 WHERE tur = 'KEDI';
UPDATE mama_stogu SET stok_gram = 8000 WHERE tur = 'KOPEK';
UPDATE mama_stogu SET stok_gram = 1000 WHERE tur = 'KUS';
UPDATE mama_stogu SET stok_gram = 2000 WHERE tur = 'TAVSAN';
UPDATE mama_stogu SET stok_gram = 300  WHERE tur = 'HAMSTER';
UPDATE mama_stogu SET stok_gram = 500  WHERE tur = 'KAPLUMBAGA';
