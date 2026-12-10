package arayuz; // Arayüz bileşenlerinin bulunduğu paket

import com.mycompany.veriyapilariprojesi.SistemYoneticisi; // Ekibin merkezi yönetici/servis sınıfı
import varliklar.Urun; // Ürün verilerini tutan varlık sınıfı
import veriyapilari.BagliListe; // Hazır koleksiyon yerine kullanılan özel bağlı liste yapısı

import javax.swing.*; // Swing pencere, panel, buton ve kaydırma bileşenleri
import javax.swing.border.EmptyBorder; // İç boşluk ayarları için
import java.awt.*; // Renk, yazı tipi, degrade çizim ve yerleşim yöneticileri

/**
 * NovaSepet - Ana Ekran (AnaEkran)
 * Sol menüde büyütülmüş Katalog/Sepetim butonları, ortada malzeme ve adet kontrolleriyle
 * yalnızca Toplam gösteren detay görünümü, sağda ise kupon/Undo/Siparişi Tamamla paneli bulunur.
 */
public class AnaEkran extends JFrame {

    // Karanlık cam teması renk sabitleri; tüm ekranlarda görsel tutarlılık sağlar
    private static final Color ARKA_UST = new Color(13, 19, 33);
    private static final Color ARKA_ALT = new Color(18, 24, 43);
    private static final Color CAM_KART = new Color(24, 33, 56, 190);
    private static final Color CAM_KENAR = new Color(255, 255, 255, 28);
    private static final Color KUTU_KOYU = new Color(15, 23, 42, 200);

    private static final Color METIN_BEYAZ = new Color(243, 244, 246);
    private static final Color METIN_GRI = new Color(156, 163, 175);
    private static final Color NEON_MOR = new Color(139, 92, 246);
    private static final Color NEON_MAVI = new Color(59, 130, 246);
    private static final Color NEON_CYAN = new Color(6, 182, 212);
    private static final Color HATA_KIRMIZI = new Color(244, 63, 94);
    private static final Color BASARI_YESIL = new Color(52, 211, 153);

    private static final Font YAZI = new Font("Dialog", Font.PLAIN, 13);
    private static final Font KALIN = new Font("Dialog", Font.BOLD, 13);

    private final SistemYoneticisi sistemYoneticisi = new SistemYoneticisi();
    private final String kullaniciAdi;
    private final String rol;
    private final double baslangicButce = 5000.0;
    private double butce = baslangicButce; // VY-028 bütçe kontrolü için kullanılan bakiye

    // Hazır koleksiyon kullanmadan ürün ID ve seçili miktarları paralel dizilerde tutuyorum
    private int[] urunIdleri = new int[0];
    private int[] seciliMiktarlar = new int[0];

    private String seciliKategori = "Tümü";
    private int aktifSiralama = 0; // 0: varsayılan, 1: ucuzdan pahalıya, -1: pahalıdan ucuza, 2: ada göre

    private JButton btnKatalog;
    private JButton btnSepetOdak;
    private JLabel lblButceDeger;
    private JPanel daireselButcePaneli;

    private JTextField txtArama;
    private JPanel kategoriChipPaneli;
    private JPanel kartIzgaraPaneli;
    private JLabel lblDurum;

    private CardLayout ortaKartDuzeni; // Orta bölmede Katalog ve Sepet Detay görünümü arasında geçiş yapar
    private JPanel ortaKartKapsayici;
    private SepetPaneli ortaSepetPaneli; // Ortadaki malzeme + adet + toplam paneli
    private SepetPaneli sagSepetPaneli;  // Sağdaki kupon + Undo + Siparişi Tamamla paneli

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

    public double getButce() {
        return butce;
    }

    // Sipariş onaylandığında kullanıcı bütçesini düşer ve görsel göstergeleri günceller
    public void butceGuncelle(double yeniButce) {
        this.butce = Math.max(0.0, yeniButce);
        if (lblButceDeger != null) {
            lblButceDeger.setText(String.format("%.2f TL", this.butce));
        }
        if (daireselButcePaneli != null) {
            daireselButcePaneli.repaint();
        }
        if (ortaSepetPaneli != null) {
            ortaSepetPaneli.gorunumuYenile();
        }
        if (sagSepetPaneli != null) {
            sagSepetPaneli.gorunumuYenile();
        }
    }

    // Sepetteki toplam ürün adedini sol menüdeki Sepetim butonuna yazar
    public void sepetSayisiniGuncelle(int toplamAdet) {
        if (btnSepetOdak != null) {
            btnSepetOdak.setText(toplamAdet > 0 ? "Sepetim (" + toplamAdet + ")" : "Sepetim");
        }
    }

