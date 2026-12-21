package barinak;

import java.util.List;

/** Su kaplumbağaları için. */
public class KaplumbagaAkvaryumu extends BarinmaYeri {
    public KaplumbagaAkvaryumu(int id, String ad, int kapasite) {
        super(id, ad, kapasite);
    }

    @Override public String getAlanTipi() { return "KAPLUMBAGA_AKVARYUMU"; }
    @Override public String tipAdi() { return "Kaplumbağa Akvaryumu"; }
    @Override public String kabulEttigiTur() { return "KAPLUMBAGA"; }

    @Override
    protected String ozelKural(Hayvan hayvan, List<Hayvan> digerleri) {
        if (((Kaplumbaga) hayvan).getKaplumbagaTuru() != KaplumbagaTuru.SU) {
            return "Akvaryuma sadece su kaplumbağası konur.";
        }
        return null;
    }
}
