# Class Diagram SIBISA

Dapat ditampilkan oleh GitHub (Mermaid). Ekspor menjadi gambar sebelum demo day bila diperlukan.

```mermaid
classDiagram
    class BerstatusProses {
        <<interface>>
        +getStatus() StatusProses
        +sudahFinal() boolean
        +labelStatus() String
    }
    class Transaksi {
        <<abstract>>
        #id int
        #nomor String
        #tanggal LocalDate
        +jenis()* String
        +keterangan()* String
        +pengaruhSaldo()* long
        +ringkasan() String
    }
    class Setoran {
        +tambahDetail()
        +totalBerat() double
        +totalNilai() long
    }
    class DetailSetoran {
        -beratKg double
        -hargaPerKg long
        +subtotal() long
    }
    class PenarikanSaldo
    class PesananMitra
    class Pengiriman
    class Penyetor {
        -saldo long
    }
    class JenisSampah {
        -hargaPerKg long
    }
    class StokSampah {
        -jumlahKg double
        +menipis() boolean
    }
    class Mitra

    Transaksi <|-- Setoran
    Transaksi <|-- PenarikanSaldo
    Transaksi <|-- PesananMitra
    Transaksi <|-- Pengiriman
    BerstatusProses <|.. PenarikanSaldo
    BerstatusProses <|.. PesananMitra
    BerstatusProses <|.. Pengiriman

    Setoran "1" *-- "1..*" DetailSetoran : komposisi
    Setoran --> Penyetor : asosiasi
    DetailSetoran --> JenisSampah
    PenarikanSaldo --> Penyetor
    PesananMitra --> Mitra
    PesananMitra --> JenisSampah
    Pengiriman --> PesananMitra
    StokSampah --> JenisSampah

    class CrudDAO~T~ {
        <<interface>>
    }
    class KoneksiDB {
        <<singleton>>
        +jalankanTransaksi()
    }
    class DAOFactory
    class FormatEkspor {
        <<interface>>
    }
    class EksporCSV
    class EksporTeks
    CrudDAO <|.. PenyetorDAO
    FormatEkspor <|.. EksporCSV
    FormatEkspor <|.. EksporTeks
    DAOFactory ..> CrudDAO : menghasilkan
```

## Lapisan

`gui` (View) -> `kontrol` (Controller) -> `basisdata` (DAO) -> MySQL. View tidak mengenal DAO atau SQL;
controller tidak mengenal komponen Swing; `model` dan `eksepsi` dipakai semua lapisan.
