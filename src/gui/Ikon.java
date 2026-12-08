package gui;

// [Atribusi AI] Dibantu Claude: ikon vektor sederhana yang digambar dengan Java2D; ditinjau mahasiswa.
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/** Ikon bergaya garis, digambar pada kotak 20x20 lalu diskalakan. Tidak memerlukan berkas gambar. */
public class Ikon implements Icon {
    public enum Jenis { DASHBOARD, PENYETOR, DAUN, SETORAN, STOK, SALDO, MITRA, PESANAN, PENGIRIMAN, LAPORAN, TENTANG }

    private final Jenis jenis;
    private final int ukuran;
    private final Color warna;

    public Ikon(Jenis jenis, int ukuran, Color warna) {
        this.jenis = jenis;
        this.ukuran = ukuran;
        this.warna = warna;
    }

    @Override public int getIconWidth() { return ukuran; }

    @Override public int getIconHeight() { return ukuran; }

    @Override
    public void paintIcon(Component c, Graphics g0, int x, int y) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.translate(x, y);
        g.scale(ukuran / 20.0, ukuran / 20.0);
        g.setColor(warna);
        g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (jenis) {
            case DASHBOARD -> {
                g.fillRoundRect(2, 2, 7, 7, 2, 2);
                g.drawRoundRect(11, 2, 7, 7, 2, 2);
                g.drawRoundRect(2, 11, 7, 7, 2, 2);
                g.fillRoundRect(11, 11, 7, 7, 2, 2);
            }
            case PENYETOR -> {
                g.drawOval(6, 2, 8, 8);
                g.drawArc(2, 12, 16, 14, 0, 180);
            }
            case DAUN -> {
                Path2D daun = new Path2D.Double();
                daun.moveTo(3, 17);
                daun.curveTo(3, 6, 10, 2, 17, 3);
                daun.curveTo(17, 11, 12, 17, 3, 17);
                daun.closePath();
                g.draw(daun);
                g.drawLine(3, 17, 11, 9);
            }
            case SETORAN -> {
                g.drawLine(10, 2, 10, 12);
                g.drawLine(6, 8, 10, 12);
                g.drawLine(14, 8, 10, 12);
                g.drawLine(3, 17, 17, 17);
            }
            case STOK -> {
                g.drawRect(2, 11, 7, 6);
                g.drawRect(11, 11, 7, 6);
                g.drawRect(6, 4, 8, 7);
            }
            case SALDO -> {
                g.drawRoundRect(2, 5, 16, 11, 3, 3);
                g.drawLine(2, 8, 18, 8);
                g.fillOval(13, 11, 3, 3);
            }
            case MITRA -> {
                g.drawOval(2, 5, 10, 10);
                g.drawOval(8, 5, 10, 10);
            }
            case PESANAN -> {
                g.drawRoundRect(4, 3, 12, 15, 2, 2);
                g.drawLine(7, 8, 13, 8);
                g.drawLine(7, 11, 13, 11);
                g.drawLine(7, 14, 11, 14);
            }
            case PENGIRIMAN -> {
                g.drawRect(1, 5, 10, 9);
                g.drawRect(11, 8, 7, 6);
                g.fillOval(3, 14, 4, 4);
                g.fillOval(13, 14, 4, 4);
            }
            case LAPORAN -> {
                g.fillRect(3, 10, 3, 7);
                g.fillRect(8, 4, 3, 13);
                g.fillRect(13, 7, 3, 10);
            }
            case TENTANG -> {
                g.drawOval(2, 2, 16, 16);
                g.drawLine(10, 9, 10, 14);
                g.fillOval(9, 5, 2, 2);
            }
        }
        g.dispose();
    }
}
