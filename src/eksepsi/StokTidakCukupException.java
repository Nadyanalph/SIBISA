package eksepsi;

// [Atribusi AI] Dibantu Claude: eksepsi stok; ditinjau mahasiswa.
import util.Format;

/** Stok sampah tidak mencukupi untuk pesanan atau pengiriman. */
public class StokTidakCukupException extends SibisaException {
    private static final long serialVersionUID = 1L;

    public StokTidakCukupException(String namaJenis, double tersedia, double diminta) {
        super("Stok " + namaJenis + " tidak cukup. Tersedia " + Format.kg(tersedia)
                + ", dibutuhkan " + Format.kg(diminta) + ".");
    }
}
