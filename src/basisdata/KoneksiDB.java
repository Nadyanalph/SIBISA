package basisdata;

// [Atribusi AI] Dibantu Claude: Singleton koneksi dan pengelola transaksi; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import eksepsi.SibisaException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DESIGN PATTERN: Singleton.
 * Alasan: seluruh aplikasi harus memakai pengaturan koneksi yang sama dan tidak boleh membuka
 * sambungan baru di setiap method. Dengan konstruktor private, kelas lain dipaksa lewat
 * getInstance sehingga aturan "hanya satu pengelola koneksi" ditegakkan oleh kompilator.
 * Dua kemungkinan nyata yang membuatnya perlu: (1) pengaturan MySQL dibaca dari db.properties
 * satu kali saja, (2) transaksi setoran dan pengiriman harus berbagi satu pintu agar rollback konsisten.
 */
public class KoneksiDB {

    /** Sepotong pekerjaan yang dijalankan di dalam satu transaksi. */
    @FunctionalInterface
    public interface BlokKerja {
        void jalankan() throws SibisaException;
    }

    private static KoneksiDB instance;

    private String url = "jdbc:mysql://localhost:3306/sibisa?serverTimezone=Asia/Jakarta";
    private String pengguna = "root";
    private String sandi = "";
    private Connection koneksiBersama;
    // koneksi khusus transaksi, hanya berlaku pada thread yang sedang menjalankan transaksi
    private final ThreadLocal<Connection> koneksiTransaksi = new ThreadLocal<>();

    private KoneksiDB() {
        muatKonfigurasi();
    }

    public static synchronized KoneksiDB getInstance() {
        if (instance == null) {
            instance = new KoneksiDB();
        }
        return instance;
    }

    /** Membaca db.properties bila ada; bila tidak, memakai pengaturan bawaan. */
    private void muatKonfigurasi() {
        Path berkas = Path.of("db.properties");
        if (!Files.exists(berkas)) {
            return;
        }
        Properties prop = new Properties();
        try (InputStream masuk = Files.newInputStream(berkas)) {
            prop.load(masuk);
            url = prop.getProperty("url", url);
            pengguna = prop.getProperty("pengguna", pengguna);
            sandi = prop.getProperty("sandi", sandi);
        } catch (IOException e) {
            System.err.println("db.properties tidak dapat dibaca, memakai pengaturan bawaan: " + e.getMessage());
        }
    }

    public synchronized void atur(String url, String pengguna, String sandi) {
        this.url = url;
        this.pengguna = pengguna;
        this.sandi = sandi;
        this.koneksiBersama = null;
    }

    /** Koneksi yang dipakai DAO: koneksi transaksi bila sedang bertransaksi, jika tidak koneksi bersama. */
    public Connection getKoneksi() throws SQLException {
        Connection transaksi = koneksiTransaksi.get();
        if (transaksi != null) {
            return transaksi;
        }
        return ambilKoneksiBersama();
    }

    private synchronized Connection ambilKoneksiBersama() throws SQLException {
        if (koneksiBersama == null || koneksiBersama.isClosed()) {
            koneksiBersama = DriverManager.getConnection(url, pengguna, sandi);
        }
        return koneksiBersama;
    }

    public boolean ujiKoneksi() {
        try {
            return ambilKoneksiBersama().isValid(3);
        } catch (SQLException e) {
            System.err.println("Uji koneksi gagal: " + e.getMessage());
            return false;
        }
    }

    /**
     * Menjalankan beberapa operasi DAO sebagai satu kesatuan. Bila salah satu gagal,
     * seluruh perubahan dibatalkan sehingga stok dan saldo tidak pernah setengah berubah.
     */
    public void jalankanTransaksi(BlokKerja blok) throws SibisaException {
        Connection kt = bukaKoneksiTransaksi();
        koneksiTransaksi.set(kt);
        try {
            blok.jalankan();
            kt.commit();
        } catch (SibisaException | RuntimeException e) {
            batalkan(kt);
            throw e;
        } catch (SQLException e) {
            batalkan(kt);
            throw new KesalahanBasisDataException("Transaksi gagal disimpan. Seluruh perubahan dibatalkan.", e);
        } finally {
            koneksiTransaksi.remove();
            tutup(kt);
        }
    }

    private Connection bukaKoneksiTransaksi() throws KesalahanBasisDataException {
        try {
            Connection k = DriverManager.getConnection(url, pengguna, sandi);
            k.setAutoCommit(false);
            return k;
        } catch (SQLException e) {
            throw new KesalahanBasisDataException(PenerjemahGalat.pesan("memulai transaksi", e), e);
        }
    }

    private void batalkan(Connection k) {
        try {
            k.rollback();
        } catch (SQLException e) {
            System.err.println("Rollback gagal: " + e.getMessage());
        }
    }

    private void tutup(Connection k) {
        try {
            k.close();
        } catch (SQLException e) {
            System.err.println("Koneksi transaksi gagal ditutup: " + e.getMessage());
        }
    }
}
