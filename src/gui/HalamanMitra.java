package gui;

// [Atribusi AI] Dibantu Claude: halaman CRUD mitra pengolah; ditinjau mahasiswa.
import eksepsi.SibisaException;
import java.util.List;
import javax.swing.JTextField;
import kontrol.KontrolMitra;
import model.Mitra;

public class HalamanMitra extends HalamanCrud<Mitra> {
    private static final long serialVersionUID = 1L;
    private final transient KontrolMitra kontrol = new KontrolMitra();

    public HalamanMitra() {
        super("Mitra Pengolah", "Pihak yang menerima sampah untuk didaur ulang menjadi produk baru",
                new String[]{"Kode", "Nama Mitra", "Alamat", "Telepon", "Produk Olahan"},
                m -> new Object[]{m.getKode(), m.getNama(), m.getAlamat(), m.getTelepon(), m.getProdukOlahan()});
        tambahAksiUmum("+ Tambah Mitra", this::formTambah);
        tambahAksiBaris("Ubah", Tema.BIRU, this::formUbah);
        tambahAksiHapus(m -> {
            kontrol.hapus(m);
            return "Mitra " + m.getNama() + " dihapus.";
        }, m -> "Hapus mitra " + m.getNama() + "?");
    }

    @Override
    protected List<Mitra> muatData() throws SibisaException { return kontrol.semua(); }

    private void formTambah() {
        JTextField nama = new JTextField(24);
        JTextField alamat = new JTextField(24);
        JTextField telepon = new JTextField(24);
        JTextField produk = new JTextField(24);
        DialogForm d = new DialogForm(jendela(), "Tambah Mitra",
                () -> kontrol.baru(nama.getText(), alamat.getText(), telepon.getText(), produk.getText()));
        d.tambahBaris("Nama mitra", nama);
        d.tambahBaris("Alamat", alamat);
        d.tambahBaris("Nomor telepon", telepon);
        d.tambahBaris("Produk olahan", produk);
        if (d.tampil()) {
            sukses("Mitra baru berhasil ditambahkan.");
        }
    }

    private String formUbah(Mitra m) {
        JTextField nama = new JTextField(m.getNama(), 24);
        JTextField alamat = new JTextField(m.getAlamat(), 24);
        JTextField telepon = new JTextField(m.getTelepon(), 24);
        JTextField produk = new JTextField(m.getProdukOlahan(), 24);
        DialogForm d = new DialogForm(jendela(), "Ubah Mitra " + m.getKode(),
                () -> kontrol.ubah(m, nama.getText(), alamat.getText(), telepon.getText(), produk.getText()));
        d.tambahBaris("Nama mitra", nama);
        d.tambahBaris("Alamat", alamat);
        d.tambahBaris("Nomor telepon", telepon);
        d.tambahBaris("Produk olahan", produk);
        return d.tampil() ? "Data mitra diperbarui." : null;
    }
}
