package layanan;

// [Atribusi AI] Dibantu Claude: kerangka kasus uji nilai batas dan keadaan gagal; ditinjau mahasiswa.
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import eksepsi.SaldoTidakCukupException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PemeriksaSaldoTest {
    @Test
    @DisplayName("Penarikan tepat sebesar saldo diperbolehkan")
    void tepatSebesarSaldo() {
        assertDoesNotThrow(() -> PemeriksaSaldo.pastikanCukup("Budi", 50000, 50000));
    }

    @Test
    @DisplayName("Penarikan lebih satu rupiah dari saldo ditolak")
    void lebihSatuRupiah() {
        assertThrows(SaldoTidakCukupException.class, () -> PemeriksaSaldo.pastikanCukup("Budi", 50000, 50001));
    }
}
