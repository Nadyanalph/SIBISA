package eksepsi;

// [Atribusi AI] Dibantu Claude: eksepsi saldo; ditinjau mahasiswa.
import util.Format;

/** Saldo penyetor tidak mencukupi untuk penarikan. */
public class SaldoTidakCukupException extends SibisaException {
    private static final long serialVersionUID = 1L;

    public SaldoTidakCukupException(String nama, long saldo, long diminta) {
        super("Saldo " + nama + " tidak cukup. Saldo saat ini " + Format.rupiah(saldo)
                + ", penarikan " + Format.rupiah(diminta) + ".");
    }
}
