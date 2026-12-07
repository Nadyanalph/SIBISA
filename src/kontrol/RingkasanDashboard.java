package kontrol;

// [Atribusi AI] Dibantu Claude: wadah data dashboard; ditinjau mahasiswa.
import java.util.List;
import java.util.Map;

/** Seluruh angka yang ditampilkan di dashboard. */
public record RingkasanDashboard(int totalPenyetor, double totalSampahKg, int totalSetoran, double totalStokKg,
                                 long totalSaldo, int totalPesanan, int pesananMenunggu,
                                 Map<String, Double> setoranPerBulan, Map<String, Double> stokPerJenis,
                                 List<String> aktivitas) { }
