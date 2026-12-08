package gui;

// [Atribusi AI] Dibantu Claude: grafik batang Java2D; ditinjau mahasiswa.
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JPanel;

/** Grafik batang vertikal sederhana yang digambar sendiri tanpa pustaka tambahan. */
public class GrafikBatang extends JPanel {
    private static final long serialVersionUID = 1L;

    private final String judul;
    private final String satuan;
    private transient Map<String, Double> data = new LinkedHashMap<>();

    public GrafikBatang(String judul, String satuan) {
        this.judul = judul;
        this.satuan = satuan;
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
        g.setFont(Tema.FONT_KECIL);
        g.setColor(Tema.TEKS_REDUP);
        g.drawString(satuan, 18, 46);

        int kiri = 24;
        int kanan = getWidth() - 24;
        int atas = 70;
        int bawah = getHeight() - 34;
        if (data.isEmpty() || kanan <= kiri || bawah <= atas) {
            g.drawString("Belum ada data", kiri, atas + 20);
            g.dispose();
            return;
        }
        double maks = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);
        if (maks <= 0) {
            maks = 1;
        }
        g.setColor(Tema.GARIS);
        g.drawLine(kiri, bawah, kanan, bawah);
        int jumlah = data.size();
        int lebarSlot = (kanan - kiri) / jumlah;
        int lebarBatang = Math.min(46, lebarSlot - 14);
        FontMetrics fm = g.getFontMetrics();
        int i = 0;
        for (Map.Entry<String, Double> e : data.entrySet()) {
            int tinggi = (int) Math.round((bawah - atas) * (e.getValue() / maks));
            int x = kiri + i * lebarSlot + (lebarSlot - lebarBatang) / 2;
            g.setColor(e.getValue() > 0 ? Tema.HIJAU : Tema.HIJAU_MUDA);
            g.fillRoundRect(x, bawah - Math.max(tinggi, 3), lebarBatang, Math.max(tinggi, 3), 8, 8);
            String nilai = e.getValue() == Math.rint(e.getValue())
                    ? String.valueOf(e.getValue().longValue()) : String.format("%.1f", e.getValue());
            g.setColor(Tema.TEKS);
            g.drawString(nilai, x + (lebarBatang - fm.stringWidth(nilai)) / 2, bawah - Math.max(tinggi, 3) - 6);
            g.setColor(Tema.TEKS_REDUP);
            g.drawString(e.getKey(), x + (lebarBatang - fm.stringWidth(e.getKey())) / 2, bawah + 20);
            i++;
        }
        g.dispose();
    }
}
