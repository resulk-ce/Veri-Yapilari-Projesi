package arayuz;

import com.mycompany.veriyapilariprojesi.SistemYoneticisi;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import varliklar.Urun;
import veriyapilari.BagliListe;

public class UrunYonetimEkrani extends JDialog {

    private final SistemYoneticisi sistem;
    private BufferedImage seciliGorsel;
    private String seciliKaynakBilgi = "Görsel seçilmedi (otomatik grafik kullanılacak)";

    private JTextField txtAd;
    private JComboBox<String> cmbKategori;
    private JTextField txtFiyat;
    private JTextField txtStok;
    private JLabel lblOnizleme;
    private JLabel lblGorselBilgi;
    private DefaultTableModel tabloModeli;
    private JTable tablo;

    public UrunYonetimEkrani(JFrame sahip, SistemYoneticisi sistem) {
        super(sahip, "NovaSepet - Ürün ve Stok Yönetimi", true);
        this.sistem = sistem;

        setSize(1020, 680);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(sahip);

        JPanel zemin = Tema.degradeArkaPlanPaneli();
        zemin.setLayout(new BorderLayout(14, 14));
        zemin.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        setContentPane(zemin);

        zemin.add(ustBaslikOlustur(), BorderLayout.NORTH);
        zemin.add(merkezBolumOlustur(), BorderLayout.CENTER);
        zemin.add(altButonlarOlustur(), BorderLayout.SOUTH);

        listeyiYenile();
    }

    private JPanel ustBaslikOlustur() {
        JPanel ust = Tema.buzluKartPaneli(18);
        ust.setLayout(new BorderLayout());
        ust.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel lblBaslik = new JLabel("Ürün Ekleme ve Stok Güncelleme");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBaslik.setForeground(Tema.YAZI);

        JLabel lblAlt = new JLabel("Bilgisayardan dosya seçebilir veya kopyaladığınız resmi doğrudan yapıştırabilirsiniz.");
        lblAlt.setFont(Tema.NORMAL);
        lblAlt.setForeground(Tema.YAZI_SOLUK);

        JPanel sol = new JPanel();
        sol.setOpaque(false);
        sol.setLayout(new BoxLayout(sol, BoxLayout.Y_AXIS));
        sol.add(lblBaslik);
        sol.add(Box.createVerticalStrut(2));
        sol.add(lblAlt);

        ust.add(sol, BorderLayout.WEST);
        return ust;
    }

    private JPanel merkezBolumOlustur() {
        JPanel orta = new JPanel(new GridLayout(1, 2, 16, 0));
        orta.setOpaque(false);
        orta.add(formKaydirmaPaneliOlustur());
        orta.add(tabloPaneliOlustur());
        return orta;
    }

    private JScrollPane formKaydirmaPaneliOlustur() {
        JScrollPane kaydirma = new JScrollPane(formPaneliOlustur());
        kaydirma.setOpaque(false);
        kaydirma.getViewport().setOpaque(false);
        kaydirma.setBorder(null);
        kaydirma.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        kaydirma.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        kaydirma.getVerticalScrollBar().setUnitIncrement(16);
        return kaydirma;
    }

