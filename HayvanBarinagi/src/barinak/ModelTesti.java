package barinak;

import java.time.LocalDate;

public class ModelTesti {

    public static void main(String[] args) {
        Kedi pamuk = new Kedi(0, "Pamuk", "Tekir", 2, "DISI", 4.5,
                "Sağlıklı", LocalDate.now(), 2, 8);

        Kopek karabas = new Kopek(0, "Karabaş", "Kangal", 3, "ERKEK", 45.0,
                "Sağlıklı", LocalDate.now(), 3, 6, Boyut.BUYUK);

        System.out.println("Ad: " + pamuk.getAd() + " (" + pamuk.getCins() + ")");
        System.out.println("Bakım: " + pamuk.bakimBilgisi());
        System.out.println("Resim: " + pamuk.siluetYolu());
        System.out.println();

        System.out.println("Ad: " + karabas.getAd() + " (" + karabas.getCins() + ")");
        System.out.println("Boyut: " + karabas.getBoyut());
        System.out.println("Bakım: " + karabas.bakimBilgisi());
        System.out.println("Resim: " + karabas.siluetYolu());
    }
}
