package basisdata;

// [Atribusi AI] Dibantu Claude: antarmuka DAO penyetor; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import model.Penyetor;

public interface PenyetorDAO extends CrudDAO<Penyetor> {
    /** Menambah (selisih positif) atau mengurangi (negatif) saldo penyetor. */
    void ubahSaldo(int id, long selisih) throws KesalahanBasisDataException;
}
