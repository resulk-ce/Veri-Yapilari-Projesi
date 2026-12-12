package arayuz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import dosyaislemleri.DosyaYoneticisi;
import dosyaislemleri.RaporYoneticisi;
import kuyruk.SiparisKuyrugu;
import varliklar.Kullanici;
import varliklar.Siparis;
import varliklar.Urun;
import veriyapilari.BagliListe;
import veriyapilari.BagliListe.Dugum;
import veriyapilari.Sepet;

public class AdminPaneli extends JFrame {

    private final Kullanici aktifKullanici;
    private final BagliListe urunListesi;
    private final SiparisKuyrugu siparisKuyrugu;
    private final Sepet aktifSepet;
    private final DosyaYoneticisi dosyaYoneticisi;
    private final RaporYoneticisi raporYoneticisi;

    private JTable urunTablosu;
    private DefaultTableModel urunModel;

    private JTextField txtId;
    private JTextField txtAd;
    private JTextField txtKategori;
    private JTextField txtFiyat;
    private JTextField txtStok;

    private JTable siparisTablosu;
    private DefaultTableModel siparisModel;
    private JTextField txtSiparisIdAra;

    private JTextArea txtRaporAlani;

    public AdminPaneli(Kullanici aktifKullanici,
                       BagliListe urunListesi,
                       SiparisKuyrugu siparisKuyrugu,
                       Sepet aktifSepet,
                       DosyaYoneticisi dosyaYoneticisi) {
        this.aktifKullanici = aktifKullanici;
        this.urunListesi = (urunListesi != null) ? urunListesi : new BagliListe();
        this.siparisKuyrugu = (siparisKuyrugu != null) ? siparisKuyrugu : new SiparisKuyrugu();
        this.aktifSepet = aktifSepet;
        this.dosyaYoneticisi = (dosyaYoneticisi != null) ? dosyaYoneticisi : new DosyaYoneticisi();
        this.raporYoneticisi = new RaporYoneticisi(this.dosyaYoneticisi);

        if (!adminYetkisiVarMi()) {
            JOptionPane.showMessageDialog(
                    null,
                    "Bu ekrana yalnızca ADMIN yetkisine sahip kullanıcılar erişebilir.",
                    "Yetkisiz Erişim",
                    JOptionPane.ERROR_MESSAGE
            );
            dispose();
            return;
        }

        bilesenleriKur();
        verileriYenile();
    }

    private boolean adminYetkisiVarMi() {
        return aktifKullanici != null
                && aktifKullanici.getRol() != null
                && aktifKullanici.getRol().equalsIgnoreCase("ADMIN");
    }

    private void bilesenleriKur() {
        setTitle("Admin Paneli - " + aktifKullanici.getKullaniciAdi());
        setSize(920, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Ürün ve Stok Yönetimi", urunPaneliOlustur());
        sekmeler.addTab("Sipariş Kuyruğu ve Sorgu", siparisPaneliOlustur());
        sekmeler.addTab("Raporlar ve Loglar", raporPaneliOlustur());

        add(sekmeler, BorderLayout.CENTER);
    }

    // ==================== 1. ÜRÜN & STOK YÖNETİMİ ====================

    private JPanel urunPaneliOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        urunModel = new DefaultTableModel(new Object[]{"ID", "Ad", "Kategori", "Fiyat", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        urunTablosu = new JTable(urunModel);
        urunTablosu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seciliUrunuFormaAktar();
            }
        });

