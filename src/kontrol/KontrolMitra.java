package kontrol;

// [Atribusi AI] Dibantu Claude: controller CRUD mitra pengolah; ditinjau mahasiswa.
import basisdata.DAOFactory;
import basisdata.MitraDAO;
import eksepsi.KesalahanBasisDataException;
import eksepsi.SibisaException;
import java.util.List;
import layanan.ValidatorInput;
import model.Mitra;
import util.PembuatKode;

public class KontrolMitra {
    private final MitraDAO dao;

    public KontrolMitra() { this(DAOFactory.mitra()); }

    public KontrolMitra(MitraDAO dao) { this.dao = dao; }

    public List<Mitra> semua() throws KesalahanBasisDataException { return dao.semua(); }

    public Mitra baru(String nama, String alamat, String telepon, String produk) throws SibisaException {
        List<String> kodeAda = dao.semua().stream().map(Mitra::getKode).toList();
        Mitra m = new Mitra(0, PembuatKode.berikut("MTR-", kodeAda),
                ValidatorInput.wajibIsi("Nama mitra", nama, 80),
                ValidatorInput.wajibIsi("Alamat", alamat, 150),
                ValidatorInput.telepon(telepon),
                ValidatorInput.wajibIsi("Produk olahan", produk, 100));
        dao.simpan(m);
        return m;
    }

    public void ubah(Mitra m, String nama, String alamat, String telepon, String produk) throws SibisaException {
        String n = ValidatorInput.wajibIsi("Nama mitra", nama, 80);
        String a = ValidatorInput.wajibIsi("Alamat", alamat, 150);
        String t = ValidatorInput.telepon(telepon);
        String p = ValidatorInput.wajibIsi("Produk olahan", produk, 100);
        m.setNama(n);
        m.setAlamat(a);
        m.setTelepon(t);
        m.setProdukOlahan(p);
        dao.perbarui(m);
    }

    public void hapus(Mitra m) throws KesalahanBasisDataException { dao.hapus(m.getId()); }
}
