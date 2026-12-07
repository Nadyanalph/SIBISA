package kontrol;

// [Atribusi AI] Dibantu Claude: daftar jenis laporan; ditinjau mahasiswa.
public enum JenisLaporan {
    PENYETOR("Data Penyetor"),
    SETORAN("Transaksi Setoran"),
    STOK("Pengelolaan Stok"),
    KEUANGAN("Transaksi Keuangan dan Penarikan"),
    PESANAN("Pesanan Mitra"),
    PENGIRIMAN("Pengiriman Sampah");

    private final String label;

    JenisLaporan(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
