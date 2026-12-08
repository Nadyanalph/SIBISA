package util;

// [Atribusi AI] Dibantu Claude: kerangka kasus uji; ditinjau dan dijalankan mahasiswa.
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PembuatKodeTest {
    @Test
    @DisplayName("Daftar kosong menghasilkan kode pertama")
    void kodePertama() {
        assertEquals("PYT-0001", PembuatKode.berikut("PYT-", List.of()));
    }

    @Test
    @DisplayName("Kode berikutnya mengikuti angka terbesar, bukan jumlah data")
    void mengikutiAngkaTerbesar() {
        assertEquals("PYT-0008", PembuatKode.berikut("PYT-", List.of("PYT-0001", "PYT-0007", "XXX-9999", "PYT-abc")));
    }
}
