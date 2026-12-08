
import java.util.*;

public class UjiKoleksi {

    public static void main(String[] args) {

        // Menentukan jumlah data yang akan digunakan dalam pengujian.
        int jumlah = 100000;

        // ArrayList menyimpan data secara berurutan dan dapat memiliki duplikat.
        List<String> daftar = new ArrayList<>();

        // HashSet menyimpan data tanpa duplikasi dan tidak menjamin urutan.
        Set<String> himpunan = new HashSet<>();

        // LinkedHashSet menyimpan data tanpa duplikasi dan mempertahankan urutan.
        Set<String> urutan = new LinkedHashSet<>();

        // HashMap menyimpan data dalam pasangan key dan value.
        Map<String, String> peta = new HashMap<>();

        // Memasukkan 100.000 data kode sampah ke setiap koleksi.
        for (int i = 0; i < jumlah; i++) {

            daftar.add("SP-" + i);
            himpunan.add("SP-" + i);
            urutan.add("SP-" + i);

            // Kode sampah menjadi key dan nama sampah menjadi value.
            peta.put("SP-" + i, "Jenis Sampah " + i);
        }

        // Data terakhir yang akan dicari.
        String dicari = "SP-" + (jumlah - 1);

        // Mengukur waktu pencarian pada ArrayList.
        long mulai = System.nanoTime();
        daftar.contains(dicari);
        long waktuList = System.nanoTime() - mulai;

        // Mengukur waktu pencarian pada HashSet.
        mulai = System.nanoTime();
        himpunan.contains(dicari);
        long waktuSet = System.nanoTime() - mulai;

        // Menampilkan hasil pengujian.
        System.out.println("ArrayList : " + waktuList + " nanodetik");
        System.out.println("HashSet : " + waktuSet + " nanodetik");

        // Menampilkan jumlah data dalam LinkedHashSet.
        System.out.println("LinkedHashSet: " + urutan.size());

        // Menampilkan jumlah pasangan data dalam HashMap.
        System.out.println("HashMap: " + peta.size());

        // Mengambil nama sampah berdasarkan kode.
        System.out.println(
                "Isi HashMap SP-99999: " + peta.get("SP-99999"));
    }
}

// Hasil pengujian:
// Keempat jenis koleksi berhasil digunakan untuk menyimpan data.
// ArrayList dan HashSet dapat digunakan untuk pencarian data.
// LinkedHashSet menyimpan data tanpa duplikasi dan mempertahankan urutan.
// HashMap menyimpan data dalam bentuk pasangan key dan value.
//
// AI Contribution:
// AI membantu menjelaskan penggunaan List, Set, dan Map,
// serta pengukuran waktu pencarian menggunakan System.nanoTime().
