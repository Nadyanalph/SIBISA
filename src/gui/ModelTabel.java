package gui;

// [Atribusi AI] Dibantu Claude: TableModel generic; ditinjau mahasiswa.
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.table.AbstractTableModel;

/** TableModel generic: data berupa daftar objek, tiap objek dipetakan menjadi satu baris sel. */
public class ModelTabel<T> extends AbstractTableModel {
    private static final long serialVersionUID = 1L;

    private final String[] kolom;
    private final transient Function<T, Object[]> pemeta;
    private transient List<T> data = new ArrayList<>();
    private transient List<Object[]> baris = new ArrayList<>();

    public ModelTabel(String[] kolom, Function<T, Object[]> pemeta) {
        this.kolom = kolom;
        this.pemeta = pemeta;
    }

    public void isi(List<T> baru) {
        data = new ArrayList<>(baru);
        baris = new ArrayList<>();
        for (T item : data) {
            baris.add(pemeta.apply(item));
        }
        fireTableDataChanged();
    }

    public T barisKe(int indeksModel) {
        return indeksModel >= 0 && indeksModel < data.size() ? data.get(indeksModel) : null;
    }

    @Override public int getRowCount() { return data.size(); }

    @Override public int getColumnCount() { return kolom.length; }

    @Override public String getColumnName(int k) { return kolom[k]; }

    @Override public Object getValueAt(int r, int k) { return baris.get(r)[k]; }

    /** Kelas kolom mengikuti isinya agar angka terurut sebagai angka, bukan sebagai teks. */
    @Override
    public Class<?> getColumnClass(int k) {
        if (baris.isEmpty() || baris.get(0)[k] == null) {
            return Object.class;
        }
        return baris.get(0)[k].getClass();
    }

    @Override public boolean isCellEditable(int r, int k) { return false; }
}
