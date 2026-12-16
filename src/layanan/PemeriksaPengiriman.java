package layanan;

import java.util.List;
import model.Pengiriman;
import model.PesananMitra;
import model.StatusProses;

public class PemeriksaPengiriman {

    public static boolean pesananSelesai(
            PesananMitra pesanan, List<Pengiriman> daftar) {

        double totalBerat = 0;
        boolean semuaDiterima = true;
        boolean adaPengiriman = false;

        for (Pengiriman k : daftar) {
            if (k.getPesanan().getId() == pesanan.getId()) {
                adaPengiriman = true;
                totalBerat += k.getBeratKg();

                if (k.getStatus() != StatusProses.DITERIMA) {
                    semuaDiterima = false;
                }
            }
        }

        return adaPengiriman
                && totalBerat >= pesanan.getJumlahKg() - 0.000001
                && semuaDiterima;
    }
}