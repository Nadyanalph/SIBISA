package kontrol;

// [Atribusi AI] Dibantu Claude: controller penyusun enam laporan; ditinjau mahasiswa.
import basisdata.DAOFactory;
import basisdata.PenarikanDAO;
import basisdata.PengirimanDAO;
import basisdata.PenyetorDAO;
import basisdata.PesananDAO;
import basisdata.SetoranDAO;
import basisdata.StokDAO;
import eksepsi.DataTidakValidException;
import eksepsi.SibisaException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import layanan.RekapKeuangan;
import layanan.ValidatorInput;
import model.LaporanData;
import model.PenarikanSaldo;
import model.Pengiriman;
import model.Penyetor;
import model.PesananMitra;
import model.Setoran;
import model.StokSampah;
import model.Transaksi;
import util.Format;

/** Menyusun laporan sebagai data murni (tanpa Swing) agar dapat ditampilkan, dicetak, dan diekspor. */
public class KontrolLaporan {
    private final PenyetorDAO penyetorDao = DAOFactory.penyetor();
    private final SetoranDAO setoranDao = DAOFactory.setoran();
    private final StokDAO stokDao = DAOFactory.stok();
    private final PenarikanDAO penarikanDao = DAOFactory.penarikan();
    private final PesananDAO pesananDao = DAOFactory.pesanan();
    private final PengirimanDAO pengirimanDao = DAOFactory.pengiriman();

    public LaporanData susun(JenisLaporan jenis, String dariTeks, String sampaiTeks) throws SibisaException {
        ValidatorInput.wajibPilih("Jenis laporan", jenis);
        LocalDate dari = ValidatorInput.tanggal("Tanggal awal", dariTeks);
        LocalDate sampai = ValidatorInput.tanggal("Tanggal akhir", sampaiTeks);
        if (dari.isAfter(sampai)) {
            throw new DataTidakValidException("Periode", "Tanggal awal tidak boleh setelah tanggal akhir.");
        }
        String periode = "Periode: " + dari + " s.d. " + sampai;
        return switch (jenis) {
            case PENYETOR -> laporanPenyetor(periode, dari, sampai);
            case SETORAN -> laporanSetoran(periode, dari, sampai);
            case STOK -> laporanStok();
            case KEUANGAN -> laporanKeuangan(periode, dari, sampai);
            case PESANAN -> laporanPesanan(periode, dari, sampai);
            case PENGIRIMAN -> laporanPengiriman(periode, dari, sampai);
        };
    }

    private boolean dalam(LocalDate tanggal, LocalDate dari, LocalDate sampai) {
        return !tanggal.isBefore(dari) && !tanggal.isAfter(sampai);
    }

    private LaporanData laporanPenyetor(String periode, LocalDate dari, LocalDate sampai) throws SibisaException {
        List<String[]> baris = new ArrayList<>();
        long totalSaldo = 0;
        for (Penyetor p : penyetorDao.semua()) {
            if (dalam(p.getTanggalDaftar(), dari, sampai)) {
                baris.add(new String[]{p.getKode(), p.getNama(), p.getAlamat(), p.getTelepon(),
                    p.getTanggalDaftar().toString(), Format.rupiah(p.getSaldo())});
                totalSaldo += p.getSaldo();
            }
        }
        return new LaporanData("Laporan Data Penyetor", periode + " (tanggal pendaftaran)",
                new String[]{"Kode", "Nama", "Alamat", "Telepon", "Terdaftar", "Saldo"}, baris,
                List.of("Jumlah penyetor: " + baris.size(), "Total saldo: " + Format.rupiah(totalSaldo)));
    }

    private LaporanData laporanSetoran(String periode, LocalDate dari, LocalDate sampai) throws SibisaException {
        List<Setoran> daftar = setoranDao.semua().stream()
                .filter(s -> dalam(s.getTanggal(), dari, sampai))
                .sorted(Comparator.comparing(Setoran::getTanggal)).toList();
        List<String[]> baris = new ArrayList<>();
        double berat = 0;
        long nilai = 0;
        for (Setoran s : daftar) {
            baris.add(new String[]{s.getNomor(), s.getTanggal().toString(), s.getPenyetor().getNama(),
                s.namaJenisGabungan(), Format.kg(s.totalBerat()), Format.rupiah(s.totalNilai())});
            berat += s.totalBerat();
            nilai += s.totalNilai();
        }
        return new LaporanData("Laporan Transaksi Setoran", periode,
                new String[]{"Nomor", "Tanggal", "Penyetor", "Jenis Sampah", "Berat", "Total Nilai"}, baris,
                List.of("Jumlah transaksi: " + daftar.size(), "Total berat: " + Format.kg(berat),
                        "Total nilai: " + Format.rupiah(nilai)));
    }

