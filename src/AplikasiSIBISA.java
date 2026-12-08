
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import gui.JendelaUtama;

// KETERANGAN FILE:
// Kelas peluncur untuk menjalankan aplikasi SIBISA.

public class AplikasiSIBISA {

    public static void main(String[] args) {

        try {
            // Menggunakan tampilan bawaan sistem operasi.
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println(
                    "Tema bawaan sistem tidak dapat digunakan.");
        }

        // Menjalankan komponen GUI pada Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {

            // Membuat dan menampilkan jendela utama SIBISA.
            JendelaUtama aplikasi = new JendelaUtama();
            aplikasi.setVisible(true);

            // Menguji koneksi database saat aplikasi dibuka.
            aplikasi.ujiKoneksiAwal();
        });
    }
}
