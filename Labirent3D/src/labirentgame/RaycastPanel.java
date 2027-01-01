package labirentgame;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.JPanel;
import javax.swing.Timer;

public class RaycastPanel extends JPanel implements OyunPaneli {

    private static final int RENDER_KATSAYI = 2;      // dahili cozunurluk = panel / 2
    private static final double KAMERA_DUZ = 0.66;    // ~66 derece FOV
    private static final double GORUS_SINIRI = 20.0;  // sis bitis mesafesi (hucre)
    private static final double OYUNCU_HIZI = 3.0;    // hucre/sn
    private static final double DONUS_HIZI = 2.9;     // radyan/sn
    private static final double CARPMA_YARICAPI = 0.20;

    // --- oyun durumu (test icin paket-gorunur) ---
    final List<Enemy> dusmanlar = new ArrayList<>();
    double ox = 1.5, oy = 1.5;   // oyuncunun surekli konumu (hucre merkezi 1,1)
    boolean yakalandi = false;

    private int[][] labirent;
    private int gz, gy;          // labirent olculeri
    private int cikisX, cikisY;
    private double aci = 0.0;    // bakis acisi (radyan)
    private int seviye;
    private final boolean rastgeleMod;
    private int dusmanAdeti;
    private final Random rng = new Random();

    private final Runnable cikisUlasildi;  // cikisa ulasilinca (normal: HUD+rakam, rastgele: yeni labirent)
    private final Runnable menuyeDon;
    private final Runnable tekrarZamanla;

    // --- cizim tamponlari ---
    private BufferedImage tampon;
    private int[] piksel;
    private double[] zKuyruk;
    private int tw, th;

    private BufferedImage portalGorsel;
    private BufferedImage[] dusmanGorsel;

    // --- giris ve dongu ---
    private final boolean[] basili = new boolean[600];
    private final Timer dongu;
    private boolean calisiyor = false;
    private boolean durakladi = false;
    private boolean haritaGoster = true;
    private long sonZaman = System.nanoTime();

