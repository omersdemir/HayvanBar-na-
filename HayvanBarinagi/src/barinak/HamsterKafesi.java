package barinak;

public class HamsterKafesi extends BarinmaYeri {
    public HamsterKafesi(int id, String ad, int kapasite) {
        super(id, ad, kapasite);
    }

    @Override public String getAlanTipi() { return "HAMSTER_KAFESI"; }
    @Override public String tipAdi() { return "Hamster Kafesi"; }
    @Override public String kabulEttigiTur() { return "HAMSTER"; }
}
