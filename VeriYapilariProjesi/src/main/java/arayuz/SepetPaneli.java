package arayuz; // Sepet paneli arayuz paketi altında yer alır

import varliklar.Kupon; // İndirim ve minimum tutar kurallarını içeren varlık sınıfı
import varliklar.SepetElemani; // Sepetteki her kalemin ürün ve adet bilgisini tutar
import varliklar.Urun; // Stok ve birim fiyat bilgisi için kullanılan sınıf
import veriyapilari.Sepet; // Çift yönlü bağlı liste tabanlı özel sepet veri yapısı

import javax.swing.*; // Swing panel, buton, etiket ve kaydırma bileşenleri
import javax.swing.border.EmptyBorder; // Kart ve panel iç boşlukları için
import java.awt.*; // Renk, yazı tipi ve yerleşim sınıfları

/**
 * NovaSepet - Sepet Paneli (SepetPaneli)
 * İki farklı görünüm modunu destekler:
 * 1) ORTA_DETAY: Malzemeler, fiyatları, -/+/x butonları ve yalnızca Toplam görünür (kupon ve onay yok).
 * 2) SAG_OZET: Ürün adı ve fiyatı listelenir (-/+/x yok), kupon giriş/kartları, indirim, toplam,
 *    Undo / Geri Al ve Siparişi Tamamla butonları yer alır.
 */
public class SepetPaneli extends JPanel {

    public enum Tip {
        ORTA_DETAY,
        SAG_OZET
    }

    private static final Color CAM_KART = new Color(24, 33, 56, 195);
    private static final Color CAM_KENAR = new Color(255, 255, 255, 28);
    private static final Color KUTU_KOYU = new Color(15, 23, 42, 200);

    private static final Color METIN_BEYAZ = new Color(243, 244, 246);
    private static final Color METIN_GRI = new Color(156, 163, 175);
    private static final Color NEON_MOR = new Color(139, 92, 246);
    private static final Color NEON_MAVI = new Color(59, 130, 246);
    private static final Color NEON_CYAN = new Color(6, 182, 212);
    private static final Color HATA_KIRMIZI = new Color(244, 63, 94);
    private static final Color BASARI_YESIL = new Color(52, 211, 153);

    private static final Font YAZI = new Font("Dialog", Font.PLAIN, 12);
    private static final Font KALIN = new Font("Dialog", Font.BOLD, 12);

    private final AnaEkran anaEkran;
    private final Tip tip;
    private final Sepet sepet = new Sepet();
    private SepetPaneli esPanel; // Ortadaki ve sağdaki panelin ortak sepet durumunu yansıtması için

    // Tanımlı kuponlar (kod, indirim oranı, minimum tutar)
    private final Kupon[] tanimliKuponlar = {
            new Kupon("SEPET10", 0.10, 500.0),
            new Kupon("INDIRIM20", 0.20, 1500.0)
    };

    // Hazır Stack/ArrayList kullanmadan geri alma (Undo) adımlarını tutan diziler
    private final int[] undoUrunId = new int[128];
    private final int[] undoOncekiAdet = new int[128];
    private int undoSayac = 0;

    private final JPanel listeKutusu;
    private JTextField txtKupon;
    private JLabel lblIndirim;
    private final JLabel lblToplam;
    private JLabel lblBilgi;

    public SepetPaneli(AnaEkran anaEkran) {
        this(anaEkran, Tip.SAG_OZET);
    }