    public RaycastPanel(int[][] labirent, int dusmanAdeti, int seviye, boolean rastgeleMod,
                        Runnable cikisUlasildi, Runnable menuyeDon, Runnable tekrarZamanla) {
        this.labirent = labirent;
        this.gz = labirent[0].length;
        this.gy = labirent.length;
        this.cikisX = gz - 2;
        this.cikisY = gy - 2;
        this.dusmanAdeti = dusmanAdeti;
        this.seviye = seviye;
        this.rastgeleMod = rastgeleMod;
        this.cikisUlasildi = cikisUlasildi;
        this.menuyeDon = menuyeDon;
        this.tekrarZamanla = tekrarZamanla;

        setBackground(Color.BLACK);
        setFocusable(true);
        setPreferredSize(new Dimension(960, 600));

        portalGorsel = Gorseller.portalSpriteUret();
        dusmanGorsel = new BufferedImage[3];
        for (int i = 0; i < 3; i++) dusmanGorsel[i] = Gorseller.dusmanSpriteUret(i);

        girisKur();
        dusmanlariDizer();
        dongu = new Timer(16, e -> donguAdimi());

        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { tampon = null; }
        });
    }

    // ------------------------------------------------------------------
    // YASAM DONGUSU
    // ------------------------------------------------------------------
    @Override public void addNotify() {
        super.addNotify();
        sonZaman = System.nanoTime();
        dongu.start();
        calisiyor = true;
    }

    @Override public void removeNotify() {
        dongu.stop();
        calisiyor = false;
        super.removeNotify();
    }

    @Override public void oyunuDurdur() {
        if (dongu != null && calisiyor) {
            dongu.stop();
            calisiyor = false;
        }
    }

    @Override public void yenidenBaslat() {
        yakalandi = false;
        oyuncuSifirla();
        dusmanlariDizer();
        if (!calisiyor) {
            sonZaman = System.nanoTime();
            dongu.start();
            calisiyor = true;
        }
        odakAl();
        repaint();
    }

    @Override public void yeniLabirent(int[][] yeni, int dusmanAdeti) {
        this.labirent = yeni;
        this.gz = yeni[0].length;
        this.gy = yeni.length;
        this.cikisX = gz - 2;
        this.cikisY = gy - 2;
        this.dusmanAdeti = dusmanAdeti;
        yenidenBaslat();
    }

    @Override public void odakAl() {
        requestFocusInWindow();
    }

    /** Rastgele modda Pencere seviyeyi buradan bildirir (hiz olcekleme icin). */
    public void setSeviye(int seviye) {
        this.seviye = seviye;
    }

    private void oyuncuSifirla() {
        ox = 1.5;
        oy = 1.5;
        aci = 0.0;
        java.util.Arrays.fill(basili, false);
    }

    private void dusmanlariDizer() {
        double tabanSure = Math.max(0.34, 0.45 - 0.02 * (seviye - 1));
        Enemy.uret(dusmanlar, labirent, 1, 1, cikisX, cikisY, dusmanAdeti, tabanSure, rng);
    }

    // ------------------------------------------------------------------
    // GIRIS
    // ------------------------------------------------------------------
    private void girisKur() {
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                int kod = e.getKeyCode();
                if (kod < 600) basili[kod] = true;
                if (kod == KeyEvent.VK_ESCAPE) { menuyeDon.run(); }
                else if (kod == KeyEvent.VK_R && yakalandi) { tekrarZamanla.run(); }
                else if (kod == KeyEvent.VK_M) { haritaGoster = !haritaGoster; }
            }
            @Override public void keyReleased(KeyEvent e) {
                int kod = e.getKeyCode();
                if (kod < 600) basili[kod] = false;
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { requestFocusInWindow(); }
        });
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { durakladi = false; }
            @Override public void focusLost(FocusEvent e) {
                durakladi = true;
                java.util.Arrays.fill(basili, false);
            }
        });
    }

    // ------------------------------------------------------------------
    // OYUN DONGUSU
    // ------------------------------------------------------------------
    private void donguAdimi() {
        if (!isShowing()) return;
        if (getWidth() < 60 || getHeight() < 60) return;
        if (tampon == null || Math.abs(tampon.getWidth() - getWidth() / RENDER_KATSAYI) > 6
                           || Math.abs(tampon.getHeight() - getHeight() / RENDER_KATSAYI) > 6) {
            tamponKur();
        }

        long simdi = System.nanoTime();
        double dt = Math.min(0.05, (simdi - sonZaman) / 1e9);
        sonZaman = simdi;

        if (!durakladi && !yakalandi) guncelle(dt);
        ciz();
        repaint();
    }

    private void tamponKur() {
        tw = Math.max(320, getWidth() / RENDER_KATSAYI);
        th = Math.max(200, getHeight() / RENDER_KATSAYI);
        tampon = new BufferedImage(tw, th, BufferedImage.TYPE_INT_RGB);
        piksel = ((DataBufferInt) tampon.getRaster().getDataBuffer()).getData();
        zKuyruk = new double[tw];
    }

    private void guncelle(double dt) {
        // donus
        double donus = 0;
        if (basili[KeyEvent.VK_RIGHT] || basili[KeyEvent.VK_E]) donus += 1;
        if (basili[KeyEvent.VK_LEFT]  || basili[KeyEvent.VK_Q]) donus -= 1;
        aci += donus * DONUS_HIZI * dt;
        if (aci >= Math.PI * 2) aci -= Math.PI * 2;
        if (aci < 0) aci += Math.PI * 2;

        // hareket (ileri-geri + yan kayma)
        double ileri = 0, yana = 0;
        if (basili[KeyEvent.VK_W] || basili[KeyEvent.VK_UP]) ileri += 1;
        if (basili[KeyEvent.VK_S] || basili[KeyEvent.VK_DOWN]) ileri -= 1;
        if (basili[KeyEvent.VK_D]) yana += 1;
        if (basili[KeyEvent.VK_A]) yana -= 1;
        double dirX = Math.cos(aci), dirY = Math.sin(aci);
        double vx = dirX * ileri - dirY * yana;   // sag vektor = (-dirY, dirX)
        double vy = dirY * ileri + dirX * yana;
        double uzun = Math.hypot(vx, vy);
        if (uzun > 1e-9) {
            double olcek = OYUNCU_HIZI * dt / Math.max(1.0, uzun);
            double nx = ox + vx * olcek;
            double ny = oy + vy * olcek;
            // eksen ayri carpisma: duvarlara kayarak ilerleme
            if (!cakisiyor(nx, oy)) ox = nx;
            if (!cakisiyor(ox, ny)) oy = ny;
        }

        // dusmanlar
        int oHx = (int) ox, oHy = (int) oy;
        for (Enemy d : dusmanlar) {
            d.guncelle(dt, ox, oy, oHx, oHy, labirent, dusmanlar, rng);
            if (Math.hypot(ox - d.fx, oy - d.fy) < Enemy.YAKALAMA_MESAFESI) {
                yakalandi = true;
                Toolkit.getDefaultToolkit().beep();
                break;
            }
        }
        if (yakalandi) return;

        // cikis portali
        if (oHx == cikisX && oHy == cikisY) {
            if (rastgeleMod) {
                if (cikisUlasildi != null) cikisUlasildi.run();
            } else {
                sonrakiSeviye();
            }
        }
    }

    private boolean duvarMi(double x, double y) {
        int ix = (int) Math.floor(x), iy = (int) Math.floor(y);
        if (ix < 0 || iy < 0 || ix >= gz || iy >= gy) return true;
        return labirent[iy][ix] == 1;
    }

    private boolean cakisiyor(double x, double y) {
        return duvarMi(x - CARPMA_YARICAPI, y - CARPMA_YARICAPI)
            || duvarMi(x + CARPMA_YARICAPI, y - CARPMA_YARICAPI)
            || duvarMi(x - CARPMA_YARICAPI, y + CARPMA_YARICAPI)
            || duvarMi(x + CARPMA_YARICAPI, y + CARPMA_YARICAPI);
    }

    private void sonrakiSeviye() {
        seviye++;
        if (seviye >= 5) {
            oyunuDurdur();
            javax.swing.JOptionPane.showMessageDialog(this, "Tebrikler! Tüm labirentleri bitirdiniz.");
            menuyeDon.run();
            return;
        }
        labirent = Labirentler.seviyeLabirenti(seviye);
        gz = labirent[0].length;
        gy = labirent.length;
        cikisX = gz - 2;
        cikisY = gy - 2;
        dusmanAdeti = Math.min(seviye, 4);
        oyuncuSifirla();
        dusmanlariDizer();
        if (cikisUlasildi != null) cikisUlasildi.run();
    }

    // ------------------------------------------------------------------
    // 3D RENDER
    // ------------------------------------------------------------------
    private void ciz() {
        double dirX = Math.cos(aci), dirY = Math.sin(aci);
        double duzX = -dirY * KAMERA_DUZ;  // kamera duzlemi: oyuncunun sagina isaret eder
        double duzY = dirX * KAMERA_DUZ;

        // 1) tavan + zemin (satur bazli, mesafe sisi)
        for (int y = 0; y < th; y++) {
            boolean zeminMi = y > th / 2;
            double mesafe = (th / 2.0) / (zeminMi ? (y - th / 2.0 + 0.01) : (th / 2.0 - y + 0.01));
            int sisF = (int) (Math.max(0.05, 1.0 - mesafe / GORUS_SINIRI) * 256);
            int r, g, b;
            if (zeminMi) { r = 96; g = 88; b = 74; }
            else         { r = 42; g = 50; b = 72; }
            int deger = 0xFF000000
                    | (((r * sisF) >> 8) << 16)
                    | (((g * sisF) >> 8) << 8)
                    | ((b * sisF) >> 8);
            java.util.Arrays.fill(piksel, y * tw, y * tw + tw, deger);
        }

        // 2) duvarlar (DDA isin izleme + tugla dokusu)
        for (int x = 0; x < tw; x++) {
            double kameraX = 2.0 * x / tw - 1.0;
            double isinX = dirX + duzX * kameraX;
            double isinY = dirY + duzY * kameraX;

            int hucreX = (int) ox, hucreY = (int) oy;
            double yanDeltaX = (isinX == 0) ? 1e30 : Math.abs(1 / isinX);
            double yanDeltaY = (isinY == 0) ? 1e30 : Math.abs(1 / isinY);
            int adimX, adimY;
            double yanMesX, yanMesY;
            if (isinX < 0) { adimX = -1; yanMesX = (ox - hucreX) * yanDeltaX; }
            else           { adimX = 1;  yanMesX = (hucreX + 1.0 - ox) * yanDeltaX; }
            if (isinY < 0) { adimY = -1; yanMesY = (oy - hucreY) * yanDeltaY; }
            else           { adimY = 1;  yanMesY = (hucreY + 1.0 - oy) * yanDeltaY; }

            int yan = 0;
            double perpMesafe = GORUS_SINIRI;
            for (int adim = 0; adim < 128; adim++) {
                if (yanMesX < yanMesY) { yanMesX += yanDeltaX; hucreX += adimX; yan = 0; }
                else                   { yanMesY += yanDeltaY; hucreY += adimY; yan = 1; }
                if (hucreX < 0 || hucreY < 0 || hucreX >= gz || hucreY >= gy) break;
                if (labirent[hucreY][hucreX] == 1) {
                    perpMesafe = (yan == 0) ? yanMesX - yanDeltaX : yanMesY - yanDeltaY;
                    break;
                }
            }
            if (perpMesafe < 0.01) perpMesafe = 0.01;
            zKuyruk[x] = perpMesafe;

            int cizgiH = (int) (th / perpMesafe);
            int basY = Math.max(0, th / 2 - cizgiH / 2);
            int bitY = Math.min(th - 1, th / 2 + cizgiH / 2);

            // duvar uzerindeki yatay doku koordinati
            double duvarX = (yan == 0) ? oy + perpMesafe * isinY : ox + perpMesafe * isinX;
            duvarX -= Math.floor(duvarX);
            int texX = (int) (duvarX * 16);
            if ((yan == 0 && isinX > 0) || (yan == 1 && isinY < 0)) texX = 15 - texX;

            int sisF = (int) (Math.max(0.07, 1.0 - perpMesafe / GORUS_SINIRI) * 256);
            int yonF = (yan == 1) ? 192 : 256; // yonlu golgeleme

            for (int y = basY; y <= bitY; y++) {
                int texY = ((y - th / 2 + cizgiH / 2) * 16) / cizgiH;
                if (texY < 0) texY = 0; else if (texY > 15) texY = 15;
                // prosedurel tugla deseni: 4px satirlar, 8px tuglalar, 1px harc
                int satir = texY >> 2;
                int kaydir = (satir & 1) << 2;
                int tx = (texX + kaydir) & 15;
                boolean harc = (texY & 3) == 0 || (tx & 7) == 0;
                int ton;
                if (harc) ton = -70;
                else {
                    int tuglaNo = satir * 5 + (tx >> 3);
                    ton = (((tuglaNo * 7 + 3) & 7) - 3) * 6;
                }
                int r = (150 + ton) * sisF * yonF >> 16;
                int g = (106 + ton) * sisF * yonF >> 16;
                int b = (72 + ton) * sisF * yonF >> 16;
                piksel[y * tw + x] = 0xFF000000 | (r << 16) | (g << 8) | b;
            }
        }

        // 3) sprite'lar (uzaktan yakina) — dusmanlar + cikis portali
        List<Sprite> spriteListesi = new ArrayList<>();
        long simdiMs = System.currentTimeMillis();
        double portalOlcek = 0.94 + 0.05 * Math.sin(simdiMs / 300.0);
        spriteListesi.add(new Sprite(portalGorsel, cikisX + 0.5, cikisY + 0.5, 0.95 * portalOlcek));
        for (Enemy d : dusmanlar) spriteListesi.add(new Sprite(dusmanGorsel[d.tip], d.fx, d.fy, 0.74));

        double invDet = 1.0 / (duzX * dirY - dirX * duzY);
        for (Sprite s : spriteListesi) {
            double sx = s.x - ox, sy = s.y - oy;
            s.derinlik = invDet * (-duzY * sx + duzX * sy);
            s.yatay = invDet * (dirY * sx - dirX * sy);
        }
        spriteListesi.sort((a, b) -> Double.compare(b.derinlik, a.derinlik));

        for (Sprite s : spriteListesi) {
            if (s.derinlik <= 0.08 || s.derinlik > GORUS_SINIRI) continue;
            int ekranX = (int) ((tw / 2.0) * (1 + s.yatay / s.derinlik));
            int hucrePiksel = (int) (th / s.derinlik);
            int spriteH = (int) (hucrePiksel * s.yukseklikOrani);
            if (spriteH < 2) continue;
            int spriteW = (int) (spriteH * (double) s.gorsel.getWidth() / s.gorsel.getHeight());
            int altY = th / 2 + hucrePiksel / 2;
            int ustY = altY - spriteH;
            int basX = ekranX - spriteW / 2;
            int bitX = basX + spriteW;
            int gW = s.gorsel.getWidth(), gH = s.gorsel.getHeight();
            int[] spritePiksel = ((DataBufferInt) s.gorsel.getRaster().getDataBuffer()).getData();

            int sisF = (int) (Math.max(0.08, 1.0 - s.derinlik / GORUS_SINIRI) * 256);
            for (int x = Math.max(0, basX); x < Math.min(tw, bitX); x++) {
                if (zKuyruk[x] <= s.derinlik) continue;  // duvar arkasinda
                int texX = (x - basX) * gW / spriteW;
                if (texX < 0 || texX >= gW) continue;
                for (int y = Math.max(0, ustY); y < Math.min(th, altY); y++) {
                    int texY = (y - ustY) * gH / spriteH;
                    if (texY < 0 || texY >= gH) continue;
                    int kaynak = spritePiksel[texY * gW + texX];
                    int alfa = (kaynak >>> 24);
                    if (alfa < 12) continue;
                    int hedef = piksel[y * tw + x];
                    int sr = ((kaynak >> 16) & 255) * sisF >> 8;
                    int sg = ((kaynak >> 8) & 255) * sisF >> 8;
                    int sb = (kaynak & 255) * sisF >> 8;
                    int dr = (hedef >> 16) & 255, dg = (hedef >> 8) & 255, db = hedef & 255;
                    int t = alfa;
                    int mr = (sr * t + dr * (255 - t)) / 255;
                    int mg = (sg * t + dg * (255 - t)) / 255;
                    int mb = (sb * t + db * (255 - t)) / 255;
                    piksel[y * tw + x] = 0xFF000000 | (mr << 16) | (mg << 8) | mb;
                }
            }
        }
    }

    /** Sprite araci kayit. */
    private static final class Sprite {
        final BufferedImage gorsel;
        final double x, y;
        final double yukseklikOrani;
        double derinlik, yatay;
        Sprite(BufferedImage gorsel, double x, double y, double yukseklikOrani) {
            this.gorsel = gorsel;
            this.x = x;
            this.y = y;
            this.yukseklikOrani = yukseklikOrani;
        }
    }

    // ------------------------------------------------------------------
    // KATMANLAR (minimap, nişangah, vinyet, bildirimler)
    // ------------------------------------------------------------------
    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        if (tampon == null) return;
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(tampon, 0, 0, getWidth(), getHeight(), null);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int pw = getWidth(), ph = getHeight();

        // dusman yakinligi vinyeti
        double enYakin = Double.MAX_VALUE;
        for (Enemy d : dusmanlar) enYakin = Math.min(enYakin, Math.hypot(ox - d.fx, oy - d.fy));
        if (!dusmanlar.isEmpty()) Gorseller.vinyetCiz(g, pw, ph, (4.5 - enYakin) / 4.5);

        // nisangah
        g.setColor(new Color(255, 255, 255, 190));
        g.fillRect(pw / 2 - 1, ph / 2 - 5, 2, 4);
        g.fillRect(pw / 2 - 1, ph / 2 + 2, 2, 4);
        g.fillRect(pw / 2 - 5, ph / 2 - 1, 4, 2);
        g.fillRect(pw / 2 + 2, ph / 2 - 1, 4, 2);

        if (haritaGoster && !yakalandi) miniHaritaCiz(g, pw);

        // alt ipucu satiri
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.setColor(new Color(255, 255, 255, 130));
        String ipucu = "W A S D / ↑↓ hareket   ←→ dön   M harita   ESC menü";
        g.drawString(ipucu, (pw - g.getFontMetrics().stringWidth(ipucu)) / 2, ph - 10);

        if (yakalandi) Gorseller.oyunBittiCiz(g, pw, ph, System.currentTimeMillis());
        else if (durakladi) Gorseller.durakladiCiz(g, pw, ph);
        g.dispose();
    }

    private void miniHaritaCiz(Graphics2D g, int pw) {
        int hucre = (pw < 700) ? 4 : 6;
        int mw = gz * hucre, mh = gy * hucre;
        int x0 = pw - mw - 16, y0 = 16;
        if (mw > pw / 3) { hucre = Math.max(2, (pw / 3) / gz); mw = gz * hucre; mh = gy * hucre; x0 = pw - mw - 16; }
        g.setColor(new Color(8, 12, 24, 200));
        g.fillRect(x0 - 4, y0 - 4, mw + 8, mh + 8);
        g.setColor(new Color(90, 130, 200, 120));
        g.drawRect(x0 - 4, y0 - 4, mw + 8, mh + 8);

        for (int y = 0; y < gy; y++) {
            for (int x = 0; x < gz; x++) {
                if (labirent[y][x] == 1) {
                    g.setColor(new Color(130, 142, 175, 230));
                    g.fillRect(x0 + x * hucre, y0 + y * hucre, hucre, hucre);
                }
            }
        }
        // cikis (hep gorunur)
        g.setColor(new Color(70, 255, 160));
        g.fillRect(x0 + cikisX * hucre - 1, y0 + cikisY * hucre - 1, hucre + 2, hucre + 2);
        // dusmanlar (yakin olanlar)
        for (Enemy d : dusmanlar) {
            double mesafe = Math.hypot(ox - d.fx, oy - d.fy);
            if (mesafe <= 9) {
                g.setColor(d.kovaliyorMu() ? new Color(255, 80, 60) : new Color(255, 150, 60, 180));
                g.fillOval(x0 + (int) (d.fx * hucre) - 2, y0 + (int) (d.fy * hucre) - 2,
                           Math.max(3, hucre - 2), Math.max(3, hucre - 2));
            }
        }
        // oyuncu + bakis yonune cizgi
        g.setColor(new Color(90, 220, 255));
        g.fillOval(x0 + (int) (ox * hucre) - 3, y0 + (int) (oy * hucre) - 3, 6, 6);
        g.setStroke(new BasicStroke(1.6f));
        g.drawLine(x0 + (int) (ox * hucre), y0 + (int) (oy * hucre),
                   x0 + (int) ((ox + Math.cos(aci) * 2.5) * hucre),
                   y0 + (int) ((oy + Math.sin(aci) * 2.5) * hucre));
    }
}
