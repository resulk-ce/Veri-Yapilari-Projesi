package arayuz;

import com.mycompany.veriyapilariprojesi.SistemYoneticisi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import varliklar.Urun;
import veriyapilari.BagliListe;

public class UrunYonetimEkrani extends JDialog {

    private final SistemYoneticisi sistem;
    private JComboBox<UrunSecenek> cmbMevcutUrun;
    private JTextField txtArtisAdedi;
    private JTextField txtYeniAd;
    private JTextField txtYeniKategori;
    private JTextField txtYeniFiyat;
    private JTextField txtYeniStok;

    private static class UrunSecenek {
        final Urun urun;

        UrunSecenek(Urun urun) {
            this.urun = urun;
        }

        @Override
        public String toString() {
            return urun.getId() + " - " + urun.getAd() + " (Stok: " + urun.getStok() + ")";
        }
    }

    public UrunYonetimEkrani(JFrame sahip, SistemYoneticisi sistem) {
        super(sahip, "Satıcı Ürün Yönetimi", true);
        this.sistem = sistem;

        setSize(560, 620);
        setMinimumSize(new Dimension(480, 480));
        setLocationRelativeTo(sahip);

        JPanel zemin = Tema.degradeArkaPlanPaneli();
        zemin.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel icerikPaneli = new JPanel();
        icerikPaneli.setOpaque(false);
        icerikPaneli.setLayout(new BoxLayout(icerikPaneli, BoxLayout.Y_AXIS));
        icerikPaneli.setBorder(BorderFactory.createEmptyBorder(6, 6, 12, 6));

        JPanel baslikKart = Tema.buzluKartPaneli(18);
        baslikKart.setLayout(new BorderLayout());
        baslikKart.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        baslikKart.setAlignmentX(Component.LEFT_ALIGNMENT);
        baslikKart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JLabel lblBaslik = new JLabel("Ürün & Stok Yönetimi");
        lblBaslik.setFont(Tema.BASLIK);
        lblBaslik.setForeground(Tema.YAZI);
        baslikKart.add(lblBaslik, BorderLayout.WEST);

        icerikPaneli.add(baslikKart);
        icerikPaneli.add(Box.createVerticalStrut(12));
        icerikPaneli.add(stokArtirPaneliOlustur());
        icerikPaneli.add(Box.createVerticalStrut(12));
        icerikPaneli.add(yeniUrunEklePaneliOlustur());
        icerikPaneli.add(Box.createVerticalStrut(12));

        JPanel altSatir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        altSatir.setOpaque(false);
        altSatir.setAlignmentX(Component.LEFT_ALIGNMENT);
        altSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JButton btnKapat = Tema.ikincilButon("Kapat");
        btnKapat.addActionListener(e -> dispose());
        altSatir.add(btnKapat);
        icerikPaneli.add(altSatir);

        JScrollPane kaydirma = new JScrollPane(
                icerikPaneli,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        kaydirma.setOpaque(false);
        kaydirma.getViewport().setOpaque(false);
        kaydirma.setBorder(null);
        kaydirma.getVerticalScrollBar().setUnitIncrement(18);

        JPanel disKart = Tema.buzluKartPaneli(22);
        disKart.setLayout(new BorderLayout());
        disKart.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        disKart.add(kaydirma, BorderLayout.CENTER);

        zemin.add(disKart, BorderLayout.CENTER);
        setContentPane(zemin);
        urunListesiniDoldur();
    }

    private JPanel stokArtirPaneliOlustur() {
        JPanel p = Tema.buzluKartPaneli(16);
        p.setLayout(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));

        JLabel lbl = new JLabel("Mevcut Ürünün Stoğunu Artır");
        lbl.setFont(Tema.KALIN);
        lbl.setForeground(new Color(88, 72, 130));

        cmbMevcutUrun = new JComboBox<>();
        cmbMevcutUrun.setFont(Tema.NORMAL);
        cmbMevcutUrun.setBackground(Color.WHITE);

        txtArtisAdedi = new JTextField("5");
        Tema.alanAyarla(txtArtisAdedi);

        JButton btnArtir = Tema.buton("Stoğu Artır");
        btnArtir.addActionListener(e -> stokArtir());

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 4, 4, 4);

