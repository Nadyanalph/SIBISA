package basisdata;

// [Atribusi AI] Dibantu Claude: implementasi DAO setoran beserta detailnya; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.DetailSetoran;
import model.Setoran;

public class SetoranDAOMySQL extends DAODasar implements SetoranDAO {

    @Override
    public void simpan(Setoran s) throws KesalahanBasisDataException {
        String sqlInduk = "INSERT INTO setoran (nomor, penyetor_id, tanggal, total_berat, total_nilai) VALUES (?,?,?,?,?)";
        String sqlDetail = "INSERT INTO detail_setoran (setoran_id, jenis_id, berat_kg, harga_per_kg, subtotal) VALUES (?,?,?,?,?)";
        try {
            try (PreparedStatement ps = koneksi().prepareStatement(sqlInduk, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, s.getNomor());
                ps.setInt(2, s.getPenyetor().getId());
                ps.setDate(3, Date.valueOf(s.getTanggal()));
                ps.setDouble(4, s.totalBerat());
                ps.setLong(5, s.totalNilai());
                ps.executeUpdate();
                s.setId(idBaru(ps));
            }
            try (PreparedStatement ps = koneksi().prepareStatement(sqlDetail)) {
                for (DetailSetoran d : s.getDetail()) {
                    ps.setInt(1, s.getId());
                    ps.setInt(2, d.getJenis().getId());
                    ps.setDouble(3, d.getBeratKg());
                    ps.setLong(4, d.getHargaPerKg());
                    ps.setLong(5, d.subtotal());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        } catch (SQLException e) {
            throw galat("menyimpan setoran", e);
        }
    }

    @Override
    public void hapus(int id) throws KesalahanBasisDataException {
        // detail ikut terhapus karena ON DELETE CASCADE
        try (PreparedStatement ps = koneksi().prepareStatement("DELETE FROM setoran WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("menghapus setoran", e);
        }
    }

    @Override
    public List<Setoran> semua() throws KesalahanBasisDataException {
        String sql = "SELECT s.id s_id, s.nomor s_nomor, s.tanggal s_tanggal, " + PemetaBaris.KOLOM_PENYETOR
                + " FROM setoran s JOIN penyetor p ON p.id = s.penyetor_id ORDER BY s.tanggal DESC, s.id DESC";
        List<Setoran> hasil = new ArrayList<>();
        try {
            try (PreparedStatement ps = koneksi().prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Setoran(rs.getInt("s_id"), rs.getString("s_nomor"),
                            rs.getDate("s_tanggal").toLocalDate(), PemetaBaris.penyetor(rs)));
                }
            }
            for (Setoran s : hasil) {
                muatDetail(s);
            }
        } catch (SQLException e) {
            throw galat("membaca data setoran", e);
        }
        return hasil;
    }

    private void muatDetail(Setoran s) throws SQLException {
        String sql = "SELECT d.berat_kg d_berat, d.harga_per_kg d_harga, " + PemetaBaris.KOLOM_JENIS
                + " FROM detail_setoran d JOIN jenis_sampah j ON j.id = d.jenis_id WHERE d.setoran_id = ? ORDER BY d.id";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setInt(1, s.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    s.tambahDetail(PemetaBaris.jenis(rs), rs.getDouble("d_berat"), rs.getLong("d_harga"));
                }
            }
        }
    }
}
