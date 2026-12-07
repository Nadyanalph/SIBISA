package eksepsi;

// [Atribusi AI] Dibantu Claude: pembungkus IOException; ditinjau mahasiswa.
/** Pembungkus kesalahan baca/tulis berkas (ekspor laporan). */
public class KesalahanBerkasException extends SibisaException {
    private static final long serialVersionUID = 1L;

    public KesalahanBerkasException(String pesan, Throwable penyebab) { super(pesan, penyebab); }
}
