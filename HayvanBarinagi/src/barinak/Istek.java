package barinak;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Tarayıcıdan gelen isteğin parametrelerini (adres + form) okur ve doğrular. */
public class Istek {
    private final Map<String, String> p = new HashMap<>();

    public Istek(HttpExchange ex) throws IOException {
        oku(ex.getRequestURI().getRawQuery());
        if ("POST".equals(ex.getRequestMethod())) {
            oku(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private void oku(String yazi) {
        if (yazi == null || yazi.isEmpty()) return;
        for (String parca : yazi.split("&")) {
            int i = parca.indexOf('=');
            String k = URLDecoder.decode(i < 0 ? parca : parca.substring(0, i), StandardCharsets.UTF_8);
            String v = i < 0 ? "" : URLDecoder.decode(parca.substring(i + 1), StandardCharsets.UTF_8);
            p.put(k, v);
        }
    }

    public boolean var(String k) {
        String v = p.get(k);
        return v != null && !v.isBlank();
    }

    public String metin(String k) {
        String v = p.get(k);
        return v == null ? "" : v.trim();
    }

    public String zorunluMetin(String k, String alanAdi) {
        if (!var(k)) throw new IslemHatasi(alanAdi + " boş olamaz.");
        return metin(k);
    }

    public int sayi(String k, String alanAdi, int min, int max) {
        if (!var(k)) throw new IslemHatasi(alanAdi + " girilmeli.");
        try {
            int s = Integer.parseInt(metin(k));
            if (s < min || s > max) throw new IslemHatasi(alanAdi + " " + min + " ile " + max + " arasında olmalı.");
            return s;
        } catch (NumberFormatException e) {
            throw new IslemHatasi(alanAdi + " geçerli bir tam sayı olmalı.");
        }
    }

    public int sayi(String k, int varsayilan) {
        try {
            return var(k) ? Integer.parseInt(metin(k)) : varsayilan;
        } catch (NumberFormatException e) {
            return varsayilan;
        }
    }

    public double ondalik(String k, String alanAdi, double min, double max) {
        if (!var(k)) throw new IslemHatasi(alanAdi + " girilmeli.");
        try {
            double s = Double.parseDouble(metin(k).replace(',', '.'));
            if (s < min || s > max) throw new IslemHatasi(alanAdi + " " + min + " ile " + max + " arasında olmalı.");
            return s;
        } catch (NumberFormatException e) {
            throw new IslemHatasi(alanAdi + " geçerli bir sayı olmalı.");
        }
    }

    public boolean evet(String k) {
        String v = metin(k);
        return v.equals("true") || v.equals("on") || v.equals("1") || v.equals("evet");
    }

    public LocalDate tarih(String k, String alanAdi) {
        if (!var(k)) return null;
        try {
            return LocalDate.parse(metin(k));
        } catch (DateTimeParseException e) {
            throw new IslemHatasi(alanAdi + " geçerli bir tarih olmalı.");
        }
    }

    public <E extends Enum<E>> E secim(String k, Class<E> tip, String alanAdi) {
        try {
            return Enum.valueOf(tip, metin(k));
        } catch (IllegalArgumentException e) {
            throw new IslemHatasi(alanAdi + " seçilmeli.");
        }
    }

    public List<String> turListesi(String k) {
        return Basvuran.listeyeCevir(metin(k));
    }
}