    public SepetPaneli(AnaEkran anaEkran, Tip tip) {
        this.anaEkran = anaEkran;
        this.tip = tip;

        setOpaque(false);
        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel ustBar = new JPanel(new BorderLayout());
        ustBar.setOpaque(false);

        boolean ortaDetay = (tip == Tip.ORTA_DETAY);
        JLabel baslik = new JLabel(ortaDetay ? "🛒  Sepetim — Detaylı Görünüm" : "🛒  Sepetim");
        baslik.setFont(new Font("Dialog", Font.BOLD, ortaDetay ? 20 : 18));
        baslik.setForeground(METIN_BEYAZ);
        ustBar.add(baslik, BorderLayout.WEST);

        if (ortaDetay && anaEkran != null) {
            JButton btnKatalogaDon = AnaEkran.camButon("← Katalog", 12, KALIN, KUTU_KOYU, NEON_CYAN, CAM_KENAR);
            btnKatalogaDon.setPreferredSize(new Dimension(100, 30));
            btnKatalogaDon.addActionListener(e -> anaEkran.ortaModDegistir("KATALOG"));
            ustBar.add(btnKatalogaDon, BorderLayout.EAST);
        }

        listeKutusu = new JPanel();
        listeKutusu.setLayout(new BoxLayout(listeKutusu, BoxLayout.Y_AXIS));
        listeKutusu.setOpaque(false);

        JScrollPane scroll = new JScrollPane(listeKutusu);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        JPanel altPanel = new JPanel();
        altPanel.setLayout(new BoxLayout(altPanel, BoxLayout.Y_AXIS));
        altPanel.setOpaque(false);

        lblToplam = new JLabel("0.00 TL");
        lblToplam.setFont(new Font("Dialog", Font.BOLD, 16));
        lblToplam.setForeground(METIN_BEYAZ);

        if (ortaDetay) {
            // Ortadaki sepet detay görünümünde kupon ve onay butonu yok; yalnızca Toplam gösterilir
            JPanel toplamSatiri = new JPanel(new BorderLayout());
            toplamSatiri.setOpaque(false);
            toplamSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            toplamSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblTopBaslik = new JLabel("Toplam:");
            lblTopBaslik.setFont(new Font("Dialog", Font.BOLD, 16));
            lblTopBaslik.setForeground(METIN_BEYAZ);

            toplamSatiri.add(lblTopBaslik, BorderLayout.WEST);
            toplamSatiri.add(lblToplam, BorderLayout.EAST);
            altPanel.add(toplamSatiri);
        } else {
            // Sağ panelde kupon girişi, kupon kartları, indirim, toplam, Undo ve Siparişi Tamamla yer alır
            JPanel kuponSatiri = new JPanel(new BorderLayout(6, 0));
            kuponSatiri.setOpaque(false);
            kuponSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            kuponSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

            txtKupon = new JTextField() {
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
                }
            };
            txtKupon.setOpaque(false);
            txtKupon.setFont(KALIN);
            txtKupon.setForeground(NEON_CYAN);
            txtKupon.setCaretColor(METIN_BEYAZ);
            txtKupon.setBorder(new EmptyBorder(4, 10, 4, 10));

            JButton btnKupon = AnaEkran.camButon("Uygula", 14, KALIN, new Color(139, 92, 246, 55), METIN_BEYAZ, NEON_MOR);
            btnKupon.setPreferredSize(new Dimension(78, 32));
            btnKupon.addActionListener(e -> kuponUygula());

            kuponSatiri.add(txtKupon, BorderLayout.CENTER);
            kuponSatiri.add(btnKupon, BorderLayout.EAST);

            JPanel kuponKartlari = new JPanel(new GridLayout(1, 2, 6, 0));
            kuponKartlari.setOpaque(false);
            kuponKartlari.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            kuponKartlari.setAlignmentX(Component.LEFT_ALIGNMENT);

            JButton btnKupon1 = AnaEkran.camButon("SEPET10 (-%10)", 10, new Font("Dialog", Font.BOLD, 11), KUTU_KOYU, NEON_CYAN, CAM_KENAR);
            btnKupon1.addActionListener(e -> {
                txtKupon.setText("SEPET10");
                kuponUygula();
            });

            JButton btnKupon2 = AnaEkran.camButon("INDIRIM20 (-%20)", 10, new Font("Dialog", Font.BOLD, 11), KUTU_KOYU, NEON_MOR, CAM_KENAR);
            btnKupon2.addActionListener(e -> {
                txtKupon.setText("INDIRIM20");
                kuponUygula();
            });

            kuponKartlari.add(btnKupon1);
            kuponKartlari.add(btnKupon2);

            JPanel indirimSatiri = new JPanel(new BorderLayout());
            indirimSatiri.setOpaque(false);
            indirimSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
            indirimSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblIndBaslik = new JLabel("İndirim:");
            lblIndBaslik.setFont(YAZI);
            lblIndBaslik.setForeground(METIN_GRI);

            lblIndirim = new JLabel("0.00 TL");
            lblIndirim.setFont(KALIN);
            lblIndirim.setForeground(NEON_CYAN);

            indirimSatiri.add(lblIndBaslik, BorderLayout.WEST);
            indirimSatiri.add(lblIndirim, BorderLayout.EAST);

            JPanel toplamSatiri = new JPanel(new BorderLayout());
            toplamSatiri.setOpaque(false);
            toplamSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
            toplamSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblTopBaslik = new JLabel("Toplam:");
            lblTopBaslik.setFont(new Font("Dialog", Font.BOLD, 15));
            lblTopBaslik.setForeground(METIN_BEYAZ);

            toplamSatiri.add(lblTopBaslik, BorderLayout.WEST);
            toplamSatiri.add(lblToplam, BorderLayout.EAST);

            lblBilgi = new JLabel(" ");
            lblBilgi.setFont(new Font("Dialog", Font.BOLD, 11));
            lblBilgi.setForeground(BASARI_YESIL);
            lblBilgi.setAlignmentX(Component.LEFT_ALIGNMENT);

            JButton btnUndo = AnaEkran.camButon("↩ Undo / Geri Al", 14, KALIN, KUTU_KOYU, METIN_BEYAZ, CAM_KENAR);
            btnUndo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            btnUndo.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnUndo.addActionListener(e -> sonIslemiGeriAl());

            JButton btnTamamla = AnaEkran.degradeButon("Siparişi Tamamla", 16, new Font("Dialog", Font.BOLD, 13), NEON_CYAN, NEON_MOR);
            btnTamamla.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            btnTamamla.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnTamamla.addActionListener(e -> siparisiTamamla());

            altPanel.add(kuponSatiri);
            altPanel.add(Box.createVerticalStrut(6));
            altPanel.add(kuponKartlari);
            altPanel.add(Box.createVerticalStrut(10));
            altPanel.add(indirimSatiri);
            altPanel.add(Box.createVerticalStrut(4));
            altPanel.add(toplamSatiri);
            altPanel.add(Box.createVerticalStrut(6));
            altPanel.add(lblBilgi);
            altPanel.add(Box.createVerticalStrut(6));
            altPanel.add(btnUndo);
            altPanel.add(Box.createVerticalStrut(8));
            altPanel.add(btnTamamla);
        }

