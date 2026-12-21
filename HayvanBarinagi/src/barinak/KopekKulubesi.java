package barinak;

import java.util.List;

public class KopekKulubesi extends BarinmaYeri {
    private Boyut boyut;

    public KopekKulubesi(int id, String ad, int kapasite, Boyut boyut) {
        super(id, ad, kapasite);
        this.boyut = boyut;
    }

    @Override public Boyut getBoyut() { return boyut; }
    @Override public String getAlanTipi() { return "KOPEK_KULUBESI"; }
    @Override public String tipAdi() { return "Köpek Kulübesi"; }
    @Override public String kabulEttigiTur() { return "KOPEK"; }

    /** Köpek kendi boyutundaki kulübeye konur. */
    @Override
    protected String ozelKural(Hayvan hayvan, List<Hayvan> digerleri) {
        Kopek kopek = (Kopek) hayvan;
        if (kopek.getBoyut() != boyut) {
            return kopek.getBoyut() + " köpek sadece " + kopek.getBoyut() + " kulübeye konabilir (bu kulübe " + boyut + ").";
        }
        return null;
    }
}
