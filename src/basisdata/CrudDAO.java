package basisdata;

// [Atribusi AI] Dibantu Claude: antarmuka DAO generic; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak CRUD untuk semua entitas. Tidak menyebut satu pun istilah JDBC, sehingga lapisan
 * di atasnya tidak bergantung pada cara penyimpanan (MySQL, berkas, atau memori).
 */
public interface CrudDAO<T> {
    void simpan(T objek) throws KesalahanBasisDataException;

    void perbarui(T objek) throws KesalahanBasisDataException;

    void hapus(int id) throws KesalahanBasisDataException;

    Optional<T> cariId(int id) throws KesalahanBasisDataException;

    List<T> semua() throws KesalahanBasisDataException;
}
