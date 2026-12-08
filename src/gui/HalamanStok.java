package gui;

// [Atribusi AI] Dibantu Claude: halaman stok sampah (hanya baca); ditinjau mahasiswa.
import eksepsi.SibisaException;
import java.util.List;
import kontrol.KontrolStok;
import model.JenisSampah;
import model.StokSampah;

/** Stok tidak diubah manual: bertambah dari setoran dan berkurang dari pengiriman. */
public class HalamanStok extends HalamanCrud<StokSampah> {
    private static final long serialVersionUID = 1L;
    private final transient KontrolStok kontrol = new KontrolStok();

    public HalamanStok() {
        super("Stok Sampah", "Stok bertambah saat sampah diterima dan berkurang saat dikirim ke mitra",
                new String[]{"Kode", "Jenis", "Kategori", "Stok (kg)", "Harga Beli/kg", "Nilai Stok", "Status"},
                s -> new Object[]{s.getJenis().getKode(), s.getJenis().getNama(), s.getJenis().getKategori(),
                    s.getJumlahKg(), s.getJenis().getHargaPerKg(), s.nilai(), s.menipis() ? "Menipis" : "Aman"});
        String[] kategori = new String[JenisSampah.KATEGORI.length + 1];
        kategori[0] = "Semua kategori";
        System.arraycopy(JenisSampah.KATEGORI, 0, kategori, 1, JenisSampah.KATEGORI.length);
        tambahFilter("Kategori", kategori, 2);
        tambahFilter("Status", new String[]{"Semua status", "Aman", "Menipis"}, 6);
    }

    @Override
    protected List<StokSampah> muatData() throws SibisaException { return kontrol.semua(); }
}
