package model;

// [Atribusi AI] Dibantu Claude: kerangka kasus uji; ditinjau dan dijalankan mahasiswa.
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SetoranTest {
    private Setoran buat() {
        Penyetor p = new Penyetor(1, "PYT-0001", "Budi", "Medan", "081234567890", LocalDate.now(), 0);
        return new Setoran(0, "STR-0001", LocalDate.now(), p);
    }

    private JenisSampah jenis(String nama, long harga) {
        return new JenisSampah(1, "JNS-1", nama, "Plastik", harga, "kg", "");
    }

    @Test
    @DisplayName("Total nilai setoran adalah jumlah berat x harga seluruh baris")
    void totalNilaiDariDuaBaris() {
        Setoran s = buat();
        s.tambahDetail(jenis("PET", 3500), 10, 3500);   // 35.000
        s.tambahDetail(jenis("Kardus", 2000), 20, 2000); // 40.000
        assertEquals(75000L, s.totalNilai());
        assertEquals(30.0, s.totalBerat(), 0.0001);
    }

    @Test
    @DisplayName("Subtotal berat pecahan dibulatkan ke rupiah terdekat")
    void subtotalDibulatkan() {
        Setoran s = buat();
        DetailSetoran d = s.tambahDetail(jenis("PET", 3500), 0.15, 3500); // 525
        assertEquals(525L, d.subtotal());
        DetailSetoran e = s.tambahDetail(jenis("Kaca", 1000), 0.0005, 1000); // 0,5 dibulatkan 1
        assertEquals(1L, e.subtotal());
    }

    @Test
    @DisplayName("Setoran menambah saldo sebesar total nilainya")
    void setoranMenambahSaldo() {
        Setoran s = buat();
        s.tambahDetail(jenis("PET", 3500), 2, 3500);
        assertEquals(7000L, s.pengaruhSaldo());
    }
}
