package basisdata;

// [Atribusi AI] Dibantu Claude: implementasi DAO mitra; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.Mitra;

public class MitraDAOMySQL extends DAODasar implements MitraDAO {
    private static final String SELECT = "SELECT " + PemetaBaris.KOLOM_MITRA + " FROM mitra m ";

    @Override
    public void simpan(Mitra m) throws KesalahanBasisDataException {
        String sql = "INSERT INTO mitra (kode, nama, alamat, telepon, produk_olahan) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getKode());
            ps.setString(2, m.getNama());
            ps.setString(3, m.getAlamat());
            ps.setString(4, m.getTelepon());
            ps.setString(5, m.getProdukOlahan());
            ps.executeUpdate();
            m.setId(idBaru(ps));
        } catch (SQLException e) {
            throw galat("menyimpan mitra", e);
        }
    }

    @Override
    public void perbarui(Mitra m) throws KesalahanBasisDataException {
        String sql = "UPDATE mitra SET nama = ?, alamat = ?, telepon = ?, produk_olahan = ? WHERE id = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, m.getNama());
            ps.setString(2, m.getAlamat());
            ps.setString(3, m.getTelepon());
            ps.setString(4, m.getProdukOlahan());
            ps.setInt(5, m.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("memperbarui mitra", e);
        }
    }

    @Override
    public void hapus(int id) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement("DELETE FROM mitra WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("menghapus mitra", e);
        }
    }

    @Override
    public Optional<Mitra> cariId(int id) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement(SELECT + "WHERE m.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(PemetaBaris.mitra(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw galat("membaca mitra", e);
        }
    }

    @Override
    public List<Mitra> semua() throws KesalahanBasisDataException {
        List<Mitra> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(SELECT + "ORDER BY m.nama");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(PemetaBaris.mitra(rs));
            }
        } catch (SQLException e) {
            throw galat("membaca data mitra", e);
        }
        return hasil;
    }
}
