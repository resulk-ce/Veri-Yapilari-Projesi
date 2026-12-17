package arayuz;

import com.mycompany.veriyapilariprojesi.SistemYoneticisi;
import dosyaislemleri.AdminPaneli;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import varliklar.Kullanici;
import varliklar.Urun;
import veriyapilari.BagliListe;
import veriyapilari.Sepet;
import veriyapilari.SiparisYoneticisi;

// ana katalog ekrani urunleri listeleme filtreleme sepete ekleme ve profil islemleri buradan yonetiliyor
public class AnaEkran extends JFrame {

    private enum SimgeTuru {
        ANA_SAYFA, BUTCE, SEPET, KART_TABLO, ARA,
        KAT_TUMU, KAT_ELEKTRONIK, KAT_AKSESUAR, KAT_KITAP, KAT_GIYIM, KAT_GENEL,
        SIRALA, URUN_EKLE
    }

    private static final String TUMU = "Tümü";

    private SistemYoneticisi sistem;
    private SiparisYoneticisi siparisYoneticisi;
    private Kullanici kullanici;
    private Sepet sepet;

    private String gorunenKullaniciAdi;
    private String telefonNo = "";
    private String seciliKategori = TUMU;
    private DefaultTableModel tabloModeli;
    private JTable tablo;
    private JTextField txtArama;
    private JPanel kategoriChipPaneli;
    private JPanel urunKartIzgarasi;
    private JPanel merkezKartDegistirici;
    private CardLayout merkezKartDuzeni;
    private boolean kartGorunumuAktif = true;

    private JTextField txtMinFiyat;
    private JTextField txtMaxFiyat;
    private boolean fiyatFiltreAktif = false;
    private double filtreMin = 0.0;
    private double filtreMax = Double.MAX_VALUE;
    private int siralamaModu = 0;

    private JButton btnSepet;
    private JLabel lblProfilAd;

    private JLayeredPane katmanliKok;
    private JPanel anaIcerikPaneli;
    private JPanel toastPaneli;
    private JLabel lblToastMesaj;
    private Timer toastZamanlayici;

    private JPanel profilMenuKarti;
    private Component profilKaynakBilesen;
    private AWTEventListener disTiklamaDinleyici;

    // kurucu metotta ortak sepeti baglayip bildirim ve acilir profil menusu icin katmanli yapiyi kurdum
    public AnaEkran(SistemYoneticisi sistem, SiparisYoneticisi siparisYoneticisi, Kullanici kullanici) {
        this.sistem = sistem;
        this.siparisYoneticisi = siparisYoneticisi;
        this.kullanici = kullanici;
        this.sepet = sistem.getSepet();
        this.gorunenKullaniciAdi = kullanici.getKullaniciAdi();

        setTitle("NovaSepet - Ürün Kataloğu");
        setSize(1366, 800);
        setMinimumSize(new Dimension(1120, 680));
        setLocationRelativeTo(null);

        katmanliKok = new JLayeredPane();
        setContentPane(katmanliKok);

        anaIcerikPaneli = Tema.degradeArkaPlanPaneli();
        anaIcerikPaneli.setBorder(BorderFactory.createEmptyBorder(14, 18, 18, 18));

        anaIcerikPaneli.add(ustMenuBarOlustur(), BorderLayout.NORTH);
        anaIcerikPaneli.add(ortaVitrinPaneliOlustur(), BorderLayout.CENTER);

        katmanliKok.add(anaIcerikPaneli, JLayeredPane.DEFAULT_LAYER);
        toastPaneliniOlustur();
        katmanliKok.add(toastPaneli, JLayeredPane.POPUP_LAYER);

        profilMenuKartiniOlustur();
        katmanliKok.add(profilMenuKarti, JLayeredPane.DRAG_LAYER);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                yerlesimiGuncelle();
            }

