package arayuz;

import com.mycompany.veriyapilariprojesi.SistemYoneticisi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * NovaSepet - Müşteri Ürün Kataloğu (AnaEkran)
 */
public class AnaEkran extends JFrame {

    private static final Color ZEMIN = new Color(243, 246, 252);
    private static final Color KART = Color.WHITE;
    private static final Color KUTU = new Color(241, 245, 249);
    private static final Color KENAR = new Color(203, 213, 225);
    private static final Color KOYU = new Color(15, 23, 42);
    private static final Color GRI = new Color(100, 116, 139);
    private static final Color MAVI = new Color(79, 70, 229);
    private static final Color TURKUAZ = new Color(13, 148, 136);
    private static final Color YESIL = new Color(5, 150, 105);
    private static final Color KIRMIZI = new Color(225, 29, 72);

    private static final Font YAZI = new Font("Dialog", Font.PLAIN, 13);
    private static final Font KALIN = new Font("Dialog", Font.BOLD, 13);

    private final SistemYoneticisi sistemYoneticisi;
    private final String kullaniciAdi;
    private final String rol;
    private double butce = 5000.0;

    // Ürün kataloğu (DosyaYoneticisi'nden ürünler dolduğunda BagliListe'den okunacak)
    private final Object[][] urunler = {
            {101, "Kablosuz Kulaklık", "Elektronik", 1250.0, 14, 1},
            {102, "Oversize Hoodie", "Moda", 890.0, 25, 1},
            {103, "Mekanik Klavye", "Elektronik", 1750.0, 8, 1},
            {104, "Termos Matara", "Yaşam", 540.0, 30, 1},
            {105, "Spor Sırt Çantası", "Aksesuar", 980.0, 12, 1},
            {106, "Kahve Makinesi", "Mutfak", 2150.0, 5, 1}
    };

    private JButton btnUrunler;
    private JButton btnSepetim;
    private JButton btnSiparisGecmisi;
    private JLabel lblButceDeger;

    private JTextField txtAra;
    private JComboBox<String> cmbKategori;
    private DefaultTableModel tabloModeli;
    private JTable tablo;
    private JLabel lblSeciliMiktar;
    private JLabel lblDurum;

    private DefaultTableModel gecmisModeli;
    private CardLayout kartDuzeni;
    private JPanel icerikPaneli;
    private SepetPaneli sepetPaneli;

    public AnaEkran() {
        this("Müşteri", "MUSTERI", new SistemYoneticisi());
    }

    public AnaEkran(String kullaniciAdi, String rol, SistemYoneticisi sistemYoneticisi) {
        this.kullaniciAdi = (kullaniciAdi == null || kullaniciAdi.isBlank()) ? "Müşteri" : kullaniciAdi;
        this.rol = (rol == null || rol.isBlank()) ? "MUSTERI" : rol;
        this.sistemYoneticisi = (sistemYoneticisi != null) ? sistemYoneticisi : new SistemYoneticisi();

        setTitle("NovaSepet");
        setSize(1180, 740);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ekraniKur();
        tabloyuDoldur("", "Tümü", 0);
        sekmeSec("URUNLER");
    }

    public SistemYoneticisi getSistemYoneticisi() {
        return sistemYoneticisi;
    }

    public double getButce() {
        return butce;
    }

    public void siparisSonrasiGuncelle(int[] idListesi, int[] adetListesi, int sayi, double tutar, String ozet) {
        // Bütçeyi düş
        butce -= tutar;
        lblButceDeger.setText(String.format("%.2f TL", butce));

        // Stokları düş
        for (int k = 0; k < sayi; k++) {
            for (Object[] u : urunler) {
                if ((int) u[0] == idListesi[k]) {
                    int yeniStok = Math.max(0, (int) u[4] - adetListesi[k]);
                    u[4] = yeniStok;
                    u[5] = Math.min((int) u[5], Math.max(1, yeniStok));
                    break;
                }
            }
        }

        // Sipariş geçmişi tablosuna ekle
        int siparisNo = gecmisModeli.getRowCount() + 1;
        gecmisModeli.addRow(new Object[]{"#" + siparisNo, kullaniciAdi, ozet, String.format("%.2f TL", tutar), "Onaylandı"});

        // Katalog tablosunu yenile
        tabloyuDoldur(txtAra.getText(), (String) cmbKategori.getSelectedItem(), 0);
    }

