package basisdata;

// [Atribusi AI] Dibantu Claude: antarmuka DAO setoran; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import java.util.List;
import model.Setoran;

/** Setoran adalah catatan keuangan, sehingga tidak diubah: koreksi dilakukan dengan hapus lalu catat ulang. */
public interface SetoranDAO {
    void simpan(Setoran setoran) throws KesalahanBasisDataException;

    void hapus(int id) throws KesalahanBasisDataException;

    List<Setoran> semua() throws KesalahanBasisDataException;
}
