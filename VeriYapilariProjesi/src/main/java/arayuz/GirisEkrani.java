package arayuz; // Arayuz paketi

import javax.swing.*; // Swing pencere, buton, metin/şifre alanı ve yerleşim bileşenleri
import javax.swing.border.EmptyBorder; // Bileşenlere iç boşluk vermek için
import java.awt.*; // Renk, yazı tipi, degrade boyama ve düzen yöneticileri
import java.awt.event.ActionEvent; // Buton tıklama ve Enter tuşu olayları
import java.awt.event.FocusAdapter; // Odak kazanma/kaybetme olaylarını yakalamak için
import java.awt.event.FocusEvent; // Odak olayı nesnesi

/**
 * NovaSepet - Koyu Cam Temalı Giriş ve Kayıt Ekranı (GirisEkrani)
 * Kullanıcının giriş/kayıt işlemlerini alır ve rol (MUSTERI / ADMIN) ile AnaEkran'ı açar.
 */
public class GirisEkrani extends JFrame {

    // Koyu cam teması renk sabitleri
    private static final Color ARKA_UST = new Color(13, 19, 33);
    private static final Color ARKA_ALT = new Color(18, 24, 43);
    private static final Color CAM_KART = new Color(24, 33, 56, 200);
    private static final Color CAM_KENAR = new Color(255, 255, 255, 28);
    private static final Color CAM_ODAK = new Color(129, 140, 248, 150);
    private static final Color KUTU_ARKA = new Color(30, 41, 69, 175);

    private static final Color METIN_BEYAZ = new Color(243, 244, 246);
    private static final Color METIN_GRI = new Color(156, 163, 175);
    private static final Color IPUCU_GRI = new Color(107, 114, 128);

    private static final Color NEON_MOR = new Color(139, 92, 246);
    private static final Color NEON_MAVI = new Color(59, 130, 246);
    private static final Color NEON_CYAN = new Color(6, 182, 212);
    private static final Color HATA_RENK = new Color(244, 63, 94);
    private static final Color BASARI_RENK = new Color(52, 211, 153);

    private boolean kayitModu = false;
    private String seciliRol = "MUSTERI";

    // Giriş ve kayıt sekmelerinin metinlerini ayrı tutar
    private String girisKullanici = "";
    private String girisSifre = "";
    private String kayitKullanici = "";
    private String kayitSifre = "";

    private JButton sekmeGirisBtn;
    private JButton sekmeKayitBtn;
    private JButton rolMusteriBtn;
    private JButton rolAdminBtn;
    private JPanel rolPaneli;

    private JTextField kullaniciAdiAlani;
    private JPasswordField sifreAlani;
    private JLabel kullaniciUyari;
    private JLabel sifreUyari;
    private JLabel durumMesaji;
    private JButton anaButon;

    public GirisEkrani() {
        setTitle("NovaSepet — Giriş");
        setSize(1120, 740);
        setMinimumSize(new Dimension(780, 640));
        setLocationRelativeTo(null); // Pencereyi ekran ortasına hizalar
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ekraniKur();
        modDegistir(false);
        rolDegistir("MUSTERI");
    }

    private void ekraniKur() {
        // Koyu degrade zemin ve yumuşak ışık halkaları
        JPanel anaZemin = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(0, 0, ARKA_UST, getWidth(), getHeight(), ARKA_ALT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                float[] dist = {0.0f, 1.0f};
                Color[] morRenk = {new Color(139, 92, 246, 34), new Color(139, 92, 246, 0)};
                g2.setPaint(new RadialGradientPaint(140, 140, 360, dist, morRenk));
                g2.fillOval(-160, -160, 600, 600);

                Color[] cyanRenk = {new Color(6, 182, 212, 28), new Color(6, 182, 212, 0)};
                g2.setPaint(new RadialGradientPaint(getWidth() - 140, getHeight() - 140, 360, dist, cyanRenk));
                g2.fillOval(getWidth() - 440, getHeight() - 440, 600, 600);

                g2.dispose();
            }
        };

