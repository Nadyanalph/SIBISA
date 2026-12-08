package gui;

// [Atribusi AI] Dibantu Claude: halaman laporan dengan filter periode, ekspor, dan cetak; ditinjau mahasiswa.
import ekspor.EksporCSV;
import ekspor.EksporTeks;
import ekspor.FormatEkspor;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import kontrol.JenisLaporan;
import kontrol.KontrolLaporan;
import model.LaporanData;

public class HalamanLaporan extends HalamanDasar {
    private static final long serialVersionUID = 1L;

    private final transient KontrolLaporan kontrol = new KontrolLaporan();
    private final transient FormatEkspor[] formatEkspor = {new EksporCSV(), new EksporTeks()};
    private final JComboBox<JenisLaporan> pilihJenis = new JComboBox<>(JenisLaporan.values());
    private final JTextField isiDari = new JTextField(LocalDate.now().withDayOfYear(1).toString(), 9);
    private final JTextField isiSampai = new JTextField(LocalDate.now().toString(), 9);
    private final JTable tabel = new JTable();
    private final JLabel labelRingkasan = new JLabel(" ");
    private transient LaporanData terakhir;

    public HalamanLaporan() {
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        JPanel judul = new JPanel(new BorderLayout());
        judul.setOpaque(false);
        judul.add(Tema.judul("Laporan"), BorderLayout.NORTH);
        judul.add(Tema.redup("Pilih laporan dan periode, lalu tampilkan, ekspor, atau cetak"), BorderLayout.SOUTH);

        JButton tombolTampil = Tema.tombol("Tampilkan", Tema.HIJAU);
        JButton tombolEkspor = Tema.tombol("Ekspor", Tema.BIRU);
        JButton tombolCetak = Tema.tombol("Cetak", Tema.TEKS_REDUP);
        tombolTampil.addActionListener(e -> tampilkanLaporan());
        tombolEkspor.addActionListener(e -> eksporLaporan());
        tombolCetak.addActionListener(e -> cetakLaporan());
        JPanel kontrolBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kontrolBar.setOpaque(false);
        kontrolBar.add(new JLabel("Laporan"));
        kontrolBar.add(pilihJenis);
        kontrolBar.add(new JLabel("Dari"));
        kontrolBar.add(isiDari);
        kontrolBar.add(new JLabel("Sampai"));
        kontrolBar.add(isiSampai);
        kontrolBar.add(tombolTampil);
        kontrolBar.add(tombolEkspor);
        kontrolBar.add(tombolCetak);

        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.setOpaque(false);
        atas.add(judul, BorderLayout.NORTH);
        atas.add(kontrolBar, BorderLayout.SOUTH);

        Tema.gayaTabel(tabel);
        labelRingkasan.setFont(Tema.FONT_TEBAL);
        labelRingkasan.setForeground(Tema.HIJAU_TUA);
        add(atas, BorderLayout.NORTH);
        add(Tema.gulir(tabel), BorderLayout.CENTER);
        add(labelRingkasan, BorderLayout.SOUTH);
    }

    @Override public String judul() { return "Laporan"; }

    @Override
    public void segarkan() {
        if (terakhir == null) {
            tampilkanLaporan();
        }
    }

    private void tampilkanLaporan() {
        JenisLaporan jenis = (JenisLaporan) pilihJenis.getSelectedItem();
        String dari = isiDari.getText();
        String sampai = isiSampai.getText();
        new SwingWorker<LaporanData, Void>() {
            @Override
            protected LaporanData doInBackground() throws Exception {
                return kontrol.susun(jenis, dari, sampai);
            }

            @Override
            protected void done() {
                try {
                    terakhir = get();
                    isiTabel(terakhir);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable sebab = e.getCause() != null ? e.getCause() : e;
                    Notifikasi.gagal(sebab.getMessage());
                }
            }
        }.execute();
    }

    private void isiTabel(LaporanData data) {
        DefaultTableModel model = new DefaultTableModel(data.baris().toArray(new String[0][]), data.kolom()) {
            private static final long serialVersionUID = 1L;

            @Override public boolean isCellEditable(int r, int k) { return false; }
        };
        tabel.setModel(model);
        labelRingkasan.setText("<html>" + Tema.htmlAman(String.join("   |   ", data.ringkasan())) + "</html>");
    }

    private void eksporLaporan() {
        if (terakhir == null) {
            Notifikasi.info("Tampilkan laporan terlebih dahulu sebelum diekspor.");
            return;
        }
        String[] nama = new String[formatEkspor.length];
        for (int i = 0; i < nama.length; i++) {
            nama[i] = formatEkspor[i].nama();
        }
        Object pilihan = JOptionPane.showInputDialog(this, "Pilih format berkas:", "Ekspor laporan",
                JOptionPane.QUESTION_MESSAGE, null, nama, nama[0]);
        if (pilihan == null) {
            return;
        }
        FormatEkspor format = formatEkspor[java.util.Arrays.asList(nama).indexOf(pilihan.toString())];
        JFileChooser dialog = new JFileChooser();
        dialog.setSelectedFile(new File("laporan-" + terakhir.judul().toLowerCase().replace(' ', '-')
                + "." + format.ekstensi()));
        if (dialog.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File berkas = dialog.getSelectedFile();
        if (!berkas.getName().toLowerCase().endsWith("." + format.ekstensi())) {
            berkas = new File(berkas.getPath() + "." + format.ekstensi());
        }
        if (berkas.exists() && JOptionPane.showConfirmDialog(this, "Berkas sudah ada. Timpa?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        Path tujuan = berkas.toPath();
        LaporanData data = terakhir;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                format.tulis(data, tujuan);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    Notifikasi.sukses("Laporan diekspor ke " + tujuan.getFileName() + " ("
                            + ukuran(tujuan) + ").");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable sebab = e.getCause() != null ? e.getCause() : e;
                    Notifikasi.gagal(sebab.getMessage());
                }
            }
        }.execute();
    }

    private String ukuran(Path berkas) {
        try {
            return Files.size(berkas) + " byte";
        } catch (java.io.IOException e) {
            return "ukuran tidak diketahui";
        }
    }

    private void cetakLaporan() {
        if (terakhir == null) {
            Notifikasi.info("Tampilkan laporan terlebih dahulu sebelum dicetak.");
            return;
        }
        MessageFormat kepala = new MessageFormat(terakhir.judul() + " - " + terakhir.periode().replace("{", "(").replace("}", ")"));
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return tabel.print(JTable.PrintMode.FIT_WIDTH, kepala, new MessageFormat("Halaman {0}"));
            }

            @Override
            protected void done() {
                try {
                    Notifikasi.info(get() ? "Laporan dikirim ke printer." : "Pencetakan dibatalkan.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Notifikasi.gagal("Pencetakan gagal. Pastikan printer tersedia.");
                }
            }
        }.execute();
    }
}