    private void ekraniKur() {
        JPanel zemin = new JPanel(new BorderLayout(16, 14)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ZEMIN);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(79, 70, 229, 18));
                g2.fillOval(-120, -100, 380, 380);
                g2.setColor(new Color(13, 148, 136, 18));
                g2.fillOval(getWidth() - 260, -90, 400, 400);
                g2.dispose();
            }
        };
        zemin.setBorder(new EmptyBorder(16, 22, 16, 22));
        zemin.add(ustBarOlustur(), BorderLayout.NORTH);

        JPanel orta = new JPanel(new BorderLayout(16, 0));
        orta.setOpaque(false);
        orta.add(solMenuOlustur(), BorderLayout.WEST);

        kartDuzeni = new CardLayout();
        icerikPaneli = new JPanel(kartDuzeni);
        icerikPaneli.setOpaque(false);

        sepetPaneli = new SepetPaneli(this);
        icerikPaneli.add(katalogKartiniOlustur(), "URUNLER");
        icerikPaneli.add(sepetPaneli, "SEPET");
        icerikPaneli.add(siparisGecmisiKartiniOlustur(), "GECMIS");

        orta.add(icerikPaneli, BorderLayout.CENTER);
        zemin.add(orta, BorderLayout.CENTER);

        setContentPane(zemin);
    }

    private JPanel ustBarOlustur() {
        JPanel bar = yuvarlakKart(new BorderLayout(), 22, new EmptyBorder(12, 20, 12, 20));

        JPanel sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        sol.setOpaque(false);
        JLabel logo = new JLabel("🛍");
        logo.setFont(new Font("Dialog", Font.PLAIN, 22));
        JLabel marka = new JLabel("NovaSepet");
        marka.setFont(new Font("Dialog", Font.BOLD, 20));
        marka.setForeground(KOYU);
        sol.add(logo);
        sol.add(marka);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        sag.setOpaque(false);
        JLabel kul = new JLabel(kullaniciAdi + " (" + rol + ")");
        kul.setFont(KALIN);
        kul.setForeground(GRI);

        JButton btnCikis = yuvarlakButon("Girişe Dön", 16, KALIN, KUTU, KIRMIZI, KENAR);
        btnCikis.setPreferredSize(new Dimension(112, 36));
        btnCikis.addActionListener(e -> giriseDonOnayiAc());

        sag.add(kul);
        sag.add(btnCikis);

        bar.add(sol, BorderLayout.WEST);
        bar.add(sag, BorderLayout.EAST);
        return bar;
    }

    private JPanel solMenuOlustur() {
        JPanel menu = yuvarlakKart(null, 26, new EmptyBorder(20, 16, 20, 16));
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setPreferredSize(new Dimension(235, 560));

        JLabel baslik = new JLabel("Menü");
        baslik.setFont(KALIN);
        baslik.setForeground(GRI);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnUrunler = yuvarlakButon("Ürünler", 16, new Font("Dialog", Font.BOLD, 14), KUTU, KOYU, null);
        btnUrunler.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnUrunler.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnUrunler.addActionListener(e -> sekmeSec("URUNLER"));

        btnSepetim = yuvarlakButon("Sepetim", 16, new Font("Dialog", Font.BOLD, 14), KUTU, KOYU, null);
        btnSepetim.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSepetim.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnSepetim.addActionListener(e -> sekmeSec("SEPET"));

        btnSiparisGecmisi = yuvarlakButon("Sipariş Geçmişi", 16, new Font("Dialog", Font.BOLD, 14), KUTU, KOYU, null);
        btnSiparisGecmisi.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSiparisGecmisi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnSiparisGecmisi.addActionListener(e -> sekmeSec("GECMIS"));

        JPanel butceKutu = yuvarlakKart(null, 18, new EmptyBorder(14, 14, 14, 14));
        butceKutu.setLayout(new BoxLayout(butceKutu, BoxLayout.Y_AXIS));
        butceKutu.setAlignmentX(Component.LEFT_ALIGNMENT);
        butceKutu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        JLabel lblButceBaslik = new JLabel("Bütçem");
        lblButceBaslik.setFont(YAZI);
        lblButceBaslik.setForeground(GRI);
        lblButceBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblButceDeger = new JLabel(String.format("%.2f TL", butce));
        lblButceDeger.setFont(new Font("Dialog", Font.BOLD, 17));
        lblButceDeger.setForeground(TURKUAZ);
        lblButceDeger.setAlignmentX(Component.LEFT_ALIGNMENT);

        butceKutu.add(lblButceBaslik);
        butceKutu.add(Box.createVerticalStrut(4));
        butceKutu.add(lblButceDeger);

        menu.add(baslik);
        menu.add(Box.createVerticalStrut(12));
        menu.add(btnUrunler);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnSepetim);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnSiparisGecmisi);
        menu.add(Box.createVerticalGlue());
        menu.add(butceKutu);
        return menu;
    }

    private JPanel katalogKartiniOlustur() {
        JPanel kart = yuvarlakKart(new BorderLayout(0, 14), 26, new EmptyBorder(20, 22, 20, 22));

        JPanel filtreBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtreBar.setOpaque(false);

        txtAra = new JTextField(15);
        txtAra.setFont(YAZI);
        txtAra.setPreferredSize(new Dimension(170, 36));
        txtAra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENAR, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        JButton btnAra = yuvarlakButon("Ara", 14, KALIN, MAVI, Color.WHITE, null);
        btnAra.setPreferredSize(new Dimension(74, 36));
        btnAra.addActionListener(e -> filtrele());

        cmbKategori = new JComboBox<>(new String[]{"Tümü", "Elektronik", "Moda", "Yaşam", "Aksesuar", "Mutfak"});
        cmbKategori.setFont(YAZI);
        cmbKategori.setPreferredSize(new Dimension(125, 36));
        cmbKategori.addActionListener(e -> filtrele());

        JButton btnArtan = yuvarlakButon("Ucuzdan Pahalıya", 14, KALIN, KUTU, KOYU, KENAR);
        btnArtan.setPreferredSize(new Dimension(148, 36));
        btnArtan.addActionListener(e -> tabloyuDoldur(txtAra.getText(), (String) cmbKategori.getSelectedItem(), 1));

        JButton btnAzalan = yuvarlakButon("Pahalıdan Ucuza", 14, KALIN, KUTU, KOYU, KENAR);
        btnAzalan.setPreferredSize(new Dimension(148, 36));
        btnAzalan.addActionListener(e -> tabloyuDoldur(txtAra.getText(), (String) cmbKategori.getSelectedItem(), -1));

        JLabel lblAra = new JLabel("Ad / ID:");
        lblAra.setFont(KALIN);
        lblAra.setForeground(KOYU);

        filtreBar.add(lblAra);
        filtreBar.add(txtAra);
        filtreBar.add(btnAra);
        filtreBar.add(cmbKategori);
        filtreBar.add(btnArtan);
        filtreBar.add(btnAzalan);

        String[] sutunlar = {"ID", "Ad", "Kategori", "Fiyat", "Stok", "Miktar"};
        tabloModeli = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablo = new JTable(tabloModeli);
        tablo.setRowHeight(34);
        tablo.setFont(YAZI);
        tablo.setForeground(KOYU);
        tablo.setGridColor(KENAR);
        tablo.setSelectionBackground(new Color(238, 242, 255));
        tablo.setSelectionForeground(KOYU);
        tablo.getTableHeader().setFont(KALIN);
        tablo.getTableHeader().setBackground(KUTU);
        tablo.getTableHeader().setForeground(KOYU);
        tablo.getSelectionModel().addListSelectionListener(e -> seciliSatirMiktariniGoster());

        DefaultTableCellRenderer hucreHizalama = new DefaultTableCellRenderer();
        hucreHizalama.setHorizontalAlignment(SwingConstants.CENTER);
        tablo.getColumnModel().getColumn(0).setCellRenderer(hucreHizalama);
        tablo.getColumnModel().getColumn(3).setCellRenderer(hucreHizalama);
        tablo.getColumnModel().getColumn(4).setCellRenderer(hucreHizalama);
        tablo.getColumnModel().getColumn(5).setCellRenderer(hucreHizalama);

        JScrollPane tabloScroll = new JScrollPane(tablo);
        tabloScroll.getViewport().setBackground(Color.WHITE);
        tabloScroll.setBorder(BorderFactory.createLineBorder(KENAR, 1));

        JPanel altBar = new JPanel(new BorderLayout(12, 0));
        altBar.setOpaque(false);

        lblDurum = new JLabel("Bir ürün seçip miktarını ayarlayabilirsin.");
        lblDurum.setFont(KALIN);
        lblDurum.setForeground(GRI);

        JPanel sagKontrol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sagKontrol.setOpaque(false);

        JButton btnEksilt = yuvarlakButon("-", 12, KALIN, KUTU, KOYU, KENAR);
        btnEksilt.setPreferredSize(new Dimension(34, 34));
        btnEksilt.addActionListener(e -> seciliUrunMiktarDegistir(-1));

        lblSeciliMiktar = new JLabel("1", SwingConstants.CENTER);
        lblSeciliMiktar.setFont(KALIN);
        lblSeciliMiktar.setForeground(KOYU);
        lblSeciliMiktar.setPreferredSize(new Dimension(28, 34));

        JButton btnArttir = yuvarlakButon("+", 12, KALIN, KUTU, KOYU, KENAR);
        btnArttir.setPreferredSize(new Dimension(34, 34));
        btnArttir.addActionListener(e -> seciliUrunMiktarDegistir(1));

        JButton btnSepeteEkle = yuvarlakButon("Sepete Ekle", 16, KALIN, TURKUAZ, Color.WHITE, null);
        btnSepeteEkle.setPreferredSize(new Dimension(136, 36));
        btnSepeteEkle.addActionListener(e -> sepeteEkle());

        sagKontrol.add(btnEksilt);
        sagKontrol.add(lblSeciliMiktar);
        sagKontrol.add(btnArttir);
        sagKontrol.add(btnSepeteEkle);

        altBar.add(lblDurum, BorderLayout.WEST);
        altBar.add(sagKontrol, BorderLayout.EAST);

        kart.add(filtreBar, BorderLayout.NORTH);
        kart.add(tabloScroll, BorderLayout.CENTER);
        kart.add(altBar, BorderLayout.SOUTH);
        return kart;
    }

    private JPanel siparisGecmisiKartiniOlustur() {
        JPanel kart = yuvarlakKart(new BorderLayout(0, 14), 26, new EmptyBorder(20, 22, 20, 22));

        JLabel baslik = new JLabel("Sipariş Geçmişim");
        baslik.setFont(new Font("Dialog", Font.BOLD, 20));
        baslik.setForeground(KOYU);

        String[] sutunlar = {"Sipariş No", "Müşteri", "Ürünler", "Toplam Tutar", "Durum"};
        gecmisModeli = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable gecmisTablo = new JTable(gecmisModeli);
        gecmisTablo.setRowHeight(34);
        gecmisTablo.setFont(YAZI);
        gecmisTablo.getTableHeader().setFont(KALIN);
        gecmisTablo.getTableHeader().setBackground(KUTU);

        JScrollPane scroll = new JScrollPane(gecmisTablo);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(KENAR, 1));

        kart.add(baslik, BorderLayout.NORTH);
        kart.add(scroll, BorderLayout.CENTER);
        return kart;
    }

    private void seciliSatirMiktariniGoster() {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            lblSeciliMiktar.setText("1");
            return;
        }
        int id = (int) tabloModeli.getValueAt(satir, 0);
        for (Object[] u : urunler) {
            if ((int) u[0] == id) {
                lblSeciliMiktar.setText(String.valueOf(u[5]));
                return;
            }
        }
    }

    private void seciliUrunMiktarDegistir(int degisim) {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            lblDurum.setForeground(KIRMIZI);
            lblDurum.setText("Önce tablodan bir ürün seç.");
            return;
        }
        int id = (int) tabloModeli.getValueAt(satir, 0);
        int stok = (int) tabloModeli.getValueAt(satir, 4);

        for (Object[] u : urunler) {
            if ((int) u[0] == id) {
                int yeni = (int) u[5] + degisim;
                if (yeni < 1) yeni = 1;
                if (yeni > stok) {
                    yeni = Math.max(1, stok);
                    lblDurum.setForeground(KIRMIZI);
                    lblDurum.setText("Stok sınırına ulaşıldı (Max: " + stok + ").");
                } else {
                    lblDurum.setForeground(GRI);
                    lblDurum.setText("Miktar güncellendi: " + yeni);
                }
                u[5] = yeni;
                tabloModeli.setValueAt(yeni, satir, 5);
                lblSeciliMiktar.setText(String.valueOf(yeni));
                break;
            }
        }
    }

    private void sekmeSec(String sekme) {
        kartDuzeni.show(icerikPaneli, sekme);

        btnUrunler.setBackground("URUNLER".equals(sekme) ? new Color(238, 242, 255) : KUTU);
        btnUrunler.setForeground("URUNLER".equals(sekme) ? MAVI : KOYU);

        btnSepetim.setBackground("SEPET".equals(sekme) ? new Color(240, 253, 250) : KUTU);
        btnSepetim.setForeground("SEPET".equals(sekme) ? TURKUAZ : KOYU);

        btnSiparisGecmisi.setBackground("GECMIS".equals(sekme) ? new Color(238, 242, 255) : KUTU);
        btnSiparisGecmisi.setForeground("GECMIS".equals(sekme) ? MAVI : KOYU);

        repaint();
    }

    private void filtrele() {
        tabloyuDoldur(txtAra.getText(), (String) cmbKategori.getSelectedItem(), 0);
    }

    private void tabloyuDoldur(String aranan, String kategori, int siralama) {
        String metin = (aranan == null) ? "" : aranan.trim().toLowerCase();

        Object[][] liste = new Object[urunler.length][6];
        for (int i = 0; i < urunler.length; i++) {
            System.arraycopy(urunler[i], 0, liste[i], 0, 6);
        }

        if (siralama != 0) {
            for (int i = 0; i < liste.length - 1; i++) {
                for (int j = 0; j < liste.length - 1 - i; j++) {
                    double f1 = (double) liste[j][3];
                    double f2 = (double) liste[j + 1][3];
                    boolean degis = (siralama == 1) ? (f1 > f2) : (f1 < f2);
                    if (degis) {
                        Object[] tmp = liste[j];
                        liste[j] = liste[j + 1];
                        liste[j + 1] = tmp;
                    }
                }
            }
        }

        tabloModeli.setRowCount(0);
        for (Object[] satir : liste) {
            String idStr = String.valueOf(satir[0]);
            String ad = String.valueOf(satir[1]).toLowerCase();
            String kat = String.valueOf(satir[2]);

            boolean katUygun = "Tümü".equals(kategori) || kat.equalsIgnoreCase(kategori);
            boolean araUygun = metin.isEmpty() || idStr.equals(metin) || ad.contains(metin);

            if (katUygun && araUygun) {
                tabloModeli.addRow(satir);
            }
        }
    }

    private void sepeteEkle() {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            JOptionPane.showMessageDialog(this, "Sepete eklemek için önce bir ürün seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tabloModeli.getValueAt(satir, 0);
        String ad = (String) tabloModeli.getValueAt(satir, 1);
        double fiyat = (double) tabloModeli.getValueAt(satir, 3);
        int stok = (int) tabloModeli.getValueAt(satir, 4);
        int adet = (int) tabloModeli.getValueAt(satir, 5);

        int sepettekiAdet = sepetPaneli.urunAdediGetir(id);
        if (stok == 0 || sepettekiAdet + adet > stok) {
            JOptionPane.showMessageDialog(this, "Stok yetersiz! En fazla " + stok + " adet eklenebilir.", "Stok Uyarısı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        sistemYoneticisi.urunAra(id);
        sepetPaneli.sepeteSatirEkle(id, ad, fiyat, adet, stok);
        lblDurum.setForeground(YESIL);
        lblDurum.setText("Sepete eklendi: " + ad + " (" + adet + " adet)");
    }

    private void giriseDonOnayiAc() {
        int secim = JOptionPane.showConfirmDialog(this, "Giriş ekranına dönmek istiyor musun?", "Girişe Dön", JOptionPane.YES_NO_OPTION);
        if (secim == JOptionPane.YES_OPTION) {
            sistemYoneticisi.sistemiKaydetVeKapat();
            new GirisEkrani().setVisible(true);
            dispose();
        }
    }

    static JPanel yuvarlakKart(LayoutManager layout, int yay, EmptyBorder bosluk) {
        JPanel p = (layout == null) ? new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                kutuCiz(g, getWidth(), getHeight(), yay, KART, KENAR);
                super.paintComponent(g);
            }
        } : new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                kutuCiz(g, getWidth(), getHeight(), yay, KART, KENAR);
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(bosluk);
        return p;
    }

    static JButton yuvarlakButon(String metin, int yay, Font font, Color arka, Color yazi, Color kenar) {
        JButton b = new JButton(metin) {
            @Override
            protected void paintComponent(Graphics g) {
                kutuCiz(g, getWidth(), getHeight(), yay, getBackground(), kenar);
                super.paintComponent(g);
            }
        };
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setFont(font);
        b.setBackground(arka);
        b.setForeground(yazi);
        return b;
    }

    private static void kutuCiz(Graphics g, int w, int h, int yay, Color dolgu, Color kenar) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(dolgu);
        g2.fillRoundRect(0, 0, w, h, yay, yay);
        if (kenar != null) {
            g2.setColor(kenar);
            g2.drawRoundRect(0, 0, w - 1, h - 1, yay, yay);
        }
        g2.dispose();
    }
}