package labirentgame;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;


public class Pencere extends JFrame {

    private static final int NORMAL_SURE = 80;
    private static final int RASTGELE_SURE = 60;
    private static final Color VURGU_MAVI = new Color(70, 210, 255);
    private static final Color VURGU_MOR = new Color(150, 120, 255);
    private static final Color VURGU_YESIL = new Color(80, 230, 150);
    private static final Color VURGU_TURUNCU = new Color(255, 170, 70);
    private static final Color VURGU_KIRMIZI = new Color(255, 92, 80);

    private boolean rastgeleMod = false;
    private boolean ucBoyutlu = true;
    private int seviye = 1;

    private TimeManager timer;
    private OyunPaneli aktifOyun;

    private JPanel kartAlani;
    private CardLayout kartlar;
    private JPanel oyunAlani;
    private JPanel yanPanel;
    private JLabel sureEtiket, seviyeEtiket, modEtiket, kurusunEtiket;
    private JTextArea kontrolAlani;
    private MenuPanel menuPanel;

    public Pencere() {
        setTitle("Labirent 3D — Raycast Edition");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 620));
        setIconImage(simgeUret());
        arayuzKur();
        menuGoster();
    }

    // ==================================================================
    // ARAYÜZ KURULUMU
    // ==================================================================
    private void arayuzKur() {
        kartlar = new CardLayout();
        kartAlani = new JPanel(kartlar);
        kartAlani.setBackground(new Color(7, 10, 20));

        menuPanel = new MenuPanel();
        oyunAlani = new JPanel(new BorderLayout());
        oyunAlani.setBackground(Color.BLACK);

        kartAlani.add(menuPanel, "MENU");
        kartAlani.add(oyunAlani, "OYUN");

        yanPanel = yanPanelKur();

        setLayout(new BorderLayout());
        add(kartAlani, BorderLayout.CENTER);
        add(yanPanel, BorderLayout.EAST);
    }

    private JPanel yanPanelKur() {
        JPanel p = new JPanel();
        p.setPreferredSize(new Dimension(250, 0));
        p.setBackground(new Color(13, 17, 32));
        p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        p.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;

        JLabel logo = new JLabel("LABİRENT 3D", JLabel.CENTER);
        logo.setFont(new Font("SansSerif", Font.BOLD, 22));
        logo.setForeground(VURGU_MAVI);
        g.gridy++; g.insets = new Insets(0, 0, 10, 0);
        p.add(logo, g);

        g.gridy++; g.insets = new Insets(0, 0, 14, 0);
        p.add(new JSeparator(), g);

        g.gridy++; g.insets = new Insets(6, 0, 0, 0);
        kucukEtiket("SÜRE", new Color(150, 160, 185), g, p);

        sureEtiket = new JLabel("—", JLabel.CENTER);
        sureEtiket.setFont(new Font("SansSerif", Font.BOLD, 36));
        sureEtiket.setForeground(VURGU_TURUNCU);
        g.gridy++; g.insets = new Insets(0, 0, 10, 0);
        p.add(sureEtiket, g);

        g.gridy++; g.insets = new Insets(6, 0, 0, 0);
        kucukEtiket("SEVİYE", new Color(150, 160, 185), g, p);

        seviyeEtiket = new JLabel("1", JLabel.CENTER);
        seviyeEtiket.setFont(new Font("SansSerif", Font.BOLD, 36));
        seviyeEtiket.setForeground(VURGU_MAVI);
        g.gridy++; g.insets = new Insets(0, 0, 10, 0);
        p.add(seviyeEtiket, g);

        g.gridy++; g.insets = new Insets(6, 0, 0, 0);
        kucukEtiket("KURŞUN", new Color(150, 160, 185), g, p);

        kurusunEtiket = new JLabel("—", JLabel.CENTER);
        kurusunEtiket.setFont(new Font("SansSerif", Font.BOLD, 36));
        kurusunEtiket.setForeground(new Color(255, 120, 100));
        g.gridy++; g.insets = new Insets(0, 0, 10, 0);
        p.add(kurusunEtiket, g);

        g.gridy++; g.insets = new Insets(6, 0, 0, 0);
        kucukEtiket("MOD", new Color(150, 160, 185), g, p);

        modEtiket = new JLabel("—", JLabel.CENTER);
        modEtiket.setFont(new Font("SansSerif", Font.BOLD, 14));
        modEtiket.setForeground(new Color(190, 200, 220));
        g.gridy++; g.insets = new Insets(0, 0, 14, 0);
        p.add(modEtiket, g);

        g.gridy++; g.insets = new Insets(0, 0, 14, 0);
        p.add(new JSeparator(), g);

        kontrolAlani = new JTextArea();
        kontrolAlani.setEditable(false);
        kontrolAlani.setFocusable(false);
        kontrolAlani.setFont(new Font("SansSerif", Font.PLAIN, 12));
        kontrolAlani.setBackground(new Color(13, 17, 32));
        kontrolAlani.setForeground(new Color(165, 175, 200));
        kontrolAlani.setLineWrap(true);
        kontrolAlani.setWrapStyleWord(true);
        g.gridy++; g.weighty = 1; g.fill = GridBagConstraints.BOTH;
        p.add(kontrolAlani, g);

        JButton geri = new SusluDugme("ANA MENÜ", VURGU_KIRMIZI);
        geri.addActionListener(e -> menuGoster());
        g.gridy++; g.weighty = 0; g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(10, 0, 0, 0);
        p.add(geri, g);

        return p;
    }

    private void kucukEtiket(String metin, Color renk, GridBagConstraints g, JPanel hedef) {
        JLabel l = new JLabel(metin);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(renk);
        hedef.add(l, g);
    }

    /** Basit, prosedurel pencere simgesi. */
    private BufferedImage simgeUret() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(13, 17, 32));
        g.fillRect(0, 0, 64, 64);
        g.setColor(VURGU_MAVI);
        g.setStroke(new BasicStroke(4f));
        g.drawRect(6, 6, 52, 52);
        g.drawLine(6, 26, 26, 26); g.drawLine(26, 6, 26, 26);
        g.drawLine(38, 58, 38, 38); g.drawLine(38, 38, 58, 38);
        g.setColor(VURGU_YESIL);
        g.fillOval(12, 12, 10, 10);
        g.setColor(VURGU_KIRMIZI);
        g.fillRect(46, 46, 8, 8);
        g.dispose();
        return img;
    }

    // ==================================================================
    // OYUN AKIŞI
    // ==================================================================
    private void menuGoster() {
        if (timer != null) timer.stop();
        if (aktifOyun != null) aktifOyun.oyunuDurdur();
        aktifOyun = null;
        seviye = 1;
        sureEtiket.setText("—");
        seviyeEtiket.setText("1");
        kurusunEtiket.setText("—");
        modEtiket.setText("—");
        yanPanel.setVisible(false);
        kartlar.show(kartAlani, "MENU");
    }

    private void oyunuBaslat(boolean rastgele) {
        if (timer != null) timer.stop();
        if (aktifOyun != null) aktifOyun.oyunuDurdur();
        aktifOyun = null;
        rastgeleMod = rastgele;
        seviye = 1;
        seviyeEtiket.setText("1");
        modEtiket.setText((rastgele ? "RASTGELE" : "NORMAL") + " • " + (ucBoyutlu ? "3D" : "2D"));
        kontrolAlaniGuncelle();

        int sure = rastgele ? RASTGELE_SURE : NORMAL_SURE;
        sureEtiket.setText(String.valueOf(sure));
        timer = new TimeManager(sureEtiket, sure, this::sureBitti);
        timer.start();

        int dusman = Math.min(seviye, 4);
        JComponent panel;
        if (ucBoyutlu) {
            int[][] baslangic = rastgele ? rastgeleLabirentUret() : Labirentler.KOLAY;
            RaycastPanel rp = new RaycastPanel(baslangic, dusman, seviye, rastgele,
                    this::cikisUlasildi, this::menuGoster, this::tekrarBaslat, this::kurusunGoster);
            panel = rp;
            aktifOyun = rp;
        } else if (rastgele) {
            UsedLabirentPanel p = new UsedLabirentPanel(rastgeleLabirentUret(), dusman, seviye,
                    this::rastgeleKazanildi, this::menuGoster, this::tekrarBaslat, this::kurusunGoster);
            panel = p;
            aktifOyun = p;
        } else {
            LabirentPanel p = new LabirentPanel(this::seviyeAtlandi, this::menuGoster,
                    this::tekrarBaslat, this::kurusunGoster);
            panel = p;
            aktifOyun = p;
        }

        oyunAlani.removeAll();
        oyunAlani.add(panel, BorderLayout.CENTER);
        oyunAlani.revalidate();
        oyunAlani.repaint();
        yanPanel.setVisible(true);
        kartlar.show(kartAlani, "OYUN");
        SwingUtilities.invokeLater(() -> aktifOyun.odakAl());
    }

    private int[][] rastgeleLabirentUret() {
        LabirentGEN uretici = new LabirentGEN(31, 31);
        uretici.uret(1, 1);
        return uretici.getLabirent();
    }

    /** RaycastPanel cikisa ulasinca: moda gore dogru akisi sec. */
    private void cikisUlasildi() {
        if (rastgeleMod) rastgeleKazanildi();
        else seviyeAtlandi();
    }

    /** Paneller mermi sayisi degistikce buraya bildirir (dusman sayisi - 1 kurali). */
    private void kurusunGoster(int adet) {
        kurusunEtiket.setText(String.valueOf(adet));
    }

    /** Normal modda her seviyede: HUD + süre yenile (panel labirenti kendi değiştirir). */
    private void seviyeAtlandi() {
        seviye++;
        seviyeEtiket.setText(String.valueOf(seviye));
        zamanYenile(NORMAL_SURE);
    }

    /** Rastgele modda çıkışa ulaşılınca: yeni labirent üret ve panele yolla. */
    private void rastgeleKazanildi() {
        seviye++;
        seviyeEtiket.setText(String.valueOf(seviye));
        zamanYenile(RASTGELE_SURE);
        if (aktifOyun instanceof RaycastPanel) {
            ((RaycastPanel) aktifOyun).setSeviye(seviye);
        }
        aktifOyun.yeniLabirent(rastgeleLabirentUret(), Math.min(seviye, 4));
    }

    /** Yakalanınca R: bulunulan seviyeyi sıfırla ve süreyi tazele. */
    private void tekrarBaslat() {
        if (aktifOyun == null) return;
        zamanYenile(rastgeleMod ? RASTGELE_SURE : NORMAL_SURE);
        aktifOyun.yenidenBaslat();
    }

    private void zamanYenile(int saniye) {
        if (timer != null) {
            timer.setTimer(saniye);
            timer.start();
        }
        sureEtiket.setText(String.valueOf(saniye));
    }

    /** Süre doldu: oyunu durdur ve sonuç ekranını göster. */
    private void sureBitti() {
        if (aktifOyun != null) aktifOyun.oyunuDurdur();
        aktifOyun = null;
        oyunAlani.removeAll();
        JPanel sonuc = sonucEkrani("SÜRE BİTTİ!", "Seviye " + seviye + "'de kalındı.", VURGU_TURUNCU);
        oyunAlani.add(sonuc, BorderLayout.CENTER);
        oyunAlani.revalidate();
        oyunAlani.repaint();
    }

    private JPanel sonucEkrani(String baslik, String altMetin, Color vurgu) {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g0) {
                super.paintComponent(g0);
                Graphics2D g = (Graphics2D) g0;
                g.setPaint(new GradientPaint(0, 0, new Color(10, 12, 24), 0, getHeight(), new Color(4, 5, 12)));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.insets = new Insets(8, 0, 8, 0);
        JLabel l1 = new JLabel(baslik, JLabel.CENTER);
        l1.setFont(new Font("SansSerif", Font.BOLD, 52));
        l1.setForeground(vurgu);
        p.add(l1, g);
        g.gridy++;
        JLabel l2 = new JLabel(altMetin, JLabel.CENTER);
        l2.setFont(new Font("SansSerif", Font.PLAIN, 18));
        l2.setForeground(new Color(200, 205, 220));
        p.add(l2, g);
        g.gridy++; g.insets = new Insets(26, 0, 6, 0);
        JButton tekrar = new SusluDugme("TEKRAR DENE (R)", VURGU_YESIL);
        tekrar.addActionListener(e -> oyunuBaslat(rastgeleMod));
        p.add(tekrar, g);
        g.gridy++; g.insets = new Insets(6, 0, 0, 0);
        JButton menu = new SusluDugme("ANA MENÜ", VURGU_KIRMIZI);
        menu.addActionListener(e -> menuGoster());
        p.add(menu, g);
        return p;
    }

    private void kontrolAlaniGuncelle() {
        if (ucBoyutlu) {
            kontrolAlani.setText("""
                    3D GÖRÜNÜM
                    W / S      ileri – geri
                    A / D      yan kayma
                    ← → (Q/E)  dönme
                    Boşluk/Tık ateş
                    M          mini harita aç/kapa
                    ESC        ana menü
                    Mermi = düşman − 1; isabetli atış öldürür!""");
        } else {
            kontrolAlani.setText("""
                    2D GÖRÜNÜM
                    W A S D / Ok tuşları   hücre hücre hareket
                    Boşluk    son gittiğin yöne ateş
                    ESC        ana menü
                    Mermi = düşman − 1; seçmeli vur!""");
        }
    }

    // ==================================================================
    // YARDIM PENCERESİ
    // ==================================================================
    private void yardimGoster() {
        JDialog dlg = new JDialog(this, "Nasıl Oynanır?", true);
        dlg.getContentPane().setBackground(new Color(13, 17, 32));
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(13, 17, 32));
        p.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.fill = GridBagConstraints.HORIZONTAL;

        String html = "<html><body style='width:430px;color:#dfe4f2;font-family:SansSerif;font-size:13px'>"
            + "<h2 style='color:#46d2ff;margin:0 0 4px 0'>Amaç</h2>"
            + "<p>Kırmızı/yeşil <b>çıkış portalına</b> ulaşmadan önce süreyi yönet, "
            + "labirentteki <b style='color:#ff5c50'>düşmanlardan</b> kaç. Onlar yakınlığını "
            + "hissettiklerinde kovalamaya başlar; ekranın kenarları kızarmaya başladıysa kaçma zamanı!</p>"
            + "<h2 style='color:#46d2ff;margin:10px 0 4px 0'>Kontroller — 3D Görünüm</h2>"
            + "<p><b>W/S</b> ileri-geri &nbsp;•&nbsp; <b>A/D</b> yan kayma &nbsp;•&nbsp; "
            + "<b>←/→ veya Q/E</b> dönme<br><b>M</b> mini harita &nbsp;•&nbsp; "
            + "<b>ESC</b> ana menü &nbsp;•&nbsp; <b>R</b> yakalanınca tekrar dene</p>"
            + "<h2 style='color:#46d2ff;margin:10px 0 4px 0'>Kontroller — 2D Görünüm</h2>"
            + "<p><b>W A S D</b> veya <b>ok tuşları</b> ile hücre hücre hareket.</p>"
            + "<h2 style='color:#46d2ff;margin:10px 0 4px 0'>Silah</h2>"
            + "<p><b>Boşluk</b> veya <b>sol tık</b> ile ateş edersin; nereye bakıyorsan oraya "
            + "isabetli atış düşmanı öldürür. <b style='color:#ff7864'>Mermi sayısı = düşman sayısı − 1</b>: "
            + "yani herkesi vuramazsın — kimi vureceğini seç, gerisinden kaç! "
            + "Mermiler her seviyede/yeni labirentte yenilenir.</p>"
            + "<h2 style='color:#46d2ff;margin:10px 0 4px 0'>Modlar</h2>"
            + "<p><b>Normal Oyun:</b> 4 sabit labirent, seviye başına süre yenilenir (80 sn). "
            + "<b>Rastgele Labirent:</b> her seviyede yeni üretilen 31×31 labirent (60 sn). "
            + "Her seviyede düşman sayısı artar.</p>"
            + "</body></html>";
        JLabel icerik = new JLabel(html);
        g.gridy++;
        p.add(icerik, g);
        g.gridy++; g.insets = new Insets(16, 0, 0, 0);
        JButton tamam = new SusluDugme("ANLADIM", VURGU_MAVI);
        tamam.addActionListener(e -> dlg.dispose());
        p.add(tamam, g);
        dlg.setContentPane(p);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    // ==================================================================
    // ANA MENÜ (animasyonlu arka plan + parçacıklar + parlak başlık)
    // ==================================================================
    private class MenuPanel extends JPanel {
        private final List<double[]> parcaciklar = new ArrayList<>();
        private final Random rng = new Random();
        private final Timer animasyon;

        MenuPanel() {
            setLayout(new GridBagLayout());
            setPreferredSize(new Dimension(1040, 640));
            setBackground(new Color(7, 10, 20));

            for (int i = 0; i < 70; i++) {
                parcaciklar.add(new double[]{
                    rng.nextDouble(), rng.nextDouble(),          // x, y (0..1)
                    0.004 + rng.nextDouble() * 0.012,            // hız
                    1 + rng.nextDouble() * 2.4,                  // boyut
                    rng.nextDouble() * Math.PI * 2});            // faz
            }
            animasyon = new Timer(33, e -> { if (isShowing()) repaint(); });

            GridBagConstraints g = new GridBagConstraints();
            g.gridx = 0; g.insets = new Insets(9, 0, 9, 0); g.fill = GridBagConstraints.NONE;

            // başlık alanının üzerine buton binmesini engelleyen boşluk
            g.gridy = 1;
            add(javax.swing.Box.createVerticalStrut(170), g);

            JButton normal = new SusluDugme("NORMAL OYUN", VURGU_MAVI);
            normal.addActionListener(e -> oyunuBaslat(false));
            g.gridy = 2;
            add(normal, g);

            JButton rastgele = new SusluDugme("RASTGELE LABİRENT", VURGU_MOR);
            rastgele.addActionListener(e -> oyunuBaslat(true));
            g.gridy = 3;
            add(rastgele, g);

            JButton gorunum = new SusluDugme("GÖRÜNÜM: 3D FPS", VURGU_YESIL);
            gorunum.addActionListener(e -> {
                ucBoyutlu = !ucBoyutlu;
                gorunum.setText(ucBoyutlu ? "GÖRÜNÜM: 3D FPS" : "GÖRÜNÜM: 2D KLASİK");
            });
            g.gridy = 4;
            add(gorunum, g);

            JButton yardim = new SusluDugme("NASIL OYNANIR?", VURGU_TURUNCU);
            yardim.addActionListener(e -> yardimGoster());
            g.gridy = 5;
            add(yardim, g);
        }

        @Override public void addNotify() { super.addNotify(); animasyon.start(); }
        @Override public void removeNotify() { animasyon.stop(); super.removeNotify(); }

        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            long t = System.currentTimeMillis();

            // degrade zemin
            g.setPaint(new GradientPaint(0, 0, new Color(9, 13, 30), 0, h, new Color(4, 6, 14)));
            g.fillRect(0, 0, w, h);

            // yukarı süzülen parçacıklar
            for (double[] pz : parcaciklar) {
                pz[1] -= pz[2] / 30.0;
                if (pz[1] < -0.02) { pz[1] = 1.02; pz[0] = rng.nextDouble(); }
                double paril = 0.35 + 0.3 * Math.sin(t / 700.0 + pz[4]);
                g.setColor(new Color(120, 200, 255, (int) (paril * 90)));
                g.fillOval((int) (pz[0] * w), (int) (pz[1] * h), (int) pz[3], (int) pz[3]);
            }

            // başlık
            Font baslikFont = new Font("SansSerif", Font.BOLD, Math.max(58, w / 14));
            String baslik = "LABİRENT";
            g.setFont(baslikFont);
            FontMetrics fm = g.getFontMetrics();
            int bx = (w - fm.stringWidth(baslik)) / 2;
            int by = h / 2 - 118;
            double nabiz = (Math.sin(t / 500.0) + 1) / 2;

            g.setColor(new Color(0, 0, 0, 210));
            g.drawString(baslik, bx + 5, by + 5);
            g.setPaint(new GradientPaint(bx, by - fm.getAscent(), VURGU_MAVI, bx, by, VURGU_MOR));
            g.drawString(baslik, bx, by);
            // nabız gibi atan dış hat
            g.setStroke(new BasicStroke(1.6f));
            g.setColor(new Color(120, 220, 255, (int) (60 + nabiz * 90)));
            g.drawString(baslik, bx, by);

            g.setFont(new Font("SansSerif", Font.BOLD, 15));
            g.setColor(new Color(140, 220, 255, 210));
            String alt = "3 D   R A Y C A S T   S Ü R Ü M Ü";
            g.drawString(alt, (w - g.getFontMetrics().stringWidth(alt)) / 2, by + 34);

            // alt bilgi
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.setColor(new Color(120, 128, 150));
            String[] satirlar = {
                "Orijinal: Emirhan Doğan • Tahacan Demirbaş",
                "3D motoru: DDA raycasting — dokulu duvarlar, sprite düşmanlar, z-buffer"
            };
            int fy = h - 40;
            for (String s : satirlar) {
                g.drawString(s, (w - g.getFontMetrics().stringWidth(s)) / 2, fy);
                fy += 17;
            }
        }
    }

    // ==================================================================
    // NEON STİL BUTON
    // ==================================================================
    private static class SusluDugme extends JButton {
        private final Color vurgu;
        private boolean uzerinde;

        SusluDugme(String metin, Color vurgu) {
            super(metin);
            this.vurgu = vurgu;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setFont(new Font("SansSerif", Font.BOLD, 16));
            setForeground(Color.WHITE);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(300, 48));
            setMaximumSize(new Dimension(300, 48));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { uzerinde = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { uzerinde = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            if (uzerinde) {
                // dış parıltı
                for (int i = 5; i >= 1; i--) {
                    g.setColor(new Color(vurgu.getRed(), vurgu.getGreen(), vurgu.getBlue(), 26));
                    g.fillRoundRect(-i * 2, -i * 2, w + i * 4, h + i * 4, 18 + i * 4, 18 + i * 4);
                }
            }
            g.setColor(uzerinde ? new Color(vurgu.getRed(), vurgu.getGreen(), vurgu.getBlue(), 70)
                                : new Color(255, 255, 255, 20));
            g.fillRoundRect(0, 0, w, h, 16, 16);
            g.setStroke(new BasicStroke(1.8f));
            g.setColor(uzerinde ? vurgu.brighter() : vurgu.darker().darker());
            g.drawRoundRect(1, 1, w - 2, h - 2, 16, 16);

            FontMetrics fm = g.getFontMetrics();
            g.setColor(uzerinde ? Color.WHITE : new Color(225, 230, 245));
            g.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                         (h - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}
