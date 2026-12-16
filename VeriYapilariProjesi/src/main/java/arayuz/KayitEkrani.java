package arayuz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import varliklar.Kullanici;

public class KayitEkrani extends JDialog {

    private JTextField txtAd;
    private JPasswordField txtSifre;
    private JPasswordField txtSifreTekrar;
    private JTextField txtButce;
    private boolean saticiSecili = false;
    private JButton btnAliciSec;
    private JButton btnSaticiSec;

    public KayitEkrani(JFrame sahip) {
        super(sahip, "Yeni Hesap Kaydı", true);

        setSize(440, 595);
        setResizable(false);
        setLocationRelativeTo(sahip);

        JPanel zemin = Tema.degradeArkaPlanPaneli();
        zemin.setLayout(new BorderLayout());
        zemin.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel panel = Tema.buzluKartPaneli(22);
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel lblBaslik = new JLabel("Kayıt Ol");
        lblBaslik.setFont(Tema.BASLIK);
        lblBaslik.setForeground(Tema.YAZI);

        txtAd = new JTextField();
        txtSifre = new JPasswordField();
        txtSifreTekrar = new JPasswordField();
        txtButce = new JTextField("0");
        Tema.alanAyarla(txtAd);
        Tema.alanAyarla(txtSifre);
        Tema.alanAyarla(txtSifreTekrar);
        Tema.alanAyarla(txtButce);

        JLabel lblAdIpucu = silikIpucu("En az 6 karakter olmalıdır.");
        JLabel lblSifreIpucu = silikIpucu("En az 4 karakter olmalıdır.");

        JPanel rolSecimPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        rolSecimPaneli.setOpaque(false);

        btnAliciSec = rolButonuOlustur("Alıcı", true);
        btnSaticiSec = rolButonuOlustur("Satıcı", false);

        btnAliciSec.addActionListener(e -> rolAyarla(false));
        btnSaticiSec.addActionListener(e -> rolAyarla(true));

        rolSecimPaneli.add(btnAliciSec);
        rolSecimPaneli.add(btnSaticiSec);

        JButton btnKayit = Tema.buton("Kaydı Tamamla");
        JButton btnIptal = Tema.ikincilButon("Vazgeç");
        btnKayit.addActionListener(e -> kayitOl());
        btnIptal.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnKayit);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(3, 20, 3, 20);

        int satir = 0;
        g.gridy = satir++;
        g.insets = new Insets(4, 20, 10, 20);
        panel.add(lblBaslik, g);
        g.insets = new Insets(3, 20, 3, 20);

        g.gridy = satir++;
        panel.add(etiket("Hesap Türü"), g);
        g.gridy = satir++;
        panel.add(rolSecimPaneli, g);

        g.gridy = satir++;
        panel.add(etiket("Kullanıcı Adı"), g);
        g.gridy = satir++;
        panel.add(txtAd, g);
        g.gridy = satir++;
        g.insets = new Insets(0, 20, 4, 20);
        panel.add(lblAdIpucu, g);
        g.insets = new Insets(3, 20, 3, 20);

        g.gridy = satir++;
        panel.add(etiket("Şifre"), g);
        g.gridy = satir++;
        panel.add(txtSifre, g);
        g.gridy = satir++;
        g.insets = new Insets(0, 20, 4, 20);
        panel.add(lblSifreIpucu, g);
        g.insets = new Insets(3, 20, 3, 20);

        g.gridy = satir++;
        panel.add(etiket("Şifre Tekrar"), g);
        g.gridy = satir++;
        panel.add(txtSifreTekrar, g);

        g.gridy = satir++;
        panel.add(etiket("Başlangıç Bütçesi (TL)"), g);
        g.gridy = satir++;
        panel.add(txtButce, g);

        g.gridy = satir++;
        g.insets = new Insets(14, 20, 3, 20);
        panel.add(btnKayit, g);

