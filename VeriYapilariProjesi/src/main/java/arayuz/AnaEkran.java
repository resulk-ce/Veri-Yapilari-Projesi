package arayuz; // Arayüz (Swing) bileşenlerinin bulunduğu paket

import com.mycompany.veriyapilariprojesi.SistemYoneticisi; // Merkezi yönetici ve veri yapıları servis sınıfı
import varliklar.Urun; // Ürün varlık sınıfı
import veriyapilari.BagliListe; // Hazır koleksiyon yerine kullanılan özel bağlı liste yapısı

import javax.swing.*; // Swing pencere, panel, buton ve kaydırma bileşenleri
import javax.swing.border.EmptyBorder; // İç boşluk ayarları için
import java.awt.*; // Renk, yazı tipi, özel çizim ve yerleşim yöneticileri

/**
 * NovaSepet - Ana Ekran (AnaEkran)
 * Koyu kömür zemin ve elektrik lime (#9EF01A) cam arayüz:
 * - Üst araç çubuğunda İsme Göre Sırala (A-Z) butonu, arama ve kullanıcı/çıkış alanı
 * - Sol menüde Katalog, Sepetim ve Kartım / Bütçe butonları + dairesel Bütçe göstergesi
 * - Orta panelde Katalog, Sepetim — Detaylı Görünüm veya ButceEkrani (kart ile bakiye yükleme)
 * - Sağ panelde bütçe özeti, sıralama, kupon, bütçe aşımı sorgulama, Undo ve Siparişi Tamamla
 */
public class AnaEkran extends JFrame {

    private static final Color ARKA_UST = new Color(11, 13, 15);
    private static final Color ARKA_ALT = new Color(16, 19, 22);
    private static final Color CAM_KART = new Color(24, 28, 32, 215);
    private static final Color CAM_KENAR = new Color(255, 255, 255, 26);
    private static final Color KUTU_KOYU = new Color(14, 17, 20, 225);

    private static final Color METIN_BEYAZ = new Color(243, 244, 246);
    private static final Color METIN_GRI = new Color(156, 163, 175);
    private static final Color LIME_PARLAK = new Color(158, 240, 26); // #9EF01A
    private static final Color LIME_KOYU = new Color(112, 180, 12);
    private static final Color LIME_DOLGU = new Color(158, 240, 26, 36);
    private static final Color HATA_KIRMIZI = new Color(244, 63, 94);
    private static final Color BASARI_YESIL = new Color(52, 211, 153);

    private static final Font YAZI = new Font("Dialog", Font.PLAIN, 13);
    private static final Font KALIN = new Font("Dialog", Font.BOLD, 13);

    private final SistemYoneticisi sistemYoneticisi = new SistemYoneticisi();
    private final String kullaniciAdi;
    private final String rol;
    private final double baslangicButce = 5000.0;
    private double butce = baslangicButce; // VY-028 kullanıcı bütçesi

    // Hazır koleksiyon kullanmadan ürün ID ve seçili miktarları paralel dizilerde tutuyorum
    private int[] urunIdleri = new int[0];
    private int[] seciliMiktarlar = new int[0];

    private String seciliKategori = "Tümü";
    private int aktifSiralama = 0; // 0: varsayılan, 1: ucuzdan pahalıya, -1: pahalıdan ucuza, 2: isme göre (A-Z)

    private JButton btnKatalog;
    private JButton btnSepetOdak;
    private JButton btnButceKart;
    private JLabel lblButceDeger;
    private JPanel daireselButcePaneli;

    private JTextField txtArama;
    private JPanel kategoriChipPaneli;
    private JPanel kartIzgaraPaneli;
    private JLabel lblDurum;

    private CardLayout ortaKartDuzeni;
    private JPanel ortaKartKapsayici;
    private SepetPaneli ortaSepetPaneli;
    private SepetPaneli sagSepetPaneli;
    private ButceEkrani butceEkrani;

    public AnaEkran() {
        this("Fatih", "MUSTERI");
    }

    public AnaEkran(String kullaniciAdi, String rol) {
        this.kullaniciAdi = (kullaniciAdi == null || kullaniciAdi.isBlank()) ? "Fatih" : kullaniciAdi;
        this.rol = (rol == null || rol.isBlank()) ? "MUSTERI" : rol;

        setTitle("NovaSepet — Katalog & Sepet");
        setSize(1360, 820);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        sistemYoneticisi.sistemiBaslat();
        varsayilanUrunleriYukleEgerBosSa();

        ekraniKur();
        katalogKartlariniYenile();
        ortaModDegistir("KATALOG");
    }

