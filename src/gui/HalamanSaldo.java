package gui;

// [Atribusi AI] Dibantu Claude: halaman saldo penyetor dan permintaan penarikan; ditinjau mahasiswa.
import eksepsi.SibisaException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import kontrol.KontrolSaldo;
import model.PenarikanSaldo;
import model.Penyetor;
import util.Format;

/** Dua tab: daftar saldo setiap penyetor dan pengelolaan permintaan penarikan dana. */
public class HalamanSaldo extends HalamanDasar {
    private static final long serialVersionUID = 1L;
    private final transient KontrolSaldo kontrol = new KontrolSaldo();
    private final DaftarSaldo daftarSaldo = new DaftarSaldo(kontrol);
    private final DaftarPenarikan daftarPenarikan = new DaftarPenarikan(kontrol);

    public HalamanSaldo() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(Tema.judul("Saldo dan Penarikan"), BorderLayout.NORTH);
        kepala.add(Tema.redup("Saldo bertambah otomatis dari setoran; penarikan perlu disetujui admin"),
                BorderLayout.SOUTH);
        JTabbedPane tab = new JTabbedPane();
        tab.setFont(Tema.FONT_TEBAL.deriveFont(Font.BOLD));
        tab.addTab("Saldo Penyetor", daftarSaldo);
        tab.addTab("Permintaan Penarikan", daftarPenarikan);
        add(kepala, BorderLayout.NORTH);
        add(tab, BorderLayout.CENTER);
    }

    @Override public String judul() { return "Saldo dan Penarikan"; }

    @Override
    public void segarkan() {
        daftarSaldo.segarkan();
        daftarPenarikan.segarkan();
    }

    /** Tab pertama: hanya baca. */
    private static final class DaftarSaldo extends HalamanCrud<Penyetor> {
        private static final long serialVersionUID = 1L;
        private final transient KontrolSaldo kontrol;

        DaftarSaldo(KontrolSaldo kontrol) {
            super("Saldo Penyetor", "",
                    new String[]{"Kode", "Nama", "Telepon", "Saldo"},
                    p -> new Object[]{p.getKode(), p.getNama(), p.getTelepon(), p.getSaldo()});
            this.kontrol = kontrol;
            sembunyikanJudul();
        }

        @Override
        protected List<Penyetor> muatData() throws SibisaException { return kontrol.daftarSaldo(); }
    }

    /** Tab kedua: ajukan, setujui, tolak, dan hapus penarikan. */
    private static final class DaftarPenarikan extends HalamanCrud<PenarikanSaldo> {
        private static final long serialVersionUID = 1L;
        private final transient KontrolSaldo kontrol;

        DaftarPenarikan(KontrolSaldo kontrol) {
            super("Permintaan Penarikan", "",
                    new String[]{"Nomor", "Tanggal", "Penyetor", "Jumlah", "Status", "Keterangan"},
                    t -> new Object[]{t.getNomor(), t.getTanggal(), t.getPenyetor().getNama(), t.getJumlah(),
                        t.labelStatus(), t.getCatatan() == null ? "" : t.getCatatan()});
            this.kontrol = kontrol;
            sembunyikanJudul();
            tambahFilter("Status", new String[]{"Semua status", "Menunggu", "Disetujui", "Ditolak"}, 4);
            tambahAksiUmum("+ Ajukan Penarikan", this::formAjukan);
            tambahAksiBaris("Setujui", Tema.HIJAU_TUA, t -> {
                kontrol.setujui(t);
                return "Penarikan " + t.getNomor() + " disetujui, saldo penyetor berkurang.";
            });
            tambahAksiBaris("Tolak", Tema.AMBER, t -> {
                kontrol.tolak(t);
                return "Penarikan " + t.getNomor() + " ditolak.";
            });
            tambahAksiHapus(t -> {
                kontrol.hapus(t);
                return "Permintaan penarikan dihapus.";
            }, t -> "Hapus permintaan penarikan " + t.getNomor() + "?");
        }

        @Override
        protected List<PenarikanSaldo> muatData() throws SibisaException { return kontrol.semuaPenarikan(); }

        private void formAjukan() {
            List<Penyetor> penyetor;
            try {
                penyetor = kontrol.daftarSaldo();
            } catch (SibisaException e) {
                Notifikasi.gagal(e.getMessage());
                return;
            }
            JComboBox<Penyetor> pilih = new JComboBox<>(penyetor.toArray(new Penyetor[0]));
            JLabel labelSaldo = new JLabel();
            labelSaldo.setFont(Tema.FONT_TEBAL);
            labelSaldo.setForeground(Tema.HIJAU_TUA);
            Runnable tampilSaldo = () -> {
                Penyetor p = (Penyetor) pilih.getSelectedItem();
                labelSaldo.setText(p == null ? "-" : Format.rupiah(p.getSaldo()));
            };
            pilih.addActionListener(e -> tampilSaldo.run());
            tampilSaldo.run();
            JTextField jumlah = new JTextField(14);
            JTextField ket = new JTextField(24);
            DialogForm d = new DialogForm(jendela(), "Ajukan Penarikan Dana", () -> kontrol.ajukan(
                    (Penyetor) pilih.getSelectedItem(), jumlah.getText(), ket.getText()));
            d.tambahBaris("Penyetor", pilih);
            d.tambahBaris("Saldo saat ini", labelSaldo);
            d.tambahBaris("Jumlah penarikan (Rp)", jumlah);
            d.tambahBaris("Keterangan", ket);
            if (d.tampil()) {
                sukses("Permintaan penarikan dicatat dan menunggu persetujuan.");
            }
        }
    }
}