    private JPanel formPaneliOlustur() {
        JPanel kart = Tema.buzluKartPaneli(18);
        kart.setLayout(new GridBagLayout());
        kart.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 22));

        txtAd = new JTextField();
        Tema.alanAyarla(txtAd);
        txtAd.setPreferredSize(new Dimension(200, 32));
        txtAd.setMinimumSize(new Dimension(120, 32));

        cmbKategori = new JComboBox<>(new String[]{
                "Elektronik", "Aksesuar", "Kitap", "Giyim", "Genel"
        });
        cmbKategori.setEditable(true);
        cmbKategori.setFont(Tema.NORMAL);
        cmbKategori.setPreferredSize(new Dimension(200, 32));
        cmbKategori.setMinimumSize(new Dimension(120, 32));

        txtFiyat = new JTextField();
        Tema.alanAyarla(txtFiyat);
        txtFiyat.setPreferredSize(new Dimension(200, 32));
        txtFiyat.setMinimumSize(new Dimension(120, 32));

        txtStok = new JTextField("10");
        Tema.alanAyarla(txtStok);
        txtStok.setPreferredSize(new Dimension(200, 32));
        txtStok.setMinimumSize(new Dimension(120, 32));

        lblOnizleme = new JLabel("Önizleme", SwingConstants.CENTER);
        lblOnizleme.setFont(Tema.NORMAL);
        lblOnizleme.setForeground(Tema.YAZI_SOLUK);
        lblOnizleme.setPreferredSize(new Dimension(96, 84));
        lblOnizleme.setMinimumSize(new Dimension(96, 84));
        lblOnizleme.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(214, 206, 232), 1, true),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));

        lblGorselBilgi = new JLabel("<html>" + seciliKaynakBilgi + "</html>");
        lblGorselBilgi.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblGorselBilgi.setForeground(Tema.YAZI_SOLUK);
        lblGorselBilgi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnDosyaSec = Tema.ikincilButon("Dosya Seç");
        btnDosyaSec.setMargin(new Insets(5, 9, 5, 9));
        btnDosyaSec.addActionListener(e -> dosyadanResimSec());

        JButton btnYapistir = Tema.ikincilButon("Yapıştır");
        btnYapistir.setMargin(new Insets(5, 9, 5, 9));
        btnYapistir.addActionListener(e -> panodanResimYapistir());

        JButton btnGorselTemizle = Tema.ikincilButon("Temizle");
        btnGorselTemizle.setMargin(new Insets(5, 9, 5, 9));
        btnGorselTemizle.addActionListener(e -> gorseliSifirla());

        JPanel gorselButonlar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        gorselButonlar.setOpaque(false);
        gorselButonlar.setAlignmentX(Component.LEFT_ALIGNMENT);
        gorselButonlar.add(btnDosyaSec);
        gorselButonlar.add(btnYapistir);
        gorselButonlar.add(btnGorselTemizle);

        JPanel gorselSag = new JPanel();
        gorselSag.setOpaque(false);
        gorselSag.setLayout(new BoxLayout(gorselSag, BoxLayout.Y_AXIS));
        gorselSag.add(gorselButonlar);
        gorselSag.add(Box.createVerticalStrut(4));
        gorselSag.add(lblGorselBilgi);

        JPanel gorselSatiri = new JPanel(new BorderLayout(8, 0));
        gorselSatiri.setOpaque(false);
        gorselSatiri.add(lblOnizleme, BorderLayout.WEST);
        gorselSatiri.add(gorselSag, BorderLayout.CENTER);

        JButton btnUrunKaydet = Tema.buton("Yeni Ürün Ekle");
        btnUrunKaydet.setPreferredSize(new Dimension(200, 36));
        btnUrunKaydet.setMinimumSize(new Dimension(120, 36));
        btnUrunKaydet.addActionListener(e -> yeniUrunEkle());

        JButton btnStokGuncelle = Tema.ikincilButon("Seçili Ürünün Stoğunu Güncelle");
        btnStokGuncelle.setPreferredSize(new Dimension(200, 34));
        btnStokGuncelle.setMinimumSize(new Dimension(120, 34));
        btnStokGuncelle.addActionListener(e -> seciliStokGuncelle());

        JButton btnUrunSil = Tema.ikincilButon("Seçili Ürünü Sil");
        btnUrunSil.setForeground(new Color(168, 48, 48));
        btnUrunSil.setPreferredSize(new Dimension(200, 34));
        btnUrunSil.setMinimumSize(new Dimension(120, 34));
        btnUrunSil.addActionListener(e -> seciliUrunuSil());

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 2, 4);

        int row = 0;
        g.gridy = row++;
        kart.add(etiketOlustur("Ürün Adı"), g);
        g.gridy = row++;
        kart.add(txtAd, g);

        g.gridy = row++;
        kart.add(etiketOlustur("Kategori"), g);
        g.gridy = row++;
        kart.add(cmbKategori, g);

        g.gridy = row++;
        kart.add(etiketOlustur("Fiyat (TL)"), g);
        g.gridy = row++;
        kart.add(txtFiyat, g);

        g.gridy = row++;
        kart.add(etiketOlustur("Stok Adedi"), g);
        g.gridy = row++;
        kart.add(txtStok, g);

        g.gridy = row++;
        kart.add(etiketOlustur("Ürün Görseli"), g);
        g.gridy = row++;
        kart.add(gorselSatiri, g);

        g.gridy = row++;
        g.insets = new Insets(10, 0, 4, 4);
        kart.add(btnUrunKaydet, g);

        g.gridy = row++;
        g.insets = new Insets(2, 0, 2, 4);
        kart.add(btnStokGuncelle, g);

        g.gridy = row++;
        g.insets = new Insets(2, 0, 2, 4);
        kart.add(btnUrunSil, g);

        g.gridy = row;
        g.weighty = 1.0;
        g.fill = GridBagConstraints.BOTH;
        JPanel bosluk = new JPanel();
        bosluk.setOpaque(false);
        kart.add(bosluk, g);

        return kart;
    }

    private JLabel etiketOlustur(String metin) {
        JLabel lbl = new JLabel(metin);
        lbl.setFont(Tema.KALIN);
        lbl.setForeground(Tema.YAZI);
        return lbl;
    }

    private JPanel tabloPaneliOlustur() {
        JPanel kart = Tema.buzluKartPaneli(18);
        kart.setLayout(new BorderLayout(0, 8));
        kart.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel lblListe = new JLabel("Mevcut Ürünler (Stok güncellemek veya silmek için satır seçin)");
        lblListe.setFont(Tema.KALIN);
        lblListe.setForeground(Tema.YAZI);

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
        tablo.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int secili = tablo.getSelectedRow();
                if (secili >= 0) {
                    txtAd.setText(String.valueOf(tabloModeli.getValueAt(secili, 1)));
                    cmbKategori.setSelectedItem(String.valueOf(tabloModeli.getValueAt(secili, 2)));
                    txtStok.setText(String.valueOf(tabloModeli.getValueAt(secili, 4)));
                }
            }
        });

        JScrollPane kaydirma = new JScrollPane(tablo);
        kaydirma.setBorder(null);
        kaydirma.getViewport().setBackground(Color.WHITE);

        kart.add(lblListe, BorderLayout.NORTH);
        kart.add(kaydirma, BorderLayout.CENTER);
        return kart;
    }

    private JPanel altButonlarOlustur() {
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        alt.setOpaque(false);

        JButton btnKapat = Tema.ikincilButon("Kapat");
        btnKapat.addActionListener(e -> dispose());
        alt.add(btnKapat);
        return alt;
    }

    private void dosyadanResimSec() {
        JFileChooser secici = new JFileChooser();
        secici.setDialogTitle("Ürün Görseli Seç");
        secici.setFileFilter(new FileNameExtensionFilter(
                "Resim Dosyaları (PNG, JPG, JPEG)", "png", "jpg", "jpeg"));

        if (secici.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File dosya = secici.getSelectedFile();
            try {
                BufferedImage okunan = ImageIO.read(dosya);
                if (okunan == null) {
                    Tema.mesajGoster(this, "Hata", "Seçilen dosya geçerli bir resim değil.", true);
                    return;
                }
                gorseliAyarla(okunan, "Dosya: " + dosya.getName());
            } catch (IOException ex) {
                Tema.mesajGoster(this, "Hata", "Resim okunamadı: " + ex.getMessage(), true);
            }
        }
    }

    private void panodanResimYapistir() {
        Clipboard pano = Toolkit.getDefaultToolkit().getSystemClipboard();
        Transferable icerik = pano.getContents(null);
        if (icerik == null) {
            Tema.mesajGoster(this, "Pano Boş", "Panoda yapıştırılacak bir resim bulunamadı.", true);
            return;
        }

        try {
            if (icerik.isDataFlavorSupported(DataFlavor.imageFlavor)) {
                Object veri = icerik.getTransferData(DataFlavor.imageFlavor);
                if (veri instanceof Image) {
                    BufferedImage tampon = imageToBufferedImage((Image) veri);
                    gorseliAyarla(tampon, "Panodan yapıştırılan görsel");
                    return;
                }
            }
            if (icerik.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                @SuppressWarnings("unchecked")
                List<File> dosyalar = (List<File>) icerik.getTransferData(DataFlavor.javaFileListFlavor);
                if (dosyalar != null && !dosyalar.isEmpty()) {
                    BufferedImage okunan = ImageIO.read(dosyalar.get(0));
                    if (okunan != null) {
                        gorseliAyarla(okunan, "Panodaki dosya: " + dosyalar.get(0).getName());
                        return;
                    }
                }
            }
            Tema.mesajGoster(this, "Görsel Bulunamadı",
                    "Önce bir resmi kopyalayın veya 'Dosya Seç' butonunu kullanın.", true);
        } catch (Exception ex) {
            Tema.mesajGoster(this, "Hata", "Panodaki resim alınamadı: " + ex.getMessage(), true);
        }
    }

    private void gorseliAyarla(BufferedImage gorsel, String bilgi) {
        this.seciliGorsel = gorsel;
        this.seciliKaynakBilgi = bilgi;
        lblGorselBilgi.setText("<html>" + bilgi + "</html>");

        Image olcekli = gorsel.getScaledInstance(88, 76, Image.SCALE_SMOOTH);
        lblOnizleme.setText("");
        lblOnizleme.setIcon(new ImageIcon(olcekli));
        lblOnizleme.repaint();
    }

    private void gorseliSifirla() {
        this.seciliGorsel = null;
        this.seciliKaynakBilgi = "Görsel seçilmedi (otomatik grafik kullanılacak)";
        lblGorselBilgi.setText("<html>" + seciliKaynakBilgi + "</html>");
        lblOnizleme.setIcon(null);
        lblOnizleme.setText("Önizleme");
    }

    private BufferedImage imageToBufferedImage(Image img) {
        if (img instanceof BufferedImage) {
            return (BufferedImage) img;
        }
        int w = Math.max(1, img.getWidth(null));
        int h = Math.max(1, img.getHeight(null));
        BufferedImage bimage = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = bimage.createGraphics();
        g2.setComposite(AlphaComposite.SrcOver);
        g2.drawImage(img, 0, 0, w, h, null);
        g2.dispose();
        return bimage;
    }

    private void yeniUrunEkle() {
        String ad = txtAd.getText().trim();
        Object katObj = cmbKategori.getEditor() != null && cmbKategori.isEditable()
                ? cmbKategori.getEditor().getItem()
                : cmbKategori.getSelectedItem();
        String kategori = katObj == null ? "Genel" : katObj.toString().trim();
        String fiyatMetin = txtFiyat.getText().trim().replace(",", ".");
        String stokMetin = txtStok.getText().trim();

        if (ad.isEmpty()) {
            Tema.mesajGoster(this, "Eksik Bilgi", "Lütfen ürün adını girin.", true);
            return;
        }
        if (kategori.isEmpty()) {
            kategori = "Genel";
        }

        double fiyat;
        int stok;
        try {
            fiyat = Double.parseDouble(fiyatMetin);
            stok = Integer.parseInt(stokMetin);
            if (fiyat <= 0 || stok < 0) {
                Tema.mesajGoster(this, "Geçersiz Değer", "Fiyat 0'dan büyük, stok 0 veya pozitif olmalıdır.", true);
                return;
            }
        } catch (NumberFormatException ex) {
            Tema.mesajGoster(this, "Hatalı Giriş", "Fiyat ve stok için geçerli sayı girin.", true);
            return;
        }

        if (mevcutUrunVarMi(ad)) {
            Tema.mesajGoster(this, "Mükerrer Ürün",
                    "'" + ad + "' isimli ürün zaten listede bulunuyor. İsterseniz mevcut ürünün stoğunu güncelleyin.",
                    true);
            return;
        }

        int yeniId = sonrakiUrunIdBul();
        Urun yeniUrun = new Urun(yeniId, ad, kategori, fiyat, stok);
        sistem.urunEkle(yeniUrun);

        if (seciliGorsel != null) {
            try {
                File klasor = new File("urunler");
                if (!klasor.exists()) {
                    klasor.mkdirs();
                }
                File hedefDosya = new File(klasor, yeniId + ".png");
                ImageIO.write(seciliGorsel, "png", hedefDosya);
            } catch (IOException ex) {
                Tema.mesajGoster(this, "Uyarı",
                        "Ürün eklendi ancak resim dosyası kaydedilemedi: " + ex.getMessage(), true);
            }
        }

        ArayuzYardimcisi.urunleriKaydet(sistem.getUrunListesi());
        txtAd.setText("");
        txtFiyat.setText("");
        txtStok.setText("10");
        gorseliSifirla();
        listeyiYenile();
        Tema.mesajGoster(this, "Başarılı", "Yeni ürün eklendi: " + ad, false);
    }

    private void seciliStokGuncelle() {
        int secili = tablo.getSelectedRow();
        if (secili < 0) {
            Tema.mesajGoster(this, "Seçim Yapın", "Önce tablodan stok güncellenecek ürünü seçin.", true);
            return;
        }

        int urunId = Integer.parseInt(String.valueOf(tabloModeli.getValueAt(secili, 0)));
        int yeniStok;
        try {
            yeniStok = Integer.parseInt(txtStok.getText().trim());
            if (yeniStok < 0) {
                Tema.mesajGoster(this, "Geçersiz Stok", "Stok 0 veya pozitif olmalıdır.", true);
                return;
            }
        } catch (NumberFormatException ex) {
            Tema.mesajGoster(this, "Hatalı Giriş", "Geçerli bir stok sayısı girin.", true);
            return;
        }

        Urun urun = sistem.urunAra(urunId);
        if (urun == null) {
            Tema.mesajGoster(this, "Bulunamadı", "Seçili ürün listede bulunamadı.", true);
            return;
        }

        try {
            Method m = urun.getClass().getMethod("setStok", int.class);
            m.invoke(urun, yeniStok);
        } catch (Exception ignored) {
        }

        ArayuzYardimcisi.urunleriKaydet(sistem.getUrunListesi());
        listeyiYenile();
        Tema.mesajGoster(this, "Güncellendi", urun.getAd() + " stok değeri " + yeniStok + " yapıldı.", false);
    }

    private void seciliUrunuSil() {
        int secili = tablo.getSelectedRow();
        if (secili < 0) {
            Tema.mesajGoster(this, "Seçim Yapın", "Önce tablodan silinecek ürünü seçin.", true);
            return;
        }

        int urunId = Integer.parseInt(String.valueOf(tabloModeli.getValueAt(secili, 0)));
        String urunAdi = String.valueOf(tabloModeli.getValueAt(secili, 1));

        boolean onay = Tema.onaySor(this, "Ürünü Sil",
                "'" + urunAdi + "' (ID: " + urunId + ") ürününü kaldırmak istiyor musunuz?");
        if (!onay) {
            return;
        }

        boolean silindi = sistem.urunSil(urunId);
        if (!silindi) {
            Tema.mesajGoster(this, "Silinemedi",
                    "Ürün bulunamadı veya aktif sepet / sipariş / satış geçmişinde kullanılıyor.", true);
            return;
        }

        ArayuzYardimcisi.urunleriKaydet(sistem.getUrunListesi());
        txtAd.setText("");
        txtFiyat.setText("");
        txtStok.setText("10");
        listeyiYenile();
        Tema.mesajGoster(this, "Silindi", urunAdi + " listeden kaldırıldı.", false);
    }

    private boolean mevcutUrunVarMi(String ad) {
        String hedef = ad.trim().toLowerCase();
        BagliListe.Dugum gecici = sistem.getUrunListesi().getBas();
        while (gecici != null) {
            if (gecici.veri != null && gecici.veri.getAd() != null
                    && gecici.veri.getAd().trim().toLowerCase().equals(hedef)) {
                return true;
            }
            gecici = gecici.sonraki;
        }
        return false;
    }

    private int sonrakiUrunIdBul() {
        int maxId = 0;
        BagliListe.Dugum gecici = sistem.getUrunListesi().getBas();
        while (gecici != null) {
            if (gecici.veri != null && gecici.veri.getId() > maxId) {
                maxId = gecici.veri.getId();
            }
            gecici = gecici.sonraki;
        }
        return maxId + 1;
    }

    private void listeyiYenile() {
        tabloModeli.setRowCount(0);
        List<Integer> eklenenIdler = new ArrayList<>();
        List<String> eklenenAdlar = new ArrayList<>();

        BagliListe.Dugum gecici = sistem.getUrunListesi().getBas();
        while (gecici != null) {
            Urun u = gecici.veri;
            if (u != null) {
                String normAd = u.getAd() == null ? "" : u.getAd().trim().toLowerCase();
                boolean zatenVar = eklenenIdler.contains(u.getId())
                        || (!normAd.isEmpty() && eklenenAdlar.contains(normAd));
                if (!zatenVar) {
                    eklenenIdler.add(u.getId());
                    if (!normAd.isEmpty()) {
                        eklenenAdlar.add(normAd);
                    }
                    tabloModeli.addRow(new Object[]{
                            u.getId(), u.getAd(), u.getKategori(), Tema.para(u.getFiyat()), u.getStok()
                    });
                }
            }
            gecici = gecici.sonraki;
        }
    }
}