    public SistemYoneticisi getSistemYoneticisi() {
        return sistemYoneticisi;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public double getButce() {
        return butce;
    }

    // Bütçe güncellendiğinde sol dairesel göstergeyi, ButceEkrani'ni ve iki sepet panelini senkronize eder
    public void butceGuncelle(double yeniButce) {
        this.butce = Math.max(0.0, yeniButce);
        if (lblButceDeger != null) {
            lblButceDeger.setText(String.format("%.2f TL", this.butce));
        }
        if (daireselButcePaneli != null) {
            daireselButcePaneli.repaint();
        }
        if (butceEkrani != null) {
            butceEkrani.gorunumuGuncelle();
        }
        if (ortaSepetPaneli != null) {
            ortaSepetPaneli.gorunumuYenile();
        }
        if (sagSepetPaneli != null) {
            sagSepetPaneli.gorunumuYenile();
        }
    }

    public void sepetSayisiniGuncelle(int toplamAdet) {
        if (btnSepetOdak != null) {
            btnSepetOdak.setText(toplamAdet > 0 ? "Sepetim (" + toplamAdet + ")" : "Sepetim");
        }
    }

    private void varsayilanUrunleriYukleEgerBosSa() {
        Urun[] mevcutlar = katalogUrunleriniGetir();
        if (mevcutlar.length > 0) {
            return;
        }

        sistemYoneticisi.urunEkle(new Urun(101, "Kablosuz Kulaklık", "Elektronik", 1250.0, 14));
        sistemYoneticisi.urunEkle(new Urun(102, "Oversize Hoodie", "Moda", 890.0, 25));
        sistemYoneticisi.urunEkle(new Urun(103, "Mekanik Klavye", "Elektronik", 1750.0, 8));
        sistemYoneticisi.urunEkle(new Urun(104, "Termos Matara", "Yaşam", 540.0, 30));
        sistemYoneticisi.urunEkle(new Urun(105, "Spor Sırt Çantası", "Aksesuar", 980.0, 12));
        sistemYoneticisi.urunEkle(new Urun(106, "Kahve Makinesi", "Mutfak", 2150.0, 5));
        sistemYoneticisi.urunEkle(new Urun(107, "Akıllı Saat", "Elektronik", 1920.0, 10));
        sistemYoneticisi.urunEkle(new Urun(108, "Minimal Masa Lambası", "Yaşam", 670.0, 18));
        sistemYoneticisi.urunEkle(new Urun(109, "Kablosuz Oyun Kolu", "Elektronik", 1480.0, 9));
        sistemYoneticisi.urunEkle(new Urun(110, "Taşınabilir Hoparlör", "Elektronik", 1120.0, 16));
        sistemYoneticisi.urunEkle(new Urun(111, "Polar Güneş Gözlüğü", "Aksesuar", 620.0, 22));
        sistemYoneticisi.urunEkle(new Urun(112, "Çelik Su Isıtıcı", "Mutfak", 840.0, 11));
        sistemYoneticisi.urunEkle(new Urun(113, "Power Bank", "Elektronik", 990.0, 36));
    }

    private Urun[] katalogUrunleriniGetir() {
        BagliListe liste = sistemYoneticisi.getUrunListesi();
        if (liste == null) {
            return new Urun[0];
        }

        Urun[] gecici = new Urun[256];
        int adet = 0;
        for (int id = 100; id < 1000 && adet < gecici.length; id++) {
            Urun u = sistemYoneticisi.urunAra(id);
            if (u != null) {
                gecici[adet++] = u;
            }
        }

        Urun[] sonuc = new Urun[adet];
        System.arraycopy(gecici, 0, sonuc, 0, adet);
        return sonuc;
    }

    private void miktarDizileriniSenkronizeEt(Urun[] urunler) {
        int[] yeniIdler = new int[urunler.length];
        int[] yeniMiktarlar = new int[urunler.length];

        for (int i = 0; i < urunler.length; i++) {
            int id = urunler[i].getId();
            int onceki = seciliMiktarDegeriniBul(id);
            int maxStok = Math.max(1, urunler[i].getStok());
            yeniIdler[i] = id;
            yeniMiktarlar[i] = Math.min(Math.max(1, onceki), maxStok);
        }

        this.urunIdleri = yeniIdler;
        this.seciliMiktarlar = yeniMiktarlar;
    }

    private int seciliMiktarDegeriniBul(int urunId) {
        for (int i = 0; i < urunIdleri.length && i < seciliMiktarlar.length; i++) {
            if (urunIdleri[i] == urunId) {
                return seciliMiktarlar[i];
            }
        }
        return 1;
    }

    private void seciliMiktarDegeriniKaydet(int urunId, int yeniMiktar) {
        for (int i = 0; i < urunIdleri.length && i < seciliMiktarlar.length; i++) {
            if (urunIdleri[i] == urunId) {
                seciliMiktarlar[i] = yeniMiktar;
                return;
            }
        }
    }

    private void ekraniKur() {
        JPanel zemin = new JPanel(new BorderLayout(14, 14)) {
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
        zemin.setBorder(new EmptyBorder(14, 18, 14, 18));
        zemin.add(ustBarOlustur(), BorderLayout.NORTH);

        JPanel ucSutun = new JPanel(new BorderLayout(14, 0));
        ucSutun.setOpaque(false);
        ucSutun.add(solMenuOlustur(), BorderLayout.WEST);

        ortaSepetPaneli = new SepetPaneli(this, SepetPaneli.Tip.ORTA_DETAY);
        sagSepetPaneli = new SepetPaneli(this, SepetPaneli.Tip.SAG_OZET);
        ortaSepetPaneli.setEsPanel(sagSepetPaneli);
        sagSepetPaneli.setEsPanel(ortaSepetPaneli);
        sagSepetPaneli.setPreferredSize(new Dimension(345, 0));

        butceEkrani = new ButceEkrani(this);

        ortaKartDuzeni = new CardLayout();
        ortaKartKapsayici = new JPanel(ortaKartDuzeni);
        ortaKartKapsayici.setOpaque(false);
        ortaKartKapsayici.add(ortaKatalogPaneliOlustur(), "KATALOG");
        ortaKartKapsayici.add(ortaSepetPaneli, "SEPET_EKRANI");
        ortaKartKapsayici.add(butceEkrani, "BUTCE_EKRANI");

        ucSutun.add(ortaKartKapsayici, BorderLayout.CENTER);
        ucSutun.add(sagSepetPaneli, BorderLayout.EAST);

        zemin.add(ucSutun, BorderLayout.CENTER);
        setContentPane(zemin);
    }

    // Katalog, Sepetim ve Kartım / Bütçe ekranları arasında geçiş yapıp aktif menü butonunu vurgular
    void ortaModDegistir(String mod) {
        ortaKartDuzeni.show(ortaKartKapsayici, mod);
        boolean katalogAktif = "KATALOG".equals(mod);
        boolean sepetAktif = "SEPET_EKRANI".equals(mod);
        boolean butceAktif = "BUTCE_EKRANI".equals(mod);

        btnKatalog.setBackground(katalogAktif ? LIME_DOLGU : KUTU_KOYU);
        btnKatalog.setForeground(katalogAktif ? LIME_PARLAK : METIN_GRI);
        btnKatalog.putClientProperty("aktifKenar", katalogAktif ? LIME_PARLAK : CAM_KENAR);

        btnSepetOdak.setBackground(sepetAktif ? LIME_DOLGU : KUTU_KOYU);
        btnSepetOdak.setForeground(sepetAktif ? LIME_PARLAK : METIN_GRI);
        btnSepetOdak.putClientProperty("aktifKenar", sepetAktif ? LIME_PARLAK : CAM_KENAR);

        btnButceKart.setBackground(butceAktif ? LIME_DOLGU : KUTU_KOYU);
        btnButceKart.setForeground(butceAktif ? LIME_PARLAK : METIN_GRI);
        btnButceKart.putClientProperty("aktifKenar", butceAktif ? LIME_PARLAK : CAM_KENAR);

        if (butceEkrani != null) {
            butceEkrani.gorunumuGuncelle();
        }
        if (ortaSepetPaneli != null) {
            ortaSepetPaneli.gorunumuYenile();
        }
        if (sagSepetPaneli != null) {
            sagSepetPaneli.gorunumuYenile();
        }
        repaint();
    }

    private JPanel ustBarOlustur() {
        JPanel bar = camKart(new BorderLayout(14, 0), 20, new EmptyBorder(10, 18, 10, 18));

        JPanel sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        sol.setOpaque(false);

        JLabel logo = new JLabel("🛍");
        logo.setFont(new Font("Dialog", Font.PLAIN, 22));

        JLabel marka = new JLabel("NovaSepet");
        marka.setFont(new Font("Dialog", Font.BOLD, 20));
        marka.setForeground(LIME_PARLAK);

        JLabel dalRozeti = new JLabel("fatih dalı");
        dalRozeti.setFont(new Font("Dialog", Font.BOLD, 11));
        dalRozeti.setForeground(KUTU_KOYU);
        dalRozeti.setOpaque(true);
        dalRozeti.setBackground(LIME_PARLAK);
        dalRozeti.setBorder(new EmptyBorder(3, 9, 3, 9));

        sol.add(logo);
        sol.add(marka);
        sol.add(dalRozeti);

        txtArama = new JTextField(18) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(KUTU_KOYU);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(CAM_KENAR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        txtArama.setOpaque(false);
        txtArama.setFont(YAZI);
        txtArama.setForeground(METIN_BEYAZ);
        txtArama.setCaretColor(LIME_PARLAK);
        txtArama.setPreferredSize(new Dimension(220, 34));
        txtArama.setBorder(new EmptyBorder(4, 12, 4, 12));
        txtArama.addActionListener(e -> {
            ortaModDegistir("KATALOG");
            katalogKartlariniYenile();
        });

        // Üst araç çubuğunda İsme Göre Sırala (A-Z) kontrolü
        JButton btnIsmeGoreSirala = camButon("İsme Göre Sırala (A-Z)", 12, new Font("Dialog", Font.BOLD, 11), KUTU_KOYU, LIME_PARLAK, CAM_KENAR);
        btnIsmeGoreSirala.setPreferredSize(new Dimension(156, 34));
        btnIsmeGoreSirala.addActionListener(e -> {
            aktifSiralama = 2;
            ortaModDegistir("KATALOG");
            katalogKartlariniYenile();
        });

        JPanel orta = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        orta.setOpaque(false);
        orta.add(txtArama);
        orta.add(btnIsmeGoreSirala);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        sag.setOpaque(false);

        JLabel kul = new JLabel(kullaniciAdi + "  (" + rol + ")");
        kul.setFont(KALIN);
        kul.setForeground(KUTU_KOYU);
        kul.setOpaque(true);
        kul.setBackground(LIME_PARLAK);
        kul.setBorder(new EmptyBorder(6, 12, 6, 12));

        JButton btnCikis = camButon("Girişe Dön", 14, KALIN, KUTU_KOYU, METIN_BEYAZ, CAM_KENAR);
        btnCikis.setPreferredSize(new Dimension(112, 34));
        btnCikis.addActionListener(e -> giriseDonOnayiAc());

        sag.add(kul);
        sag.add(btnCikis);

        bar.add(sol, BorderLayout.WEST);
        bar.add(orta, BorderLayout.CENTER);
        bar.add(sag, BorderLayout.EAST);
        return bar;
    }

    private JPanel solMenuOlustur() {
        JPanel menu = camKart(null, 24, new EmptyBorder(18, 14, 18, 14));
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setPreferredSize(new Dimension(228, 0));

        Font menuFont = new Font("Dialog", Font.BOLD, 15);
        btnKatalog = camButon("Katalog", 16, menuFont, LIME_DOLGU, LIME_PARLAK, LIME_PARLAK);
        btnKatalog.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnKatalog.setPreferredSize(new Dimension(198, 48));
        btnKatalog.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btnKatalog.addActionListener(e -> ortaModDegistir("KATALOG"));

        btnSepetOdak = camButon("Sepetim", 16, menuFont, KUTU_KOYU, METIN_GRI, CAM_KENAR);
        btnSepetOdak.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSepetOdak.setPreferredSize(new Dimension(198, 48));
        btnSepetOdak.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btnSepetOdak.addActionListener(e -> ortaModDegistir("SEPET_EKRANI"));

        // Bütçe ve sanal kart ekranına geçiş için sol menüdeki tek buton yeterli
        btnButceKart = camButon("Kartım / Bütçe", 16, menuFont, KUTU_KOYU, METIN_GRI, CAM_KENAR);
        btnButceKart.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnButceKart.setPreferredSize(new Dimension(198, 48));
        btnButceKart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btnButceKart.addActionListener(e -> ortaModDegistir("BUTCE_EKRANI"));

        daireselButcePaneli = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int d = 88;
                int x = (getWidth() - d) / 2;
                int y = 6;

                g2.setStroke(new BasicStroke(7.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(40, 48, 36, 180));
                g2.drawOval(x, y, d, d);

                double oran = Math.max(0.0, Math.min(1.0, butce / baslangicButce));
                int aci = (int) Math.round(oran * 360.0);
                g2.setColor(LIME_PARLAK);
                g2.drawArc(x, y, d, d, 90, -aci);

                g2.dispose();
            }
        };
        daireselButcePaneli.setOpaque(false);
        daireselButcePaneli.setLayout(new BoxLayout(daireselButcePaneli, BoxLayout.Y_AXIS));
        daireselButcePaneli.setAlignmentX(Component.LEFT_ALIGNMENT);
        daireselButcePaneli.setMaximumSize(new Dimension(Integer.MAX_VALUE, 128));
        daireselButcePaneli.setBorder(new EmptyBorder(26, 6, 6, 6));

        JLabel lblButceBaslik = new JLabel("Bütçe:", SwingConstants.CENTER);
        lblButceBaslik.setFont(new Font("Dialog", Font.PLAIN, 12));
        lblButceBaslik.setForeground(METIN_GRI);
        lblButceBaslik.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblButceDeger = new JLabel(String.format("%.2f TL", butce), SwingConstants.CENTER);
        lblButceDeger.setFont(new Font("Dialog", Font.BOLD, 15));
        lblButceDeger.setForeground(METIN_BEYAZ);
        lblButceDeger.setAlignmentX(Component.CENTER_ALIGNMENT);

        daireselButcePaneli.add(lblButceBaslik);
        daireselButcePaneli.add(Box.createVerticalStrut(2));
        daireselButcePaneli.add(lblButceDeger);

        menu.add(btnKatalog);
        menu.add(Box.createVerticalStrut(10));
        menu.add(btnSepetOdak);
        menu.add(Box.createVerticalStrut(10));
        menu.add(btnButceKart);
        menu.add(Box.createVerticalGlue());
        menu.add(daireselButcePaneli);
        return menu;
    }

    private JPanel ortaKatalogPaneliOlustur() {
        JPanel panel = camKart(new BorderLayout(0, 12), 24, new EmptyBorder(18, 18, 16, 18));

        JPanel ustBolum = new JPanel();
        ustBolum.setLayout(new BoxLayout(ustBolum, BoxLayout.Y_AXIS));
        ustBolum.setOpaque(false);

        JPanel baslikSatiri = new JPanel(new BorderLayout(10, 0));
        baslikSatiri.setOpaque(false);

        JLabel baslik = new JLabel("Ürün Kataloğu");
        baslik.setFont(new Font("Dialog", Font.BOLD, 22));
        baslik.setForeground(METIN_BEYAZ);

        JPanel siralamaPaneli = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        siralamaPaneli.setOpaque(false);

        JButton btnUcuz = camButon("Ucuzdan Pahalıya", 12, new Font("Dialog", Font.BOLD, 11), KUTU_KOYU, METIN_BEYAZ, CAM_KENAR);
        btnUcuz.setPreferredSize(new Dimension(126, 30));
        btnUcuz.addActionListener(e -> {
            aktifSiralama = 1;
            katalogKartlariniYenile();
        });

        JButton btnPahali = camButon("Pahalıdan Ucuza", 12, new Font("Dialog", Font.BOLD, 11), KUTU_KOYU, METIN_BEYAZ, CAM_KENAR);
        btnPahali.setPreferredSize(new Dimension(126, 30));
        btnPahali.addActionListener(e -> {
            aktifSiralama = -1;
            katalogKartlariniYenile();
        });

        JButton btnAd = camButon("Ada Göre", 12, new Font("Dialog", Font.BOLD, 11), KUTU_KOYU, METIN_BEYAZ, CAM_KENAR);
        btnAd.setPreferredSize(new Dimension(88, 30));
        btnAd.addActionListener(e -> {
            aktifSiralama = 2;
            katalogKartlariniYenile();
        });

        siralamaPaneli.add(btnUcuz);
        siralamaPaneli.add(btnPahali);
        siralamaPaneli.add(btnAd);

        baslikSatiri.add(baslik, BorderLayout.WEST);
        baslikSatiri.add(siralamaPaneli, BorderLayout.EAST);

        kategoriChipPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kategoriChipPaneli.setOpaque(false);
        kategoriChipPaneli.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] kategoriler = {"Tümü", "Elektronik", "Moda", "Yaşam", "Aksesuar", "Mutfak"};
        for (String kat : kategoriler) {
            JButton chip = camButon(kat, 15, new Font("Dialog", Font.BOLD, 12), KUTU_KOYU, METIN_BEYAZ, CAM_KENAR);
            chip.setPreferredSize(new Dimension(96, 30));
            chip.addActionListener(e -> {
                seciliKategori = kat;
                katalogKartlariniYenile();
            });
            kategoriChipPaneli.add(chip);
        }

        baslikSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        ustBolum.add(baslikSatiri);
        ustBolum.add(Box.createVerticalStrut(10));
        ustBolum.add(kategoriChipPaneli);

        kartIzgaraPaneli = new JPanel(new GridLayout(0, 3, 14, 14));
        kartIzgaraPaneli.setOpaque(false);

        JScrollPane kaydirma = new JScrollPane(kartIzgaraPaneli);
        kaydirma.setOpaque(false);
        kaydirma.getViewport().setOpaque(false);
        kaydirma.setBorder(null);
        kaydirma.getVerticalScrollBar().setUnitIncrement(18);

        lblDurum = new JLabel("13 ürün listeleniyor. Aşağı kaydırarak tüm ürünleri görebilirsin.");
        lblDurum.setFont(KALIN);
        lblDurum.setForeground(METIN_GRI);

        panel.add(ustBolum, BorderLayout.NORTH);
        panel.add(kaydirma, BorderLayout.CENTER);
        panel.add(lblDurum, BorderLayout.SOUTH);
        return panel;
    }

    private void katalogKartlariniYenile() {
        String metin = (txtArama == null || txtArama.getText() == null) ? "" : txtArama.getText().trim().toLowerCase();

        if (kategoriChipPaneli != null) {
            for (Component comp : kategoriChipPaneli.getComponents()) {
                if (comp instanceof JButton) {
                    JButton b = (JButton) comp;
                    boolean aktif = b.getText().equalsIgnoreCase(seciliKategori);
                    b.setBackground(aktif ? LIME_DOLGU : KUTU_KOYU);
                    b.setForeground(aktif ? LIME_PARLAK : METIN_GRI);
                }
            }
        }

        Urun[] kaynak = katalogUrunleriniGetir();
        miktarDizileriniSenkronizeEt(kaynak);

        Urun[] sirali = new Urun[kaynak.length];
        System.arraycopy(kaynak, 0, sirali, 0, kaynak.length);

        if (aktifSiralama != 0) {
            for (int i = 0; i < sirali.length - 1; i++) {
                for (int j = 0; j < sirali.length - 1 - i; j++) {
                    boolean degis = false;
                    if (aktifSiralama == 1) {
                        degis = sirali[j].getFiyat() > sirali[j + 1].getFiyat();
                    } else if (aktifSiralama == -1) {
                        degis = sirali[j].getFiyat() < sirali[j + 1].getFiyat();
                    } else if (aktifSiralama == 2) {
                        degis = sirali[j].getAd().compareToIgnoreCase(sirali[j + 1].getAd()) > 0;
                    }
                    if (degis) {
                        Urun gec = sirali[j];
                        sirali[j] = sirali[j + 1];
                        sirali[j + 1] = gec;
                    }
                }
            }
        }

        kartIzgaraPaneli.removeAll();
        int gosterilen = 0;
        for (Urun u : sirali) {
            if (u == null) {
                continue;
            }
            String idStr = String.valueOf(u.getId());
            String adKucuk = u.getAd().toLowerCase();
            boolean katUygun = "Tümü".equalsIgnoreCase(seciliKategori) || u.getKategori().equalsIgnoreCase(seciliKategori);
            boolean araUygun = metin.isEmpty() || idStr.equals(metin) || adKucuk.contains(metin);

            if (katUygun && araUygun) {
                kartIzgaraPaneli.add(urunKartiOlustur(u));
                gosterilen++;
            }
        }

        if (lblDurum != null) {
            lblDurum.setForeground(METIN_GRI);
            lblDurum.setText(gosterilen + " ürün gösteriliyor. Kartlardan adet seçip Sepete Ekle ile sepete aktarabilirsin.");
        }

        kartIzgaraPaneli.revalidate();
        kartIzgaraPaneli.repaint();
    }

    private JPanel urunKartiOlustur(Urun urun) {
        JPanel kart = camKart(null, 20, new EmptyBorder(14, 14, 14, 14));
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));

