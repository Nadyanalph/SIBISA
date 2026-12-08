package gui;

// [Atribusi AI] Dibantu Claude: dialog formulir serbaguna; ditinjau mahasiswa.
import eksepsi.SibisaException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Dialog formulir modal. Tampilan hanya mengumpulkan masukan; keputusan sah atau tidaknya
 * diserahkan kepada Penyimpan (controller). Bila controller melempar eksepsi, pesannya
 * ditampilkan di dalam dialog dan dialog tetap terbuka.
 */
public class DialogForm extends JDialog {
    private static final long serialVersionUID = 1L;

    /** Aksi penyimpanan yang dipanggil ketika tombol Simpan ditekan. */
    @FunctionalInterface
    public interface Penyimpan {
        void simpan() throws SibisaException;
    }

    private final transient Penyimpan penyimpan;
    private final JPanel isi = new JPanel(new GridBagLayout());
    private final JLabel labelGalat = new JLabel(" ");
    private int baris = 0;
    private boolean disimpan = false;

    public DialogForm(Window induk, String judul, Penyimpan penyimpan) {
        super(induk, judul, ModalityType.APPLICATION_MODAL);
        this.penyimpan = penyimpan;
        susunTampilan(judul);
    }

    private void susunTampilan(String judul) {
        JLabel kepala = new JLabel(judul);
        kepala.setFont(Tema.FONT_JUDUL.deriveFont(18f));
        kepala.setForeground(Tema.PUTIH);
        kepala.setOpaque(true);
        kepala.setBackground(Tema.HIJAU);
        kepala.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        isi.setBackground(Tema.PUTIH);
        isi.setBorder(BorderFactory.createEmptyBorder(16, 20, 4, 20));

        labelGalat.setForeground(Tema.MERAH);
        labelGalat.setFont(Tema.FONT_TEBAL);
        labelGalat.setBorder(BorderFactory.createEmptyBorder(0, 20, 6, 20));

        JButton tombolSimpan = Tema.tombol("Simpan", Tema.HIJAU);
        JButton tombolBatal = Tema.tombol("Batal", Tema.TEKS_REDUP);
        tombolSimpan.addActionListener(e -> prosesSimpan());
        tombolBatal.addActionListener(e -> dispose());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        bawah.setBackground(Tema.PUTIH);
        bawah.add(tombolBatal);
        bawah.add(tombolSimpan);

        JPanel selatan = new JPanel(new BorderLayout());
        selatan.setBackground(Tema.PUTIH);
        selatan.add(labelGalat, BorderLayout.NORTH);
        selatan.add(bawah, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(kepala, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
        add(selatan, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(tombolSimpan);
    }

    /** Menambah satu baris berisi label di kiri dan komponen isian di kanan. */
    public void tambahBaris(String label, JComponent komponen) {
        GridBagConstraints kiri = new GridBagConstraints();
        kiri.gridx = 0;
        kiri.gridy = baris;
        kiri.anchor = GridBagConstraints.NORTHWEST;
        kiri.insets = new Insets(6, 0, 6, 14);
        JLabel teks = new JLabel(label);
        teks.setFont(Tema.FONT_TEBAL);
        isi.add(teks, kiri);

        GridBagConstraints kanan = new GridBagConstraints();
        kanan.gridx = 1;
        kanan.gridy = baris;
        kanan.weightx = 1;
        kanan.fill = GridBagConstraints.HORIZONTAL;
        kanan.insets = new Insets(6, 0, 6, 0);
        isi.add(komponen, kanan);
        baris++;
    }

    /** Menambah komponen yang memenuhi seluruh lebar formulir. */
    public void tambahPenuh(JComponent komponen) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = baris;
        g.gridwidth = 2;
        g.weightx = 1;
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(6, 0, 6, 0);
        isi.add(komponen, g);
        baris++;
    }

    public void tampilkanGalat(String pesan) {
        labelGalat.setText("<html><body style='width:380px'>" + Tema.htmlAman(pesan) + "</body></html>");
        pack();
    }

    /** Menampilkan dialog; hasilnya true bila data berhasil disimpan. */
    public boolean tampil() {
        pack();
        setMinimumSize(new java.awt.Dimension(460, 0));
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return disimpan;
    }

    private void prosesSimpan() {
        try {
            penyimpan.simpan();
            disimpan = true;
            dispose();
        } catch (SibisaException e) {
            tampilkanGalat(e.getMessage());
        }
    }
}
