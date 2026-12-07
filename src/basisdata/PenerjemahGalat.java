package basisdata;

// [Atribusi AI] Dibantu Claude: penerjemah kode galat MySQL ke bahasa awam; ditinjau mahasiswa.
import java.sql.SQLException;

/** Mengubah SQLException menjadi kalimat yang dipahami pengguna awam. */
final class PenerjemahGalat {
    private PenerjemahGalat() { }

    static String pesan(String aksi, SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        if (e.getErrorCode() == 1062) {
            return "Gagal " + aksi + ": kode atau nomor tersebut sudah digunakan.";
        }
        if (e.getErrorCode() == 1451) {
            return "Gagal " + aksi + ": data ini masih dipakai oleh data lain, sehingga tidak dapat dihapus.";
        }
        if (e.getErrorCode() == 1049) {
            return "Database sibisa belum dibuat. Jalankan berkas sql/sibisa.sql terlebih dahulu.";
        }
        if (state.startsWith("28")) {
            return "Pengguna atau sandi MySQL salah. Periksa berkas db.properties.";
        }
        if (state.startsWith("08")) {
            return "Tidak dapat terhubung ke MySQL. Pastikan MySQL berjalan dan MySQL Connector/J ada di folder lib.";
        }
        return "Gagal " + aksi + ". Periksa koneksi dan data MySQL Anda.";
    }
}
