# PatiNest — Hayvan Barınağı Yönetim Sistemi

Nesne Yönelimli Programlama dersi projesi. Java + MySQL (JDBC) ile yazılmış, web arayüzlü bir hayvan barınağı yönetim sistemi.

## Özellikler
- Sahiplenme başvurusu ve başvurana göre hayvan puanlama / öneri
- Hayvan, barınma yeri, aşı, mama stoğu, bakım ve kısırlaştırma takibi
- Hayvanımı sahiplendir (barınağa teslim veya ilan), iade, ziyaret randevusu
- Personel girişi ve yazdırılabilir belgeler

## Kurulum
1. MySQL'de `veritabani.sql` dosyasını çalıştırın (isteğe bağlı: `HayvanBarinagi/ornek_veri.sql`, `HayvanBarinagi/ek_hayvanlar.sql`).
2. `HayvanBarinagi/veritabani.properties.ornek` dosyasını `veritabani.properties` adıyla kopyalayıp kendi MySQL bilgilerinizi yazın.
3. Eclipse'te `HayvanBarinagi` projesini açın (`lib/mysql-connector-j-26.10.0.jar` Build Path'te olmalı).
4. `barinak.WebSunucu` sınıfını çalıştırın, tarayıcıda http://localhost:8080 açılır.
