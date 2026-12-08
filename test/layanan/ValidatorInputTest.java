package layanan;

// [Atribusi AI] Dibantu Claude: kerangka kasus uji validasi; ditinjau dan dijalankan mahasiswa.
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import eksepsi.DataTidakValidException;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidatorInputTest {
    @Test
    @DisplayName("Berat nol ditolak, berat 0,01 diterima")
    void batasBerat() throws Exception {
        assertThrows(DataTidakValidException.class, () -> ValidatorInput.beratPositif("Berat", "0"));
        assertEquals(0.01, ValidatorInput.beratPositif("Berat", "0,01"), 0.0001);
    }

    @Test
    @DisplayName("Berat berupa huruf ditolak dengan pesan yang menyebut contoh")
    void beratHuruf() {
        DataTidakValidException e = assertThrows(DataTidakValidException.class,
                () -> ValidatorInput.beratPositif("Berat", "dua kilo"));
        assertTrue(e.getMessage().contains("contoh"));
    }

    @Test
    @DisplayName("Nomor telepon 7 angka ditolak, 8 angka diterima")
    void batasTelepon() throws Exception {
        assertThrows(DataTidakValidException.class, () -> ValidatorInput.telepon("1234567"));
        assertEquals("12345678", ValidatorInput.telepon("12345678"));
    }

    @Test
    @DisplayName("Kolom kosong atau hanya spasi ditolak")
    void kolomKosong() {
        assertThrows(DataTidakValidException.class, () -> ValidatorInput.wajibIsi("Nama", "   "));
    }

    @Test
    @DisplayName("Tanggal berformat salah ditolak, format benar diterima")
    void tanggal() throws Exception {
        assertThrows(DataTidakValidException.class, () -> ValidatorInput.tanggal("Tanggal", "01-12-2026"));
        assertEquals(LocalDate.of(2026, 12, 1), ValidatorInput.tanggal("Tanggal", "2026-12-01"));
    }
}
