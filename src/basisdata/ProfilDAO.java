package basisdata;

// [Atribusi AI] Dibantu Claude: antarmuka DAO profil; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import java.util.Map;

/** Profil bank sampah disimpan sebagai pasangan kunci dan nilai. */
public interface ProfilDAO {
    Map<String, String> semua() throws KesalahanBasisDataException;

    void simpan(String kunci, String nilai) throws KesalahanBasisDataException;
}
