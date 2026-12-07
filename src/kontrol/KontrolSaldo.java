package kontrol;

// [Atribusi AI] Dibantu Claude: controller saldo dan penarikan dana; ditinjau mahasiswa.
import basisdata.DAOFactory;
import basisdata.KoneksiDB;
import basisdata.PenarikanDAO;
import basisdata.PenyetorDAO;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import eksepsi.SibisaException;
import java.time.LocalDate;
import java.util.List;
import layanan.PemeriksaSaldo;
import layanan.ValidatorInput;
import model.PenarikanSaldo;
import model.Penyetor;
import model.StatusProses;
import util.PembuatKode;

/** Saldo bertambah otomatis dari setoran; berkurang hanya bila penarikan disetujui admin. */
public class KontrolSaldo {
    private final PenyetorDAO penyetorDao;
    private final PenarikanDAO penarikanDao;

    public KontrolSaldo() { this(DAOFactory.penyetor(), DAOFactory.penarikan()); }

    public KontrolSaldo(PenyetorDAO penyetorDao, PenarikanDAO penarikanDao) {
        this.penyetorDao = penyetorDao;
        this.penarikanDao = penarikanDao;
    }

    public List<Penyetor> daftarSaldo() throws KesalahanBasisDataException { return penyetorDao.semua(); }

    public List<PenarikanSaldo> semuaPenarikan() throws KesalahanBasisDataException { return penarikanDao.semua(); }

    public PenarikanSaldo ajukan(Penyetor penyetor, String jumlahTeks, String keterangan) throws SibisaException {
        Penyetor p = ValidatorInput.wajibPilih("Penyetor", penyetor);
        long jumlah = ValidatorInput.rupiahPositif("Jumlah penarikan", jumlahTeks);
        String ket = ValidatorInput.opsional("Keterangan", keterangan, 150);
        Penyetor terkini = ambilPenyetor(p.getId());
        PemeriksaSaldo.pastikanCukup(terkini.getNama(), terkini.getSaldo(), jumlah);
        List<String> nomorAda = penarikanDao.semua().stream().map(PenarikanSaldo::getNomor).toList();
        PenarikanSaldo t = new PenarikanSaldo(0, PembuatKode.berikut("TRK-", nomorAda), LocalDate.now(),
                p, jumlah, StatusProses.DIAJUKAN, ket);
        penarikanDao.simpan(t);
        return t;
    }

    /** Menyetujui penarikan: saldo diperiksa ulang lalu dikurangi dalam satu transaksi. */
    public void setujui(PenarikanSaldo t) throws SibisaException {
        PenarikanSaldo terkini = ambilMenunggu(t);
        KoneksiDB.getInstance().jalankanTransaksi(() -> {
            Penyetor p = ambilPenyetor(terkini.getPenyetor().getId());
            PemeriksaSaldo.pastikanCukup(p.getNama(), p.getSaldo(), terkini.getJumlah());
            penyetorDao.ubahSaldo(p.getId(), -terkini.getJumlah());
            terkini.setStatus(StatusProses.DISETUJUI);
            penarikanDao.perbarui(terkini);
        });
    }

    public void tolak(PenarikanSaldo t) throws SibisaException {
        PenarikanSaldo terkini = ambilMenunggu(t);
        terkini.setStatus(StatusProses.DITOLAK);
        penarikanDao.perbarui(terkini);
    }

    public void hapus(PenarikanSaldo t) throws SibisaException {
        if (t.getStatus() == StatusProses.DISETUJUI) {
            throw new DataTidakValidException("Status",
                    "Penarikan yang sudah disetujui tidak dapat dihapus karena saldo sudah berkurang.");
        }
        penarikanDao.hapus(t.getId());
    }

    private Penyetor ambilPenyetor(int id) throws SibisaException {
        return penyetorDao.cariId(id).orElseThrow(
                () -> new DataTidakValidException("Penyetor", "Data penyetor sudah tidak ada."));
    }

    private PenarikanSaldo ambilMenunggu(PenarikanSaldo t) throws SibisaException {
        PenarikanSaldo terkini = penarikanDao.cariId(t.getId()).orElseThrow(
                () -> new DataTidakValidException("Penarikan", "Data penarikan sudah tidak ada."));
        if (terkini.sudahFinal()) {
            throw new DataTidakValidException("Status", "Penarikan " + terkini.getNomor() + " sudah diproses ("
                    + terkini.labelStatus() + ").");
        }
        return terkini;
    }
}
