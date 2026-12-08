package gui;

// [Atribusi AI] Dibantu Claude: ilustrasi alur daur ulang Java2D; ditinjau mahasiswa.
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Ilustrasi lima langkah: sampah dari warga sampai menjadi produk baru. */
public class PanelAlur extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] LANGKAH = {
        "Warga menyetor", "Ditimbang & dicatat", "Stok bertambah", "Mitra memesan", "Diolah jadi produk baru"};
    private static final Ikon.Jenis[] IKON = {
        Ikon.Jenis.PENYETOR, Ikon.Jenis.SETORAN, Ikon.Jenis.STOK, Ikon.Jenis.PESANAN, Ikon.Jenis.DAUN};

    public PanelAlur() {
        setOpaque(false);
        setPreferredSize(new Dimension(700, 120));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int n = LANGKAH.length;
        int jarak = 30;
        int lebar = (getWidth() - jarak * (n - 1)) / n;
        g.setFont(Tema.FONT_KECIL);
        FontMetrics fm = g.getFontMetrics();
        for (int i = 0; i < n; i++) {
            int x = i * (lebar + jarak);
            g.setColor(Tema.HIJAU_PUDAR);
            g.fillRoundRect(x, 0, lebar, 108, 18, 18);
            g.setColor(Tema.HIJAU_MUDA);
            g.drawRoundRect(x, 0, lebar - 1, 107, 18, 18);
            g.setColor(Tema.HIJAU);
            g.fillOval(x + lebar / 2 - 21, 12, 42, 42);
            new Ikon(IKON[i], 24, Tema.PUTIH).paintIcon(this, g, x + lebar / 2 - 12, 21);
            g.setColor(Tema.TEKS);
            String teks = LANGKAH[i];
            g.drawString(teks, x + (lebar - fm.stringWidth(teks)) / 2, 80);
            g.setColor(Tema.TEKS_REDUP);
            String no = "Langkah " + (i + 1);
            g.drawString(no, x + (lebar - fm.stringWidth(no)) / 2, 98);
            if (i < n - 1) {
                int y = 54;
                g.setColor(Tema.HIJAU);
                g.setStroke(new java.awt.BasicStroke(2.2f));
                g.drawLine(x + lebar + 6, y, x + lebar + jarak - 8, y);
                g.drawLine(x + lebar + jarak - 14, y - 5, x + lebar + jarak - 8, y);
                g.drawLine(x + lebar + jarak - 14, y + 5, x + lebar + jarak - 8, y);
            }
        }
        g.dispose();
    }
}
