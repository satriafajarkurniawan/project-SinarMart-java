package model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;


public final class Struk {

    private static final DateTimeFormatter FORMAT_WAKTU
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String GARIS
            = "----------------------------------";

    private Struk() {
    }

    public static String buat(Transaksi transaksi, String namaKasir) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh kosong");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("        TOKO SINAR MART\n");
        sb.append("   Jl. Mawar No. 12, Kota Contoh\n");
        sb.append(GARIS).append('\n');
        sb.append(String.format("No   : %s%n", transaksi.getIdTransaksi()));
        sb.append(String.format("Tgl  : %s%n",
                transaksi.getWaktu().format(FORMAT_WAKTU)));
        sb.append(String.format("Kasir: %s%n", namaKasir));
        sb.append(GARIS).append('\n');

        for (DetailTransaksi detail : transaksi.getDaftarBarang()) {
            Barang barang = detail.getBarang();
            String nama = barang.getNamaBarang();
            if (nama.length() > 16) {
                nama = nama.substring(0, 16);
            }

            sb.append(String.format(
                    "%-16s %2d x %8s %9s%n",
                    nama,
                    detail.getJumlah(),
                    uang(barang.getHargaJual()),
                    uang(detail.getSubtotal())
            ));
        }

        sb.append(GARIS).append('\n');
        sb.append(baris("Subtotal", uang(transaksi.hitungSubtotal())));
        if (transaksi.hitungDiskon() > 0) {
            sb.append(baris("Diskon 5%", "-" + uang(transaksi.getDiskon())));
        }
        sb.append(baris("TOTAL", uang(transaksi.hitungTotal())));
        sb.append(baris(metode(transaksi.getMetodePembayaran()),
                uang(transaksi.getJumlahDibayar())));
        sb.append(baris("Kembali", uang(transaksi.getKembalian())));
        sb.append(GARIS).append('\n');
        sb.append("  Terima kasih, selamat belanja\n");

        return sb.toString();
    }

    public static void simpan(Transaksi transaksi, String namaKasir, Path tujuan)
            throws IOException {
        if (tujuan.getParent() != null) {
            Files.createDirectories(tujuan.getParent());
        }
        Files.writeString(tujuan, buat(transaksi, namaKasir), StandardCharsets.UTF_8);
    }

    private static String baris(String label, String nilai) {
        return String.format("%-24s %12s%n", label, nilai);
    }

    private static String metode(String metode) {
        if (metode == null) {
            return "-";
        }
        switch (metode.toLowerCase()) {
            case "tunai":
                return "Tunai";
            case "qris":
                return "QRIS";
            default:
                return "Transfer";
        }
    }

    private static String uang(double nilai) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        nf.setMinimumFractionDigits(0);
        return nf.format(nilai);
    }
}
