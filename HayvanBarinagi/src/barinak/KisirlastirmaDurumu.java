package barinak;

public enum KisirlastirmaDurumu {
    UYGULANMAZ("Uygulanmaz"),
    YAPILDI("Yapıldı"),
    ZAMANI_GELDI("Zamanı geldi"),
    BEKLIYOR("Yaşı henüz gelmedi");

    private final String ad;

    KisirlastirmaDurumu(String ad) {
        this.ad = ad;
    }

    public String getAd() {
        return ad;
    }
}
