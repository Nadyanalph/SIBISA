package kontrol;

// [Atribusi AI] Dibantu Claude: controller profil bank sampah; ditinjau mahasiswa.
import basisdata.DAOFactory;
import basisdata.KoneksiDB;
import basisdata.ProfilDAO;
import eksepsi.KesalahanBasisDataException;
import eksepsi.SibisaException;
import java.util.LinkedHashMap;
import java.util.Map;
import layanan.ValidatorInput;

/** Konten halaman Tentang SIBISA yang dapat dikelola admin. */
public class KontrolProfil {
    /** Kunci profil beserta labelnya, dalam urutan tampil. */
    public static final Map<String, String> KOLOM = new LinkedHashMap<>();

    static {
        KOLOM.put("nama", "Nama bank sampah");
        KOLOM.put("alamat", "Alamat");
        KOLOM.put("visi", "Visi");
        KOLOM.put("misi", "Misi");
        KOLOM.put("tujuan", "Tujuan");
        KOLOM.put("proses", "Proses pengelolaan sampah menjadi produk baru");
    }

    private final ProfilDAO dao;

    public KontrolProfil() { this(DAOFactory.profil()); }

    public KontrolProfil(ProfilDAO dao) { this.dao = dao; }

    /** Seluruh kolom profil; kolom yang belum tersimpan berisi teks kosong. */
    public Map<String, String> muat() throws KesalahanBasisDataException {
        Map<String, String> tersimpan = dao.semua();
        Map<String, String> hasil = new LinkedHashMap<>();
        for (String kunci : KOLOM.keySet()) {
            hasil.put(kunci, tersimpan.getOrDefault(kunci, ""));
        }
        return hasil;
    }

    public void simpan(Map<String, String> isi) throws SibisaException {
        Map<String, String> bersih = new LinkedHashMap<>();
        for (Map.Entry<String, String> kolom : KOLOM.entrySet()) {
            bersih.put(kolom.getKey(), ValidatorInput.wajibIsi(kolom.getValue(), isi.get(kolom.getKey()), 2000));
        }
        KoneksiDB.getInstance().jalankanTransaksi(() -> {
            for (Map.Entry<String, String> e : bersih.entrySet()) {
                dao.simpan(e.getKey(), e.getValue());
            }
        });
    }
}
