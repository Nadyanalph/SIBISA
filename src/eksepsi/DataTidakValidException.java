package eksepsi;

// [Atribusi AI] Dibantu Claude: eksepsi validasi; ditinjau mahasiswa.
/** Masukan pengguna tidak memenuhi aturan. Menyimpan nama kolom yang bermasalah. */
public class DataTidakValidException extends SibisaException {
    private static final long serialVersionUID = 1L;
    private final String namaKolom;

    public DataTidakValidException(String namaKolom, String pesan) {
        super(pesan);
        this.namaKolom = namaKolom;
    }

    public String getNamaKolom() { return namaKolom; }
}
