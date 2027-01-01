package labirentgame;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;


public class UsedLabirentPanel extends JPanel implements OyunPaneli {
    private int[][] labirent;
    private int size = 25;
    private int viewDistance = 6;
    int PlayerX = 1, PlayerY = 1;
    private Runnable onWin; // Oyuncu kazandığında tetiklenecek olay

    // Düşmanlar
    final List<Enemy> dusmanlar = new ArrayList<>();
    private final Random rng = new Random();
    private int dusmanAdeti;
    private int seviye;
    private boolean yakalandi = false;

    // Silah: mermi = düşman sayısı - 1, atış son gittiğin yöne gider
    int kurusun = 0;
    private final java.util.function.IntConsumer kurusunBildirici;
    int yonX = 1, yonY = 0;             // son hareket yönü (başlangıç: doğu)
    private long atesIziZamani = 0, isaretZamani = 0, bosUyariZamani = 0;
    private int izX0, izY0, izX1, izY1; // namlu izi çizgi uçları (hücre)

    private final Runnable menuyeDon;
    private final Runnable tekrarZamanla;

    private final Timer dusmanDongusu;
    private long sonZaman = System.nanoTime();
    private boolean calisiyor = false;

    public UsedLabirentPanel(int[][] ilkLabirent, int dusmanAdeti, int seviye,
                             Runnable onWin, Runnable menuyeDon, Runnable tekrarZamanla,
                             java.util.function.IntConsumer kurusunBildirici){
        this.labirent = ilkLabirent;
        this.onWin = onWin;
        this.dusmanAdeti = dusmanAdeti;
        this.seviye = seviye;
        this.menuyeDon = menuyeDon;
        this.tekrarZamanla = tekrarZamanla;
        this.kurusunBildirici = kurusunBildirici;

        setPreferredSize(new Dimension(labirent[0].length * size, labirent.length * size));

        setFocusable(true);//tuş algılama için kullandık
        addKeyListener(new KeyAdapter(){
            @Override
            public void keyPressed(KeyEvent event){
                if (yakalandi) {
                    int kod = event.getKeyCode();
                    if (kod == KeyEvent.VK_R) tekrarZamanla.run();
                    else if (kod == KeyEvent.VK_ESCAPE) menuyeDon.run();
                    return;
                }
                int key = event.getKeyCode();

                // atış yönünü güncelle (son basılan yön)
                if(key == KeyEvent.VK_UP || key == KeyEvent.VK_W)    { yonX = 0;  yonY = -1; }
                if(key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S)  { yonX = 0;  yonY = 1;  }
                if(key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A)  { yonX = -1; yonY = 0;  }
                if(key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) { yonX = 1;  yonY = 0;  }
                if(key == KeyEvent.VK_SPACE) { atesEt(); }

                //HAREKET
                if((key == KeyEvent.VK_UP || key == KeyEvent.VK_W) && labirent[PlayerY - 1][PlayerX] == 0) PlayerY--;
                if((key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) && labirent[PlayerY + 1][PlayerX] == 0) PlayerY++;
                if((key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) && labirent[PlayerY][PlayerX - 1] == 0) PlayerX--;
                if((key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) && labirent[PlayerY][PlayerX + 1] == 0) PlayerX++;


                //Oyuncu Kırmızı noktaya(bitiş noktası) varınca çalışacak kod
                if(PlayerX == labirent[0].length - 2 && PlayerY == labirent.length - 2) {
                    if(onWin != null) {
                        onWin.run();
                    }
                } else {
                    repaint();
                }
            }
        });
        dusmanlariDizer();
        dusmanDongusu = new Timer(16, e -> dusmanAdimi());
    }

    @Override public void addNotify() { super.addNotify(); sonZaman = System.nanoTime(); dusmanDongusu.start(); calisiyor = true; }
    @Override public void removeNotify() { dusmanDongusu.stop(); calisiyor = false; super.removeNotify(); }

    private void dusmanlariDizer() {
        double tabanSure = Math.max(0.34, 0.45 - 0.02 * (seviye - 1));
        Enemy.uret(dusmanlar, labirent, PlayerX, PlayerY,
                   labirent[0].length - 2, labirent.length - 2,
                   dusmanAdeti, tabanSure, rng);
        // mermi = düşman sayısı - 1
        kurusun = Math.max(0, dusmanAdeti - 1);
        if (kurusunBildirici != null) kurusunBildirici.accept(kurusun);
    }

    // ------------------------------------------------------------------
    // SILAH — son hareket yönünde hucre hucre isin, ilk dusmani vurur
    // ------------------------------------------------------------------
    void atesEt() {
        if (yakalandi) return;
        if (kurusun <= 0) {
            bosUyariZamani = System.currentTimeMillis();
            repaint();
            return;
        }
        kurusun--;
        if (kurusunBildirici != null) kurusunBildirici.accept(kurusun);

        int hx = PlayerX, hy = PlayerY;
        izX0 = PlayerX; izY0 = PlayerY;
        izX1 = hx; izY1 = hy;
        Enemy hedef = null;
        while (true) {
            hx += yonX; hy += yonY;
            if (hx < 0 || hy < 0 || hx >= labirent[0].length || hy >= labirent.length) break;
            if (labirent[hy][hx] == 1) break;
            izX1 = hx; izY1 = hy;
            for (Enemy d : dusmanlar) {
                if ((int) Math.round(d.fx - 0.5) == hx && (int) Math.round(d.fy - 0.5) == hy) { hedef = d; break; }
            }
            if (hedef != null) break;
        }
        atesIziZamani = System.currentTimeMillis();
        if (hedef != null) {
            dusmanlar.remove(hedef);
            isaretZamani = System.currentTimeMillis();
            java.awt.Toolkit.getDefaultToolkit().beep();
        }
        repaint();
    }

