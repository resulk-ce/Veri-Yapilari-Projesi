package arayuz;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.table.JTableHeader;

public class Tema {

    public static final Color GRADIENT_SOL_UST = new Color(235, 226, 248);
    public static final Color GRADIENT_ORTA = new Color(252, 232, 224);
    public static final Color GRADIENT_SAG_ALT = new Color(216, 232, 246);

    public static final Color CAM_YUZEY = new Color(255, 252, 250, 195);
    public static final Color CAM_KART = new Color(255, 255, 255, 228);
    public static final Color CAM_KENARLIK = new Color(255, 255, 255, 240);
    public static final Color VURGU_MERCAN = new Color(244, 143, 128);
    public static final Color VURGU_MERCAN_KOYU = new Color(224, 112, 98);
    public static final Color VURGU_LILA = new Color(185, 165, 224);
    public static final Color YAZI = new Color(34, 38, 48);
    public static final Color YAZI_SOLUK = new Color(108, 114, 128);
    public static final Color KIRMIZI = new Color(198, 40, 40);

    public static final Color TURUNCU = VURGU_MERCAN;
    public static final Color KOYU_TURUNCU = VURGU_MERCAN_KOYU;
    public static final Color ACIK_TURUNCU = new Color(255, 228, 220);
    public static final Color ZEMIN = GRADIENT_ORTA;

    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font KALIN = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font BASLIK = new Font("Segoe UI", Font.BOLD, 24);