    // Bağlı liste boşsa 12 ürünü SistemYoneticisi.urunEkle(...) üzerinden ekler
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
        sistemYoneticisi.urunEkle(new Urun(113, "Power Bank", "Elektronik",990.0, 36));
    }

    // SistemYoneticisi.urunAra(id) üzerinden kayıtlı Urun nesnelerini diziye toplar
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

                g2.setColor(new Color(139, 92, 246, 22));
                g2.fillOval(-110, -110, 460, 460);
                g2.setColor(new Color(6, 182, 212, 18));
                g2.fillOval(getWidth() - 320, -120, 460, 460);

                g2.dispose();
            }
        };
        zemin.setBorder(new EmptyBorder(14, 18, 14, 18));
        zemin.add(ustBarOlustur(), BorderLayout.NORTH);

        // Sol Menü | Orta (Katalog veya Sepet Detay) | Sağ (Kupon + Undo + Sipariş Paneli)
        JPanel ucSutun = new JPanel(new BorderLayout(14, 0));
        ucSutun.setOpaque(false);

        ucSutun.add(solMenuOlustur(), BorderLayout.WEST);

        // Ortadaki panelde malzemeler + adet butonları + yalnızca Toplam; sağdaki panelde ise
        // malzeme/fiyat listesi, kupon, Undo ve Siparişi Tamamla yer alır. İkisi ortak Sepet'e bağlıdır.
        ortaSepetPaneli = new SepetPaneli(this, SepetPaneli.Tip.ORTA_DETAY);
        sagSepetPaneli = new SepetPaneli(this, SepetPaneli.Tip.SAG_OZET);
        ortaSepetPaneli.setEsPanel(sagSepetPaneli);
        sagSepetPaneli.setEsPanel(ortaSepetPaneli);
        sagSepetPaneli.setPreferredSize(new Dimension(340, 0));

        ortaKartDuzeni = new CardLayout();
        ortaKartKapsayici = new JPanel(ortaKartDuzeni);
        ortaKartKapsayici.setOpaque(false);
        ortaKartKapsayici.add(ortaKatalogPaneliOlustur(), "KATALOG");
        ortaKartKapsayici.add(ortaSepetPaneli, "SEPET_EKRANI");

        ucSutun.add(ortaKartKapsayici, BorderLayout.CENTER);
        ucSutun.add(sagSepetPaneli, BorderLayout.EAST);

        zemin.add(ucSutun, BorderLayout.CENTER);
        setContentPane(zemin);
    }

    void ortaModDegistir(String mod) {
        ortaKartDuzeni.show(ortaKartKapsayici, mod);
        boolean katalogAktif = "KATALOG".equals(mod);

        btnKatalog.setBackground(katalogAktif ? new Color(139, 92, 246, 65) : KUTU_KOYU);
        btnKatalog.setForeground(katalogAktif ? METIN_BEYAZ : METIN_GRI);

        btnSepetOdak.setBackground(!katalogAktif ? new Color(6, 182, 212, 55) : KUTU_KOYU);
        btnSepetOdak.setForeground(!katalogAktif ? NEON_CYAN : METIN_GRI);

        if (ortaSepetPaneli != null) {
            ortaSepetPaneli.gorunumuYenile();
        }
        if (sagSepetPaneli != null) {
            sagSepetPaneli.gorunumuYenile();
        }
        repaint();
    }

    private JPanel ustBarOlustur() {
        JPanel bar = camKart(new BorderLayout(16, 0), 20, new EmptyBorder(10, 18, 10, 18));

        JPanel sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        sol.setOpaque(false);

        JLabel logo = new JLabel("🛍");
        logo.setFont(new Font("Dialog", Font.PLAIN, 22));

        JLabel marka = new JLabel("NovaSepet");
        marka.setFont(new Font("Dialog", Font.BOLD, 20));
        marka.setForeground(METIN_BEYAZ);

        JLabel dalRozeti = new JLabel("fatih dalı");
        dalRozeti.setFont(new Font("Dialog", Font.BOLD, 11));
        dalRozeti.setForeground(NEON_CYAN);
        dalRozeti.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(6, 182, 212, 110), 1, true),
                new EmptyBorder(2, 8, 2, 8)
        ));

        sol.add(logo);
        sol.add(marka);
        sol.add(dalRozeti);

        txtArama = new JTextField(22) {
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
        txtArama.setCaretColor(METIN_BEYAZ);
        txtArama.setPreferredSize(new Dimension(260, 34));
        txtArama.setBorder(new EmptyBorder(4, 12, 4, 12));
        txtArama.addActionListener(e -> {
            ortaModDegistir("KATALOG");
            katalogKartlariniYenile();
        });

        JPanel orta = new JPanel(new GridBagLayout());
        orta.setOpaque(false);
        orta.add(txtArama);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        sag.setOpaque(false);

        JLabel kul = new JLabel(kullaniciAdi + " (" + rol + ")");
        kul.setFont(KALIN);
        kul.setForeground(NEON_CYAN);

        JButton btnCikis = camButon("Girişe Dön", 15, KALIN, KUTU_KOYU, HATA_KIRMIZI, CAM_KENAR);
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
        menu.setPreferredSize(new Dimension(225, 0));

        // İnce menüye göre bir tık daha büyük yazı ve yükseklik ile Katalog ve Sepetim butonları
        Font menuFont = new Font("Dialog", Font.BOLD, 15);
        btnKatalog = camButon("Katalog", 16, menuFont, new Color(139, 92, 246, 65), METIN_BEYAZ, NEON_MOR);
        btnKatalog.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnKatalog.setPreferredSize(new Dimension(195, 48));
        btnKatalog.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btnKatalog.addActionListener(e -> ortaModDegistir("KATALOG"));

        btnSepetOdak = camButon("Sepetim", 16, menuFont, KUTU_KOYU, METIN_BEYAZ, CAM_KENAR);
        btnSepetOdak.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSepetOdak.setPreferredSize(new Dimension(195, 48));
        btnSepetOdak.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btnSepetOdak.addActionListener(e -> ortaModDegistir("SEPET_EKRANI"));

        daireselButcePaneli = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int d = 64;
                int x = (getWidth() - d) / 2;
                int y = 12;

                g2.setStroke(new BasicStroke(6.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(30, 41, 69, 190));
                g2.drawOval(x, y, d, d);

                int aci = (int) Math.round((butce / baslangicButce) * 360.0);
                g2.setColor(NEON_CYAN);
                g2.drawArc(x, y, d, d, 90, -aci);

                g2.dispose();
            }
        };
        daireselButcePaneli.setOpaque(false);
        daireselButcePaneli.setLayout(new BoxLayout(daireselButcePaneli, BoxLayout.Y_AXIS));
        daireselButcePaneli.setAlignmentX(Component.LEFT_ALIGNMENT);
        daireselButcePaneli.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        daireselButcePaneli.setBorder(new EmptyBorder(84, 6, 8, 6));

        JLabel lblButceBaslik = new JLabel("Bütçe:", SwingConstants.CENTER);
        lblButceBaslik.setFont(new Font("Dialog", Font.PLAIN, 12));
        lblButceBaslik.setForeground(METIN_GRI);
        lblButceBaslik.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblButceDeger = new JLabel(String.format("%.2f TL", butce), SwingConstants.CENTER);
        lblButceDeger.setFont(new Font("Dialog", Font.BOLD, 15));
        lblButceDeger.setForeground(NEON_CYAN);
        lblButceDeger.setAlignmentX(Component.CENTER_ALIGNMENT);

        daireselButcePaneli.add(lblButceBaslik);
        daireselButcePaneli.add(Box.createVerticalStrut(2));
        daireselButcePaneli.add(lblButceDeger);

        menu.add(btnKatalog);
        menu.add(Box.createVerticalStrut(10));
        menu.add(btnSepetOdak);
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

        lblDurum = new JLabel("12 ürün listeleniyor. Aşağı kaydırarak tüm ürünleri görebilirsin.");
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
                    b.setBackground(aktif ? new Color(139, 92, 246, 75) : KUTU_KOYU);
                    b.setForeground(aktif ? METIN_BEYAZ : METIN_GRI);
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

                GradientPaint gp = new GradientPaint(0, 0, new Color(49, 46, 129, 145), getWidth(), getHeight(), new Color(15, 118, 110, 125));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

                g2.setColor(new Color(255, 255, 255, 22));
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
        fiyatLbl.setForeground(NEON_CYAN);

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

        JButton btnEkle = degradeButon("Sepete Ekle", 14, KALIN, NEON_MAVI, NEON_MOR);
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

    private void urunCizimiYap(Graphics2D g2, int id, int w, int h) {
        int cx = w / 2;
        int cy = h / 2;
        g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (id) {
            case 101:
                g2.setColor(new Color(167, 139, 250));
                g2.drawArc(cx - 22, cy - 24, 44, 42, 0, 180);
                g2.fillRoundRect(cx - 26, cy - 4, 10, 22, 5, 5);
                g2.fillRoundRect(cx + 16, cy - 4, 10, 22, 5, 5);
                break;
            case 102:
                g2.setColor(new Color(94, 234, 212));
                g2.fillRoundRect(cx - 18, cy - 16, 36, 38, 10, 10);
                g2.drawArc(cx - 11, cy - 24, 22, 16, 0, 180);
                break;
            case 103:
                g2.setColor(new Color(96, 165, 250));
                g2.fillRoundRect(cx - 34, cy - 14, 68, 28, 7, 7);
                g2.setColor(new Color(15, 23, 42));
                for (int r = 0; r < 2; r++) {
                    for (int c = 0; c < 6; c++) {
                        g2.fillRoundRect(cx - 28 + c * 10, cy - 9 + r * 10, 7, 7, 2, 2);
                    }
                }
                break;
            case 104:
                g2.setColor(new Color(52, 211, 153));
                g2.fillRoundRect(cx - 11, cy - 16, 22, 38, 7, 7);
                g2.fillRoundRect(cx - 8, cy - 23, 16, 7, 4, 4);
                break;
            case 105:
                g2.setColor(new Color(251, 191, 36));
                g2.fillRoundRect(cx - 18, cy - 16, 36, 38, 10, 10);
                g2.setColor(new Color(15, 23, 42));
                g2.drawRoundRect(cx - 11, cy - 2, 22, 16, 5, 5);
                break;
            case 106:
                g2.setColor(new Color(244, 114, 182));
                g2.fillRoundRect(cx - 20, cy - 20, 40, 40, 8, 8);
                g2.setColor(NEON_CYAN);
                g2.fillOval(cx - 7, cy - 2, 14, 14);
                break;
            case 107:
                g2.setColor(new Color(56, 189, 248));
                g2.fillRoundRect(cx - 15, cy - 15, 30, 30, 8, 8);
                g2.drawLine(cx - 9, cy - 24, cx + 9, cy - 24);
                g2.drawLine(cx - 9, cy + 24, cx + 9, cy + 24);
                break;
            case 108:
                g2.setColor(new Color(253, 224, 71));
                g2.drawLine(cx - 14, cy + 20, cx + 14, cy + 20);
                g2.drawLine(cx, cy + 20, cx - 6, cy - 4);
                g2.fillArc(cx - 22, cy - 18, 28, 20, 0, 180);
                break;
            case 109:
                g2.setColor(new Color(168, 85, 247));
                g2.fillRoundRect(cx - 26, cy - 10, 52, 22, 11, 11);
                g2.setColor(METIN_BEYAZ);
                g2.drawLine(cx - 14, cy - 3, cx - 14, cy + 5);
                g2.drawLine(cx - 18, cy + 1, cx - 10, cy + 1);
                g2.fillOval(cx + 10, cy - 3, 5, 5);
                g2.fillOval(cx + 16, cy + 2, 5, 5);
                break;
            case 110:
                g2.setColor(new Color(45, 212, 191));
                g2.fillRoundRect(cx - 15, cy - 22, 30, 44, 7, 7);
                g2.setColor(new Color(15, 23, 42));
                g2.drawOval(cx - 9, cy - 14, 18, 18);
                g2.fillOval(cx - 5, cy + 8, 10, 10);
                break;
            case 111:
                g2.setColor(new Color(251, 146, 60));
                g2.fillRoundRect(cx - 26, cy - 8, 22, 16, 5, 5);
                g2.fillRoundRect(cx + 4, cy - 8, 22, 16, 5, 5);
                g2.drawLine(cx - 4, cy - 4, cx + 4, cy - 4);
                break;
            case 113: // Case numarasını kendi sıranıza göre güncelleyebilirsiniz
                // Powerbank Ana Gövdesi (Koyu Gri)
                g2.setColor(new Color(55, 65, 81));
                g2.fillRoundRect(cx - 14, cy - 22, 28, 44, 6, 6);

                // Dış Çerçeve / Kontur (Daha Koyu Gri)
                g2.setColor(new Color(31, 41, 55));
                g2.drawRoundRect(cx - 14, cy - 22, 28, 44, 6, 6);

                // Üst Kısımdaki Şarj/USB Portu
                g2.setColor(new Color(156, 163, 175));
                g2.fillRect(cx - 5, cy - 25, 10, 3);

                // Şarj Seviyesi LED Işıkları (4 adet yeşil gösterge)
                g2.setColor(new Color(52, 211, 153));
                g2.fillOval(cx - 2, cy - 12, 4, 4);
                g2.fillOval(cx - 2, cy - 5, 4, 4);
                g2.fillOval(cx - 2, cy + 2, 4, 4);
                g2.fillOval(cx - 2, cy + 9, 4, 4);
                break;
            default:
                g2.setColor(new Color(129, 140, 248));
                g2.fillRoundRect(cx - 16, cy - 14, 32, 34, 8, 8);
                g2.drawArc(cx + 12, cy - 8, 14, 20, -90, 180);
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

        JButton evetBtn = degradeButon("Evet, Dön", 14, KALIN, NEON_MAVI, NEON_MOR);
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
                g2.setColor(kenar != null ? kenar : CAM_KENAR);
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
                g2.setColor(new Color(255, 255, 255, 50));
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