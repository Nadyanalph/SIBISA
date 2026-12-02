package model;

// [Atribusi AI] Dibantu Claude: kelas pengiriman ke mitra; ditinjau mahasiswa.
import java.time.LocalDate;
import util.Format;

/** Pengiriman sampah kepada mitra berdasarkan pesanan yang sudah disetujui. */
public class Pengiriman extends Transaksi implements BerstatusProses {
    // ASOSIASI: pesanan sudah ada sebelumnya, hanya dirujuk
    private final PesananMitra pesanan;
    private final double beratKg;
    private StatusProses status;

    public Pengiriman(int id, String nomor, LocalDate tanggal, PesananMitra pesanan,
                      double beratKg, StatusProses status) {
        super(id, nomor, tanggal);
        this.pesanan = pesanan;
        this.beratKg = beratKg;
        this.status = status;
    }

    public PesananMitra getPesanan() { return pesanan; }
    public double getBeratKg() { return beratKg; }

    @Override public StatusProses getStatus() { return status; }
    public void setStatus(StatusProses status) { this.status = status; }

    @Override
    public boolean sudahFinal() { return status == StatusProses.DITERIMA; }

    @Override public String jenis() { return "Pengiriman"; }

    @Override
    public String keterangan() {
        return pesanan.getJenisSampah().getNama() + " " + Format.kg(beratKg) + " ke "
                + pesanan.getMitra().getNama() + " (" + labelStatus() + ")";
    }

    @Override public long pengaruhSaldo() { return 0; }
}
