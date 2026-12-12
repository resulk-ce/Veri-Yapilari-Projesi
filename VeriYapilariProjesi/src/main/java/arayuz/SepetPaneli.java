package arayuz; // Sepet arayüz bileşeni arayuz paketi altında tutulur

import varliklar.Kupon; // İndirim oranı ve minimum sepet tutarı kurallarını tutan sınıf
import varliklar.SepetElemani; // Sepetteki her satırın (Urun + adet) bilgisini taşıyan sınıf
import varliklar.Urun; // Stok ve birim fiyat kontrolü için kullanılan varlık sınıfı
import veriyapilari.Sepet; // Çift yönlü bağlı liste tabanlı özel sepet veri yapısı

import javax.swing.*; // Swing panel, buton, etiket ve kaydırma bileşenleri
import javax.swing.border.EmptyBorder; // Kart ve panel iç boşlukları için
import java.awt.*; // Renk, yazı tipi, özel çizim ve yerleşim yöneticileri

/**
 * NovaSepet - Sepet Paneli (SepetPaneli)
 * İki görünüm modunu yönetir:
 * 1) ORTA_DETAY: Ürün ikon/ad/fiyatı, -/adet/+/× butonları ve yalnızca Toplam görünür.
 * 2) SAG_OZET: Ürün adı/tutarı, Mevcut Bütçe etiketi, Bütçe Güncelle (Kartım/Bütçe ekranına yönlendirir),
 *    Tutara Göre Sırala, kupon alanı, Bütçe Aşımı Sorgulama uyarısı, indirim, toplam, Undo ve Siparişi Tamamla.
 */
public class SepetPaneli extends JPanel {

    public enum Tip {
        ORTA_DETAY,
        SAG_OZET
    }

    private static final Color CAM_KART = new Color(24, 28, 32, 215);
    private static final Color CAM_KENAR = new Color(255, 255, 255, 26);
    private static final Color KUTU_KOYU = new Color(14, 17, 20, 225);

    private static final Color METIN_BEYAZ = new Color(243, 244, 246);
    private static final Color METIN_GRI = new Color(156, 163, 175);
    private static final Color LIME_PARLAK = new Color(158, 240, 26); // #9EF01A
    private static final Color LIME_KOYU = new Color(112, 180, 12);
    private static final Color HATA_KIRMIZI = new Color(244, 63, 94);
    private static final Color BASARI_YESIL = new Color(52, 211, 153);

    private static final Font YAZI = new Font("Dialog", Font.PLAIN, 12);
    private static final Font KALIN = new Font("Dialog", Font.BOLD, 12);

    private final AnaEkran anaEkran;
    private final Tip tip;
    private final Sepet sepet = new Sepet();
    private SepetPaneli esPanel;

    private boolean tutarArtanSirala = true;

    private final Kupon[] tanimliKuponlar = {
            new Kupon("SEPET10", 0.10, 500.0),
            new Kupon("INDIRIM20", 0.20, 1500.0)
    };

    // Hazır Stack/List kullanmadan geri alma (Undo) adımlarını tutan diziler
    private final int[] undoUrunId = new int[128];
    private final int[] undoOncekiAdet = new int[128];
    private int undoSayac = 0;

    private final JPanel listeKutusu;
    private JTextField txtKupon;
    private JLabel lblMevcutButce;
    private JLabel lblButceAsimi;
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
            JButton btnKatalogaDon = AnaEkran.camButon("← Katalog", 12, KALIN, LIME_PARLAK, KUTU_KOYU, LIME_PARLAK);
            btnKatalogaDon.setPreferredSize(new Dimension(106, 32));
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
        lblToplam.setFont(new Font("Dialog", Font.BOLD, 17));
        lblToplam.setForeground(METIN_BEYAZ);

