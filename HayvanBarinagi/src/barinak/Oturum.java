package barinak;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Giriş yapan personelin oturumları. Tarayıcıya rastgele bir anahtar (çerez) verilir;
 * sonraki isteklerde bu anahtarla kimin giriş yaptığı bulunur. Oturum 8 saat sürer.
 */
public class Oturum {
    public static final String CEREZ_ADI = "patinest_oturum";
    public static final int SURE_SANIYE = 8 * 60 * 60;

    private record Bilgi(String kullanici, long bitis) { }

    private static final Map<String, Bilgi> OTURUMLAR = new ConcurrentHashMap<>();
    private static final SecureRandom RASTGELE = new SecureRandom();

    public static String ac(String kullanici) {
        byte[] b = new byte[32];
        RASTGELE.nextBytes(b);
        String anahtar = HexFormat.of().formatHex(b);
        OTURUMLAR.put(anahtar, new Bilgi(kullanici, System.currentTimeMillis() + SURE_SANIYE * 1000L));
        return anahtar;
    }

    /** Geçerli oturumun kullanıcı adı; yoksa veya süresi dolduysa null. */
    public static String kullanici(String anahtar) {
        if (anahtar == null) return null;
        Bilgi b = OTURUMLAR.get(anahtar);
        if (b == null) return null;
        if (b.bitis() < System.currentTimeMillis()) {
            OTURUMLAR.remove(anahtar);
            return null;
        }
        return b.kullanici();
    }

    public static void kapat(String anahtar) {
        if (anahtar != null) OTURUMLAR.remove(anahtar);
    }
}
