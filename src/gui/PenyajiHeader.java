package gui;

// [Atribusi AI] Dibantu Claude: renderer kepala kolom tabel; ditinjau mahasiswa.
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

public class PenyajiHeader extends DefaultTableCellRenderer {
    private static final long serialVersionUID = 1L;

    @Override
    public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih,
                                                   boolean fokus, int baris, int kolom) {
        super.getTableCellRendererComponent(tabel, nilai, false, false, baris, kolom);
        setBackground(Tema.HIJAU_TUA);
        setForeground(Tema.PUTIH);
        setFont(Tema.FONT_TEBAL);
        setHorizontalAlignment(SwingConstants.LEFT);
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        setOpaque(true);
        return this;
    }
}
