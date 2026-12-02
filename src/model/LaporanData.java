package model;

// [Atribusi AI] Dibantu Claude: wadah data laporan; ditinjau mahasiswa.
import java.util.List;

/** Hasil penyusunan laporan: siap ditampilkan di tabel maupun diekspor ke berkas. */
public record LaporanData(String judul, String periode, String[] kolom,
                          List<String[]> baris, List<String> ringkasan) { }
