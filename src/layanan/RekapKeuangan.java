package layanan;

// [Atribusi AI] Dibantu Claude: rekap polimorfik pengaruh saldo; ditinjau mahasiswa.
import java.util.List;
import model.Transaksi;

/** Merekap arus saldo dari daftar transaksi apa pun tanpa menanyakan jenisnya (tanpa percabangan tipe). */
public final class RekapKeuangan {
    private RekapKeuangan() { }

    public static long totalPenambahan(List<? extends Transaksi> daftar) {
        long total = 0;
        for (Transaksi t : daftar) {
            if (t.pengaruhSaldo() > 0) {
                total += t.pengaruhSaldo();
            }
        }
        return total;
    }

    public static long totalPengurangan(List<? extends Transaksi> daftar) {
        long total = 0;
        for (Transaksi t : daftar) {
            if (t.pengaruhSaldo() < 0) {
                total += -t.pengaruhSaldo();
            }
        }
        return total;
    }
}