        if (ortaDetay) {
            JPanel toplamSatiri = new JPanel(new BorderLayout());
            toplamSatiri.setOpaque(false);
            toplamSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            toplamSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblTopBaslik = new JLabel("Toplam:");
            lblTopBaslik.setFont(new Font("Dialog", Font.BOLD, 17));
            lblTopBaslik.setForeground(METIN_BEYAZ);

            toplamSatiri.add(lblTopBaslik, BorderLayout.WEST);
            toplamSatiri.add(lblToplam, BorderLayout.EAST);
            altPanel.add(toplamSatiri);
        } else {
            JPanel butceSatiri = new JPanel(new BorderLayout(6, 0));
            butceSatiri.setOpaque(false);
            butceSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            butceSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

            double ilkButce = (anaEkran != null) ? anaEkran.getButce() : 0.0;
            lblMevcutButce = new JLabel(String.format("Mevcut Bütçe: %.2f TL", ilkButce));
            lblMevcutButce.setFont(KALIN);
            lblMevcutButce.setForeground(LIME_PARLAK);

            // Pop-up yerine doğrudan sol menüdeki Kartım / Bütçe ekranını açar
            JButton btnButceGuncelle = AnaEkran.camButon("Bütçe Güncelle", 10, new Font("Dialog", Font.BOLD, 11), KUTU_KOYU, METIN_BEYAZ, CAM_KENAR);
            btnButceGuncelle.setPreferredSize(new Dimension(112, 28));
            btnButceGuncelle.addActionListener(e -> {
                if (anaEkran != null) {
                    anaEkran.ortaModDegistir("BUTCE_EKRANI");
                }
            });

            butceSatiri.add(lblMevcutButce, BorderLayout.WEST);
            butceSatiri.add(btnButceGuncelle, BorderLayout.EAST);

            JButton btnTutarSirala = AnaEkran.camButon("Tutara Göre Sırala", 11, new Font("Dialog", Font.BOLD, 11), KUTU_KOYU, LIME_PARLAK, CAM_KENAR);
            btnTutarSirala.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            btnTutarSirala.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnTutarSirala.addActionListener(e -> tutaraGoreSepetiSirala());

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
            txtKupon.setForeground(METIN_BEYAZ);
            txtKupon.setCaretColor(LIME_PARLAK);
            txtKupon.setBorder(new EmptyBorder(4, 10, 4, 10));

            JButton btnKupon = AnaEkran.camButon("Uygula", 12, KALIN, LIME_PARLAK, KUTU_KOYU, LIME_PARLAK);
            btnKupon.setPreferredSize(new Dimension(78, 32));
            btnKupon.addActionListener(e -> kuponUygula());

            kuponSatiri.add(txtKupon, BorderLayout.CENTER);
            kuponSatiri.add(btnKupon, BorderLayout.EAST);

            JPanel kuponKartlari = new JPanel(new GridLayout(1, 2, 6, 0));
            kuponKartlari.setOpaque(false);
            kuponKartlari.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            kuponKartlari.setAlignmentX(Component.LEFT_ALIGNMENT);

            JButton btnKupon1 = AnaEkran.camButon("SEPET10 (-%10)", 10, new Font("Dialog", Font.BOLD, 11), LIME_PARLAK, KUTU_KOYU, LIME_PARLAK);
            btnKupon1.addActionListener(e -> {
                txtKupon.setText("SEPET10");
                kuponUygula();
            });

            JButton btnKupon2 = AnaEkran.camButon("INDIRIM20 (-%20)", 10, new Font("Dialog", Font.BOLD, 11), LIME_PARLAK, KUTU_KOYU, LIME_PARLAK);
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
            lblIndirim.setForeground(METIN_BEYAZ);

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

            lblButceAsimi = new JLabel(" ");
            lblButceAsimi.setFont(new Font("Dialog", Font.BOLD, 11));
            lblButceAsimi.setForeground(HATA_KIRMIZI);
            lblButceAsimi.setAlignmentX(Component.LEFT_ALIGNMENT);

            lblBilgi = new JLabel(" ");
            lblBilgi.setFont(new Font("Dialog", Font.BOLD, 11));
            lblBilgi.setForeground(BASARI_YESIL);
            lblBilgi.setAlignmentX(Component.LEFT_ALIGNMENT);

            JButton btnUndo = AnaEkran.camButon("← Undo / Geri Al", 14, KALIN, KUTU_KOYU, METIN_BEYAZ, CAM_KENAR);
            btnUndo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            btnUndo.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnUndo.addActionListener(e -> sonIslemiGeriAl());

            JButton btnTamamla = AnaEkran.degradeButon("Siparişi Tamamla", 14, new Font("Dialog", Font.BOLD, 13), LIME_KOYU, LIME_PARLAK);
            btnTamamla.setForeground(KUTU_KOYU);
            btnTamamla.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            btnTamamla.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnTamamla.addActionListener(e -> siparisiTamamla());

            altPanel.add(butceSatiri);
            altPanel.add(Box.createVerticalStrut(6));
            altPanel.add(btnTutarSirala);
            altPanel.add(Box.createVerticalStrut(8));
            altPanel.add(kuponSatiri);
            altPanel.add(Box.createVerticalStrut(6));
            altPanel.add(kuponKartlari);
            altPanel.add(Box.createVerticalStrut(10));
            altPanel.add(indirimSatiri);
            altPanel.add(Box.createVerticalStrut(4));
            altPanel.add(toplamSatiri);
            altPanel.add(Box.createVerticalStrut(4));
            altPanel.add(lblButceAsimi);
            altPanel.add(Box.createVerticalStrut(4));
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

    private void tutaraGoreSepetiSirala() {
        Sepet hedef = aktifSepetNesnesiniAl();
        SepetElemani[] elemanlar = hedef.sepetElemanlariDizisi();

        for (int i = 0; i < elemanlar.length - 1; i++) {
            for (int j = 0; j < elemanlar.length - 1 - i; j++) {
                double t1 = elemanlar[j].araToplamHesapla();
                double t2 = elemanlar[j + 1].araToplamHesapla();
                boolean degis = tutarArtanSirala ? (t1 > t2) : (t1 < t2);
                if (degis) {
                    SepetElemani gec = elemanlar[j];
                    elemanlar[j] = elemanlar[j + 1];
                    elemanlar[j + 1] = gec;
                }
            }
        }

        hedef.sepetiTemizle();
        for (SepetElemani ele : elemanlar) {
            if (ele != null && ele.getUrun() != null && ele.getAdet() > 0) {
                hedef.sepeteEkleIc(ele.getUrun(), ele.getAdet(), false);
            }
        }

        if (lblBilgi != null) {
            lblBilgi.setForeground(LIME_PARLAK);
            lblBilgi.setText(tutarArtanSirala ? "Tutara göre sıralandı (Artan)." : "Tutara göre sıralandı (Azalan).");
        }
        tutarArtanSirala = !tutarArtanSirala;
        panelleriYenile();
    }

    private void butceAsimiSorgula(double sepetTutari) {
        if (tip != Tip.SAG_OZET || anaEkran == null) {
            return;
        }
        double aktifButce = anaEkran.getButce();
        if (lblMevcutButce != null) {
            lblMevcutButce.setText(String.format("Mevcut Bütçe: %.2f TL", aktifButce));
        }
        if (lblButceAsimi != null) {
            if (sepetTutari > aktifButce) {
                double asimTutari = sepetTutari - aktifButce;
                lblButceAsimi.setText(String.format("Bütçe aşıldı! Aşım: +%.2f TL", asimTutari));
            } else {
                lblButceAsimi.setText(" ");
            }
        }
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
        butceAsimiSorgula(indirimliToplam);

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
        boolean ortaDetay = (tip == Tip.ORTA_DETAY);

        JPanel kart = new JPanel(new BorderLayout(10, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(KUTU_KOYU);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(ortaDetay ? new Color(158, 240, 26, 75) : CAM_KENAR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        kart.setOpaque(false);
        kart.setBorder(new EmptyBorder(10, 12, 10, 12));
        kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, ortaDetay ? 84 : 56));
        kart.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (ortaDetay && anaEkran != null) {
            JPanel ikonKutusu = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(CAM_KART);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.setColor(new Color(158, 240, 26, 90));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                    anaEkran.urunCizimiYap(g2, u.getId(), getWidth(), getHeight());
                    g2.dispose();
                }
            };
            ikonKutusu.setOpaque(false);
            ikonKutusu.setPreferredSize(new Dimension(62, 62));
            kart.add(ikonKutusu, BorderLayout.WEST);
        }

        if (ortaDetay) {
            JPanel ortaBilgi = new JPanel();
            ortaBilgi.setLayout(new BoxLayout(ortaBilgi, BoxLayout.Y_AXIS));
            ortaBilgi.setOpaque(false);

            JLabel adLbl = new JLabel(u.getAd());
            adLbl.setFont(new Font("Dialog", Font.BOLD, 14));
            adLbl.setForeground(METIN_BEYAZ);

            JLabel fiyatLbl = new JLabel(String.format("%.2f TL", ele.araToplamHesapla()));
            fiyatLbl.setFont(new Font("Dialog", Font.BOLD, 13));
            fiyatLbl.setForeground(LIME_PARLAK);

            ortaBilgi.add(adLbl);
            ortaBilgi.add(Box.createVerticalStrut(4));
            ortaBilgi.add(fiyatLbl);
            kart.add(ortaBilgi, BorderLayout.CENTER);

            JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 12));
            sag.setOpaque(false);

