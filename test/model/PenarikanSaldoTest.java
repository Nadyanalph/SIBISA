package model;

// [Atribusi AI] Dibantu Claude: kerangka kasus uji; ditinjau dan dijalankan mahasiswa.
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PenarikanSaldoTest {
    private PenarikanSaldo buat(StatusProses status) {
        Penyetor p = new Penyetor(1, "PYT-0001", "Budi", "Medan", "081234567890", LocalDate.now(), 100000);
        return new PenarikanSaldo(0, "TRK-0001", LocalDate.now(), p, 50000, status, "");
    }

    @Test
    @DisplayName("Penarikan yang belum disetujui tidak mengurangi saldo")
    void belumDisetujuiTidakBerpengaruh() {
        assertEquals(0L, buat(StatusProses.DIAJUKAN).pengaruhSaldo());
        assertEquals(0L, buat(StatusProses.DITOLAK).pengaruhSaldo());
    }

    @Test
    @DisplayName("Penarikan yang disetujui mengurangi saldo sebesar jumlahnya")
    void disetujuiMengurangiSaldo() {
        assertEquals(-50000L, buat(StatusProses.DISETUJUI).pengaruhSaldo());
    }

    @Test
    @DisplayName("Hanya penarikan berstatus menunggu yang belum final")
    void statusFinal() {
        assertFalse(buat(StatusProses.DIAJUKAN).sudahFinal());
        assertTrue(buat(StatusProses.DISETUJUI).sudahFinal());
        assertTrue(buat(StatusProses.DITOLAK).sudahFinal());
    }
}
