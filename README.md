# SIBISA - Sistem Bank Sampah Digital

## 1. Deskripsi

SIBISA adalah aplikasi desktop berbasis Java 17 (Swing + MySQL) untuk mengelola operasional bank sampah. Aplikasi ini mencakup pendataan penyetor, penerimaan sampah, pengelolaan stok, saldo dan penarikan dana, hingga penyaluran sampah kepada mitra pengolah untuk didaur ulang menjadi produk baru.

Pengguna aplikasi adalah **Admin**. Aplikasi tidak menggunakan fitur login dan langsung menampilkan dashboard saat dijalankan.

Proyek mandiri Praktik PBO II (PLMKK308), kategori **Sistem Informasi**, Program Studi D-4 Teknologi Rekayasa Perangkat Lunak, Politeknik Negeri Medan.

## 2. Fitur

| Modul | Kemampuan |
|---|---|
| Dashboard | 6 kartu statistik, grafik setoran per bulan, grafik komposisi stok, dan aktivitas terbaru |
| Data Penyetor | CRUD, pencarian, kode otomatis, dan validasi telepon |
| Jenis Sampah | CRUD kategori, harga beli per kg, satuan, deskripsi, dan filter kategori |
| Transaksi Setoran | Mencatat setoran multi-jenis; stok dan saldo bertambah otomatis dalam satu transaksi; melihat detail dan membatalkan setoran |
| Stok Sampah | Stok per jenis, nilai stok, penanda stok menipis, dan thread pemantau berkala |
| Saldo dan Penarikan | Saldo setiap penyetor; mengajukan, menyetujui, menolak, dan menghapus penarikan |
| Mitra Pengolah | CRUD data mitra |
| Pesanan Mitra | CRUD pesanan, pemeriksaan stok, serta persetujuan atau penolakan pesanan |
| Pengiriman | Mencatat pengiriman dari pesanan yang disetujui, mengurangi stok, menandai penerimaan, dan membatalkan pengiriman |
| Laporan | 6 laporan, filter periode, ekspor CSV/teks, dan cetak |
| Tentang SIBISA | Profil, visi, misi, tujuan, dan proses daur ulang yang dapat diedit admin |

**Alur data:** Setoran menambah stok dan saldo. Mitra kemudian membuat pesanan, pesanan disetujui, sampah dikirim, lalu mitra menerima pengiriman hingga pesanan selesai.

Setoran tidak diedit karena merupakan catatan keuangan. Jika terjadi kesalahan, setoran dibatalkan lalu dicatat ulang.

## 3. Cara Menjalankan

### Prasyarat

- JDK 17
- MySQL
- MySQL Connector/J
- Apache NetBeans atau IDE Java lainnya

### Persiapan database dan konfigurasi

1. Jalankan file `sql/sibisa.sql` melalui MySQL Workbench atau terminal untuk membuat database, tabel, dan data contoh.
2. Pastikan MySQL Connector/J tersedia di folder `libs/` dan sudah terdaftar pada Libraries proyek.
3. Salin file `db.properties.contoh` menjadi `db.properties`.
4. Sesuaikan nilai `pengguna` dan `sandi` dengan konfigurasi MySQL di komputer masing-masing.

### Menjalankan melalui NetBeans

1. Buka proyek SIBISA di NetBeans.
2. Pastikan konfigurasi database sudah benar.
3. Jalankan kelas utama `AplikasiSIBISA.java` menggunakan Run Project.

### Menjalankan aplikasi melalui JAR

Setelah proses build berhasil, file aplikasi tersedia di `dist/SIBISA.jar`, sedangkan library pendukung berada di `dist/lib/`.

Jalankan perintah berikut melalui Command Prompt dari folder utama proyek:

```bat
java -jar dist/SIBISA.jar
```

Pastikan file `db.properties` tersedia di folder utama proyek dan konfigurasi database sudah sesuai.

### Build dan pengujian

Pada Windows, buka Command Prompt di folder utama proyek, kemudian jalankan:

```bat
bangun.bat
```

