package kontrol;

// [Atribusi AI] Dibantu Claude: controller CRUD penyetor; ditinjau mahasiswa.
import basisdata.DAOFactory;
import basisdata.PenyetorDAO;
import eksepsi.KesalahanBasisDataException;
import eksepsi.SibisaException;
import java.time.LocalDate;
import java.util.List;
import layanan.ValidatorInput;
import model.Penyetor;
import util.PembuatKode;

/** Controller penyetor: seluruh validasi dan aturan ada di sini, bukan di kelas tampilan. */
public class KontrolPenyetor {
    private final PenyetorDAO dao;

    public KontrolPenyetor() { this(DAOFactory.penyetor()); }

    public KontrolPenyetor(PenyetorDAO dao) { this.dao = dao; }

    public List<Penyetor> semua() throws KesalahanBasisDataException { return dao.semua(); }

    public Penyetor baru(String nama, String alamat, String telepon) throws SibisaException {
        String n = ValidatorInput.wajibIsi("Nama", nama, 80);
        String a = ValidatorInput.wajibIsi("Alamat", alamat, 150);
        String t = ValidatorInput.telepon(telepon);
        List<String> kodeAda = dao.semua().stream().map(Penyetor::getKode).toList();
        Penyetor p = new Penyetor(0, PembuatKode.berikut("PYT-", kodeAda), n, a, t, LocalDate.now(), 0);
        dao.simpan(p);
        return p;
    }

    public void ubah(Penyetor p, String nama, String alamat, String telepon) throws SibisaException {
        String n = ValidatorInput.wajibIsi("Nama", nama, 80);
        String a = ValidatorInput.wajibIsi("Alamat", alamat, 150);
        String t = ValidatorInput.telepon(telepon);
        p.setNama(n);
        p.setAlamat(a);
        p.setTelepon(t);
        dao.perbarui(p);
    }

    public void hapus(Penyetor p) throws KesalahanBasisDataException { dao.hapus(p.getId()); }
}
