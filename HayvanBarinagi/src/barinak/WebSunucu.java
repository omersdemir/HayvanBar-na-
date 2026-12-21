package barinak;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Executors;

/**
 * Programın başlangıç noktası. Eclipse'te bu sınıfı çalıştırın (Run As → Java Application),
 * sonra tarayıcıda http://localhost:8080 adresini açın.
 */
public class WebSunucu {

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getProperty("port", "8080"));

        try {
            new Kurulum().hazirla();
        } catch (Exception e) {
            System.out.println("UYARI: Veritabanına bağlanılamadı: " + e.getMessage());
            System.out.println("MySQL çalışıyor mu? veritabani.properties doğru mu?");
        }

        Path webKlasoru = webKlasoruBul();
        HttpServer sunucu = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        sunucu.createContext("/api/", new Api());
        sunucu.createContext("/", ex -> dosyaGonder(ex, webKlasoru));
        sunucu.setExecutor(Executors.newFixedThreadPool(8));
        sunucu.start();

        String adres = "http://localhost:" + port;
        System.out.println("PatiNest çalışıyor: " + adres);
        System.out.println("Kapatmak için Eclipse'te kırmızı kare (Terminate) düğmesine basın.");

        if (!"hayir".equals(System.getProperty("tarayici"))) {
            try {
                java.awt.Desktop.getDesktop().browse(new URI(adres));
            } catch (Exception e) {
                // Tarayıcı açılamazsa adres elle açılır
            }
        }
    }

    /** web klasörü proje kökünde; program başka klasörden çalışırsa onu da dener. */
    private static Path webKlasoruBul() {
        Path p = Path.of("web");
        if (!Files.isDirectory(p)) p = Path.of("HayvanBarinagi", "web");
        return p.toAbsolutePath().normalize();
    }

    private static void dosyaGonder(HttpExchange ex, Path kok) throws IOException {
        try (ex) {
            String yol = ex.getRequestURI().getPath();
            if (yol.equals("/")) yol = "/index.html";
            Path dosya = kok.resolve(yol.substring(1)).normalize();
            if (!dosya.startsWith(kok) || !Files.isRegularFile(dosya)) {
                byte[] b = "Sayfa bulunamadı".getBytes(java.nio.charset.StandardCharsets.UTF_8);
                ex.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
                ex.sendResponseHeaders(404, b.length);
                ex.getResponseBody().write(b);
                return;
            }
            byte[] icerik = Files.readAllBytes(dosya);
            ex.getResponseHeaders().set("Content-Type", icerikTipi(dosya.toString()));
            ex.getResponseHeaders().set("Cache-Control", "no-cache");
            ex.sendResponseHeaders(200, icerik.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(icerik);
            }
        }
    }

    private static String icerikTipi(String ad) {
        if (ad.endsWith(".html")) return "text/html; charset=utf-8";
        if (ad.endsWith(".css")) return "text/css; charset=utf-8";
        if (ad.endsWith(".js")) return "text/javascript; charset=utf-8";
        if (ad.endsWith(".svg")) return "image/svg+xml";
        if (ad.endsWith(".png")) return "image/png";
        if (ad.endsWith(".jpg") || ad.endsWith(".jpeg")) return "image/jpeg";
        if (ad.endsWith(".webp")) return "image/webp";
        if (ad.endsWith(".avif")) return "image/avif";
        return "application/octet-stream";
    }
}
