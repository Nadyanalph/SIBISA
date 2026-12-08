package layanan;

// [Atribusi AI] Dibantu Claude: aturan kecukupan saldo; ditinjau mahasiswa.
import eksepsi.SaldoTidakCukupException;

/** Aturan bisnis: penarikan boleh bila jumlahnya tidak melebihi saldo (sama persis masih boleh). */
public final class PemeriksaSaldo {
    private PemeriksaSaldo() { }

    public static void pastikanCukup(String nama, long saldo, long diminta) throws SaldoTidakCukupException {
        if (diminta > saldo) {
            throw new SaldoTidakCukupException(nama, saldo, diminta);
        }
    }
}
