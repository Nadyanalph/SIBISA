package basisdata;

// [Atribusi AI] Dibantu Claude: Factory Method untuk DAO; ditinjau mahasiswa.

/**
 * DESIGN PATTERN: Factory Method.
 * Alasan: controller hanya perlu mengenal antarmuka DAO, bukan kelas MySQL yang sebenarnya.
 * Seluruh keputusan "memakai penyimpanan apa" terkumpul di satu tempat ini, sehingga
 * penggantinya cukup mengubah isi method pabrik.
 * Dua kemungkinan nyata: (1) pengujian memakai DAO berbasis memori tanpa MySQL,
 * (2) bank sampah pindah ke basis data lain (misalnya PostgreSQL) tanpa mengubah controller.
 */
public final class DAOFactory {
    private DAOFactory() { }

    public static PenyetorDAO penyetor() { return new PenyetorDAOMySQL(); }

    public static JenisSampahDAO jenisSampah() { return new JenisSampahDAOMySQL(); }

    public static MitraDAO mitra() { return new MitraDAOMySQL(); }

    public static StokDAO stok() { return new StokDAOMySQL(); }

    public static SetoranDAO setoran() { return new SetoranDAOMySQL(); }

    public static PenarikanDAO penarikan() { return new PenarikanDAOMySQL(); }

    public static PesananDAO pesanan() { return new PesananDAOMySQL(); }

    public static PengirimanDAO pengiriman() { return new PengirimanDAOMySQL(); }

    public static ProfilDAO profil() { return new ProfilDAOMySQL(); }
}
