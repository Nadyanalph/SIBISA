package model;

// [Atribusi AI] Dibantu Claude: kelas entitas stok; ditinjau mahasiswa.
/** Jumlah stok satu jenis sampah. */
public class StokSampah {
    /** Stok di bawah batas ini dianggap menipis. */
    public static final double BATAS_MENIPIS_KG = 10.0;

    private final JenisSampah jenis;
    private final double jumlahKg;

    public StokSampah(JenisSampah jenis, double jumlahKg) {
        this.jenis = jenis;
        this.jumlahKg = jumlahKg;
    }

    public JenisSampah getJenis() { return jenis; }
    public double getJumlahKg() { return jumlahKg; }

    public boolean menipis() { return jumlahKg < BATAS_MENIPIS_KG; }

    /** Nilai stok berdasarkan harga beli saat ini, dibulatkan ke rupiah. */
    public long nilai() { return Math.round(jumlahKg * jenis.getHargaPerKg()); }
}
