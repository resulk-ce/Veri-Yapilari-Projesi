package dosyaislemleri;

import arayuz.Tema;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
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
import javax.swing.ListSelectionModel;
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

    private int aktifSekmeIndex = 0;
    private JButton btnSekmeUrun;
    private JButton btnSekmeSiparis;
    private JButton btnSekmeRapor;
    private JTabbedPane sekmeler;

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
        setTitle("NovaSepet - Yönetici Paneli (" + aktifKullanici.getKullaniciAdi() + ")");
        setSize(1080, 680);
        setMinimumSize(new Dimension(920, 580));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel zemin = Tema.degradeArkaPlanPaneli();
        zemin.setLayout(new BorderLayout(0, 12));
        zemin.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        setContentPane(zemin);

        zemin.add(ustBaslikKartiOlustur(), BorderLayout.NORTH);

        sekmeler = new JTabbedPane();
        sekmeler.addTab("Ürün ve Stok Yönetimi", urunYonetimiSekmesiOlustur());
        sekmeler.addTab("Sipariş Kuyruğu", siparisKuyruguSekmesiOlustur());
        sekmeler.addTab("Raporlar ve İşlem Logları", raporVeLogSekmesiOlustur());

        JPanel sekmeGovde = new JPanel(new BorderLayout());
        sekmeGovde.setOpaque(false);
        sekmeGovde.add(sekmeler, BorderLayout.CENTER);
        zemin.add(sekmeGovde, BorderLayout.CENTER);

        sekmeler.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected int calculateTabAreaHeight(int tabPlacement, int runCount, int maxTabHeight) {
                return 0;
            }

            @Override
            protected void paintTabArea(Graphics g, int tabPlacement, int selectedIndex) {
            }
        });

        zemin.add(altBarOlustur(), BorderLayout.SOUTH);
        sekmeSec(0);
    }

    private JPanel ustBaslikKartiOlustur() {
        JPanel ustKart = Tema.buzluKartPaneli(20);
        ustKart.setLayout(new BorderLayout(12, 6));
        ustKart.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel baslikMetin = new JPanel();
        baslikMetin.setOpaque(false);
        baslikMetin.setLayout(new BoxLayout(baslikMetin, BoxLayout.Y_AXIS));

        JLabel lblBaslik = new JLabel("Yönetici Kontrol Paneli");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblBaslik.setForeground(Tema.YAZI);

        JLabel lblAlt = new JLabel("Aktif Yönetici: " + aktifKullanici.getKullaniciAdi()
                + "  •  Ürün, stok, sipariş kuyruğu ve log yönetimi");
        lblAlt.setFont(Tema.NORMAL);
        lblAlt.setForeground(Tema.YAZI_SOLUK);

        baslikMetin.add(lblBaslik);
        baslikMetin.add(Box.createVerticalStrut(3));
        baslikMetin.add(lblAlt);

        JPanel sekmeChipGrubu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        sekmeChipGrubu.setOpaque(false);

        btnSekmeUrun = sekmeChipButonu("Ürün ve Stok", 0);
        btnSekmeSiparis = sekmeChipButonu("Sipariş Kuyruğu", 1);
        btnSekmeRapor = sekmeChipButonu("Raporlar ve Loglar", 2);

        sekmeChipGrubu.add(btnSekmeUrun);
        sekmeChipGrubu.add(btnSekmeSiparis);
        sekmeChipGrubu.add(btnSekmeRapor);

        ustKart.add(baslikMetin, BorderLayout.WEST);
        ustKart.add(sekmeChipGrubu, BorderLayout.EAST);
        return ustKart;
    }

    private JButton sekmeChipButonu(final String yazi, final int index) {
        final JButton b = new JButton(yazi) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean secili = (aktifSekmeIndex == index);
                int w = getWidth();
                int h = getHeight();

                if (secili) {
                    g2.setPaint(new GradientPaint(0, 0, Tema.VURGU_MERCAN, w, h, new Color(247, 168, 152)));
                } else {
                    g2.setColor(getModel().isRollover()
                            ? new Color(255, 240, 236, 245)
                            : new Color(255, 255, 255, 215));
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));

                if (!secili) {
                    g2.setStroke(new BasicStroke(1f));
                    g2.setColor(new Color(216, 208, 234));
                    g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, h, h));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(index == 0 ? Color.WHITE : Tema.YAZI);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> sekmeSec(index));
        return b;
    }

    private void sekmeSec(int index) {
        aktifSekmeIndex = index;
        if (sekmeler != null && index >= 0 && index < sekmeler.getTabCount()) {
            sekmeler.setSelectedIndex(index);
        }
        if (btnSekmeUrun != null) {
            btnSekmeUrun.setForeground(index == 0 ? Color.WHITE : Tema.YAZI);
            btnSekmeUrun.repaint();
        }
        if (btnSekmeSiparis != null) {
            btnSekmeSiparis.setForeground(index == 1 ? Color.WHITE : Tema.YAZI);
            btnSekmeSiparis.repaint();
        }
        if (btnSekmeRapor != null) {
            btnSekmeRapor.setForeground(index == 2 ? Color.WHITE : Tema.YAZI);
            btnSekmeRapor.repaint();
        }
    }

    private JPanel urunYonetimiSekmesiOlustur() {
        JPanel anaBolunmus = new JPanel(new GridLayout(1, 2, 16, 0));
        anaBolunmus.setOpaque(false);

        JPanel solFormKart = Tema.buzluKartPaneli(20);
        solFormKart.setLayout(new BorderLayout(0, 10));
        solFormKart.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel lblFormBaslik = new JLabel("Ürün Bilgileri ve Stok İşlemleri");
        lblFormBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblFormBaslik.setForeground(Tema.YAZI);

        txtId = new JTextField();
        txtAd = new JTextField();
        txtKategori = new JTextField();
        txtFiyat = new JTextField();
        txtStok = new JTextField();

        Tema.alanAyarla(txtId);
        Tema.alanAyarla(txtAd);
        Tema.alanAyarla(txtKategori);
        Tema.alanAyarla(txtFiyat);
        Tema.alanAyarla(txtStok);

        JPanel alanlarPanel = new JPanel();
        alanlarPanel.setOpaque(false);
        alanlarPanel.setLayout(new BoxLayout(alanlarPanel, BoxLayout.Y_AXIS));

        alanlarPanel.add(alanSatiriOlustur("Ürün ID", txtId));
        alanlarPanel.add(Box.createVerticalStrut(8));
        alanlarPanel.add(alanSatiriOlustur("Ürün Adı", txtAd));
        alanlarPanel.add(Box.createVerticalStrut(8));
        alanlarPanel.add(alanSatiriOlustur("Kategori", txtKategori));
        alanlarPanel.add(Box.createVerticalStrut(8));
        alanlarPanel.add(alanSatiriOlustur("Fiyat (TL)", txtFiyat));
        alanlarPanel.add(Box.createVerticalStrut(8));
        alanlarPanel.add(alanSatiriOlustur("Stok Adedi", txtStok));

        JButton btnEkle = Tema.buton("Yeni Ürün Ekle");
        JButton btnGuncelle = Tema.ikincilButon("Fiyat / Stok Güncelle");
        JButton btnSil = Tema.ikincilButon("Seçili Ürünü Sil");
        JButton btnYenile = Tema.ikincilButon("Listeyi Yenile");

        btnEkle.addActionListener(e -> urunEkle());
        btnGuncelle.addActionListener(e -> urunGuncelle());
        btnSil.addActionListener(e -> seciliUrunuSil());
        btnYenile.addActionListener(e -> tablolariYenile());

        JPanel aksiyonIzgara = new JPanel(new GridLayout(2, 2, 8, 8));
        aksiyonIzgara.setOpaque(false);
        aksiyonIzgara.add(btnEkle);
        aksiyonIzgara.add(btnGuncelle);
        aksiyonIzgara.add(btnSil);
        aksiyonIzgara.add(btnYenile);

        solFormKart.add(lblFormBaslik, BorderLayout.NORTH);
        solFormKart.add(alanlarPanel, BorderLayout.CENTER);
        solFormKart.add(aksiyonIzgara, BorderLayout.SOUTH);

        JPanel sagTabloKart = Tema.buzluKartPaneli(20);
        sagTabloKart.setLayout(new BorderLayout(0, 10));
        sagTabloKart.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel lblTabloBaslik = new JLabel("Mevcut Ürünler (Düzenlemek veya silmek için satır seçin)");
        lblTabloBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTabloBaslik.setForeground(Tema.YAZI);

        urunTabloModel = new DefaultTableModel(new Object[]{"ID", "Ad", "Kategori", "Fiyat", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        urunTablosu = new JTable(urunTabloModel);
        urunTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tema.tabloAyarla(urunTablosu);
        urunTablosu.getColumnModel().getColumn(0).setMaxWidth(70);
        urunTablosu.getColumnModel().getColumn(4).setMaxWidth(85);
        urunTablosu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seciliSatiriFormaAktar();
            }
        });

        JScrollPane tabloKaydirma = new JScrollPane(urunTablosu);
        tabloKaydirma.setBorder(null);
        tabloKaydirma.getViewport().setBackground(Color.WHITE);

        sagTabloKart.add(lblTabloBaslik, BorderLayout.NORTH);
        sagTabloKart.add(tabloKaydirma, BorderLayout.CENTER);

        anaBolunmus.add(solFormKart);
        anaBolunmus.add(sagTabloKart);
        return anaBolunmus;
    }

    private JPanel alanSatiriOlustur(String baslik, JTextField alan) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(baslik);
        l.setFont(Tema.KALIN);
        l.setForeground(Tema.YAZI);
        p.add(l, BorderLayout.NORTH);
        p.add(alan, BorderLayout.CENTER);
        return p;
    }

    private JPanel siparisKuyruguSekmesiOlustur() {
        JPanel kart = Tema.buzluKartPaneli(20);
        kart.setLayout(new BorderLayout(0, 12));
        kart.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel ustBar = new JPanel(new BorderLayout());
        ustBar.setOpaque(false);

        JLabel lblBaslik = new JLabel("Aktif Sipariş Kuyruğu");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBaslik.setForeground(Tema.YAZI);

        JPanel butonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        butonPanel.setOpaque(false);

        JButton btnSiradakiSiparis = Tema.buton("Sıradaki Siparişi İşleme Al");
        JButton btnSiparisYenile = Tema.ikincilButon("Kuyruğu Yenile");

        btnSiradakiSiparis.addActionListener(e -> siradakiSiparisiIslemeAl());
        btnSiparisYenile.addActionListener(e -> siparisTablosunuYenile());

        butonPanel.add(btnSiparisYenile);
        butonPanel.add(btnSiradakiSiparis);

        ustBar.add(lblBaslik, BorderLayout.WEST);
        ustBar.add(butonPanel, BorderLayout.EAST);

        siparisTabloModel = new DefaultTableModel(
                new Object[]{"Sipariş ID", "Müşteri", "Ürünler", "Toplam Tutar", "Durum"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        siparisTablosu = new JTable(siparisTabloModel);
        siparisTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tema.tabloAyarla(siparisTablosu);
        siparisTablosu.getColumnModel().getColumn(0).setMaxWidth(100);

        JScrollPane kaydirma = new JScrollPane(siparisTablosu);
        kaydirma.setBorder(null);
        kaydirma.getViewport().setBackground(Color.WHITE);

        kart.add(ustBar, BorderLayout.NORTH);
        kart.add(kaydirma, BorderLayout.CENTER);
        return kart;
    }

    private JPanel raporVeLogSekmesiOlustur() {
        JPanel kart = Tema.buzluKartPaneli(20);
        kart.setLayout(new BorderLayout(0, 12));
        kart.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel kontrolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kontrolPanel.setOpaque(false);

        txtKritikEsik = new JTextField("5", 4);
        Tema.alanAyarla(txtKritikEsik);
        txtKritikEsik.setPreferredSize(new Dimension(64, 34));

        JButton btnSatisRaporu = Tema.buton("Satış Özeti Raporu");
        JButton btnKritikStok = Tema.ikincilButon("Kritik Stok Raporu");
        JButton btnLogGoster = Tema.ikincilButon("İşlem Loglarını Göster");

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

        JLabel lblEsik = new JLabel("Kritik Eşik:");
        lblEsik.setFont(Tema.KALIN);
        lblEsik.setForeground(Tema.YAZI);

        kontrolPanel.add(btnSatisRaporu);
        kontrolPanel.add(lblEsik);
        kontrolPanel.add(txtKritikEsik);
        kontrolPanel.add(btnKritikStok);
        kontrolPanel.add(btnLogGoster);

        raporCiktiAlani = new JTextArea();
        raporCiktiAlani.setEditable(false);
        raporCiktiAlani.setFont(new Font("Consolas", Font.PLAIN, 13));
        raporCiktiAlani.setForeground(Tema.YAZI);
        raporCiktiAlani.setBackground(Color.WHITE);
        raporCiktiAlani.setMargin(new Insets(12, 14, 12, 14));

        JScrollPane kaydirma = new JScrollPane(raporCiktiAlani);
        kaydirma.setBorder(BorderFactory.createLineBorder(new Color(220, 214, 234), 1, true));

        kart.add(kontrolPanel, BorderLayout.NORTH);
        kart.add(kaydirma, BorderLayout.CENTER);
        return kart;
    }

    private JPanel altBarOlustur() {
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        alt.setOpaque(false);
        JButton btnKapat = Tema.ikincilButon("Kapat");
        btnKapat.addActionListener(e -> dispose());
        alt.add(btnKapat);
        return alt;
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

        if (urunListesi == null || idIleUrunBul(id) == null) {
            JOptionPane.showMessageDialog(this, "Ürün bağlı listeden silinemedi.");
            return;
        }
        urunListesi.urunSil(id);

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
                        s.getMusteriAdi(),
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

    private void formuTemizle() {
        txtId.setText("");
        txtAd.setText("");
        txtKategori.setText("");
        txtFiyat.setText("");
        txtStok.setText("");
    }
}