Pada Linux/macOS, jalankan:

```bash
./bangun.sh
```

Kedua skrip digunakan untuk menjalankan proses `clean` dan pengujian JUnit 5.

Pengujian terakhir berhasil menjalankan **26 test tanpa kegagalan**.

Untuk membangun JAR melalui NetBeans, klik kanan proyek SIBISA, kemudian pilih **Clean and Build**. Hasil JAR akan dibuat di folder `dist/`.

## 4. Struktur Paket

```text
SIBISA/
├── src/
│   ├── AplikasiSIBISA.java
│   ├── model/       entitas dan aturan domain
│   ├── eksepsi/     SibisaException dan 6 turunannya
│   ├── basisdata/   KoneksiDB, DAOFactory, dan implementasi DAO
│   ├── layanan/     validasi, aturan stok/saldo, rekap keuangan
│   ├── kontrol/     controller dan logika aplikasi
│   ├── ekspor/      FormatEkspor: CSV dan teks
│   ├── gui/         tampilan aplikasi berbasis Swing
│   └── util/        pemformat angka dan pembuat kode
├── test/            kasus uji JUnit 5
├── libs/            MySQL Connector/J dan JUnit 5
├── sql/             skrip database
├── docs/            dokumentasi dan class diagram
├── db.properties.contoh
├── build.xml
├── bangun.bat
├── bangun.sh
└── README.md
```

### Pemenuhan 8 Syarat Teknis

| No. | Syarat | Penerapan dalam Proyek |
|---|---|---|
| 1 | Abstract class dan interface | `Transaksi` sebagai abstract class dengan 4 turunan yang meng-override `jenis`, `keterangan`, dan `pengaruhSaldo`. Interface `BerstatusProses` diterapkan pada `PenarikanSaldo`, `PesananMitra`, dan `Pengiriman`. |
| 2 | Polimorfisme dan relasi | `RekapKeuangan` dan `KontrolDashboard` memproses `List<Transaksi>` tanpa percabangan tipe. Terdapat komposisi dan asosiasi antarkelas domain. |
| 3 | Generic dan Collection | Menggunakan `CrudDAO<T>`, `ModelTabel<T>`, `HalamanCrud<T>`, `List`, `Map`, `Comparator`, dan lambda. |
| 4 | Eksepsi | Menggunakan `SibisaException` dan 6 kelas turunannya, pesan kesalahan yang mudah dipahami, serta penanganan kesalahan tanpa catch kosong. |
| 5 | Berkas dan basis data | MySQL melalui JDBC, pola DAO, `PreparedStatement`, serta ekspor laporan ke CSV dan teks. |
| 6 | GUI dan multithreading | Swing, `SwingWorker` untuk pemuatan data, ekspor, dan cetak, serta `PemantauStok` untuk pemantauan stok berkala. |
| 7 | MVC dan design pattern | Pemisahan paket `model`, `basisdata`, `kontrol`, dan `gui`; menggunakan Singleton (`KoneksiDB`), Factory Method (`DAOFactory`), dan Strategy (`FormatEkspor`). |
| 8 | Pengujian dan dokumentasi | 26 kasus uji JUnit 5, JavaDoc, README, `docs/class-diagram.md`, serta skrip `bangun.bat` dan `bangun.sh`. |

## 5. Atribusi AI Generatif

Kerangka kode awal proyek ini dibuat dengan bantuan AI generatif, yaitu Claude (Anthropic). Bantuan tersebut mencakup rancangan paket, kelas model, DAO, controller, tampilan Swing, skrip SQL, dan kasus uji.

Berkas yang menggunakan bantuan AI dilengkapi komentar atribusi pada bagian yang relevan. Pemilik proyek bertanggung jawab membaca, memahami, dan mampu menjelaskan kode yang digunakan, serta memperbarui komentar atribusi sesuai bagian yang benar-benar dibantu AI dan tujuan penggunaannya.

Pengujian juga perlu dilakukan untuk memastikan kasus uji dapat mendeteksi kesalahan pada kode, bukan hanya menghasilkan status berhasil.