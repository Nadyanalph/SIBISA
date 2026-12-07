package basisdata;

// [Atribusi AI] Dibantu Claude: implementasi DAO pengiriman; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.Pengiriman;
import model.StatusProses;

public class PengirimanDAOMySQL extends DAODasar implements PengirimanDAO {
    private static final String SELECT = "SELECT k.id k_id, k.nomor k_nomor, k.tanggal k_tanggal, k.berat_kg k_berat, "
            + "k.status k_status, " + PemetaBaris.KOLOM_PESANAN + ", " + PemetaBaris.KOLOM_MITRA + ", "
            + PemetaBaris.KOLOM_JENIS
            + " FROM pengiriman k JOIN pesanan_mitra pm ON pm.id = k.pesanan_id "
            + "JOIN mitra m ON m.id = pm.mitra_id JOIN jenis_sampah j ON j.id = pm.jenis_id ";

    @Override
    public void simpan(Pengiriman k) throws KesalahanBasisDataException {
        String sql = "INSERT INTO pengiriman (nomor, pesanan_id, berat_kg, tanggal, status) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, k.getNomor());
            ps.setInt(2, k.getPesanan().getId());
            ps.setDouble(3, k.getBeratKg());
            ps.setDate(4, Date.valueOf(k.getTanggal()));
            ps.setString(5, k.getStatus().name());
            ps.executeUpdate();
            k.setId(idBaru(ps));
        } catch (SQLException e) {
            throw galat("menyimpan pengiriman", e);
        }
    }

    @Override
    public void perbarui(Pengiriman k) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement("UPDATE pengiriman SET status = ? WHERE id = ?")) {
            ps.setString(1, k.getStatus().name());
            ps.setInt(2, k.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("memperbarui pengiriman", e);
        }
    }

    @Override
    public void hapus(int id) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement("DELETE FROM pengiriman WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("menghapus pengiriman", e);
        }
    }

    @Override
    public Optional<Pengiriman> cariId(int id) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement(SELECT + "WHERE k.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(bentuk(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw galat("membaca pengiriman", e);
        }
    }

    @Override
    public List<Pengiriman> semua() throws KesalahanBasisDataException {
        List<Pengiriman> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(SELECT + "ORDER BY k.tanggal DESC, k.id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(bentuk(rs));
            }
        } catch (SQLException e) {
            throw galat("membaca data pengiriman", e);
        }
        return hasil;
    }

    private Pengiriman bentuk(ResultSet rs) throws SQLException {
        return new Pengiriman(rs.getInt("k_id"), rs.getString("k_nomor"), rs.getDate("k_tanggal").toLocalDate(),
                PemetaBaris.pesanan(rs), rs.getDouble("k_berat"), StatusProses.valueOf(rs.getString("k_status")));
    }
}
