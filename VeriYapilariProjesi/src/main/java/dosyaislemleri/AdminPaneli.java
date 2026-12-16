/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 
package dosyaislemleri;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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
import varliklar.Kullanici;
import varliklar.Siparis;
import varliklar.Urun;
import veriyapilari.BagliListe;
import veriyapilari.BagliListe.Dugum;
import veriyapilari.SiparisKuyrugu;

public class AdminPaneli extends JFrame {

    private final Kullanici aktifKullanici;
    private final BagliListe urunListesi;
    private final SiparisKuyrugu siparisKuyrugu;
    private final DosyaYoneticisi dosyaYoneticisi;
    private final RaporYoneticisi raporYoneticisi;

    // Ürün & Stok formu alanları
    private JTextField txtId;
    private JTextField txtAd;
    private JTextField txtKategori;
    private JTextField txtFiyat;
    private JTextField txtStok;
    private JTextField txtKritikEsik;

    private DefaultTableModel urunTabloModel;
    private JTable urunTablosu;

    private DefaultTableModel siparisTabloModel;
    private JTable siparisTablosu;

    private JTextArea raporCiktiAlani;

    public AdminPaneli(
            Kullanici aktifKullanici,
            BagliListe urunListesi,
            SiparisKuyrugu siparisKuyrugu,
            DosyaYoneticisi dosyaYoneticisi,
            RaporYoneticisi raporYoneticisi) {

        this.aktifKullanici = aktifKullanici;
        this.urunListesi = urunListesi;
        this.siparisKuyrugu = siparisKuyrugu;
        this.dosyaYoneticisi = (dosyaYoneticisi != null) ? dosyaYoneticisi : new DosyaYoneticisi();
        this.raporYoneticisi = (raporYoneticisi != null) ? raporYoneticisi : new RaporYoneticisi();

        if (!adminYetkisiVarMi()) {
            JOptionPane.showMessageDialog(
                    null,
                    "Bu ekrana yalnızca ADMIN rolündeki kullanıcılar erişebilir!",
                    "Yetkisiz Erişim",
                    JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        bilesenleriKur();
        tablolariYenile();
    }

    private boolean adminYetkisiVarMi() {
        return aktifKullanici != null
                && aktifKullanici.getRol() != null
                && aktifKullanici.getRol().trim().equalsIgnoreCase("ADMIN");
    }

    private void bilesenleriKur() {
        setTitle("Yönetici Paneli (ADMIN) - " + aktifKullanici.getKullaniciAdi());
        setSize(920, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Ürün ve Stok Yönetimi", urunYonetimiSekmesiOlustur());
        sekmeler.addTab("Sipariş Kuyruğu", siparisKuyruguSekmesiOlustur());
        sekmeler.addTab("Raporlar ve İşlem Logları", raporVeLogSekmesiOlustur());

        add(sekmeler, BorderLayout.CENTER);
    }

    private JPanel urunYonetimiSekmesiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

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
        formPanel.add(new JLabel("Stok Adedi:"));

        formPanel.add(txtId);
        formPanel.add(txtAd);
        formPanel.add(txtKategori);
        formPanel.add(txtFiyat);
        formPanel.add(txtStok);

        JPanel butonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnEkle = new JButton("Yeni Ürün Ekle");
        JButton btnGuncelle = new JButton("Fiyat / Stok Güncelle");
        JButton btnSil = new JButton("Seçili Ürünü Sil");
        JButton btnYenile = new JButton("Listeyi Yenile");

        btnEkle.addActionListener(e -> urunEkle());
        btnGuncelle.addActionListener(e -> urunGuncelle());
        btnSil.addActionListener(e -> seciliUrunuSil());
        btnYenile.addActionListener(e -> tablolariYenile());

        butonPanel.add(btnEkle);
        butonPanel.add(btnGuncelle);
        butonPanel.add(btnSil);
        butonPanel.add(btnYenile);

        JPanel ustPanel = new JPanel(new BorderLayout(4, 4));
        ustPanel.add(formPanel, BorderLayout.CENTER);
        ustPanel.add(butonPanel, BorderLayout.SOUTH);

        urunTabloModel = new DefaultTableModel(new Object[]{"ID", "Ad", "Kategori", "Fiyat", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        urunTablosu = new JTable(urunTabloModel);
        urunTablosu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seciliSatiriFormaAktar();
            }
        });

        panel.add(ustPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(urunTablosu), BorderLayout.CENTER);
        return panel;
    }

    private JPanel siparisKuyruguSekmesiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel ustButonlar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnSiradakiSiparis = new JButton("Sıradaki Siparişi İşleme Al");
        JButton btnSiparisYenile = new JButton("Kuyruğu Yenile");

        btnSiradakiSiparis.addActionListener(e -> siradakiSiparisiIslemeAl());
        btnSiparisYenile.addActionListener(e -> siparisTablosunuYenile());

        ustButonlar.add(btnSiradakiSiparis);
        ustButonlar.add(btnSiparisYenile);

        siparisTabloModel = new DefaultTableModel(
                new Object[]{"Sipariş ID", "Müşteri", "Ürünler", "Toplam Tutar", "Durum"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        siparisTablosu = new JTable(siparisTabloModel);

        panel.add(ustButonlar, BorderLayout.NORTH);
        panel.add(new JScrollPane(siparisTablosu), BorderLayout.CENTER);
        return panel;
    }

    private JPanel raporVeLogSekmesiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel kontrolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        txtKritikEsik = new JTextField("5", 4);

        JButton btnSatisRaporu = new JButton("Satış Özeti Raporu Oluştur");
        JButton btnKritikStok = new JButton("Kritik Stok Raporu Oluştur");
        JButton btnLogGoster = new JButton("İşlem Loglarını Göster");

        btnSatisRaporu.addActionListener(e -> {
            String rapor = raporYoneticisi.satisRaporuOlustur(urunListesi, siparisKuyrugu);
            raporCiktiAlani.setText(rapor);
            dosyaYoneticisi.logKaydet(aktifKullanici.getKullaniciAdi(), "Satış özeti raporu oluşturuldu");
        });

        btnKritikStok.addActionListener(e -> {
            int esik = 5;
            try {
                esik = Integer.parseInt(txtKritikEsik.getText().trim());
            } catch (NumberFormatException ignored) {
                txtKritikEsik.setText("5");
            }
            String rapor = raporYoneticisi.kritikStokRaporuOlustur(urunListesi, esik);
            raporCiktiAlani.setText(rapor);
            dosyaYoneticisi.logKaydet(aktifKullanici.getKullaniciAdi(), "Kritik stok raporu oluşturuldu (esik=" + esik + ")");
        });

        btnLogGoster.addActionListener(e -> raporCiktiAlani.setText(raporYoneticisi.islemGecmisiOku()));

        kontrolPanel.add(btnSatisRaporu);
        kontrolPanel.add(new JLabel("Kritik Eşik:"));
        kontrolPanel.add(txtKritikEsik);
        kontrolPanel.add(btnKritikStok);
        kontrolPanel.add(btnLogGoster);

        raporCiktiAlani = new JTextArea();
        raporCiktiAlani.setEditable(false);

        panel.add(kontrolPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(raporCiktiAlani), BorderLayout.CENTER);
        return panel;
    }

    private void seciliSatiriFormaAktar() {
        int secili = urunTablosu.getSelectedRow();
        if (secili >= 0) {
            txtId.setText(String.valueOf(urunTabloModel.getValueAt(secili, 0)));
            txtAd.setText(String.valueOf(urunTabloModel.getValueAt(secili, 1)));
            txtKategori.setText(String.valueOf(urunTabloModel.getValueAt(secili, 2)));
            txtFiyat.setText(String.valueOf(urunTabloModel.getValueAt(secili, 3)));
            txtStok.setText(String.valueOf(urunTabloModel.getValueAt(secili, 4)));
        }
    }

    private void urunEkle() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            String ad = txtAd.getText().trim();
            String kategori = txtKategori.getText().trim();
            double fiyat = Double.parseDouble(txtFiyat.getText().trim().replace(",", "."));
            int stok = Integer.parseInt(txtStok.getText().trim());

            if (ad.isEmpty() || kategori.isEmpty() || fiyat < 0 || stok < 0) {
                JOptionPane.showMessageDialog(this, "Lütfen geçerli ürün bilgileri girin.");
                return;
            }

            if (idIleUrunBul(id) != null) {
                JOptionPane.showMessageDialog(this, "Bu ID ile zaten bir ürün kayıtlı!");
                return;
            }

            Urun yeniUrun = new Urun(id, ad, kategori, fiyat, stok);
            urunListesi.ekle(yeniUrun);
            dosyaYoneticisi.urunleriKaydet(urunListesi);
            dosyaYoneticisi.logKaydet(aktifKullanici.getKullaniciAdi(), "Yeni ürün eklendi: " + ad + " (ID:" + id + ")");
            urunTablosunuYenile();
            formuTemizle();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID, Fiyat ve Stok alanlarına geçerli sayı girin.");
        }
    }

    private void urunGuncelle() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            double yeniFiyat = Double.parseDouble(txtFiyat.getText().trim().replace(",", "."));
            int yeniStok = Integer.parseInt(txtStok.getText().trim());

            if (yeniFiyat < 0 || yeniStok < 0) {
                JOptionPane.showMessageDialog(this, "Fiyat ve stok negatif olamaz.");
                return;
            }

            Urun mevcut = idIleUrunBul(id);
            if (mevcut == null) {
                JOptionPane.showMessageDialog(this, "Güncellenecek ürün bulunamadı.");
                return;
            }

            if (!txtAd.getText().trim().isEmpty()) {
                mevcut.setAd(txtAd.getText().trim());
            }
            if (!txtKategori.getText().trim().isEmpty()) {
                mevcut.setKategori(txtKategori.getText().trim());
            }
            mevcut.setFiyat(yeniFiyat);
            mevcut.setStok(yeniStok);

            dosyaYoneticisi.urunleriKaydet(urunListesi);
            dosyaYoneticisi.logKaydet(
                    aktifKullanici.getKullaniciAdi(),
                    "Ürün güncellendi (ID:" + id + ", Fiyat:" + yeniFiyat + ", Stok:" + yeniStok + ")");
            urunTablosunuYenile();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Geçerli ID, fiyat ve stok değeri girin.");
        }
    }

    private void seciliUrunuSil() {
        int secili = urunTablosu.getSelectedRow();
        if (secili < 0) {
            JOptionPane.showMessageDialog(this, "Lütfen silmek için bir ürün seçin.");
            return;
        }

        int id = (int) urunTabloModel.getValueAt(secili, 0);
        String ad = String.valueOf(urunTabloModel.getValueAt(secili, 1));

        if (dosyaYoneticisi.urunSatislardaKullaniliyorMu(id, ad, siparisKuyrugu)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Bu ürün sipariş/satış kayıtlarında geçtiği için silinemez!",
                    "Silme Engellendi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Bağlı listeden silme işlemi BagliListe sınıfındaki silme metoduna göre uyarlanmalıdır
        boolean silindi = bagliListedenIdIleSil(id);
        if (!silindi) {
            JOptionPane.showMessageDialog(this, "Ürün bağlı listeden silinemedi.");
            return;
        }

        dosyaYoneticisi.urunleriKaydet(urunListesi);
        dosyaYoneticisi.logKaydet(aktifKullanici.getKullaniciAdi(), "Ürün silindi: " + ad + " (ID:" + id + ")");
        urunTablosunuYenile();
        formuTemizle();
    }

    private void siradakiSiparisiIslemeAl() {
        if (siparisKuyrugu == null || siparisKuyrugu.bosMu()) {
            JOptionPane.showMessageDialog(this, "Kuyrukta bekleyen sipariş bulunmuyor.");
            return;
        }

        Siparis siradaki = siparisKuyrugu.dequeue();
        if (siradaki == null) {
            return;
        }

        String mevcutDurum = (siradaki.getDurum() != null) ? siradaki.getDurum().trim() : "Bekliyor";
        if (mevcutDurum.equalsIgnoreCase("Bekliyor")) {
            siradaki.setDurum("Hazırlanıyor");
            siparisKuyrugu.enqueue(siradaki);
            dosyaYoneticisi.siparisleriKaydet(siparisKuyrugu);
            dosyaYoneticisi.logKaydet(
                    aktifKullanici.getKullaniciAdi(),
                    "Sipariş #" + siradaki.getSiparisId() + " durumu 'Hazırlanıyor' yapıldı");
        } else if (mevcutDurum.equalsIgnoreCase("Hazırlanıyor")) {
            siradaki.setDurum("Tamamlandı");
            dosyaYoneticisi.tamamlananSatisEkle(siradaki);
            dosyaYoneticisi.siparisleriKaydet(siparisKuyrugu);
            dosyaYoneticisi.logKaydet(
                    aktifKullanici.getKullaniciAdi(),
                    "Sipariş #" + siradaki.getSiparisId() + " tamamlandı");
        } else {
            dosyaYoneticisi.tamamlananSatisEkle(siradaki);
            dosyaYoneticisi.siparisleriKaydet(siparisKuyrugu);
        }

        siparisTablosunuYenile();
    }

    private void tablolariYenile() {
        urunTablosunuYenile();
        siparisTablosunuYenile();
    }

    private void urunTablosunuYenile() {
        urunTabloModel.setRowCount(0);
        if (urunListesi == null) {
            return;
        }
        Dugum gecici = urunListesi.getBas();
        while (gecici != null) {
            Urun u = gecici.veri;
            if (u != null) {
                urunTabloModel.addRow(new Object[]{u.getId(), u.getAd(), u.getKategori(), u.getFiyat(), u.getStok()});
            }
            gecici = gecici.sonraki;
        }
    }

    private void siparisTablosunuYenile() {
        siparisTabloModel.setRowCount(0);
        if (siparisKuyrugu == null || siparisKuyrugu.bosMu()) {
            return;
        }
        SiparisKuyrugu gecici = new SiparisKuyrugu();
        while (!siparisKuyrugu.bosMu()) {
            Siparis s = siparisKuyrugu.dequeue();
            if (s != null) {
                siparisTabloModel.addRow(new Object[]{
                    s.getSiparisId(),
                    s.getKullaniciAdi(),
                    s.getUrunOzeti(),
                    s.getToplamTutar(),
                    s.getDurum()
                });
                gecici.enqueue(s);
            }
        }
        while (!gecici.bosMu()) {
            siparisKuyrugu.enqueue(gecici.dequeue());
        }
    }

    private Urun idIleUrunBul(int id) {
        if (urunListesi == null) {
            return null;
        }
        Dugum gecici = urunListesi.getBas();
        while (gecici != null) {
            if (gecici.veri != null && gecici.veri.getId() == id) {
                return gecici.veri;
            }
            gecici = gecici.sonraki;
        }
        return null;
    }

    private boolean bagliListedenIdIleSil(int id) {
        if (urunListesi == null || urunListesi.getBas() == null) {
            return false;
        }
        // BagliListe sınıfınızda kendi silme metodunuz varsa (ör. sil(id)) doğrudan onu çağırabilirsiniz.
        Dugum onceki = null;
        Dugum suanki = urunListesi.getBas();
        while (suanki != null) {
            if (suanki.veri != null && suanki.veri.getId() == id) {
                if (onceki == null) {
                    // Baş düğümü silme için BagliListe'de setter/metot varsa kullanın
                    return false;
                }
                onceki.sonraki = suanki.sonraki;
                return true;
            }
            onceki = suanki;
            suanki = suanki.sonraki;
        }
        return false;
    }

    private void formuTemizle() {
        txtId.setText("");
        txtAd.setText("");
        txtKategori.setText("");
        txtFiyat.setText("");
        txtStok.setText("");
    }
}*/