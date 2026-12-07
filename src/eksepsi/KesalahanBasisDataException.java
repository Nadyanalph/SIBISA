package eksepsi;

// [Atribusi AI] Dibantu Claude: pembungkus SQLException; ditinjau mahasiswa.
/** Pembungkus SQLException supaya lapisan atas tidak mengenal istilah JDBC. */
public class KesalahanBasisDataException extends SibisaException {
    private static final long serialVersionUID = 1L;

    public KesalahanBasisDataException(String pesan, Throwable penyebab) { super(pesan, penyebab); }
}
