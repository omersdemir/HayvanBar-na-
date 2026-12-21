package barinak;

public class KediUnitesi extends BarinmaYeri {
    public KediUnitesi(int id, String ad, int kapasite) {
        super(id, ad, kapasite);
    }

    @Override public String getAlanTipi() { return "KEDI_UNITESI"; }
    @Override public String tipAdi() { return "Kedi Ünitesi"; }
    @Override public String kabulEttigiTur() { return "KEDI"; }
}
