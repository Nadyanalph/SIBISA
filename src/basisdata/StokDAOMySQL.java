package basisdata;

// [Atribusi AI] Dibantu Claude: implementasi DAO stok; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.StokSampah;

public class StokDAOMySQL extends DAODasar implements StokDAO {

    @Override
    public List<StokSampah> semua() throws KesalahanBasisDataException {
        String sql = "SELECT COALESCE(st.jumlah_kg, 0) st_jumlah, " + PemetaBaris.KOLOM_JENIS
                + " FROM jenis_sampah j LEFT JOIN stok_sampah st ON st.jenis_id = j.id ORDER BY j.nama";
        List<StokSampah> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new StokSampah(PemetaBaris.jenis(rs), rs.getDouble("st_jumlah")));
            }
        } catch (SQLException e) {
            throw galat("membaca data stok", e);
        }
        return hasil;
    }

    @Override
    public double jumlah(int jenisId) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement("SELECT jumlah_kg FROM stok_sampah WHERE jenis_id = ?")) {
            ps.setInt(1, jenisId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        } catch (SQLException e) {
            throw galat("membaca stok", e);
        }
    }

    @Override
    public void ubahJumlah(int jenisId, double selisih) throws KesalahanBasisDataException {
        String sql = "INSERT INTO stok_sampah (jenis_id, jumlah_kg) VALUES (?, ?) "
                + "ON DUPLICATE KEY UPDATE jumlah_kg = jumlah_kg + VALUES(jumlah_kg)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setInt(1, jenisId);
            ps.setDouble(2, selisih);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("mengubah stok", e);
        }
    }
}
