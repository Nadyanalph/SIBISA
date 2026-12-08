package gui;

// [Atribusi AI] Dibantu Claude: grafik donat Java2D beserta legenda; ditinjau mahasiswa.
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JPanel;
import util.Format;

/** Grafik donat dengan legenda di sisi kanan. */
public class GrafikDonat extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color[] PALET = {
        new Color(0x2E7D32), new Color(0x66BB6A), new Color(0x00897B), new Color(0x9CCC65),
        new Color(0x26A69A), new Color(0xC0CA33), new Color(0x558B2F), new Color(0x80CBC4)};

    private final String judul;
    private transient Map<String, Double> data = new LinkedHashMap<>();

    public GrafikDonat(String judul) {
        this.judul = judul;
        setBackground(Tema.PUTIH);
        setBorder(javax.swing.BorderFactory.createLineBorder(Tema.GARIS));
    }

    public void setData(Map<String, Double> baru) {
        this.data = new LinkedHashMap<>(baru);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(Tema.FONT_TEBAL);
        g.setColor(Tema.HIJAU_TUA);
        g.drawString(judul, 18, 28);
        double total = data.values().stream().mapToDouble(Double::doubleValue).sum();
        if (total <= 0) {
            g.setFont(Tema.FONT_KECIL);
            g.setColor(Tema.TEKS_REDUP);
            g.drawString("Belum ada stok", 18, 60);
            g.dispose();
            return;
        }
        int ukuran = Math.min(getHeight() - 80, getWidth() / 2 - 30);
        ukuran = Math.max(ukuran, 60);
        int x = 24;
        int y = 48 + Math.max(0, (getHeight() - 60 - ukuran) / 2);
        g.setStroke(new BasicStroke(ukuran * 0.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        double sudut = 90;
        int i = 0;
        double garis = ukuran * 0.2;
        for (Map.Entry<String, Double> e : data.entrySet()) {
            double luas = -360.0 * e.getValue() / total;
            g.setColor(PALET[i % PALET.length]);
            g.draw(new Arc2D.Double(x + garis / 2, y + garis / 2, ukuran - garis, ukuran - garis, sudut, luas, Arc2D.OPEN));
            sudut += luas;
            i++;
        }
        g.setColor(Tema.TEKS);
        g.setFont(Tema.FONT_TEBAL);
        String isi = Format.angka(total);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(isi, x + (ukuran - fm.stringWidth(isi)) / 2, y + ukuran / 2);
        g.setFont(Tema.FONT_KECIL);
        g.setColor(Tema.TEKS_REDUP);
        fm = g.getFontMetrics();
        g.drawString("kg total", x + (ukuran - fm.stringWidth("kg total")) / 2, y + ukuran / 2 + 16);

        int xLegenda = x + ukuran + 24;
        int yLegenda = 56;
        i = 0;
        for (Map.Entry<String, Double> e : data.entrySet()) {
            if (yLegenda > getHeight() - 14) {
                break;
            }
            g.setColor(PALET[i % PALET.length]);
            g.fillRoundRect(xLegenda, yLegenda - 10, 12, 12, 4, 4);
            g.setColor(Tema.TEKS);
            g.drawString(e.getKey() + "  " + Format.angka(e.getValue()), xLegenda + 20, yLegenda);
            yLegenda += 21;
            i++;
        }
        g.dispose();
    }
}
