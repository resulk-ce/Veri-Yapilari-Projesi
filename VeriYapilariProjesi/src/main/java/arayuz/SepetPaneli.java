package arayuz;

import com.mycompany.veriyapilariprojesi.SistemYoneticisi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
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
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import varliklar.Kullanici;
import varliklar.SepetElemani;
import varliklar.Siparis;
import varliklar.Urun;
import veriyapilari.BagliListe;
import veriyapilari.Sepet;
import veriyapilari.SiparisYoneticisi;

public class SepetPaneli extends JDialog {

    private final SistemYoneticisi sistem;
    private final SiparisYoneticisi siparisYoneticisi;
    private final Kullanici kullanici;
    private final Sepet sepet;

    private DefaultTableModel tabloModeli;
    private JTable tablo;
    private JTextField txtKupon;
    private JLabel lblAraToplam;
    private JLabel lblIndirimliToplam;
    private JLabel lblBakiye;

    public SepetPaneli(JFrame sahip, SistemYoneticisi sistem, SiparisYoneticisi siparisYoneticisi,
                       Kullanici kullanici, Sepet sepet) {
        super(sahip, "NovaSepet - Alışveriş Sepeti", true);
        this.sistem = sistem;
        this.siparisYoneticisi = siparisYoneticisi;
        this.kullanici = kullanici;
        this.sepet = sepet;

        setSize(900, 560);
        setMinimumSize(new Dimension(800, 480));
        setLocationRelativeTo(sahip);

        JPanel zemin = Tema.degradeArkaPlanPaneli();
        zemin.setLayout(new BorderLayout(14, 14));
        zemin.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        setContentPane(zemin);

        zemin.add(ustBaslikOlustur(), BorderLayout.NORTH);
        zemin.add(merkezPanelOlustur(), BorderLayout.CENTER);
        zemin.add(altPanelOlustur(), BorderLayout.SOUTH);

        ekraniYenile();
    }

    private JPanel ustBaslikOlustur() {
        JPanel ust = Tema.buzluKartPaneli(18);
        ust.setLayout(new BorderLayout());
        ust.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel lblBaslik = new JLabel("Alışveriş Sepetim");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBaslik.setForeground(Tema.YAZI);

        lblBakiye = new JLabel("Mevcut Bütçe: " + Tema.para(kullanici.getButce()));
        lblBakiye.setFont(Tema.KALIN);
        lblBakiye.setForeground(new Color(88, 72, 130));

        ust.add(lblBaslik, BorderLayout.WEST);
        ust.add(lblBakiye, BorderLayout.EAST);
        return ust;
    }

    private JPanel merkezPanelOlustur() {
        JPanel kart = Tema.buzluKartPaneli(18);
        kart.setLayout(new BorderLayout(0, 10));
        kart.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        String[] kolonlar = {"ID", "Ürün Adı", "Birim Fiyat", "Adet", "Ara Toplam"};
        tabloModeli = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablo = new JTable(tabloModeli);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tema.tabloAyarla(tablo);
        tablo.getColumnModel().getColumn(0).setMaxWidth(70);
        tablo.getColumnModel().getColumn(3).setMaxWidth(80);

        JScrollPane kaydirma = new JScrollPane(tablo);
        kaydirma.setBorder(null);
        kaydirma.getViewport().setBackground(Color.WHITE);

        JPanel tabloButonlari = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tabloButonlari.setOpaque(false);

        JButton btnSeciliSil = Tema.ikincilButon("Seçili Ürünü Çıkar");
        btnSeciliSil.addActionListener(e -> seciliUrunuCikar());

        JButton btnSepetiBosalt = Tema.ikincilButon("Sepeti Temizle");
        btnSepetiBosalt.addActionListener(e -> {
            sepet.sepetiTemizle();
            ekraniYenile();
        });

        JButton btnSonIslemiGeriAl = Tema.ikincilButon("Son İşlemi Geri Al");
        btnSonIslemiGeriAl.addActionListener(e -> sonIslemiGeriAl());

        JButton btnSiparisGecmisi = Tema.ikincilButon("Sipariş Geçmişi");
        btnSiparisGecmisi.addActionListener(e -> siparisGecmisiniAc());

        tabloButonlari.add(btnSeciliSil);
        tabloButonlari.add(btnSepetiBosalt);
        tabloButonlari.add(btnSonIslemiGeriAl);
        tabloButonlari.add(btnSiparisGecmisi);

        kart.add(kaydirma, BorderLayout.CENTER);
        kart.add(tabloButonlari, BorderLayout.SOUTH);
        return kart;
    }

