package kontrol;

// [Atribusi AI] Dibantu Claude: controller pengiriman dengan transaksi stok; ditinjau mahasiswa.
import basisdata.DAOFactory;
import basisdata.KoneksiDB;
import basisdata.PengirimanDAO;
import basisdata.PesananDAO;
import basisdata.StokDAO;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import eksepsi.SibisaException;
import java.time.LocalDate;
import java.util.List;
import layanan.PemeriksaStok;
import layanan.ValidatorInput;
import model.Pengiriman;
import model.PesananMitra;
import model.StatusProses;
import util.Format;
import util.PembuatKode;

/** Pengiriman mengurangi stok; pembatalan mengembalikannya; penerimaan menutup pesanan. */
public class KontrolPengiriman {
    private final PengirimanDAO dao;
    private final PesananDAO pesananDao;
    private final StokDAO stokDao;

    public KontrolPengiriman() { this(DAOFactory.pengiriman(), DAOFactory.pesanan(), DAOFactory.stok()); }

    public KontrolPengiriman(PengirimanDAO dao, PesananDAO pesananDao, StokDAO stokDao) {
        this.dao = dao;
        this.pesananDao = pesananDao;
        this.stokDao = stokDao;
    }

    public List<Pengiriman> semua() throws KesalahanBasisDataException { return dao.semua(); }

    /** Pesanan yang sudah disetujui dan belum dikirim. */
    public List<PesananMitra> pesananSiapKirim() throws KesalahanBasisDataException {
        return pesananDao.semua().stream().filter(p -> p.getStatus() == StatusProses.DISETUJUI).toList();
    }

    public Pengiriman kirim(PesananMitra pesanan, String beratTeks, String tanggalTeks) throws SibisaException {
        PesananMitra dipilih = ValidatorInput.wajibPilih("Pesanan", pesanan);
        double berat = ValidatorInput.beratPositif("Berat kirim", beratTeks);
        LocalDate tanggal = ValidatorInput.tanggal("Tanggal kirim", tanggalTeks);
        PesananMitra terkini = pesananDao.cariId(dipilih.getId()).orElseThrow(
                () -> new DataTidakValidException("Pesanan", "Data pesanan sudah tidak ada."));
        if (terkini.getStatus() != StatusProses.DISETUJUI) {
            throw new DataTidakValidException("Pesanan", "Hanya pesanan berstatus Disetujui yang dapat dikirim.");
        }
        if (berat > terkini.getJumlahKg()) {
            throw new DataTidakValidException("Berat kirim",
                    "Berat kirim tidak boleh melebihi jumlah pesanan (" + Format.kg(terkini.getJumlahKg()) + ").");
        }
        List<String> nomorAda = dao.semua().stream().map(Pengiriman::getNomor).toList();
        Pengiriman k = new Pengiriman(0, PembuatKode.berikut("KRM-", nomorAda), tanggal, terkini, berat,
                StatusProses.DIKIRIM);
        int jenisId = terkini.getJenisSampah().getId();
        // stok berkurang, pengiriman tercatat, dan pesanan berubah status dalam satu transaksi
        KoneksiDB.getInstance().jalankanTransaksi(() -> {
            PemeriksaStok.pastikanCukup(terkini.getJenisSampah().getNama(), stokDao.jumlah(jenisId), berat);
            stokDao.ubahJumlah(jenisId, -berat);
            dao.simpan(k);
            terkini.setStatus(StatusProses.DIKIRIM);
            pesananDao.perbarui(terkini);
        });
        return k;
    }

    public void tandaiDiterima(Pengiriman k) throws SibisaException {
        Pengiriman terkini = ambil(k);
        if (terkini.getStatus() != StatusProses.DIKIRIM) {
            throw new DataTidakValidException("Status", "Pengiriman " + terkini.getNomor() + " sudah berstatus "
                    + terkini.labelStatus() + ".");
        }
        KoneksiDB.getInstance().jalankanTransaksi(() -> {
            terkini.setStatus(StatusProses.DITERIMA);
            dao.perbarui(terkini);
            terkini.getPesanan().setStatus(StatusProses.DITERIMA);
            pesananDao.perbarui(terkini.getPesanan());
        });
    }

    /** Membatalkan pengiriman yang belum diterima: stok kembali dan pesanan kembali Disetujui. */
    public void hapus(Pengiriman k) throws SibisaException {
        Pengiriman terkini = ambil(k);
        if (terkini.getStatus() != StatusProses.DIKIRIM) {
            throw new DataTidakValidException("Status",
                    "Pengiriman yang sudah diterima mitra tidak dapat dihapus.");
        }
        KoneksiDB.getInstance().jalankanTransaksi(() -> {
            stokDao.ubahJumlah(terkini.getPesanan().getJenisSampah().getId(), terkini.getBeratKg());
            dao.hapus(terkini.getId());
            terkini.getPesanan().setStatus(StatusProses.DISETUJUI);
            pesananDao.perbarui(terkini.getPesanan());
        });
    }

    private Pengiriman ambil(Pengiriman k) throws SibisaException {
        return dao.cariId(k.getId()).orElseThrow(
                () -> new DataTidakValidException("Pengiriman", "Data pengiriman sudah tidak ada."));
    }
}
