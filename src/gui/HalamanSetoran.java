package gui;

// [Atribusi AI] Dibantu Claude: halaman transaksi setoran dengan form multi-baris; ditinjau mahasiswa.
import eksepsi.SibisaException;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import kontrol.ItemSetoran;
import kontrol.KontrolSetoran;
import model.DetailSetoran;
import model.JenisSampah;
import model.Penyetor;
import model.Setoran;
import util.Format;

public class HalamanSetoran extends HalamanCrud<Setoran> {
    private static final long serialVersionUID = 1L;
    private final transient KontrolSetoran kontrol = new KontrolSetoran();

    public HalamanSetoran() {
        super("Transaksi Setoran", "Catat penerimaan sampah; stok dan saldo penyetor bertambah otomatis",
                new String[]{"Nomor", "Tanggal", "Penyetor", "Jenis Sampah", "Berat (kg)", "Total Nilai"},
                s -> new Object[]{s.getNomor(), s.getTanggal(), s.getPenyetor().getNama(),
                    s.namaJenisGabungan(), s.totalBerat(), s.totalNilai()});
        tambahAksiUmum("+ Catat Setoran", this::formCatat);
        tambahAksiBaris("Detail", Tema.BIRU, this::tampilkanDetail);
        tambahAksiHapus(s -> {
            kontrol.hapus(s);
            return "Setoran " + s.getNomor() + " dibatalkan, stok dan saldo dikembalikan.";
        }, s -> "Batalkan setoran " + s.getNomor() + "? Stok dan saldo penyetor akan dikembalikan.");
    }

    @Override
    protected List<Setoran> muatData() throws SibisaException { return kontrol.semua(); }

    private String tampilkanDetail(Setoran s) {
        StringBuilder sb = new StringBuilder();
        sb.append(s.getNomor()).append(" | ").append(s.getTanggal()).append(" | ")
                .append(s.getPenyetor().getNama()).append("\n\n");
        for (DetailSetoran d : s.getDetail()) {
            sb.append(d.getJenis().getNama()).append(": ").append(Format.kg(d.getBeratKg())).append(" x ")
                    .append(Format.rupiah(d.getHargaPerKg())).append(" = ").append(Format.rupiah(d.subtotal()))
                    .append("\n");
        }
        sb.append("\nTotal: ").append(Format.kg(s.totalBerat())).append(" | ").append(Format.rupiah(s.totalNilai()));
        JOptionPane.showMessageDialog(this, sb.toString(), "Detail setoran", JOptionPane.INFORMATION_MESSAGE);
        return null;
    }

    private void formCatat() {
        List<Penyetor> penyetor;
        List<JenisSampah> jenis;
        try {
            penyetor = kontrol.daftarPenyetor();
            jenis = kontrol.daftarJenis();
        } catch (SibisaException e) {
            Notifikasi.gagal(e.getMessage());
            return;
        }
        if (penyetor.isEmpty() || jenis.isEmpty()) {
            Notifikasi.info("Tambahkan data penyetor dan jenis sampah terlebih dahulu.");
            return;
        }
        new FormSetoran(penyetor, jenis).tampil();
    }

    /** Formulir setoran: satu penyetor dan daftar baris sampah yang bertambah lewat tombol. */
    private final class FormSetoran {
        private final List<ItemSetoran> item = new ArrayList<>();
        private final JComboBox<Penyetor> pilihPenyetor;
        private final JComboBox<JenisSampah> pilihJenis;
        private final JTextField isiTanggal = new JTextField(LocalDate.now().toString(), 12);
        private final JTextField isiBerat = new JTextField(8);
        private final JTextField isiHarga = new JTextField(8);
        private final ModelTabel<ItemSetoran> modelItem = new ModelTabel<>(
                new String[]{"Jenis", "Berat (kg)", "Harga/kg", "Subtotal"},
                i -> new Object[]{i.jenis().getNama(), i.beratKg(), i.hargaPerKg(), i.subtotal()});
        private final JTable tabelItem = new JTable(modelItem);
        private final JLabel labelTotal = new JLabel("Total: Rp 0");
        private final DialogForm dialog;

        FormSetoran(List<Penyetor> penyetor, List<JenisSampah> jenis) {
            pilihPenyetor = new JComboBox<>(penyetor.toArray(new Penyetor[0]));
            pilihJenis = new JComboBox<>(jenis.toArray(new JenisSampah[0]));
            dialog = new DialogForm(jendela(), "Catat Setoran Sampah", () -> kontrol.catat(
                    (Penyetor) pilihPenyetor.getSelectedItem(), isiTanggal.getText(), item));
            Tema.gayaTabel(tabelItem);
            tabelItem.setRowHeight(26);
            labelTotal.setFont(Tema.FONT_TEBAL);
            labelTotal.setForeground(Tema.HIJAU_TUA);
            pilihJenis.addActionListener(e -> isiHargaBawaan());
            isiHargaBawaan();

            JButton tombolTambah = Tema.tombol("+ Tambah ke Daftar", Tema.BIRU);
            JButton tombolLepas = Tema.tombol("Hapus Baris", Color.GRAY);
            tombolTambah.addActionListener(e -> tambahBaris());
            tombolLepas.addActionListener(e -> lepasBaris());
            JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            tombol.setOpaque(false);
            tombol.add(tombolTambah);
            tombol.add(tombolLepas);
            JScrollPane gulir = new JScrollPane(tabelItem);
            gulir.setPreferredSize(new Dimension(420, 130));

            dialog.tambahBaris("Penyetor", pilihPenyetor);
            dialog.tambahBaris("Tanggal (yyyy-MM-dd)", isiTanggal);
            dialog.tambahBaris("Jenis sampah", pilihJenis);
            dialog.tambahBaris("Berat hasil timbang (kg)", isiBerat);
            dialog.tambahBaris("Harga per kg (Rp)", isiHarga);
            dialog.tambahPenuh(tombol);
            dialog.tambahPenuh(gulir);
            dialog.tambahPenuh(labelTotal);
        }

        void tampil() {
            if (dialog.tampil()) {
                sukses("Setoran berhasil dicatat. Stok dan saldo penyetor sudah diperbarui.");
            }
        }

        private void isiHargaBawaan() {
            JenisSampah j = (JenisSampah) pilihJenis.getSelectedItem();
            isiHarga.setText(j == null ? "" : String.valueOf(j.getHargaPerKg()));
        }

        private void tambahBaris() {
            try {
                item.add(kontrol.buatItem((JenisSampah) pilihJenis.getSelectedItem(),
                        isiBerat.getText(), isiHarga.getText()));
                isiBerat.setText("");
                segarkanDaftar();
            } catch (SibisaException e) {
                dialog.tampilkanGalat(e.getMessage());
            }
        }

        private void lepasBaris() {
            int baris = tabelItem.getSelectedRow();
            if (baris >= 0) {
                item.remove(tabelItem.convertRowIndexToModel(baris));
                segarkanDaftar();
            }
        }

        private void segarkanDaftar() {
            modelItem.isi(item);
            labelTotal.setText("Total: " + Format.kg(kontrol.hitungTotalBerat(item)) + "  |  "
                    + Format.rupiah(kontrol.hitungTotalNilai(item)));
            dialog.tampilkanGalat(" ");
        }
    }
}
