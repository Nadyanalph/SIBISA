package gui;

// [Atribusi AI] Dibantu Claude: halaman pesanan mitra; ditinjau mahasiswa.
import eksepsi.SibisaException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import kontrol.KontrolPesanan;
import model.JenisSampah;
import model.Mitra;
import model.PesananMitra;

public class HalamanPesanan extends HalamanCrud<PesananMitra> {
    private static final long serialVersionUID = 1L;
    private final transient KontrolPesanan kontrol = new KontrolPesanan();

    public HalamanPesanan() {
        super("Pesanan Mitra", "Periksa stok, lalu setujui atau tolak pesanan sampah dari mitra",
                new String[]{"Nomor", "Tanggal", "Mitra", "Jenis Sampah", "Jumlah (kg)", "Status", "Catatan"},
                p -> new Object[]{p.getNomor(), p.getTanggal(), p.getMitra().getNama(),
                    p.getJenisSampah().getNama(), p.getJumlahKg(), p.labelStatus(),
                    p.getCatatan() == null ? "" : p.getCatatan()});
        tambahFilter("Status", new String[]{"Semua status", "Menunggu", "Disetujui", "Ditolak", "Dikirim", "Diterima"}, 5);
        tambahAksiUmum("+ Catat Pesanan", this::formTambah);
        tambahAksiBaris("Ubah", Tema.BIRU, p -> form(p));
        tambahAksiBaris("Periksa Stok", Tema.BIRU, p -> {
            JOptionPane.showMessageDialog(this, kontrol.periksaStok(p), "Ketersediaan stok",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        });
        tambahAksiBaris("Setujui", Tema.HIJAU_TUA, p -> {
            kontrol.setujui(p);
            return "Pesanan " + p.getNomor() + " disetujui. Lanjutkan di menu Pengiriman.";
        });
        tambahAksiBaris("Tolak", Tema.AMBER, this::tolak);
        tambahAksiHapus(p -> {
            kontrol.hapus(p);
            return "Pesanan " + p.getNomor() + " dihapus.";
        }, p -> "Hapus pesanan " + p.getNomor() + "?");
    }

    @Override
    protected List<PesananMitra> muatData() throws SibisaException { return kontrol.semua(); }

    private String tolak(PesananMitra p) throws SibisaException {
        String alasan = JOptionPane.showInputDialog(this, "Alasan penolakan (boleh dikosongkan):",
                "Tolak pesanan " + p.getNomor(), JOptionPane.QUESTION_MESSAGE);
        if (alasan == null) {
            return null;
        }
        kontrol.tolak(p, alasan);
        return "Pesanan " + p.getNomor() + " ditolak.";
    }

    private void formTambah() {
        try {
            if (form(null) != null) {
                sukses("Pesanan baru berhasil dicatat.");
            }
        } catch (SibisaException e) {
            Notifikasi.gagal(e.getMessage());
        }
    }

    /** Form tambah (lama bernilai null) dan ubah. Mengembalikan pesan bila disimpan, jika tidak null. */
    private String form(PesananMitra lama) throws SibisaException {
        List<Mitra> mitra = kontrol.daftarMitra();
        List<JenisSampah> jenis = kontrol.daftarJenis();
        if (mitra.isEmpty() || jenis.isEmpty()) {
            Notifikasi.info("Tambahkan data mitra dan jenis sampah terlebih dahulu.");
            return null;
        }
        JComboBox<Mitra> pilihMitra = new JComboBox<>(mitra.toArray(new Mitra[0]));
        JComboBox<JenisSampah> pilihJenis = new JComboBox<>(jenis.toArray(new JenisSampah[0]));
        JTextField jumlah = new JTextField(10);
        JTextField tanggal = new JTextField(LocalDate.now().toString(), 12);
        JTextField catatan = new JTextField(24);
        if (lama != null) {
            pilihMitra.setSelectedIndex(indeksMitra(mitra, lama.getMitra().getId()));
            pilihJenis.setSelectedIndex(indeksJenis(jenis, lama.getJenisSampah().getId()));
            jumlah.setText(String.valueOf(lama.getJumlahKg()));
            tanggal.setText(lama.getTanggal().toString());
            catatan.setText(lama.getCatatan() == null ? "" : lama.getCatatan());
        }
        DialogForm d = new DialogForm(jendela(), lama == null ? "Catat Pesanan Mitra" : "Ubah Pesanan " + lama.getNomor(),
                () -> simpan(lama, (Mitra) pilihMitra.getSelectedItem(), (JenisSampah) pilihJenis.getSelectedItem(),
                        jumlah.getText(), tanggal.getText(), catatan.getText()));
        d.tambahBaris("Mitra", pilihMitra);
        d.tambahBaris("Jenis sampah", pilihJenis);
        d.tambahBaris("Jumlah dipesan (kg)", jumlah);
        d.tambahBaris("Tanggal (yyyy-MM-dd)", tanggal);
        d.tambahBaris("Catatan", catatan);
        return d.tampil() ? (lama == null ? "Pesanan dicatat." : "Pesanan diperbarui.") : null;
    }

    private void simpan(PesananMitra lama, Mitra mitra, JenisSampah jenis, String jumlah, String tanggal,
                        String catatan) throws SibisaException {
        if (lama == null) {
            kontrol.baru(mitra, jenis, jumlah, tanggal, catatan);
        } else {
            kontrol.ubah(lama, mitra, jenis, jumlah, tanggal, catatan);
        }
    }

    private int indeksMitra(List<Mitra> daftar, int id) {
        for (int i = 0; i < daftar.size(); i++) {
            if (daftar.get(i).getId() == id) {
                return i;
            }
        }
        return 0;
    }

    private int indeksJenis(List<JenisSampah> daftar, int id) {
        for (int i = 0; i < daftar.size(); i++) {
            if (daftar.get(i).getId() == id) {
                return i;
            }
        }
        return 0;
    }
}
