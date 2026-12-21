package barinak;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class Test {

    public static void main(String[] args) {
        try (Connection baglanti = Baglanti.baglan()) {
            System.out.println("Bağlantı başarılı!");
            Statement sorgu = baglanti.createStatement();
            ResultSet sonuc = sorgu.executeQuery("SELECT id, ad, kapasite, doluluk FROM barinma_yeri");

            int sayac = 0;
            while (sonuc.next()) {
                System.out.println(sonuc.getInt("id") + " - " + sonuc.getString("ad")
                        + " (" + sonuc.getInt("doluluk") + "/" + sonuc.getInt("kapasite") + ")");
                sayac++;
            }
            System.out.println("Toplam " + sayac + " barınma yeri bulundu.");
        } catch (Exception e) {
            System.out.println("Bağlantı hatası: " + e.getMessage());
        }
    }
}