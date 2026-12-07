package basisdata;

// [Atribusi AI] Dibantu Claude: kelas dasar DAO; ditinjau mahasiswa.
import eksepsi.KesalahanBasisDataException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Fungsi bersama seluruh DAO MySQL. */
abstract class DAODasar {
    protected Connection koneksi() throws SQLException {
        return KoneksiDB.getInstance().getKoneksi();
    }

    protected KesalahanBasisDataException galat(String aksi, SQLException e) {
        return new KesalahanBasisDataException(PenerjemahGalat.pesan(aksi, e), e);
    }

    /** Mengambil id otomatis yang baru dibuat MySQL setelah INSERT. */
    protected int idBaru(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.getGeneratedKeys()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
