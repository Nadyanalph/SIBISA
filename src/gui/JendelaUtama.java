package gui;

// [Atribusi AI] Dibantu Claude: jendela utama dengan sidebar, navbar, dan CardLayout; ditinjau mahasiswa.
import basisdata.DAOFactory;
import basisdata.KoneksiDB;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import layanan.PemantauStok;

/** Kerangka aplikasi: sidebar navigasi di kiri, navbar di atas, dan halaman di tengah. */
public class JendelaUtama extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Color WARNA_NAV = new Color(0xCDE8CF);

    private final Map<String, HalamanDasar> halaman = new LinkedHashMap<>();
    private final Map<String, ItemNav> itemNav = new LinkedHashMap<>();
    private final CardLayout susunanKartu = new CardLayout();
    private final JPanel areaKonten = new JPanel(susunanKartu);
    private final JLabel judulHalaman = new JLabel(" ");
    private final JLabel labelStok = new JLabel("Memeriksa stok...");
    private final JLabel banner = new JLabel(" ");
    private final transient PemantauStok pemantau;

    public JendelaUtama() {
        super("SIBISA - Sistem Bank Sampah Digital");
        halaman.put("Dashboard", new HalamanDashboard());
        halaman.put("Data Penyetor", new HalamanPenyetor());
        halaman.put("Jenis Sampah", new HalamanJenisSampah());
        halaman.put("Transaksi Setoran", new HalamanSetoran());
        halaman.put("Stok Sampah", new HalamanStok());
        halaman.put("Saldo dan Penarikan", new HalamanSaldo());
        halaman.put("Mitra Pengolah", new HalamanMitra());
        halaman.put("Pesanan Mitra", new HalamanPesanan());
        halaman.put("Pengiriman", new HalamanPengiriman());
        halaman.put("Laporan", new HalamanLaporan());
        halaman.put("Tentang SIBISA", new HalamanTentang());

        Notifikasi.daftar(banner);
        susunTampilan();
        pemantau = new PemantauStok(DAOFactory.stok(), 30000,
                pesan -> SwingUtilities.invokeLater(() -> labelStok.setText(pesan)));
        pemantau.mulai();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1320, 800);
        setMinimumSize(new Dimension(1050, 660));
        setLocationRelativeTo(null);
        tampilkan("Dashboard");
    }

    private void susunTampilan() {
        for (Map.Entry<String, HalamanDasar> e : halaman.entrySet()) {
            areaKonten.add(e.getValue(), e.getKey());
        }
        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(banner, BorderLayout.NORTH);
        tengah.add(areaKonten, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(buatSidebar(), BorderLayout.WEST);
        add(buatNavbar(), BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Tema.HIJAU_TUA);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(0, 10, 12, 10));

        JLabel merek = new JLabel("SIBISA", new Ikon(Ikon.Jenis.DAUN, 34, Tema.HIJAU_MUDA), SwingConstants.LEFT);
        merek.setFont(Tema.FONT_JUDUL);
        merek.setForeground(Color.WHITE);
        merek.setIconTextGap(12);
        merek.setAlignmentX(LEFT_ALIGNMENT);
        merek.setBorder(BorderFactory.createEmptyBorder(22, 12, 2, 0));
        JLabel sub = new JLabel("Sistem Bank Sampah Digital");
        sub.setFont(Tema.FONT_KECIL);
        sub.setForeground(Tema.HIJAU_MUDA);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        sub.setBorder(BorderFactory.createEmptyBorder(0, 58, 22, 0));
        sidebar.add(merek);
        sidebar.add(sub);

        Ikon.Jenis[] ikon = {Ikon.Jenis.DASHBOARD, Ikon.Jenis.PENYETOR, Ikon.Jenis.DAUN, Ikon.Jenis.SETORAN,
            Ikon.Jenis.STOK, Ikon.Jenis.SALDO, Ikon.Jenis.MITRA, Ikon.Jenis.PESANAN, Ikon.Jenis.PENGIRIMAN,
            Ikon.Jenis.LAPORAN, Ikon.Jenis.TENTANG};
        int i = 0;
        for (String nama : halaman.keySet()) {
            ItemNav item = new ItemNav(nama, ikon[i++]);
            item.addActionListener(e -> tampilkan(nama));
            itemNav.put(nama, item);
            sidebar.add(item);
            sidebar.add(Box.createVerticalStrut(2));
        }
        sidebar.add(Box.createVerticalGlue());
        JLabel versi = new JLabel("Admin  |  Versi 1.0");
        versi.setFont(Tema.FONT_KECIL);
        versi.setForeground(Tema.HIJAU_MUDA);
        versi.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        sidebar.add(versi);
        return sidebar;
    }

    private JPanel buatNavbar() {
        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setBackground(Tema.PUTIH);
        navbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        judulHalaman.setFont(Tema.FONT_TEBAL.deriveFont(16f));
        judulHalaman.setForeground(Tema.HIJAU_TUA);

        labelStok.setFont(Tema.FONT_TEBAL);
        labelStok.setForeground(Tema.AMBER);
        JLabel tanggal = new JLabel(LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"))));
        tanggal.setFont(Tema.FONT_KECIL);
        tanggal.setForeground(Tema.TEKS_REDUP);
        JLabel admin = new JLabel("  Admin  ", new Ikon(Ikon.Jenis.PENYETOR, 18, Tema.HIJAU_TUA), SwingConstants.LEFT);
        admin.setFont(Tema.FONT_TEBAL);
        admin.setForeground(Tema.HIJAU_TUA);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        kanan.setOpaque(false);
        kanan.add(labelStok);
        kanan.add(tanggal);
        kanan.add(admin);
        navbar.add(judulHalaman, BorderLayout.WEST);
        navbar.add(kanan, BorderLayout.EAST);
        return navbar;
    }

    public void tampilkan(String nama) {
        susunanKartu.show(areaKonten, nama);
        judulHalaman.setText(nama);
        itemNav.forEach((kunci, item) -> item.setAktif(kunci.equals(nama)));
        halaman.get(nama).segarkan();
    }

    /** Menguji koneksi MySQL di latar belakang agar masalah langsung terlihat oleh admin. */
    public void ujiKoneksiAwal() {
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return KoneksiDB.getInstance().ujiKoneksi();
            }

            @Override
            protected void done() {
                try {
                    if (!get()) {
                        Notifikasi.gagal("Tidak dapat terhubung ke MySQL. Jalankan MySQL, impor sql/sibisa.sql, "
                                + "dan pastikan pengaturan db.properties benar.");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Notifikasi.gagal("Uji koneksi gagal: " + e.getCause().getMessage());
                }
            }
        }.execute();
    }

    /** Menghentikan thread pemantau stok ketika jendela ditutup. */
    @Override
    public void dispose() {
        pemantau.hentikan();
        super.dispose();
    }

    /** Tombol navigasi sidebar. */
    private static final class ItemNav extends JButton {
        private static final long serialVersionUID = 1L;
        private final Ikon.Jenis jenis;
        private boolean aktif;

        ItemNav(String teks, Ikon.Jenis jenis) {
            super(teks);
            this.jenis = jenis;
            setIcon(new Ikon(jenis, 20, WARNA_NAV));
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(14);
            setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 10));
            setContentAreaFilled(false);
            setOpaque(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setFont(Tema.FONT);
            setForeground(new Color(0xE8F5E9));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        }

        void setAktif(boolean aktif) {
            this.aktif = aktif;
            setFont(aktif ? Tema.FONT_TEBAL : Tema.FONT);
            setForeground(aktif ? Color.WHITE : new Color(0xE8F5E9));
            setIcon(new Ikon(jenis, 20, aktif ? Color.WHITE : WARNA_NAV));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (aktif) {
                g2.setColor(Tema.HIJAU);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Tema.HIJAU_MUDA);
                g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 28));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