    public static void temaYukle() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Tema yüklenemedi: " + e.getMessage());
        }
        UIManager.put("OptionPane.messageFont", NORMAL);
        UIManager.put("OptionPane.buttonFont", KALIN);
    }

    public static JPanel degradeArkaPlanPaneli() {
        return new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();

                GradientPaint gp1 = new GradientPaint(0, 0, GRADIENT_SOL_UST, w * 0.65f, h * 0.55f, GRADIENT_ORTA);
                g2.setPaint(gp1);
                g2.fillRect(0, 0, w, h);

                GradientPaint gp2 = new GradientPaint(w * 0.45f, h * 0.35f, new Color(216, 232, 246, 175), w, h, GRADIENT_SAG_ALT);
                g2.setPaint(gp2);
                g2.fillRect(0, 0, w, h);
                g2.dispose();
            }
        };
    }

    public static JPanel buzluKartPaneli(int yaricap) {
        return new JPanel() {
            {
                setOpaque(false);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                g2.setColor(new Color(40, 45, 65, 18));
                g2.fill(new RoundRectangle2D.Float(2, 4, w - 4, h - 4, yaricap, yaricap));

                g2.setColor(CAM_KART);
                g2.fill(new RoundRectangle2D.Float(0, 0, w - 2, h - 2, yaricap, yaricap));

                g2.setComposite(AlphaComposite.SrcOver);
                g2.setStroke(new BasicStroke(1.2f));
                g2.setColor(CAM_KENARLIK);
                g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f, w - 3.2f, h - 3.2f, yaricap, yaricap));
                g2.dispose();
                super.paintComponent(g);
            }
        };
    }

    public static JButton buton(String yazi) {
        final JButton b = new JButton(yazi) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c1 = getModel().isRollover() ? VURGU_MERCAN_KOYU : VURGU_MERCAN;
                Color c2 = getModel().isRollover() ? VURGU_MERCAN : new Color(247, 168, 152);
                g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(KALIN);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton ikincilButon(String yazi) {
        final JButton b = new JButton(yazi) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? ACIK_TURUNCU : new Color(255, 255, 255, 210));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(new Color(212, 204, 228));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 16, 16));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(KALIN);
        b.setForeground(YAZI);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static void alanAyarla(JTextField alan) {
        alan.setFont(NORMAL);
        alan.setForeground(YAZI);
        alan.setBackground(new Color(255, 255, 255, 225));
        alan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 210, 228), 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }

    public static void tabloAyarla(JTable tablo) {
        tablo.setFont(NORMAL);
        tablo.setForeground(YAZI);
        tablo.setRowHeight(32);
        tablo.setGridColor(new Color(235, 232, 242));
        tablo.setShowVerticalLines(false);
        tablo.setSelectionBackground(ACIK_TURUNCU);
        tablo.setSelectionForeground(YAZI);
        JTableHeader baslik = tablo.getTableHeader();
        baslik.setFont(KALIN);
        baslik.setBackground(new Color(245, 240, 250));
        baslik.setForeground(YAZI);
        baslik.setReorderingAllowed(false);
    }

    public static JPanel baslikPaneli() {
        JPanel p = buzluKartPaneli(20);
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        return p;
    }

    public static void mesajGoster(Component sahip, String baslik, String mesaj, boolean hataMi) {
        Window pencere = sahip instanceof Window
                ? (Window) sahip
                : (sahip != null ? SwingUtilities.getWindowAncestor(sahip) : null);

        final JDialog dialog = new JDialog(pencere, baslik, JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        JPanel zemin = degradeArkaPlanPaneli();
        zemin.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel kart = buzluKartPaneli(22);
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));
        kart.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel lblBaslik = new JLabel(baslik, SwingConstants.CENTER);
        lblBaslik.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBaslik.setForeground(hataMi ? KIRMIZI : YAZI);

        String htmlMesaj = "<html><div style='text-align:center; width:280px; line-height:1.4;'>"
                + mesaj.replace("\n", "<br>") + "</div></html>";
        JLabel lblMesaj = new JLabel(htmlMesaj, SwingConstants.CENTER);
        lblMesaj.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblMesaj.setFont(NORMAL);
        lblMesaj.setForeground(YAZI);

        JButton btnTamam = buton("Tamam");
        btnTamam.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnTamam.addActionListener(e -> dialog.dispose());

        kart.add(lblBaslik);
        kart.add(Box.createVerticalStrut(10));
        kart.add(lblMesaj);
        kart.add(Box.createVerticalStrut(16));
        kart.add(btnTamam);

        zemin.add(kart, BorderLayout.CENTER);
        dialog.setContentPane(zemin);
        dialog.setMinimumSize(new Dimension(360, 170));
        dialog.pack();
        dialog.setLocationRelativeTo(sahip);
        dialog.setVisible(true);
    }

    public static boolean onaySor(Component sahip, String baslik, String mesaj) {
        Window pencere = sahip instanceof Window
                ? (Window) sahip
                : (sahip != null ? SwingUtilities.getWindowAncestor(sahip) : null);

        final JDialog dialog = new JDialog(pencere, baslik, JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        final boolean[] sonuc = {false};

        JPanel zemin = degradeArkaPlanPaneli();
        zemin.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel kart = buzluKartPaneli(22);
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));
        kart.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel lblBaslik = new JLabel(baslik, SwingConstants.CENTER);
        lblBaslik.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBaslik.setForeground(YAZI);

        String htmlMesaj = "<html><div style='text-align:center; width:290px; line-height:1.4;'>"
                + mesaj.replace("\n", "<br>") + "</div></html>";
        JLabel lblMesaj = new JLabel(htmlMesaj, SwingConstants.CENTER);
        lblMesaj.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblMesaj.setFont(NORMAL);
        lblMesaj.setForeground(YAZI);

        JPanel butonPaneli = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        butonPaneli.setOpaque(false);
        butonPaneli.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnEvet = buton("Evet");
        JButton btnHayir = ikincilButon("Hayır");

        btnEvet.addActionListener(e -> {
            sonuc[0] = true;
            dialog.dispose();
        });
        btnHayir.addActionListener(e -> {
            sonuc[0] = false;
            dialog.dispose();
        });

        butonPaneli.add(btnEvet);
        butonPaneli.add(btnHayir);

        kart.add(lblBaslik);
        kart.add(Box.createVerticalStrut(10));
        kart.add(lblMesaj);
        kart.add(Box.createVerticalStrut(16));
        kart.add(butonPaneli);

        zemin.add(kart, BorderLayout.CENTER);
        dialog.setContentPane(zemin);
        dialog.setMinimumSize(new Dimension(380, 175));
        dialog.pack();
        dialog.setLocationRelativeTo(sahip);
        dialog.setVisible(true);
        return sonuc[0];
    }

    public static String girisIste(Component sahip, String baslik, String mesaj, String varsayilanDeger) {
        Window pencere = sahip instanceof Window
                ? (Window) sahip
                : (sahip != null ? SwingUtilities.getWindowAncestor(sahip) : null);

        final JDialog dialog = new JDialog(pencere, baslik, JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        final String[] deger = {null};

        JPanel zemin = degradeArkaPlanPaneli();
        zemin.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel kart = buzluKartPaneli(22);
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));
        kart.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel lblBaslik = new JLabel(baslik, SwingConstants.CENTER);
        lblBaslik.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBaslik.setForeground(YAZI);

        JLabel lblMesaj = new JLabel(mesaj, SwingConstants.CENTER);
        lblMesaj.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblMesaj.setFont(NORMAL);
        lblMesaj.setForeground(YAZI);

        final JTextField txtGiris = new JTextField(varsayilanDeger != null ? varsayilanDeger : "");
        alanAyarla(txtGiris);
        txtGiris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtGiris.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel butonPaneli = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        butonPaneli.setOpaque(false);
        butonPaneli.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnTamam = buton("Tamam");
        JButton btnIptal = ikincilButon("İptal");

        btnTamam.addActionListener(e -> {
            deger[0] = txtGiris.getText();
            dialog.dispose();
        });
        btnIptal.addActionListener(e -> {
            deger[0] = null;
            dialog.dispose();
        });
        txtGiris.addActionListener(e -> {
            deger[0] = txtGiris.getText();
            dialog.dispose();
        });

        butonPaneli.add(btnTamam);
        butonPaneli.add(btnIptal);

        kart.add(lblBaslik);
        kart.add(Box.createVerticalStrut(8));
        kart.add(lblMesaj);
        kart.add(Box.createVerticalStrut(10));
        kart.add(txtGiris);
        kart.add(Box.createVerticalStrut(16));
        kart.add(butonPaneli);

        zemin.add(kart, BorderLayout.CENTER);
        dialog.setContentPane(zemin);
        dialog.setMinimumSize(new Dimension(380, 200));
        dialog.pack();
        dialog.setLocationRelativeTo(sahip);
        dialog.setVisible(true);
        return deger[0];
    }

    public static String para(double tutar) {
        return String.format("%.2f TL", tutar);
    }
}