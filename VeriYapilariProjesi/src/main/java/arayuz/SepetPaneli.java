package arayuz;

import com.mycompany.veriyapilariprojesi.SistemYoneticisi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import varliklar.Kullanici;
import varliklar.Kupon;
import varliklar.Siparis;
import varliklar.SepetElemani;
import varliklar.Urun;
import veriyapilari.Sepet;
import veriyapilari.SiparisYoneticisi;

public class SepetPaneli extends JDialog {

    private SistemYoneticisi sistem;
    private SiparisYoneticisi siparisYoneticisi;
    private Kullanici kullanici;
    private Sepet sepet;

    private DefaultTableModel model;
    private JTable tablo;
    private JLabel lblButce;
    private JLabel lblAraToplam;
    private JLabel lblIndirim;
    private JLabel lblGenelToplam;
    private JLabel lblUyari;
    private JTextField txtKupon;

    private int siralama = 0;

    public SepetPaneli(JFrame sahip, SistemYoneticisi sistem, SiparisYoneticisi siparisYoneticisi,
                       Kullanici kullanici, Sepet sepet) {
        super(sahip, "Sepet", true);
        this.sistem = sistem;
        this.siparisYoneticisi = siparisYoneticisi;
        this.kullanici = kullanici;
        this.sepet = sepet;

        setSize(960, 650);
        setLocationRelativeTo(sahip);

        JPanel zemin = Tema.degradeArkaPlanPaneli();
        zemin.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setContentPane(zemin);

        zemin.add(ustSeritiOlustur(), BorderLayout.NORTH);
        zemin.add(tabloPaneliniOlustur(), BorderLayout.CENTER);
        zemin.add(altPaneliOlustur(), BorderLayout.SOUTH);

        ekraniYenile();
    }

    private JPanel ustSeritiOlustur() {
        JPanel serit = Tema.baslikPaneli();

        JLabel lblBaslik = new JLabel("Sepet");
        lblBaslik.setFont(Tema.BASLIK.deriveFont(22f));
        lblBaslik.setForeground(Tema.YAZI);

        lblButce = new JLabel();
        lblButce.setFont(Tema.KALIN);
        lblButce.setForeground(Tema.YAZI);
        JButton btnButce = Tema.ikincilButon("Bütçe");
        btnButce.addActionListener(e -> {
            new ButceEkrani((JFrame) getParent(), kullanici).setVisible(true);
            ekraniYenile();
        });

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        sag.setOpaque(false);
        sag.add(lblButce);
        sag.add(btnButce);

        serit.add(lblBaslik, BorderLayout.WEST);
        serit.add(sag, BorderLayout.EAST);
        return serit;
    }