    private JPanel altPanelOlustur() {
        JPanel altKart = Tema.buzluKartPaneli(18);
        altKart.setLayout(new BorderLayout(16, 0));
        altKart.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel kuponPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        kuponPaneli.setOpaque(false);

        JLabel lblKupon = new JLabel("Kupon Kodu:");
        lblKupon.setFont(Tema.KALIN);
        lblKupon.setForeground(Tema.YAZI);

        txtKupon = new JTextField(12);
        Tema.alanAyarla(txtKupon);
        txtKupon.setPreferredSize(new Dimension(140, 34));

        JButton btnKuponUygula = Tema.ikincilButon("Uygula");
        btnKuponUygula.addActionListener(e -> kuponUygula());

        kuponPaneli.add(lblKupon);
        kuponPaneli.add(txtKupon);
        kuponPaneli.add(btnKuponUygula);

        JPanel ozetVeAksiyon = new JPanel();
        ozetVeAksiyon.setOpaque(false);
        ozetVeAksiyon.setLayout(new BoxLayout(ozetVeAksiyon, BoxLayout.Y_AXIS));

        lblAraToplam = new JLabel("Ara Toplam: 0,00 TL");
        lblAraToplam.setFont(Tema.NORMAL);
        lblAraToplam.setForeground(Tema.YAZI_SOLUK);

        lblIndirimliToplam = new JLabel("Ödenecek Tutar: 0,00 TL");
        lblIndirimliToplam.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblIndirimliToplam.setForeground(Tema.YAZI);

        JPanel butonSatiri = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        butonSatiri.setOpaque(false);

        JButton btnKapat = Tema.ikincilButon("Alışverişe Dön");
        btnKapat.addActionListener(e -> dispose());

        JButton btnOnayla = Tema.buton("Siparişi Tamamla");
        btnOnayla.addActionListener(e -> siparisiTamamla());

        butonSatiri.add(btnKapat);
        butonSatiri.add(btnOnayla);

        ozetVeAksiyon.add(lblAraToplam);
        ozetVeAksiyon.add(Box.createVerticalStrut(2));
        ozetVeAksiyon.add(lblIndirimliToplam);
        ozetVeAksiyon.add(Box.createVerticalStrut(8));
        ozetVeAksiyon.add(butonSatiri);

        altKart.add(kuponPaneli, BorderLayout.WEST);
        altKart.add(ozetVeAksiyon, BorderLayout.EAST);
        return altKart;
    }

    private void siparisGecmisiniAc() {
        JDialog pencere = new JDialog(this, "NovaSepet - Sipariş Geçmişi", true);
        pencere.setSize(1080, 540);
        pencere.setMinimumSize(new Dimension(920, 440));
        pencere.setLocationRelativeTo(this);

        JPanel zemin = Tema.degradeArkaPlanPaneli();
        zemin.setLayout(new BorderLayout(12, 12));
        zemin.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        pencere.setContentPane(zemin);

        JPanel kart = Tema.buzluKartPaneli(18);
        kart.setLayout(new BorderLayout(0, 8));
        kart.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] kolonlar = {"Sipariş No", "Müşteri", "Ürünler", "Tutar", "Durum"};
        DefaultTableModel model = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<Object> kayitlar = siparisKayitlariniTopla();
        int sira = 1;
        for (Object obj : kayitlar) {
            if (obj != null) {
                String hamMetin = obj.toString().trim();
                String[] satir = siparisSatirinaAyir(hamMetin, sira++);
                model.addRow(satir);
            }
        }

        JTable gecmisTablosu = new JTable(model);
        gecmisTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tema.tabloAyarla(gecmisTablosu);
        gecmisTablosu.setRowHeight(32);
        gecmisTablosu.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        TableColumnModel cm = gecmisTablosu.getColumnModel();
        cm.getColumn(0).setPreferredWidth(105);
        cm.getColumn(1).setPreferredWidth(110);
        cm.getColumn(2).setPreferredWidth(520);
        cm.getColumn(3).setPreferredWidth(155);
        cm.getColumn(4).setPreferredWidth(130);

