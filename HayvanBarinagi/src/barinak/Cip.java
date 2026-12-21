package barinak;

import java.security.SecureRandom;

/** 11 haneli çip numarası üretir: 3 haneli ülke kodu 792 (Türkiye) + 8 rastgele rakam. */
public class Cip {
    public static final String ULKE_KODU = "792";
    public static final int HANE = 11;
    private static final SecureRandom RASTGELE = new SecureRandom();

    public static String uret() {
        StringBuilder sb = new StringBuilder(ULKE_KODU);
        while (sb.length() < HANE) sb.append(RASTGELE.nextInt(10));
        return sb.toString();
    }

    /** Boşluk ve tireleri atar; 11 rakam değilse null döner. */
    public static String temizle(String yazi) {
        if (yazi == null) return null;
        String s = yazi.replaceAll("[\\s-]", "");
        return s.matches("\\d{" + HANE + "}") ? s : null;
    }
}
