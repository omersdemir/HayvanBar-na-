package barinak;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Şifreler veritabanında açık yazılmaz; "tuz" eklenmiş özetleri (PBKDF2) saklanır.
 * Girişte yazılan şifrenin özeti tekrar hesaplanıp karşılaştırılır.
 */
public class Sifre {
    private static final int TEKRAR = 120_000;

    public static String yeniTuz() {
        byte[] b = new byte[16];
        new SecureRandom().nextBytes(b);
        return HexFormat.of().formatHex(b);
    }

    public static String ozet(String sifre, String tuz) {
        try {
            KeySpec spec = new PBEKeySpec(sifre.toCharArray(), HexFormat.of().parseHex(tuz), TEKRAR, 256);
            byte[] sonuc = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return HexFormat.of().formatHex(sonuc);
        } catch (Exception e) {
            throw new IllegalStateException("Şifre özeti hesaplanamadı", e);
        }
    }

    public static boolean dogruMu(String sifre, String tuz, String beklenenOzet) {
        return MessageDigest.isEqual(ozet(sifre, tuz).getBytes(), beklenenOzet.getBytes());
    }
}