    private void dusmanAdimi() {
        if (!isShowing() || yakalandi) { sonZaman = System.nanoTime(); return; }
        long simdi = System.nanoTime();
        double dt = Math.min(0.05, (simdi - sonZaman) / 1e9);
        sonZaman = simdi;
        double oFx = PlayerX + 0.5, oFy = PlayerY + 0.5;
        for (Enemy d : dusmanlar) {
            d.guncelle(dt, oFx, oFy, PlayerX, PlayerY, labirent, dusmanlar, rng);
            if (Math.hypot(oFx - d.fx, oFy - d.fy) < Enemy.YAKALAMA_MESAFESI) {
                yakalandi = true;
                java.awt.Toolkit.getDefaultToolkit().beep();
                break;
            }
        }
        repaint();
    }

    // Dışarıdan yeni harita yüklemek için kullanacağımız metod
    public void setLabirent(int[][] yeniLabirent, int dusmanAdeti, int seviye) {
        this.labirent = yeniLabirent;
        this.dusmanAdeti = dusmanAdeti;
        this.seviye = seviye;
        yenidenBaslat();
    }

    @Override public void oyunuDurdur() {
        if (dusmanDongusu != null && calisiyor) { dusmanDongusu.stop(); calisiyor = false; }
    }

    @Override public void yenidenBaslat() {
        yakalandi = false;
        this.PlayerX = 1;
        this.PlayerY = 1;
        dusmanlariDizer();
        if (!calisiyor) { sonZaman = System.nanoTime(); dusmanDongusu.start(); calisiyor = true; }
        requestFocusInWindow();
        repaint(); // Ekranı yeni labirent ile çizmek için
    }

    @Override public void yeniLabirent(int[][] yeni, int dusmanAdeti) {
        setLabirent(yeni, dusmanAdeti, seviye);
    }

    @Override public void odakAl() { requestFocusInWindow(); }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);

        for(int y = 0; y < labirent.length; y++){
            for(int x = 0; x < labirent[0].length; x++){

                double dx = x - PlayerX;
                double dy = y - PlayerY;
                double Distance = Math.sqrt(dx * dx + dy * dy);

                if(Distance >= viewDistance){
                    g.setColor(new Color(20,20,20));
                }else{
                    if(labirent[y][x] == 1){
                        g.setColor(Color.BLACK);
                    } else {
                        g.setColor(Color.WHITE);
                    }

                }
                g.fillRect(x * size, y * size, size, size);


            }
        }
            //Player
            g.setColor(Color.GREEN);
            g.fillOval(PlayerX * size, PlayerY * size, size, size);

        if(Math.hypot((labirent[0].length - 2) - PlayerX, (labirent.length - 2) - PlayerY) < viewDistance){
            g.setColor(Color.RED);
            g.fillRect((labirent[0].length - 2) * size, (labirent.length - 2) * size, size, size);
        }

        // Düşmanlar
        for (Enemy d : dusmanlar) {
            double mesafe = Math.hypot(d.fx - (PlayerX + 0.5), d.fy - (PlayerY + 0.5));
            if (mesafe > viewDistance + 0.6) continue;
            int boyut = (int) (size * 0.8);
            int ex = (int) (d.fx * size) - boyut / 2;
            int ey = (int) (d.fy * size) - boyut / 2;
            g.setColor(d.kovaliyorMu() ? new Color(215, 40, 35) : new Color(160, 60, 50));
            g.fillOval(ex, ey, boyut, boyut);
            g.setColor(new Color(255, 215, 70));
            g.fillOval(ex + boyut / 5, ey + boyut / 4, boyut / 5, boyut / 4);
            g.fillOval(ex + boyut * 3 / 5, ey + boyut / 4, boyut / 5, boyut / 4);
        }

        if (yakalandi) {
            Gorseller.oyunBittiCiz((Graphics2D) g, getWidth(), getHeight(), System.currentTimeMillis());
        }

        // silah efektleri: namlu izi, isaret X'i, mermi gostergesi, bos uyari
        long t = System.currentTimeMillis();
        double izOran = (t - atesIziZamani) / 140.0;
        if (izOran >= 0 && izOran < 1 && !yakalandi) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new java.awt.BasicStroke(3f));
            g2.setColor(new Color(255, 235, 120, (int) (200 * (1 - izOran))));
            g2.drawLine((int) ((izX0 + 0.5) * size), (int) ((izY0 + 0.5) * size),
                        (int) ((izX1 + 0.5) * size), (int) ((izY1 + 0.5) * size));
            g2.dispose();
        }
        double isaretOran = (t - isaretZamani) / 250.0;
        if (isaretOran >= 0 && isaretOran < 1) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setStroke(new java.awt.BasicStroke(2.5f));
            g2.setColor(new Color(255, 70, 60, (int) (235 * (1 - isaretOran))));
            int cxp = (int) ((izX1 + 0.5) * size), cyp = (int) ((izY1 + 0.5) * size), r = size / 2;
            g2.drawLine(cxp - r, cyp - r, cxp + r, cyp + r);
            g2.drawLine(cxp - r, cyp + r, cxp + r, cyp - r);
            g2.dispose();
        }
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.setColor(kurusun > 0 ? new Color(255, 230, 160) : new Color(255, 90, 80));
        g.drawString("KURŞUN: " + kurusun, 10, 20);
        double bosOran = (t - bosUyariZamani) / 700.0;
        if (bosOran >= 0 && bosOran < 1 && !yakalandi) {
            g.setColor(new Color(255, 150, 140, (int) (210 * (1 - bosOran))));
            g.drawString("MÜHİMMAT YOK", 10, 40);
        }
    }
}
