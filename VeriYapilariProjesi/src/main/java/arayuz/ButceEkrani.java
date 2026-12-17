package arayuz;

import com.mycompany.veriyapilariprojesi.SistemYoneticisi;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import varliklar.Kullanici;

public class ButceEkrani extends JDialog {

    private final SistemYoneticisi sistem;
    private final Kullanici kullanici;
    private JLabel lblAktifButce;
    private JTextField txtEklenecekTutar;
    private JLabel lblKartAdi;
    private JLabel lblKartSonDort;
    private JLabel lblKartSahibi;
    private String seciliKartEtiketi = "NovaCard Platin (*1907)";
    private String seciliSonDort = "1907";

    public ButceEkrani(JFrame sahip, SistemYoneticisi sistem, Kullanici kullanici) {
        super(sahip, "Bütçe & Sanal Kart Yönetimi", true);
        this.sistem = sistem;
        this.kullanici = kullanici;

        setSize(820, 540);
        setResizable(false);
        setLocationRelativeTo(sahip);

        JPanel zemin = Tema.degradeArkaPlanPaneli();
        zemin.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel anaKart = Tema.buzluKartPaneli(24);
        anaKart.setLayout(new BorderLayout(0, 14));
        anaKart.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        anaKart.add(ustBaslikOlustur(), BorderLayout.NORTH);
        anaKart.add(ortaBolumOlustur(), BorderLayout.CENTER);
        anaKart.add(altAktarimBolumuOlustur(), BorderLayout.SOUTH);

        zemin.add(anaKart, BorderLayout.CENTER);
        setContentPane(zemin);
    }

    private JPanel ustBaslikOlustur() {
        JPanel ust = new JPanel(new BorderLayout());
        ust.setOpaque(false);

        JLabel lblBaslik = new JLabel("Bütçe & Sanal Kart Yönetimi");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblBaslik.setForeground(Tema.YAZI);

        JButton btnKatalog = Tema.ikincilButon("← Katalog");
        btnKatalog.addActionListener(e -> dispose());

        ust.add(lblBaslik, BorderLayout.WEST);
        ust.add(btnKatalog, BorderLayout.EAST);
        return ust;
    }

    private JPanel ortaBolumOlustur() {
        JPanel orta = new JPanel();
        orta.setOpaque(false);
        orta.setLayout(new BoxLayout(orta, BoxLayout.Y_AXIS));

        JPanel ustSatir = new JPanel(new GridLayout(1, 2, 16, 0));
        ustSatir.setOpaque(false);
        ustSatir.add(sanalKartPaneliOlustur());
        ustSatir.add(aktifButcePaneliOlustur());

        orta.add(ustSatir);
        orta.add(Box.createVerticalStrut(12));
        orta.add(odemeKaynagiPaneliOlustur());
        return orta;
    }

