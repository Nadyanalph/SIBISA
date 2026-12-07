package kontrol;

// [Atribusi AI] Dibantu Claude: controller pesanan mitra; ditinjau mahasiswa.
import basisdata.DAOFactory;
import basisdata.JenisSampahDAO;
import basisdata.MitraDAO;
import basisdata.PesananDAO;
import basisdata.StokDAO;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import eksepsi.SibisaException;
import java.time.LocalDate;
import java.util.List;
import layanan.PemeriksaStok;
import layanan.ValidatorInput;
import model.JenisSampah;
import model.Mitra;
import model.PesananMitra;
import model.StatusProses;
import util.Format;
import util.PembuatKode;

public class KontrolPesanan {
    private final PesananDAO dao;
    private final MitraDAO mitraDao;
    private final JenisSampahDAO jenisDao;
    private final StokDAO stokDao;

    public KontrolPesanan() {
        this(DAOFactory.pesanan(), DAOFactory.mitra(), DAOFactory.jenisSampah(), DAOFactory.stok());
    }

    public KontrolPesanan(PesananDAO dao, MitraDAO mitraDao, JenisSampahDAO jenisDao, StokDAO stokDao) {
        this.dao = dao;
        this.mitraDao = mitraDao;
        this.jenisDao = jenisDao;
        this.stokDao = stokDao;
    }

    public List<PesananMitra> semua() throws KesalahanBasisDataException { return dao.semua(); }

    public List<Mitra> daftarMitra() throws KesalahanBasisDataException { return mitraDao.semua(); }

    public List<JenisSampah> daftarJenis() throws KesalahanBasisDataException { return jenisDao.semua(); }

    public PesananMitra baru(Mitra mitra, JenisSampah jenis, String jumlahTeks, String tanggalTeks, String catatan)
            throws SibisaException {
        List<String> nomorAda = dao.semua().stream().map(PesananMitra::getNomor).toList();
        PesananMitra p = new PesananMitra(0, PembuatKode.berikut("PSN-", nomorAda),
                ValidatorInput.tanggal("Tanggal", tanggalTeks),
                ValidatorInput.wajibPilih("Mitra", mitra), ValidatorInput.wajibPilih("Jenis sampah", jenis),
                ValidatorInput.beratPositif("Jumlah pesanan", jumlahTeks), StatusProses.DIAJUKAN,
                ValidatorInput.opsional("Catatan", catatan, 150));
        dao.simpan(p);
        return p;
    }

    /** Pesanan hanya dapat diubah selama masih menunggu keputusan. */
    public void ubah(PesananMitra lama, Mitra mitra, JenisSampah jenis, String jumlahTeks, String tanggalTeks,
                     String catatan) throws SibisaException {
        pastikanMenunggu(lama, "diubah");
        PesananMitra baru = new PesananMitra(lama.getId(), lama.getNomor(),
                ValidatorInput.tanggal("Tanggal", tanggalTeks),
                ValidatorInput.wajibPilih("Mitra", mitra), ValidatorInput.wajibPilih("Jenis sampah", jenis),
                ValidatorInput.beratPositif("Jumlah pesanan", jumlahTeks), lama.getStatus(),
                ValidatorInput.opsional("Catatan", catatan, 150));
        dao.perbarui(baru);
    }

    public void hapus(PesananMitra p) throws SibisaException {
        if (p.getStatus() != StatusProses.DIAJUKAN && p.getStatus() != StatusProses.DITOLAK) {
            throw new DataTidakValidException("Status",
                    "Pesanan yang sudah disetujui atau dikirim tidak dapat dihapus.");
        }
        dao.hapus(p.getId());
    }

    /** Ringkasan ketersediaan stok untuk satu pesanan. */
    public String periksaStok(PesananMitra p) throws KesalahanBasisDataException {
        double tersedia = stokDao.jumlah(p.getJenisSampah().getId());
        String hasil = tersedia >= p.getJumlahKg() ? "CUKUP" : "KURANG " + Format.kg(p.getJumlahKg() - tersedia);
        return "Stok " + p.getJenisSampah().getNama() + " tersedia " + Format.kg(tersedia)
                + ", dipesan " + Format.kg(p.getJumlahKg()) + ": " + hasil + ".";
    }

    public void setujui(PesananMitra p) throws SibisaException {
        PesananMitra terkini = ambil(p);
        pastikanMenunggu(terkini, "disetujui");
        PemeriksaStok.pastikanCukup(terkini.getJenisSampah().getNama(),
                stokDao.jumlah(terkini.getJenisSampah().getId()), terkini.getJumlahKg());
        terkini.setStatus(StatusProses.DISETUJUI);
        dao.perbarui(terkini);
    }

    public void tolak(PesananMitra p, String alasan) throws SibisaException {
        PesananMitra terkini = ambil(p);
        pastikanMenunggu(terkini, "ditolak");
        String ket = ValidatorInput.opsional("Alasan", alasan, 120);
        terkini.setStatus(StatusProses.DITOLAK);
        terkini.setCatatan(ket.isEmpty() ? "Ditolak admin" : "Ditolak: " + ket);
        dao.perbarui(terkini);
    }

    private PesananMitra ambil(PesananMitra p) throws SibisaException {
        return dao.cariId(p.getId()).orElseThrow(
                () -> new DataTidakValidException("Pesanan", "Data pesanan sudah tidak ada."));
    }

    private void pastikanMenunggu(PesananMitra p, String aksi) throws DataTidakValidException {
        if (p.getStatus() != StatusProses.DIAJUKAN) {
            throw new DataTidakValidException("Status", "Pesanan " + p.getNomor() + " berstatus "
                    + p.labelStatus() + " sehingga tidak dapat " + aksi + ".");
        }
    }
}
