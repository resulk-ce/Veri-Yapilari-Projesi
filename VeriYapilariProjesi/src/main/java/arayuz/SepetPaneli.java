package arayuz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * NovaSepet - Sepet ve Sipariş Paneli
 */
public class SepetPaneli extends JPanel {

    private static final Color KUTU = new Color(241, 245, 249);
    private static final Color KENAR = new Color(203, 213, 225);
    private static final Color KOYU = new Color(15, 23, 42);
    private static final Color GRI = new Color(100, 116, 139);
    private static final Color MAVI = new Color(79, 70, 229);
    private static final Color TURKUAZ = new Color(13, 148, 136);
    private static final Color YESIL = new Color(5, 150, 105);
    private static final Color KIRMIZI = new Color(225, 29, 72);

    private static final Font YAZI = new Font("Dialog", Font.PLAIN, 13);
    private static final Font KALIN = new Font("Dialog", Font.BOLD, 13);

    private final DefaultTableModel model;
    private final JTable tablo;
    private final JTextField txtKupon;
    private final JLabel lblToplam;
    private final JLabel lblBilgi;
    private double indirim = 0.0;

    public SepetPaneli() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(20, 22, 20, 22));

        JLabel lblBaslik = new JLabel("Sepetim");
        lblBaslik.setFont(new Font("Dialog", Font.BOLD, 20));
        lblBaslik.setForeground(KOYU);

        String[] sutunlar = {"ID", "Ürün Adı", "Birim Fiyat", "Adet", "Ara Toplam", "Stok"};
        model = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablo = new JTable(model);
        tablo.setRowHeight(34);
        tablo.setFont(YAZI);
        tablo.setForeground(KOYU);
        tablo.setGridColor(KENAR);
        tablo.setSelectionBackground(new Color(238, 242, 255));
        tablo.setSelectionForeground(KOYU);
        tablo.getTableHeader().setFont(KALIN);
        tablo.getTableHeader().setBackground(KUTU);
        tablo.getTableHeader().setForeground(KOYU);

        DefaultTableCellRenderer hucreHizalama = new DefaultTableCellRenderer();
        hucreHizalama.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < sutunlar.length; i++) {
            tablo.getColumnModel().getColumn(i).setCellRenderer(hucreHizalama);
        }

        JPanel islemBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        islemBar.setOpaque(false);

        JButton btnEksilt = AnaEkran.yuvarlakButon("-", 12, KALIN, KUTU, KOYU, KENAR);
        btnEksilt.setPreferredSize(new Dimension(34, 34));
        btnEksilt.addActionListener(e -> satirAdetDegistir(-1));

        JButton btnArttir = AnaEkran.yuvarlakButon("+", 12, KALIN, KUTU, KOYU, KENAR);
        btnArttir.setPreferredSize(new Dimension(34, 34));
        btnArttir.addActionListener(e -> satirAdetDegistir(1));

        JButton btnUrunCikar = AnaEkran.yuvarlakButon("Ürünü Çıkar", 14, KALIN, KUTU, KIRMIZI, KENAR);
        btnUrunCikar.setPreferredSize(new Dimension(126, 34));
        btnUrunCikar.addActionListener(e -> urunuCikar());

        JButton btnGeriAl = AnaEkran.yuvarlakButon("Son İşlemi Geri Al (Undo)", 14, KALIN, new Color(238, 242, 255), MAVI, null);
        btnGeriAl.setPreferredSize(new Dimension(205, 34));

        lblBilgi = new JLabel(" ");
        lblBilgi.setFont(KALIN);
        lblBilgi.setForeground(YESIL);

        islemBar.add(btnEksilt);
        islemBar.add(btnArttir);
        islemBar.add(btnUrunCikar);
        islemBar.add(btnGeriAl);
        islemBar.add(lblBilgi);

        JPanel altBar = new JPanel(new BorderLayout(12, 8));
        altBar.setOpaque(false);

        JPanel kuponPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kuponPanel.setOpaque(false);

        JLabel lblKupon = new JLabel("Kupon:");
        lblKupon.setFont(KALIN);
        lblKupon.setForeground(KOYU);

        txtKupon = new JTextField(10);
        txtKupon.setFont(YAZI);
        txtKupon.setPreferredSize(new Dimension(120, 36));
        txtKupon.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENAR, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        JButton btnKupon = AnaEkran.yuvarlakButon("Kupon Uygula", 14, KALIN, MAVI, Color.WHITE, null);
        btnKupon.setPreferredSize(new Dimension(132, 36));
        btnKupon.addActionListener(e -> kuponUygula());

        kuponPanel.add(lblKupon);
        kuponPanel.add(txtKupon);
        kuponPanel.add(btnKupon);

        JPanel sagPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        sagPanel.setOpaque(false);

        lblToplam = new JLabel("Genel Toplam: 0.00 TL");
        lblToplam.setFont(new Font("Dialog", Font.BOLD, 16));
        lblToplam.setForeground(KOYU);

        JButton btnTamamla = AnaEkran.yuvarlakButon("Siparişi Tamamla", 16, KALIN, TURKUAZ, Color.WHITE, null);
        btnTamamla.setPreferredSize(new Dimension(160, 38));
        btnTamamla.addActionListener(e -> siparisiTamamla());

        sagPanel.add(lblToplam);
        sagPanel.add(btnTamamla);

        altBar.add(kuponPanel, BorderLayout.WEST);
        altBar.add(sagPanel, BorderLayout.EAST);

        JPanel ustKapsayici = new JPanel(new BorderLayout(0, 10));
        ustKapsayici.setOpaque(false);
        ustKapsayici.add(lblBaslik, BorderLayout.NORTH);
        ustKapsayici.add(islemBar, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(tablo);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(KENAR, 1));

        add(ustKapsayici, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(altBar, BorderLayout.SOUTH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 26, 26);
        g2.setColor(KENAR);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 26, 26);
        g2.dispose();
        super.paintComponent(g);
    }

    public int urunAdediGetir(int id) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if ((int) model.getValueAt(i, 0) == id) {
                return (int) model.getValueAt(i, 3);
            }
        }
        return 0;
    }

    public void sepeteSatirEkle(int id, String ad, double fiyat, int adet, int stok) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if ((int) model.getValueAt(i, 0) == id) {
                int yeniAdet = Math.min(stok, (int) model.getValueAt(i, 3) + adet);
                model.setValueAt(yeniAdet, i, 3);
                model.setValueAt(yeniAdet * fiyat, i, 4);
                toplamiGuncelle();
                return;
            }
        }
        model.addRow(new Object[]{id, ad, fiyat, adet, fiyat * adet, stok});
        toplamiGuncelle();
    }

    private void satirAdetDegistir(int degisim) {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            return;
        }
        int mevcutAdet = (int) model.getValueAt(satir, 3);
        int stok = (int) model.getValueAt(satir, 5);
        int yeniAdet = mevcutAdet + degisim;

        if (yeniAdet <= 0) {
            model.removeRow(satir);
            lblBilgi.setForeground(GRI);
            lblBilgi.setText("Ürün sepetten çıkarıldı.");
        } else if (yeniAdet > stok) {
            lblBilgi.setForeground(KIRMIZI);
            lblBilgi.setText("Stok sınırına ulaşıldı (Max: " + stok + ").");
            return;
        } else {
            double fiyat = (double) model.getValueAt(satir, 2);
            model.setValueAt(yeniAdet, satir, 3);
            model.setValueAt(yeniAdet * fiyat, satir, 4);
            lblBilgi.setForeground(YESIL);
            lblBilgi.setText("Adet güncellendi: " + yeniAdet);
        }
        toplamiGuncelle();
    }

    private void urunuCikar() {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            return;
        }
        model.removeRow(satir);
        toplamiGuncelle();
        lblBilgi.setForeground(GRI);
        lblBilgi.setText("Ürün sepetten çıkarıldı.");
    }

    private void kuponUygula() {
        if (txtKupon.getText().trim().isEmpty()) {
            return;
        }
        indirim = 0.10;
        toplamiGuncelle();
        lblBilgi.setForeground(YESIL);
        lblBilgi.setText("Kupon uygulandı.");
    }

    private void siparisiTamamla() {
        if (model.getRowCount() == 0) {
            return;
        }
        model.setRowCount(0);
        indirim = 0.0;
        toplamiGuncelle();
        lblBilgi.setForeground(YESIL);
        lblBilgi.setText("Sipariş oluşturuldu.");
    }

    private void toplamiGuncelle() {
        double toplam = 0.0;
        for (int i = 0; i < model.getRowCount(); i++) {
            toplam += (double) model.getValueAt(i, 4);
        }
        lblToplam.setText(String.format("Genel Toplam: %.2f TL", toplam * (1.0 - indirim)));
    }
}