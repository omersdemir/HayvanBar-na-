DROP DATABASE IF EXISTS barinak;
CREATE DATABASE barinak CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;
USE barinak;

CREATE TABLE barinma_yeri (
    id INT PRIMARY KEY AUTO_INCREMENT,
    ad VARCHAR(50) NOT NULL,
    alan_tipi VARCHAR(30) NOT NULL,
    boyut VARCHAR(10),
    kapasite INT NOT NULL,
    doluluk INT NOT NULL DEFAULT 0
);

CREATE TABLE hayvan (
    id INT PRIMARY KEY AUTO_INCREMENT,
    tur VARCHAR(20) NOT NULL,
    ad VARCHAR(50) NOT NULL,
    yas INT,
    cinsiyet VARCHAR(10),
    kilo DECIMAL(5,2),
    saglik_durumu VARCHAR(100),
    gelis_tarihi DATE,
    gunluk_ilgi_saati INT,
    cocuk_uyumu INT,
    boyut VARCHAR(10),
    cins VARCHAR(30),
    elle_tutulmaya_alismis BOOLEAN,
    kaplumbaga_turu VARCHAR(10),
    barinma_yeri_id INT,
    yas_ay INT NOT NULL DEFAULT 0,
    cip_no VARCHAR(15),
    kisirlastirildi BOOLEAN NOT NULL DEFAULT FALSE,
    kisirlastirma_tarihi DATE,
    stres_seviyesi INT NOT NULL DEFAULT 0,
    FOREIGN KEY (barinma_yeri_id) REFERENCES barinma_yeri(id) ON DELETE SET NULL
);

-- Hayvan sahiplerinin teslim istekleri (TESLIM) ve barınaktan bağımsız ilanlar (ILAN)
CREATE TABLE ilan (
    id INT PRIMARY KEY AUTO_INCREMENT,
    tip VARCHAR(10) NOT NULL,
    durum VARCHAR(20) NOT NULL,
    sahip_ad VARCHAR(50) NOT NULL,
    sahip_soyad VARCHAR(50) NOT NULL,
    sahip_telefon VARCHAR(15) NOT NULL,
    sahip_adres VARCHAR(255),
    aciklama VARCHAR(500),
    tarih DATE NOT NULL,
    tur VARCHAR(20) NOT NULL,
    ad VARCHAR(50) NOT NULL,
    cins VARCHAR(30),
    yas INT,
    yas_ay INT NOT NULL DEFAULT 0,
    cinsiyet VARCHAR(10),
    kilo DECIMAL(5,2),
    saglik_durumu VARCHAR(100),
    gunluk_ilgi_saati INT,
    cocuk_uyumu INT,
    boyut VARCHAR(10),
    elle_tutulmaya_alismis BOOLEAN,
    kaplumbaga_turu VARCHAR(10),
    kisirlastirildi BOOLEAN NOT NULL DEFAULT FALSE,
    kisirlastirma_tarihi DATE,
    cip_no VARCHAR(15),
    hayvan_id INT,
    FOREIGN KEY (hayvan_id) REFERENCES hayvan(id) ON DELETE SET NULL
);

