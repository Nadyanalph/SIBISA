package model;

// [Atribusi AI] Dibantu Claude: enum status proses; ditinjau mahasiswa.
/** Status yang dipakai bersama oleh penarikan, pesanan, dan pengiriman. */
public enum StatusProses {
    DIAJUKAN("Menunggu"),
    DISETUJUI("Disetujui"),
    DITOLAK("Ditolak"),
    DIKIRIM("Dikirim"),
    DITERIMA("Diterima");

    private final String label;

    StatusProses(String label) { this.label = label; }

    public String getLabel() { return label; }
}
