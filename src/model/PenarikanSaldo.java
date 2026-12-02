package model;

// [Atribusi AI] Dibantu Claude: kelas penarikan saldo; ditinjau mahasiswa.
import java.time.LocalDate;
import util.Format;

/** Permintaan penarikan dana oleh penyetor. Saldo baru berkurang setelah disetujui. */
public class PenarikanSaldo extends Transaksi implements BerstatusProses {
    private final Penyetor penyetor;
    private long jumlah;
    private StatusProses status;
    private String catatan;

    public PenarikanSaldo(int id, String nomor, LocalDate tanggal, Penyetor penyetor,
                          long jumlah, StatusProses status, String catatan) {
        super(id, nomor, tanggal);
        this.penyetor = penyetor;
        this.jumlah = jumlah;
        this.status = status;
        this.catatan = catatan;
    }

    public Penyetor getPenyetor() { return penyetor; }
    public long getJumlah() { return jumlah; }
    public String getCatatan() { return catatan; }

    @Override public StatusProses getStatus() { return status; }
    public void setStatus(StatusProses status) { this.status = status; }

    @Override
    public boolean sudahFinal() { return status != StatusProses.DIAJUKAN; }

    @Override public String jenis() { return "Penarikan"; }

    @Override
    public String keterangan() {
        return penyetor.getNama() + " " + Format.rupiah(jumlah) + " (" + labelStatus() + ")";
    }

    @Override
    public long pengaruhSaldo() { return status == StatusProses.DISETUJUI ? -jumlah : 0; }
}
