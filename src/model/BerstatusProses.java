package model;

// [Atribusi AI] Dibantu Claude: interface kemampuan berstatus; ditinjau mahasiswa.
/**
 * Kemampuan "memiliki status proses". Hanya dipasang pada PenarikanSaldo, PesananMitra,
 * dan Pengiriman, karena Setoran langsung selesai dan tidak memiliki status.
 */
public interface BerstatusProses {
    StatusProses getStatus();

    /** True bila proses sudah selesai dan datanya tidak boleh diubah lagi. */
    boolean sudahFinal();

    /** Label status untuk ditampilkan kepada pengguna. */
    default String labelStatus() {
        return getStatus().getLabel();
    }
}
