package gui;

// [Atribusi AI] Dibantu Claude: kelas dasar seluruh halaman; ditinjau mahasiswa.
import javax.swing.JPanel;

/** Induk seluruh halaman yang ditampilkan di area utama jendela. */
public abstract class HalamanDasar extends JPanel {
    private static final long serialVersionUID = 1L;

    protected HalamanDasar() {
        setBackground(Tema.LATAR);
    }

    public abstract String judul();

    /** Dipanggil setiap kali halaman ditampilkan agar datanya selalu terbaru. */
    public abstract void segarkan();
}
