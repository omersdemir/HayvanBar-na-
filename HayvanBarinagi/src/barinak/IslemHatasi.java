package barinak;

/** Kullanıcıya gösterilecek Türkçe hata mesajı taşıyan istisna. */
public class IslemHatasi extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public IslemHatasi(String mesaj) {
        super(mesaj);
    }
}