    private JScrollPane tabloPaneliniOlustur() {
        String[] kolonlar = {"ID", "Ürün Adı", "Birim Fiyat", "Adet", "Ara Toplam"};
        model = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int satir, int kolon) {
                return false;
            }
        };
        tablo = new JTable(model);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tema.tabloAyarla(tablo);
        tablo.getColumnModel().getColumn(0).setMaxWidth(80);
        tablo.getColumnModel().getColumn(3).setMaxWidth(100);

        JScrollPane kaydirma = new JScrollPane(tablo);
        kaydirma.setBorder(BorderFactory.createEmptyBorder(10, 0, 8, 0));
        kaydirma.getViewport().setBackground(Color.WHITE);
        kaydirma.setOpaque(false);
        return kaydirma;
    }

    private JPanel altPaneliOlustur() {
        JPanel alt = Tema.buzluKartPaneli(20);
        alt.setLayout(new BoxLayout(alt, BoxLayout.Y_AXIS));
        alt.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JPanel islemSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        islemSatiri.setOpaque(false);
        JButton btnAdet = Tema.ikincilButon("Adet Güncelle");
        JButton btnCikar = Tema.ikincilButon("Ürünü Çıkar");
        JButton btnGeriAl = Tema.ikincilButon("Son İşlemi Geri Al");
        JButton btnSirala = Tema.ikincilButon("Tutara Göre Sırala");
        islemSatiri.add(btnAdet);
        islemSatiri.add(btnCikar);
        islemSatiri.add(btnGeriAl);
        islemSatiri.add(btnSirala);

        JPanel kuponSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        kuponSatiri.setOpaque(false);
        txtKupon = new JTextField(12);
        Tema.alanAyarla(txtKupon);
        JButton btnKupon = Tema.buton("Kupon Uygula");
        JButton btnKuponKaldir = Tema.ikincilButon("Kuponu Kaldır");
        JLabel lblKupon = new JLabel("Kupon kodu:");
        lblKupon.setFont(Tema.KALIN);
        lblKupon.setForeground(Tema.YAZI);
        kuponSatiri.add(lblKupon);
        kuponSatiri.add(txtKupon);
        kuponSatiri.add(btnKupon);
        kuponSatiri.add(btnKuponKaldir);

        JPanel toplamSatiri = new JPanel(new BorderLayout());
        toplamSatiri.setOpaque(false);
        lblUyari = new JLabel(" ");
        lblUyari.setFont(Tema.KALIN);
        lblUyari.setForeground(Tema.KIRMIZI);

        JPanel toplamlar = new JPanel(new GridLayout(3, 1));
        toplamlar.setOpaque(false);
        lblAraToplam = toplamEtiketi(Tema.NORMAL);
        lblIndirim = toplamEtiketi(Tema.NORMAL);
        lblGenelToplam = toplamEtiketi(Tema.BASLIK.deriveFont(22f));
        lblGenelToplam.setForeground(Tema.VURGU_MERCAN_KOYU);
        toplamlar.add(lblAraToplam);
        toplamlar.add(lblIndirim);
        toplamlar.add(lblGenelToplam);

        toplamSatiri.add(lblUyari, BorderLayout.WEST);
        toplamSatiri.add(toplamlar, BorderLayout.EAST);

        JPanel tamamlaSatiri = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        tamamlaSatiri.setOpaque(false);
        JButton btnTamamla = Tema.buton("Siparişi Tamamla");
        tamamlaSatiri.add(btnTamamla);

        islemSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        kuponSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        toplamSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        tamamlaSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        alt.add(islemSatiri);
        alt.add(kuponSatiri);
        alt.add(toplamSatiri);
        alt.add(tamamlaSatiri);

        btnAdet.addActionListener(e -> adetGuncelle());
        btnCikar.addActionListener(e -> urunuCikar());
        btnGeriAl.addActionListener(e -> sonIslemiGeriAl());
        btnSirala.addActionListener(e -> tutaraGoreSirala());
        btnKupon.addActionListener(e -> kuponUygula());
        btnKuponKaldir.addActionListener(e -> {
            sepet.kuponKaldir();
            ekraniYenile();
        });
        btnTamamla.addActionListener(e -> siparisiTamamla());

        return alt;
    }

    private JLabel toplamEtiketi(java.awt.Font yaziTipi) {
        JLabel l = new JLabel(" ", SwingConstants.RIGHT);
        l.setFont(yaziTipi);
        l.setForeground(Tema.YAZI);
        return l;
    }

    private void ekraniYenile() {
        model.setRowCount(0);
        SepetElemani[] elemanlar = sepet.sepetElemanlariDizisi();
        if (siralama != 0) {
            ArayuzYardimcisi.tutaraGoreSirala(elemanlar, siralama == 1);
        }
        for (int i = 0; i < elemanlar.length; i++) {
            Urun urun = elemanlar[i].getUrun();
            model.addRow(new Object[]{
                    urun.getId(), urun.getAd(), Tema.para(urun.getFiyat()),
                    elemanlar[i].getAdet(), Tema.para(elemanlar[i].araToplamHesapla())
            });
        }

        double araToplam = sepet.toplamTutar();
        double genelToplam = sepet.indirimliToplamTutar();

        lblAraToplam.setText("Ara Toplam: " + Tema.para(araToplam));
        Kupon kupon = sepet.getAktifKupon();
        if (kupon != null) {
            lblIndirim.setText("Kupon (" + kupon.getKod() + "): -"
                    + Tema.para(kupon.indirimTutariHesapla(araToplam)));
        } else {
            lblIndirim.setText(" ");
        }
        lblGenelToplam.setText("Genel Toplam: " + Tema.para(genelToplam));
        lblButce.setText("Bütçe: " + Tema.para(kullanici.getButce()));

        if (ArayuzYardimcisi.butceAsildiMi(sepet, kullanici.getButce())) {
            lblUyari.setText("Bütçe aşımı! Sepet tutarı bütçenizi "
                    + Tema.para(genelToplam - kullanici.getButce()) + " aşıyor.");
        } else {
            lblUyari.setText(" ");
        }
    }

    private int seciliUrunId() {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            uyari("Lütfen önce tablodan bir ürün seçin.");
            return -1;
        }
        return (Integer) model.getValueAt(satir, 0);
    }

    private void adetGuncelle() {
        int id = seciliUrunId();
        if (id == -1) {
            return;
        }
        String giris = Tema.girisIste(this, "Adet Güncelle",
                "Yeni adedi girin (0 girerseniz ürün sepetten çıkarılır):", "1");
        if (giris == null) {
            return;
        }
        try {
            int yeniAdet = Integer.parseInt(giris.trim());
            if (yeniAdet < 0) {
                uyari("Adet negatif olamaz.");
                return;
            }
            if (!sepet.adetGuncelle(id, yeniAdet)) {
                uyari("Adet güncellenemedi. Stok yetersiz olabilir.");
            }
            ekraniYenile();
        } catch (NumberFormatException ex) {
            uyari("Lütfen geçerli bir tam sayı girin.");
        }
    }

    private void urunuCikar() {
        int id = seciliUrunId();
        if (id == -1) {
            return;
        }
        sepet.sepettenCikar(id);
        ekraniYenile();
    }

    private void sonIslemiGeriAl() {
        if (sepet.sonIslemiGeriAl(sistem.getUrunListesi())) {
            ekraniYenile();
        } else {
            Tema.mesajGoster(this, "Bilgi", "Geri alınacak bir işlem bulunamadı.", false);
        }
    }

    private void tutaraGoreSirala() {
        if (siralama == 1) {
            siralama = 2;
        } else {
            siralama = 1;
        }
        ekraniYenile();
    }

    private void kuponUygula() {
        String kod = txtKupon.getText().trim();
        if (kod.isEmpty()) {
            uyari("Lütfen bir kupon kodu girin.");
            return;
        }
        Kupon kupon = kuponBul(kod);
        if (kupon == null) {
            uyari("Geçersiz kupon kodu.");
            return;
        }
        if (sepet.kuponUygula(kupon)) {
            ekraniYenile();
        } else {
            uyari("Kupon uygulanamadı. Minimum sepet tutarı: " + Tema.para(kupon.getMinimumTutar()));
        }
    }

    private Kupon kuponBul(String kod) {
        if (kod.equalsIgnoreCase("INDIRIM10")) {
            return new Kupon("INDIRIM10", 0.10, 200.0);
        }
        if (kod.equalsIgnoreCase("YAZ20")) {
            return new Kupon("YAZ20", 0.20, 1000.0);
        }
        return null;
    }

    private void siparisiTamamla() {
        if (sepet.bosMu()) {
            uyari("Sepetiniz boş, önce ürün ekleyin.");
            return;
        }
        if (!sepet.tumStoklarYeterliMi()) {
            hata("Sepetteki bazı ürünlerin stoğu yetersiz. Sipariş verilemez.");
            return;
        }
        if (ArayuzYardimcisi.butceAsildiMi(sepet, kullanici.getButce())) {
            hata("Sepet tutarı bütçenizi aşıyor. Bütçenizi güncelleyin veya sepetten ürün çıkarın.");
            return;
        }

        boolean onay = Tema.onaySor(this, "Siparişi Onayla",
                "Toplam " + Tema.para(sepet.indirimliToplamTutar()) + " tutarındaki sipariş onaylansın mı?");
        if (!onay) {
            return;
        }

        double eskiButce = kullanici.getButce();
        Siparis siparis = siparisYoneticisi.siparisOlustur(kullanici, sepet);
        if (siparis == null) {
            hata("Sipariş oluşturulamadı (stok yetersiz veya bütçe aşımı).");
            ekraniYenile();
            return;
        }

        if (kullanici.getButce() == eskiButce) {
            kullanici.butceDus(siparis.getToplamTutar());
        }
        ArayuzYardimcisi.kullaniciGuncelle(kullanici);
        ArayuzYardimcisi.urunleriKaydet(sistem.getUrunListesi());

        Tema.mesajGoster(this, "Sipariş Onaylandı",
                "Siparişiniz alındı!\nSipariş No: #" + siparis.getSiparisId()
                        + "\nÖdenen Tutar: " + Tema.para(siparis.getToplamTutar())
                        + "\nKalan Bütçe: " + Tema.para(kullanici.getButce()),
                false);
        dispose();
    }

    private void uyari(String mesaj) {
        Tema.mesajGoster(this, "Uyarı", mesaj, true);
    }

    private void hata(String mesaj) {
        Tema.mesajGoster(this, "Hata", mesaj, true);
    }
}