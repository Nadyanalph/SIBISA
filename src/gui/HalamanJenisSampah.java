package gui;

// [Atribusi AI] Dibantu Claude: halaman CRUD jenis sampah; ditinjau mahasiswa.
import eksepsi.SibisaException;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import kontrol.KontrolJenisSampah;
import model.JenisSampah;

public class HalamanJenisSampah extends HalamanCrud<JenisSampah> {
    private static final long serialVersionUID = 1L;
    private final transient KontrolJenisSampah kontrol = new KontrolJenisSampah();

    public HalamanJenisSampah() {
        super("Jenis Sampah", "Kelola kategori sampah beserta harga beli per kilogram",
                new String[]{"Kode", "Nama", "Kategori", "Harga Beli/kg", "Satuan", "Deskripsi"},
                j -> new Object[]{j.getKode(), j.getNama(), j.getKategori(), j.getHargaPerKg(),
                    j.getSatuan(), j.getDeskripsi() == null ? "" : j.getDeskripsi()});
        String[] pilihan = new String[JenisSampah.KATEGORI.length + 1];
        pilihan[0] = "Semua kategori";
        System.arraycopy(JenisSampah.KATEGORI, 0, pilihan, 1, JenisSampah.KATEGORI.length);
        tambahFilter("Kategori", pilihan, 2);
        tambahAksiUmum("+ Tambah Jenis", this::formTambah);
        tambahAksiBaris("Ubah", Tema.BIRU, this::formUbah);
        tambahAksiHapus(j -> {
            kontrol.hapus(j);
            return "Jenis sampah " + j.getNama() + " dihapus.";
        }, j -> "Hapus jenis sampah " + j.getNama() + "?");
    }

    @Override
    protected List<JenisSampah> muatData() throws SibisaException { return kontrol.semua(); }

    private void formTambah() {
        JTextField nama = new JTextField(24);
        JComboBox<String> kategori = new JComboBox<>(JenisSampah.KATEGORI);
        JTextField harga = new JTextField(12);
        JTextField satuan = new JTextField("kg", 6);
        JTextField deskripsi = new JTextField(24);
        DialogForm d = new DialogForm(jendela(), "Tambah Jenis Sampah", () -> kontrol.baru(nama.getText(),
                (String) kategori.getSelectedItem(), harga.getText(), satuan.getText(), deskripsi.getText()));
        d.tambahBaris("Nama jenis", nama);
        d.tambahBaris("Kategori", kategori);
        d.tambahBaris("Harga beli per kg (Rp)", harga);
        d.tambahBaris("Satuan", satuan);
        d.tambahBaris("Deskripsi", deskripsi);
        if (d.tampil()) {
            sukses("Jenis sampah baru berhasil ditambahkan.");
        }
    }

    private String formUbah(JenisSampah j) {
        JTextField nama = new JTextField(j.getNama(), 24);
        JComboBox<String> kategori = new JComboBox<>(JenisSampah.KATEGORI);
        kategori.setSelectedItem(j.getKategori());
        JTextField harga = new JTextField(String.valueOf(j.getHargaPerKg()), 12);
        JTextField satuan = new JTextField(j.getSatuan(), 6);
        JTextField deskripsi = new JTextField(j.getDeskripsi() == null ? "" : j.getDeskripsi(), 24);
        DialogForm d = new DialogForm(jendela(), "Ubah Jenis Sampah " + j.getKode(), () -> kontrol.ubah(j,
                nama.getText(), (String) kategori.getSelectedItem(), harga.getText(), satuan.getText(),
                deskripsi.getText()));
        d.tambahBaris("Nama jenis", nama);
        d.tambahBaris("Kategori", kategori);
        d.tambahBaris("Harga beli per kg (Rp)", harga);
        d.tambahBaris("Satuan", satuan);
        d.tambahBaris("Deskripsi", deskripsi);
        return d.tampil() ? "Jenis sampah diperbarui." : null;
    }
}
