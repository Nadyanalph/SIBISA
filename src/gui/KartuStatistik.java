package gui;

// [Atribusi AI] Dibantu Claude: kartu statistik dashboard; ditinjau mahasiswa.
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Kartu putih membulat berisi ikon, judul, angka besar, dan catatan kecil. */
public class KartuStatistik extends JPanel {
    private static final long serialVersionUID = 1L;

    private final String judul;
    private final Ikon ikon;
    private final Color aksen;
    private String nilai = "-";
    private String catatan = " ";

    public KartuStatistik(String judul, Ikon.Jenis jenisIkon, Color aksen) {
        this.judul = judul;
        this.aksen = aksen;
        this.ikon = new Ikon(jenisIkon, 22, Tema.PUTIH);
        setOpaque(false);
        setPreferredSize(new Dimension(220, 100));
    }

    public void setNilai(String nilai, String catatan) {
        this.nilai = nilai;
        this.catatan = catatan;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Tema.PUTIH);
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        g.setColor(Tema.GARIS);
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        g.setColor(aksen);
        g.fillRoundRect(16, 16, 42, 42, 14, 14);
        ikon.paintIcon(this, g, 26, 26);
        g.setFont(Tema.FONT_KECIL);
        g.setColor(Tema.TEKS_REDUP);
        g.drawString(judul, 70, 28);
        g.setFont(Tema.FONT_ANGKA);
        g.setColor(Tema.TEKS);
        g.drawString(nilai, 70, 56);
        g.setFont(Tema.FONT_KECIL);
        g.setColor(Tema.TEKS_REDUP);
        g.drawString(catatan, 16, getHeight() - 16);
        g.dispose();
    }
}
