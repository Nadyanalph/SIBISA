package model;

// [Atribusi AI] Dibantu Claude: kelas entitas penyetor; ditinjau mahasiswa.
import java.time.LocalDate;

/** Warga yang menyetorkan sampah dan memiliki saldo. */
public class Penyetor {
    private int id;
    private final String kode;
    private String nama;
    private String alamat;
    private String telepon;
    private final LocalDate tanggalDaftar;
    private long saldo;

    public Penyetor(int id, String kode, String nama, String alamat, String telepon,
                    LocalDate tanggalDaftar, long saldo) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.alamat = alamat;
        this.telepon = telepon;
        this.tanggalDaftar = tanggalDaftar;
        this.saldo = saldo;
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
    public LocalDate getTanggalDaftar() { return tanggalDaftar; }
    public long getSaldo() { return saldo; }
    public void setSaldo(long saldo) { this.saldo = saldo; }

    @Override
    public String toString() { return kode + " - " + nama; }
}
