package model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ReturService {

    private static final Path FILE = Path.of("data", "retur.txt");
    private static final DateTimeFormatter FORMAT_ID
            = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final List<ReturBarang> daftar = new ArrayList<>();
    private final Path file;

    public ReturService() {
        this(FILE);
    }

    public ReturService(Path file) {
        this.file = file;
        muat();
    }

    /**
     * Kasir memvalidasi struk sah & batas maksimal 2 hari, lalu mengajukan retur ke antrean pemilik.
     */
    public ReturBarang ajukanRetur(RiwayatPenjualan.Catatan catatan,
            RiwayatPenjualan.Item item, int jumlah, boolean layakJual) {
        if (catatan == null || item == null) {
            throw new IllegalArgumentException("Struk transaksi dan barang retur harus dipilih");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah retur minimal 1");
        }

        LocalDateTime batas = catatan.getWaktu().plusDays(2);
        if (LocalDateTime.now().isAfter(batas)) {
            throw new IllegalArgumentException(
                    "Retur melewati batas 2 hari. Batas akhir: "
                    + batas.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
            );
        }

        int sudah = jumlahSudahRetur(catatan.getIdTransaksi(), item.getKodeBarang());
        int sisa = item.getJumlah() - sudah;
        if (jumlah > sisa) {
            throw new IllegalArgumentException(
                    "Jumlah retur melebihi sisa yang bisa diretur (" + sisa + ")"
            );
        }

        LocalDateTime sekarang = LocalDateTime.now();
        ReturBarang retur = new ReturBarang(
                "RET-" + sekarang.format(FORMAT_ID)
                + "-" + String.format("%03d", daftar.size() + 1),
                catatan.getIdTransaksi(),
                item.getKodeBarang(),
                item.getNamaBarang(),
                jumlah,
                layakJual,
                item.getHargaJual() * jumlah,
                item.getHargaBeli() * jumlah,
                sekarang,
                "MENUNGGU_PERSETUJUAN"
        );

        daftar.add(retur);
        simpan();
        return retur;
    }

    /**
     * Pemilik mengotorisasi retur yang diajukan kasir.
     */
    public void setujuiRetur(ReturBarang retur, boolean pemilik, Gudang gudang) {
        if (!pemilik) {
            throw new SecurityException("Akses Ditolak: Otorisasi retur hanya untuk Pemilik");
        }
        if (retur == null || !"MENUNGGU_PERSETUJUAN".equals(retur.getStatusPersetujuan())) {
            throw new IllegalStateException("Pilih pengajuan retur yang menunggu persetujuan");
        }

        Barang barang = gudang.cari(retur.getKodeBarang());
        if (barang == null) {
            throw new IllegalArgumentException(
                    "Barang " + retur.getKodeBarang() + " tidak ditemukan di gudang"
            );
        }

        if (retur.isLayakJual()) {
            barang.tambahStok(retur.getJumlah());
            gudang.simpan();
        }

        retur.setStatusPersetujuan("DISETUJUI");
        simpan();
    }

    public void tolakRetur(ReturBarang retur, boolean pemilik) {
        if (!pemilik) {
            throw new SecurityException("Akses Ditolak: Otorisasi retur hanya untuk Pemilik");
        }
        if (retur == null || !"MENUNGGU_PERSETUJUAN".equals(retur.getStatusPersetujuan())) {
            throw new IllegalStateException("Pilih pengajuan retur yang menunggu persetujuan");
        }
        retur.setStatusPersetujuan("DITOLAK");
        simpan();
    }

    /**
     * Pemrosesan langsung oleh Pemilik (kompatibel dengan alur sebelumnya).
     */
    public ReturBarang proses(RiwayatPenjualan.Catatan catatan,
            RiwayatPenjualan.Item item, int jumlah,
            boolean layakJual, Gudang gudang) {
        ReturBarang retur = ajukanRetur(catatan, item, jumlah, layakJual);
        setujuiRetur(retur, true, gudang);
        return retur;
    }

    public int jumlahSudahRetur(String idTransaksi, String kodeBarang) {
        int jumlah = 0;
        for (ReturBarang retur : daftar) {
            if (!"DITOLAK".equals(retur.getStatusPersetujuan())
                    && retur.getIdTransaksi().equalsIgnoreCase(idTransaksi)
                    && retur.getKodeBarang().equalsIgnoreCase(kodeBarang)) {
                jumlah += retur.getJumlah();
            }
        }
        return jumlah;
    }

    public List<ReturBarang> getDaftar() {
        return new ArrayList<>(daftar);
    }

    private void muat() {
        if (!Files.exists(file)) {
            return;
        }

        try {
            for (String baris : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (baris.isBlank()) {
                    continue;
                }
                String[] b = baris.split("\t", -1);
                if (b.length < 10) {
                    continue;
                }
                String status = b.length >= 11 ? b[10] : "DISETUJUI";
                daftar.add(new ReturBarang(
                        b[0], b[1], b[2], b[3],
                        Integer.parseInt(b[4]),
                        Boolean.parseBoolean(b[5]),
                        Double.parseDouble(b[6]),
                        Double.parseDouble(b[7]),
                        LocalDateTime.parse(b[8]),
                        status
                ));
            }
        } catch (IOException | NumberFormatException
                | java.time.format.DateTimeParseException ex) {
            System.err.println("Gagal membaca data retur: " + ex.getMessage());
        }
    }

    private void simpan() {
        StringBuilder sb = new StringBuilder();
        for (ReturBarang retur : daftar) {
            sb.append(retur.getIdRetur()).append('\t')
                    .append(retur.getIdTransaksi()).append('\t')
                    .append(retur.getKodeBarang()).append('\t')
                    .append(bersih(retur.getNamaBarang())).append('\t')
                    .append(retur.getJumlah()).append('\t')
                    .append(retur.isLayakJual()).append('\t')
                    .append(retur.getNominal()).append('\t')
                    .append(retur.getModal()).append('\t')
                    .append(retur.getWaktu()).append('\t')
                    .append(retur.getKondisi()).append('\t')
                    .append(retur.getStatusPersetujuan()).append('\n');
        }

        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            System.err.println("Gagal menyimpan data retur: " + ex.getMessage());
        }
    }

    private static String bersih(String teks) {
        if (teks == null) {
            return "";
        }
        return teks.replace("\t", " ").replace("\n", " ").replace("\r", " ");
    }
}
