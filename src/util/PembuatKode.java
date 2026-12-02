package util;

// [Atribusi AI] Dibantu Claude: logika pembuat kode urut; ditinjau dan dipahami mahasiswa.
import java.util.List;

/** Membuat kode/nomor berikutnya, misalnya PYT-0007 setelah PYT-0006. */
public final class PembuatKode {
    private PembuatKode() { }

    /**
     * Mencari angka terbesar pada kode yang berawalan sama, lalu menambah satu.
     * Kode yang tidak berpola awalan + angka diabaikan.
     */
    public static String berikut(String awalan, List<String> kodeAda) {
        int maks = 0;
        for (String kode : kodeAda) {
            if (kode != null && kode.startsWith(awalan)) {
                String sisa = kode.substring(awalan.length());
                if (sisa.matches("\\d{1,9}")) {
                    maks = Math.max(maks, Integer.parseInt(sisa));
                }
            }
        }
        return String.format("%s%04d", awalan, maks + 1);
    }
}
