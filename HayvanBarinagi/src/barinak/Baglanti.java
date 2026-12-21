package barinak;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Baglanti {

    public static Properties ayarlariOku() throws IOException {
        Properties ayarlar = new Properties();
        try (FileInputStream dosya = new FileInputStream("veritabani.properties")) {
            ayarlar.load(dosya);
        }
        return ayarlar;
    }

    public static Connection baglan() throws IOException, SQLException {
        Properties ayarlar = ayarlariOku();
        // Test için başka veritabanı kullanılabilir: -Ddb.url=jdbc:mysql://.../barinak_test
        String url = System.getProperty("db.url", ayarlar.getProperty("url"));
        return DriverManager.getConnection(url,
                ayarlar.getProperty("kullanici"),
                ayarlar.getProperty("sifre"));
    }
}