        panel.add(new JScrollPane(urunTablosu), BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(2, 5, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Ürün Bilgileri"));

        txtId = new JTextField();
        txtAd = new JTextField();
        txtKategori = new JTextField();
        txtFiyat = new JTextField();
        txtStok = new JTextField();

        formPanel.add(new JLabel("Ürün ID:"));
        formPanel.add(new JLabel("Ürün Adı:"));
        formPanel.add(new JLabel("Kategori:"));
        formPanel.add(new JLabel("Fiyat (TL):"));
        formPanel.add(new JLabel("Stok:"));

        formPanel.add(txtId);
        formPanel.add(txtAd);
        formPanel.add(txtKategori);
        formPanel.add(txtFiyat);
        formPanel.add(txtStok);

        JButton btnEkle = new JButton("Yeni Ürün Ekle");
        JButton btnGuncelle = new JButton("Fiyat / Stok Güncelle");
        JButton btnSil = new JButton("Ürün Sil");
        JButton btnKaydet = new JButton("Dosyaya Kaydet");

        btnEkle.addActionListener(e -> urunEkle());
        btnGuncelle.addActionListener(e -> urunGuncelle());
        btnSil.addActionListener(e -> urunSilGuvenli());
        btnKaydet.addActionListener(e -> {
            dosyaYoneticisi.urunleriKaydet(urunListesi);
            JOptionPane.showMessageDialog(this, "Ürünler dosyaya kaydedildi ve yedek alındı.");
        });

        JPanel butonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        butonPanel.add(btnEkle);
        butonPanel.add(btnGuncelle);
        butonPanel.add(btnSil);
        butonPanel.add(btnKaydet);

        JPanel altPanel = new JPanel(new BorderLayout(5, 5));
        altPanel.add(formPanel, BorderLayout.CENTER);
        altPanel.add(butonPanel, BorderLayout.SOUTH);

        panel.add(altPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void seciliUrunuFormaAktar() {
        int seciliSatir = urunTablosu.getSelectedRow();
        if (seciliSatir < 0) {
            return;
        }
        txtId.setText(String.valueOf(urunModel.getValueAt(seciliSatir, 0)));
        txtAd.setText(String.valueOf(urunModel.getValueAt(seciliSatir, 1)));
        txtKategori.setText(String.valueOf(urunModel.getValueAt(seciliSatir, 2)));
        txtFiyat.setText(String.valueOf(urunModel.getValueAt(seciliSatir, 3)));
        txtStok.setText(String.valueOf(urunModel.getValueAt(seciliSatir, 4)));
    }

    private void urunEkle() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            String ad = txtAd.getText().trim();
            String kategori = txtKategori.getText().trim();
            double fiyat = Double.parseDouble(txtFiyat.getText().trim().replace(",", "."));
            int stok = Integer.parseInt(txtStok.getText().trim());

            if (ad.isEmpty() || kategori.isEmpty() || fiyat < 0 || stok < 0) {
                JOptionPane.showMessageDialog(this, "Lütfen geçerli ürün bilgileri girin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (urunListesi.urunAraById(id) != null) {
                JOptionPane.showMessageDialog(this, "Bu ID ile kayıtlı bir ürün zaten var.", "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Urun yeni = new Urun(id, ad, kategori, fiyat, stok);
            urunListesi.ekle(yeni);
            dosyaYoneticisi.urunleriKaydet(urunListesi);
            dosyaYoneticisi.logKaydet(aktifKullanici.getKullaniciAdi(), "Yeni ürün eklendi: " + ad + " (ID:" + id + ")");
            urunTablosunuYenile();
            JOptionPane.showMessageDialog(this, "Ürün başarıyla eklendi.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID, Fiyat ve Stok alanları sayısal olmalıdır.", "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void urunGuncelle() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            double yeniFiyat = Double.parseDouble(txtFiyat.getText().trim().replace(",", "."));
            int yeniStok = Integer.parseInt(txtStok.getText().trim());

            if (yeniFiyat < 0 || yeniStok < 0) {
                JOptionPane.showMessageDialog(this, "Fiyat ve stok negatif olamaz.", "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Urun mevcut = urunListesi.urunAraById(id);
            if (mevcut == null) {
                JOptionPane.showMessageDialog(this, "Güncellenecek ürün bulunamadı.", "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }

            urunListesi.urunGuncelle(id, yeniFiyat, yeniStok);
            dosyaYoneticisi.urunleriKaydet(urunListesi);
            dosyaYoneticisi.logKaydet(aktifKullanici.getKullaniciAdi(), "Ürün güncellendi (ID:" + id + ")");
            urunTablosunuYenile();
            JOptionPane.showMessageDialog(this, "Ürün fiyatı ve stoğu güncellendi.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Geçerli sayısal ID, fiyat ve stok girin.", "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void urunSilGuvenli() {
        int seciliSatir = urunTablosu.getSelectedRow();
        int id;
        String ad;

        try {
            if (!txtId.getText().trim().isEmpty()) {
                id = Integer.parseInt(txtId.getText().trim());
            } else if (seciliSatir >= 0) {
                id = Integer.parseInt(String.valueOf(urunModel.getValueAt(seciliSatir, 0)));
            } else {
                JOptionPane.showMessageDialog(this, "Lütfen silinecek ürünü seçin veya ID girin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Geçerli bir ürün ID'si girin.", "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Urun hedefUrun = urunListesi.urunAraById(id);
        if (hedefUrun == null) {
            JOptionPane.showMessageDialog(this, "Silinecek ürün bulunamadı.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ad = hedefUrun.getAd();

        boolean sepetteVar = urunSepetteVarMi(id, ad);
        boolean satistaVar = dosyaYoneticisi.urunSatislardaKullaniliyorMu(id, ad, siparisKuyrugu);

        if (sepetteVar || satistaVar) {
            String sebep = (sepetteVar && satistaVar)
                    ? "aktif sepette ve satış/sipariş geçmişinde"
                    : (sepetteVar ? "aktif sepette" : "satış/sipariş geçmişinde");

            JOptionPane.showMessageDialog(
                    this,
                    "Bu ürün (" + ad + " - ID:" + id + ") " + sebep + " yer aldığı için silinemez!",
                    "Silme İşlemi Engellendi",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        urunListesi.urunSil(id);
        dosyaYoneticisi.urunleriKaydet(urunListesi);
        dosyaYoneticisi.logKaydet(aktifKullanici.getKullaniciAdi(), "Ürün silindi: " + ad + " (ID:" + id + ")");
        urunTablosunuYenile();
        JOptionPane.showMessageDialog(this, "Ürün başarıyla silindi.");
    }

    private boolean urunSepetteVarMi(int urunId, String urunAdi) {
        if (aktifSepet == null || aktifSepet.bosMu()) {
            return false;
        }
        // Sepet sınıfında liste başını veya elemanları dolaşmaya uygun metot varsa doğrudan ona bağlayın;
        // detay metni üzerinden kontrol için toString() / listeleme çıktısı taranır.
        String sepetOzeti = aktifSepet.toString().toLowerCase();
        String adKucuk = (urunAdi != null) ? urunAdi.trim().toLowerCase() : "";
        boolean adVar = !adKucuk.isEmpty() && sepetOzeti.contains(adKucuk);
        boolean idVar = urunId > 0 && sepetOzeti.matches(".*\\b" + urunId + "\\b.*");
        return adVar || idVar;
    }

    // ==================== 2. SİPARİŞ KUYRUĞU & SATIŞ ID ARAMA ====================

    private JPanel siparisPaneliOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel ustAramaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ustAramaPanel.setBorder(BorderFactory.createTitledBorder("Satış Numarası (Sipariş ID) ile Arama"));

        txtSiparisIdAra = new JTextField(12);
        JButton btnSiparisAra = new JButton("Sipariş Ara");
        JButton btnListeyiYenile = new JButton("Kuyruğu Yenile");
        JButton btnSiradakiIslemeAl = new JButton("Sıradaki Siparişi İşleme Al (Dequeue)");

        btnSiparisAra.addActionListener(e -> siparisIdIleSorgula());
        btnListeyiYenile.addActionListener(e -> siparisTablosunuYenile());
        btnSiradakiIslemeAl.addActionListener(e -> siradakiSiparisiIslemeAl());

        ustAramaPanel.add(new JLabel("Sipariş ID:"));
        ustAramaPanel.add(txtSiparisIdAra);
        ustAramaPanel.add(btnSiparisAra);
        ustAramaPanel.add(btnListeyiYenile);
        ustAramaPanel.add(btnSiradakiIslemeAl);

        panel.add(ustAramaPanel, BorderLayout.NORTH);

        siparisModel = new DefaultTableModel(
                new Object[]{"Sipariş ID", "Müşteri", "Ürünler", "Toplam Tutar", "Durum"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        siparisTablosu = new JTable(siparisModel);
        panel.add(new JScrollPane(siparisTablosu), BorderLayout.CENTER);

        return panel;
    }

    private void siparisIdIleSorgula() {
        String giris = txtSiparisIdAra.getText().trim();
        if (giris.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen aranacak Sipariş ID değerini girin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int arananId = Integer.parseInt(giris);
            Siparis bulunan = dosyaYoneticisi.siparisIdIleAra(arananId, siparisKuyrugu);

            if (bulunan == null) {
                JOptionPane.showMessageDialog(
                        this,
                        arananId + " numaralı sipariş aktif kuyrukta veya satış geçmişinde bulunamadı.",
                        "Sonuç Bulunamadı",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            siparisModel.setRowCount(0);
            siparisModel.addRow(new Object[]{
                    bulunan.getSiparisId(),
                    bulunan.getKullaniciAdi(),
                    bulunan.getUrunlerDetay(),
                    String.format("%.2f TL", bulunan.getToplamTutar()),
                    bulunan.getDurum()
            });

            JOptionPane.showMessageDialog(
                    this,
                    "Sipariş Bulundu:\n"
                            + "ID: " + bulunan.getSiparisId() + "\n"
                            + "Kullanıcı: " + bulunan.getKullaniciAdi() + "\n"
                            + "Detay: " + bulunan.getUrunlerDetay() + "\n"
                            + "Tutar: " + String.format("%.2f TL", bulunan.getToplamTutar()) + "\n"
                            + "Durum: " + bulunan.getDurum(),
                    "Sipariş Detayı",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Sipariş ID sayısal olmalıdır.", "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void siradakiSiparisiIslemeAl() {
        if (siparisKuyrugu.bosMu()) {
            JOptionPane.showMessageDialog(this, "İşleme alınacak bekleyen sipariş bulunmuyor.", "Bilgi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Siparis siradaki = siparisKuyrugu.cikar();
        if (siradaki != null) {
            siradaki.setDurum("Tamamlandı");
            dosyaYoneticisi.tamamlananSatisEkle(siradaki);
            dosyaYoneticisi.siparisleriKaydet(siparisKuyrugu);
            dosyaYoneticisi.logKaydet(aktifKullanici.getKullaniciAdi(), "Sipariş işleme alındı: #" + siradaki.getSiparisId());
            siparisTablosunuYenile();
            JOptionPane.showMessageDialog(
                    this,
                    "#" + siradaki.getSiparisId() + " numaralı sipariş işleme alındı ve tamamlandı.",
                    "Sipariş İşlendi",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // ==================== 3. RAPORLAR ====================

    private JPanel raporPaneliOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSatisRaporu = new JButton("Satış Özeti Raporu Oluştur");
        JButton btnKritikStok = new JButton("Kritik Stok Raporu Oluştur");

        txtRaporAlani = new JTextArea();
        txtRaporAlani.setEditable(false);

        btnSatisRaporu.addActionListener(e -> {
            String rapor = raporYoneticisi.satisRaporuOlustur(siparisKuyrugu);
            txtRaporAlani.setText(rapor);
        });

        btnKritikStok.addActionListener(e -> {
            String rapor = raporYoneticisi.kritikStokRaporuOlustur(urunListesi);
            txtRaporAlani.setText(rapor);
        });

        butonlar.add(btnSatisRaporu);
        butonlar.add(btnKritikStok);

        panel.add(butonlar, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtRaporAlani), BorderLayout.CENTER);
        return panel;
    }

    // ==================== TABLO YENİLEME ====================

    public void verileriYenile() {
        urunTablosunuYenile();
        siparisTablosunuYenile();
    }

    private void urunTablosunuYenile() {
        if (urunModel == null) {
            return;
        }
        urunModel.setRowCount(0);
        Dugum gecici = urunListesi.getBas();
        while (gecici != null) {
            Urun u = gecici.veri;
            if (u != null) {
                urunModel.addRow(new Object[]{
                        u.getId(),
                        u.getAd(),
                        u.getKategori(),
                        u.getFiyat(),
                        u.getStok()
                });
            }
            gecici = gecici.sonraki;
        }
    }

    private void siparisTablosunuYenile() {
        if (siparisModel == null) {
            return;
        }
        siparisModel.setRowCount(0);
        if (siparisKuyrugu.bosMu()) {
            return;
        }

        SiparisKuyrugu gecici = new SiparisKuyrugu();
        while (!siparisKuyrugu.bosMu()) {
            Siparis s = siparisKuyrugu.cikar();
            if (s != null) {
                siparisModel.addRow(new Object[]{
                        s.getSiparisId(),
                        s.getKullaniciAdi(),
                        s.getUrunlerDetay(),
                        String.format("%.2f TL", s.getToplamTutar()),
                        s.getDurum()
                });
                gecici.ekle(s);
            }
        }
        while (!gecici.bosMu()) {
            siparisKuyrugu.ekle(gecici.cikar());
        }
    }
}
