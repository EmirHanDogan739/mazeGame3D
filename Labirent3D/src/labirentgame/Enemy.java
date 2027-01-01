package labirentgame;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;


public class Enemy {

    public static final double ALGI_MESAFESI = 8.0;   // oyuncuyu bu kadar yakinlikta gorur (hucre)
    public static final double YAKALAMA_MESAFESI = 0.55;
    private static final double KOVA_SURE_KATSAYI = 0.78; // kovalama hizi = taban sure * katsayi
    private static final double KOVA_BELLEK_SURESI = 3.0; // gozden kaybolunca kovalamaya devam suresi (sn)

    public int cx, cy;      // bulundugu hucre
    public double fx, fy;   // cizim icin surekli konum (hucre merkezi = hucre + 0.5)
    public int tip;         // sprite varyanti (0-2)

    private int hedefX, hedefY;          // dogdugu hucreye dogru ilerledigi hucre
    private boolean hareket = false;
    private double gelisme = 0;          // 0..1 hucre ici ilerleme
    private double basFx, basFy;         // hareketin basladigi konum
    private double hareketSuresi;        // bir hucre icin gereken sure (sn)

    private final double tabanSure;      // gezinme hizi (sn/hucre)
    private double bekleyen = 0;
    private double kovaBellek = 0;
    private boolean kovaliyor = false;

    public Enemy(int cx, int cy, int tip, double tabanSure) {
        this.cx = cx;
        this.cy = cy;
        this.tip = tip;
        this.tabanSure = tabanSure;
        this.fx = cx + 0.5;
        this.fy = cy + 0.5;
    }

    /** Kovaliyor mu? (2D panelde goz rengi / 3D'de ek efekt icin) */
    public boolean kovaliyorMu() {
        return kovaliyor;
    }

    /**
     * Her karede cagrilir. dt saniye.
     * oHx/oHy = oyuncunun hucre koordinati, oFx/oFy = oyuncunun surekli konumu.
     */
    public void guncelle(double dt, double oFx, double oFy, int oHx, int oHy,
                         int[][] labirent, List<Enemy> digerleri, Random rng) {
        kovaBellek = Math.max(0, kovaBellek - dt);

        if (hareket) {
            gelisme += dt / hareketSuresi;
            if (gelisme >= 1.0) {
                hareket = false;
                gelisme = 0;
                cx = hedefX;
                cy = hedefY;
                fx = cx + 0.5;
                fy = cy + 0.5;
                bekleyen = kovaliyor ? 0.05 : 0.18;
            } else {
                fx = basFx + (hedefX + 0.5 - basFx) * gelisme;
                fy = basFy + (hedefY + 0.5 - basFy) * gelisme;
            }
            return;
        }

        if (bekleyen > 0) {
            bekleyen -= dt;
            return;
        }

        double mesafe = Math.hypot(oFx - fx, oFy - fy);
        boolean goruyor = mesafe <= ALGI_MESAFESI && gorusHatti(fx, fy, oFx, oFy, labirent);
        if (goruyor) {
            kovaBellek = KOVA_BELLEK_SURESI;
        }
        kovaliyor = kovaBellek > 0;

        // diger dusmanlarin bulundugu hucreleri isgal edilmis say (ust uste binmeyi azaltir)
        HashSet<Integer> engel = new HashSet<>();
        for (Enemy d : digerleri) {
            if (d == this) continue;
            engel.add(d.cy * 10000 + d.cx);
            if (d.hareket) engel.add(d.hedefY * 10000 + d.hedefX);
        }

        int[] adim = null;
        if (kovaliyor) {
            adim = bfsAdim(labirent, cx, cy, oHx, oHy, engel);
            if (adim == null && !engel.isEmpty()) {
                adim = bfsAdim(labirent, cx, cy, oHx, oHy, null); // sikisiksa engelleri yok say
            }
        }
        if (adim == null) {
            adim = gezinmeAdimi(labirent, engel, rng);
        }

        if (adim == null) {
            bekleyen = 0.25; // kapana kisilmis, biraz bekle
            return;
        }

        hedefX = adim[0];
        hedefY = adim[1];
        basFx = fx;
        basFy = fy;
        hareket = true;
        gelisme = 0;
        hareketSuresi = tabanSure * (kovaliyor ? KOVA_SURE_KATSAYI : 1.0);
    }

    /** Iki nokta arasinda duvar var mi? (orneklemeli isin yuruyusu) */
    private static boolean gorusHatti(double x0, double y0, double x1, double y1, int[][] lab) {
        double dx = x1 - x0, dy = y1 - y0;
        double uzunluk = Math.hypot(dx, dy);
        if (uzunluk < 0.001) return true;
        int adimSayisi = (int) (uzunluk / 0.15);
        for (int i = 1; i < adimSayisi; i++) {
            double t = (double) i / adimSayisi;
            double x = x0 + dx * t;
            double y = y0 + dy * t;
            if (lab[(int) y][(int) x] == 1) return false;
        }
        return true;
    }