        g.gridy = 0;
        p.add(lbl, g);
        g.gridy = 1;
        p.add(cmbMevcutUrun, g);
        g.gridy = 2;
        p.add(etiket("Eklenecek Stok Adedi"), g);
        g.gridy = 3;
        p.add(txtArtisAdedi, g);
        g.gridy = 4;
        g.insets = new Insets(10, 4, 2, 4);
        p.add(btnArtir, g);
        return p;
    }

    private JPanel yeniUrunEklePaneliOlustur() {
        JPanel p = Tema.buzluKartPaneli(16);
        p.setLayout(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 380));

        JLabel lbl = new JLabel("Yeni Ürün Ekle");
        lbl.setFont(Tema.KALIN);
        lbl.setForeground(new Color(88, 72, 130));

        txtYeniAd = new JTextField();
        txtYeniKategori = new JTextField("Elektronik");
        txtYeniFiyat = new JTextField();
        txtYeniStok = new JTextField("10");
        Tema.alanAyarla(txtYeniAd);
        Tema.alanAyarla(txtYeniKategori);
        Tema.alanAyarla(txtYeniFiyat);
        Tema.alanAyarla(txtYeniStok);

        JButton btnEkle = Tema.buton("Yeni Ürünü Kaydet");
        btnEkle.addActionListener(e -> yeniUrunEkle());

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(3, 4, 3, 4);

        int r = 0;
        g.gridy = r++;
        p.add(lbl, g);
        g.gridy = r++;
        p.add(etiket("Ürün Adı"), g);
        g.gridy = r++;
        p.add(txtYeniAd, g);
        g.gridy = r++;
        p.add(etiket("Kategori"), g);
        g.gridy = r++;
        p.add(txtYeniKategori, g);
        g.gridy = r++;
        p.add(etiket("Fiyat (TL)"), g);
        g.gridy = r++;
        p.add(txtYeniFiyat, g);
        g.gridy = r++;
        p.add(etiket("Başlangıç Stoğu"), g);
        g.gridy = r++;
        p.add(txtYeniStok, g);
        g.gridy = r++;
        g.insets = new Insets(10, 4, 2, 4);
        p.add(btnEkle, g);
        return p;
    }

    private JLabel etiket(String yazi) {
        JLabel l = new JLabel(yazi);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(Tema.YAZI);
        return l;
    }

    private Urun listedenUrunBul(int id) {
        if (sistem.getUrunListesi() == null) {
            return null;
        }
        BagliListe.Dugum gecici = sistem.getUrunListesi().getBas();
        while (gecici != null) {
            if (gecici.veri != null && gecici.veri.getId() == id) {
                return gecici.veri;
            }
            gecici = gecici.sonraki;
        }
        return sistem.urunAra(id);
    }

    private void urunListesiniDoldur() {
        int oncekiSeciliId = -1;
        Object seciliOnceki = cmbMevcutUrun.getSelectedItem();
        if (seciliOnceki instanceof UrunSecenek) {
            oncekiSeciliId = ((UrunSecenek) seciliOnceki).urun.getId();
        }

        cmbMevcutUrun.removeAllItems();
        if (sistem.getUrunListesi() != null) {
            BagliListe.Dugum gecici = sistem.getUrunListesi().getBas();
            while (gecici != null) {
                if (gecici.veri != null) {
                    UrunSecenek opt = new UrunSecenek(gecici.veri);
                    cmbMevcutUrun.addItem(opt);
                    if (gecici.veri.getId() == oncekiSeciliId) {
                        cmbMevcutUrun.setSelectedItem(opt);
                    }
                }
                gecici = gecici.sonraki;
            }
        }
    }

    private void stokArtir() {
        Object secili = cmbMevcutUrun.getSelectedItem();
        if (!(secili instanceof UrunSecenek)) {
            Tema.mesajGoster(this, "Uyarı", "Lütfen bir ürün seçin.", true);
            return;
        }
        UrunSecenek opt = (UrunSecenek) secili;
        String artisMetni = txtArtisAdedi.getText().trim();
        if (artisMetni.isEmpty()) {
            Tema.mesajGoster(this, "Uyarı", "Lütfen eklenecek stok adedini girin.", true);
            return;
        }
        try {
            int artis = Integer.parseInt(artisMetni);
            if (artis <= 0) {
                Tema.mesajGoster(this, "Uyarı", "Artış adedi 0'dan büyük olmalıdır.", true);
                return;
            }
            Urun hedef = listedenUrunBul(opt.urun.getId());
            if (hedef == null) {
                hedef = opt.urun;
            }
            int yeniStok = hedef.getStok() + artis;
            hedef.setStok(yeniStok);
            ArayuzYardimcisi.urunleriKaydet(sistem.getUrunListesi());
            urunListesiniDoldur();
            Tema.mesajGoster(this, "Stok Güncellendi",
                    hedef.getAd() + " ürününün yeni stoğu: " + hedef.getStok(), false);
        } catch (NumberFormatException ex) {
            Tema.mesajGoster(this, "Uyarı", "Geçerli bir tam sayı girin.", true);
        }
    }

    private void yeniUrunEkle() {
        String ad = txtYeniAd.getText().trim();
        String kategori = txtYeniKategori.getText().trim();
        String fiyatMetni = txtYeniFiyat.getText().trim().replace(',', '.');
        String stokMetni = txtYeniStok.getText().trim();

        if (ad.isEmpty() || kategori.isEmpty() || fiyatMetni.isEmpty() || stokMetni.isEmpty()) {
            Tema.mesajGoster(this, "Uyarı", "Lütfen tüm ürün alanlarını doldurun.", true);
            return;
        }

        try {
            double fiyat = Double.parseDouble(fiyatMetni);
            int stok = Integer.parseInt(stokMetni);
            if (fiyat <= 0 || stok < 0) {
                Tema.mesajGoster(this, "Uyarı", "Fiyat 0'dan büyük, stok 0 veya pozitif olmalıdır.", true);
                return;
            }

            int yeniId = 101;
            List<Integer> mevcutIdler = new ArrayList<>();
            if (sistem.getUrunListesi() != null) {
                BagliListe.Dugum gecici = sistem.getUrunListesi().getBas();
                while (gecici != null) {
                    if (gecici.veri != null) {
                        mevcutIdler.add(gecici.veri.getId());
                        if (gecici.veri.getId() >= yeniId) {
                            yeniId = gecici.veri.getId() + 1;
                        }
                    }
                    gecici = gecici.sonraki;
                }
            }
            while (mevcutIdler.contains(yeniId)) {
                yeniId++;
            }

            Urun yeniUrun = new Urun(yeniId, ad, kategori, fiyat, stok);
            sistem.urunEkle(yeniUrun);
            ArayuzYardimcisi.urunleriKaydet(sistem.getUrunListesi());

            txtYeniAd.setText("");
            txtYeniFiyat.setText("");
            urunListesiniDoldur();
            Tema.mesajGoster(this, "Ürün Eklendi",
                    ad + " kataloğa eklendi (ID: " + yeniId + ", Stok: " + stok + ").", false);
        } catch (NumberFormatException ex) {
            Tema.mesajGoster(this, "Uyarı", "Fiyat ve stok için geçerli sayı girin.", true);
        }
    }
}