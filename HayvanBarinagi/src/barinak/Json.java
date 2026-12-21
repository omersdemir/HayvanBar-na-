package barinak;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** Java nesnelerini JSON yazısına çeviren küçük yardımcı (ek kütüphane gerekmesin diye). */
public class Json {

    /** Json.nesne("ad", "Pamuk", "yas", 2) gibi sıralı bir nesne oluşturur. */
    public static Map<String, Object> nesne(Object... anahtarDeger) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < anahtarDeger.length; i += 2) {
            m.put((String) anahtarDeger[i], anahtarDeger[i + 1]);
        }
        return m;
    }

    public static String yaz(Object o) {
        StringBuilder sb = new StringBuilder();
        yaz(o, sb);
        return sb.toString();
    }

    private static void yaz(Object o, StringBuilder sb) {
        if (o == null) {
            sb.append("null");
        } else if (o instanceof String || o instanceof Enum || o instanceof LocalDate) {
            metin(o.toString(), sb);
        } else if (o instanceof Double d) {
            sb.append(d.isNaN() || d.isInfinite() ? "null" : String.valueOf(Math.round(d * 100) / 100.0));
        } else if (o instanceof Number || o instanceof Boolean) {
            sb.append(o);
        } else if (o instanceof Map<?, ?> m) {
            sb.append('{');
            boolean ilk = true;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (!ilk) sb.append(',');
                ilk = false;
                metin(String.valueOf(e.getKey()), sb);
                sb.append(':');
                yaz(e.getValue(), sb);
            }
            sb.append('}');
        } else if (o instanceof Collection<?> c) {
            sb.append('[');
            boolean ilk = true;
            for (Object x : c) {
                if (!ilk) sb.append(',');
                ilk = false;
                yaz(x, sb);
            }
            sb.append(']');
        } else {
            metin(o.toString(), sb);
        }
    }

    private static void metin(String s, StringBuilder sb) {
        sb.append('"');
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (ch < 0x20 || ch == '<' || ch == '>') sb.append(String.format("\\u%04x", (int) ch));
                    else sb.append(ch);
            }
        }
        sb.append('"');
    }
}
