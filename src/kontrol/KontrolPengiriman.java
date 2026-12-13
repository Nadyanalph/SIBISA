package kontrol;

// [Atribusi AI] Dibantu Claude: controller pengiriman dengan transaksi stok; ditinjau mahasiswa.
import basisdata.DAOFactory;
import basisdata.KoneksiDB;
import basisdata.PengirimanDAO;
import basisdata.PesananDAO;
import basisdata.StokDAO;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import eksepsi.SibisaException;
import java.time.LocalDate;
import java.util.List;
import layanan.PemeriksaStok;
import layanan.ValidatorInput;
import model.Pengiriman;
import model.PesananMitra;
import model.StatusProses;
import util.Format;
import util.PembuatKode;

/** Pengiriman mengurangi stok; pembatalan mengembalikannya; penerimaan menutup pesanan. */
public class KontrolPengiriman {
    private final PengirimanDAO dao;
    private final PesananDAO pesananDao;
    private final StokDAO stokDao;

    public KontrolPengiriman() { this(DAOFactory.pengiriman(), DAOFactory.pesanan(), DAOFactory.stok()); }

    public KontrolPengiriman(PengirimanDAO dao, PesananDAO pesananDao, StokDAO stokDao) {
        this.dao = dao;
        this.pesananDao = pesananDao;
        this.stokDao = stokDao;
    }

    public List<Pengiriman> semua() throws KesalahanBasisDataException { return dao.semua(); }

    /** Pesanan yang masih memiliki sisa berat untuk dikirim. */
    public List<PesananMitra> pesananSiapKirim() throws KesalahanBasisDataException {
        List<PesananMitra> hasil = new java.util.ArrayList<>();

        for (PesananMitra p : pesananDao.semua()) {
            if (p.getStatus() == StatusProses.DISETUJUI
                    && sisaPesanan(p) > 0.000001) {
                hasil.add(p);
            }
        }

        return hasil;
    }
    
    /** Menghitung total berat yang sudah dikirim untuk satu pesanan. */
    public double totalTerkirim(int pesananId) throws KesalahanBasisDataException {
        return dao.semua().stream()
                .filter(k -> k.getPesanan().getId() == pesananId)
                .mapToDouble(Pengiriman::getBeratKg)
                .sum();
    }

    /** Menghitung sisa berat pesanan yang belum dikirim. */
    public double sisaPesanan(PesananMitra pesanan) throws KesalahanBasisDataException {
        return Math.max(0, pesanan.getJumlahKg() - totalTerkirim(pesanan.getId()));
    }

    public Pengiriman kirim(PesananMitra pesanan, String beratTeks, String tanggalTeks) throws SibisaException {
        PesananMitra dipilih = ValidatorInput.wajibPilih("Pesanan", pesanan);
        double berat = ValidatorInput.beratPositif("Berat kirim", beratTeks);
        LocalDate tanggal = ValidatorInput.tanggal("Tanggal kirim", tanggalTeks);

        PesananMitra terkini = pesananDao.cariId(dipilih.getId()).orElseThrow(
                () -> new DataTidakValidException("Pesanan", "Data pesanan sudah tidak ada."));

        if (terkini.getStatus() != StatusProses.DISETUJUI) {
            throw new DataTidakValidException("Pesanan",
                    "Hanya pesanan berstatus Disetujui yang dapat dikirim.");
        }

        double sisa = sisaPesanan(terkini);

        if (sisa <= 0.000001) {
            throw new DataTidakValidException("Pesanan", "Seluruh pesanan sudah dikirim.");
        }

        if (berat > sisa + 0.000001) {
            throw new DataTidakValidException("Berat kirim",
                    "Berat kirim melebihi sisa pesanan (" + Format.kg(sisa) + ").");
        }

        List<String> nomorAda = dao.semua().stream()
                .map(Pengiriman::getNomor).toList();

        Pengiriman k = new Pengiriman(0, PembuatKode.berikut("KRM-", nomorAda),
                tanggal, terkini, berat, StatusProses.DIKIRIM);

        int jenisId = terkini.getJenisSampah().getId();

        KoneksiDB.getInstance().jalankanTransaksi(() -> {
            PemeriksaStok.pastikanCukup(
                    terkini.getJenisSampah().getNama(), stokDao.jumlah(jenisId), berat);

            stokDao.ubahJumlah(jenisId, -berat);
            dao.simpan(k);

            double totalBaru = totalTerkirim(terkini.getId());

            if (totalBaru >= terkini.getJumlahKg() - 0.000001) {
                terkini.setStatus(StatusProses.DIKIRIM);
                pesananDao.perbarui(terkini);
            }
        });

        return k;
    }


    public void tandaiDiterima(Pengiriman k) throws SibisaException {
        Pengiriman terkini = ambil(k);

        if (terkini.getStatus() != StatusProses.DIKIRIM) {
            throw new DataTidakValidException("Status",
                    "Pengiriman " + terkini.getNomor() + " sudah berstatus "
                    + terkini.labelStatus() + ".");
        }

        KoneksiDB.getInstance().jalankanTransaksi(() -> {
            terkini.setStatus(StatusProses.DITERIMA);
            dao.perbarui(terkini);

            List<Pengiriman> semuaKirim = dao.semua();

            boolean semuaDiterima = true;

            for (Pengiriman item : semuaKirim) {
                if (item.getPesanan().getId() == terkini.getPesanan().getId()
                        && item.getStatus() != StatusProses.DITERIMA) {
                    semuaDiterima = false;
                    break;
                }
            }

            if (semuaDiterima) {
                terkini.getPesanan().setStatus(StatusProses.DITERIMA);
                pesananDao.perbarui(terkini.getPesanan());
            }
        });
    }

    /** Membatalkan pengiriman yang belum diterima dan mengembalikan stok. */
    public void hapus(Pengiriman k) throws SibisaException {
        Pengiriman terkini = ambil(k);

        if (terkini.getStatus() != StatusProses.DIKIRIM) {
            throw new DataTidakValidException("Status",
                    "Pengiriman yang sudah diterima mitra tidak dapat dihapus.");
        }

        KoneksiDB.getInstance().jalankanTransaksi(() -> {
            int jenisId = terkini.getPesanan().getJenisSampah().getId();

            // Mengembalikan stok sesuai berat pengiriman yang dibatalkan.
            stokDao.ubahJumlah(jenisId, terkini.getBeratKg());

            // Menghapus catatan pengiriman.
            dao.hapus(terkini.getId());

            // Memeriksa kembali total pengiriman yang masih tercatat.
            double total = totalTerkirim(terkini.getPesanan().getId());

            // Jika masih ada sisa pesanan, status kembali Disetujui.
            if (total < terkini.getPesanan().getJumlahKg() - 0.000001) {
                terkini.getPesanan().setStatus(StatusProses.DISETUJUI);
            } else {
                terkini.getPesanan().setStatus(StatusProses.DIKIRIM);
            }

            pesananDao.perbarui(terkini.getPesanan());
        });
    }

    private Pengiriman ambil(Pengiriman k) throws SibisaException {
        return dao.cariId(k.getId()).orElseThrow(
                () -> new DataTidakValidException("Pengiriman", "Data pengiriman sudah tidak ada."));
    }
}
