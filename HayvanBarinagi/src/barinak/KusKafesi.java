package barinak;

public class KusKafesi extends BarinmaYeri {
    private Boyut boyut;

    public KusKafesi(int id, String ad, int kapasite, Boyut boyut) {
        super(id, ad, kapasite);
        this.boyut = boyut;
    }

    @Override public Boyut getBoyut() { return boyut; }
    @Override public String getAlanTipi() { return "KUS_KAFESI"; }
    @Override public String tipAdi() { return "Kuş Kafesi"; }
    @Override public String kabulEttigiTur() { return "KUS"; }
}
