package barinak;

import java.util.List;

/** Kara kaplumbağaları için. */
public class KaplumbagaTeraryumu extends BarinmaYeri {
    public KaplumbagaTeraryumu(int id, String ad, int kapasite) {
        super(id, ad, kapasite);
    }

    @Override public String getAlanTipi() { return "KAPLUMBAGA_TERARYUMU"; }
    @Override public String tipAdi() { return "Kaplumbağa Teraryumu"; }
    @Override public String kabulEttigiTur() { return "KAPLUMBAGA"; }

    @Override
    protected String ozelKural(Hayvan hayvan, List<Hayvan> digerleri) {
        if (((Kaplumbaga) hayvan).getKaplumbagaTuru() != KaplumbagaTuru.KARA) {
            return "Teraryuma sadece kara kaplumbağası konur.";
        }
        return null;
    }
}
