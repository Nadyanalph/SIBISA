package gui;

// [Atribusi AI] Dibantu Claude: tema warna hijau dan pabrik komponen seragam; ditinjau mahasiswa.
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.table.JTableHeader;

/** Warna, huruf, dan pembuat komponen agar seluruh halaman tampil seragam. */
public final class Tema {
    public static final Color HIJAU_TUA = new Color(0x1B5E20);
    public static final Color HIJAU = new Color(0x2E7D32);
    public static final Color HIJAU_MUDA = new Color(0xA5D6A7);
    public static final Color HIJAU_PUDAR = new Color(0xEEF6EE);
    public static final Color LATAR = new Color(0xF3F7F3);
    public static final Color PUTIH = Color.WHITE;
    public static final Color TEKS = new Color(0x263238);
    public static final Color TEKS_REDUP = new Color(0x607D8B);
    public static final Color GARIS = new Color(0xDCE6DC);
    public static final Color MERAH = new Color(0xC62828);
    public static final Color AMBER = new Color(0xEF8F00);
    public static final Color BIRU = new Color(0x1565C0);

    public static final Font FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_TEBAL = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_KECIL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_JUDUL = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_ANGKA = new Font("SansSerif", Font.BOLD, 24);

    private Tema() { }

    /** Menerapkan tema Nimbus berwarna hijau; bila tidak tersedia, memakai tema bawaan Java. */
    public static void terapkan() {
        UIManager.put("nimbusBase", HIJAU);
        UIManager.put("nimbusBlueGrey", new Color(0x7E957E));
        UIManager.put("control", LATAR);
        UIManager.put("nimbusSelectionBackground", HIJAU);
        UIManager.put("nimbusFocus", HIJAU_MUDA);
        UIManager.put("nimbusLightBackground", PUTIH);
        UIManager.put("text", TEKS);
        UIManager.put("defaultFont", FONT);
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception e) {
            System.err.println("Tema Nimbus tidak dapat dipakai, memakai tema bawaan: " + e.getMessage());
        }
    }

    public static JLabel judul(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(FONT_JUDUL);
        l.setForeground(HIJAU_TUA);
        return l;
    }

    public static JLabel redup(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(FONT_KECIL);
        l.setForeground(TEKS_REDUP);
        return l;
    }

    /** Tombol membulat berwarna. */
    public static JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color dasar = warna;
                if (!isEnabled()) {
                    dasar = new Color(0xB0BEC5);
                } else if (getModel().isPressed()) {
                    dasar = warna.darker().darker();
                } else if (getModel().isRollover()) {
                    dasar = warna.darker();
                }
                g2.setColor(dasar);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setForeground(Color.WHITE);
        b.setFont(FONT_TEBAL);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Panel putih dengan garis tepi tipis, dipakai sebagai kartu. */
    public static JPanel kartu() {
        JPanel p = new JPanel();
        p.setBackground(PUTIH);
        p.setBorder(BorderFactory.createLineBorder(GARIS));
        return p;
    }

    public static void gayaTabel(JTable tabel) {
        tabel.setRowHeight(30);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(new Color(0xE6EEE6));
        tabel.setSelectionBackground(HIJAU_MUDA);
        tabel.setSelectionForeground(TEKS);
        tabel.setFillsViewportHeight(true);
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setFont(FONT);
        PenyajiSel penyaji = new PenyajiSel();
        tabel.setDefaultRenderer(Object.class, penyaji);
        tabel.setDefaultRenderer(Long.class, penyaji);
        tabel.setDefaultRenderer(Double.class, penyaji);
        tabel.setDefaultRenderer(Integer.class, penyaji);
        JTableHeader header = tabel.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setDefaultRenderer(new PenyajiHeader());
    }

    public static JScrollPane gulir(JTable tabel) {
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(GARIS));
        gulir.getViewport().setBackground(PUTIH);
        return gulir;
    }

    /** Mengamankan teks agar tidak ditafsirkan sebagai HTML pada label. */
    public static String htmlAman(String teks) {
        return teks.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
