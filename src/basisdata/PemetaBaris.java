package basisdata;

// [Atribusi AI] Dibantu Claude: pemeta baris ResultSet ke objek; ditinjau mahasiswa.
import java.sql.ResultSet;
import java.sql.SQLException;
import model.JenisSampah;
import model.Mitra;
import model.PesananMitra;
import model.Penyetor;
import model.StatusProses;

/** Potongan SQL dan pemeta yang dipakai bersama beberapa DAO (kolom diberi alias berawalan). */
final class PemetaBaris {
    static final String KOLOM_PENYETOR = "p.id p_id, p.kode p_kode, p.nama p_nama, p.alamat p_alamat, "
            + "p.telepon p_telepon, p.tanggal_daftar p_tgl, p.saldo p_saldo";
    static final String KOLOM_JENIS = "j.id j_id, j.kode j_kode, j.nama j_nama, j.kategori j_kategori, "
            + "j.harga_per_kg j_harga, j.satuan j_satuan, j.deskripsi j_deskripsi";
    static final String KOLOM_MITRA = "m.id m_id, m.kode m_kode, m.nama m_nama, m.alamat m_alamat, "
            + "m.telepon m_telepon, m.produk_olahan m_produk";
    static final String KOLOM_PESANAN = "pm.id pm_id, pm.nomor pm_nomor, pm.tanggal pm_tanggal, "
            + "pm.jumlah_kg pm_jumlah, pm.status pm_status, pm.catatan pm_catatan";
    static final String DARI_PESANAN = " FROM pesanan_mitra pm JOIN mitra m ON m.id = pm.mitra_id "
            + "JOIN jenis_sampah j ON j.id = pm.jenis_id ";

    private PemetaBaris() { }

    static Penyetor penyetor(ResultSet rs) throws SQLException {
        return new Penyetor(rs.getInt("p_id"), rs.getString("p_kode"), rs.getString("p_nama"),
                rs.getString("p_alamat"), rs.getString("p_telepon"),
                rs.getDate("p_tgl").toLocalDate(), rs.getLong("p_saldo"));
    }

    static JenisSampah jenis(ResultSet rs) throws SQLException {
        return new JenisSampah(rs.getInt("j_id"), rs.getString("j_kode"), rs.getString("j_nama"),
                rs.getString("j_kategori"), rs.getLong("j_harga"), rs.getString("j_satuan"),
                rs.getString("j_deskripsi"));
    }

    static Mitra mitra(ResultSet rs) throws SQLException {
        return new Mitra(rs.getInt("m_id"), rs.getString("m_kode"), rs.getString("m_nama"),
                rs.getString("m_alamat"), rs.getString("m_telepon"), rs.getString("m_produk"));
    }

    static PesananMitra pesanan(ResultSet rs) throws SQLException {
        return new PesananMitra(rs.getInt("pm_id"), rs.getString("pm_nomor"),
                rs.getDate("pm_tanggal").toLocalDate(), mitra(rs), jenis(rs),
                rs.getDouble("pm_jumlah"), StatusProses.valueOf(rs.getString("pm_status")),
                rs.getString("pm_catatan"));
    }
}
