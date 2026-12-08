package gui;

// [Atribusi AI] Dibantu Claude: halaman Tentang SIBISA yang dapat diedit admin; ditinjau mahasiswa.
import eksepsi.SibisaException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import kontrol.KontrolProfil;

public class HalamanTentang extends HalamanDasar {
    private static final long serialVersionUID = 1L;

    private final transient KontrolProfil kontrol = new KontrolProfil();
    private final Map<String, JTextArea> isian = new LinkedHashMap<>();
    private final JLabel labelNama = new JLabel("Bank Sampah SIBISA");

    public HalamanTentang() {
        setLayout(new BorderLayout());
        JPanel isi = new JPanel(new GridBagLayout());
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        int baris = 0;
        isi.add(spanduk(), batas(baris++));
        isi.add(new PanelAlur(), batas(baris++));
        for (Map.Entry<String, String> kolom : KontrolProfil.KOLOM.entrySet()) {
            JLabel label = new JLabel(kolom.getValue());
            label.setFont(Tema.FONT_TEBAL);
            label.setForeground(Tema.HIJAU_TUA);
            isi.add(label, batas(baris++));
            JTextArea area = new JTextArea(barisUntuk(kolom.getKey()), 40);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setFont(Tema.FONT);
            area.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            JScrollPane gulir = new JScrollPane(area);
            gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
            isian.put(kolom.getKey(), area);
            isi.add(gulir, batas(baris++));
        }
        JButton simpan = Tema.tombol("Simpan Perubahan", Tema.HIJAU);
        simpan.addActionListener(e -> simpanProfil());
        JPanel panelSimpan = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelSimpan.setOpaque(false);
        panelSimpan.add(simpan);
        isi.add(panelSimpan, batas(baris));

        JScrollPane luar = new JScrollPane(isi);
        luar.setBorder(null);
        luar.getVerticalScrollBar().setUnitIncrement(16);
        luar.getViewport().setBackground(Tema.LATAR);
        add(luar, BorderLayout.CENTER);
    }

    private int barisUntuk(String kunci) {
        return switch (kunci) {
            case "nama", "alamat" -> 1;
            case "misi" -> 4;
            case "proses" -> 3;
            default -> 2;
        };
    }

    private GridBagConstraints batas(int baris) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = baris;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 0, 6, 0);
        return g;
    }

    private JPanel spanduk() {
        JPanel p = new JPanel(new BorderLayout(16, 0)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, Tema.HIJAU_TUA, getWidth(), getHeight(), Tema.HIJAU));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        p.setPreferredSize(new Dimension(0, 110));
        JLabel logo = new JLabel(new Ikon(Ikon.Jenis.DAUN, 54, Tema.HIJAU_MUDA));
        labelNama.setFont(Tema.FONT_JUDUL.deriveFont(26f));
        labelNama.setForeground(Color.WHITE);
        JLabel sub = new JLabel("SIBISA - Sistem Bank Sampah Digital");
        sub.setForeground(Tema.HIJAU_MUDA);
        sub.setFont(Tema.FONT);
        JPanel teks = new JPanel(new BorderLayout());
        teks.setOpaque(false);
        teks.add(labelNama, BorderLayout.CENTER);
        teks.add(sub, BorderLayout.SOUTH);
        p.add(logo, BorderLayout.WEST);
        p.add(teks, BorderLayout.CENTER);
        return p;
    }

    @Override public String judul() { return "Tentang SIBISA"; }

    @Override
    public void segarkan() {
        new SwingWorker<Map<String, String>, Void>() {
            @Override
            protected Map<String, String> doInBackground() throws Exception {
                return kontrol.muat();
            }

            @Override
            protected void done() {
                try {
                    isiForm(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable sebab = e.getCause() != null ? e.getCause() : e;
                    Notifikasi.gagal(sebab.getMessage());
                }
            }
        }.execute();
    }

    private void isiForm(Map<String, String> data) {
        for (Map.Entry<String, JTextArea> e : isian.entrySet()) {
            e.getValue().setText(data.getOrDefault(e.getKey(), ""));
            e.getValue().setCaretPosition(0);
        }
        String nama = data.getOrDefault("nama", "");
        labelNama.setText(nama.isBlank() ? "Bank Sampah SIBISA" : nama);
    }

    private void simpanProfil() {
        Map<String, String> isi = new LinkedHashMap<>();
        isian.forEach((kunci, area) -> isi.put(kunci, area.getText()));
        try {
            kontrol.simpan(isi);
            Notifikasi.sukses("Profil bank sampah berhasil disimpan.");
            segarkan();
        } catch (SibisaException e) {
            Notifikasi.gagal(e.getMessage());
        }
    }
}