        JScrollPane kaydirma = new JScrollPane(
                gecmisTablosu,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        kaydirma.setBorder(null);
        kaydirma.getViewport().setBackground(Color.WHITE);

        kart.add(kaydirma, BorderLayout.CENTER);

        JButton btnKapat = Tema.ikincilButon("Kapat");
        btnKapat.addActionListener(e -> pencere.dispose());
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        alt.setOpaque(false);
        alt.add(btnKapat);

        zemin.add(kart, BorderLayout.CENTER);
        zemin.add(alt, BorderLayout.SOUTH);
        pencere.setVisible(true);
    }

    private String[] siparisSatirinaAyir(String metin, int sira) {
        if (!metin.contains("|")) {
            return new String[]{"#" + sira, "-", metin, "-", "-"};
        }
        String siparisNo = "#" + sira;
        String musteri = "-";
        String urunler = "-";
        String tutar = "-";
        String durum = "-";

        String[] parcalar = metin.split("\\|");
        for (String p : parcalar) {
            String parca = p.trim();
            String lower = parca.toLowerCase();
            if (lower.startsWith("sipariş") || lower.startsWith("siparis")) {
                siparisNo = parca.replaceFirst("(?i)^sipari[şs]\\s*", "").trim();
            } else if (lower.startsWith("müşteri:") || lower.startsWith("musteri:")) {
                musteri = parca.substring(parca.indexOf(':') + 1).trim();
            } else if (lower.startsWith("ürünler:") || lower.startsWith("urunler:")) {
                urunler = parca.substring(parca.indexOf(':') + 1).trim();
            } else if (lower.startsWith("tutar:")) {
                tutar = parca.substring(parca.indexOf(':') + 1).trim();
            } else if (lower.startsWith("durum:")) {
                durum = parca.substring(parca.indexOf(':') + 1).trim();
            } else if ("-".equals(urunler)) {
                urunler = parca;
            }
        }
        return new String[]{siparisNo, musteri, urunler, tutar, durum};
    }

    private List<Object> siparisKayitlariniTopla() {
        List<Object> sonuc = new ArrayList<>();
        if (siparisYoneticisi != null) {
            for (String adayMetot : new String[]{
                    "getSiparisGecmisi", "getGecmisSiparisler", "getTumSiparisler", "siparisleriGetir"
            }) {
                try {
                    Method m = siparisYoneticisi.getClass().getMethod(adayMetot);
                    Object donen = m.invoke(siparisYoneticisi);
                    if (donen instanceof Collection<?>) {
                        sonuc.addAll((Collection<?>) donen);
                        return sonuc;
                    }
                } catch (Exception ignored) {
                }
            }
        }
        if (sistem != null && sistem.getSiparisKuyrugu() != null) {
            try {
                Field frontField = sistem.getSiparisKuyrugu().getClass().getDeclaredField("front");
                frontField.setAccessible(true);
                Object dugum = frontField.get(sistem.getSiparisKuyrugu());
                while (dugum != null) {
                    Field veriField = dugum.getClass().getDeclaredField("veri");
                    veriField.setAccessible(true);
                    Object veri = veriField.get(dugum);
                    if (veri != null) {
                        sonuc.add(veri);
                    }
                    Field sonrakiField = dugum.getClass().getDeclaredField("sonraki");
                    sonrakiField.setAccessible(true);
                    dugum = sonrakiField.get(dugum);
                }
            } catch (Exception ignored) {
            }
        }
        return sonuc;
    }

    private void kuponUygula() {
        String kod = txtKupon.getText().trim();
        if (kod.isEmpty()) {
            hata("Lütfen bir kupon kodu girin.");
            return;
        }
        try {
            Method m = sepet.getClass().getMethod("kuponUygula", String.class);
            Object sonuc = m.invoke(sepet, kod);
            if (sonuc instanceof Boolean && !((Boolean) sonuc)) {
                hata("Kupon kodu geçersiz veya uygulanamadı.");
            } else {
                Tema.mesajGoster(this, "Kupon", "Kupon kodu işlendi: " + kod, false);
            }
        } catch (Exception e) {
            hata("Kupon uygulanırken bir sorun oluştu.");
        }
        ekraniYenile();
    }

