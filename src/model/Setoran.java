package model;

// [Atribusi AI] Dibantu Claude: kelas setoran dengan komposisi detail; ditinjau mahasiswa.
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import util.Format;

/** Penerimaan sampah dari satu penyetor; menambah stok dan saldo. */
public class Setoran extends Transaksi {
    // ASOSIASI: penyetor hidup mandiri, hanya dirujuk
    private final Penyetor penyetor;
    // KOMPOSISI: detail dibuat di dalam kelas ini dan ikut lenyap bersamanya
    private final List<DetailSetoran> detail = new ArrayList<>();

    public Setoran(int id, String nomor, LocalDate tanggal, Penyetor penyetor) {
        super(id, nomor, tanggal);
        this.penyetor = penyetor;
    }

    public Penyetor getPenyetor() { return penyetor; }

    public DetailSetoran tambahDetail(JenisSampah jenis, double beratKg, long hargaPerKg) {
        DetailSetoran d = new DetailSetoran(jenis, beratKg, hargaPerKg);
        detail.add(d);
        return d;
    }

    public List<DetailSetoran> getDetail() { return Collections.unmodifiableList(detail); }

    public double totalBerat() {
        double total = 0;
        for (DetailSetoran d : detail) { total += d.getBeratKg(); }
        return total;
    }

    public long totalNilai() {
        long total = 0;
        for (DetailSetoran d : detail) { total += d.subtotal(); }
        return total;
    }

    /** Nama jenis sampah dalam setoran, dipisah koma. */
    public String namaJenisGabungan() {
        List<String> nama = new ArrayList<>();
        for (DetailSetoran d : detail) { nama.add(d.getJenis().getNama()); }
        return String.join(", ", nama);
    }

    @Override public String jenis() { return "Setoran"; }

    @Override
    public String keterangan() { return penyetor.getNama() + ", " + Format.kg(totalBerat()); }

    @Override public long pengaruhSaldo() { return totalNilai(); }
}
