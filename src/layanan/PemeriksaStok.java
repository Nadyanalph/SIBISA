package layanan;

// [Atribusi AI] Dibantu Claude: aturan kecukupan stok; ditinjau mahasiswa.
import eksepsi.StokTidakCukupException;

/** Aturan bisnis: stok cukup bila jumlah yang diminta tidak melebihi stok (sama persis masih cukup). */
public final class PemeriksaStok {
    private static final double TOLERANSI = 0.0001;

    private PemeriksaStok() { }

    public static void pastikanCukup(String namaJenis, double tersedia, double diminta)
            throws StokTidakCukupException {
        if (diminta - tersedia > TOLERANSI) {
            throw new StokTidakCukupException(namaJenis, tersedia, diminta);
        }
    }
}