        add(ustBar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(altPanel, BorderLayout.SOUTH);

        gorunumuYenile();
    }

    public void setEsPanel(SepetPaneli esPanel) {
        this.esPanel = esPanel;
    }

    public Sepet getSepet() {
        return sepet;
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

    public boolean urunSepeteEkle(Urun urun, int adet) {
        if (urun == null || adet <= 0) {
            return false;
        }
        int oncekiAdet = sepettekiUrunAdediniBul(urun.getId());
        boolean basarili = sepet.sepeteEkle(urun, adet);
        if (basarili) {
            undoKaydet(urun.getId(), oncekiAdet);
            gorunumuYenile();
            if (esPanel != null) {
                esPanel.gorunumuYenile();
            }
        }
        return basarili;
    }

    public void gorunumuYenile() {
        Sepet kaynakSepet = (tip == Tip.ORTA_DETAY && esPanel != null) ? esPanel.getSepet() : sepet;
        listeKutusu.removeAll();
        SepetElemani[] elemanlar = kaynakSepet.sepetElemanlariDizisi();
        int toplamAdet = 0;

        for (SepetElemani ele : elemanlar) {
            if (ele == null || ele.getUrun() == null) {
                continue;
            }
            toplamAdet += ele.getAdet();
            listeKutusu.add(sepetKartiniOlustur(ele));
            listeKutusu.add(Box.createVerticalStrut(8));
        }

        if (elemanlar.length == 0) {
            JLabel bosLbl = new JLabel("Sepetiniz şu anda boş.", SwingConstants.CENTER);
            bosLbl.setFont(YAZI);
            bosLbl.setForeground(METIN_GRI);
            bosLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            listeKutusu.add(bosLbl);
        }

        double hamToplam = kaynakSepet.toplamTutar();
        double indirimliToplam = kaynakSepet.indirimliToplamTutar();
        double indirimFarki = Math.max(0.0, hamToplam - indirimliToplam);

        if (lblIndirim != null) {
            lblIndirim.setText(indirimFarki > 0 ? String.format("-%.2f TL", indirimFarki) : "0.00 TL");
        }
        lblToplam.setText(String.format("%.2f TL", indirimliToplam));

        if (anaEkran != null && tip == Tip.SAG_OZET) {
            anaEkran.sepetSayisiniGuncelle(toplamAdet);
        }

        listeKutusu.revalidate();
        listeKutusu.repaint();
    }

    private Sepet aktifSepetNesnesiniAl() {
        return (tip == Tip.ORTA_DETAY && esPanel != null) ? esPanel.getSepet() : sepet;
    }

    private JPanel sepetKartiniOlustur(SepetElemani ele) {
        Urun u = ele.getUrun();
        JPanel kart = new JPanel(new BorderLayout(8, 4)) {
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
        kart.setOpaque(false);
        kart.setBorder(new EmptyBorder(10, 12, 10, 12));
        kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        kart.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel sol = new JPanel();
        sol.setLayout(new BoxLayout(sol, BoxLayout.Y_AXIS));
        sol.setOpaque(false);

        JLabel adLbl = new JLabel(u.getAd());
        adLbl.setFont(KALIN);
        adLbl.setForeground(METIN_BEYAZ);

        // Sağ panelde adet bilgisi de okunabilsin diye birim/satır tutarını net gösterir
        String tutarMetni = (tip == Tip.ORTA_DETAY)
                ? String.format("%.2f TL", ele.araToplamHesapla())
                : String.format("%.2f TL  (x%d)", ele.araToplamHesapla(), ele.getAdet());
        JLabel fiyatLbl = new JLabel(tutarMetni);
        fiyatLbl.setFont(KALIN);
        fiyatLbl.setForeground(NEON_CYAN);

        sol.add(adLbl);
        sol.add(Box.createVerticalStrut(3));
        sol.add(fiyatLbl);

        kart.add(sol, BorderLayout.CENTER);

        // Ekleme/çıkarma (-, +, x) yalnızca ortadaki detay görünümünde bulunur; sağ panelde yoktur
        if (tip == Tip.ORTA_DETAY) {
            JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 4));
            sag.setOpaque(false);

            JButton btnEksi = AnaEkran.camButon("-", 10, KALIN, CAM_KART, METIN_BEYAZ, CAM_KENAR);
            btnEksi.setPreferredSize(new Dimension(24, 24));
            btnEksi.addActionListener(e -> adetGuncelle(u.getId(), ele.getAdet(), ele.getAdet() - 1));

            JLabel adetLbl = new JLabel(String.valueOf(ele.getAdet()), SwingConstants.CENTER);
            adetLbl.setFont(KALIN);
            adetLbl.setForeground(METIN_BEYAZ);
            adetLbl.setPreferredSize(new Dimension(20, 24));

            JButton btnArti = AnaEkran.camButon("+", 10, KALIN, CAM_KART, METIN_BEYAZ, CAM_KENAR);
            btnArti.setPreferredSize(new Dimension(24, 24));
            btnArti.addActionListener(e -> {
                if (ele.getAdet() + 1 > u.getStok()) {
                    if (esPanel != null && esPanel.lblBilgi != null) {
                        esPanel.lblBilgi.setForeground(HATA_KIRMIZI);
                        esPanel.lblBilgi.setText("Stok sınırına ulaşıldı (Max: " + u.getStok() + ").");
                    }
                    return;
                }
                adetGuncelle(u.getId(), ele.getAdet(), ele.getAdet() + 1);
            });

            JButton btnSil = AnaEkran.camButon("×", 10, KALIN, CAM_KART, HATA_KIRMIZI, CAM_KENAR);
            btnSil.setPreferredSize(new Dimension(24, 24));
            btnSil.addActionListener(e -> {
                Sepet hedef = aktifSepetNesnesiniAl();
                if (hedef.sepettenCikar(u.getId())) {
                    undoKaydet(u.getId(), ele.getAdet());
                    panelleriYenile();
                }
            });

            sag.add(btnEksi);
            sag.add(adetLbl);
            sag.add(btnArti);
            sag.add(btnSil);
            kart.add(sag, BorderLayout.EAST);
        }

        return kart;
    }

