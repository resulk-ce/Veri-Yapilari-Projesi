package arayuz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * NovaSepet - Giriş / Kayıt Ekranı
 */
public class GirisEkrani extends JFrame {

    private static final Color ZEMIN_RENK = new Color(243, 246, 252);
    private static final Color KART_RENK = Color.WHITE;
    private static final Color KUTU_RENK = new Color(241, 245, 249);
    private static final Color KENAR_RENK = new Color(203, 213, 225);
    private static final Color METIN_KOYU = new Color(15, 23, 42);
    private static final Color METIN_GRI = new Color(100, 116, 139);
    private static final Color IPUCU_GRI = new Color(148, 163, 184);
    private static final Color MAVI_VURGU = new Color(79, 70, 229);
    private static final Color TURKUAZ_VURGU = new Color(13, 148, 136);
    private static final Color HATA_RENK = new Color(225, 29, 72);
    private static final Color BASARI_RENK = new Color(5, 150, 105);

    private boolean kayitModu = false;
    private String seciliRol = "MUSTERI";

    // Giriş ve Kayıt yazıları birbirine karışmasın diye ayrı tutulur
    private String girisKullanici = "";
    private String girisSifre = "";
    private String kayitKullanici = "";
    private String kayitSifre = "";

    private JButton sekmeGirisBtn;
    private JButton sekmeKayitBtn;
    private JButton rolMusteriBtn;
    private JButton rolSaticiBtn;
    private JPanel rolPaneli;

    private JTextField kullaniciAdiAlani;
    private JPasswordField sifreAlani;
    private JLabel kullaniciUyari;
    private JLabel sifreUyari;
    private JLabel durumMesaji;
    private JButton anaButon;

    public GirisEkrani() {
        setTitle("NovaSepet");
        setSize(1120, 740);
        setMinimumSize(new Dimension(760, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ekraniKur();
        modDegistir(false);
        rolDegistir("MUSTERI");
    }

    private void ekraniKur() {
        JPanel anaZemin = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(ZEMIN_RENK);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(79, 70, 229, 18));
                g2.fillOval(-120, -100, 380, 380);

                g2.setColor(new Color(13, 148, 136, 18));
                g2.fillOval(getWidth() - 260, -90, 400, 400);

                g2.dispose();
            }
        };

