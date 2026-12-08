package gui;

// [Atribusi AI] Dibantu Claude: banner notifikasi sukses dan gagal; ditinjau mahasiswa.
import java.awt.Color;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Banner pesan di atas konten yang hilang sendiri setelah beberapa detik. */
public final class Notifikasi {
    private static JLabel banner;
    private static Timer penghitung;

    private Notifikasi() { }

    /** Menyambungkan label banner milik jendela utama. */
    public static void daftar(JLabel label) {
        banner = label;
        banner.setOpaque(true);
        banner.setVisible(false);
        banner.setFont(Tema.FONT_TEBAL);
        banner.setForeground(Color.WHITE);
        banner.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 20, 10, 20));
        penghitung = new Timer(5000, e -> sembunyikan());
        penghitung.setRepeats(false);
    }

    public static void sukses(String pesan) { tampil(pesan, Tema.HIJAU); }

    public static void gagal(String pesan) { tampil(pesan, Tema.MERAH); }

    public static void info(String pesan) { tampil(pesan, Tema.BIRU); }

    private static void tampil(String pesan, Color warna) {
        Runnable tugas = () -> {
            if (banner == null) {
                System.err.println(pesan);
                return;
            }
            banner.setBackground(warna);
            banner.setText(pesan);
            banner.setVisible(true);
            penghitung.restart();
        };
        if (SwingUtilities.isEventDispatchThread()) {
            tugas.run();
        } else {
            SwingUtilities.invokeLater(tugas);
        }
    }

    private static void sembunyikan() {
        banner.setVisible(false);
    }
}
