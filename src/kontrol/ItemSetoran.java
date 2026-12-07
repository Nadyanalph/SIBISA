package kontrol;

// [Atribusi AI] Dibantu Claude: wadah satu baris setoran sebelum disimpan; ditinjau mahasiswa.
import model.JenisSampah;

/** Satu baris setoran yang sudah divalidasi dan menunggu disimpan. */
public record ItemSetoran(JenisSampah jenis, double beratKg, long hargaPerKg) {
    public long subtotal() { return Math.round(beratKg * hargaPerKg); }
}