            @Override
            public void componentMoved(java.awt.event.ComponentEvent e) {
                yerlesimiGuncelle();
            }
        });

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                uygulamayiKapat();
            }
        });

        // profil menusunun disina tiklaninca menuyu kapatan dinleyici
        disTiklamaDinleyici = event -> {
            if (!(event instanceof MouseEvent) || !profilMenuKarti.isVisible()) {
                return;
            }
            MouseEvent me = (MouseEvent) event;
            if (me.getID() == MouseEvent.MOUSE_PRESSED) {
                Component tiklanan = me.getComponent();
                if (tiklanan == null) {
                    return;
                }
                boolean menuIci = SwingUtilities.isDescendingFrom(tiklanan, profilMenuKarti);
                boolean kaynakIci = profilKaynakBilesen != null
                        && SwingUtilities.isDescendingFrom(tiklanan, profilKaynakBilesen);
                if (!menuIci && !kaynakIci) {
                    profilMenusunuKapat();
                }
            }
        };
        java.awt.Toolkit.getDefaultToolkit().addAWTEventListener(
                disTiklamaDinleyici, java.awt.AWTEvent.MOUSE_EVENT_MASK);

        baslangicUrunFotolariniHazirla();
        kategorileriDoldur();
        tabloyuDoldur();
        butceEtiketiniYenile();
        sepetButonunuYenile();
        validate();
        yerlesimiGuncelle();
    }

    // urun gorseli yoksa kodla otomatik png cizip urunler klasorune kaydediyorum
    private void baslangicUrunFotolariniHazirla() {
        File klasor = new File("urunler");
        if (!klasor.exists()) {
            klasor.mkdirs();
        }
        if (sistem == null || sistem.getUrunListesi() == null) {
            return;
        }
        BagliListe.Dugum gecici = sistem.getUrunListesi().getBas();
        while (gecici != null) {
            Urun u = gecici.veri;
            if (u != null && u.getId() <= 104) {
                File pngDosya = new File(klasor, u.getId() + ".png");
                File jpgDosya = new File(klasor, u.getId() + ".jpg");
                if (!pngDosya.exists() && !jpgDosya.exists()) {
                    BufferedImage foto = urunFotografiOlustur(u);
                    try {
                        ImageIO.write(foto, "png", pngDosya);
                    } catch (Exception ignored) {
                    }
                }
            }
            gecici = gecici.sonraki;
        }
    }

    private BufferedImage urunFotografiOlustur(Urun u) {
        int w = 320;
        int h = 220;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        String ad = u.getAd() == null ? "" : u.getAd().toLowerCase();
        Color bg1;
        Color bg2;
        if (ad.contains("klavye") && ad.contains("bilek")) {
            bg1 = new Color(36, 42, 58);
            bg2 = new Color(66, 54, 92);
        } else if (ad.contains("klavye")) {
            bg1 = new Color(28, 32, 46);
            bg2 = new Color(54, 62, 88);
        } else if (ad.contains("mouse")) {
            bg1 = new Color(34, 38, 52);
            bg2 = new Color(76, 62, 108);
        } else {
            bg1 = new Color(42, 34, 58);
            bg2 = new Color(86, 56, 78);
        }

        g2.setPaint(new GradientPaint(0, 0, bg1, w, h, bg2));
        g2.fillRect(0, 0, w, h);

        g2.setColor(new Color(255, 255, 255, 18));
        g2.fillOval(w - 95, -35, 140, 140);
        g2.fillOval(-35, h - 85, 130, 130);

        int cx = w / 2;
        int cy = h / 2 - 6;

        if (ad.contains("klavye") && ad.contains("bilek")) {
            g2.setColor(new Color(22, 25, 36));
            g2.fill(new RoundRectangle2D.Float(cx - 88, cy - 28, 176, 44, 10, 10));
            g2.setColor(new Color(238, 242, 250));
            for (int r = 0; r < 2; r++) {
                for (int c = 0; c < 10; c++) {
                    g2.fill(new RoundRectangle2D.Float(cx - 78 + c * 16, cy - 20 + r * 15, 12, 11, 3, 3));
                }
            }
            g2.setPaint(new GradientPaint(cx - 88, cy + 20, new Color(244, 143, 128), cx + 88, cy + 44, new Color(188, 112, 142)));
            g2.fill(new RoundRectangle2D.Float(cx - 88, cy + 20, 176, 22, 10, 10));
        } else if (ad.contains("klavye")) {
            g2.setColor(new Color(20, 23, 33));
            g2.fill(new RoundRectangle2D.Float(cx - 92, cy - 32, 184, 64, 12, 12));
            Color[] tusRenkleri = {
                    new Color(244, 143, 128), new Color(168, 182, 240), new Color(248, 250, 252)
            };
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 11; c++) {
                    Color kr = (r == 0 && c == 0) ? tusRenkleri[0]
                            : ((r == 1 && c == 10) ? tusRenkleri[1] : tusRenkleri[2]);
                    g2.setColor(kr);
                    g2.fill(new RoundRectangle2D.Float(cx - 81 + c * 15, cy - 23 + r * 16, 11, 11, 3, 3));
                }
            }
        } else if (ad.contains("mouse")) {
            g2.setColor(new Color(18, 20, 30));
            g2.fill(new RoundRectangle2D.Float(cx - 38, cy - 54, 76, 108, 38, 38));
            g2.setStroke(new BasicStroke(2.5f));
            g2.setColor(new Color(110, 122, 168));
            g2.drawLine(cx, cy - 52, cx, cy - 6);
            g2.drawLine(cx - 36, cy - 6, cx + 36, cy - 6);
            g2.setColor(new Color(244, 143, 128));
            g2.fill(new RoundRectangle2D.Float(cx - 5, cy - 38, 10, 24, 5, 5));
        } else {
            g2.setStroke(new BasicStroke(11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(235, 238, 248));
            g2.drawArc(cx - 50, cy - 54, 100, 82, 0, 180);
            g2.setColor(new Color(244, 143, 128));
            g2.fill(new RoundRectangle2D.Float(cx - 64, cy - 16, 24, 52, 12, 12));
            g2.fill(new RoundRectangle2D.Float(cx + 40, cy - 16, 24, 52, 12, 12));
            g2.setColor(new Color(32, 36, 50));
            g2.fill(new RoundRectangle2D.Float(cx - 56, cy - 8, 8, 36, 4, 4));
            g2.fill(new RoundRectangle2D.Float(cx + 48, cy - 8, 8, 36, 4, 4));
        }

        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.setColor(new Color(255, 255, 255, 220));
        String etiket = u.getAd() == null ? "" : u.getAd();
        int metinW = g2.getFontMetrics().stringWidth(etiket);
        g2.drawString(etiket, Math.max(12, (w - metinW) / 2), h - 14);

        g2.dispose();
        return img;
    }

    private boolean saticiMi() {
        return kullanici != null && "ADMIN".equalsIgnoreCase(kullanici.getRol());
    }

    @Override
    public void setVisible(boolean b) {
        super.setVisible(b);
        if (b) {
            SwingUtilities.invokeLater(() -> {
                validate();
                yerlesimiGuncelle();
            });
        }
    }

    // harici ikon dosyasi yerine graphics2d ile vektorel simgeler cizdim
    private Icon simgeOlustur(final SimgeTuru tur, final Color renk) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(renk);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                switch (tur) {
                    case ANA_SAYFA:
                        int[] px = {x + 2, x + 8, x + 14};
                        int[] py = {y + 8, y + 2, y + 8};
                        g2.drawPolyline(px, py, 3);
                        g2.drawRoundRect(x + 4, y + 7, 8, 7, 2, 2);
                        break;
                    case BUTCE:
                        g2.drawRoundRect(x + 2, y + 4, 12, 9, 2, 2);
                        g2.drawLine(x + 2, y + 7, x + 14, y + 7);
                        g2.fillOval(x + 10, y + 9, 2, 2);
                        break;
                    case SEPET:
                        g2.drawArc(x + 5, y + 2, 6, 5, 0, 180);
                        g2.drawRoundRect(x + 3, y + 5, 10, 9, 2, 2);
                        break;
                    case KART_TABLO:
                    case KAT_TUMU:
                        g2.drawRoundRect(x + 2, y + 3, 5, 4, 1, 1);
                        g2.drawRoundRect(x + 9, y + 3, 5, 4, 1, 1);
                        g2.drawRoundRect(x + 2, y + 9, 5, 4, 1, 1);
                        g2.drawRoundRect(x + 9, y + 9, 5, 4, 1, 1);
                        break;
                    case URUN_EKLE:
                        g2.drawLine(x + 8, y + 3, x + 8, y + 13);
                        g2.drawLine(x + 3, y + 8, x + 13, y + 8);
                        break;
                    case KAT_ELEKTRONIK:
                        g2.drawRoundRect(x + 3, y + 3, 10, 7, 2, 2);
                        g2.drawLine(x + 1, y + 12, x + 15, y + 12);
                        break;
                    case KAT_AKSESUAR:
                        g2.drawArc(x + 3, y + 3, 10, 10, 0, 180);
                        g2.drawRoundRect(x + 2, y + 8, 3, 5, 2, 2);
                        g2.drawRoundRect(x + 11, y + 8, 3, 5, 2, 2);
                        break;
                    case KAT_KITAP:
                        g2.drawRoundRect(x + 2, y + 3, 6, 10, 1, 1);
                        g2.drawRoundRect(x + 8, y + 3, 6, 10, 1, 1);
                        break;
                    case KAT_GIYIM:
                        g2.drawPolygon(
                                new int[]{x + 5, x + 11, x + 14, x + 12, x + 11, x + 5, x + 4, x + 2},
                                new int[]{y + 3, y + 3, y + 6, y + 8, y + 7, y + 7, y + 8, y + 6},
                                8
                        );
                        g2.drawRect(x + 5, y + 7, 6, 6);
                        break;
                    case KAT_GENEL:
                        g2.drawPolygon(
                                new int[]{x + 8, x + 10, x + 14, x + 11, x + 12, x + 8, x + 4, x + 5, x + 2, x + 6},
                                new int[]{y + 2, y + 6, y + 6, y + 9, y + 13, y + 11, y + 13, y + 9, y + 6, y + 6},
                                10
                        );
                        break;
                    case SIRALA:
                        g2.drawLine(x + 5, y + 3, x + 5, y + 13);
                        g2.drawLine(x + 3, y + 5, x + 5, y + 3);
                        g2.drawLine(x + 7, y + 5, x + 5, y + 3);
                        g2.drawLine(x + 11, y + 3, x + 11, y + 13);
                        g2.drawLine(x + 9, y + 11, x + 11, y + 13);
                        g2.drawLine(x + 13, y + 11, x + 11, y + 13);
                        break;
                    case ARA:
                        g2.drawOval(x + 3, y + 3, 8, 8);
                        g2.drawLine(x + 10, y + 10, x + 14, y + 14);
                        break;
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 16;
            }

            @Override
            public int getIconHeight() {
                return 16;
            }
        };
    }

    private SimgeTuru kategoriSimgesiSec(String kategori) {
        if (kategori == null || kategori.equalsIgnoreCase(TUMU)) {
            return SimgeTuru.KAT_TUMU;
        }
        String k = kategori.toLowerCase();
        if (k.contains("elektronik") || k.contains("bilgisayar") || k.contains("teknoloji")) {
            return SimgeTuru.KAT_ELEKTRONIK;
        }
        if (k.contains("aksesuar") || k.contains("kulak")) {
            return SimgeTuru.KAT_AKSESUAR;
        }
        if (k.contains("kitap") || k.contains("kırtasiye") || k.contains("kirtasiye") || k.contains("ders")) {
            return SimgeTuru.KAT_KITAP;
        }
        if (k.contains("giyim") || k.contains("yaşam") || k.contains("yasam")) {
            return SimgeTuru.KAT_GIYIM;
        }
        return SimgeTuru.KAT_GENEL;
    }

    private JButton yuvarlakChipButon(final String yazi, final SimgeTuru simge, final boolean secili) {
        final JButton b = new JButton(yazi) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                int arc = h;

                g2.setColor(new Color(45, 50, 70, 18));
                g2.fill(new RoundRectangle2D.Float(1, 2, w - 2, h - 2, arc, arc));

                if (secili) {
                    GradientPaint gp = new GradientPaint(0, 0, Tema.VURGU_MERCAN, w, h, new Color(247, 168, 152));
                    g2.setPaint(gp);
                } else {
                    g2.setColor(getModel().isRollover()
                            ? new Color(255, 240, 236, 245)
                            : new Color(252, 249, 248, 228));
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 2, arc, arc));

                g2.setStroke(new BasicStroke(1.1f));
                g2.setColor(secili ? Tema.VURGU_MERCAN : new Color(224, 218, 236));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 2f, h - 3f, arc, arc));
                g2.dispose();
                super.paintComponent(g);
            }
        };

        Color icerikRengi = secili ? Color.WHITE : new Color(56, 60, 74);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(icerikRengi);
        b.setIcon(simgeOlustur(simge, secili ? Color.WHITE : new Color(110, 102, 134)));
        b.setIconTextGap(6);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setBorder(BorderFactory.createEmptyBorder(7, 13, 7, 15));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void yerlesimiGuncelle() {
        int w = katmanliKok.getWidth();
        int h = katmanliKok.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        anaIcerikPaneli.setBounds(0, 0, w, h);
        anaIcerikPaneli.revalidate();

        int toastW = Math.min(420, w - 60);
        int toastH = 44;
        int toastX = (w - toastW) / 2;
        int toastY = h - toastH - 22;
        toastPaneli.setBounds(toastX, toastY, toastW, toastH);

        if (profilMenuKarti != null && profilMenuKarti.isVisible() && profilKaynakBilesen != null) {
            profilMenusuKonumla();
        }
    }

    private void toastPaneliniOlustur() {
        toastPaneli = new JPanel(new BorderLayout()) {
            {
                setOpaque(false);
                setVisible(false);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                g2.setColor(new Color(25, 28, 36, 45));
                g2.fill(new RoundRectangle2D.Float(2, 4, w - 4, h - 4, 22, 22));

                g2.setColor(new Color(34, 38, 48, 238));
                g2.fill(new RoundRectangle2D.Float(0, 0, w - 2, h - 2, 22, 22));

                g2.setStroke(new BasicStroke(1.2f));
                g2.setColor(new Color(244, 143, 128, 190));
                g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f, w - 3.2f, h - 3.2f, 22, 22));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        toastPaneli.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        lblToastMesaj = new JLabel("", SwingConstants.CENTER);
        lblToastMesaj.setFont(Tema.KALIN);
        lblToastMesaj.setForeground(Color.WHITE);
        toastPaneli.add(lblToastMesaj, BorderLayout.CENTER);

        toastZamanlayici = new Timer(2200, e -> toastPaneli.setVisible(false));
        toastZamanlayici.setRepeats(false);
    }

    private void geciciMesajGoster(String mesaj) {
        lblToastMesaj.setText(mesaj);
        yerlesimiGuncelle();
        toastPaneli.setVisible(true);
        toastPaneli.repaint();
        toastZamanlayici.restart();
    }

    // sag ustteki profil menusu ad sifre telefon ve cikis islemleri buradan aciliyor
    private JPanel profilKapsuluOlustur() {
        final Image hariciAvatar = hariciResimYukle(
                "urunler" + File.separator + "avatar.png",
                "urunler" + File.separator + "avatar.jpg"
        );

        final JPanel kapsul = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)) {
            {
                setOpaque(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                int arc = h;

                g2.setColor(new Color(45, 50, 70, 16));
                g2.fill(new RoundRectangle2D.Float(1, 2, w - 2, h - 2, arc, arc));

                g2.setColor(new Color(255, 255, 255, 232));
                g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 2, arc, arc));

                g2.setStroke(new BasicStroke(1.1f));
                g2.setColor(new Color(220, 214, 234));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 2f, h - 3f, arc, arc));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        kapsul.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 14));

        JPanel avatarDaire = new JPanel() {
            {
                setOpaque(false);
                setPreferredSize(new Dimension(28, 28));
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int d = Math.min(getWidth(), getHeight());
                g2.setClip(new Ellipse2D.Float(0, 0, d, d));

                if (hariciAvatar != null) {
                    orantiIleCiz(g2, hariciAvatar, 0, 0, d, d, this);
                } else {
                    g2.setPaint(new GradientPaint(0, 0, new Color(118, 102, 168), d, d, new Color(244, 143, 128)));
                    g2.fillOval(0, 0, d, d);
                    g2.setColor(Color.WHITE);
                    g2.fillOval(d / 2 - 4, 5, 8, 8);
                    g2.fillArc(4, 15, d - 8, 14, 0, 180);
                }
                g2.dispose();
            }
        };

        String etiketAd = saticiMi() ? gorunenKullaniciAdi + " (Satıcı)" : gorunenKullaniciAdi;
        lblProfilAd = new JLabel(etiketAd);
        lblProfilAd.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblProfilAd.setForeground(Tema.YAZI);

        kapsul.add(avatarDaire);
        kapsul.add(lblProfilAd);

        kapsul.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (profilMenuKarti.isVisible()) {
                    profilMenusunuKapat();
                } else {
                    profilMenusunuAc(kapsul);
                }
            }
        });
        return kapsul;
    }

    private void profilMenuKartiniOlustur() {
        profilMenuKarti = new JPanel() {
            {
                setOpaque(false);
                setVisible(false);
                setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
                setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                g2.setColor(new Color(40, 45, 70, 24));
                g2.fill(new RoundRectangle2D.Float(3, 5, w - 6, h - 6, 22, 22));

                g2.setColor(new Color(252, 249, 255, 248));
                g2.fill(new RoundRectangle2D.Float(1, 1, w - 4, h - 4, 22, 22));

                g2.setStroke(new BasicStroke(1.2f));
                g2.setColor(new Color(216, 208, 236));
                g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 5f, h - 5f, 22, 22));
                g2.dispose();
                super.paintComponent(g);
            }
        };
    }

    private void profilMenusuIceriginiDoldur() {
        profilMenuKarti.removeAll();

        profilMenuKarti.add(yuvarlakSecenekButonu("Ad Değiştir", Tema.YAZI, false, () -> {
            profilMenusunuKapat();
            adDegistir();
        }));
        profilMenuKarti.add(Box.createVerticalStrut(6));

        profilMenuKarti.add(yuvarlakSecenekButonu("Şifre Değiştir", Tema.YAZI, false, () -> {
            profilMenusunuKapat();
            sifreDegistir();
        }));
        profilMenuKarti.add(Box.createVerticalStrut(6));

        String telEtiket = telefonNo.isEmpty() ? "Telefon No Kaydet" : "Telefon No (" + telefonNo + ")";
        profilMenuKarti.add(yuvarlakSecenekButonu(telEtiket, Tema.YAZI, false, () -> {
            profilMenusunuKapat();
            telefonKaydet();
        }));
        profilMenuKarti.add(Box.createVerticalStrut(8));

        profilMenuKarti.add(yuvarlakSecenekButonu("Çıkış Yap", Color.WHITE, true, () -> {
            profilMenusunuKapat();
            cikisYap();
        }));

        profilMenuKarti.revalidate();
        profilMenuKarti.repaint();
    }

    private JButton yuvarlakSecenekButonu(final String yazi, final Color yaziRengi,
                                          final boolean vurgu, final Runnable aksiyon) {
        final JButton b = new JButton(yazi) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                int arc = h;

                if (vurgu) {
                    Color c1 = getModel().isRollover() ? Tema.VURGU_MERCAN_KOYU : Tema.VURGU_MERCAN;
                    Color c2 = getModel().isRollover() ? Tema.VURGU_MERCAN : new Color(247, 168, 152);
                    g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
                } else {
                    g2.setColor(getModel().isRollover()
                            ? new Color(255, 228, 220, 240)
                            : new Color(255, 255, 255, 225));
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));

                if (!vurgu) {
                    g2.setStroke(new BasicStroke(1f));
                    g2.setColor(new Color(220, 214, 234));
                    g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, arc, arc));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(yaziRengi);
        b.setHorizontalAlignment(SwingConstants.CENTER);
        b.setMargin(new Insets(8, 16, 8, 16));
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(220, 36));
        b.addActionListener(e -> aksiyon.run());
        return b;
    }

    private void profilMenusunuAc(Component kaynak) {
        this.profilKaynakBilesen = kaynak;
        profilMenusuIceriginiDoldur();
        Dimension tercih = profilMenuKarti.getPreferredSize();
        int genislik = Math.max(205, tercih.width + 16);
        int yukseklik = tercih.height + 8;
        profilMenuKarti.setSize(genislik, yukseklik);
        profilMenusuKonumla();
        profilMenuKarti.setVisible(true);
        katmanliKok.moveToFront(profilMenuKarti);
    }

    private void profilMenusuKonumla() {
        if (profilKaynakBilesen == null || !profilKaynakBilesen.isShowing()) {
            return;
        }
        Point nokta = SwingUtilities.convertPoint(
                profilKaynakBilesen,
                0,
                profilKaynakBilesen.getHeight() + 4,
                katmanliKok
        );
        int w = profilMenuKarti.getWidth();
        int h = profilMenuKarti.getHeight();
        int x = nokta.x + profilKaynakBilesen.getWidth() - w;
        x = Math.max(12, Math.min(x, katmanliKok.getWidth() - w - 12));
        int y = Math.max(12, Math.min(nokta.y, katmanliKok.getHeight() - h - 12));
        profilMenuKarti.setBounds(x, y, w, h);
    }

    private void profilMenusunuKapat() {
        if (profilMenuKarti != null) {
            profilMenuKarti.setVisible(false);
        }
    }

    private void adDegistir() {
        String yeniAd = Tema.girisIste(this, "Ad Değiştir",
                "Yeni kullanıcı/profil adını girin:", gorunenKullaniciAdi);
        if (yeniAd == null) {
            return;
        }
        String temiz = yeniAd.trim();
        if (temiz.isEmpty() || temiz.contains(";")) {
            Tema.mesajGoster(this, "Uyarı", "Geçerli bir ad girin (noktalı virgül kullanılamaz).", true);
            return;
        }
        gorunenKullaniciAdi = temiz;
        lblProfilAd.setText(saticiMi() ? gorunenKullaniciAdi + " (Satıcı)" : gorunenKullaniciAdi);
        geciciMesajGoster("Ad güncellendi: " + gorunenKullaniciAdi);
    }

    private void sifreDegistir() {
        String yeniSifre = Tema.girisIste(this, "Şifre Değiştir",
                "Yeni şifrenizi girin:", "");
        if (yeniSifre == null) {
            return;
        }
        if (yeniSifre.trim().isEmpty() || yeniSifre.contains(";")) {
            Tema.mesajGoster(this, "Uyarı", "Şifre boş veya ';' karakteri içeremez.", true);
            return;
        }
        kullanici.setSifre(yeniSifre.trim());
        sistem.getDosyaYoneticisi().kullaniciGuncelle(kullanici);
        geciciMesajGoster("Şifre güncellendi");
    }

    private void telefonKaydet() {
        String giris = Tema.girisIste(this, "Telefon No Kaydı",
                "Telefon numaranızı girin (örn. 05XX XXX XX XX):", telefonNo);
        if (giris == null) {
            return;
        }
        String temiz = giris.trim();
        if (temiz.isEmpty() || temiz.contains(";")) {
            Tema.mesajGoster(this, "Uyarı", "Geçerli bir telefon numarası girin.", true);
            return;
        }
        telefonNo = temiz;
        geciciMesajGoster("Telefon numarası kaydedildi: " + telefonNo);
    }

    // ust menu cubugu admin girisinde urun ekle ve yonetici paneli butonlarini da gosteriyor
    private JPanel ustMenuBarOlustur() {
        JPanel bar = Tema.buzluKartPaneli(24);
        bar.setLayout(new BorderLayout(14, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel solGrup = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        solGrup.setOpaque(false);

        JPanel markaPanel = new JPanel();
        markaPanel.setOpaque(false);
        markaPanel.setLayout(new BoxLayout(markaPanel, BoxLayout.Y_AXIS));

        JLabel lblMarka = new JLabel("NovaSepet");
        lblMarka.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblMarka.setForeground(new Color(78, 64, 122));

        JLabel lblDers = new JLabel("İnönü Üniversitesi • Veri Yapıları");
        lblDers.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblDers.setForeground(Tema.YAZI_SOLUK);

        markaPanel.add(lblMarka);
        markaPanel.add(lblDers);

        JPanel menuKutusu = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        menuKutusu.setOpaque(true);
        menuKutusu.setBackground(new Color(255, 255, 255, 175));
        menuKutusu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 218, 238), 1, true),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)));

        JButton btnAnaSayfa = Tema.ikincilButon("Ana Sayfa");
        btnAnaSayfa.setIcon(simgeOlustur(SimgeTuru.ANA_SAYFA, Tema.YAZI));
        btnAnaSayfa.setIconTextGap(6);

        JButton btnButce = Tema.ikincilButon("Bütçe");
        btnButce.setIcon(simgeOlustur(SimgeTuru.BUTCE, Tema.YAZI));
        btnButce.setIconTextGap(6);

        btnSepet = Tema.ikincilButon("Sepet (0)");
        btnSepet.setIcon(simgeOlustur(SimgeTuru.SEPET, Tema.YAZI));
        btnSepet.setIconTextGap(6);

        JButton btnGorunum = Tema.ikincilButon("Kart / Tablo");
        btnGorunum.setIcon(simgeOlustur(SimgeTuru.KART_TABLO, Tema.YAZI));
        btnGorunum.setIconTextGap(6);

        btnAnaSayfa.addActionListener(e -> {
            filtreleriSifirla();
            tabloyuDoldur();
        });
        btnButce.addActionListener(e -> butceEkraniniAc());
        btnSepet.addActionListener(e -> sepetiAc());
        btnGorunum.addActionListener(e -> gorunumDegistir());

        menuKutusu.add(btnAnaSayfa);
        menuKutusu.add(btnButce);
        menuKutusu.add(btnSepet);
        menuKutusu.add(btnGorunum);

        if (saticiMi()) {
            JButton btnUrunEkle = yuvarlakChipButon("Ürün Ekle", SimgeTuru.URUN_EKLE, true);
            btnUrunEkle.addActionListener(e -> urunYonetimEkraniniAc());
            menuKutusu.add(btnUrunEkle);

            JButton btnYonetici = yuvarlakChipButon("Yönetici Paneli", SimgeTuru.KART_TABLO, true);
            btnYonetici.addActionListener(e -> yoneticiPaneliniAc());
            menuKutusu.add(btnYonetici);
        }

        solGrup.add(markaPanel);
        solGrup.add(menuKutusu);

        JPanel ortaArama = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        ortaArama.setOpaque(false);

        JPanel aramaCubugu = new JPanel(new BorderLayout(6, 0)) {
            {
                setOpaque(false);
                setPreferredSize(new Dimension(230, 36));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 225));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 18, 18));
                g2.setColor(new Color(216, 210, 232));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 18, 18));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        aramaCubugu.setBorder(BorderFactory.createEmptyBorder(2, 12, 2, 8));

        JLabel lblBuyutec = new JLabel(simgeOlustur(SimgeTuru.ARA, Tema.YAZI_SOLUK));

        txtArama = new JTextField();
        txtArama.setFont(Tema.NORMAL);
        txtArama.setForeground(Tema.YAZI);
        txtArama.setOpaque(false);
        txtArama.setBorder(null);
        txtArama.setToolTipText("Ürün adı veya ID ara...");
        txtArama.addActionListener(e -> tabloyuDoldur());

        JButton btnAraIkon = new JButton("Ara");
        btnAraIkon.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnAraIkon.setForeground(new Color(88, 72, 130));
        btnAraIkon.setContentAreaFilled(false);
        btnAraIkon.setFocusPainted(false);
        btnAraIkon.setBorderPainted(false);
        btnAraIkon.setMargin(new Insets(0, 0, 0, 0));
        btnAraIkon.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAraIkon.addActionListener(e -> tabloyuDoldur());

        aramaCubugu.add(lblBuyutec, BorderLayout.WEST);
        aramaCubugu.add(txtArama, BorderLayout.CENTER);
        aramaCubugu.add(btnAraIkon, BorderLayout.EAST);
        ortaArama.add(aramaCubugu);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        sag.setOpaque(false);
        sag.add(profilKapsuluOlustur());

        bar.add(solGrup, BorderLayout.WEST);
        bar.add(ortaArama, BorderLayout.CENTER);
        bar.add(sag, BorderLayout.EAST);

        JPanel sarici = new JPanel(new BorderLayout());
        sarici.setOpaque(false);
        sarici.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        sarici.add(bar, BorderLayout.CENTER);
        return sarici;
    }

    // cardlayout ile kart ve tablo gorunumu arasinda gecis yaptiriyorum
    private JPanel ortaVitrinPaneliOlustur() {
        JPanel merkez = new JPanel(new BorderLayout(0, 10));
        merkez.setOpaque(false);

        JPanel ustBolum = new JPanel();
        ustBolum.setOpaque(false);
        ustBolum.setLayout(new BoxLayout(ustBolum, BoxLayout.Y_AXIS));

        ustBolum.add(kampanyaBanneriOlustur());
        ustBolum.add(Box.createVerticalStrut(10));
        ustBolum.add(kategoriVeSiralamaPaneliOlustur());

        merkez.add(ustBolum, BorderLayout.NORTH);

        merkezKartDuzeni = new CardLayout();
        merkezKartDegistirici = new JPanel(merkezKartDuzeni);
        merkezKartDegistirici.setOpaque(false);

        urunKartIzgarasi = new JPanel(new GridLayout(0, 4, 14, 14));
        urunKartIzgarasi.setOpaque(false);
        urunKartIzgarasi.setBorder(BorderFactory.createEmptyBorder(4, 2, 24, 2));

        JPanel kartSarici = new JPanel(new BorderLayout());
        kartSarici.setOpaque(false);
        kartSarici.add(urunKartIzgarasi, BorderLayout.NORTH);

        JScrollPane kartKaydirma = new JScrollPane(
                kartSarici,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        kartKaydirma.setOpaque(false);
        kartKaydirma.getViewport().setOpaque(false);
        kartKaydirma.setBorder(null);
        kartKaydirma.getVerticalScrollBar().setUnitIncrement(18);

        merkezKartDegistirici.add(kartKaydirma, "KART");
        merkezKartDegistirici.add(tabloPaneliniOlustur(), "TABLO");
        merkezKartDuzeni.show(merkezKartDegistirici, "KART");

        merkez.add(merkezKartDegistirici, BorderLayout.CENTER);
        return merkez;
    }

    private JPanel kampanyaBanneriOlustur() {
        final Image hariciBanner = hariciResimYukle(
                "urunler" + File.separator + "banner.png",
                "urunler" + File.separator + "banner.jpg"
        );

        JPanel banner = new JPanel(new BorderLayout()) {
            {
                setOpaque(false);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                GradientPaint gp = new GradientPaint(0, 0, new Color(252, 234, 226), w, h, new Color(220, 234, 247));
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 22, 22));

                if (hariciBanner != null) {
                    int imgW = (int) (w * 0.42);
                    orantiIleCiz(g2, hariciBanner, w - imgW, 0, imgW, h, this);
                } else {
                    kampusOgrencileriSahnesiniCiz(g2, (int) (w * 0.56), 0, (int) (w * 0.44), h);
                }

                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.65f));
                g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(244, 143, 128));
                g2.drawArc((int) (w * 0.44), -18, (int) (w * 0.36), h + 36, 115, 145);

                g2.setColor(new Color(185, 165, 224));
                g2.drawArc((int) (w * 0.49), -10, (int) (w * 0.36), h + 20, 125, 135);

                g2.setComposite(AlphaComposite.SrcOver);
                g2.setStroke(new BasicStroke(1.2f));
                g2.setColor(Tema.CAM_KENARLIK);
                g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f, w - 1.2f, h - 1.2f, 22, 22));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        banner.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        JPanel solMetin = new JPanel();
        solMetin.setOpaque(false);
        solMetin.setLayout(new BoxLayout(solMetin, BoxLayout.Y_AXIS));

        JLabel lblEtiket = new JLabel("  KAMPÜS SANA ÖZEL  ");
        lblEtiket.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblEtiket.setForeground(new Color(104, 84, 148));
        lblEtiket.setOpaque(true);
        lblEtiket.setBackground(new Color(228, 218, 246));
        lblEtiket.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JLabel lblAnaBaslik = new JLabel("Yeni Dönem Fırsatları — %30'a Varan İndirim");
        lblAnaBaslik.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblAnaBaslik.setForeground(Tema.YAZI);

        JLabel lblAciklama = new JLabel("Hoş geldin, " + gorunenKullaniciAdi + "! Eğitim, teknoloji ve kampüs ihtiyaçlarında özel fırsatlar.");
        lblAciklama.setFont(Tema.NORMAL);
        lblAciklama.setForeground(Tema.YAZI_SOLUK);

        JPanel butonSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        butonSatiri.setOpaque(false);
        JButton btnKesfet = Tema.buton("Şimdi Keşfet →");
        btnKesfet.addActionListener(e -> {
            filtreleriSifirla();
            tabloyuDoldur();
        });

        JLabel lblKuponRozet = new JLabel("Kupon: INDIRIM10 / YAZ20");
        lblKuponRozet.setFont(Tema.KALIN);
        lblKuponRozet.setForeground(new Color(145, 92, 85));
        lblKuponRozet.setOpaque(true);
        lblKuponRozet.setBackground(new Color(255, 228, 220));
        lblKuponRozet.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));

        butonSatiri.add(btnKesfet);
        butonSatiri.add(lblKuponRozet);

        solMetin.add(lblEtiket);
        solMetin.add(Box.createVerticalStrut(6));
        solMetin.add(lblAnaBaslik);
        solMetin.add(Box.createVerticalStrut(4));
        solMetin.add(lblAciklama);
        solMetin.add(Box.createVerticalStrut(10));
        solMetin.add(butonSatiri);

        banner.add(solMetin, BorderLayout.WEST);
        return banner;
    }

    private void kampusOgrencileriSahnesiniCiz(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(new Color(235, 225, 215, 110));
        g2.fillRect(x, y, w, h);

        int masaY = y + (int) (h * 0.74);
        g2.setColor(new Color(185, 148, 118));
        g2.fillRoundRect(x + 20, masaY, Math.max(60, w - 40), 12, 8, 8);

        int o1X = x + (int) (w * 0.34);
        int o1Y = masaY - 66;
        g2.setColor(new Color(74, 112, 168));
        g2.fillRoundRect(o1X - 18, o1Y + 24, 36, 44, 12, 12);
        g2.setColor(new Color(238, 198, 172));
        g2.fillOval(o1X - 12, o1Y, 24, 24);
        g2.setColor(new Color(62, 46, 38));
        g2.fillArc(o1X - 12, o1Y - 2, 24, 14, 0, 180);

        g2.setColor(new Color(215, 220, 228));
        g2.fillRoundRect(o1X + 10, masaY - 26, 36, 24, 4, 4);
        g2.setColor(new Color(110, 135, 185));
        g2.fillRect(o1X + 13, masaY - 23, 30, 18);

        int o2X = x + (int) (w * 0.66);
        int o2Y = masaY - 64;
        g2.setColor(new Color(218, 178, 152));
        g2.fillRoundRect(o2X - 18, o2Y + 24, 36, 42, 12, 12);
        g2.setColor(new Color(242, 204, 180));
        g2.fillOval(o2X - 12, o2Y + 2, 24, 24);
        g2.setColor(new Color(92, 62, 46));
        g2.fillArc(o2X - 12, o2Y, 24, 18, 0, 180);

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(o2X - 28, masaY - 12, 26, 12, 3, 3);
        g2.setColor(new Color(180, 175, 195));
        g2.drawLine(o2X - 15, masaY - 12, o2X - 15, masaY);
    }

    // siralama butonlari bagli listedeki siralama metotlarini cagiriyor
    private JPanel kategoriVeSiralamaPaneliOlustur() {
        JPanel tekSatir = new JPanel(new BorderLayout(12, 0));
        tekSatir.setOpaque(false);

        kategoriChipPaneli = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 2));
        kategoriChipPaneli.setOpaque(false);

        JPanel siralamaPaneli = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 2));
        siralamaPaneli.setOpaque(false);

        JButton btnUcuz = yuvarlakChipButon("Ucuzdan Pahalıya", SimgeTuru.SIRALA, false);
        JButton btnPahali = yuvarlakChipButon("Pahalıdan Ucuza", SimgeTuru.SIRALA, false);
        JButton btnAd = yuvarlakChipButon("A-Z Sırala", SimgeTuru.SIRALA, false);

        btnUcuz.addActionListener(e -> {
            siralamaModu = 1;
            sistem.getUrunListesi().fiyataGoreSirala(true);
            tabloyuDoldur();
        });
        btnPahali.addActionListener(e -> {
            siralamaModu = 2;
            sistem.getUrunListesi().fiyataGoreSirala(false);
            tabloyuDoldur();
        });
        btnAd.addActionListener(e -> {
            siralamaModu = 3;
            sistem.getUrunListesi().adaGoreSirala(true);
            tabloyuDoldur();
        });

        siralamaPaneli.add(btnUcuz);
        siralamaPaneli.add(btnPahali);
        siralamaPaneli.add(btnAd);

        tekSatir.add(kategoriChipPaneli, BorderLayout.CENTER);
        tekSatir.add(siralamaPaneli, BorderLayout.EAST);

        JPanel fiyatSatiri = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 2));
        fiyatSatiri.setOpaque(false);

        JLabel lblFiyatEtiket = new JLabel("Fiyat Aralığı (TL):");
        lblFiyatEtiket.setFont(Tema.KALIN);
        lblFiyatEtiket.setForeground(Tema.YAZI);

        txtMinFiyat = new JTextField();
        Tema.alanAyarla(txtMinFiyat);
        txtMinFiyat.setPreferredSize(new Dimension(90, 32));
        txtMinFiyat.setToolTipText("En düşük fiyat");

        txtMaxFiyat = new JTextField();
        Tema.alanAyarla(txtMaxFiyat);
        txtMaxFiyat.setPreferredSize(new Dimension(90, 32));
        txtMaxFiyat.setToolTipText("En yüksek fiyat");

        JButton btnFiyatFiltrele = Tema.buton("Fiyat Filtrele");
        btnFiyatFiltrele.addActionListener(e -> fiyatFiltresiUygula());

        JButton btnFiyatTemizle = Tema.ikincilButon("Temizle");
        btnFiyatTemizle.addActionListener(e -> {
            fiyatFiltreAktif = false;
            txtMinFiyat.setText("");
            txtMaxFiyat.setText("");
            tabloyuDoldur();
        });

        fiyatSatiri.add(lblFiyatEtiket);
        fiyatSatiri.add(txtMinFiyat);
        fiyatSatiri.add(new JLabel("-"));
        fiyatSatiri.add(txtMaxFiyat);
        fiyatSatiri.add(btnFiyatFiltrele);
        fiyatSatiri.add(btnFiyatTemizle);

        JPanel kapsayici = new JPanel(new BorderLayout(0, 4));
        kapsayici.setOpaque(false);
        kapsayici.add(tekSatir, BorderLayout.NORTH);
        kapsayici.add(fiyatSatiri, BorderLayout.SOUTH);
        return kapsayici;
    }

    private void fiyatFiltresiUygula() {
        String minMetin = txtMinFiyat.getText().trim().replace(',', '.');
        String maxMetin = txtMaxFiyat.getText().trim().replace(',', '.');
        try {
            double min = minMetin.isEmpty() ? 0.0 : Double.parseDouble(minMetin);
            double max = maxMetin.isEmpty() ? Double.MAX_VALUE : Double.parseDouble(maxMetin);
            if (min < 0 || max < min) {
                Tema.mesajGoster(this, "Uyarı", "Fiyat aralığı geçersiz (min ≤ max olmalı).", true);
                return;
            }
            filtreMin = min;
            filtreMax = max;
            fiyatFiltreAktif = !(minMetin.isEmpty() && maxMetin.isEmpty());
            tabloyuDoldur();
        } catch (NumberFormatException ex) {
            Tema.mesajGoster(this, "Uyarı", "Lütfen geçerli bir fiyat girin.", true);
        }
    }

    private void filtreleriSifirla() {
        txtArama.setText("");
        seciliKategori = TUMU;
        fiyatFiltreAktif = false;
        if (txtMinFiyat != null) {
            txtMinFiyat.setText("");
            txtMaxFiyat.setText("");
        }
    }

    private void kategoriCipleriniYenile() {
        kategoriChipPaneli.removeAll();

        String[] kategoriler = new String[50];
        int katSayisi = 0;
        kategoriler[katSayisi++] = TUMU;

        BagliListe.Dugum gecici = sistem.getUrunListesi().getBas();
        while (gecici != null) {
            if (gecici.veri != null && gecici.veri.getKategori() != null) {
                String kat = gecici.veri.getKategori();
                boolean varMi = false;
                for (int i = 0; i < katSayisi; i++) {
                    if (kategoriler[i].equalsIgnoreCase(kat)) {
                        varMi = true;
                        break;
                    }
                }
                if (!varMi && katSayisi < kategoriler.length) {
                    kategoriler[katSayisi++] = kat;
                }
            }
            gecici = gecici.sonraki;
        }

        for (int i = 0; i < katSayisi; i++) {
            final String kat = kategoriler[i];
            boolean secili = kat.equalsIgnoreCase(seciliKategori);
            JButton chip = yuvarlakChipButon(kat, kategoriSimgesiSec(kat), secili);
            chip.addActionListener(e -> {
                seciliKategori = kat;
                tabloyuDoldur();
            });
            kategoriChipPaneli.add(chip);
        }
        kategoriChipPaneli.revalidate();
        kategoriChipPaneli.repaint();
    }

    private JPanel urunKartiOlustur(final Urun urun) {
        JPanel kart = Tema.buzluKartPaneli(18);
        kart.setLayout(new BorderLayout(0, 8));
        kart.setBorder(BorderFactory.createEmptyBorder(12, 14, 14, 14));

        JPanel ustRozet = new JPanel(new BorderLayout());
        ustRozet.setOpaque(false);

        JLabel lblRozet = new JLabel(urun.getStok() > 15 ? "Yeni" : urun.getKategori());
        lblRozet.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblRozet.setForeground(new Color(145, 88, 72));
        lblRozet.setOpaque(true);
        lblRozet.setBackground(new Color(252, 224, 212));
        lblRozet.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        JLabel lblStok = new JLabel("Stok: " + urun.getStok());
        lblStok.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblStok.setForeground(Tema.YAZI_SOLUK);

        ustRozet.add(lblRozet, BorderLayout.WEST);
        ustRozet.add(lblStok, BorderLayout.EAST);

        JPanel gorselKutusu = new JPanel(new BorderLayout()) {
            private final Image harici = hariciResimYukle(
                    "urunler" + File.separator + urun.getId() + ".png",
                    "urunler" + File.separator + urun.getId() + ".jpg");

            {
                setOpaque(false);
                setPreferredSize(new Dimension(140, 125));
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                int w = getWidth();
                int h = getHeight();
                g2.setColor(new Color(248, 246, 252));
                g2.fill(new RoundRectangle2D.Float(2, 2, w - 4, h - 4, 14, 14));

                if (harici != null) {
                    int pad = 8;
                    orantiIleCiz(g2, harici, pad, pad, w - pad * 2, h - pad * 2, this);
                } else {
                    g2.setColor(new Color(235, 232, 246));
                    g2.fill(new RoundRectangle2D.Float(10, 10, w - 20, h - 20, 12, 12));
                }
                g2.dispose();
            }
        };

        JPanel altBolum = new JPanel();
        altBolum.setOpaque(false);
        altBolum.setLayout(new BoxLayout(altBolum, BoxLayout.Y_AXIS));

        JLabel lblAd = new JLabel(urun.getAd());
        lblAd.setFont(Tema.KALIN);
        lblAd.setForeground(Tema.YAZI);

        JPanel fiyatPuanSatiri = new JPanel(new BorderLayout());
        fiyatPuanSatiri.setOpaque(false);

        JLabel lblFiyat = new JLabel(Tema.para(urun.getFiyat()));
        lblFiyat.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblFiyat.setForeground(Tema.YAZI);

        fiyatPuanSatiri.add(lblFiyat, BorderLayout.WEST);

        final int[] seciliAdet = {1};
        JPanel miktarKutusu = new JPanel(new BorderLayout(0, 0));
        miktarKutusu.setOpaque(true);
        miktarKutusu.setBackground(new Color(255, 255, 255, 220));
        miktarKutusu.setBorder(BorderFactory.createLineBorder(new Color(212, 204, 228), 1, true));
        miktarKutusu.setPreferredSize(new Dimension(88, 34));

        final JLabel lblAdet = new JLabel("1", SwingConstants.CENTER);
        lblAdet.setFont(Tema.KALIN);
        lblAdet.setForeground(Tema.YAZI);

        JButton btnAzalt = new JButton("-");
        btnAzalt.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAzalt.setForeground(Tema.YAZI);
        btnAzalt.setContentAreaFilled(false);
        btnAzalt.setFocusPainted(false);
        btnAzalt.setBorderPainted(false);
        btnAzalt.setMargin(new Insets(0, 0, 0, 0));
        btnAzalt.setPreferredSize(new Dimension(28, 32));
        btnAzalt.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAzalt.addActionListener(e -> {
            if (seciliAdet[0] > 1) {
                seciliAdet[0]--;
                lblAdet.setText(String.valueOf(seciliAdet[0]));
            }
        });

        JButton btnArtir = new JButton("+");
        btnArtir.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnArtir.setForeground(Tema.YAZI);
        btnArtir.setContentAreaFilled(false);
        btnArtir.setFocusPainted(false);
        btnArtir.setBorderPainted(false);
        btnArtir.setMargin(new Insets(0, 0, 0, 0));
        btnArtir.setPreferredSize(new Dimension(28, 32));
        btnArtir.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnArtir.addActionListener(e -> {
            int maxStok = Math.max(1, urun.getStok());
            if (seciliAdet[0] < maxStok) {
                seciliAdet[0]++;
                lblAdet.setText(String.valueOf(seciliAdet[0]));
            }
        });

        miktarKutusu.add(btnAzalt, BorderLayout.WEST);
        miktarKutusu.add(lblAdet, BorderLayout.CENTER);
        miktarKutusu.add(btnArtir, BorderLayout.EAST);

        JPanel aksiyonSatiri = new JPanel(new BorderLayout(6, 0));
        aksiyonSatiri.setOpaque(false);

        JButton btnKartEkle = Tema.buton("Sepete Ekle");
        btnKartEkle.setMargin(new Insets(0, 0, 0, 0));
        btnKartEkle.addActionListener(e -> {
            int adet = seciliAdet[0];
            if (sepet.sepeteEkle(urun, adet)) {
                sepetButonunuYenile();
                geciciMesajGoster(urun.getAd() + " (" + adet + " adet) sepete eklendi");
            } else {
                Tema.mesajGoster(this, "Stok Uyarısı",
                        "Ürün sepete eklenemedi. Stok yetersiz olabilir (Mevcut stok: " + urun.getStok() + ").",
                        true);
            }
        });

        JPanel altKontrol = new JPanel(new BorderLayout(6, 0));
        altKontrol.setOpaque(false);
        altKontrol.add(miktarKutusu, BorderLayout.WEST);
        altKontrol.add(btnKartEkle, BorderLayout.CENTER);

        aksiyonSatiri.add(altKontrol, BorderLayout.CENTER);

        altBolum.add(lblAd);
        altBolum.add(Box.createVerticalStrut(4));
        altBolum.add(fiyatPuanSatiri);
        altBolum.add(Box.createVerticalStrut(10));
        altBolum.add(aksiyonSatiri);

        kart.add(ustRozet, BorderLayout.NORTH);
        kart.add(gorselKutusu, BorderLayout.CENTER);
        kart.add(altBolum, BorderLayout.SOUTH);
        return kart;
    }

    private void orantiIleCiz(Graphics2D g2, Image img, int x, int y, int maxW, int maxH, Component obs) {
        int iw = img.getWidth(obs);
        int ih = img.getHeight(obs);
        if (iw <= 0 || ih <= 0 || maxW <= 0 || maxH <= 0) {
            g2.drawImage(img, x, y, maxW, maxH, obs);
            return;
        }
        double oran = Math.min((double) maxW / iw, (double) maxH / ih);
        int cw = Math.max(1, (int) Math.round(iw * oran));
        int ch = Math.max(1, (int) Math.round(ih * oran));
        int cx = x + (maxW - cw) / 2;
        int cy = y + (maxH - ch) / 2;
        g2.drawImage(img, cx, cy, cw, ch, obs);
    }

    private Image hariciResimYukle(String yol1, String yol2) {
        String[] adaylar = {
                yol1,
                yol2,
                "src" + File.separator + "main" + File.separator + "resources" + File.separator + yol1,
                "src" + File.separator + "main" + File.separator + "resources" + File.separator + yol2
        };
        for (String yol : adaylar) {
            File f = new File(yol);
            if (f.exists() && f.isFile()) {
                return new ImageIcon(f.getAbsolutePath()).getImage();
            }
        }
        return null;
    }

    private JScrollPane tabloPaneliniOlustur() {
        String[] kolonlar = {"ID", "Ürün Adı", "Kategori", "Fiyat", "Stok"};
        tabloModeli = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int satir, int kolon) {
                return false;
            }
        };
        tablo = new JTable(tabloModeli);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tema.tabloAyarla(tablo);
        tablo.getColumnModel().getColumn(0).setMaxWidth(80);
        tablo.getColumnModel().getColumn(4).setMaxWidth(100);

        JScrollPane kaydirma = new JScrollPane(tablo);
        kaydirma.setBorder(BorderFactory.createEmptyBorder(6, 2, 6, 2));
        kaydirma.getViewport().setBackground(Color.WHITE);
        kaydirma.setOpaque(false);
        return kaydirma;
    }

    private void gorunumDegistir() {
        kartGorunumuAktif = !kartGorunumuAktif;
        merkezKartDuzeni.show(merkezKartDegistirici, kartGorunumuAktif ? "KART" : "TABLO");
    }

    private void kategorileriDoldur() {
        seciliKategori = TUMU;
        kategoriCipleriniYenile();
    }

    // kategori ve fiyat filtresi icin yeni bagli liste donduren yardimci metotlar
    private BagliListe kategoriFiltreliListeOlustur(String kategori) {
        BagliListe sonuc = new BagliListe();
        BagliListe.Dugum gecici = sistem.getUrunListesi().getBas();
        while (gecici != null) {
            Urun u = gecici.veri;
            if (u != null && u.getKategori() != null && u.getKategori().equalsIgnoreCase(kategori)) {
                sonuc.ekle(u);
            }
            gecici = gecici.sonraki;
        }
        return sonuc;
    }

    private BagliListe fiyatFiltreliListeOlustur(double min, double max) {
        BagliListe sonuc = new BagliListe();
        BagliListe.Dugum gecici = sistem.getUrunListesi().getBas();
        while (gecici != null) {
            Urun u = gecici.veri;
            if (u != null && u.getFiyat() >= min && u.getFiyat() <= max) {
                sonuc.ekle(u);
            }
            gecici = gecici.sonraki;
        }
        return sonuc;
    }

    // arama kutusuna sayi yazilirsa id ile arama yapilir yazi yazilirsa isim icinde aranir
    private void tabloyuDoldur() {
        tabloModeli.setRowCount(0);
        urunKartIzgarasi.removeAll();

        String aranan = txtArama.getText().trim();
        boolean kategoriSecili = seciliKategori != null && !seciliKategori.equals(TUMU);

        BagliListe kaynakListe;
        if (fiyatFiltreAktif) {
            kaynakListe = fiyatFiltreliListeOlustur(filtreMin, filtreMax);
        } else if (kategoriSecili) {
            kaynakListe = kategoriFiltreliListeOlustur(seciliKategori);
        } else {
            kaynakListe = sistem.getUrunListesi();
        }
        if (kaynakListe != sistem.getUrunListesi()) {
            siralamayiUygula(kaynakListe);
        }

        if (!aranan.isEmpty() && aranan.matches("\\d{1,9}")) {
            Urun bulunan = sistem.urunAra(Integer.parseInt(aranan));
            if (bulunan != null && filtreyeUyuyor(bulunan, kategoriSecili)) {
                satirVeKartEkle(bulunan);
            }
        } else {
            BagliListe.Dugum gecici = kaynakListe.getBas();
            while (gecici != null) {
                Urun u = gecici.veri;
                if (u != null && filtreyeUyuyor(u, kategoriSecili)
                        && (aranan.isEmpty() || u.getAd().toLowerCase().contains(aranan.toLowerCase()))) {
                    satirVeKartEkle(u);
                }
                gecici = gecici.sonraki;
            }
        }

        kategoriCipleriniYenile();
        urunKartIzgarasi.revalidate();
        urunKartIzgarasi.repaint();
    }

    private boolean filtreyeUyuyor(Urun u, boolean kategoriSecili) {
        if (kategoriSecili && !u.getKategori().equalsIgnoreCase(seciliKategori)) {
            return false;
        }
        if (fiyatFiltreAktif && (u.getFiyat() < filtreMin || u.getFiyat() > filtreMax)) {
            return false;
        }
        return true;
    }

    private void satirVeKartEkle(Urun u) {
        tabloModeli.addRow(new Object[]{
                u.getId(), u.getAd(), u.getKategori(), Tema.para(u.getFiyat()), u.getStok()
        });
        urunKartIzgarasi.add(urunKartiOlustur(u));
    }

    private void siralamayiUygula(BagliListe liste) {
        if (siralamaModu == 1) {
            liste.fiyataGoreSirala(true);
        } else if (siralamaModu == 2) {
            liste.fiyataGoreSirala(false);
        } else if (siralamaModu == 3) {
            liste.adaGoreSirala(true);
        }
    }

    private void urunYonetimEkraniniAc() {
        profilMenusunuKapat();
        new UrunYonetimEkrani(this, sistem).setVisible(true);
        tabloyuDoldur();
    }

    private void yoneticiPaneliniAc() {
        profilMenusunuKapat();
        AdminPaneli panel = new AdminPaneli(
                kullanici,
                sistem.getUrunListesi(),
                sistem.getSiparisKuyrugu(),
                sistem.getDosyaYoneticisi(),
                null
        );
        panel.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                tabloyuDoldur();
            }
        });
        panel.setVisible(true);
    }

    private void butceEkraniniAc() {
        profilMenusunuKapat();
        new ButceEkrani(this, sistem, kullanici).setVisible(true);
        butceEtiketiniYenile();
    }

    private void sepetiAc() {
        profilMenusunuKapat();
        new SepetPaneli(this, sistem, siparisYoneticisi, kullanici, sepet).setVisible(true);
        tabloyuDoldur();
        butceEtiketiniYenile();
        sepetButonunuYenile();
    }

    private void butceEtiketiniYenile() {
    }

    private void sepetButonunuYenile() {
        btnSepet.setText("Sepet (" + sepet.elemanSayisi() + ")");
    }

    // cikis yaparken sepette urun varsa onay alip sepeti temizliyorum
    private void cikisYap() {
        profilMenusunuKapat();
        if (!sepet.bosMu()) {
            boolean onay = Tema.onaySor(this, "Çıkış",
                    "Sepetinizde ürün var, çıkış yaparsanız sepet temizlenecek. Devam edilsin mi?");
            if (!onay) {
                return;
            }
        }
        sepet.sepetiTemizle();
        dispose();
        new GirisEkrani(sistem, siparisYoneticisi).setVisible(true);
    }

    // uygulama kapanirken verileri dosyaya kaydediyorum
    private void uygulamayiKapat() {
        if (disTiklamaDinleyici != null) {
            java.awt.Toolkit.getDefaultToolkit().removeAWTEventListener(disTiklamaDinleyici);
        }
        sistem.sistemiKaydetVeKapat();
        System.exit(0);
    }
}