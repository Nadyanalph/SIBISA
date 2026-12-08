package gui;

// [Atribusi AI] Dibantu Claude: halaman tabel generic dengan pencarian, filter, dan SwingWorker; ditinjau mahasiswa.
import eksepsi.SibisaException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Function;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;

/**
 * Halaman berisi tabel data dengan kotak cari, filter, dan tombol aksi. Memuat data memakai
 * SwingWorker agar jendela tidak membeku. Kelas turunan hanya menyediakan sumber data dan
 * aksi-aksinya; seluruh logika bisnis tetap berada di controller.
 */
public abstract class HalamanCrud<T> extends HalamanDasar {
    private static final long serialVersionUID = 1L;

    /** Aksi pada baris terpilih. Mengembalikan pesan sukses, atau null bila tidak perlu pesan. */
    @FunctionalInterface
    protected interface AksiBaris<E> {
        String jalankan(E item) throws SibisaException;
    }

    private final String judulHalaman;
    private final transient ModelTabel<T> model;
    private final JTable tabel;
    private final transient TableRowSorter<ModelTabel<T>> pengurut;
    private final JTextField isiCari = new JTextField(18);
    private final JPanel panelKiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    private final JPanel panelJudul = new JPanel(new BorderLayout());
    private final JLabel labelJumlah = Tema.redup(" ");
    private final transient Map<JComboBox<String>, Integer> filterKolom = new LinkedHashMap<>();

    protected HalamanCrud(String judul, String subjudul, String[] kolom, Function<T, Object[]> pemeta) {
        this.judulHalaman = judul;
        this.model = new ModelTabel<>(kolom, pemeta);
        this.tabel = new JTable(model);
        this.pengurut = new TableRowSorter<>(model);
        tabel.setRowSorter(pengurut);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tema.gayaTabel(tabel);
        susunTampilan(judul, subjudul);
    }

