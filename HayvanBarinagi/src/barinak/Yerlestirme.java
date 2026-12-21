package barinak;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Hayvanı uygun barınma yerine yerleştirme işlemleri. */
public class Yerlestirme {
    private final BarinmaYeriDAO yerDao = new BarinmaYeriDAO();
    private final HayvanDAO hayvanDao = new HayvanDAO();

    /** Hayvanın kurallara göre konabileceği barınma yerleri. */
    public static List<BarinmaYeri> uygunYerler(Hayvan h, List<BarinmaYeri> yerler) {
        List<BarinmaYeri> uygun = new ArrayList<>();
        for (BarinmaYeri y : yerler) {
            if (y.yerlestirmeKuralKontrol(h) == null) uygun.add(y);
        }
        return uygun;
    }

    public List<BarinmaYeri> uygunYerler(Hayvan h) throws SQLException {
        return uygunYerler(h, yerDao.hepsi());
    }

    /**
     * Hayvanı seçilen yere (yerId null ise önerilen ilk yere) yerleştirip kaydeder.
     * Uygun yer yoksa "Barınakta yer yok" hatası verir, kayıt yapılmaz.
     */
    public void kaydet(Hayvan h, Integer yerId) throws SQLException {
        if (h.getId() != 0 && hayvanDao.sahiplendirildiMi(h.getId())) {
            throw new IslemHatasi("Sahiplendirilmiş hayvan güncellenemez.");
        }
        List<BarinmaYeri> yerler = yerDao.hepsi();
        BarinmaYeri secilen = null;
        if (yerId == null) {
            List<BarinmaYeri> uygun = uygunYerler(h, yerler);
            if (uygun.isEmpty()) throw new IslemHatasi("Barınakta yer yok.");
            secilen = uygun.get(0);
        } else {
            for (BarinmaYeri y : yerler) {
                if (y.getId() == yerId) secilen = y;
            }
            if (secilen == null) throw new IslemHatasi("Seçilen barınma yeri bulunamadı.");
            String hata = secilen.yerlestirmeKuralKontrol(h);
            if (hata != null) throw new IslemHatasi(hata);
        }
        h.setBarinmaYeriId(secilen.getId());
        hayvanDao.kaydet(h);
    }
}
