-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 16 Des 2026 pada 11.45
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `sibisa`
--

-- 

CREATE DATABASE IF NOT EXISTS sibisa;
USE sibisa;
--------------------------------------------------------

--
-- Struktur dari tabel `detail_setoran`
--

CREATE TABLE `detail_setoran` (
  `id` int(11) NOT NULL,
  `setoran_id` int(11) NOT NULL,
  `jenis_id` int(11) NOT NULL,
  `berat_kg` decimal(12,2) NOT NULL,
  `harga_per_kg` bigint(20) NOT NULL,
  `subtotal` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `detail_setoran`
--

INSERT INTO `detail_setoran` (`id`, `setoran_id`, `jenis_id`, `berat_kg`, `harga_per_kg`, `subtotal`) VALUES
(1, 1, 1, 10.00, 3500, 35000),
(2, 1, 2, 20.00, 2000, 40000),
(3, 2, 3, 15.00, 2500, 37500),
(4, 2, 5, 4.00, 9000, 36000),
(5, 3, 1, 8.00, 3500, 28000),
(6, 3, 4, 25.00, 1000, 25000),
(7, 4, 2, 30.00, 2000, 60000),
(8, 4, 6, 12.00, 4000, 48000),
(9, 5, 2, 5.00, 2000, 10000),
(10, 5, 4, 9.00, 1000, 9000),
(12, 7, 5, 10.00, 9000, 90000),
(13, 7, 1, 10.00, 3500, 35000);

-- --------------------------------------------------------

--
-- Struktur dari tabel `jenis_sampah`
--

CREATE TABLE `jenis_sampah` (
  `id` int(11) NOT NULL,
  `kode` varchar(12) NOT NULL,
  `nama` varchar(60) NOT NULL,
  `kategori` varchar(20) NOT NULL,
  `harga_per_kg` bigint(20) NOT NULL,
  `satuan` varchar(10) NOT NULL DEFAULT 'kg',
  `deskripsi` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `jenis_sampah`
--

INSERT INTO `jenis_sampah` (`id`, `kode`, `nama`, `kategori`, `harga_per_kg`, `satuan`, `deskripsi`) VALUES
(1, 'JNS-0001', 'Plastik PET', 'Plastik', 3500, 'kg', 'Botol minuman bersih'),
(2, 'JNS-0002', 'Kardus', 'Kertas', 2000, 'kg', 'Kardus bekas kering'),
(3, 'JNS-0003', 'Kertas HVS', 'Kertas', 2500, 'kg', 'Kertas kantor bekas'),
(4, 'JNS-0004', 'Botol Kaca', 'Kaca', 3000, 'kg', 'Botol kaca utuh'),
(5, 'JNS-0005', 'Kaleng Aluminium', 'Logam', 9000, 'kg', 'Kaleng minuman'),
(6, 'JNS-0006', 'Besi Tua', 'Logam', 4000, 'kg', 'Besi dan seng bekas');

-- --------------------------------------------------------

--
-- Struktur dari tabel `mitra`
--

CREATE TABLE `mitra` (
  `id` int(11) NOT NULL,
  `kode` varchar(12) NOT NULL,
  `nama` varchar(80) NOT NULL,
  `alamat` varchar(150) NOT NULL,
  `telepon` varchar(20) NOT NULL,
  `produk_olahan` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `mitra`
--

INSERT INTO `mitra` (`id`, `kode`, `nama`, `alamat`, `telepon`, `produk_olahan`) VALUES
(1, 'MTR-0001', 'CV Plastik Lestari', 'Kawasan Industri Medan', '061555001', 'Biji plastik daur ulang'),
(2, 'MTR-0002', 'UD Karton Makmur', 'Jl. Industri No. 8, Deli Serdang', '061555002', 'Kemasan karton'),
(3, 'MTR-0003', 'Koperasi Kreasi Hijau', 'Jl. Sei Wampu No. 14, Medan', '061555003', 'Kerajinan tangan dan paving block');

-- --------------------------------------------------------

--
-- Struktur dari tabel `penarikan`
--

CREATE TABLE `penarikan` (
  `id` int(11) NOT NULL,
  `nomor` varchar(20) NOT NULL,
  `penyetor_id` int(11) NOT NULL,
  `jumlah` bigint(20) NOT NULL,
  `tanggal` date NOT NULL,
  `status` varchar(12) NOT NULL DEFAULT 'DIAJUKAN',
  `keterangan` varchar(150) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `penarikan`
--

INSERT INTO `penarikan` (`id`, `nomor`, `penyetor_id`, `jumlah`, `tanggal`, `status`, `keterangan`) VALUES
(1, 'TRK-0001', 1, 50000, '2026-11-15', 'DISETUJUI', 'Penarikan tunai'),
(2, 'TRK-0002', 5, 10000, '2026-12-09', 'DISETUJUI', 'tidak ada'),
(3, 'TRK-0003', 1, 20000, '2026-12-13', 'DISETUJUI', '-');

-- --------------------------------------------------------

--
-- Struktur dari tabel `pengiriman`
--

CREATE TABLE `pengiriman` (
  `id` int(11) NOT NULL,
  `nomor` varchar(20) NOT NULL,
  `pesanan_id` int(11) NOT NULL,
  `berat_kg` decimal(12,2) NOT NULL,
  `tanggal` date NOT NULL,
  `status` varchar(12) NOT NULL DEFAULT 'DIKIRIM'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `pengiriman`
--

INSERT INTO `pengiriman` (`id`, `nomor`, `pesanan_id`, `berat_kg`, `tanggal`, `status`) VALUES
(1, 'KRM-0001', 1, 10.00, '2026-11-21', 'DITERIMA'),
(2, 'KRM-0002', 2, 15.00, '2026-12-13', 'DITERIMA'),
(3, 'KRM-0003', 3, 3.00, '2026-12-13', 'DITERIMA'),
(4, 'KRM-0004', 3, 2.00, '2026-12-13', 'DITERIMA'),
(5, 'KRM-0005', 4, 4.00, '2026-12-16', 'DITERIMA'),
(6, 'KRM-0006', 4, 4.00, '2026-12-16', 'DITERIMA'),
(7, 'KRM-0007', 5, 3.00, '2026-12-16', 'DITERIMA'),
(8, 'KRM-0008', 5, 2.00, '2026-12-16', 'DITERIMA'),
(9, 'KRM-0009', 6, 3.00, '2026-12-16', 'DITERIMA'),
(10, 'KRM-0010', 6, 2.00, '2026-12-16', 'DITERIMA'),
(11, 'KRM-0011', 7, 3.00, '2026-12-16', 'DITERIMA'),
(12, 'KRM-0012', 7, 2.00, '2026-12-16', 'DITERIMA');

-- --------------------------------------------------------

--
-- Struktur dari tabel `penyetor`
--

CREATE TABLE `penyetor` (
  `id` int(11) NOT NULL,
  `kode` varchar(12) NOT NULL,
  `nama` varchar(80) NOT NULL,
  `alamat` varchar(150) NOT NULL,
  `telepon` varchar(20) NOT NULL,
  `tanggal_daftar` date NOT NULL,
  `saldo` bigint(20) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `penyetor`
--

INSERT INTO `penyetor` (`id`, `kode`, `nama`, `alamat`, `telepon`, `tanggal_daftar`, `saldo`) VALUES
(1, 'PYT-0001', 'Budi Santoso', 'Jl. Melati No. 5, Medan', '081234567801', '2026-08-15', 58000),
(2, 'PYT-0002', 'Siti Aminah', 'Jl. Kenanga No. 21, Medan', '081234567802', '2026-08-20', 73500),
(3, 'PYT-0003', 'Rudi Hartono', 'Jl. Mawar No. 9, Medan', '081234567803', '2026-09-01', 108000),
(4, 'PYT-0004', 'Dewi Lestari', 'Jl. Anggrek No. 3, Medan', '081234567804', '2026-11-02', 0),
(5, 'PYT-0005', 'Nadya Hakim', 'Jl. Marelan v', '08123456789', '2026-12-09', 134000),
(6, 'PYT-0006', 'Hakim Alfareka', 'Jl. Veteran', '081234567689', '2026-12-13', 0);

-- --------------------------------------------------------

--
-- Struktur dari tabel `pesanan_mitra`
--

CREATE TABLE `pesanan_mitra` (
  `id` int(11) NOT NULL,
  `nomor` varchar(20) NOT NULL,
  `mitra_id` int(11) NOT NULL,
  `jenis_id` int(11) NOT NULL,
  `jumlah_kg` decimal(12,2) NOT NULL,
  `tanggal` date NOT NULL,
  `status` varchar(12) NOT NULL DEFAULT 'DIAJUKAN',
  `catatan` varchar(150) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `pesanan_mitra`
--

INSERT INTO `pesanan_mitra` (`id`, `nomor`, `mitra_id`, `jenis_id`, `jumlah_kg`, `tanggal`, `status`, `catatan`) VALUES
(1, 'PSN-0001', 1, 1, 10.00, '2026-11-18', 'DITERIMA', 'Untuk bahan biji plastik'),
(2, 'PSN-0002', 2, 2, 25.00, '2026-11-25', 'DITERIMA', 'Butuh sebelum akhir bulan'),
(3, 'PSN-0003', 3, 2, 5.00, '2026-12-13', 'DITERIMA', ''),
(4, 'PSN-0004', 1, 1, 8.00, '2026-12-16', 'DITERIMA', '-'),
(5, 'PSN-0005', 3, 5, 5.00, '2026-12-16', 'DITERIMA', '-'),
(6, 'PSN-0006', 2, 2, 5.00, '2026-12-16', 'DITERIMA', '-'),
(7, 'PSN-0007', 1, 1, 5.00, '2026-12-16', 'DITERIMA', '-');

-- --------------------------------------------------------

--
-- Struktur dari tabel `profil`
--

CREATE TABLE `profil` (
  `kunci` varchar(20) NOT NULL,
  `nilai` text NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `profil`
--

INSERT INTO `profil` (`kunci`, `nilai`) VALUES
('alamat', 'Jl. Kenanga No. 12, Medan, Sumatera Utara'),
('misi', '1. Mengajak warga memilah dan menyetorkan sampah.\n2. Memberikan imbalan yang adil dan transparan.\n3. Bermitra dengan pengolah agar sampah menjadi produk baru.'),
('nama', 'Bank Sampah SIBISA'),
('proses', 'Warga menyetor sampah terpilah, petugas menimbang dan mencatat, stok bertambah, mitra memesan, sampah dikirim dan diolah menjadi produk baru.'),
('tujuan', 'Mengurangi timbunan sampah, meningkatkan pendapatan warga, dan menumbuhkan budaya daur ulang.'),
('visi', 'Mewujudkan lingkungan bersih, sehat, dan berkelanjutan melalui pengelolaan sampah yang bernilai ekonomi.');

-- --------------------------------------------------------

--
-- Struktur dari tabel `setoran`
--

CREATE TABLE `setoran` (
  `id` int(11) NOT NULL,
  `nomor` varchar(20) NOT NULL,
  `penyetor_id` int(11) NOT NULL,
  `tanggal` date NOT NULL,
  `total_berat` decimal(12,2) NOT NULL,
  `total_nilai` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `setoran`
--

INSERT INTO `setoran` (`id`, `nomor`, `penyetor_id`, `tanggal`, `total_berat`, `total_nilai`) VALUES
(1, 'STR-0001', 1, '2026-09-10', 30.00, 75000),
(2, 'STR-0002', 2, '2026-10-05', 19.00, 73500),
(3, 'STR-0003', 1, '2026-11-12', 33.00, 53000),
(4, 'STR-0004', 3, '2026-11-20', 42.00, 108000),
(5, 'STR-0005', 5, '2026-12-09', 14.00, 19000),
(7, 'STR-0006', 5, '2026-12-16', 20.00, 125000);

-- --------------------------------------------------------

--
-- Struktur dari tabel `stok_sampah`
--

CREATE TABLE `stok_sampah` (
  `jenis_id` int(11) NOT NULL,
  `jumlah_kg` decimal(12,2) NOT NULL DEFAULT 0.00
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `stok_sampah`
--

INSERT INTO `stok_sampah` (`jenis_id`, `jumlah_kg`) VALUES
(1, 5.00),
(2, 30.00),
(3, 15.00),
(4, 34.00),
(5, 9.00),
(6, 12.00);

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `detail_setoran`
--
ALTER TABLE `detail_setoran`
  ADD PRIMARY KEY (`id`),
  ADD KEY `setoran_id` (`setoran_id`),
  ADD KEY `jenis_id` (`jenis_id`);

--
-- Indeks untuk tabel `jenis_sampah`
--
ALTER TABLE `jenis_sampah`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `kode` (`kode`);

--
-- Indeks untuk tabel `mitra`
--
ALTER TABLE `mitra`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `kode` (`kode`);

--
-- Indeks untuk tabel `penarikan`
--
ALTER TABLE `penarikan`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nomor` (`nomor`),
  ADD KEY `penyetor_id` (`penyetor_id`);

--
-- Indeks untuk tabel `pengiriman`
--
ALTER TABLE `pengiriman`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nomor` (`nomor`),
  ADD KEY `pesanan_id` (`pesanan_id`);

--
-- Indeks untuk tabel `penyetor`
--
ALTER TABLE `penyetor`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `kode` (`kode`);

--
-- Indeks untuk tabel `pesanan_mitra`
--
ALTER TABLE `pesanan_mitra`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nomor` (`nomor`),
  ADD KEY `mitra_id` (`mitra_id`),
  ADD KEY `jenis_id` (`jenis_id`);

--
-- Indeks untuk tabel `profil`
--
ALTER TABLE `profil`
  ADD PRIMARY KEY (`kunci`);

--
-- Indeks untuk tabel `setoran`
--
ALTER TABLE `setoran`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nomor` (`nomor`),
  ADD KEY `penyetor_id` (`penyetor_id`);

--
-- Indeks untuk tabel `stok_sampah`
--
ALTER TABLE `stok_sampah`
  ADD PRIMARY KEY (`jenis_id`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `detail_setoran`
--
ALTER TABLE `detail_setoran`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT untuk tabel `jenis_sampah`
--
ALTER TABLE `jenis_sampah`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT untuk tabel `mitra`
--
ALTER TABLE `mitra`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT untuk tabel `penarikan`
--
ALTER TABLE `penarikan`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT untuk tabel `pengiriman`
--
ALTER TABLE `pengiriman`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT untuk tabel `penyetor`
--
ALTER TABLE `penyetor`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT untuk tabel `pesanan_mitra`
--
ALTER TABLE `pesanan_mitra`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT untuk tabel `setoran`
--
ALTER TABLE `setoran`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `detail_setoran`
--
ALTER TABLE `detail_setoran`
  ADD CONSTRAINT `detail_setoran_ibfk_1` FOREIGN KEY (`setoran_id`) REFERENCES `setoran` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `detail_setoran_ibfk_2` FOREIGN KEY (`jenis_id`) REFERENCES `jenis_sampah` (`id`);

--
-- Ketidakleluasaan untuk tabel `penarikan`
--
ALTER TABLE `penarikan`
  ADD CONSTRAINT `penarikan_ibfk_1` FOREIGN KEY (`penyetor_id`) REFERENCES `penyetor` (`id`);

--
-- Ketidakleluasaan untuk tabel `pengiriman`
--
ALTER TABLE `pengiriman`
  ADD CONSTRAINT `pengiriman_ibfk_1` FOREIGN KEY (`pesanan_id`) REFERENCES `pesanan_mitra` (`id`);

--
-- Ketidakleluasaan untuk tabel `pesanan_mitra`
--
ALTER TABLE `pesanan_mitra`
  ADD CONSTRAINT `pesanan_mitra_ibfk_1` FOREIGN KEY (`mitra_id`) REFERENCES `mitra` (`id`),
  ADD CONSTRAINT `pesanan_mitra_ibfk_2` FOREIGN KEY (`jenis_id`) REFERENCES `jenis_sampah` (`id`);

--
-- Ketidakleluasaan untuk tabel `setoran`
--
ALTER TABLE `setoran`
  ADD CONSTRAINT `setoran_ibfk_1` FOREIGN KEY (`penyetor_id`) REFERENCES `penyetor` (`id`);

--
-- Ketidakleluasaan untuk tabel `stok_sampah`
--
ALTER TABLE `stok_sampah`
  ADD CONSTRAINT `stok_sampah_ibfk_1` FOREIGN KEY (`jenis_id`) REFERENCES `jenis_sampah` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
