package labirentgame;

import java.awt.Color;
import java.awt.Dimension;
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

    private final Runnable menuyeDon;
    private final Runnable tekrarZamanla;

    private final Timer dusmanDongusu;
    private long sonZaman = System.nanoTime();
    private boolean calisiyor = false;

    public UsedLabirentPanel(int[][] ilkLabirent, int dusmanAdeti, int seviye,
                             Runnable onWin, Runnable menuyeDon, Runnable tekrarZamanla){
        this.labirent = ilkLabirent;
        this.onWin = onWin;
        this.dusmanAdeti = dusmanAdeti;
        this.seviye = seviye;
        this.menuyeDon = menuyeDon;
        this.tekrarZamanla = tekrarZamanla;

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
    }
}
