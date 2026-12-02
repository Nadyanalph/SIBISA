# SIBISA - Sistem Bank Sampah Digital

## 1. Deskripsi

SIBISA adalah aplikasi desktop Java 17 (Swing + MySQL) untuk mengelola operasional bank sampah:
pendataan penyetor, penerimaan sampah, stok, saldo dan penarikan dana, sampai penyaluran sampah
kepada mitra pengolah yang mengubahnya menjadi produk baru. Pengguna tunggalnya adalah **Admin**;
tidak ada login, saat dibuka aplikasi langsung menampilkan dashboard.

Proyek mandiri Praktik PBO II (PLMKK308), kategori **Sistem Informasi**, Prodi D-4 TRPL Polmed.

## 2. Fitur

| Modul | Kemampuan |
|---|---|
| Dashboard | 6 kartu statistik, grafik setoran per bulan, grafik komposisi stok, aktivitas terbaru |
| Data Penyetor | CRUD, pencarian, kode otomatis, validasi telepon |
| Jenis Sampah | CRUD kategori, harga beli per kg, satuan, deskripsi; filter kategori |
| Transaksi Setoran | Catat setoran multi-jenis; stok dan saldo bertambah otomatis dalam satu transaksi; detail; pembatalan mengembalikan stok dan saldo |
| Stok Sampah | Stok per jenis, nilai stok, penanda stok menipis; thread pemantau berkala |
| Saldo dan Penarikan | Saldo tiap penyetor; ajukan, setujui, tolak, hapus penarikan (saldo dicek ulang saat disetujui) |
| Mitra Pengolah | CRUD mitra |
| Pesanan Mitra | CRUD, periksa stok, setujui/tolak |
| Pengiriman | Catat pengiriman dari pesanan disetujui (stok berkurang), tandai diterima, batalkan |
| Laporan | 6 laporan, filter periode, ekspor CSV/teks, cetak |
| Tentang SIBISA | Profil, visi, misi, tujuan, proses daur ulang; dapat diedit admin |

Alur data: setoran -> stok dan saldo naik -> mitra memesan -> pesanan disetujui -> pengiriman
(stok turun) -> mitra menerima -> pesanan selesai. Setoran tidak diedit (catatan keuangan);
koreksi dilakukan dengan membatalkan lalu mencatat ulang.

## 3. Cara Menjalankan

Prasyarat: JDK 17, MySQL 8, MySQL Connector/J (berkas jar).

1. Jalankan `sql/sibisa.sql` di MySQL Workbench atau terminal (membuat database, tabel, dan data contoh).
2. Letakkan berkas Connector/J (`mysql-connector-j-x.y.z.jar`) di folder `lib/`.
3. Salin `db.properties.contoh` menjadi `db.properties`, sesuaikan pengguna dan sandi MySQL.
4. Bangun JAR:
   - macOS / Linux: `./bangun.sh`
   - Windows: `bangun.bat`
5. Jalankan: `cd dist` lalu `java -jar SIBISA.jar`
   (letakkan `db.properties` di folder tempat perintah dijalankan).

Di IDE (NetBeans/VS Code): buka folder proyek, tambahkan jar Connector/J ke Libraries,
jadikan `src` sebagai folder sumber dan `test` sebagai folder tes (JUnit 5), jalankan `AplikasiSIBISA`.

## 4. Struktur Paket

```
src/
  AplikasiSIBISA.java   peluncur
  model/      entitas dan aturan domain (Transaksi abstract, BerstatusProses interface)
  eksepsi/    SibisaException + 6 turunan
  basisdata/  KoneksiDB (Singleton), DAOFactory (Factory), antarmuka dan implementasi DAO MySQL
  layanan/    validasi, aturan stok/saldo, rekap keuangan, PemantauStok (thread)
  kontrol/    controller (logika, tanpa Swing)
  ekspor/     FormatEkspor (Strategy): CSV dan teks
  gui/        view Swing (tanpa logika bisnis dan tanpa SQL)
  util/       pemformat angka dan pembuat kode
test/         kasus uji JUnit 5
sql/          skrip database
docs/         class diagram
```

### Pemenuhan 8 syarat teknis (Panduan Proyek Mandiri)

| # | Syarat | Wujud di proyek |
|---|---|---|
| 1 | Abstract class + interface | `Transaksi` (abstract) dengan 4 turunan yang meng-override `jenis`, `keterangan`, `pengaruhSaldo`; interface `BerstatusProses` dipasang hanya pada `PenarikanSaldo`, `PesananMitra`, `Pengiriman` (Setoran tidak berstatus) |
| 2 | Polimorfisme + relasi | `RekapKeuangan` dan `KontrolDashboard` memproses `List<Transaksi>` tanpa percabangan tipe; komposisi `Setoran`-`DetailSetoran`, asosiasi `Setoran`-`Penyetor`, `PesananMitra`-`Mitra`, `Pengiriman`-`PesananMitra`, dst. (lebih dari 5 kelas domain) |
| 3 | Generic + Collection | `CrudDAO<T>`, `ModelTabel<T>`, `HalamanCrud<T>`; `List` dan `Map` bertipe; pengurutan/penyaringan memakai `Comparator` dan lambda di controller |
| 4 | Eksepsi | Induk `SibisaException` + 6 turunan, pesan awam, tanpa catch kosong, aplikasi tetap berjalan setelah masukan salah |
| 5 | Berkas + basis data | MySQL lewat JDBC, pola DAO, `PreparedStatement`; ekspor laporan CSV/teks |
| 6 | GUI + multithreading | Swing, validasi masukan lewat controller, CRUD lewat tampilan; `SwingWorker` untuk pemuatan data, ekspor, cetak; `PemantauStok` memakai `AtomicBoolean`, daemon, dihentikan di `dispose` |
| 7 | MVC + design pattern | paket `model`, `basisdata`, `kontrol`, `gui` terpisah; Singleton (`KoneksiDB`), Factory Method (`DAOFactory`), Strategy (`FormatEkspor`), masing-masing dengan komentar alasan dan dua kemungkinan nyata |
| 8 | Pengujian, dokumentasi, rilis | 23 kasus uji (nilai batas dan keadaan gagal), JavaDoc, README ini, `docs/class-diagram.md`, `bangun.sh`/`bangun.bat` untuk JAR |

## 5. Atribusi AI Generatif

Kerangka seluruh kode awal proyek ini dibuat dengan bantuan Claude (Anthropic): rancangan paket,
kelas model, DAO, controller, tampilan Swing, skrip SQL, dan kasus uji. Setiap berkas memuat komentar
`[Atribusi AI]` di bagian atas. Pemilik proyek **wajib** membaca, memahami, dan dapat menjelaskan
setiap baris, lalu memperbarui komentar atribusi sesuai bagian mana yang benar-benar dibantu AI
dan untuk keperluan apa (aturan Panduan Proyek Mandiri bagian 8). Sebelum demo day, lakukan pula
uji ketahanan tes: rusak satu baris kode model dan pastikan ada tes yang gagal.
