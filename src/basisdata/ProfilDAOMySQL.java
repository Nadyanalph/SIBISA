package basisdata;

// [Atribusi AI] Dibantu Claude: implementasi DAO profil; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class ProfilDAOMySQL extends DAODasar implements ProfilDAO {

    @Override
    public Map<String, String> semua() throws KesalahanBasisDataException {
        Map<String, String> hasil = new LinkedHashMap<>();
        try (PreparedStatement ps = koneksi().prepareStatement("SELECT kunci, nilai FROM profil");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.put(rs.getString("kunci"), rs.getString("nilai"));
            }
        } catch (SQLException e) {
            throw galat("membaca profil", e);
        }
        return hasil;
    }

    @Override
    public void simpan(String kunci, String nilai) throws KesalahanBasisDataException {
        String sql = "INSERT INTO profil (kunci, nilai) VALUES (?, ?) ON DUPLICATE KEY UPDATE nilai = VALUES(nilai)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, kunci);
            ps.setString(2, nilai);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("menyimpan profil", e);
        }
    }
}
