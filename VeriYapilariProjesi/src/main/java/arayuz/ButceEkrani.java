package arayuz; // Arayüz katmanı; bütçe ve sanal kart işlemleri burada yönetilir

import javax.swing.*; // Swing panel, buton, metin kutusu ve düzen bileşenleri
import javax.swing.border.EmptyBorder; // Kart ve kutu iç boşlukları için
import java.awt.*; // Renk, yazı tipi, Graphics2D özel çizim ve degrade boyama

/**
 * NovaSepet - Bütçe ve Kart Yükleme Ekranı (ButceEkrani)
 *
 * EKİP İÇİN NOT (3. Aşama - VY-028 Bütçe Yönetimi):
 * - Kullanıcı buradan kayıtlı sanal kartını seçerek veya yeni kart bilgisi girerek mevcut bütçesine bakiye ekleyebilir.
 * - Hazır Java koleksiyonu (ArrayList, LinkedList vb.) kullanılmamış, sabit boyutlu paralel diziler tercih edilmiştir.
 * - Bakiye yüklendiğinde AnaEkran.butceGuncelle(...) çağrılarak sol menüdeki dairesel bütçe göstergesi ve
 *   SepetPaneli içindeki bütçe aşımı kontrolü anında güncellenir.
 */
public class ButceEkrani extends JPanel {

    // Koyu kömür ve elektrik lime (#9EF01A) cam arayüz renk sabitleri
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

    private final AnaEkran anaEkran;

    // Hazır koleksiyon kullanmadan kayıtlı kartları paralel dizilerde tutuyorum (en fazla 10 kart)
    private static final int MAKS_KART = 10;
    private final String[] kartEtiketleri = new String[MAKS_KART];
    private final String[] kartNumaralari = new String[MAKS_KART];
    private final String[] kartSahipleri = new String[MAKS_KART];
    private final String[] sonKullanmalar = new String[MAKS_KART];
    private int kartSayisi = 0;
    private int seciliKartIndeks = 0; // -1 ise "Yeni Kart Gir" modu aktiftir

    private JPanel kartGorselPaneli;
    private JPanel kayitliKartButonPaneli;
    private JPanel yeniKartFormPaneli;

    private JTextField txtKartSahibi;
    private JTextField txtKartNo;
    private JTextField txtSonKullanma;
    private JTextField txtCvv;
    private JTextField txtYuklenecekTutar;

    private JLabel lblMevcutButceGosterge;
    private JLabel lblDurumMesaji;

    public ButceEkrani(AnaEkran anaEkran) {
        this.anaEkran = anaEkran;

        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(18, 20, 18, 20));

