package gui;

// [Atribusi AI] Dibantu Claude: renderer sel tabel bergaris selang-seling dan berwarna status; ditinjau mahasiswa.
import java.awt.Color;
import java.awt.Component;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import util.Format;

/** Menampilkan angka berformat Indonesia dan memberi warna pada kata status. */
public class PenyajiSel extends DefaultTableCellRenderer {
    private static final long serialVersionUID = 1L;
    private static final Map<String, Color> WARNA_STATUS = Map.of(
            "Menunggu", Tema.AMBER, "Ditolak", Tema.MERAH, "Disetujui", Tema.HIJAU,
            "Dikirim", Tema.BIRU, "Diterima", Tema.HIJAU_TUA, "Menipis", Tema.MERAH, "Aman", Tema.HIJAU);

    @Override
    public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih,
                                                   boolean fokus, int baris, int kolom) {
        super.getTableCellRendererComponent(tabel, nilai, dipilih, false, baris, kolom);
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        setBackground(dipilih ? Tema.HIJAU_MUDA : (baris % 2 == 0 ? Tema.PUTIH : Tema.HIJAU_PUDAR));
        setForeground(Tema.TEKS);
        setFont(Tema.FONT);
        setHorizontalAlignment(SwingConstants.LEFT);
        // jenis kolom ditentukan dari kelas kolom model, bukan dengan menebak tipe nilai satu per satu
        Class<?> jenisKolom = tabel.getColumnClass(kolom);
        if (nilai != null && jenisKolom == Long.class) {
            setText(Format.rupiah((Long) nilai));
            setHorizontalAlignment(SwingConstants.RIGHT);
        } else if (nilai != null && jenisKolom == Double.class) {
            setText(Format.angka((Double) nilai));
            setHorizontalAlignment(SwingConstants.RIGHT);
        } else if (jenisKolom == Integer.class) {
            setHorizontalAlignment(SwingConstants.RIGHT);
        } else if (nilai != null && WARNA_STATUS.containsKey(nilai.toString())) {
            setForeground(WARNA_STATUS.get(nilai.toString()));
            setFont(Tema.FONT_TEBAL);
        }
        return this;
    }
}
