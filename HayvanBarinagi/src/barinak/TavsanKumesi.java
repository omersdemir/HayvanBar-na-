package barinak;

import java.util.List;

public class TavsanKumesi extends BarinmaYeri {
    private Boyut boyut;

    public TavsanKumesi(int id, String ad, int kapasite, Boyut boyut) {
        super(id, ad, kapasite);
        this.boyut = boyut;
    }

    @Override public Boyut getBoyut() { return boyut; }
    @Override public String getAlanTipi() { return "TAVSAN_KUMESI"; }
    @Override public String tipAdi() { return "Tavşan Kümesi"; }
    @Override public String kabulEttigiTur() { return "TAVSAN"; }

    /** Dişi ve erkek tavşan aynı kümeste kalmaz. */
    @Override
    protected String ozelKural(Hayvan hayvan, List<Hayvan> digerleri) {
        for (Hayvan diger : digerleri) {
            if (diger.getCinsiyet() != null && !diger.getCinsiyet().equals(hayvan.getCinsiyet())) {
                return "Dişi ve erkek tavşan aynı kümeste kalamaz.";
            }
        }
        return null;
    }
}
