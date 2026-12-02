package model;

// [Atribusi AI] Dibantu Claude: kelas entitas mitra; ditinjau mahasiswa.
/** Mitra pengolah yang menerima sampah untuk didaur ulang menjadi produk baru. */
public class Mitra {
    private int id;
    private final String kode;
    private String nama;
    private String alamat;
    private String telepon;
    private String produkOlahan;

    public Mitra(int id, String kode, String nama, String alamat, String telepon, String produkOlahan) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.alamat = alamat;
        this.telepon = telepon;
        this.produkOlahan = produkOlahan;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }
    public String getTelepon() { return telepon; }
    public void setTelepon(String telepon) { this.telepon = telepon; }
    public String getProdukOlahan() { return produkOlahan; }
    public void setProdukOlahan(String produkOlahan) { this.produkOlahan = produkOlahan; }

    @Override
    public String toString() { return nama; }
}
