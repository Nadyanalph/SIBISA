package layanan;

// [Atribusi AI] Dibantu Claude: kerangka kasus uji polimorfisme; ditinjau dan dijalankan mahasiswa.
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.JenisSampah;
import model.PenarikanSaldo;
import model.Penyetor;
import model.Setoran;
import model.StatusProses;
import model.Transaksi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RekapKeuanganTest {
    @Test
    @DisplayName("Rekap memproses setoran dan penarikan tanpa menanyakan jenisnya")
    void rekapCampuran() {
        Penyetor p = new Penyetor(1, "PYT-1", "Budi", "Medan", "081234567890", LocalDate.now(), 0);
        Setoran s = new Setoran(0, "STR-1", LocalDate.now(), p);
        s.tambahDetail(new JenisSampah(1, "J1", "PET", "Plastik", 3500, "kg", ""), 10, 3500);
        List<Transaksi> daftar = new ArrayList<>();
        daftar.add(s);
        daftar.add(new PenarikanSaldo(0, "TRK-1", LocalDate.now(), p, 20000, StatusProses.DISETUJUI, ""));
        daftar.add(new PenarikanSaldo(0, "TRK-2", LocalDate.now(), p, 99000, StatusProses.DIAJUKAN, ""));
        assertEquals(35000L, RekapKeuangan.totalPenambahan(daftar));
        assertEquals(20000L, RekapKeuangan.totalPengurangan(daftar));
    }
}
