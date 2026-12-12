package arayuz; // Giriş ve kayıt ekranı arayüz katmanında (arayuz paketi) yer alır

import javax.swing.*; // Pencere, buton, metin/şifre alanı ve yerleşim bileşenleri
import javax.swing.border.EmptyBorder; // Bileşenlere iç boşluk vererek sıkışmayı önlemek için
import java.awt.*; // Renk, yazı tipi, Graphics2D degrade/kavis çizimleri ve düzen yöneticileri
import java.awt.event.ActionEvent; // Buton tıklama ve Enter tuşu olaylarını yakalamak için
import java.awt.event.FocusAdapter; // Alan odaklandığında veya odaktan çıktığında kenar rengini güncellemek için
import java.awt.event.FocusEvent; // Odak değişikliği olay nesnesi

/**
 * NovaSepet - Giriş ve Kayıt Ekranı (GirisEkrani)
 * Koyu kömür zemin ve elektrik lime (#9EF01A) cam kart temasıyla çalışır.
 * Kullanıcının giriş/kayıt bilgisini ve rolünü (MUSTERI / ADMIN) alıp AnaEkran'ı açar.
 */
public class GirisEkrani extends JFrame {

    // Koyu kömür zemin ve elektrik lime cam teması renk sabitleri;
    // tüm renkleri tek yerde tanımlayarak hem görünümü hem bakım kolaylığını koruyorum
    private static final Color ARKA_UST = new Color(11, 13, 15);
    private static final Color ARKA_ALT = new Color(16, 19, 22);
    private static final Color CAM_KART = new Color(24, 28, 32, 215);
    private static final Color CAM_KENAR = new Color(255, 255, 255, 26);
    private static final Color CAM_ODAK = new Color(158, 240, 26, 170);
    private static final Color KUTU_ARKA = new Color(14, 17, 20, 225);

    private static final Color METIN_BEYAZ = new Color(243, 244, 246);
    private static final Color METIN_GRI = new Color(156, 163, 175);
    private static final Color IPUCU_GRI = new Color(107, 114, 128);

    private static final Color LIME_PARLAK = new Color(158, 240, 26); // #9EF01A - birincil vurgu ve aktif durum rengi
    private static final Color LIME_KOYU = new Color(112, 180, 12);
    private static final Color LIME_DOLGU = new Color(158, 240, 26, 36);
    private static final Color HATA_RENK = new Color(244, 63, 94);
    private static final Color BASARI_RENK = new Color(52, 211, 153);

    private boolean kayitModu = false; // false: Giriş Yap sekmesi, true: Kayıt Ol sekmesi
    private String seciliRol = "MUSTERI"; // Kayıt modunda seçilen varsayılan hesap rolü

    // Giriş ve kayıt sekmeleri arasında geçiş yaparken yazılan metinleri kaybetmemek için ayrı tutuyorum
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
        modDegistir(false); // Başlangıçta Giriş Yap sekmesini aktif hale getirir
        rolDegistir("MUSTERI"); // Rol seçicinin ilk durumunu Müşteri olarak ayarlar
    }

    private void ekraniKur() {
        // Koyu degrade arka planı ve hafif geometrik ızgara dokusunu özel çizimle oluşturuyorum
        JPanel anaZemin = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(0, 0, ARKA_UST, getWidth(), getHeight(), ARKA_ALT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(255, 255, 255, 9));
                int adim = 36;
                for (int x = 0; x < getWidth(); x += adim) {
                    g2.drawLine(x, 0, x, getHeight());
                }
                for (int y = 0; y < getHeight(); y += adim) {
                    g2.drawLine(0, y, getWidth(), y);
                }

                g2.dispose();
            }
        };

        // Ortadaki yarı saydam cam kart; GridBagLayout içinde olduğu için pencere boyutlansa da ortada kalır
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
                g2.setColor(LIME_DOLGU);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(new Color(158, 240, 26, 130));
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
        markaAdi.setForeground(LIME_PARLAK);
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
                g2.setColor(KUTU_ARKA);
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
        sifreAlani.addActionListener(this::formuGonder); // Şifre kutusunda Enter basınca formu gönderir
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

        anaButon = degradeButonOlustur("Giriş Yap", 20, 15, LIME_KOYU, LIME_PARLAK);
        anaButon.setForeground(KUTU_ARKA);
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

    // Sekme değişiminde önce mevcut form değerlerini saklıyor, sonra hedef modun değerlerini geri yüklüyorum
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

            sekmeGirisBtn.setBackground(LIME_DOLGU);
            sekmeGirisBtn.setForeground(LIME_PARLAK);
            sekmeGirisBtn.putClientProperty("odakKenar", LIME_PARLAK);

            sekmeKayitBtn.setBackground(new Color(0, 0, 0, 0));
            sekmeKayitBtn.setForeground(METIN_GRI);
            sekmeKayitBtn.putClientProperty("odakKenar", null);

            rolPaneli.setVisible(false);
            anaButon.setText("Giriş Yap");
        } else {
            kullaniciAdiAlani.setText(kayitKullanici);
            sifreAlani.setText(kayitSifre);

            sekmeKayitBtn.setBackground(LIME_DOLGU);
            sekmeKayitBtn.setForeground(LIME_PARLAK);
            sekmeKayitBtn.putClientProperty("odakKenar", LIME_PARLAK);

            sekmeGirisBtn.setBackground(new Color(0, 0, 0, 0));
            sekmeGirisBtn.setForeground(METIN_GRI);
            sekmeGirisBtn.putClientProperty("odakKenar", null);

            rolPaneli.setVisible(true);
            anaButon.setText("Hesap Oluştur");
        }

        revalidate();
        repaint();
    }

    // Kayıt modunda seçilen rolü (MUSTERI / ADMIN) günceller ve aktif butonu lime ile vurgular
    private void rolDegistir(String yeniRol) {
        this.seciliRol = yeniRol;
        if ("MUSTERI".equals(seciliRol)) {
            rolMusteriBtn.setBackground(LIME_DOLGU);
            rolMusteriBtn.setForeground(LIME_PARLAK);
            rolMusteriBtn.putClientProperty("odakKenar", LIME_PARLAK);

            rolAdminBtn.setBackground(KUTU_ARKA);
            rolAdminBtn.setForeground(METIN_GRI);
            rolAdminBtn.putClientProperty("odakKenar", null);
        } else {
            rolAdminBtn.setBackground(LIME_DOLGU);
            rolAdminBtn.setForeground(LIME_PARLAK);
            rolAdminBtn.putClientProperty("odakKenar", LIME_PARLAK);

            rolMusteriBtn.setBackground(KUTU_ARKA);
            rolMusteriBtn.setForeground(METIN_GRI);
            rolMusteriBtn.putClientProperty("odakKenar", null);
        }
        repaint();
    }

    // Boş alan kontrolü yapar; geçerli giriş/kayıt bilgisinde rol ile birlikte AnaEkran'ı açar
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

    // Mevcut giriş penceresini dispose ile kapatıp seçilen kullanıcı ve rolle AnaEkran'ı başlatır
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
                g2.setColor(new Color(255, 255, 255, 45));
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
        btn.setForeground(KUTU_ARKA);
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
        alan.setCaretColor(LIME_PARLAK);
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
        alan.setCaretColor(LIME_PARLAK);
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

    // Metin alanı boşken kendi placeholder metnini çizer; odak veya yazı varken kaybolur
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