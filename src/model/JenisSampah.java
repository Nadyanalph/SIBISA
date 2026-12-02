package model;

public class JenisSampah {
    public static final String[] KATEGORI = {"Plastik", "Kertas", "Logam", "Kaca", "Organik", "Lainnya"};

    private int id;
    private final String kode;
    private String nama;
    private String kategori;
    protected long hargaPerKg; // Ubah dari private ke protected agar bisa diakses subclass
    private String satuan;
    private String deskripsi;

    // Constructor 7 parameter (bawaan Anda)
    public JenisSampah(int id, String kode, String nama, String kategori, long hargaPerKg,
                       String satuan, String deskripsi) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.hargaPerKg = hargaPerKg;
        this.satuan = satuan;
        this.deskripsi = deskripsi;
    }

    // --- TAMBAHAN: Constructor 3 parameter untuk SampahKertas & SampahLogam ---
    public JenisSampah(String kodeJenis, String nama, long hargaPerKg) {
        this.kode = kodeJenis;
        this.nama = nama;
        this.hargaPerKg = hargaPerKg;
        this.satuan = "kg";
        this.deskripsi = nama;
    }

    // --- TAMBAHAN: Method default untuk di-override oleh subclass ---
    public long hitungNilai(double beratKg) {
        return Math.round(hargaPerKg * beratKg);
    }

    public String deskripsi() {
        return kode + " - " + nama;
    }

    // Getter & Setter bawaan tetap aman di bawah sini
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public long getHargaPerKg() { return hargaPerKg; }
    public void setHargaPerKg(long hargaPerKg) { this.hargaPerKg = hargaPerKg; }
    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) { this.satuan = satuan; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    @Override
    public String toString() { return nama; }
}
