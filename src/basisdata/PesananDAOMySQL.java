package basisdata;

// [Atribusi AI] Dibantu Claude: implementasi DAO pesanan mitra; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.PesananMitra;

public class PesananDAOMySQL extends DAODasar implements PesananDAO {
    private static final String SELECT = "SELECT " + PemetaBaris.KOLOM_PESANAN + ", " + PemetaBaris.KOLOM_MITRA
            + ", " + PemetaBaris.KOLOM_JENIS + PemetaBaris.DARI_PESANAN;

    @Override
    public void simpan(PesananMitra p) throws KesalahanBasisDataException {
        String sql = "INSERT INTO pesanan_mitra (nomor, mitra_id, jenis_id, jumlah_kg, tanggal, status, catatan) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNomor());
            ps.setInt(2, p.getMitra().getId());
            ps.setInt(3, p.getJenisSampah().getId());
            ps.setDouble(4, p.getJumlahKg());
            ps.setDate(5, Date.valueOf(p.getTanggal()));
            ps.setString(6, p.getStatus().name());
            ps.setString(7, p.getCatatan());
            ps.executeUpdate();
            p.setId(idBaru(ps));
        } catch (SQLException e) {
            throw galat("menyimpan pesanan", e);
        }
    }

    @Override
    public void perbarui(PesananMitra p) throws KesalahanBasisDataException {
        String sql = "UPDATE pesanan_mitra SET mitra_id = ?, jenis_id = ?, jumlah_kg = ?, tanggal = ?, status = ?, catatan = ? WHERE id = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setInt(1, p.getMitra().getId());
            ps.setInt(2, p.getJenisSampah().getId());
            ps.setDouble(3, p.getJumlahKg());
            ps.setDate(4, Date.valueOf(p.getTanggal()));
            ps.setString(5, p.getStatus().name());
            ps.setString(6, p.getCatatan());
            ps.setInt(7, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("memperbarui pesanan", e);
        }
    }

    @Override
    public void hapus(int id) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement("DELETE FROM pesanan_mitra WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("menghapus pesanan", e);
        }
    }

    @Override
    public Optional<PesananMitra> cariId(int id) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement(SELECT + "WHERE pm.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(PemetaBaris.pesanan(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw galat("membaca pesanan", e);
        }
    }

    @Override
    public List<PesananMitra> semua() throws KesalahanBasisDataException {
        List<PesananMitra> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(SELECT + "ORDER BY pm.tanggal DESC, pm.id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(PemetaBaris.pesanan(rs));
            }
        } catch (SQLException e) {
            throw galat("membaca data pesanan", e);
        }
        return hasil;
    }
}