    private void susunTampilan(String judul, String subjudul) {
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        panelJudul.setOpaque(false);
        panelJudul.add(Tema.judul(judul), BorderLayout.NORTH);
        panelJudul.add(Tema.redup(subjudul), BorderLayout.SOUTH);

        panelKiri.setOpaque(false);
        panelKiri.add(new JLabel("Cari"));
        panelKiri.add(isiCari);
        panelTombol.setOpaque(false);
        JButton tombolMuat = Tema.tombol("Muat Ulang", Tema.TEKS_REDUP);
        tombolMuat.addActionListener(e -> muatUlang());
        panelTombol.add(tombolMuat);
        isiCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { terapkanFilter(); }
        });

        JPanel bilahAlat = new JPanel(new BorderLayout());
        bilahAlat.setOpaque(false);
        bilahAlat.add(panelKiri, BorderLayout.WEST);
        bilahAlat.add(panelTombol, BorderLayout.EAST);
        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.setOpaque(false);
        atas.add(panelJudul, BorderLayout.NORTH);
        atas.add(bilahAlat, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(Tema.gulir(tabel), BorderLayout.CENTER);
        add(labelJumlah, BorderLayout.SOUTH);
    }

    // ----- API untuk kelas turunan -----

    /** Mengambil data dari controller. Dijalankan di thread latar belakang. */
    protected abstract List<T> muatData() throws SibisaException;

    protected final void tambahAksiUmum(String teks, Runnable aksi) {
        JButton tombol = Tema.tombol(teks, Tema.HIJAU);
        tombol.addActionListener(e -> aksi.run());
        panelTombol.add(tombol, panelTombol.getComponentCount() - 1);
    }

    protected final void tambahAksiBaris(String teks, Color warna, AksiBaris<T> aksi) {
        JButton tombol = Tema.tombol(teks, warna);
        tombol.addActionListener(e -> jalankanPadaBaris(aksi));
        panelTombol.add(tombol, panelTombol.getComponentCount() - 1);
    }

    protected final void tambahAksiHapus(AksiBaris<T> aksi, Function<T, String> pertanyaan) {
        JButton tombol = Tema.tombol("Hapus", Tema.MERAH);
        tombol.addActionListener(e -> hapusTerpilih(aksi, pertanyaan));
        panelTombol.add(tombol, panelTombol.getComponentCount() - 1);
    }

    /** Menambah combo filter yang mencocokkan isi kolom tertentu. Pilihan pertama berarti semua. */
    protected final void tambahFilter(String label, String[] pilihan, int kolom) {
        JComboBox<String> combo = new JComboBox<>(pilihan);
        // lebar combo mengikuti pilihan terpanjang agar teks tidak terpotong
        String terpanjang = pilihan[0];
        for (String p : pilihan) {
            if (p.length() > terpanjang.length()) {
                terpanjang = p;
            }
        }
        combo.setPrototypeDisplayValue(terpanjang + "  ");
        combo.addActionListener(e -> terapkanFilter());
        filterKolom.put(combo, kolom);
        panelKiri.add(new JLabel(label));
        panelKiri.add(combo);
    }

    protected final void sembunyikanJudul() { panelJudul.setVisible(false); }

    protected final T terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : model.barisKe(tabel.convertRowIndexToModel(baris));
    }

    protected final Window jendela() { return SwingUtilities.getWindowAncestor(this); }

    /** Menampilkan pesan sukses lalu memuat ulang tabel. */
    protected final void sukses(String pesan) {
        Notifikasi.sukses(pesan);
        muatUlang();
    }

    // ----- Implementasi -----

    @Override public String judul() { return judulHalaman; }

    @Override public void segarkan() { muatUlang(); }

    protected final void muatUlang() {
        new SwingWorker<List<T>, Void>() {
            @Override
            protected List<T> doInBackground() throws Exception {
                return muatData(); // berjalan di thread lain, tidak menyentuh komponen Swing
            }

            @Override
            protected void done() {
                try {
                    model.isi(get());
                    perbaruiJumlah();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable sebab = e.getCause() != null ? e.getCause() : e;
                    Notifikasi.gagal(sebab.getMessage());
                }
            }
        }.execute();
    }

    private void jalankanPadaBaris(AksiBaris<T> aksi) {
        T item = terpilih();
        if (item == null) {
            Notifikasi.info("Pilih satu baris pada tabel terlebih dahulu.");
            return;
        }
        eksekusi(item, aksi);
    }

    private void hapusTerpilih(AksiBaris<T> aksi, Function<T, String> pertanyaan) {
        T item = terpilih();
        if (item == null) {
            Notifikasi.info("Pilih satu baris pada tabel terlebih dahulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, pertanyaan.apply(item), "Konfirmasi hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab == JOptionPane.YES_OPTION) {
            eksekusi(item, aksi);
        }
    }

    private void eksekusi(T item, AksiBaris<T> aksi) {
        try {
            String pesan = aksi.jalankan(item);
            if (pesan != null) {
                Notifikasi.sukses(pesan);
            }
        } catch (SibisaException e) {
            Notifikasi.gagal(e.getMessage());
        }
        muatUlang(); // tabel selalu disegarkan agar sesuai isi basis data
    }

    private void terapkanFilter() {
        List<RowFilter<Object, Object>> syarat = new ArrayList<>();
        String kata = isiCari.getText().trim();
        if (!kata.isEmpty()) {
            syarat.add(RowFilter.regexFilter("(?i)" + Pattern.quote(kata)));
        }
        for (Map.Entry<JComboBox<String>, Integer> f : filterKolom.entrySet()) {
            Object pilihan = f.getKey().getSelectedItem();
            if (pilihan != null && f.getKey().getSelectedIndex() > 0) {
                syarat.add(RowFilter.regexFilter("^" + Pattern.quote(pilihan.toString()) + "$", f.getValue()));
            }
        }
        pengurut.setRowFilter(syarat.isEmpty() ? null : RowFilter.andFilter(syarat));
        perbaruiJumlah();
    }

    private void perbaruiJumlah() {
        labelJumlah.setText("Menampilkan " + tabel.getRowCount() + " dari " + model.getRowCount() + " data");
    }
}