        varsayilanKayitliKartlariYukle();
        ekraniKur();
        gorunumuGuncelle();
    }

    // Kullanıcının hemen test edebilmesi için örnek kayıtlı sanal kartları diziye ekler
    private void varsayilanKayitliKartlariYukle() {
        String sahip = (anaEkran != null) ? anaEkran.getKullaniciAdi().toUpperCase() : "FATİH";
        kayitliKartEkle("NovaCard Platin", "4543  ••••  ••••  1907", sahip, "09/29");
        kayitliKartEkle("Öğrenci Sanal Kart", "5218  ••••  ••••  4420", sahip, "11/28");
        seciliKartIndeks = 0;
    }

    private void kayitliKartEkle(String etiket, String no, String sahip, String skt) {
        if (kartSayisi >= MAKS_KART) {
            return;
        }
        kartEtiketleri[kartSayisi] = etiket;
        kartNumaralari[kartSayisi] = no;
        kartSahipleri[kartSayisi] = sahip;
        sonKullanmalar[kartSayisi] = skt;
        kartSayisi++;
    }

    private void ekraniKur() {
        // Üst başlık satırı
        JPanel ustBar = new JPanel(new BorderLayout());
        ustBar.setOpaque(false);

        JLabel baslik = new JLabel("💳  Bütçe & Sanal Kart Yönetimi");
        baslik.setFont(new Font("Dialog", Font.BOLD, 22));
        baslik.setForeground(METIN_BEYAZ);

        JButton btnKatalogaDon = AnaEkran.camButon("← Katalog", 12, KALIN, LIME_PARLAK, KUTU_KOYU, LIME_PARLAK);
        btnKatalogaDon.setPreferredSize(new Dimension(108, 32));
        if (anaEkran != null) {
            btnKatalogaDon.addActionListener(e -> anaEkran.ortaModDegistir("KATALOG"));
        }

        ustBar.add(baslik, BorderLayout.WEST);
        ustBar.add(btnKatalogaDon, BorderLayout.EAST);

        // Orta gövde: Üstte 3D/Cam Kart Görseli + Sağında Mevcut Bakiye Özeti, Altta Kart Seçimi ve Tutar Girişi
        JPanel icerik = new JPanel();
        icerik.setLayout(new BoxLayout(icerik, BoxLayout.Y_AXIS));
        icerik.setOpaque(false);

        JPanel ustKartVeBakiye = new JPanel(new GridLayout(1, 2, 16, 0));
        ustKartVeBakiye.setOpaque(false);
        ustKartVeBakiye.setMaximumSize(new Dimension(Integer.MAX_VALUE, 195));
        ustKartVeBakiye.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Sol: Graphics2D ile çizilmiş banka/kredi kartı görünümü
        kartGorselPaneli = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Koyu kömürden koyu zeytin/lime tonuna yumuşak kart zemini
                GradientPaint gp = new GradientPaint(0, 0, new Color(22, 27, 24), w, h, new Color(36, 48, 22));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, w, h, 24, 24);

                // Kart üzerinde dekoratif ışık halkaları
                g2.setColor(new Color(158, 240, 26, 28));
                g2.fillOval(w - 130, -30, 170, 170);
                g2.setColor(new Color(158, 240, 26, 16));
                g2.fillOval(w - 90, 60, 140, 140);

                // İnce elektrik lime dış çerçeve
                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(new Color(158, 240, 26, 140));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 24, 24);

                // EMV Çip çizimi
                g2.setColor(LIME_PARLAK);
                g2.fillRoundRect(24, 52, 38, 28, 8, 8);
                g2.setColor(KUTU_KOYU);
                g2.drawLine(24, 62, 62, 62);
                g2.drawLine(24, 70, 62, 70);
                g2.drawLine(43, 52, 43, 80);

                // Kart tipi / marka başlığı
                String kartBaslik = (seciliKartIndeks >= 0 && seciliKartIndeks < kartSayisi)
                        ? kartEtiketleri[seciliKartIndeks]
                        : "YENİ SANAL KART";
                g2.setFont(new Font("Dialog", Font.BOLD, 14));
                g2.setColor(LIME_PARLAK);
                g2.drawString(kartBaslik, 24, 32);

                g2.setFont(new Font("Dialog", Font.BOLD, 13));
                g2.setColor(METIN_BEYAZ);
                g2.drawString("NOVA PAY", w - 96, 32);

                // Kart numarası
                String gosterilenNo = aktifKartNumarasiniGetir();
                g2.setFont(new Font("Monospaced", Font.BOLD, 18));
                g2.setColor(METIN_BEYAZ);
                g2.drawString(gosterilenNo, 24, 118);

                // Alt bilgi: Kart Sahibi ve Son Kullanma Tarihi
                g2.setFont(new Font("Dialog", Font.PLAIN, 10));
                g2.setColor(METIN_GRI);
                g2.drawString("KART SAHİBİ", 24, 148);
                g2.drawString("SON KULLANMA", w - 115, 148);

                g2.setFont(new Font("Dialog", Font.BOLD, 13));
                g2.setColor(METIN_BEYAZ);
                g2.drawString(aktifKartSahibiniGetir(), 24, 168);
                g2.drawString(aktifSonKullanmayiGetir(), w - 115, 168);

                g2.dispose();
            }
        };
        kartGorselPaneli.setOpaque(false);

        // Sağ: Mevcut Bütçe ve Hızlı Tutar Ekleme Kutusu
        JPanel bakiyeKutusu = AnaEkran.camKart(null, 22, new EmptyBorder(18, 20, 18, 20));
        bakiyeKutusu.setLayout(new BoxLayout(bakiyeKutusu, BoxLayout.Y_AXIS));

        JLabel lblBakiyeBaslik = new JLabel("Aktif Kullanılabilir Bütçe");
        lblBakiyeBaslik.setFont(YAZI);
        lblBakiyeBaslik.setForeground(METIN_GRI);
        lblBakiyeBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblMevcutButceGosterge = new JLabel("5000.00 TL");
        lblMevcutButceGosterge.setFont(new Font("Dialog", Font.BOLD, 28));
        lblMevcutButceGosterge.setForeground(LIME_PARLAK);
        lblMevcutButceGosterge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblHizliBaslik = new JLabel("Hızlı Tutar Seç:");
        lblHizliBaslik.setFont(new Font("Dialog", Font.BOLD, 12));
        lblHizliBaslik.setForeground(METIN_GRI);
        lblHizliBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel hizliButonlar = new JPanel(new GridLayout(1, 3, 8, 0));
        hizliButonlar.setOpaque(false);
        hizliButonlar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        hizliButonlar.setAlignmentX(Component.LEFT_ALIGNMENT);

        int[] hizliTutarlar = {500, 1000, 2500};
        for (int tutar : hizliTutarlar) {
            JButton btnHizli = AnaEkran.camButon("+" + tutar + " TL", 12, KALIN, KUTU_KOYU, LIME_PARLAK, CAM_KENAR);
            btnHizli.addActionListener(e -> {
                txtYuklenecekTutar.setText(String.valueOf(tutar));
            });
            hizliButonlar.add(btnHizli);
        }

        bakiyeKutusu.add(lblBakiyeBaslik);
        bakiyeKutusu.add(Box.createVerticalStrut(4));
        bakiyeKutusu.add(lblMevcutButceGosterge);
        bakiyeKutusu.add(Box.createVerticalGlue());
        bakiyeKutusu.add(lblHizliBaslik);
        bakiyeKutusu.add(Box.createVerticalStrut(6));
        bakiyeKutusu.add(hizliButonlar);

        ustKartVeBakiye.add(kartGorselPaneli);
        ustKartVeBakiye.add(bakiyeKutusu);

        // Kart Seçim Barı (Kayıtlı Kartlar + Yeni Kart Gir)
        JPanel kartSecimKutusu = AnaEkran.camKart(new BorderLayout(0, 10), 20, new EmptyBorder(14, 16, 14, 16));
        kartSecimKutusu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        kartSecimKutusu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKartSec = new JLabel("Ödeme Kaynağı Seçin (Kayıtlı Kartlar veya Yeni Kart)");
        lblKartSec.setFont(KALIN);
        lblKartSec.setForeground(METIN_BEYAZ);

        kayitliKartButonPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kayitliKartButonPaneli.setOpaque(false);

        kartSecimKutusu.add(lblKartSec, BorderLayout.NORTH);
        kartSecimKutusu.add(kayitliKartButonPaneli, BorderLayout.CENTER);

        // Yeni Kart Bilgisi Giriş Formu (Sadece "Yeni Kart Gir" seçiliyken görünür)
        yeniKartFormPaneli = AnaEkran.camKart(new GridLayout(2, 2, 12, 10), 20, new EmptyBorder(14, 16, 14, 16));
        yeniKartFormPaneli.setMaximumSize(new Dimension(Integer.MAX_VALUE, 126));
        yeniKartFormPaneli.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtKartSahibi = koyuGirisKutusu("Kart Üzerindeki İsim (Örn: Fatih)");
        txtKartNo = koyuGirisKutusu("Kart Numarası (16 Hane)");
        txtSonKullanma = koyuGirisKutusu("Son Kullanma (AA/YY)");
        txtCvv = koyuGirisKutusu("CVV (3 Hane)");

        yeniKartFormPaneli.add(etiketliAlan("Kart Sahibi", txtKartSahibi));
        yeniKartFormPaneli.add(etiketliAlan("Kart Numarası", txtKartNo));
        yeniKartFormPaneli.add(etiketliAlan("Son Kullanma (AA/YY)", txtSonKullanma));
        yeniKartFormPaneli.add(etiketliAlan("Güvenlik Kodu (CVV)", txtCvv));

        // Tutar Girişi ve Bütçeye Aktar Butonu
        JPanel yuklemeKutusu = AnaEkran.camKart(new BorderLayout(12, 0), 20, new EmptyBorder(14, 16, 14, 16));
        yuklemeKutusu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        yuklemeKutusu.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtYuklenecekTutar = koyuGirisKutusu("Eklenecek tutar (TL)");
        txtYuklenecekTutar.setFont(new Font("Dialog", Font.BOLD, 15));

        JButton btnBakiyeYukle = AnaEkran.degradeButon("Karttan Bütçeye Aktar", 14, new Font("Dialog", Font.BOLD, 14), LIME_KOYU, LIME_PARLAK);
        btnBakiyeYukle.setForeground(KUTU_KOYU);
        btnBakiyeYukle.setPreferredSize(new Dimension(210, 42));
        btnBakiyeYukle.addActionListener(e -> karttanButceYukle());

        yuklemeKutusu.add(txtYuklenecekTutar, BorderLayout.CENTER);
        yuklemeKutusu.add(btnBakiyeYukle, BorderLayout.EAST);

        lblDurumMesaji = new JLabel("Kayıtlı kartını seçip veya yeni kart bilgisi girip bütçene bakiye yükleyebilirsin.");
        lblDurumMesaji.setFont(KALIN);
        lblDurumMesaji.setForeground(METIN_GRI);
        lblDurumMesaji.setAlignmentX(Component.LEFT_ALIGNMENT);

        icerik.add(ustKartVeBakiye);
        icerik.add(Box.createVerticalStrut(12));
        icerik.add(kartSecimKutusu);
        icerik.add(Box.createVerticalStrut(12));
        icerik.add(yeniKartFormPaneli);
        icerik.add(Box.createVerticalStrut(12));
        icerik.add(yuklemeKutusu);
        icerik.add(Box.createVerticalStrut(10));
        icerik.add(lblDurumMesaji);

        add(ustBar, BorderLayout.NORTH);
        add(icerik, BorderLayout.CENTER);
    }

    // Seçili karta göre buton vurgularını, kart görselini ve form görünürlüğünü yeniler
    public void gorunumuGuncelle() {
        if (anaEkran != null && lblMevcutButceGosterge != null) {
            lblMevcutButceGosterge.setText(String.format("%.2f TL", anaEkran.getButce()));
        }

        if (kayitliKartButonPaneli != null) {
            kayitliKartButonPaneli.removeAll();
            for (int i = 0; i < kartSayisi; i++) {
                final int idx = i;
                boolean secili = (seciliKartIndeks == i);
                String sonDort = kartNumaralari[i].length() >= 4
                        ? kartNumaralari[i].substring(kartNumaralari[i].length() - 4)
                        : kartNumaralari[i];
                JButton btnKart = AnaEkran.camButon(
                        kartEtiketleri[i] + " (*" + sonDort + ")",
                        12,
                        KALIN,
                        secili ? LIME_DOLGU : KUTU_KOYU,
                        secili ? LIME_PARLAK : METIN_BEYAZ,
                        secili ? LIME_PARLAK : CAM_KENAR
                );
                btnKart.setPreferredSize(new Dimension(195, 34));
                btnKart.addActionListener(e -> {
                    seciliKartIndeks = idx;
                    gorunumuGuncelle();
                });
                kayitliKartButonPaneli.add(btnKart);
            }

            boolean yeniKartModu = (seciliKartIndeks == -1);
            JButton btnYeniKart = AnaEkran.camButon(
                    "+ Yeni Kart Gir",
                    12,
                    KALIN,
                    yeniKartModu ? LIME_DOLGU : KUTU_KOYU,
                    yeniKartModu ? LIME_PARLAK : METIN_GRI,
                    yeniKartModu ? LIME_PARLAK : CAM_KENAR
            );
            btnYeniKart.setPreferredSize(new Dimension(145, 34));
            btnYeniKart.addActionListener(e -> {
                seciliKartIndeks = -1;
                gorunumuGuncelle();
            });
            kayitliKartButonPaneli.add(btnYeniKart);

            kayitliKartButonPaneli.revalidate();
            kayitliKartButonPaneli.repaint();
        }

        if (yeniKartFormPaneli != null) {
            yeniKartFormPaneli.setVisible(seciliKartIndeks == -1);
        }

        if (kartGorselPaneli != null) {
            kartGorselPaneli.repaint();
        }
    }

    // Seçili kayıtlı kartı veya yeni girilen kart bilgilerini doğrulayıp tutarı bütçeye ekler
    private void karttanButceYukle() {
        if (anaEkran == null) {
            return;
        }

        double eklenecekTutar;
        try {
            eklenecekTutar = Double.parseDouble(txtYuklenecekTutar.getText().trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            lblDurumMesaji.setForeground(HATA_KIRMIZI);
            lblDurumMesaji.setText("Lütfen yüklenecek geçerli bir tutar girin.");
            return;
        }

        if (eklenecekTutar <= 0.0) {
            lblDurumMesaji.setForeground(HATA_KIRMIZI);
            lblDurumMesaji.setText("Yüklenecek tutar 0 TL'den büyük olmalıdır.");
            return;
        }

        // Yeni kart giriliyorsa temel alan doğrulaması yapıp kartı kayıtlı kartlara da ekliyorum
        if (seciliKartIndeks == -1) {
            String sahip = txtKartSahibi.getText().trim();
            String hamNo = txtKartNo.getText().replaceAll("\\s+", "");
            String skt = txtSonKullanma.getText().trim();
            String cvv = txtCvv.getText().trim();

            if (sahip.isEmpty() || hamNo.length() < 12 || skt.isEmpty() || cvv.length() < 3) {
                lblDurumMesaji.setForeground(HATA_KIRMIZI);
                lblDurumMesaji.setText("Yeni kart bilgilerini (İsim, Kart No, AA/YY, CVV) eksiksiz girin.");
                return;
            }

            String sonDort = hamNo.substring(hamNo.length() - 4);
            String maskeliNo = hamNo.substring(0, 4) + "  ••••  ••••  " + sonDort;
            kayitliKartEkle("Kayıtlı Kart", maskeliNo, sahip.toUpperCase(), skt);
            seciliKartIndeks = kartSayisi - 1;
        }

        double yeniButce = anaEkran.getButce() + eklenecekTutar;
        anaEkran.butceGuncelle(yeniButce);
        txtYuklenecekTutar.setText("");

        lblDurumMesaji.setForeground(BASARI_YESIL);
        lblDurumMesaji.setText(String.format("İşlem başarılı! Karttan %.2f TL çekildi. Güncel bütçe: %.2f TL", eklenecekTutar, yeniButce));
        gorunumuGuncelle();
    }

    private String aktifKartNumarasiniGetir() {
        if (seciliKartIndeks >= 0 && seciliKartIndeks < kartSayisi) {
            return kartNumaralari[seciliKartIndeks];
        }
        String girilen = (txtKartNo != null) ? txtKartNo.getText().trim() : "";
        return girilen.isEmpty() ? "••••  ••••  ••••  ••••" : girilen;
    }

    private String aktifKartSahibiniGetir() {
        if (seciliKartIndeks >= 0 && seciliKartIndeks < kartSayisi) {
            return kartSahipleri[seciliKartIndeks];
        }
        String girilen = (txtKartSahibi != null) ? txtKartSahibi.getText().trim().toUpperCase() : "";
        return girilen.isEmpty() ? "KART SAHİBİ" : girilen;
    }

    private String aktifSonKullanmayiGetir() {
        if (seciliKartIndeks >= 0 && seciliKartIndeks < kartSayisi) {
            return sonKullanmalar[seciliKartIndeks];
        }
        String girilen = (txtSonKullanma != null) ? txtSonKullanma.getText().trim() : "";
        return girilen.isEmpty() ? "AA/YY" : girilen;
    }

    private JPanel etiketliAlan(String baslik, JTextField alan) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel lbl = new JLabel(baslik);
        lbl.setFont(new Font("Dialog", Font.BOLD, 11));
        lbl.setForeground(METIN_GRI);
        p.add(lbl, BorderLayout.NORTH);
        p.add(alan, BorderLayout.CENTER);
        return p;
    }

    private JTextField koyuGirisKutusu(String ipucu) {
        JTextField alan = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(KUTU_KOYU);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(CAM_KENAR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D gText = (Graphics2D) g.create();
                    gText.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    gText.setFont(getFont());
                    gText.setColor(new Color(107, 114, 128));
                    FontMetrics fm = gText.getFontMetrics();
                    int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                    gText.drawString(ipucu, 12, y);
                    gText.dispose();
                }
            }
        };
        alan.setOpaque(false);
        alan.setFont(YAZI);
        alan.setForeground(METIN_BEYAZ);
        alan.setCaretColor(LIME_PARLAK);
        alan.setBorder(new EmptyBorder(6, 12, 6, 12));
        return alan;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(CAM_KART);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
        g2.setColor(CAM_KENAR);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
        g2.dispose();
        super.paintComponent(g);
    }
}