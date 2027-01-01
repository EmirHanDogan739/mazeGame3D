package labirentgame;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;


public final class Gorseller {

    private Gorseller() {}

    // ------------------------------------------------------------------
    // DUSMAN SPRITE'I (verim: 96x144, arka plan seffaf)
    // ------------------------------------------------------------------
    public static BufferedImage dusmanSpriteUret(int tip) {
        int w = 96, h = 144;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color acik, koyu;
        switch (tip % 3) {
            case 1:  acik = new Color(196, 96, 28);  koyu = new Color(110, 48, 10);  break;
            case 2:  acik = new Color(128, 56, 168); koyu = new Color(66, 26, 92);   break;
            default: acik = new Color(168, 34, 40);  koyu = new Color(88, 14, 18);   break;
        }

        // boynuzlar (govdenin arkasinda kalsin diye once)
        g.setColor(koyu.darker());
        PolygonN solBoynuz = new PolygonN();
        solBoynuz.ekle(26, 46); solBoynuz.ekle(12, 8); solBoynuz.ekle(40, 32);
        g.fill(solBoynuz.olustur());
        PolygonN sagBoynuz = new PolygonN();
        sagBoynuz.ekle(70, 46); sagBoynuz.ekle(84, 8); sagBoynuz.ekle(56, 32);
        g.fill(sagBoynuz.olustur());

        // govde: ust u yuvarlak, alti disli hayalet silueti
        Path2D govde = new Path2D.Double();
        int ustY = 30, altY = 130, solX = 15, sagX = 81;
        govde.moveTo(solX, altY);
        govde.lineTo(solX, ustY + 24);
        govde.quadTo(solX, ustY, w / 2.0, ustY);
        govde.quadTo(sagX, ustY, sagX, ustY + 24);
        govde.lineTo(sagX, altY);
        int dis = (sagX - solX) / 6;
        for (int i = 0; i < 6; i++) {
            int x1 = sagX - i * dis - dis / 2;
            int x2 = sagX - (i + 1) * dis;
            govde.lineTo(x1, altY + (i % 2 == 0 ? 10 : 14));
            govde.lineTo(x2, altY);
        }
        govde.closePath();
        g.setPaint(new GradientPaint(0, ustY, acik, 0, altY, koyu));
        g.fill(govde);
        g.setStroke(new BasicStroke(2.5f));
        g.setColor(koyu.darker().darker());
        g.draw(govde);

        // gozler (kor sacma sarisi)
        Color goz = new Color(255, 210, 60);
        for (int yon = -1; yon <= 1; yon += 2) {
            double gozMx = w / 2.0 + yon * 17;
            g.setColor(goz);
            g.fill(new Ellipse2D.Double(gozMx - 9, 62, 18, 22));
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(gozMx - 4, 66, 7, 8));
            // ofkeyle kas
            g.setStroke(new BasicStroke(6f));
            g.setColor(koyu.darker());
            g.drawLine((int) (gozMx + yon * 11), 55, (int) (gozMx - yon * 8), 62);
        }

        // disli ağız
        g.setStroke(new BasicStroke(4.5f));
        g.setColor(koyu.darker().darker());
        Path2D agiz = new Path2D.Double();
        agiz.moveTo(30, 100);
        for (int i = 0; i < 5; i++) {
            agiz.lineTo(30 + i * 8 + 4, 100 + (i % 2 == 0 ? 9 : 0));
        }
        g.draw(agiz);

