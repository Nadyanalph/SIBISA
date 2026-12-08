package gui;

// [Atribusi AI] Dibantu Claude: halaman dashboard kartu statistik dan grafik; ditinjau mahasiswa.
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import kontrol.KontrolDashboard;
import kontrol.RingkasanDashboard;
import util.Format;

public class HalamanDashboard extends HalamanDasar {
    private static final long serialVersionUID = 1L;

    private final transient KontrolDashboard kontrol = new KontrolDashboard();
    private final KartuStatistik kartuPenyetor = new KartuStatistik("Penyetor Terdaftar", Ikon.Jenis.PENYETOR, Tema.HIJAU);
    private final KartuStatistik kartuSampah = new KartuStatistik("Sampah Terkumpul", Ikon.Jenis.DAUN, new java.awt.Color(0x00897B));
    private final KartuStatistik kartuSetoran = new KartuStatistik("Transaksi Setoran", Ikon.Jenis.SETORAN, Tema.BIRU);
    private final KartuStatistik kartuStok = new KartuStatistik("Total Stok Sampah", Ikon.Jenis.STOK, Tema.AMBER);
    private final KartuStatistik kartuSaldo = new KartuStatistik("Total Saldo Penyetor", Ikon.Jenis.SALDO, new java.awt.Color(0x558B2F));
    private final KartuStatistik kartuPesanan = new KartuStatistik("Pesanan dari Mitra", Ikon.Jenis.PESANAN, new java.awt.Color(0x6A1B9A));
    private final GrafikBatang grafikSetoran = new GrafikBatang("Statistik Setoran", "Berat sampah disetor per bulan (kg)");
    private final GrafikDonat grafikStok = new GrafikDonat("Komposisi Stok per Jenis");
    private final JPanel panelAktivitas = new JPanel(new GridLayout(0, 1, 0, 4));

    public HalamanDashboard() {
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        JPanel judul = new JPanel(new BorderLayout());
        judul.setOpaque(false);
        judul.add(Tema.judul("Dashboard"), BorderLayout.NORTH);
        judul.add(Tema.redup("Selamat datang, Admin. Berikut ringkasan operasional bank sampah."), BorderLayout.SOUTH);

        JPanel kartu = new JPanel(new GridLayout(2, 3, 16, 16));
        kartu.setOpaque(false);
        for (KartuStatistik k : new KartuStatistik[]{kartuPenyetor, kartuSampah, kartuSetoran,
            kartuStok, kartuSaldo, kartuPesanan}) {
            kartu.add(k);
        }
        kartu.setPreferredSize(new Dimension(0, 216));

        JPanel grafik = new JPanel(new GridLayout(1, 2, 16, 0));
        grafik.setOpaque(false);
        grafik.add(grafikSetoran);
        grafik.add(grafikStok);

        JPanel aktivitas = Tema.kartu();
        aktivitas.setLayout(new BorderLayout(0, 6));
        aktivitas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.GARIS), BorderFactory.createEmptyBorder(12, 18, 12, 18)));
        JLabel judulAktivitas = new JLabel("Aktivitas Terbaru");
        judulAktivitas.setFont(Tema.FONT_TEBAL);
        judulAktivitas.setForeground(Tema.HIJAU_TUA);
        panelAktivitas.setOpaque(false);
        aktivitas.add(judulAktivitas, BorderLayout.NORTH);
        aktivitas.add(panelAktivitas, BorderLayout.CENTER);
        aktivitas.setPreferredSize(new Dimension(0, 175));

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        isi.add(kartu, BorderLayout.NORTH);
        isi.add(grafik, BorderLayout.CENTER);
        isi.add(aktivitas, BorderLayout.SOUTH);

        add(judul, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
    }

    @Override public String judul() { return "Dashboard"; }

    @Override
    public void segarkan() {
        new SwingWorker<RingkasanDashboard, Void>() {
            @Override
            protected RingkasanDashboard doInBackground() throws Exception {
                return kontrol.ringkasan();
            }

            @Override
            protected void done() {
                try {
                    tampilkan(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable sebab = e.getCause() != null ? e.getCause() : e;
                    Notifikasi.gagal(sebab.getMessage());
                }
            }
        }.execute();
    }

    /** Mengisi seluruh kartu dan grafik dari satu ringkasan. */
    public void tampilkan(RingkasanDashboard r) {
        kartuPenyetor.setNilai(String.valueOf(r.totalPenyetor()), "warga terdaftar");
        kartuSampah.setNilai(Format.angka(r.totalSampahKg()), "kg sejak awal pencatatan");
        kartuSetoran.setNilai(String.valueOf(r.totalSetoran()), "transaksi setoran");
        kartuStok.setNilai(Format.angka(r.totalStokKg()), "kg tersedia di gudang");
        kartuSaldo.setNilai(Format.rupiah(r.totalSaldo()), "belum ditarik penyetor");
        kartuPesanan.setNilai(String.valueOf(r.totalPesanan()), r.pesananMenunggu() + " menunggu keputusan");
        grafikSetoran.setData(r.setoranPerBulan());
        grafikStok.setData(r.stokPerJenis());
        panelAktivitas.removeAll();
        if (r.aktivitas().isEmpty()) {
            panelAktivitas.add(Tema.redup("Belum ada aktivitas."));
        }
        for (String baris : r.aktivitas()) {
            JLabel l = new JLabel(baris);
            l.setFont(Tema.FONT_KECIL);
            panelAktivitas.add(l);
        }
        panelAktivitas.revalidate();
        panelAktivitas.repaint();
    }
}