        JPanel gorselAlan = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(KUTU_KOYU);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(new Color(158, 240, 26, 70));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);

                urunCizimiYap(g2, urun.getId(), getWidth(), getHeight());
                g2.dispose();
            }
        };
        gorselAlan.setOpaque(false);
        gorselAlan.setPreferredSize(new Dimension(0, 102));
        gorselAlan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102));
        gorselAlan.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel adEtiket = new JLabel(urun.getAd());
        adEtiket.setFont(new Font("Dialog", Font.BOLD, 14));
        adEtiket.setForeground(METIN_BEYAZ);
        adEtiket.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel bilgiSatiri = new JPanel(new BorderLayout());
        bilgiSatiri.setOpaque(false);
        bilgiSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        bilgiSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel fiyatLbl = new JLabel(String.format("%.2f TL", urun.getFiyat()));
        fiyatLbl.setFont(new Font("Dialog", Font.BOLD, 14));
        fiyatLbl.setForeground(LIME_PARLAK);

        JLabel stokLbl = new JLabel("Stok: " + urun.getStok());
        stokLbl.setFont(new Font("Dialog", Font.BOLD, 11));
        stokLbl.setForeground(urun.getStok() <= 5 ? HATA_KIRMIZI : BASARI_YESIL);

        bilgiSatiri.add(fiyatLbl, BorderLayout.WEST);
        bilgiSatiri.add(stokLbl, BorderLayout.EAST);

        JPanel miktarSatiri = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        miktarSatiri.setOpaque(false);
        miktarSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        miktarSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        int baslangicAdet = seciliMiktarDegeriniBul(urun.getId());
        JLabel adetLbl = new JLabel(String.valueOf(baslangicAdet), SwingConstants.CENTER);
        adetLbl.setFont(KALIN);
        adetLbl.setForeground(METIN_BEYAZ);
        adetLbl.setPreferredSize(new Dimension(28, 28));

        JButton btnEksi = camButon("-", 10, KALIN, KUTU_KOYU, METIN_BEYAZ, CAM_KENAR);
        btnEksi.setPreferredSize(new Dimension(32, 28));
        btnEksi.addActionListener(e -> {
            int yeni = Math.max(1, Integer.parseInt(adetLbl.getText()) - 1);
            adetLbl.setText(String.valueOf(yeni));
            seciliMiktarDegeriniKaydet(urun.getId(), yeni);
        });

        JButton btnArti = camButon("+", 10, KALIN, KUTU_KOYU, METIN_BEYAZ, CAM_KENAR);
        btnArti.setPreferredSize(new Dimension(32, 28));
        btnArti.addActionListener(e -> {
            int max = Math.max(1, urun.getStok());
            int yeni = Math.min(max, Integer.parseInt(adetLbl.getText()) + 1);
            adetLbl.setText(String.valueOf(yeni));
            seciliMiktarDegeriniKaydet(urun.getId(), yeni);
        });

        miktarSatiri.add(btnEksi);
        miktarSatiri.add(adetLbl);
        miktarSatiri.add(btnArti);

        JButton btnEkle = degradeButon("Sepete Ekle", 14, KALIN, LIME_KOYU, LIME_PARLAK);
        btnEkle.setForeground(KUTU_KOYU);
        btnEkle.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnEkle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnEkle.addActionListener(e -> {
            int secilenAdet = Integer.parseInt(adetLbl.getText());
            boolean eklendi = sagSepetPaneli.urunSepeteEkle(urun, secilenAdet);
            if (eklendi) {
                ortaSepetPaneli.gorunumuYenile();
                lblDurum.setForeground(BASARI_YESIL);
                lblDurum.setText("Sepete eklendi: " + urun.getAd() + " (" + secilenAdet + " adet)");
            } else {
                lblDurum.setForeground(HATA_KIRMIZI);
                lblDurum.setText("Stok yetersiz! Mevcut stok: " + urun.getStok());
            }
        });

        kart.add(gorselAlan);
        kart.add(Box.createVerticalStrut(10));
        kart.add(adEtiket);
        kart.add(Box.createVerticalStrut(6));
        kart.add(bilgiSatiri);
        kart.add(Box.createVerticalStrut(8));
        kart.add(miktarSatiri);
        kart.add(Box.createVerticalStrut(10));
        kart.add(btnEkle);

        return kart;
    }

    void urunCizimiYap(Graphics2D g2, int id, int w, int h) {
        int cx = w / 2;
        int cy = h / 2;
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (id) {
            case 101:
                g2.setColor(new Color(156, 163, 175));
                g2.drawArc(cx - 20, cy - 22, 40, 38, 0, 180);
                g2.setColor(LIME_PARLAK);
                g2.fillRoundRect(cx - 24, cy - 4, 9, 20, 4, 4);
                g2.fillRoundRect(cx + 15, cy - 4, 9, 20, 4, 4);
                break;
            case 102:
                g2.setColor(new Color(156, 163, 175));
                g2.fillRoundRect(cx - 17, cy - 15, 34, 36, 9, 9);
                g2.setColor(LIME_PARLAK);
                g2.drawArc(cx - 10, cy - 22, 20, 14, 0, 180);
                break;
            case 103:
                g2.setColor(new Color(156, 163, 175));
                g2.fillRoundRect(cx - 32, cy - 13, 64, 26, 6, 6);
                g2.setColor(LIME_PARLAK);
                for (int r = 0; r < 2; r++) {
                    for (int c = 0; c < 6; c++) {
                        g2.fillRoundRect(cx - 26 + c * 9, cy - 8 + r * 9, 6, 6, 2, 2);
                    }
                }
                break;
            case 104:
                g2.setColor(new Color(156, 163, 175));
                g2.fillRoundRect(cx - 10, cy - 15, 20, 36, 6, 6);
                g2.setColor(LIME_PARLAK);
                g2.fillRoundRect(cx - 7, cy - 21, 14, 6, 3, 3);
                break;
            case 105:
                g2.setColor(new Color(156, 163, 175));
                g2.fillRoundRect(cx - 17, cy - 15, 34, 36, 9, 9);
                g2.setColor(LIME_PARLAK);
                g2.drawRoundRect(cx - 10, cy - 2, 20, 15, 4, 4);
                break;
            case 106:
                g2.setColor(new Color(156, 163, 175));
                g2.fillRoundRect(cx - 18, cy - 18, 36, 36, 7, 7);
                g2.setColor(LIME_PARLAK);
                g2.fillOval(cx - 6, cy - 2, 12, 12);
                break;
            case 107:
                g2.setColor(new Color(156, 163, 175));
                g2.fillRoundRect(cx - 14, cy - 14, 28, 28, 7, 7);
                g2.setColor(LIME_PARLAK);
                g2.drawLine(cx - 8, cy - 22, cx + 8, cy - 22);
                g2.drawLine(cx - 8, cy + 22, cx + 8, cy + 22);
                break;
            case 108:
                g2.setColor(new Color(156, 163, 175));
                g2.drawLine(cx - 13, cy + 18, cx + 13, cy + 18);
                g2.drawLine(cx, cy + 18, cx - 5, cy - 4);
                g2.setColor(LIME_PARLAK);
                g2.fillArc(cx - 20, cy - 16, 25, 18, 0, 180);
                break;
            case 109:
                g2.setColor(new Color(156, 163, 175));
                g2.fillRoundRect(cx - 24, cy - 9, 48, 20, 10, 10);
                g2.setColor(LIME_PARLAK);
                g2.fillOval(cx + 9, cy - 3, 5, 5);
                g2.fillOval(cx + 15, cy + 2, 5, 5);
                break;
            case 110:
                g2.setColor(new Color(156, 163, 175));
                g2.fillRoundRect(cx - 14, cy - 20, 28, 40, 6, 6);
                g2.setColor(LIME_PARLAK);
                g2.drawOval(cx - 8, cy - 13, 16, 16);
                g2.fillOval(cx - 4, cy + 7, 8, 8);
                break;
            case 111:
                g2.setColor(new Color(156, 163, 175));
                g2.fillRoundRect(cx - 24, cy - 7, 20, 14, 4, 4);
                g2.fillRoundRect(cx + 4, cy - 7, 20, 14, 4, 4);
                g2.setColor(LIME_PARLAK);
                g2.drawLine(cx - 4, cy - 3, cx + 4, cy - 3);
                break;
            case 113:
                g2.setColor(new Color(75, 85, 99));
                g2.fillRoundRect(cx - 13, cy - 20, 26, 40, 6, 6);
                g2.setColor(new Color(156, 163, 175));
                g2.fillRect(cx - 5, cy - 23, 10, 3);
                g2.setColor(LIME_PARLAK);
                g2.fillOval(cx - 2, cy - 11, 4, 4);
                g2.fillOval(cx - 2, cy - 4, 4, 4);
                g2.fillOval(cx - 2, cy + 3, 4, 4);
                g2.fillOval(cx - 2, cy + 10, 4, 4);
                break;
            default:
                g2.setColor(new Color(156, 163, 175));
                g2.fillRoundRect(cx - 15, cy - 13, 30, 32, 7, 7);
                g2.setColor(LIME_PARLAK);
                g2.drawArc(cx + 11, cy - 7, 12, 18, -90, 180);
                break;
        }
    }

    private void giriseDonOnayiAc() {
        JDialog onay = new JDialog(this, "Girişe Dön", true);
        onay.setSize(400, 195);
        onay.setLocationRelativeTo(this);
        onay.setUndecorated(true);
        onay.setBackground(new Color(0, 0, 0, 0));

        JPanel kart = camKart(null, 24, new EmptyBorder(22, 24, 22, 24));
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));

        JLabel baslik = new JLabel("Giriş ekranına dönmek istiyor musun?");
        baslik.setFont(new Font("Dialog", Font.BOLD, 15));
        baslik.setForeground(METIN_BEYAZ);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel aciklama = new JLabel("Sistem kapatılıp giriş penceresi açılacak.");
        aciklama.setFont(YAZI);
        aciklama.setForeground(METIN_GRI);
        aciklama.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        butonlar.setOpaque(false);
        butonlar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton hayirBtn = camButon("Vazgeç", 14, KALIN, KUTU_KOYU, METIN_BEYAZ, CAM_KENAR);
        hayirBtn.setPreferredSize(new Dimension(96, 36));
        hayirBtn.addActionListener(e -> onay.dispose());

        JButton evetBtn = degradeButon("Evet, Dön", 14, KALIN, LIME_KOYU, LIME_PARLAK);
        evetBtn.setForeground(KUTU_KOYU);
        evetBtn.setPreferredSize(new Dimension(104, 36));
        evetBtn.addActionListener(e -> {
            onay.dispose();
            sistemYoneticisi.sistemiKaydetVeKapat();
            new GirisEkrani().setVisible(true);
            dispose();
        });

        butonlar.add(hayirBtn);
        butonlar.add(evetBtn);

        kart.add(baslik);
        kart.add(Box.createVerticalStrut(6));
        kart.add(aciklama);
        kart.add(Box.createVerticalStrut(22));
        kart.add(butonlar);

        onay.setContentPane(kart);
        onay.setVisible(true);
    }

    static JPanel camKart(LayoutManager layout, int yay, EmptyBorder bosluk) {
        JPanel p = (layout == null) ? new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CAM_KART);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), yay, yay);
                g2.setColor(CAM_KENAR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, yay, yay);
                g2.dispose();
                super.paintComponent(g);
            }
        } : new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CAM_KART);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), yay, yay);
                g2.setColor(CAM_KENAR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, yay, yay);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(bosluk);
        return p;
    }

    static JButton camButon(String metin, int yay, Font font, Color arka, Color yazi, Color kenar) {
        JButton b = new JButton(metin) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), yay, yay);
                Color aktif = (Color) getClientProperty("aktifKenar");
                g2.setColor(aktif != null ? aktif : (kenar != null ? kenar : CAM_KENAR));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, yay, yay);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setFont(font);
        b.setBackground(arka);
        b.setForeground(yazi);
        return b;
    }

    static JButton degradeButon(String metin, int yay, Font font, Color bas, Color son) {
        JButton b = new JButton(metin) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, bas, getWidth(), getHeight(), son);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), yay, yay);
                g2.setColor(new Color(255, 255, 255, 45));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, yay, yay);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setMargin(new Insets(0, 4, 0, 4));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setFont(font);
        b.setForeground(Color.WHITE);
        return b;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AnaEkran().setVisible(true));
    }
}