            JButton btnEksi = AnaEkran.camButon("-", 10, KALIN, LIME_PARLAK, KUTU_KOYU, LIME_PARLAK);
            btnEksi.setPreferredSize(new Dimension(28, 28));
            btnEksi.addActionListener(e -> adetGuncelle(u.getId(), ele.getAdet(), ele.getAdet() - 1));

            JLabel adetLbl = new JLabel(String.valueOf(ele.getAdet()), SwingConstants.CENTER);
            adetLbl.setFont(KALIN);
            adetLbl.setForeground(METIN_BEYAZ);
            adetLbl.setPreferredSize(new Dimension(24, 28));

            JButton btnArti = AnaEkran.camButon("+", 10, KALIN, LIME_PARLAK, KUTU_KOYU, LIME_PARLAK);
            btnArti.setPreferredSize(new Dimension(28, 28));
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

            JButton btnSil = AnaEkran.camButon("×", 10, KALIN, CAM_KART, METIN_BEYAZ, CAM_KENAR);
            btnSil.setPreferredSize(new Dimension(28, 28));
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
        } else {
            JLabel adLbl = new JLabel(u.getAd());
            adLbl.setFont(KALIN);
            adLbl.setForeground(METIN_BEYAZ);

            JLabel fiyatLbl = new JLabel(String.format("(%.2f TL)", ele.araToplamHesapla()));
            fiyatLbl.setFont(KALIN);
            fiyatLbl.setForeground(METIN_BEYAZ);

            kart.add(adLbl, BorderLayout.WEST);
            kart.add(fiyatLbl, BorderLayout.EAST);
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
            lblBilgi.setForeground(LIME_PARLAK);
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