CREATE TABLE basvuran (
    id INT PRIMARY KEY AUTO_INCREMENT,
    ad VARCHAR(50) NOT NULL,
    soyad VARCHAR(50) NOT NULL,
    telefon VARCHAR(15),
    ev_tipi VARCHAR(10),
    bahce_var BOOLEAN,
    gunluk_bos_vakit_saat INT,
    cocuk_var BOOLEAN,
    alerji_veya_rahatsizlik VARCHAR(100) DEFAULT 'Yok',
    daha_once_hayvan_bakti BOOLEAN,
    evde_baska_hayvan BOOLEAN,
    istenen_turler VARCHAR(100) DEFAULT 'Fark etmez',
    adres VARCHAR(255),
    yas INT,
    cinsiyet VARCHAR(20),
    evdeki_kisi_sayisi INT,
    yasam_alani VARCHAR(20),
    yalniz_yasiyor BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE sahiplendirme (
    id INT PRIMARY KEY AUTO_INCREMENT,
    hayvan_id INT NULL,
    basvuran_id INT NOT NULL,
    tarih DATE NOT NULL,
    ilan_id INT NULL,
    iade_tarihi DATE,
    iade_nedeni VARCHAR(255),
    FOREIGN KEY (hayvan_id) REFERENCES hayvan(id),
    FOREIGN KEY (basvuran_id) REFERENCES basvuran(id),
    CONSTRAINT fk_sahiplendirme_ilan FOREIGN KEY (ilan_id) REFERENCES ilan(id)
);

-- Periyodik bakım geçmişi (tüy, tırnak, banyo, hijyen, pati, su değişimi, genel)
CREATE TABLE bakim (
    id INT PRIMARY KEY AUTO_INCREMENT,
    hayvan_id INT NOT NULL,
    tur VARCHAR(20) NOT NULL,
    tarih DATE NOT NULL,
    personel VARCHAR(50),
    FOREIGN KEY (hayvan_id) REFERENCES hayvan(id) ON DELETE CASCADE
);

-- Ziyaret randevuları (stres hesabında kullanılır)
CREATE TABLE ziyaret (
    id INT PRIMARY KEY AUTO_INCREMENT,
    hayvan_id INT NOT NULL,
    ad VARCHAR(50) NOT NULL,
    soyad VARCHAR(50) NOT NULL,
    telefon VARCHAR(15) NOT NULL,
    tarih DATE NOT NULL,
    saat TIME NOT NULL,
    FOREIGN KEY (hayvan_id) REFERENCES hayvan(id) ON DELETE CASCADE
);

CREATE TABLE mama_stogu (
    tur VARCHAR(20) PRIMARY KEY,
    stok_gram INT NOT NULL
);

CREATE TABLE asi (
    id INT PRIMARY KEY AUTO_INCREMENT,
    hayvan_id INT NOT NULL,
    asi_adi VARCHAR(50) NOT NULL,
    yapilma_tarihi DATE NOT NULL,
    sonraki_tarih DATE,
    FOREIGN KEY (hayvan_id) REFERENCES hayvan(id) ON DELETE CASCADE
);

CREATE TABLE kullanici (
    id INT PRIMARY KEY AUTO_INCREMENT,
    kullanici_adi VARCHAR(50) NOT NULL UNIQUE,
    tuz VARCHAR(64) NOT NULL,
    sifre_ozeti VARCHAR(128) NOT NULL
);

-- Personel kullanıcıları. Şifreler açık yazılmaz, tuz + PBKDF2 özeti saklanır (bkz. Sifre.java).
INSERT INTO kullanici (kullanici_adi, tuz, sifre_ozeti) VALUES
('Mensure_Duygu', '2579e6c0e7ea2baaa1c03489fbb30762', '6174c49195b6a3ac1cea64bace12a8e9aa82f35e24b5eef60c8156cc49c170d3'),
('omer_demir', '18306ca00fa6fb452754cfaae071de94', '8a13dee7300f11e206da01b0540f155d7b6833902c3824264da7b4754eb6c138');

INSERT INTO barinma_yeri (ad, alan_tipi, boyut, kapasite) VALUES
('Kedi Ünitesi 1', 'KEDI_UNITESI', NULL, 1),
('Kedi Ünitesi 2', 'KEDI_UNITESI', NULL, 1),
('Kedi Ünitesi 3', 'KEDI_UNITESI', NULL, 1),
('Küçük Köpek Kulübesi  1', 'KOPEK_KULUBESI', 'KUCUK', 1),
('Küçük Köpek Kulübesi  2', 'KOPEK_KULUBESI', 'KUCUK', 1),
('Normal Köpek Kulübesi  1', 'KOPEK_KULUBESI', 'NORMAL', 1),
('Normal Köpek Kulübesi  2', 'KOPEK_KULUBESI', 'NORMAL', 1),
('Büyük Köpek Kulübesi  1', 'KOPEK_KULUBESI', 'BUYUK', 1),
('Büyük Köpek Kulübesi  2', 'KOPEK_KULUBESI', 'BUYUK', 1),
('Kuş Kafesi 1', 'KUS_KAFESI', 'NORMAL', 2),
('Kuş Kafesi 2', 'KUS_KAFESI', 'BUYUK', 3),
('Tavşan Kümesi 1', 'TAVSAN_KUMESI', 'NORMAL', 1),
('Tavşan Kümesi 2', 'TAVSAN_KUMESI', 'BUYUK', 2),
('Hamster Kafesi 1', 'HAMSTER_KAFESI', NULL, 1),
('Hamster Kafesi 2', 'HAMSTER_KAFESI', NULL, 1),
('Kaplumbağa Teraryumu', 'KAPLUMBAGA_TERARYUMU', NULL, 3),
('Kaplumbağa Akvaryumu', 'KAPLUMBAGA_AKVARYUMU', NULL, 3);

INSERT INTO mama_stogu (tur, stok_gram) VALUES
('KEDI', 0),
('KOPEK', 0),
('KUS', 0),
('TAVSAN', 0),
('HAMSTER', 0),
('KAPLUMBAGA', 0);

SELECT * FROM barinma_yeri;