
package layanan;

import java.time.LocalDate;
import java.util.List;
import model.JenisSampah;
import model.Mitra;
import model.Pengiriman;
import model.PesananMitra;
import model.StatusProses;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PemeriksaPengirimanTest {

    private PesananMitra buatPesanan() {
        Mitra mitra = new Mitra(
                1, "MTR-001", "Mitra Plastik",
                "Medan", "08123456789", "Produk Plastik"
        );

        JenisSampah jenis = new JenisSampah(
                1, "JNS-001", "Plastik",
                "Plastik", 5000, "kg", "Sampah plastik"
        );

        return new PesananMitra(
                1, "PSN-001", LocalDate.now(),
                mitra, jenis, 5,
                StatusProses.DIKIRIM, ""
        );
    }

    @Test
    public void pesananBelumSelesaiJikaBaruSebagianDiterima() {
        PesananMitra pesanan = buatPesanan();

        Pengiriman pertama = new Pengiriman(
                1, "KRM-001", LocalDate.now(),
                pesanan, 3, StatusProses.DITERIMA
        );

        assertFalse(PemeriksaPengiriman.pesananSelesai(
                pesanan, List.of(pertama)
        ));
    }

    @Test
    public void pesananSelesaiJikaSemuaBeratSudahDiterima() {
        PesananMitra pesanan = buatPesanan();

        Pengiriman pertama = new Pengiriman(
                1, "KRM-001", LocalDate.now(),
                pesanan, 3, StatusProses.DITERIMA
        );

        Pengiriman kedua = new Pengiriman(
                2, "KRM-002", LocalDate.now(),
                pesanan, 2, StatusProses.DITERIMA
        );

        assertTrue(PemeriksaPengiriman.pesananSelesai(
                pesanan, List.of(pertama, kedua)
        ));
    }

    @Test
    public void pesananBelumSelesaiJikaMasihAdaPengirimanBelumDiterima() {
        PesananMitra pesanan = buatPesanan();

        Pengiriman pertama = new Pengiriman(
                1, "KRM-001", LocalDate.now(),
                pesanan, 3, StatusProses.DITERIMA
        );

        Pengiriman kedua = new Pengiriman(
                2, "KRM-002", LocalDate.now(),
                pesanan, 2, StatusProses.DIKIRIM
        );

        assertFalse(PemeriksaPengiriman.pesananSelesai(
                pesanan, List.of(pertama, kedua)
        ));
    }
}
