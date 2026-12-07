package basisdata;

// [Atribusi AI] Dibantu Claude: implementasi DAO penarikan; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.PenarikanSaldo;
import model.StatusProses;

public class PenarikanDAOMySQL extends DAODasar implements PenarikanDAO {
    private static final String SELECT = "SELECT t.id t_id, t.nomor t_nomor, t.tanggal t_tanggal, t.jumlah t_jumlah, "
            + "t.status t_status, t.keterangan t_ket, " + PemetaBaris.KOLOM_PENYETOR
            + " FROM penarikan t JOIN penyetor p ON p.id = t.penyetor_id ";

    @Override
    public void simpan(PenarikanSaldo t) throws KesalahanBasisDataException {
        String sql = "INSERT INTO penarikan (nomor, penyetor_id, jumlah, tanggal, status, keterangan) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getNomor());
            ps.setInt(2, t.getPenyetor().getId());
            ps.setLong(3, t.getJumlah());
            ps.setDate(4, Date.valueOf(t.getTanggal()));
            ps.setString(5, t.getStatus().name());
            ps.setString(6, t.getCatatan());
            ps.executeUpdate();
            t.setId(idBaru(ps));
        } catch (SQLException e) {
            throw galat("menyimpan penarikan", e);
        }
    }

    @Override
    public void perbarui(PenarikanSaldo t) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement("UPDATE penarikan SET status = ? WHERE id = ?")) {
            ps.setString(1, t.getStatus().name());
            ps.setInt(2, t.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("memperbarui penarikan", e);
        }
    }

    @Override
    public void hapus(int id) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement("DELETE FROM penarikan WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("menghapus penarikan", e);
        }
    }

    @Override
    public Optional<PenarikanSaldo> cariId(int id) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement(SELECT + "WHERE t.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(bentuk(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw galat("membaca penarikan", e);
        }
    }

    @Override
    public List<PenarikanSaldo> semua() throws KesalahanBasisDataException {
        List<PenarikanSaldo> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(SELECT + "ORDER BY t.tanggal DESC, t.id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(bentuk(rs));
            }
        } catch (SQLException e) {
            throw galat("membaca data penarikan", e);
        }
        return hasil;
    }

    private PenarikanSaldo bentuk(ResultSet rs) throws SQLException {
        return new PenarikanSaldo(rs.getInt("t_id"), rs.getString("t_nomor"), rs.getDate("t_tanggal").toLocalDate(),
                PemetaBaris.penyetor(rs), rs.getLong("t_jumlah"), StatusProses.valueOf(rs.getString("t_status")),
                rs.getString("t_ket"));
    }
}
