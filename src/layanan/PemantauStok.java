package layanan;

// [Atribusi AI] Dibantu Claude: thread pemantau stok berkala yang aman dihentikan; ditinjau mahasiswa.
import basisdata.StokDAO;
import eksepsi.KesalahanBasisDataException;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import model.StokSampah;

/**
 * Thread latar belakang yang memeriksa stok menipis secara berkala. Tidak menyebut Swing:
 * hasilnya dikirim lewat Consumer sehingga tampilan yang memutuskan cara menayangkannya.
 */
public class PemantauStok implements Runnable {
    private final StokDAO dao;
    private final long jedaMilidetik;
    private final Consumer<String> pelapor;
    private final AtomicBoolean berjalan = new AtomicBoolean(false);
    private Thread thread;

    public PemantauStok(StokDAO dao, long jedaMilidetik, Consumer<String> pelapor) {
        this.dao = dao;
        this.jedaMilidetik = jedaMilidetik;
        this.pelapor = pelapor;
    }

    public void mulai() {
        if (berjalan.get()) {
            return;
        }
        berjalan.set(true);
        thread = new Thread(this, "pemantau-stok");
        thread.setDaemon(true);
        thread.start();
    }

    public void hentikan() {
        berjalan.set(false);
        if (thread != null) {
            thread.interrupt();
        }
    }

    @Override
    public void run() {
        while (berjalan.get()) {
            try {
                pelapor.accept(periksa());
                Thread.sleep(jedaMilidetik);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private String periksa() {
        try {
            List<StokSampah> semua = dao.semua();
            long menipis = semua.stream().filter(StokSampah::menipis).count();
            return menipis == 0 ? "Stok aman" : "Stok menipis: " + menipis + " jenis";
        } catch (KesalahanBasisDataException e) {
            return "Pemantau stok: " + e.getMessage();
        }
    }
}
