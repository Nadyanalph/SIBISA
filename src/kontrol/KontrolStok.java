package kontrol;

// [Atribusi AI] Dibantu Claude: controller stok; ditinjau mahasiswa.
import basisdata.DAOFactory;
import basisdata.StokDAO;
import eksepsi.KesalahanBasisDataException;
import java.util.List;
import model.StokSampah;

public class KontrolStok {
    private final StokDAO dao;

    public KontrolStok() { this(DAOFactory.stok()); }

    public KontrolStok(StokDAO dao) { this.dao = dao; }

    public List<StokSampah> semua() throws KesalahanBasisDataException { return dao.semua(); }

    public List<StokSampah> yangMenipis() throws KesalahanBasisDataException {
        return dao.semua().stream().filter(StokSampah::menipis).toList();
    }

    public double totalKg() throws KesalahanBasisDataException {
        return dao.semua().stream().mapToDouble(StokSampah::getJumlahKg).sum();
    }
}
