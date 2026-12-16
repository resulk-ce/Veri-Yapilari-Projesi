package arayuz;

import com.mycompany.veriyapilariprojesi.SistemYoneticisi;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import varliklar.Kullanici;
import varliklar.Urun;
import veriyapilari.SiparisYoneticisi;

public class GirisEkrani extends JFrame {

    private SistemYoneticisi sistem;
    private SiparisYoneticisi siparisYoneticisi;

    private JTextField txtKullaniciAdi;
    private JPasswordField txtSifre;

    public GirisEkrani(SistemYoneticisi sistem, SiparisYoneticisi siparisYoneticisi) {
        this.sistem = sistem;
        this.siparisYoneticisi = siparisYoneticisi;

        setTitle("NovaSepet - Giriş");
        setSize(820, 470);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel zemin = Tema.degradeArkaPlanPaneli();
        zemin.setLayout(new GridLayout(1, 2, 18, 0));
        zemin.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        setContentPane(zemin);

        zemin.add(solPaneliOlustur());
        zemin.add(sagPaneliOlustur());
    }

    private JPanel solPaneliOlustur() {
        JPanel sol = Tema.buzluKartPaneli(24);
        sol.setLayout(new GridBagLayout());
        sol.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel lblRozet = new JLabel("NOVASEPET • KAMPÜS");
        lblRozet.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRozet.setForeground(new Color(104, 84, 148));

        JLabel lblBaslik = new JLabel("NovaSepet", SwingConstants.CENTER);
        lblBaslik.setFont(Tema.BASLIK.deriveFont(34f));
        lblBaslik.setForeground(Tema.YAZI);

        JLabel lblAlt = new JLabel("Satış ve Alışveriş Sepeti Uygulaması", SwingConstants.CENTER);
        lblAlt.setFont(Tema.NORMAL);
        lblAlt.setForeground(Tema.YAZI_SOLUK);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.insets = new Insets(6, 10, 6, 10);
        g.gridy = 0;
        sol.add(lblRozet, g);
        g.gridy = 1;
        sol.add(lblBaslik, g);
        g.gridy = 2;
        sol.add(lblAlt, g);
        return sol;
    }

    private JPanel sagPaneliOlustur() {
        JPanel sag = Tema.buzluKartPaneli(24);
        sag.setLayout(new GridBagLayout());
        sag.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblGiris = new JLabel("Giriş Yap");
        lblGiris.setFont(Tema.BASLIK);
        lblGiris.setForeground(Tema.YAZI);

        JLabel lblAd = new JLabel("Kullanıcı Adı");
        lblAd.setFont(Tema.KALIN);
        lblAd.setForeground(Tema.YAZI);
        JLabel lblSifre = new JLabel("Şifre");
        lblSifre.setFont(Tema.KALIN);
        lblSifre.setForeground(Tema.YAZI);

        txtKullaniciAdi = new JTextField();
        Tema.alanAyarla(txtKullaniciAdi);
        txtSifre = new JPasswordField();
        Tema.alanAyarla(txtSifre);

        JButton btnGiris = Tema.buton("Giriş Yap");
        JButton btnKayit = Tema.ikincilButon("Kayıt Ol");

        btnGiris.addActionListener(e -> girisYap());
        btnKayit.addActionListener(e -> kayitPenceresiniAc());
        getRootPane().setDefaultButton(btnGiris);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 24, 5, 24);

        g.gridy = 0;
        g.insets = new Insets(5, 24, 16, 24);
        sag.add(lblGiris, g);
        g.insets = new Insets(4, 24, 4, 24);
        g.gridy = 1;
        sag.add(lblAd, g);
        g.gridy = 2;
        sag.add(txtKullaniciAdi, g);
        g.gridy = 3;
        sag.add(lblSifre, g);
        g.gridy = 4;
        sag.add(txtSifre, g);
        g.gridy = 5;
        g.insets = new Insets(16, 24, 5, 24);
        sag.add(btnGiris, g);
        g.gridy = 6;
        g.insets = new Insets(4, 24, 4, 24);
        sag.add(btnKayit, g);
        return sag;
    }

    private void girisYap() {
        String ad = txtKullaniciAdi.getText().trim();
        String sifre = new String(txtSifre.getPassword());

        if (ad.isEmpty() || sifre.isEmpty()) {
            Tema.mesajGoster(this, "Uyarı", "Kullanıcı adı ve şifre boş bırakılamaz.", true);
            return;
        }

        Kullanici kullanici = ArayuzYardimcisi.kullaniciBul(ad);
        if (kullanici == null || !kullanici.sifreDogrula(sifre)) {
            Tema.mesajGoster(this, "Giriş Başarısız", "Kullanıcı adı veya şifre hatalı!", true);
            txtSifre.setText("");
            return;
        }

        new AnaEkran(sistem, siparisYoneticisi, kullanici).setVisible(true);
        dispose();
    }

    private void kayitPenceresiniAc() {
        new KayitEkrani(this).setVisible(true);
    }


    public static void main(String[] args) {
        Tema.temaYukle();
        SwingUtilities.invokeLater(() -> {
            SistemYoneticisi sistem = new SistemYoneticisi();
            sistem.sistemiBaslat();

            // sistem.sistemiBaslat() zaten ürünleri yüklediyse aynı ID'li ürünleri tekrar ekleme
            Urun[] urunler = ArayuzYardimcisi.urunleriOku();
            for (int i = 0; i < urunler.length; i++) {
                if (urunler[i] != null && sistem.urunAra(urunler[i].getId()) == null) {
                    sistem.urunEkle(urunler[i]);
                }
            }

            SiparisYoneticisi siparisYoneticisi = new SiparisYoneticisi(
                    sistem.getSiparisKuyrugu(), sistem.getIslemYigini());
            new GirisEkrani(sistem, siparisYoneticisi).setVisible(true);
        });
    }
}