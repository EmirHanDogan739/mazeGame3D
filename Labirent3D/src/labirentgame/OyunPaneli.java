package labirentgame;


public interface OyunPaneli {

    /** Oyun dongusunu/sonsuz donguyu durdurur (ana menuye donus, sure bitisi vb). */
    void oyunuDurdur();

    /** Bulunulan seviyeyi sifirlar: oyuncuyu basa alir, dusmanlari yeniden dizer. */
    void yenidenBaslat();

    /** Rastgele modda yeni uretilen labirenti yukler. */
    void yeniLabirent(int[][] labirent, int dusmanAdeti);

    /** Klavye odagi panele alir. */
    void odakAl();
}
