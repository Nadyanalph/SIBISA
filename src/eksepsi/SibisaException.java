package eksepsi;

// [Atribusi AI] Dibantu Claude: kelas induk eksepsi; ditinjau mahasiswa.
/** Induk seluruh kesalahan SIBISA. Cukup satu blok catch untuk menangkap semuanya. */
public class SibisaException extends Exception {
    private static final long serialVersionUID = 1L;

    public SibisaException(String pesan) { super(pesan); }

    /** Konstruktor kedua membawa penyebab aslinya agar jejak kesalahan tidak terputus. */
    public SibisaException(String pesan, Throwable penyebab) { super(pesan, penyebab); }
}