        g.gridy = satir++;
        g.insets = new Insets(3, 20, 3, 20);
        panel.add(btnIptal, g);

        zemin.add(panel, BorderLayout.CENTER);
        setContentPane(zemin);
    }

    private JButton rolButonuOlustur(final String yazi, final boolean aktif) {
        final JButton b = new JButton(yazi) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean secili = ("Satıcı".equals(getText()) && saticiSecili)
                        || ("Alıcı".equals(getText()) && !saticiSecili);
                if (secili) {
                    g2.setPaint(new GradientPaint(0, 0, Tema.VURGU_MERCAN, getWidth(), getHeight(),
                            new Color(247, 168, 152)));
                } else {
                    g2.setColor(new Color(255, 255, 255, 210));
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                if (!secili) {
                    g2.setColor(new Color(212, 204, 228));
                    g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 16, 16));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(Tema.KALIN);
        b.setForeground(aktif ? Color.WHITE : Tema.YAZI);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void rolAyarla(boolean satici) {
        this.saticiSecili = satici;
        btnAliciSec.setForeground(!saticiSecili ? Color.WHITE : Tema.YAZI);
        btnSaticiSec.setForeground(saticiSecili ? Color.WHITE : Tema.YAZI);
        btnAliciSec.repaint();
        btnSaticiSec.repaint();
    }

    private JLabel etiket(String yazi) {
        JLabel l = new JLabel(yazi);
        l.setFont(Tema.KALIN);
        l.setForeground(Tema.YAZI);
        return l;
    }

    private JLabel silikIpucu(String yazi) {
        JLabel l = new JLabel(yazi);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(Tema.YAZI_SOLUK);
        return l;
    }

    private void kayitOl() {
        String ad = txtAd.getText().trim();
        String sifre = new String(txtSifre.getPassword());
        String sifreTekrar = new String(txtSifreTekrar.getPassword());

        if (ad.isEmpty() || sifre.isEmpty()) {
            uyari("Kullanıcı adı ve şifre boş bırakılamaz.");
            return;
        }
        if (ad.length() < 6) {
            uyari("Kullanıcı adı en az 6 karakter olmalıdır.");
            return;
        }
        if (sifre.length() < 4) {
            uyari("Şifre en az 4 karakter olmalıdır.");
            return;
        }
        if (ad.contains(";") || sifre.contains(";")) {
            uyari("Kullanıcı adı ve şifre noktalı virgül (;) içeremez.");
            return;
        }
        if (!sifre.equals(sifreTekrar)) {
            uyari("Şifreler birbiriyle aynı değil.");
            return;
        }

        double butce = 0.0;
        String butceMetni = txtButce.getText().trim().replace(',', '.');
        if (!butceMetni.isEmpty()) {
            try {
                butce = Double.parseDouble(butceMetni);
            } catch (NumberFormatException e) {
                uyari("Bütçe alanına geçerli bir sayı girin.");
                return;
            }
        }
        if (butce < 0) {
            uyari("Bütçe negatif olamaz.");
            return;
        }

        String rol = saticiSecili ? "ADMIN" : "MUSTERI";
        Kullanici yeni = new Kullanici(ad, sifre, rol, butce);
        if (yeni.getKullaniciAdi().isEmpty()) {
            uyari("Geçerli bir kullanıcı adı girin.");
            return;
        }

        if (ArayuzYardimcisi.kullaniciBul(yeni.getKullaniciAdi()) != null) {
            uyari("Bu kullanıcı adı zaten kayıtlı. Başka bir ad deneyin.");
            return;
        }

        ArayuzYardimcisi.kullaniciEkle(yeni);
        Tema.mesajGoster(this, "Bilgi",
                (saticiSecili ? "Satıcı" : "Alıcı") + " kaydı başarılı! Şimdi giriş yapabilirsiniz.",
                false);
        dispose();
    }

    private void uyari(String mesaj) {
        Tema.mesajGoster(this, "Uyarı", mesaj, true);
    }
}