package basisdata;

// [Atribusi AI] Dibantu Claude: implementasi DAO jenis sampah; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.JenisSampah;

public class JenisSampahDAOMySQL extends DAODasar implements JenisSampahDAO {
    private static final String SELECT = "SELECT " + PemetaBaris.KOLOM_JENIS + " FROM jenis_sampah j ";

    @Override
    public void simpan(JenisSampah j) throws KesalahanBasisDataException {
        String sql = "INSERT INTO jenis_sampah (kode, nama, kategori, harga_per_kg, satuan, deskripsi) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, j.getKode());
            ps.setString(2, j.getNama());
            ps.setString(3, j.getKategori());
            ps.setLong(4, j.getHargaPerKg());
            ps.setString(5, j.getSatuan());
            ps.setString(6, j.getDeskripsi());
            ps.executeUpdate();
            j.setId(idBaru(ps));
        } catch (SQLException e) {
            throw galat("menyimpan jenis sampah", e);
        }
    }

    @Override
    public void perbarui(JenisSampah j) throws KesalahanBasisDataException {
        String sql = "UPDATE jenis_sampah SET nama = ?, kategori = ?, harga_per_kg = ?, satuan = ?, deskripsi = ? WHERE id = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, j.getNama());
            ps.setString(2, j.getKategori());
            ps.setLong(3, j.getHargaPerKg());
            ps.setString(4, j.getSatuan());
            ps.setString(5, j.getDeskripsi());
            ps.setInt(6, j.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("memperbarui jenis sampah", e);
        }
    }

    @Override
    public void hapus(int id) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement("DELETE FROM jenis_sampah WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("menghapus jenis sampah", e);
        }
    }

    @Override
    public Optional<JenisSampah> cariId(int id) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement(SELECT + "WHERE j.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(PemetaBaris.jenis(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw galat("membaca jenis sampah", e);
        }
    }

    @Override
    public List<JenisSampah> semua() throws KesalahanBasisDataException {
        List<JenisSampah> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(SELECT + "ORDER BY j.nama");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(PemetaBaris.jenis(rs));
            }
        } catch (SQLException e) {
            throw galat("membaca data jenis sampah", e);
        }
        return hasil;
    }
}
