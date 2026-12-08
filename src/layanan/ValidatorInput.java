package layanan;

// [Atribusi AI] Dibantu Claude: kumpulan aturan validasi masukan; ditinjau mahasiswa.
import eksepsi.DataTidakValidException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Validasi masukan. Pesan menyebut batas yang benar, bukan sekadar menyatakan masukan salah,
 * dan memakai bahasa awam tanpa istilah Java.
 */
public final class ValidatorInput {
    private ValidatorInput() { }

    /** Memastikan kolom tidak kosong, lalu mengembalikan nilai yang sudah dirapikan. */
    public static String wajibIsi(String kolom, String nilai) throws DataTidakValidException {
        if (nilai == null || nilai.isBlank()) {
            throw new DataTidakValidException(kolom, kolom + " tidak boleh kosong.");
        }
        return nilai.trim();
    }

    public static String wajibIsi(String kolom, String nilai, int panjangMaks) throws DataTidakValidException {
        String bersih = wajibIsi(kolom, nilai);
        if (bersih.length() > panjangMaks) {
            throw new DataTidakValidException(kolom, kolom + " terlalu panjang, maksimal " + panjangMaks + " karakter.");
        }
        return bersih;
    }

    /** Teks opsional: boleh kosong, tetapi panjangnya dibatasi. */
    public static String opsional(String kolom, String nilai, int panjangMaks) throws DataTidakValidException {
        String bersih = nilai == null ? "" : nilai.trim();
        if (bersih.length() > panjangMaks) {
            throw new DataTidakValidException(kolom, kolom + " terlalu panjang, maksimal " + panjangMaks + " karakter.");
        }
        return bersih;
    }

    /** Nomor telepon: 8 sampai 15 angka, boleh diawali tanda plus. */
    public static String telepon(String nilai) throws DataTidakValidException {
        String bersih = wajibIsi("Nomor telepon", nilai);
        if (!bersih.matches("\\+?\\d{8,15}")) {
            throw new DataTidakValidException("Nomor telepon",
                    "Nomor telepon harus 8 sampai 15 angka, contoh 081234567890.");
        }
        return bersih;
    }

    /** Bilangan desimal lebih besar dari nol, misalnya berat. Koma desimal diterima. */
    public static double beratPositif(String kolom, String teks) throws DataTidakValidException {
        String bersih = wajibIsi(kolom, teks).replace(',', '.');
        double nilai;
        try {
            nilai = Double.parseDouble(bersih);
        } catch (NumberFormatException e) {
            throw new DataTidakValidException(kolom, kolom + " harus berupa angka, contoh 2,5.");
        }
        if (nilai <= 0 || nilai > 100000) {
            throw new DataTidakValidException(kolom, kolom + " harus lebih dari 0 dan paling banyak 100.000 kg.");
        }
        return Math.round(nilai * 100) / 100.0;
    }

    /** Bilangan bulat rupiah lebih besar dari nol. */
    public static long rupiahPositif(String kolom, String teks) throws DataTidakValidException {
        String bersih = wajibIsi(kolom, teks).replace(".", "");
        long nilai;
        try {
            nilai = Long.parseLong(bersih);
        } catch (NumberFormatException e) {
            throw new DataTidakValidException(kolom, kolom + " harus berupa angka bulat, contoh 3500.");
        }
        if (nilai <= 0 || nilai > 1_000_000_000L) {
            throw new DataTidakValidException(kolom, kolom + " harus lebih dari 0 dan paling banyak 1.000.000.000.");
        }
        return nilai;
    }

    /** Tanggal berformat tahun-bulan-tanggal. */
    public static LocalDate tanggal(String kolom, String teks) throws DataTidakValidException {
        String bersih = wajibIsi(kolom, teks);
        try {
            return LocalDate.parse(bersih);
        } catch (DateTimeParseException e) {
            throw new DataTidakValidException(kolom, kolom + " harus berformat tahun-bulan-tanggal, contoh 2026-12-01.");
        }
    }

    /** Memastikan pilihan pada combo box sudah dipilih. */
    public static <T> T wajibPilih(String kolom, T pilihan) throws DataTidakValidException {
        if (pilihan == null) {
            throw new DataTidakValidException(kolom, "Pilih " + kolom.toLowerCase() + " terlebih dahulu.");
        }
        return pilihan;
    }
}
