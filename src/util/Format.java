package util;

// [Atribusi AI] Dibantu Claude: kerangka kelas pemformat angka; ditinjau dan dipahami mahasiswa.
import java.text.NumberFormat;
import java.util.Locale;

/** Pemformat tampilan angka agar seragam di seluruh aplikasi (format Indonesia). */
public final class Format {
    private static final Locale ID = Locale.forLanguageTag("id-ID");

    private Format() { }

    /** Contoh: 1500000 menjadi "Rp 1.500.000". */
    public static String rupiah(long nilai) {
        return "Rp " + NumberFormat.getInstance(ID).format(nilai);
    }

    /** Contoh: 12.5 menjadi "12,50 kg". */
    public static String kg(double nilai) {
        return angka(nilai) + " kg";
    }

    /** Angka dengan dua desimal, pemisah ribuan titik. */
    public static String angka(double nilai) {
        return String.format(ID, "%,.2f", nilai);
    }
}