    private void adetGuncelle(int urunId, int eskiAdet, int yeniAdet) {
        Sepet hedef = aktifSepetNesnesiniAl();
        if (hedef.adetGuncelle(urunId, yeniAdet)) {
            undoKaydet(urunId, eskiAdet);
            panelleriYenile();
        }
    }

    private int sepettekiUrunAdediniBul(int urunId) {
        SepetElemani[] elemanlar = aktifSepetNesnesiniAl().sepetElemanlariDizisi();
        for (SepetElemani ele : elemanlar) {
            if (ele != null && ele.getUrun() != null && ele.getUrun().getId() == urunId) {
                return ele.getAdet();
            }
        }
        return 0;
    }

    private void undoKaydet(int urunId, int oncekiAdet) {
        if (undoSayac >= undoUrunId.length) {
            for (int i = 1; i < undoUrunId.length; i++) {
                undoUrunId[i - 1] = undoUrunId[i];
                undoOncekiAdet[i - 1] = undoOncekiAdet[i];
            }
            undoSayac = undoUrunId.length - 1;
        }
        undoUrunId[undoSayac] = urunId;
        undoOncekiAdet[undoSayac] = oncekiAdet;
        undoSayac++;
    }

    private void sonIslemiGeriAl() {
        if (undoSayac <= 0) {
            if (lblBilgi != null) {
                lblBilgi.setForeground(METIN_GRI);
                lblBilgi.setText("Geri alınacak işlem yok.");
            }
            return;
        }

        Sepet hedef = aktifSepetNesnesiniAl();
        undoSayac--;
        int urunId = undoUrunId[undoSayac];
        int oncekiAdet = undoOncekiAdet[undoSayac];

        if (oncekiAdet <= 0) {
            hedef.sepettenCikarIc(urunId, false);
        } else {
            Urun urun = (anaEkran != null) ? anaEkran.getSistemYoneticisi().urunAra(urunId) : null;
            int mevcutAdet = sepettekiUrunAdediniBul(urunId);
            if (mevcutAdet == 0 && urun != null) {
                hedef.sepeteEkleIc(urun, oncekiAdet, false);
            } else {
                hedef.adetGuncelleIc(urunId, oncekiAdet, false);
            }
        }

        if (lblBilgi != null) {
            lblBilgi.setForeground(NEON_CYAN);
            lblBilgi.setText("Son işlem geri alındı.");
        }
        panelleriYenile();
    }

