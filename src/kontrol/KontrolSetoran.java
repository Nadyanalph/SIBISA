package kontrol;

// [Atribusi AI] Dibantu Claude: controller setoran dengan transaksi stok dan saldo; ditinjau mahasiswa.
import basisdata.DAOFactory;
import basisdata.JenisSampahDAO;
import basisdata.KoneksiDB;
import basisdata.PenyetorDAO;
import basisdata.SetoranDAO;
import basisdata.StokDAO;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import eksepsi.SaldoTidakCukupException;
import eksepsi.SibisaException;
import eksepsi.StokTidakCukupException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import layanan.PemeriksaSaldo;
import layanan.PemeriksaStok;
import layanan.ValidatorInput;
import model.DetailSetoran;
import model.JenisSampah;
import model.Penyetor;
import model.Setoran;
import util.PembuatKode;

/** Mencatat setoran: stok bertambah dan saldo penyetor bertambah dalam satu transaksi. */
public class KontrolSetoran {
    private final SetoranDAO setoranDao;
    private final PenyetorDAO penyetorDao;
    private final JenisSampahDAO jenisDao;
    private final StokDAO stokDao;

    public KontrolSetoran() {
        this(DAOFactory.setoran(), DAOFactory.penyetor(), DAOFactory.jenisSampah(), DAOFactory.stok());
    }

    public KontrolSetoran(SetoranDAO setoranDao, PenyetorDAO penyetorDao, JenisSampahDAO jenisDao, StokDAO stokDao) {
        this.setoranDao = setoranDao;
        this.penyetorDao = penyetorDao;
        this.jenisDao = jenisDao;
        this.stokDao = stokDao;
    }

    public List<Setoran> semua() throws KesalahanBasisDataException { return setoranDao.semua(); }

    public List<Penyetor> daftarPenyetor() throws KesalahanBasisDataException { return penyetorDao.semua(); }

    public List<JenisSampah> daftarJenis() throws KesalahanBasisDataException { return jenisDao.semua(); }

    /** Memvalidasi satu baris isian sebelum dimasukkan ke daftar setoran. */
    public ItemSetoran buatItem(JenisSampah jenis, String beratTeks, String hargaTeks) throws DataTidakValidException {
        JenisSampah j = ValidatorInput.wajibPilih("Jenis sampah", jenis);
        double berat = ValidatorInput.beratPositif("Berat", beratTeks);
        long harga = ValidatorInput.rupiahPositif("Harga per kg", hargaTeks);
        return new ItemSetoran(j, berat, harga);
    }

    public long hitungTotalNilai(List<ItemSetoran> item) {
        long total = 0;
        for (ItemSetoran i : item) { total += i.subtotal(); }
        return total;
    }

    public double hitungTotalBerat(List<ItemSetoran> item) {
        double total = 0;
        for (ItemSetoran i : item) { total += i.beratKg(); }
        return total;
    }

    public Setoran catat(Penyetor penyetor, String tanggalTeks, List<ItemSetoran> item) throws SibisaException {
        Penyetor p = ValidatorInput.wajibPilih("Penyetor", penyetor);
        LocalDate tanggal = ValidatorInput.tanggal("Tanggal", tanggalTeks);
        if (tanggal.isAfter(LocalDate.now())) {
            throw new DataTidakValidException("Tanggal", "Tanggal setoran tidak boleh melewati hari ini.");
        }
        if (item.isEmpty()) {
            throw new DataTidakValidException("Daftar sampah", "Tambahkan minimal satu jenis sampah ke daftar setoran.");
        }
        List<String> nomorAda = setoranDao.semua().stream().map(Setoran::getNomor).toList();
        Setoran s = new Setoran(0, PembuatKode.berikut("STR-", nomorAda), tanggal, p);
        for (ItemSetoran i : item) {
            s.tambahDetail(i.jenis(), i.beratKg(), i.hargaPerKg());
        }
        // setoran, penambahan stok, dan penambahan saldo harus berhasil bersama atau batal bersama
        KoneksiDB.getInstance().jalankanTransaksi(() -> {
            setoranDao.simpan(s);
            for (DetailSetoran d : s.getDetail()) {
                stokDao.ubahJumlah(d.getJenis().getId(), d.getBeratKg());
            }
            penyetorDao.ubahSaldo(p.getId(), s.totalNilai());
        });
        return s;
    }

    /** Membatalkan setoran: stok dan saldo dikembalikan, asalkan belum terpakai. */
    public void hapus(Setoran s) throws SibisaException {
        Map<Integer, Double> perJenis = new LinkedHashMap<>();
        Map<Integer, String> namaJenis = new LinkedHashMap<>();
        for (DetailSetoran d : s.getDetail()) {
            perJenis.merge(d.getJenis().getId(), d.getBeratKg(), Double::sum);
            namaJenis.put(d.getJenis().getId(), d.getJenis().getNama());
        }
        KoneksiDB.getInstance().jalankanTransaksi(() -> {
            try {
                for (Map.Entry<Integer, Double> e : perJenis.entrySet()) {
                    PemeriksaStok.pastikanCukup(namaJenis.get(e.getKey()), stokDao.jumlah(e.getKey()), e.getValue());
                    stokDao.ubahJumlah(e.getKey(), -e.getValue());
                }
                Penyetor terkini = penyetorDao.cariId(s.getPenyetor().getId()).orElseThrow(
                        () -> new DataTidakValidException("Penyetor", "Data penyetor sudah tidak ada."));
                PemeriksaSaldo.pastikanCukup(terkini.getNama(), terkini.getSaldo(), s.totalNilai());
            } catch (StokTidakCukupException | SaldoTidakCukupException e) {
                throw new DataTidakValidException("Setoran",
                        "Setoran tidak dapat dibatalkan karena sebagian hasilnya sudah terpakai. " + e.getMessage());
            }
            penyetorDao.ubahSaldo(s.getPenyetor().getId(), -s.totalNilai());
            setoranDao.hapus(s.getId());
        });
    }
}
