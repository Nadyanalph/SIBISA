package basisdata;

// [Atribusi AI] Dibantu Claude: antarmuka DAO stok; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import java.util.List;
import model.StokSampah;

public interface StokDAO {
    List<StokSampah> semua() throws KesalahanBasisDataException;

    double jumlah(int jenisId) throws KesalahanBasisDataException;

    /** Menambah (positif) atau mengurangi (negatif) stok; baris stok dibuat bila belum ada. */
    void ubahJumlah(int jenisId, double selisih) throws KesalahanBasisDataException;
}
