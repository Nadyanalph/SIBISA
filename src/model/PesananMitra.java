package model;

// [Atribusi AI] Dibantu Claude: kelas pesanan mitra; ditinjau mahasiswa.
import java.time.LocalDate;
import util.Format;

/** Pesanan sampah dari mitra pengolah. */
public class PesananMitra extends Transaksi implements BerstatusProses {
    private final Mitra mitra;
    private final JenisSampah jenisSampah;
    private final double jumlahKg;
    private StatusProses status;
    private String catatan;

    public PesananMitra(int id, String nomor, LocalDate tanggal, Mitra mitra, JenisSampah jenisSampah,
                        double jumlahKg, StatusProses status, String catatan) {
        super(id, nomor, tanggal);
        this.mitra = mitra;
        this.jenisSampah = jenisSampah;
        this.jumlahKg = jumlahKg;
        this.status = status;
        this.catatan = catatan;
    }

    public Mitra getMitra() { return mitra; }
    public JenisSampah getJenisSampah() { return jenisSampah; }
    public double getJumlahKg() { return jumlahKg; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    @Override public StatusProses getStatus() { return status; }
    public void setStatus(StatusProses status) { this.status = status; }

    @Override
    public boolean sudahFinal() {
        return status == StatusProses.DITOLAK || status == StatusProses.DITERIMA;
    }

    @Override public String jenis() { return "Pesanan"; }

    @Override
    public String keterangan() {
        return mitra.getNama() + " memesan " + jenisSampah.getNama() + " " + Format.kg(jumlahKg)
                + " (" + labelStatus() + ")";
    }

    @Override public long pengaruhSaldo() { return 0; }

    /** Dipakai pada combo box: nomor, mitra, dan isi pesanan. */
    @Override
    public String toString() {
        return nomor + " - " + mitra.getNama() + " - " + jenisSampah.getNama() + " " + Format.kg(jumlahKg);
    }
}
