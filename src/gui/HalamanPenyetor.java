package gui;

// [Atribusi AI] Dibantu Claude: halaman CRUD penyetor; ditinjau mahasiswa.
import eksepsi.SibisaException;
import java.util.List;
import javax.swing.JTextField;
import kontrol.KontrolPenyetor;
import model.Penyetor;

public class HalamanPenyetor extends HalamanCrud<Penyetor> {
    private static final long serialVersionUID = 1L;
    private final transient KontrolPenyetor kontrol = new KontrolPenyetor();

    public HalamanPenyetor() {
        super("Data Penyetor", "Kelola data warga yang menyetorkan sampah",
                new String[]{"Kode", "Nama", "Alamat", "Telepon", "Terdaftar", "Saldo"},
                p -> new Object[]{p.getKode(), p.getNama(), p.getAlamat(), p.getTelepon(),
                    p.getTanggalDaftar(), p.getSaldo()});
        tambahAksiUmum("+ Tambah Penyetor", this::formTambah);
        tambahAksiBaris("Ubah", Tema.BIRU, this::formUbah);
        tambahAksiHapus(p -> {
            kontrol.hapus(p);
            return "Data penyetor " + p.getNama() + " dihapus.";
        }, p -> "Hapus penyetor " + p.getNama() + "?");
    }

    @Override
    protected List<Penyetor> muatData() throws SibisaException { return kontrol.semua(); }

    private void formTambah() {
        JTextField nama = new JTextField(24);
        JTextField alamat = new JTextField(24);
        JTextField telepon = new JTextField(24);
        DialogForm d = new DialogForm(jendela(), "Tambah Penyetor",
                () -> kontrol.baru(nama.getText(), alamat.getText(), telepon.getText()));
        d.tambahBaris("Nama lengkap", nama);
        d.tambahBaris("Alamat", alamat);
        d.tambahBaris("Nomor telepon", telepon);
        if (d.tampil()) {
            sukses("Penyetor baru berhasil ditambahkan.");
        }
    }

    private String formUbah(Penyetor p) {
        JTextField nama = new JTextField(p.getNama(), 24);
        JTextField alamat = new JTextField(p.getAlamat(), 24);
        JTextField telepon = new JTextField(p.getTelepon(), 24);
        DialogForm d = new DialogForm(jendela(), "Ubah Penyetor " + p.getKode(),
                () -> kontrol.ubah(p, nama.getText(), alamat.getText(), telepon.getText()));
        d.tambahBaris("Nama lengkap", nama);
        d.tambahBaris("Alamat", alamat);
        d.tambahBaris("Nomor telepon", telepon);
        return d.tampil() ? "Data penyetor diperbarui." : null;
    }
}
