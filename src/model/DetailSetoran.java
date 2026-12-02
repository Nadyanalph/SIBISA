package model;

// [Atribusi AI] Dibantu Claude: kelas bagian komposisi setoran; ditinjau mahasiswa.
/** Satu baris pada setoran. Tidak bermakna tanpa Setoran yang memilikinya (komposisi). */
public class DetailSetoran {
    private final JenisSampah jenis;
    private final double beratKg;
    private final long hargaPerKg;

    DetailSetoran(JenisSampah jenis, double beratKg, long hargaPerKg) {
        this.jenis = jenis;
        this.beratKg = beratKg;
        this.hargaPerKg = hargaPerKg;
    }

    public JenisSampah getJenis() { return jenis; }
    public double getBeratKg() { return beratKg; }
    public long getHargaPerKg() { return hargaPerKg; }

    /** Berat dikali harga, dibulatkan ke rupiah terdekat. */
    public long subtotal() { return Math.round(beratKg * hargaPerKg); }
}