        g.dispose();
        return img;
    }

    // ------------------------------------------------------------------
    // CIKIS PORTALI (96x128)
    // ------------------------------------------------------------------
    public static BufferedImage portalSpriteUret() {
        int w = 96, h = 128;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double mx = w / 2.0, my = h / 2.0;

        // dis parilta
        float[] oranlar = {0f, 0.45f, 1f};
        Color[] renkler = {new Color(80, 255, 170, 150), new Color(40, 200, 255, 70), new Color(0, 0, 0, 0)};
        g.setPaint(new RadialGradientPaint((float) mx, (float) my, 46f, oranlar, renkler));
        g.fill(new Ellipse2D.Double(mx - 47, my - 47, 94, 94));

        // ic karalik
        g.setPaint(new RadialGradientPaint((float) mx, (float) my, 30f,
                new float[]{0f, 1f}, new Color[]{new Color(6, 24, 18), new Color(10, 60, 45)}));
        g.fill(new Ellipse2D.Double(mx - 30, my - 30, 60, 60));

        // halkalar
        g.setStroke(new BasicStroke(4f));
        g.setColor(new Color(60, 255, 160, 220));
        g.draw(new Ellipse2D.Double(mx - 32, my - 32, 64, 64));
        g.setStroke(new BasicStroke(3f));
        g.setColor(new Color(90, 220, 255, 200));
        g.draw(new Ellipse2D.Double(mx - 22, my - 22, 44, 44));
        g.setColor(new Color(230, 255, 245));
        g.fill(new Ellipse2D.Double(mx - 8, my - 8, 16, 16));

        g.dispose();
        return img;
    }

    // ------------------------------------------------------------------
    // PIXEL SILAH MODELI (36x18, ARKADAN gorunum, Wolfenstein tarzi ortada tutulur)
    // Ustten alta: arka nisangah -> sungu -> govde+serit
    // Parcalar prosedurel cizilir; ekranda en-yakin-komsu ile buyutulerek cizilir.
    // ------------------------------------------------------------------
    public static BufferedImage silahSpriteUret() {
        PikselTuval t = new PikselTuval(36, 18);
        int K = 0xFF1A1C26;  // kontur
        int M = 0xFF5C647A;  // orta celik
        int L = 0xFFA5AFC8;  // acik celik (parilti)
        int D = 0xFF363C4C;  // koyu celik
        int D2 = 0xFF262A36; // horoz (en koyu)
        int C = 0xFF46D2FF;  // turkuaz serit

        // govde + turkuaz serit
        t.dikdortgen(13, 14, 10, 4, D);
        t.dikdortgen(14, 15, 8, 2, C);
        t.cerceve(13, 14, 10, 4, K);

        // sungu (arka ucu): perspektifle yukari dogru daralan yamuk
        //  - ust satir kontur, altinda parilti satiri, sol isik seridi, alt bant koyu, ortada horoz
        for (int y = 2; y <= 13; y++) {
            int genislik = 8 + (int) Math.round((y - 2) * 4.0 / 11.0);
            int x0 = 18 - genislik / 2;
            int renk = (y == 2) ? K : (y == 3 ? L : (y >= 11 ? D : M));
            t.dikdortgen(x0, y, genislik, 1, renk);
            if (y > 2) {
                t.nokta(x0, y, K);                     // sol kontur
                t.nokta(x0 + genislik - 1, y, K);       // sag kontur
                if (y < 11) t.nokta(x0 + 1, y, L);      // sol isik seridi
            }
        }
        t.dikdortgen(16, 8, 4, 3, D2);                  // horoz

        // arka nisangah (çentikli iki direk)
        t.dikdortgen(14, 0, 8, 2, K);
        t.dikdortgen(15, 0, 2, 2, L);
        t.dikdortgen(19, 0, 2, 2, L);

        return t.gorsel();
    }

    /** Namlu alevi (16x16): beyaz cekirdek, sari elmas, turuncu kose isinlari. */
    public static BufferedImage namluAleviUret() {
        PikselTuval t = new PikselTuval(16, 16);
        int beyaz = 0xFFFFFFFF, sari = 0xFFFFE866, turuncu = 0xFFFF8C2E;
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int dx = x - 7, dy = y - 7;
                int d = Math.abs(dx) + Math.abs(dy);
                if (d <= 2) t.nokta(x, y, beyaz);
                else if (d <= 6) t.nokta(x, y, sari);
                else if (Math.abs(dx) == Math.abs(dy)) t.nokta(x, y, turuncu);
            }
        }
        return t.gorsel();
    }

    /** Kucuk piksel tuvali: seffaf ARGB, piksel piksel cizim yardimcilari. */
    private static final class PikselTuval {
        private final int w, h;
        private final int[] p;
        PikselTuval(int w, int h) { this.w = w; this.h = h; p = new int[w * h]; }
        void nokta(int x, int y, int c) {
            if (x >= 0 && y >= 0 && x < w && y < h) p[y * w + x] = c;
        }
        void dikdortgen(int x, int y, int gw, int gh, int c) {
            for (int yy = y; yy < y + gh; yy++) for (int xx = x; xx < x + gw; xx++) nokta(xx, yy, c);
        }
        void cerceve(int x, int y, int gw, int gh, int c) {
            dikdortgen(x, y, gw, 1, c);
            dikdortgen(x, y + gh - 1, gw, 1, c);
            dikdortgen(x, y, 1, gh, c);
            dikdortgen(x + gw - 1, y, 1, gh, c);
        }
        BufferedImage gorsel() {
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            img.setRGB(0, 0, w, h, p, 0, w);
            return img;
        }
    }

    // ------------------------------------------------------------------
    // EKRAN USTU KATMANLAR
    // ------------------------------------------------------------------

    /** Dusman yakinligina gore kirmizi vinyet (guc: 0..1). */
    public static void vinyetCiz(Graphics2D g, int w, int h, double guc) {
        if (guc <= 0.01) return;
        guc = Math.min(1.0, guc);
        float[] oranlar = {0f, 0.55f, 1f};
        Color[] renkler = {
            new Color(180, 20, 20, 0),
            new Color(180, 20, 20, 0),
            new Color(190, (int) (20 - guc * 15), 20, (int) (guc * 130))
        };
        g.setPaint(new RadialGradientPaint(w / 2.0f, h / 2.0f, Math.max(w, h) * 0.72f, oranlar, renkler));
        g.fillRect(0, 0, w, h);
    }

    /** Yakalanma ekrani. */
    public static void oyunBittiCiz(Graphics2D g, int w, int h, long zamanMs) {
        g.setColor(new Color(10, 4, 4, 205));
        g.fillRect(0, 0, w, h);

        Font buyuk = new Font("SansSerif", Font.BOLD, Math.max(34, w / 16));
        String metin = "DÜŞMAN SENİ YAKALADI!";
        g.setFont(buyuk);
        int tw = g.getFontMetrics().stringWidth(metin);
        int x = (w - tw) / 2, y = h / 2 - 20;

        // nabiz gibi atan parlaklik
        double nabiz = (Math.sin(zamanMs / 240.0) + 1) / 2;
        g.setColor(new Color(0, 0, 0, 230));
        g.drawString(metin, x + 3, y + 3);
        g.setColor(karisdir(new Color(255, 60, 50), new Color(255, 130, 90), nabiz));
        g.drawString(metin, x, y);

        g.setFont(new Font("SansSerif", Font.PLAIN, Math.max(15, w / 40)));
        g.setColor(new Color(235, 235, 235));
        String ipucu = "R — Tekrar Dene        ESC — Ana Menü";
        g.drawString(ipucu, (w - g.getFontMetrics().stringWidth(ipucu)) / 2, y + 46);
    }

    /** Odak kaybinda duraklama ekrani. */
    public static void durakladiCiz(Graphics2D g, int w, int h) {
        g.setColor(new Color(6, 8, 16, 190));
        g.fillRect(0, 0, w, h);
        g.setFont(new Font("SansSerif", Font.BOLD, Math.max(26, w / 22)));
        g.setColor(new Color(120, 210, 255));
        String metin = "DURAKLADI";
        g.drawString(metin, (w - g.getFontMetrics().stringWidth(metin)) / 2, h / 2);
        g.setFont(new Font("SansSerif", Font.PLAIN, Math.max(13, w / 48)));
        g.setColor(new Color(210, 210, 220));
        String ipucu = "Devam etmek için oyun alanına tıkla";
        g.drawString(ipucu, (w - g.getFontMetrics().stringWidth(ipucu)) / 2, h / 2 + 30);
    }

    private static Color karisdir(Color a, Color b, double t) {
        return new Color(
            (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
            (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
            (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Kucuk yardimci: poligon kurucu. */
    private static final class PolygonN {
        private final Path2D yol = new Path2D.Double();
        private boolean ilk = true;
        void ekle(double x, double y) {
            if (ilk) { yol.moveTo(x, y); ilk = false; } else yol.lineTo(x, y);
        }
        Path2D olustur() { yol.closePath(); return yol; }
    }
}
