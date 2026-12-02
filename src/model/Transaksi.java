package model;

// [Atribusi AI] Dibantu Claude: kerangka kelas abstract transaksi; ditinjau mahasiswa.
import java.time.LocalDate;

/**
 * Induk seluruh catatan kejadian di bank sampah. Perbedaan perilaku (jenis, keterangan,
 * pengaruh terhadap saldo) diangkat menjadi method abstract, sehingga kode pemroses
 * cukup memanggilnya tanpa percabangan tipe.
 */
public abstract class Transaksi {
    protected int id;
    protected final String nomor;
    protected final LocalDate tanggal;

    protected Transaksi(int id, String nomor, LocalDate tanggal) {
        this.id = id;
        this.nomor = nomor;
        this.tanggal = tanggal;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNomor() { return nomor; }
    public LocalDate getTanggal() { return tanggal; }

    /** Nama jenis transaksi, misalnya "Setoran". */
    public abstract String jenis();

    /** Penjelasan singkat isi transaksi. */
    public abstract String keterangan();

    /** Pengaruh ke saldo penyetor: positif menambah, negatif mengurangi, nol tidak berpengaruh. */
    public abstract long pengaruhSaldo();

    /** Satu baris ringkasan untuk daftar aktivitas. */
    public String ringkasan() {
        return tanggal + "  " + nomor + "  " + jenis() + ": " + keterangan();
    }
}
