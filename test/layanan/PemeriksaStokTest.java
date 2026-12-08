package layanan;

// [Atribusi AI] Dibantu Claude: kerangka kasus uji nilai batas dan keadaan gagal; ditinjau mahasiswa.
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import eksepsi.StokTidakCukupException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PemeriksaStokTest {
    @Test
    @DisplayName("Permintaan tepat sama dengan stok masih cukup")
    void tepatSamaDenganStok() {
        assertDoesNotThrow(() -> PemeriksaStok.pastikanCukup("PET", 10.0, 10.0));
    }

    @Test
    @DisplayName("Permintaan 10,01 kg dari stok 10 kg ditolak")
    void lebihSedikitDariStok() {
        assertThrows(StokTidakCukupException.class, () -> PemeriksaStok.pastikanCukup("PET", 10.0, 10.01));
    }

    @Test
    @DisplayName("Pesan stok kurang menyebut jenis, stok tersedia, dan kebutuhan")
    void pesanDapatDipahami() {
        StokTidakCukupException e = assertThrows(StokTidakCukupException.class,
                () -> PemeriksaStok.pastikanCukup("Kardus", 8.0, 25.0));
        assertTrue(e.getMessage().contains("Kardus"));
        assertTrue(e.getMessage().contains("8,00 kg"));
        assertTrue(e.getMessage().contains("25,00 kg"));
    }
}