    private void kuponUygula() {
        if (txtKupon == null || lblBilgi == null) {
            return;
        }
        String girilenKod = txtKupon.getText().trim().toUpperCase();
        if (girilenKod.isEmpty()) {
            lblBilgi.setForeground(HATA_KIRMIZI);
            lblBilgi.setText("Kupon kodu gir.");
            return;
        }

        Kupon secilen = null;
        for (Kupon k : tanimliKuponlar) {
            if (k != null && k.getKod().equalsIgnoreCase(girilenKod)) {
                secilen = k;
                break;
            }
        }

        if (secilen == null) {
            lblBilgi.setForeground(HATA_KIRMIZI);
            lblBilgi.setText("Geçersiz kupon: " + girilenKod);
            return;
        }

        Sepet hedef = aktifSepetNesnesiniAl();
        if (!hedef.kuponUygula(secilen)) {
            lblBilgi.setForeground(HATA_KIRMIZI);
            lblBilgi.setText("Min. tutar: " + secilen.getMinimumTutar() + " TL");
            return;
        }

        lblBilgi.setForeground(BASARI_YESIL);
        lblBilgi.setText(secilen.getKod() + " uygulandı.");
        panelleriYenile();
    }

    private void siparisiTamamla() {
        if (lblBilgi == null) {
            return;
        }
        Sepet hedef = aktifSepetNesnesiniAl();
        if (hedef.bosMu()) {
            lblBilgi.setForeground(HATA_KIRMIZI);
            lblBilgi.setText("Sepet boş.");
            return;
        }

        if (!hedef.tumStoklarYeterliMi()) {
            lblBilgi.setForeground(HATA_KIRMIZI);
            lblBilgi.setText("Yetersiz stok! Sipariş iptal.");
            return;
        }

        double odenecekTutar = hedef.indirimliToplamTutar();
        double mevcutButce = (anaEkran != null) ? anaEkran.getButce() : 0.0;
        if (odenecekTutar > mevcutButce) {
            lblBilgi.setForeground(HATA_KIRMIZI);
            lblBilgi.setText(String.format("Bütçe yetersiz! (%.2f TL)", odenecekTutar));
            return;
        }

        hedef.sepetStoklariniDus();
        if (anaEkran != null) {
            anaEkran.butceGuncelle(mevcutButce - odenecekTutar);
        }
        hedef.sepetiTemizle();
        undoSayac = 0;
        if (txtKupon != null) {
            txtKupon.setText("");
        }

        lblBilgi.setForeground(BASARI_YESIL);
        lblBilgi.setText(String.format("Sipariş tamamlandı (%.2f TL).", odenecekTutar));
        panelleriYenile();
    }

    private void panelleriYenile() {
        gorunumuYenile();
        if (esPanel != null) {
            esPanel.gorunumuYenile();
        }
    }
}