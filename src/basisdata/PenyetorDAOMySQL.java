package basisdata;

// [Atribusi AI] Dibantu Claude: implementasi DAO penyetor memakai PreparedStatement; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.Penyetor;

public class PenyetorDAOMySQL extends DAODasar implements PenyetorDAO {
    private static final String SELECT = "SELECT " + PemetaBaris.KOLOM_PENYETOR + " FROM penyetor p ";

    @Override
    public void simpan(Penyetor p) throws KesalahanBasisDataException {
        String sql = "INSERT INTO penyetor (kode, nama, alamat, telepon, tanggal_daftar, saldo) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getAlamat());
            ps.setString(4, p.getTelepon());
            ps.setDate(5, Date.valueOf(p.getTanggalDaftar()));
            ps.setLong(6, p.getSaldo());
            ps.executeUpdate();
            p.setId(idBaru(ps));
        } catch (SQLException e) {
            throw galat("menyimpan penyetor", e);
        }
    }

    @Override
    public void perbarui(Penyetor p) throws KesalahanBasisDataException {
        String sql = "UPDATE penyetor SET nama = ?, alamat = ?, telepon = ? WHERE id = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getAlamat());
            ps.setString(3, p.getTelepon());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("memperbarui penyetor", e);
        }
    }

    @Override
    public void hapus(int id) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement("DELETE FROM penyetor WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("menghapus penyetor", e);
        }
    }

    @Override
    public Optional<Penyetor> cariId(int id) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement(SELECT + "WHERE p.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(PemetaBaris.penyetor(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw galat("membaca penyetor", e);
        }
    }

    @Override
    public List<Penyetor> semua() throws KesalahanBasisDataException {
        List<Penyetor> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(SELECT + "ORDER BY p.nama");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(PemetaBaris.penyetor(rs));
            }
        } catch (SQLException e) {
            throw galat("membaca data penyetor", e);
        }
        return hasil;
    }

    @Override
    public void ubahSaldo(int id, long selisih) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement("UPDATE penyetor SET saldo = saldo + ? WHERE id = ?")) {
            ps.setLong(1, selisih);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("mengubah saldo penyetor", e);
        }
    }
}
