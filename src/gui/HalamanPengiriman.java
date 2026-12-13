package gui;

// [Atribusi AI] Dibantu Claude: halaman pengiriman sampah ke mitra; ditinjau mahasiswa.
import eksepsi.SibisaException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import kontrol.KontrolPengiriman;
import model.Pengiriman;
import model.PesananMitra;

public class HalamanPengiriman extends HalamanCrud<Pengiriman> {
    private static final long serialVersionUID = 1L;
    private final transient KontrolPengiriman kontrol = new KontrolPengiriman();

    public HalamanPengiriman() {
        super("Pengiriman Sampah", "Stok berkurang saat sampah dikirim; pesanan selesai saat mitra menerima",
                new String[]{"Nomor", "Tanggal", "Mitra", "Jenis Sampah", "Berat (kg)", "Pesanan", "Status"},
                k -> new Object[]{k.getNomor(), k.getTanggal(), k.getPesanan().getMitra().getNama(),
                    k.getPesanan().getJenisSampah().getNama(), k.getBeratKg(), k.getPesanan().getNomor(),
                    k.labelStatus()});
        tambahFilter("Status", new String[]{"Semua status", "Dikirim", "Diterima"}, 6);
        tambahAksiUmum("+ Catat Pengiriman", this::formKirim);
        tambahAksiBaris("Tandai Diterima", Tema.HIJAU_TUA, k -> {
            kontrol.tandaiDiterima(k);
            return "Pengiriman " + k.getNomor() + " ditandai sudah diterima mitra.";
        });
        tambahAksiHapus(k -> {
            kontrol.hapus(k);
            return "Pengiriman dibatalkan dan stok dikembalikan.";
        }, k -> "Batalkan pengiriman " + k.getNomor() + "? Stok akan dikembalikan.");
    }

    @Override
    protected List<Pengiriman> muatData() throws SibisaException { return kontrol.semua(); }

    private void formKirim() {
        List<PesananMitra> siap;
        try {
            siap = kontrol.pesananSiapKirim();
        } catch (SibisaException e) {
            Notifikasi.gagal(e.getMessage());
            return;
        }
        if (siap.isEmpty()) {
            Notifikasi.info("Belum ada pesanan berstatus Disetujui. Setujui pesanan di menu Pesanan Mitra.");
            return;
        }
        JComboBox<PesananMitra> pilih = new JComboBox<>(siap.toArray(new PesananMitra[0]));
        JTextField berat = new JTextField(10);
        JTextField tanggal = new JTextField(LocalDate.now().toString(), 12);
        pilih.addActionListener(e -> isiBeratBawaan(pilih, berat));
        isiBeratBawaan(pilih, berat);
        DialogForm d = new DialogForm(jendela(), "Catat Pengiriman Sampah", () -> kontrol.kirim(
                (PesananMitra) pilih.getSelectedItem(), berat.getText(), tanggal.getText()));
        d.tambahBaris("Pesanan disetujui", pilih);
        d.tambahBaris("Berat dikirim (kg)", berat);
        d.tambahBaris("Tanggal kirim (yyyy-MM-dd)", tanggal);
        if (d.tampil()) {
            sukses("Pengiriman dicatat dan stok sudah dikurangi.");
        }
    }

    private void isiBeratBawaan(JComboBox<PesananMitra> pilih, JTextField berat) {
        PesananMitra p = (PesananMitra) pilih.getSelectedItem();

        if (p == null) {
            berat.setText("");
            return;
        }

        try {
            berat.setText(String.valueOf(kontrol.sisaPesanan(p)));
        } catch (Exception e) {
            Notifikasi.gagal(e.getMessage());
        }
    }
}