        JPanel kart = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                yumusakKutuCiz(g, getWidth(), getHeight(), 28, KART_RENK, new Color(226, 232, 240));
                super.paintComponent(g);
            }
        };
        kart.setOpaque(false);
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));
        kart.setPreferredSize(new Dimension(450, 600));
        kart.setBorder(new EmptyBorder(34, 42, 34, 42));

        JLabel logoIkon = new JLabel("🛍", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                yumusakKutuCiz(g, getWidth(), getHeight(), 20, new Color(238, 242, 255), new Color(199, 210, 254));
                super.paintComponent(g);
            }
        };
        logoIkon.setOpaque(false);
        logoIkon.setFont(new Font("Dialog", Font.PLAIN, 28));
        logoIkon.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoIkon.setPreferredSize(new Dimension(58, 58));
        logoIkon.setMaximumSize(new Dimension(58, 58));

        JLabel markaAdi = new JLabel("NovaSepet");
        markaAdi.setFont(new Font("Dialog", Font.BOLD, 28));
        markaAdi.setForeground(METIN_KOYU);
        markaAdi.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel altYazi = new JLabel("Yeni nesil alışveriş ve sipariş akışı");
        altYazi.setFont(new Font("Dialog", Font.PLAIN, 13));
        altYazi.setForeground(METIN_GRI);
        altYazi.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel sekmePaneli = new JPanel(new GridLayout(1, 2, 8, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                yumusakKutuCiz(g, getWidth(), getHeight(), 24, KUTU_RENK, null);
                super.paintComponent(g);
            }
        };
        sekmePaneli.setOpaque(false);
        sekmePaneli.setBorder(new EmptyBorder(4, 4, 4, 4));
        sekmePaneli.setAlignmentX(Component.CENTER_ALIGNMENT);
        sekmePaneli.setMaximumSize(new Dimension(350, 44));

        sekmeGirisBtn = yumusakButonOlustur("Giriş Yap", 18, 13);
        sekmeKayitBtn = yumusakButonOlustur("Kayıt Ol", 18, 13);
        sekmeGirisBtn.addActionListener(e -> modDegistir(false));
        sekmeKayitBtn.addActionListener(e -> modDegistir(true));

        sekmePaneli.add(sekmeGirisBtn);
        sekmePaneli.add(sekmeKayitBtn);

        kullaniciAdiAlani = yumusakMetinAlaniOlustur("Kullanıcı adı");
        kullaniciUyari = uyariEtiketiOlustur();

        sifreAlani = yumusakSifreAlaniOlustur("Şifre");
        sifreAlani.addActionListener(this::formuGonder);
        sifreUyari = uyariEtiketiOlustur();

        rolPaneli = new JPanel();
        rolPaneli.setLayout(new BoxLayout(rolPaneli, BoxLayout.Y_AXIS));
        rolPaneli.setOpaque(false);
        rolPaneli.setAlignmentX(Component.CENTER_ALIGNMENT);
        rolPaneli.setMaximumSize(new Dimension(350, 68));

        JLabel rolBaslik = new JLabel("Hesap türü seç");
        rolBaslik.setFont(new Font("Dialog", Font.PLAIN, 12));
        rolBaslik.setForeground(METIN_GRI);
        rolBaslik.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel rolButonPaneli = new JPanel(new GridLayout(1, 2, 10, 0));
        rolButonPaneli.setOpaque(false);
        rolButonPaneli.setAlignmentX(Component.CENTER_ALIGNMENT);
        rolButonPaneli.setMaximumSize(new Dimension(350, 40));

        rolMusteriBtn = yumusakButonOlustur("Müşteri", 20, 13);
        rolSaticiBtn = yumusakButonOlustur("Satıcı", 20, 13);
        rolMusteriBtn.addActionListener(e -> rolDegistir("MUSTERI"));
        rolSaticiBtn.addActionListener(e -> rolDegistir("SATICI"));

        rolButonPaneli.add(rolMusteriBtn);
        rolButonPaneli.add(rolSaticiBtn);

        rolPaneli.add(rolBaslik);
        rolPaneli.add(Box.createVerticalStrut(6));
        rolPaneli.add(rolButonPaneli);

        durumMesaji = new JLabel(" ");
        durumMesaji.setFont(new Font("Dialog", Font.PLAIN, 12));
        durumMesaji.setAlignmentX(Component.CENTER_ALIGNMENT);

        anaButon = yumusakButonOlustur("Giriş Yap", 22, 15);
        anaButon.setForeground(Color.WHITE);
        anaButon.setBackground(MAVI_VURGU);
        anaButon.setMaximumSize(new Dimension(350, 46));
        anaButon.setPreferredSize(new Dimension(350, 46));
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
        kart.add(Box.createVerticalStrut(10));
        kart.add(anaButon);

        anaZemin.add(kart);
        setContentPane(anaZemin);
    }

    private static void yumusakKutuCiz(Graphics g, int w, int h, int yay, Color dolgu, Color kenar) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(dolgu);
        g2.fillRoundRect(0, 0, w, h, yay, yay);
        if (kenar != null) {
            g2.setColor(kenar);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, yay, yay);
        }
        g2.dispose();
    }

    private static void ipucuYazisiCiz(Graphics g, JTextField alan, String ipucu, boolean bos) {
        if (!bos) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(alan.getFont());
        g2.setColor(IPUCU_GRI);
        FontMetrics fm = g2.getFontMetrics();
        int y = ((alan.getHeight() - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(ipucu, 14, y);
        g2.dispose();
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

            sekmeGirisBtn.setBackground(Color.WHITE);
            sekmeGirisBtn.setForeground(MAVI_VURGU);
            sekmeGirisBtn.putClientProperty("kenar", MAVI_VURGU);

            sekmeKayitBtn.setBackground(KUTU_RENK);
            sekmeKayitBtn.setForeground(METIN_GRI);
            sekmeKayitBtn.putClientProperty("kenar", null);

            rolPaneli.setVisible(false);
            anaButon.setText("Giriş Yap");
            anaButon.setBackground(MAVI_VURGU);
        } else {
            kullaniciAdiAlani.setText(kayitKullanici);
            sifreAlani.setText(kayitSifre);

            sekmeKayitBtn.setBackground(Color.WHITE);
            sekmeKayitBtn.setForeground(TURKUAZ_VURGU);
            sekmeKayitBtn.putClientProperty("kenar", TURKUAZ_VURGU);

            sekmeGirisBtn.setBackground(KUTU_RENK);
            sekmeGirisBtn.setForeground(METIN_GRI);
            sekmeGirisBtn.putClientProperty("kenar", null);

            rolPaneli.setVisible(true);
            anaButon.setText("Hesap Oluştur");
            anaButon.setBackground(TURKUAZ_VURGU);
        }

        revalidate();
        repaint();
    }

    private void rolDegistir(String yeniRol) {
        this.seciliRol = yeniRol;
        if ("MUSTERI".equals(seciliRol)) {
            rolMusteriBtn.setBackground(new Color(238, 242, 255));
            rolMusteriBtn.setForeground(MAVI_VURGU);
            rolMusteriBtn.putClientProperty("kenar", MAVI_VURGU);

            rolSaticiBtn.setBackground(KUTU_RENK);
            rolSaticiBtn.setForeground(METIN_GRI);
            rolSaticiBtn.putClientProperty("kenar", KENAR_RENK);
        } else {
            rolSaticiBtn.setBackground(new Color(240, 253, 250));
            rolSaticiBtn.setForeground(TURKUAZ_VURGU);
            rolSaticiBtn.putClientProperty("kenar", TURKUAZ_VURGU);

            rolMusteriBtn.setBackground(KUTU_RENK);
            rolMusteriBtn.setForeground(METIN_GRI);
            rolMusteriBtn.putClientProperty("kenar", KENAR_RENK);
        }
        repaint();
    }

    private void formuGonder(ActionEvent e) {
        uyarilariTemizle();

        String kullaniciAdi = kullaniciAdiAlani.getText().trim();
        String sifre = new String(sifreAlani.getPassword());

        boolean hatali = false;
        if (kullaniciAdi.isEmpty()) {
            kullaniciUyari.setText("Kullanıcı adını girmen gerekiyor.");
            kullaniciAdiAlani.putClientProperty("kenar", HATA_RENK);
            hatali = true;
        }
        if (sifre.isEmpty()) {
            sifreUyari.setText("Şifreni boş bırakma.");
            sifreAlani.putClientProperty("kenar", HATA_RENK);
            hatali = true;
        }
        if (hatali) {
            repaint();
            return;
        }

        if (!kayitModu) {
            if (kullaniciAdi.equalsIgnoreCase("admin") && sifre.equals("1234")) {
                girisKullanici = "";
                girisSifre = "";
                durumMesaji.setForeground(BASARI_RENK);
                durumMesaji.setText("Giriş başarılı, hoş geldin " + kullaniciAdi);
                anaEkranaGit(kullaniciAdi, "MUSTERI");
            } else {
                kullaniciAdiAlani.setText("");
                sifreAlani.setText("");
                girisKullanici = "";
                girisSifre = "";
                sifreUyari.setText("Kullanıcı adı veya şifre hatalı.");
                kullaniciAdiAlani.putClientProperty("kenar", HATA_RENK);
                sifreAlani.putClientProperty("kenar", HATA_RENK);
                repaint();
            }
        } else {
            String olusanRol = seciliRol;
            kullaniciAdiAlani.setText("");
            sifreAlani.setText("");
            kayitKullanici = "";
            kayitSifre = "";
            anaEkranaGit(kullaniciAdi, olusanRol);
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
        kullaniciAdiAlani.putClientProperty("kenar", KENAR_RENK);
        sifreAlani.putClientProperty("kenar", KENAR_RENK);
    }

    private JButton yumusakButonOlustur(String metin, int yay, int yaziBoyutu) {
        JButton btn = new JButton(metin) {
            @Override
            protected void paintComponent(Graphics g) {
                Color kenar = (Color) getClientProperty("kenar");
                yumusakKutuCiz(g, getWidth(), getHeight(), yay, getBackground(), kenar);
                super.paintComponent(g);
            }
        };
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Dialog", Font.BOLD, yaziBoyutu));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    private JTextField yumusakMetinAlaniOlustur(String ipucu) {
        JTextField alan = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Color kenar = (Color) getClientProperty("kenar");
                yumusakKutuCiz(g, getWidth(), getHeight(), 18, KUTU_RENK, kenar != null ? kenar : KENAR_RENK);
                super.paintComponent(g);
                ipucuYazisiCiz(g, this, ipucu, getText().isEmpty());
            }
        };
        alan.setOpaque(false);
        alan.setFont(new Font("Dialog", Font.PLAIN, 14));
        alan.setForeground(METIN_KOYU);
        alan.setAlignmentX(Component.CENTER_ALIGNMENT);
        alan.setMaximumSize(new Dimension(350, 44));
        alan.setPreferredSize(new Dimension(350, 44));
        alan.setBorder(new EmptyBorder(8, 14, 8, 14));
        return alan;
    }

    private JPasswordField yumusakSifreAlaniOlustur(String ipucu) {
        JPasswordField alan = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                Color kenar = (Color) getClientProperty("kenar");
                yumusakKutuCiz(g, getWidth(), getHeight(), 18, KUTU_RENK, kenar != null ? kenar : KENAR_RENK);
                super.paintComponent(g);
                ipucuYazisiCiz(g, this, ipucu, getPassword().length == 0);
            }
        };
        alan.setOpaque(false);
        alan.setFont(new Font("Dialog", Font.PLAIN, 14));
        alan.setForeground(METIN_KOYU);
        alan.setAlignmentX(Component.CENTER_ALIGNMENT);
        alan.setMaximumSize(new Dimension(350, 44));
        alan.setPreferredSize(new Dimension(350, 44));
        alan.setBorder(new EmptyBorder(8, 14, 8, 14));
        return alan;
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