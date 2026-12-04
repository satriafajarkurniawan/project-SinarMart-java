package model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class ArsipPenerimaan {

    private static final Path FILE = Path.of("data", "penerimaan.txt");
    private static final DateTimeFormatter FORMAT_ID
            = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final List<PenerimaanBarang> daftar = new ArrayList<>();
    private final Path file;

    public ArsipPenerimaan() {
        this(FILE);
    }

    public ArsipPenerimaan(Path file) {
        this.file = file;
        muat();
    }

    public PenerimaanBarang catat(Barang barang, int totalDiterima,
            int jumlahRusak, String supplier, String noFaktur, Gudang gudang) {

        if (barang == null) {
            throw new IllegalArgumentException("Barang harus dipilih");
        }
        if (totalDiterima <= 0) {
            throw new IllegalArgumentException("Jumlah diterima minimal 1");
        }
        if (jumlahRusak < 0 || jumlahRusak > totalDiterima) {
            throw new IllegalArgumentException(
                    "Jumlah rusak tidak boleh negatif atau melebihi jumlah diterima"
            );
        }
        if (supplier == null || supplier.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pemasok harus diisi");
        }

        int baik = totalDiterima - jumlahRusak;
        barang.tambahStok(baik);
        gudang.simpan();

        LocalDateTime sekarang = LocalDateTime.now();
        PenerimaanBarang penerimaan = new PenerimaanBarang(
                "TRM-" + sekarang.format(FORMAT_ID)
                + "-" + String.format("%03d", daftar.size() + 1),
                barang.getKodeBarang(),
                barang.getNamaBarang(),
                baik,
                jumlahRusak,
                supplier.trim(),
                noFaktur == null ? "" : noFaktur.trim(),
                sekarang
        );

        daftar.add(penerimaan);
        simpan();
        return penerimaan;
    }

    public List<PenerimaanBarang> getDaftar() {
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
                if (b.length < 8) {
                    continue;
                }
                daftar.add(new PenerimaanBarang(
                        b[0], b[1], b[2],
                        Integer.parseInt(b[3]),
                        Integer.parseInt(b[4]),
                        b[5], b[6],
                        LocalDateTime.parse(b[7])
                ));
            }
        } catch (IOException | NumberFormatException
                | java.time.format.DateTimeParseException ex) {
            System.err.println("Gagal membaca data penerimaan: " + ex.getMessage());
        }
    }

    private void simpan() {
        StringBuilder sb = new StringBuilder();
        for (PenerimaanBarang p : daftar) {
            sb.append(p.getIdPenerimaan()).append('\t')
                    .append(p.getKodeBarang()).append('\t')
                    .append(bersih(p.getNamaBarang())).append('\t')
                    .append(p.getJumlahBaik()).append('\t')
                    .append(p.getJumlahRusak()).append('\t')
                    .append(bersih(p.getSupplier())).append('\t')
                    .append(bersih(p.getNoFaktur())).append('\t')
                    .append(p.getWaktu()).append('\n');
        }

        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            System.err.println("Gagal menyimpan data penerimaan: " + ex.getMessage());
        }
    }

    private static String bersih(String teks) {
        if (teks == null) {
            return "";
        }
        return teks.replace("\t", " ").replace("\n", " ").replace("\r", " ");
    }
}
