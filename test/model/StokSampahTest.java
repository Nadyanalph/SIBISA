package model;

// [Atribusi AI] Dibantu Claude: kerangka kasus uji nilai batas; ditinjau dan dijalankan mahasiswa.
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StokSampahTest {
    private StokSampah stok(double kg) {
        return new StokSampah(new JenisSampah(1, "JNS-1", "PET", "Plastik", 3500, "kg", ""), kg);
    }

    @Test
    @DisplayName("Stok 9,99 kg di bawah batas 10 kg dianggap menipis")
    void tepatDiBawahBatas() {
        assertTrue(stok(9.99).menipis());
    }

    @Test
    @DisplayName("Stok tepat 10 kg belum dianggap menipis")
    void tepatDiBatas() {
        assertFalse(stok(10.0).menipis());
    }

    @Test
    @DisplayName("Stok 10,01 kg masih aman")
    void tepatDiAtasBatas() {
        assertFalse(stok(10.01).menipis());
    }
}