    /** Rastgele gezinme: gecerli komsulerden birini sec, birden fazla secenek varsa geri donme. */
    private int[] gezinmeAdimi(int[][] lab, HashSet<Integer> engel, Random rng) {
        int w = lab[0].length;
        int[][] yonler = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        java.util.List<int[]> adaylar = new java.util.ArrayList<>();
        for (int[] y : yonler) {
            int nx = cx + y[0], ny = cy + y[1];
            if (nx < 0 || ny < 0 || nx >= w || ny >= lab.length) continue;
            if (lab[ny][nx] != 0) continue;
            if (engel != null && engel.contains(ny * 10000 + nx)) continue;
            adaylar.add(new int[]{nx, ny});
        }
        if (adaylar.isEmpty()) return null;
        if (adaylar.size() > 1) {
            // son geldigimiz hucreye geri donmeyi ele (cikmaz sokakta mecbur kalinsa donulur)
            adaylar.removeIf(n -> n[0] == hedefX && n[1] == hedefY);
            if (adaylar.isEmpty()) return null;
        }
        return adaylar.get(rng.nextInt(adaylar.size()));
    }

    /**
     * BFS ile hedefe giden yoldaki ILK adimi dondurur. Yol yoksa null.
     * engel = isgal edilmis hucre indeksleri (y*10000+x), null ise bos sayilir.
     */
    static int[] bfsAdim(int[][] lab, int sx, int sy, int gx, int gy, HashSet<Integer> engel) {
        int h = lab.length, w = lab[0].length;
        if (sx == gx && sy == gy) return null;
        if (gx < 0 || gy < 0 || gx >= w || gy >= h || lab[gy][gx] != 0) return null;

        boolean[] gor = new boolean[h * w];
        int[] gelen = new int[h * w];
        int[] kX = new int[h * w], kY = new int[h * w];
        int bas = 0, son = 0;
        int sIdx = sy * w + sx;
        gor[sIdx] = true;
        kX[son] = sx; kY[son] = sy; son++;
        boolean buldu = false;
        int[][] yonler = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

        dis:
        while (bas < son) {
            int x = kX[bas], y = kY[bas];
            bas++;
            for (int[] yon : yonler) {
                int nx = x + yon[0], ny = y + yon[1];
                if (nx < 0 || ny < 0 || nx >= w || ny >= h) continue;
                int idx = ny * w + nx;
                if (gor[idx] || lab[ny][nx] != 0) continue;
                if (engel != null && engel.contains(ny * 10000 + nx) && !(nx == gx && ny == gy)) continue;
                gor[idx] = true;
                gelen[idx] = y * w + x;
                if (nx == gx && ny == gy) { buldu = true; break dis; }
                kX[son] = nx; kY[son] = ny; son++;
            }
        }
        if (!buldu) return null;

        int cur = gy * w + gx;
        int guvence = h * w;
        while (cur != sIdx && guvence-- > 0) {
            int onceki = gelen[cur];
            if (onceki == sIdx) break;      // cur ilk adim
            if (!gor[onceki]) return null;  // bozuk zincir, guvence
            cur = onceki;
        }
        if (cur == sIdx) return null;
        return new int[]{cur % w, cur / w};
    }

    /**
     * Oyuncudan en az ADAY_MIN_MESAFE uzak bos hucrelere dusman dizer.
     * cikisX/cikisY civari haric tutulur (cikis kampi yapmasin).
     */
    public static List<Enemy> uret(List<Enemy> hedefListe, int[][] labirent,
                                   int oyuncuX, int oyuncuY, int cikisX, int cikisY,
                                   int adet, double tabanSure, Random rng) {
        hedefListe.clear();
        if (adet <= 0) return hedefListe;
        int h = labirent.length, w = labirent[0].length;
        int[][] mesafe = new int[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) mesafe[y][x] = -1;
        }
        // oyuncudan BFS tasi
        ArrayDeque<int[]> kuyruk = new ArrayDeque<>();
        kuyruk.add(new int[]{oyuncuX, oyuncuY});
        mesafe[oyuncuY][oyuncuX] = 0;
        java.util.List<int[]> adaylar = new java.util.ArrayList<>();
        while (!kuyruk.isEmpty()) {
            int[] n = kuyruk.poll();
            int x = n[0], y = n[1];
            int[][] yonler = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] yon : yonler) {
                int nx = x + yon[0], ny = y + yon[1];
                if (nx < 0 || ny < 0 || nx >= w || ny >= h) continue;
                if (labirent[ny][nx] != 0 || mesafe[ny][nx] != -1) continue;
                mesafe[ny][nx] = mesafe[y][x] + 1;
                kuyruk.add(new int[]{nx, ny});
                // aday: oyuncudan yeterince uzak, cikisa yakin degil
                double cikisaUzaklik = Math.hypot(nx - cikisX, ny - cikisY);
                if (mesafe[ny][nx] >= 8 && cikisaUzaklik > 4.0) {
                    adaylar.add(new int[]{nx, ny});
                }
            }
        }
        Collections.shuffle(adaylar, rng);
        int verilecek = Math.min(adet, adaylar.size());
        for (int i = 0; i < verilecek; i++) {
            int[] hucre = adaylar.get(i);
            hedefListe.add(new Enemy(hucre[0], hucre[1], i % 3, tabanSure));
        }
        return hedefListe;
    }
}
