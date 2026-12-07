package kontrol;

// [Atribusi AI] Dibantu Claude: controller CRUD jenis sampah; ditinjau mahasiswa.
import basisdata.DAOFactory;
import basisdata.JenisSampahDAO;
import basisdata.KoneksiDB;
import basisdata.StokDAO;
import eksepsi.KesalahanBasisDataException;
import eksepsi.SibisaException;
import java.util.List;
import layanan.ValidatorInput;
import model.JenisSampah;
import util.PembuatKode;

public class KontrolJenisSampah {
    private final JenisSampahDAO dao;
    private final StokDAO stokDao;

    public KontrolJenisSampah() { this(DAOFactory.jenisSampah(), DAOFactory.stok()); }

    public KontrolJenisSampah(JenisSampahDAO dao, StokDAO stokDao) {
        this.dao = dao;
        this.stokDao = stokDao;
    }

    public List<JenisSampah> semua() throws KesalahanBasisDataException { return dao.semua(); }

    public JenisSampah baru(String nama, String kategori, String hargaTeks, String satuan, String deskripsi)
            throws SibisaException {
        JenisSampah j = rakit(0, null, nama, kategori, hargaTeks, satuan, deskripsi);
        List<String> kodeAda = dao.semua().stream().map(JenisSampah::getKode).toList();
        JenisSampah baru = new JenisSampah(0, PembuatKode.berikut("JNS-", kodeAda), j.getNama(), j.getKategori(),
                j.getHargaPerKg(), j.getSatuan(), j.getDeskripsi());
        // jenis baru dan baris stok awalnya (0 kg) disimpan sekaligus
        KoneksiDB.getInstance().jalankanTransaksi(() -> {
            dao.simpan(baru);
            stokDao.ubahJumlah(baru.getId(), 0);
        });
        return baru;
    }

    public void ubah(JenisSampah j, String nama, String kategori, String hargaTeks, String satuan, String deskripsi)
            throws SibisaException {
        JenisSampah isi = rakit(j.getId(), j.getKode(), nama, kategori, hargaTeks, satuan, deskripsi);
        j.setNama(isi.getNama());
        j.setKategori(isi.getKategori());
        j.setHargaPerKg(isi.getHargaPerKg());
        j.setSatuan(isi.getSatuan());
        j.setDeskripsi(isi.getDeskripsi());
        dao.perbarui(j);
    }

    public void hapus(JenisSampah j) throws KesalahanBasisDataException { dao.hapus(j.getId()); }

    /** Memvalidasi seluruh masukan lalu merakit objek sementara. */
    private JenisSampah rakit(int id, String kode, String nama, String kategori, String hargaTeks,
                              String satuan, String deskripsi) throws SibisaException {
        return new JenisSampah(id, kode,
                ValidatorInput.wajibIsi("Nama jenis sampah", nama, 60),
                ValidatorInput.wajibPilih("Kategori", kategori),
                ValidatorInput.rupiahPositif("Harga beli per kg", hargaTeks),
                ValidatorInput.wajibIsi("Satuan", satuan, 10),
                ValidatorInput.opsional("Deskripsi", deskripsi, 255));
    }
}
