# Class Diagram SIBISA

Class diagram berikut menggambarkan struktur kelas dan hubungan antarbagian pada aplikasi SIBISA.

## 1. Diagram Model

```mermaid
classDiagram
    class Transaksi {
        <<abstract>>
    }

    class Setoran
    class PenarikanSaldo
    class PesananMitra
    class Pengiriman

    Transaksi <|-- Setoran
    Transaksi <|-- PenarikanSaldo
    Transaksi <|-- PesananMitra
    Transaksi <|-- Pengiriman

    class BerstatusProses {
        <<interface>>
    }

    class StatusProses {
        <<enumeration>>
    }

    BerstatusProses <|.. PenarikanSaldo
    BerstatusProses <|.. PesananMitra
    BerstatusProses <|.. Pengiriman

    PenarikanSaldo --> StatusProses
    PesananMitra --> StatusProses
    Pengiriman --> StatusProses

    class JenisSampah
    class SampahKertas
    class SampahLogam
    class SampahPlastik

    JenisSampah <|-- SampahKertas
    JenisSampah <|-- SampahLogam
    JenisSampah <|-- SampahPlastik

    class Penyetor
    class Mitra
    class DetailSetoran
    class StokSampah

    Setoran --> Penyetor
    Setoran *-- DetailSetoran
    DetailSetoran --> JenisSampah
    StokSampah --> JenisSampah
    PenarikanSaldo --> Penyetor
    PesananMitra --> Mitra
    PesananMitra --> JenisSampah
    Pengiriman --> PesananMitra
```

## 2. Diagram Arsitektur

```mermaid
classDiagram
    class CrudDAO {
        <<interface>>
        +simpan(objek)
        +perbarui(objek)
        +hapus(id)
        +cariId(id)
        +semua()
    }

    class PenyetorDAO
    class JenisSampahDAO
    class MitraDAO
    class PenarikanDAO
    class PesananDAO
    class PengirimanDAO

    CrudDAO <|-- PenyetorDAO
    CrudDAO <|-- JenisSampahDAO
    CrudDAO <|-- MitraDAO
    CrudDAO <|-- PenarikanDAO
    CrudDAO <|-- PesananDAO
    CrudDAO <|-- PengirimanDAO

    class SetoranDAO {
        <<interface>>
    }
    class StokDAO {
        <<interface>>
    }
    class ProfilDAO {
        <<interface>>
    }

    class DAODasar {
        <<abstract>>
    }

    class PenyetorDAOMySQL
    class JenisSampahDAOMySQL
    class MitraDAOMySQL
    class PenarikanDAOMySQL
    class PesananDAOMySQL
    class PengirimanDAOMySQL
    class SetoranDAOMySQL
    class StokDAOMySQL
    class ProfilDAOMySQL

    DAODasar <|-- PenyetorDAOMySQL
    DAODasar <|-- JenisSampahDAOMySQL
    DAODasar <|-- MitraDAOMySQL
    DAODasar <|-- PenarikanDAOMySQL
    DAODasar <|-- PesananDAOMySQL
    DAODasar <|-- PengirimanDAOMySQL
    DAODasar <|-- SetoranDAOMySQL
    DAODasar <|-- StokDAOMySQL
    DAODasar <|-- ProfilDAOMySQL

    PenyetorDAO <|.. PenyetorDAOMySQL
    JenisSampahDAO <|.. JenisSampahDAOMySQL
    MitraDAO <|.. MitraDAOMySQL
    PenarikanDAO <|.. PenarikanDAOMySQL
    PesananDAO <|.. PesananDAOMySQL
    PengirimanDAO <|.. PengirimanDAOMySQL
    SetoranDAO <|.. SetoranDAOMySQL
    StokDAO <|.. StokDAOMySQL
    ProfilDAO <|.. ProfilDAOMySQL

    class DAOFactory {
        <<factory>>
    }

    DAOFactory ..> PenyetorDAOMySQL
    DAOFactory ..> JenisSampahDAOMySQL
    DAOFactory ..> MitraDAOMySQL
    DAOFactory ..> PenarikanDAOMySQL
    DAOFactory ..> PesananDAOMySQL
    DAOFactory ..> PengirimanDAOMySQL
    DAOFactory ..> SetoranDAOMySQL
    DAOFactory ..> StokDAOMySQL
    DAOFactory ..> ProfilDAOMySQL

    class KoneksiDB
    DAODasar ..> KoneksiDB

    class KontrolDashboard
    class KontrolJenisSampah
    class KontrolLaporan
    class KontrolMitra
    class KontrolPengiriman
    class KontrolPenyetor
    class KontrolPesanan
    class KontrolProfil
    class KontrolSaldo
    class KontrolSetoran
    class KontrolStok

    KontrolDashboard ..> DAOFactory
    KontrolJenisSampah ..> DAOFactory
    KontrolLaporan ..> DAOFactory
    KontrolMitra ..> DAOFactory
    KontrolPengiriman ..> DAOFactory
    KontrolPenyetor ..> DAOFactory
    KontrolPesanan ..> DAOFactory
    KontrolProfil ..> DAOFactory
    KontrolSaldo ..> DAOFactory
    KontrolSetoran ..> DAOFactory
    KontrolStok ..> DAOFactory

    class FormatEkspor {
        <<interface>>
    }

    class EksporCSV
    class EksporTeks

    FormatEkspor <|.. EksporCSV
    FormatEkspor <|.. EksporTeks
```

## 3. Keterangan

- **Inheritance:** hubungan pewarisan antara kelas induk dan kelas turunannya.
- **Interface:** aturan method yang harus diterapkan oleh kelas implementasi.
- **Composition:** hubungan ketika suatu objek menjadi bagian dari objek lain.
- **Association:** hubungan antara dua kelas.
- **Dependency:** hubungan ketika suatu kelas menggunakan kelas lainnya.

Diagram ini berfokus pada struktur utama aplikasi SIBISA, mulai dari model data, pengelolaan database, controller, hingga fitur ekspor laporan.