    private JPanel sanalKartPaneliOlustur() {
        JPanel kart = new JPanel(new BorderLayout()) {
            {
                setOpaque(false);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                GradientPaint gp = new GradientPaint(0, 0, new Color(66, 56, 108), w, h, new Color(118, 86, 134));
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 20, 20));

                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.22f));
                g2.setColor(new Color(244, 143, 128));
                g2.fillOval(w - 110, -25, 140, 140);
                g2.setColor(new Color(216, 232, 246));
                g2.fillOval(w - 75, h - 75, 120, 120);

                g2.setComposite(AlphaComposite.SrcOver);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        kart.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel kartUst = new JPanel(new BorderLayout());
        kartUst.setOpaque(false);

        lblKartAdi = new JLabel("NovaCard Platin");
        lblKartAdi.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblKartAdi.setForeground(Color.WHITE);

        JLabel lblPay = new JLabel("NOVA PAY");
        lblPay.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPay.setForeground(new Color(255, 228, 220));

        kartUst.add(lblKartAdi, BorderLayout.WEST);
        kartUst.add(lblPay, BorderLayout.EAST);

        JPanel chipVeNumara = new JPanel();
        chipVeNumara.setOpaque(false);
        chipVeNumara.setLayout(new BoxLayout(chipVeNumara, BoxLayout.Y_AXIS));

        JLabel lblChip = new JLabel("  [≡]  ");
        lblChip.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblChip.setForeground(new Color(45, 40, 60));
        lblChip.setOpaque(true);
        lblChip.setBackground(new Color(235, 215, 145));
        lblChip.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
        lblChip.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblKartSonDort = new JLabel("4543  ••••  ••••  1907");
        lblKartSonDort.setFont(new Font("Consolas", Font.BOLD, 18));
        lblKartSonDort.setForeground(Color.WHITE);
        lblKartSonDort.setAlignmentX(Component.LEFT_ALIGNMENT);

        chipVeNumara.add(lblChip);
        chipVeNumara.add(Box.createVerticalStrut(10));
        chipVeNumara.add(lblKartSonDort);

        JPanel kartAlt = new JPanel(new BorderLayout());
        kartAlt.setOpaque(false);

        JPanel sahipKutusu = new JPanel();
        sahipKutusu.setOpaque(false);
        sahipKutusu.setLayout(new BoxLayout(sahipKutusu, BoxLayout.Y_AXIS));
        JLabel lblSahipBaslik = new JLabel("KART SAHİBİ");
        lblSahipBaslik.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblSahipBaslik.setForeground(new Color(225, 220, 240));
        lblKartSahibi = new JLabel(kullanici.getKullaniciAdi().toUpperCase());
        lblKartSahibi.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblKartSahibi.setForeground(Color.WHITE);
        sahipKutusu.add(lblSahipBaslik);
        sahipKutusu.add(lblKartSahibi);

        JPanel sktKutusu = new JPanel();
        sktKutusu.setOpaque(false);
        sktKutusu.setLayout(new BoxLayout(sktKutusu, BoxLayout.Y_AXIS));
        JLabel lblSktBaslik = new JLabel("SON KULLANMA");
        lblSktBaslik.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblSktBaslik.setForeground(new Color(225, 220, 240));
        JLabel lblSkt = new JLabel("09/29");
        lblSkt.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSkt.setForeground(Color.WHITE);
        sktKutusu.add(lblSktBaslik);
        sktKutusu.add(lblSkt);

        kartAlt.add(sahipKutusu, BorderLayout.WEST);
        kartAlt.add(sktKutusu, BorderLayout.EAST);

        kart.add(kartUst, BorderLayout.NORTH);
        kart.add(chipVeNumara, BorderLayout.CENTER);
        kart.add(kartAlt, BorderLayout.SOUTH);
        return kart;
    }

    private JPanel aktifButcePaneliOlustur() {
        JPanel panel = Tema.buzluKartPaneli(18);
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel lblBaslik = new JLabel("Aktif Kullanılabilir Bütçe");
        lblBaslik.setFont(Tema.NORMAL);
        lblBaslik.setForeground(Tema.YAZI_SOLUK);

        lblAktifButce = new JLabel(Tema.para(kullanici.getButce()));
        lblAktifButce.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblAktifButce.setForeground(new Color(88, 72, 130));

        JPanel ustKisim = new JPanel();
        ustKisim.setOpaque(false);
        ustKisim.setLayout(new BoxLayout(ustKisim, BoxLayout.Y_AXIS));
        ustKisim.add(lblBaslik);
        ustKisim.add(Box.createVerticalStrut(4));
        ustKisim.add(lblAktifButce);

        JPanel hizliAlan = new JPanel();
        hizliAlan.setOpaque(false);
        hizliAlan.setLayout(new BoxLayout(hizliAlan, BoxLayout.Y_AXIS));

        JLabel lblHizli = new JLabel("Hızlı Tutar Seç:");
        lblHizli.setFont(Tema.KALIN);
        lblHizli.setForeground(Tema.YAZI);
        lblHizli.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel butonSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        butonSatiri.setOpaque(false);
        butonSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btn500 = Tema.ikincilButon("+500 TL");
        JButton btn1000 = Tema.ikincilButon("+1000 TL");
        JButton btn2500 = Tema.ikincilButon("+2500 TL");

        btn500.addActionListener(e -> txtEklenecekTutar.setText("500"));
        btn1000.addActionListener(e -> txtEklenecekTutar.setText("1000"));
        btn2500.addActionListener(e -> txtEklenecekTutar.setText("2500"));

        butonSatiri.add(btn500);
        butonSatiri.add(btn1000);
        butonSatiri.add(btn2500);

        hizliAlan.add(lblHizli);
        hizliAlan.add(butonSatiri);

        panel.add(ustKisim, BorderLayout.NORTH);
        panel.add(hizliAlan, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel odemeKaynagiPaneliOlustur() {
        JPanel panel = Tema.buzluKartPaneli(18);
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblBaslik = new JLabel("Ödeme Kaynağı Seçin (Kayıtlı Kartlar veya Yeni Kart)");
        lblBaslik.setFont(Tema.KALIN);
        lblBaslik.setForeground(Tema.YAZI);

        JPanel satir = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        satir.setOpaque(false);

        JButton btnKart1 = Tema.buton("NovaCard Platin (*1907)");
        JButton btnKart2 = Tema.ikincilButon("Öğrenci Sanal Kart (*4420)");
        JButton btnYeniKart = Tema.ikincilButon("+ Yeni Kart Gir");

        btnKart1.addActionListener(e -> kartSec("NovaCard Platin", "1907", "NovaCard Platin (*1907)"));
        btnKart2.addActionListener(e -> kartSec("Öğrenci Sanal Kart", "4420", "Öğrenci Sanal Kart (*4420)"));
        btnYeniKart.addActionListener(e -> {
            String yeniSonDort = Tema.girisIste(this, "Yeni Kart",
                    "Kartın son 4 hanesini girin:", "8841");
            if (yeniSonDort != null && !yeniSonDort.trim().isEmpty()) {
                String temiz = yeniSonDort.trim();
                kartSec("Sanal Kart", temiz, "Sanal Kart (*" + temiz + ")");
            }
        });

        satir.add(btnKart1);
        satir.add(btnKart2);
        satir.add(btnYeniKart);

        panel.add(lblBaslik, BorderLayout.NORTH);
        panel.add(satir, BorderLayout.CENTER);
        return panel;
    }

    private void kartSec(String ad, String sonDort, String etiket) {
        this.seciliKartEtiketi = etiket;
        this.seciliSonDort = sonDort;
        lblKartAdi.setText(ad);
        lblKartSonDort.setText("4543  ••••  ••••  " + sonDort);
    }

    private JPanel altAktarimBolumuOlustur() {
        JPanel alt = Tema.buzluKartPaneli(18);
        alt.setLayout(new BorderLayout(12, 6));
        alt.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        txtEklenecekTutar = new JTextField();
        Tema.alanAyarla(txtEklenecekTutar);
        txtEklenecekTutar.setToolTipText("Eklenecek tutar (TL)");

        JButton btnAktar = Tema.buton("Karttan Bütçeye Aktar");
        btnAktar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAktar.addActionListener(e -> karttanButceyeAktar());
        getRootPane().setDefaultButton(btnAktar);

        JLabel lblAltNot = new JLabel("Seçili kaynak: " + seciliKartEtiketi + " • Tutar bütçeye eklenir ve kaydedilir.",
                SwingConstants.LEFT);
        lblAltNot.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblAltNot.setForeground(Tema.YAZI_SOLUK);

        alt.add(txtEklenecekTutar, BorderLayout.CENTER);
        alt.add(btnAktar, BorderLayout.EAST);
        alt.add(lblAltNot, BorderLayout.SOUTH);
        return alt;
    }

    private void karttanButceyeAktar() {
        String giris = txtEklenecekTutar.getText().trim().replace(',', '.');
        if (giris.isEmpty()) {
            Tema.mesajGoster(this, "Uyarı", "Lütfen eklenecek tutarı girin.", true);
            return;
        }
        try {
            double eklenecek = Double.parseDouble(giris);
            if (eklenecek <= 0) {
                Tema.mesajGoster(this, "Uyarı", "Eklenecek tutar 0'dan büyük olmalıdır.", true);
                return;
            }
            kullanici.setButce(kullanici.getButce() + eklenecek);
            // Kalıcı kayıt: Zeki'nin DosyaYoneticisi sınıfı
            sistem.getDosyaYoneticisi().kullaniciGuncelle(kullanici);
            lblAktifButce.setText(Tema.para(kullanici.getButce()));
            Tema.mesajGoster(this, "Bakiye Yüklendi",
                    seciliKartEtiketi + " üzerinden " + Tema.para(eklenecek)
                            + " bütçeye eklendi.\nGüncel Bütçe: " + Tema.para(kullanici.getButce()),
                    false);
            dispose();
        } catch (NumberFormatException ex) {
            Tema.mesajGoster(this, "Uyarı", "Lütfen geçerli bir sayı girin.", true);
        }
    }
}