    private LaporanData laporanStok() throws SibisaException {
        List<String[]> baris = new ArrayList<>();
        double kg = 0;
        long nilai = 0;
        for (StokSampah s : stokDao.semua()) {
            baris.add(new String[]{s.getJenis().getKode(), s.getJenis().getNama(), s.getJenis().getKategori(),
                Format.kg(s.getJumlahKg()), Format.rupiah(s.getJenis().getHargaPerKg()),
                Format.rupiah(s.nilai()), s.menipis() ? "Menipis" : "Aman"});
            kg += s.getJumlahKg();
            nilai += s.nilai();
        }
        return new LaporanData("Laporan Pengelolaan Stok", "Kondisi stok saat ini (" + LocalDate.now() + ")",
                new String[]{"Kode", "Jenis", "Kategori", "Stok", "Harga Beli/kg", "Nilai Stok", "Status"}, baris,
                List.of("Total stok: " + Format.kg(kg), "Total nilai stok: " + Format.rupiah(nilai)));
    }

    private LaporanData laporanKeuangan(String periode, LocalDate dari, LocalDate sampai) throws SibisaException {
        // setoran dan penarikan digabung dalam satu daftar bertipe Transaksi
        List<Transaksi> daftar = new ArrayList<>(setoranDao.semua());
        daftar.addAll(penarikanDao.semua());
        List<Transaksi> terpilih = daftar.stream().filter(t -> dalam(t.getTanggal(), dari, sampai))
                .sorted(Comparator.comparing(Transaksi::getTanggal).thenComparing(Transaksi::getId)).toList();
        List<String[]> baris = new ArrayList<>();
        for (Transaksi t : terpilih) {
            long efek = t.pengaruhSaldo();
            baris.add(new String[]{t.getTanggal().toString(), t.getNomor(), t.jenis(), t.keterangan(),
                efek > 0 ? Format.rupiah(efek) : "-", efek < 0 ? Format.rupiah(-efek) : "-"});
        }
        long masuk = RekapKeuangan.totalPenambahan(terpilih);
        long keluar = RekapKeuangan.totalPengurangan(terpilih);
        long menunggu = penarikanDao.semua().stream().filter(t -> !t.sudahFinal()).count();
        return new LaporanData("Laporan Transaksi Keuangan dan Penarikan", periode,
                new String[]{"Tanggal", "Nomor", "Jenis", "Keterangan", "Penambahan Saldo", "Penarikan"}, baris,
                List.of("Total penambahan saldo: " + Format.rupiah(masuk),
                        "Total penarikan disetujui: " + Format.rupiah(keluar),
                        "Selisih: " + Format.rupiah(masuk - keluar),
                        "Permintaan penarikan menunggu: " + menunggu));
    }

    private LaporanData laporanPesanan(String periode, LocalDate dari, LocalDate sampai) throws SibisaException {
        List<PesananMitra> daftar = pesananDao.semua().stream()
                .filter(p -> dalam(p.getTanggal(), dari, sampai))
                .sorted(Comparator.comparing(PesananMitra::getTanggal)).toList();
        List<String[]> baris = new ArrayList<>();
        double kg = 0;
        for (PesananMitra p : daftar) {
            baris.add(new String[]{p.getNomor(), p.getTanggal().toString(), p.getMitra().getNama(),
                p.getJenisSampah().getNama(), Format.kg(p.getJumlahKg()), p.labelStatus()});
            kg += p.getJumlahKg();
        }
        return new LaporanData("Laporan Pesanan Mitra", periode,
                new String[]{"Nomor", "Tanggal", "Mitra", "Jenis Sampah", "Jumlah", "Status"}, baris,
                List.of("Jumlah pesanan: " + daftar.size(), "Total dipesan: " + Format.kg(kg)));
    }

    private LaporanData laporanPengiriman(String periode, LocalDate dari, LocalDate sampai) throws SibisaException {
        List<Pengiriman> daftar = pengirimanDao.semua().stream()
                .filter(k -> dalam(k.getTanggal(), dari, sampai))
                .sorted(Comparator.comparing(Pengiriman::getTanggal)).toList();
        List<String[]> baris = new ArrayList<>();
        double kg = 0;
        for (Pengiriman k : daftar) {
            baris.add(new String[]{k.getNomor(), k.getTanggal().toString(), k.getPesanan().getMitra().getNama(),
                k.getPesanan().getJenisSampah().getNama(), Format.kg(k.getBeratKg()), k.labelStatus()});
            kg += k.getBeratKg();
        }
        return new LaporanData("Laporan Pengiriman Sampah", periode,
                new String[]{"Nomor", "Tanggal", "Mitra", "Jenis Sampah", "Berat", "Status"}, baris,
                List.of("Jumlah pengiriman: " + daftar.size(), "Total berat dikirim: " + Format.kg(kg)));
    }
}
