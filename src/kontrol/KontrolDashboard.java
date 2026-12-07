package kontrol;

// [Atribusi AI] Dibantu Claude: controller ringkasan dashboard; ditinjau mahasiswa.
import basisdata.DAOFactory;
import basisdata.PenarikanDAO;
import basisdata.PengirimanDAO;
import basisdata.PenyetorDAO;
import basisdata.PesananDAO;
import basisdata.SetoranDAO;
import basisdata.StokDAO;
import eksepsi.KesalahanBasisDataException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import model.Penyetor;
import model.PesananMitra;
import model.Setoran;
import model.StatusProses;
import model.StokSampah;
import model.Transaksi;

public class KontrolDashboard {
    private static final int BANYAK_BULAN = 6;
    private static final int BANYAK_AKTIVITAS = 6;

    private final PenyetorDAO penyetorDao;
    private final SetoranDAO setoranDao;
    private final StokDAO stokDao;
    private final PenarikanDAO penarikanDao;
    private final PesananDAO pesananDao;
    private final PengirimanDAO pengirimanDao;

    public KontrolDashboard() {
        this.penyetorDao = DAOFactory.penyetor();
        this.setoranDao = DAOFactory.setoran();
        this.stokDao = DAOFactory.stok();
        this.penarikanDao = DAOFactory.penarikan();
        this.pesananDao = DAOFactory.pesanan();
        this.pengirimanDao = DAOFactory.pengiriman();
    }

    public RingkasanDashboard ringkasan() throws KesalahanBasisDataException {
        List<Penyetor> penyetor = penyetorDao.semua();
        List<Setoran> setoran = setoranDao.semua();
        List<StokSampah> stok = stokDao.semua();
        List<PesananMitra> pesanan = pesananDao.semua();

        double totalSampah = setoran.stream().mapToDouble(Setoran::totalBerat).sum();
        double totalStok = stok.stream().mapToDouble(StokSampah::getJumlahKg).sum();
        long totalSaldo = penyetor.stream().mapToLong(Penyetor::getSaldo).sum();
        int menunggu = (int) pesanan.stream().filter(p -> p.getStatus() == StatusProses.DIAJUKAN).count();

        // semua jenis transaksi dikumpulkan dalam satu daftar bertipe induk dan diurutkan polimorfik
        List<Transaksi> semuaTransaksi = new ArrayList<>(setoran);
        semuaTransaksi.addAll(penarikanDao.semua());
        semuaTransaksi.addAll(pesanan);
        semuaTransaksi.addAll(pengirimanDao.semua());
        List<String> aktivitas = semuaTransaksi.stream()
                .sorted(Comparator.comparing(Transaksi::getTanggal).thenComparing(Transaksi::getId).reversed())
                .limit(BANYAK_AKTIVITAS)
                .map(Transaksi::ringkasan)
                .toList();

        return new RingkasanDashboard(penyetor.size(), totalSampah, setoran.size(), totalStok, totalSaldo,
                pesanan.size(), menunggu, perBulan(setoran), perJenis(stok), aktivitas);
    }

    /** Total berat setoran enam bulan terakhir; bulan tanpa setoran tetap tampil bernilai nol. */
    private Map<String, Double> perBulan(List<Setoran> setoran) {
        Map<YearMonth, Double> total = new LinkedHashMap<>();
        YearMonth sekarang = YearMonth.now();
        for (int i = BANYAK_BULAN - 1; i >= 0; i--) {
            total.put(sekarang.minusMonths(i), 0.0);
        }
        for (Setoran s : setoran) {
            total.computeIfPresent(YearMonth.from(s.getTanggal()), (bulan, nilai) -> nilai + s.totalBerat());
        }
        DateTimeFormatter format = DateTimeFormatter.ofPattern("MMM yy", Locale.forLanguageTag("id-ID"));
        Map<String, Double> hasil = new LinkedHashMap<>();
        total.forEach((bulan, nilai) -> hasil.put(bulan.format(format), nilai));
        return hasil;
    }

    private Map<String, Double> perJenis(List<StokSampah> stok) {
        Map<String, Double> hasil = new LinkedHashMap<>();
        stok.stream()
                .sorted(Comparator.comparingDouble(StokSampah::getJumlahKg).reversed())
                .forEach(s -> hasil.put(s.getJenis().getNama(), s.getJumlahKg()));
        return hasil;
    }
}
