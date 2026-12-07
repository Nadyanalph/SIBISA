package ekspor;

// [Atribusi AI] Dibantu Claude: ekspor CSV dengan pengutipan koma; ditinjau mahasiswa.
import eksepsi.KesalahanBerkasException;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import model.LaporanData;

/** Menulis laporan sebagai CSV UTF-8 yang dapat langsung dibuka di Excel. */
public class EksporCSV implements FormatEkspor {
    @Override public String nama() { return "CSV (Excel)"; }

    @Override public String ekstensi() { return "csv"; }

    @Override
    public void tulis(LaporanData data, Path berkas) throws KesalahanBerkasException {
        try (BufferedWriter tulis = Files.newBufferedWriter(berkas, StandardCharsets.UTF_8)) {
            tulis.write('\uFEFF'); // penanda UTF-8 agar huruf dan simbol terbaca benar di Excel
            tulis.write(gabung(data.kolom()));
            tulis.newLine();
            for (String[] baris : data.baris()) {
                tulis.write(gabung(baris));
                tulis.newLine();
            }
        } catch (IOException e) {
            throw new KesalahanBerkasException("Berkas tidak dapat ditulis. Periksa lokasi dan izin simpan.", e);
        }
    }

    private String gabung(String[] sel) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sel.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(kutip(sel[i]));
        }
        return sb.toString();
    }

    /** Sel yang mengandung koma, tanda kutip, atau baris baru diapit tanda kutip. */
    private String kutip(String nilai) {
        String s = nilai == null ? "" : nilai;
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
