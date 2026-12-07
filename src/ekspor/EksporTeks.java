package ekspor;

// [Atribusi AI] Dibantu Claude: ekspor teks berkolom sejajar; ditinjau mahasiswa.
import eksepsi.KesalahanBerkasException;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import model.LaporanData;

/** Menulis laporan sebagai teks dengan kolom rata kiri yang sejajar. */
public class EksporTeks implements FormatEkspor {
    private static final int LEBAR_MAKS = 40;

    @Override public String nama() { return "Teks (.txt)"; }

    @Override public String ekstensi() { return "txt"; }

    @Override
    public void tulis(LaporanData data, Path berkas) throws KesalahanBerkasException {
        int[] lebar = hitungLebar(data);
        try (BufferedWriter tulis = Files.newBufferedWriter(berkas, StandardCharsets.UTF_8)) {
            tulis.write(data.judul().toUpperCase());
            tulis.newLine();
            tulis.write(data.periode());
            tulis.newLine();
            tulis.newLine();
            tulis.write(baris(data.kolom(), lebar));
            tulis.newLine();
            tulis.write("-".repeat(baris(data.kolom(), lebar).length()));
            tulis.newLine();
            for (String[] b : data.baris()) {
                tulis.write(baris(b, lebar));
                tulis.newLine();
            }
            tulis.newLine();
            for (String r : data.ringkasan()) {
                tulis.write(r);
                tulis.newLine();
            }
        } catch (IOException e) {
            throw new KesalahanBerkasException("Berkas tidak dapat ditulis. Periksa lokasi dan izin simpan.", e);
        }
    }

    private int[] hitungLebar(LaporanData data) {
        int[] lebar = new int[data.kolom().length];
        for (int i = 0; i < lebar.length; i++) {
            lebar[i] = data.kolom()[i].length();
            for (String[] b : data.baris()) {
                lebar[i] = Math.max(lebar[i], b[i].length());
            }
            lebar[i] = Math.min(lebar[i], LEBAR_MAKS);
        }
        return lebar;
    }

    private String baris(String[] sel, int[] lebar) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sel.length; i++) {
            String s = sel[i].length() > lebar[i] ? sel[i].substring(0, lebar[i] - 1) + "~" : sel[i];
            sb.append(String.format("%-" + lebar[i] + "s  ", s));
        }
        return sb.toString().stripTrailing();
    }
}
