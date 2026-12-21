package barinak;

import java.util.ArrayList;
import java.util.List;

/** Bir hayvanın bir başvurana uygunluk puanı ve puanın düşme nedenleri. */
public class PuanSonucu {
    public static final int ONERI_SINIRI = 70;

    private final Hayvan hayvan;
    private int puan = 100;
    private final List<String> nedenler = new ArrayList<>();
    private boolean alerji;

    public PuanSonucu(Hayvan hayvan) {
        this.hayvan = hayvan;
    }

    public void dus(int miktar, String neden) {
        puan -= miktar;
        nedenler.add(neden + " (-" + miktar + ")");
    }

    public void alerjiVar() {
        alerji = true;
        nedenler.add(0, "Alerji/rahatsızlık");
    }

    /** Önerilen mi (true) yoksa gri mi (false)? */
    public boolean onerilen() {
        return !alerji && puan >= ONERI_SINIRI;
    }

    public Hayvan getHayvan() { return hayvan; }
    public int getPuan() { return puan; }
    public List<String> getNedenler() { return nedenler; }
    public boolean isAlerji() { return alerji; }
}