    private void seciliUrunuCikar() {
        int secili = tablo.getSelectedRow();
        if (secili < 0) {
            hata("Önce sepetten çıkarılacak ürünü seçin.");
            return;
        }
        int urunId = Integer.parseInt(String.valueOf(tabloModeli.getValueAt(secili, 0)));
        sepet.sepettenCikar(urunId);
        ekraniYenile();
    }

    private void sonIslemiGeriAl() {
        BagliListe katalog = (sistem != null) ? sistem.getUrunListesi() : null;
        boolean geriAlindi = sepet.sonIslemiGeriAl(katalog);

        if (!geriAlindi) {
            hata("Geri alınacak bir sepet işlemi bulunamadı veya işlem geri alınamadı.");
            return;
        }

        if (katalog != null) {
            ArayuzYardimcisi.urunleriKaydet(katalog);
        }
        ekraniYenile();
        Tema.mesajGoster(this, "Geri Alındı", "Son sepet işlemi geri alındı.", false);
    }

    private void siparisiTamamla() {
        if (sepet.bosMu()) {
            hata("Sepetiniz boş.");
            return;
        }

        double beklenenTutar = sepet.indirimliToplamTutar();
        boolean onay = Tema.onaySor(this, "Siparişi Onayla",
                "Toplam " + Tema.para(beklenenTutar) + " tutarındaki sipariş onaylansın mı?");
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
            kullanici.butceDus(beklenenTutar);
        }
        sepet.sepetiTemizle();
        ArayuzYardimcisi.kullaniciGuncelle(kullanici);
        ArayuzYardimcisi.urunleriKaydet(sistem.getUrunListesi());

        int no = siparisNoAl(siparis);
        Tema.mesajGoster(this, "Sipariş Onaylandı",
                "Siparişiniz alındı!\nSipariş No: #" + no
                        + "\nÖdenen Tutar: " + Tema.para(beklenenTutar)
                        + "\nKalan Bütçe: " + Tema.para(kullanici.getButce()),
                false);
        dispose();
    }

    private int siparisNoAl(Siparis s) {
        try {
            return (Integer) s.getClass().getMethod("getId").invoke(s);
        } catch (Exception ignored) {
        }
        try {
            return (Integer) s.getClass().getMethod("getSiparisId").invoke(s);
        } catch (Exception ignored) {
        }
        return 1;
    }

    private void ekraniYenile() {
        tabloModeli.setRowCount(0);
        for (SepetElemani eleman : sepetElemanlariniGetir()) {
            if (eleman != null && eleman.getUrun() != null) {
                Urun u = eleman.getUrun();
                int adet = eleman.getAdet();
                tabloModeli.addRow(new Object[]{
                        u.getId(),
                        u.getAd(),
                        Tema.para(u.getFiyat()),
                        adet,
                        Tema.para(u.getFiyat() * adet)
                });
            }
        }
        lblAraToplam.setText("Ara Toplam: " + Tema.para(sepet.toplamTutar()));
        lblIndirimliToplam.setText("Ödenecek Tutar: " + Tema.para(sepet.indirimliToplamTutar()));
        lblBakiye.setText("Mevcut Bütçe: " + Tema.para(kullanici.getButce()));
    }

    private List<SepetElemani> sepetElemanlariniGetir() {
        List<SepetElemani> liste = new ArrayList<>();
        try {
            Field headField = Sepet.class.getDeclaredField("head");
            headField.setAccessible(true);
            Object dugum = headField.get(sepet);
            while (dugum != null) {
                Field veriField = dugum.getClass().getDeclaredField("veri");
                veriField.setAccessible(true);
                Object veri = veriField.get(dugum);
                if (veri instanceof SepetElemani) {
                    liste.add((SepetElemani) veri);
                }
                Field sonrakiField = dugum.getClass().getDeclaredField("sonraki");
                sonrakiField.setAccessible(true);
                dugum = sonrakiField.get(dugum);
            }
        } catch (Exception ignored) {
        }
        return liste;
    }

    private void hata(String mesaj) {
        Tema.mesajGoster(this, "Uyarı", mesaj, true);
    }
}