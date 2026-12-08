package ekspor;

// [Atribusi AI] Dibantu Claude: kerangka kasus uji ekspor; ditinjau dan dijalankan mahasiswa.
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import model.LaporanData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EksporCSVTest {
    @Test
    @DisplayName("Sel yang mengandung koma dan tanda kutip diapit tanda kutip")
    void selBerkoma() throws Exception {
        LaporanData data = new LaporanData("Uji", "-", new String[]{"Nama", "Nilai"},
                List.<String[]>of(new String[]{"Kardus, bekas \"A\"", "Rp 1.000"}), List.of());
        Path berkas = Files.createTempFile("sibisa", ".csv");
        new EksporCSV().tulis(data, berkas);
        String isi = Files.readString(berkas, StandardCharsets.UTF_8);
        Files.deleteIfExists(berkas);
        assertTrue(isi.contains("\"Kardus, bekas \"\"A\"\"\",Rp 1.000"));
    }
}