        // Ortadaki cam kart
        JPanel kart = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CAM_KART);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(CAM_KENAR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        kart.setOpaque(false);
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));
        kart.setPreferredSize(new Dimension(460, 610));
        kart.setBorder(new EmptyBorder(34, 42, 34, 42));

        JLabel logoIkon = new JLabel("🛍", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(139, 92, 246, 55), getWidth(), getHeight(), new Color(6, 182, 212, 55));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(new Color(139, 92, 246, 140));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoIkon.setOpaque(false);
        logoIkon.setFont(new Font("Dialog", Font.PLAIN, 30));
        logoIkon.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoIkon.setPreferredSize(new Dimension(64, 64));
        logoIkon.setMaximumSize(new Dimension(64, 64));

        JLabel markaAdi = new JLabel("NovaSepet");
        markaAdi.setFont(new Font("Dialog", Font.BOLD, 30));
        markaAdi.setForeground(METIN_BEYAZ);
        markaAdi.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel altYazi = new JLabel("Katalog, veri yapıları ve sepet akışı");
        altYazi.setFont(new Font("Dialog", Font.PLAIN, 13));
        altYazi.setForeground(METIN_GRI);
        altYazi.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel sekmePaneli = new JPanel(new GridLayout(1, 2, 6, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 23, 42, 185));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.setColor(CAM_KENAR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        sekmePaneli.setOpaque(false);
        sekmePaneli.setBorder(new EmptyBorder(4, 4, 4, 4));
        sekmePaneli.setAlignmentX(Component.CENTER_ALIGNMENT);
        sekmePaneli.setMaximumSize(new Dimension(360, 46));

        sekmeGirisBtn = camButonOlustur("Giriş Yap", 18, 13);
        sekmeKayitBtn = camButonOlustur("Kayıt Ol", 18, 13);
        sekmeGirisBtn.addActionListener(e -> modDegistir(false));
        sekmeKayitBtn.addActionListener(e -> modDegistir(true));
        sekmePaneli.add(sekmeGirisBtn);
        sekmePaneli.add(sekmeKayitBtn);

        kullaniciAdiAlani = camMetinAlaniOlustur("Kullanıcı adı");
        kullaniciUyari = uyariEtiketiOlustur();

        sifreAlani = camSifreAlaniOlustur("Şifre");
        sifreAlani.addActionListener(this::formuGonder);
        sifreUyari = uyariEtiketiOlustur();

        rolPaneli = new JPanel();
        rolPaneli.setLayout(new BoxLayout(rolPaneli, BoxLayout.Y_AXIS));
        rolPaneli.setOpaque(false);
        rolPaneli.setAlignmentX(Component.CENTER_ALIGNMENT);
        rolPaneli.setMaximumSize(new Dimension(360, 68));

        JLabel rolBaslik = new JLabel("Hesap Türü Seç");
        rolBaslik.setFont(new Font("Dialog", Font.BOLD, 12));
        rolBaslik.setForeground(METIN_GRI);
        rolBaslik.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel rolButonPaneli = new JPanel(new GridLayout(1, 2, 10, 0));
        rolButonPaneli.setOpaque(false);
        rolButonPaneli.setAlignmentX(Component.CENTER_ALIGNMENT);
        rolButonPaneli.setMaximumSize(new Dimension(360, 40));

        rolMusteriBtn = camButonOlustur("Müşteri", 18, 13);
        rolAdminBtn = camButonOlustur("Yönetici (ADMIN)", 18, 13);
        rolMusteriBtn.addActionListener(e -> rolDegistir("MUSTERI"));
        rolAdminBtn.addActionListener(e -> rolDegistir("ADMIN"));
        rolButonPaneli.add(rolMusteriBtn);
        rolButonPaneli.add(rolAdminBtn);

        rolPaneli.add(rolBaslik);
        rolPaneli.add(Box.createVerticalStrut(6));
        rolPaneli.add(rolButonPaneli);

        durumMesaji = new JLabel(" ");
        durumMesaji.setFont(new Font("Dialog", Font.PLAIN, 12));
        durumMesaji.setAlignmentX(Component.CENTER_ALIGNMENT);

        anaButon = degradeButonOlustur("Giriş Yap", 20, 15, NEON_MAVI, NEON_MOR);
        anaButon.setMaximumSize(new Dimension(360, 46));
        anaButon.setPreferredSize(new Dimension(360, 46));
        anaButon.addActionListener(this::formuGonder);

        kart.add(logoIkon);
        kart.add(Box.createVerticalStrut(10));
        kart.add(markaAdi);
        kart.add(Box.createVerticalStrut(4));
        kart.add(altYazi);
        kart.add(Box.createVerticalStrut(22));
        kart.add(sekmePaneli);
        kart.add(Box.createVerticalStrut(18));
        kart.add(kullaniciAdiAlani);
        kart.add(Box.createVerticalStrut(3));
        kart.add(kullaniciUyari);
        kart.add(Box.createVerticalStrut(8));
        kart.add(sifreAlani);
        kart.add(Box.createVerticalStrut(3));
        kart.add(sifreUyari);
        kart.add(Box.createVerticalStrut(10));
        kart.add(rolPaneli);
        kart.add(Box.createVerticalStrut(8));
        kart.add(durumMesaji);
        kart.add(Box.createVerticalStrut(8));
        kart.add(anaButon);

        anaZemin.add(kart);
        setContentPane(anaZemin);
    }

    private void modDegistir(boolean kayit) {
        if (!kayitModu) {
            girisKullanici = kullaniciAdiAlani.getText();
            girisSifre = new String(sifreAlani.getPassword());
        } else {
            kayitKullanici = kullaniciAdiAlani.getText();
            kayitSifre = new String(sifreAlani.getPassword());
        }

        this.kayitModu = kayit;
        uyarilariTemizle();

        if (!kayitModu) {
            kullaniciAdiAlani.setText(girisKullanici);
            sifreAlani.setText(girisSifre);

            sekmeGirisBtn.setBackground(new Color(139, 92, 246, 55));
            sekmeGirisBtn.setForeground(METIN_BEYAZ);
            sekmeGirisBtn.putClientProperty("odakKenar", NEON_MAVI);

            sekmeKayitBtn.setBackground(new Color(0, 0, 0, 0));
            sekmeKayitBtn.setForeground(METIN_GRI);
            sekmeKayitBtn.putClientProperty("odakKenar", null);

            rolPaneli.setVisible(false);
            anaButon.setText("Giriş Yap");
        } else {
            kullaniciAdiAlani.setText(kayitKullanici);
            sifreAlani.setText(kayitSifre);

            sekmeKayitBtn.setBackground(new Color(139, 92, 246, 55));
            sekmeKayitBtn.setForeground(METIN_BEYAZ);
            sekmeKayitBtn.putClientProperty("odakKenar", NEON_MOR);

            sekmeGirisBtn.setBackground(new Color(0, 0, 0, 0));
            sekmeGirisBtn.setForeground(METIN_GRI);
            sekmeGirisBtn.putClientProperty("odakKenar", null);

            rolPaneli.setVisible(true);
            anaButon.setText("Hesap Oluştur");
        }

        revalidate();
        repaint();
    }

    private void rolDegistir(String yeniRol) {
        this.seciliRol = yeniRol;
        if ("MUSTERI".equals(seciliRol)) {
            rolMusteriBtn.setBackground(new Color(59, 130, 246, 65));
            rolMusteriBtn.setForeground(NEON_CYAN);
            rolMusteriBtn.putClientProperty("odakKenar", NEON_MAVI);

            rolAdminBtn.setBackground(new Color(30, 41, 69, 120));
            rolAdminBtn.setForeground(METIN_GRI);
            rolAdminBtn.putClientProperty("odakKenar", null);
        } else {
            rolAdminBtn.setBackground(new Color(139, 92, 246, 65));
            rolAdminBtn.setForeground(new Color(196, 181, 253));
            rolAdminBtn.putClientProperty("odakKenar", NEON_MOR);

            rolMusteriBtn.setBackground(new Color(30, 41, 69, 120));
            rolMusteriBtn.setForeground(METIN_GRI);
            rolMusteriBtn.putClientProperty("odakKenar", null);
        }
        repaint();
    }

    private void formuGonder(ActionEvent e) {
        uyarilariTemizle();

        String kullaniciAdi = kullaniciAdiAlani.getText().trim();
        String sifre = new String(sifreAlani.getPassword());

        boolean hatali = false;
        if (kullaniciAdi.isEmpty()) {
            kullaniciUyari.setText("Kullanıcı adını girmeniz gerekiyor.");
            kullaniciAdiAlani.putClientProperty("kenar", HATA_RENK);
            hatali = true;
        }
        if (sifre.isEmpty()) {
            sifreUyari.setText("Şifre boş bırakılamaz.");
            sifreAlani.putClientProperty("kenar", HATA_RENK);
            hatali = true;
        }
        if (hatali) {
            repaint();
            return;
        }

        if (!kayitModu) {
            boolean adminGiris = kullaniciAdi.equalsIgnoreCase("admin") && sifre.equals("1234");
            boolean musteriGiris = sifre.length() >= 4;

            if (adminGiris || musteriGiris) {
                String hedefRol = adminGiris ? "ADMIN" : "MUSTERI";
                durumMesaji.setForeground(BASARI_RENK);
                durumMesaji.setText("Giriş başarılı, hoş geldin " + kullaniciAdi);
                anaEkranaGit(kullaniciAdi, hedefRol);
            } else {
                sifreUyari.setText("Şifre en az 4 karakter olmalıdır.");
                sifreAlani.putClientProperty("kenar", HATA_RENK);
                repaint();
            }
        } else {
            anaEkranaGit(kullaniciAdi, seciliRol);
        }
    }

    private void anaEkranaGit(String kullaniciAdi, String rol) {
        AnaEkran anaEkran = new AnaEkran(kullaniciAdi, rol);
        anaEkran.setVisible(true);
        dispose();
    }

    private void uyarilariTemizle() {
        kullaniciUyari.setText(" ");
        sifreUyari.setText(" ");
        durumMesaji.setText(" ");
        kullaniciAdiAlani.putClientProperty("kenar", CAM_KENAR);
        sifreAlani.putClientProperty("kenar", CAM_KENAR);
    }

    private JButton camButonOlustur(String metin, int yay, int yaziBoyutu) {
        JButton btn = new JButton(metin) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), yay, yay);
                Color k = (Color) getClientProperty("odakKenar");
                g2.setColor(k != null ? k : CAM_KENAR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, yay, yay);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Dialog", Font.BOLD, yaziBoyutu));
        btn.setForeground(METIN_GRI);
        btn.setBackground(new Color(0, 0, 0, 0));
        return btn;
    }

    private JButton degradeButonOlustur(String metin, int yay, int yaziBoyutu, Color basRenk, Color sonRenk) {
        JButton btn = new JButton(metin) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, basRenk, getWidth(), getHeight(), sonRenk);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), yay, yay);
                g2.setColor(new Color(255, 255, 255, 55));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, yay, yay);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Dialog", Font.BOLD, yaziBoyutu));
        btn.setForeground(Color.WHITE);
        return btn;
    }

    private JTextField camMetinAlaniOlustur(String ipucu) {
        JTextField alan = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(KUTU_ARKA);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                Color k = (Color) getClientProperty("kenar");
                g2.setColor(k != null ? k : CAM_KENAR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
                super.paintComponent(g);
                ipucuYazisiCiz(g, this, ipucu, getText().isEmpty());
            }
        };
        alan.setOpaque(false);
        alan.setFont(new Font("Dialog", Font.PLAIN, 14));
        alan.setForeground(METIN_BEYAZ);
        alan.setCaretColor(METIN_BEYAZ);
        alan.setAlignmentX(Component.CENTER_ALIGNMENT);
        alan.setMaximumSize(new Dimension(360, 44));
        alan.setPreferredSize(new Dimension(360, 44));
        alan.setBorder(new EmptyBorder(8, 14, 8, 14));
        alan.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                alan.putClientProperty("kenar", CAM_ODAK);
                alan.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                alan.putClientProperty("kenar", CAM_KENAR);
                alan.repaint();
            }
        });
        return alan;
    }

    private JPasswordField camSifreAlaniOlustur(String ipucu) {
        JPasswordField alan = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(KUTU_ARKA);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                Color k = (Color) getClientProperty("kenar");
                g2.setColor(k != null ? k : CAM_KENAR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
                super.paintComponent(g);
                ipucuYazisiCiz(g, this, ipucu, getPassword().length == 0);
            }
        };
        alan.setOpaque(false);
        alan.setFont(new Font("Dialog", Font.PLAIN, 14));
        alan.setForeground(METIN_BEYAZ);
        alan.setCaretColor(METIN_BEYAZ);
        alan.setAlignmentX(Component.CENTER_ALIGNMENT);
        alan.setMaximumSize(new Dimension(360, 44));
        alan.setPreferredSize(new Dimension(360, 44));
        alan.setBorder(new EmptyBorder(8, 14, 8, 14));
        alan.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                alan.putClientProperty("kenar", CAM_ODAK);
                alan.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                alan.putClientProperty("kenar", CAM_KENAR);
                alan.repaint();
            }
        });
        return alan;
    }

    private static void ipucuYazisiCiz(Graphics g, JTextField alan, String ipucu, boolean bos) {
        if (!bos) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(alan.getFont());
        g2.setColor(IPUCU_GRI);
        FontMetrics fm = g2.getFontMetrics();
        int y = ((alan.getHeight() - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(ipucu, 14, y);
        g2.dispose();
    }

    private JLabel uyariEtiketiOlustur() {
        JLabel lbl = new JLabel(" ");
        lbl.setFont(new Font("Dialog", Font.PLAIN, 12));
        lbl.setForeground(HATA_RENK);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        return lbl;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GirisEkrani().setVisible(true));
    }
}