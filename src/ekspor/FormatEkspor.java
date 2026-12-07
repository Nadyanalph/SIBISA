package ekspor;

// [Atribusi AI] Dibantu Claude: antarmuka Strategy untuk format ekspor; ditinjau mahasiswa.
import eksepsi.KesalahanBerkasException;
import java.nio.file.Path;
import model.LaporanData;

/**
 * DESIGN PATTERN: Strategy.
 * Alasan: cara menuliskan laporan ke berkas adalah pilihan yang berubah sesuai kebutuhan pengguna,
 * sehingga dipisah dari penyusunan laporannya. Pemanggil cukup menerima FormatEkspor dan tidak
 * peduli isinya CSV atau teks. Dua kemungkinan nyata: (1) CSV untuk dibuka di Excel,
 * (2) teks rata untuk diarsipkan atau dicetak; format baru seperti PDF cukup menambah satu kelas.
 */
public interface FormatEkspor {
    String nama();

    String ekstensi();

    void tulis(LaporanData data, Path berkas) throws KesalahanBerkasException;
}
