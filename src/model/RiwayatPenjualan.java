package model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class RiwayatPenjualan {

    private static final Path FILE = Path.of("data", "penjualan.txt");

    private final List<Catatan> daftar = new ArrayList<>();
    private final Path file;

    public RiwayatPenjualan() {
        this(FILE);
    }

    public RiwayatPenjualan(Path file) {
        this.file = file;
        muat();
    }

    public void tambah(Transaksi transaksi) {
        if (transaksi == null || !transaksi.isLunas()) {
            throw new IllegalArgumentException("Hanya transaksi lunas yang diarsipkan");
        }
        if (cari(transaksi.getIdTransaksi()) != null) {
            return;
        }

        Catatan catatan = new Catatan(
                transaksi.getIdTransaksi(),
                transaksi.getWaktu(),
                transaksi.hitungTotal(),
                transaksi.getDiskon(),
                transaksi.getMetodePembayaran()
        );

        for (DetailTransaksi detail : transaksi.getDaftarBarang()) {
            Barang barang = detail.getBarang();
            catatan.tambahItem(new Item(
                    barang.getKodeBarang(),
                    barang.getNamaBarang(),
                    detail.getJumlah(),
                    barang.getHargaJual(),
                    barang.getHargaBeli()
            ));
        }

        daftar.add(catatan);
        simpan();
    }

    public List<Catatan> getDaftar() {
        return new ArrayList<>(daftar);
    }

    public Catatan cari(String idTransaksi) {
        for (Catatan catatan : daftar) {
            if (catatan.getIdTransaksi().equalsIgnoreCase(idTransaksi)) {
                return catatan;
            }
        }
        return null;
    }

    private void muat() {
        if (!Files.exists(file)) {
            return;
        }

        Map<String, Catatan> peta = new LinkedHashMap<>();

        try {
            for (String baris : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (baris.isBlank()) {
                    continue;
                }

                String[] bagian = baris.split("\t", -1);
                if (bagian[0].equals("T") && bagian.length >= 6) {
                    Catatan catatan = new Catatan(
                            bagian[1],
                            LocalDateTime.parse(bagian[2]),
                            Double.parseDouble(bagian[3]),
                            Double.parseDouble(bagian[4]),
                            bagian[5]
                    );
                    peta.put(catatan.getIdTransaksi(), catatan);
                    daftar.add(catatan);
                } else if (bagian[0].equals("I") && bagian.length >= 7) {
                    Catatan catatan = peta.get(bagian[1]);
                    if (catatan != null) {
                        catatan.tambahItem(new Item(
                                bagian[2],
                                bagian[3],
                                Integer.parseInt(bagian[4]),
                                Double.parseDouble(bagian[5]),
                                Double.parseDouble(bagian[6])
                        ));
                    }
                }
            }
        } catch (IOException | NumberFormatException
                | java.time.format.DateTimeParseException ex) {
            System.err.println("Gagal membaca arsip penjualan: " + ex.getMessage());
        }
    }

    private void simpan() {
        StringBuilder sb = new StringBuilder();
        for (Catatan catatan : daftar) {
            sb.append("T\t").append(catatan.getIdTransaksi()).append('\t')
                    .append(catatan.getWaktu()).append('\t')
                    .append(catatan.getTotal()).append('\t')
                    .append(catatan.getDiskon()).append('\t')
                    .append(bersih(catatan.getMetode())).append('\n');

            for (Item item : catatan.getItems()) {
                sb.append("I\t").append(catatan.getIdTransaksi()).append('\t')
                        .append(bersih(item.getKodeBarang())).append('\t')
                        .append(bersih(item.getNamaBarang())).append('\t')
                        .append(item.getJumlah()).append('\t')
                        .append(item.getHargaJual()).append('\t')
                        .append(item.getHargaBeli()).append('\n');
            }
        }

        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            System.err.println("Gagal menyimpan arsip penjualan: " + ex.getMessage());
        }
    }

    private static String bersih(String teks) {
        if (teks == null) {
            return "";
        }
        return teks.replace("\t", " ").replace("\n", " ").replace("\r", " ");
    }

    public static class Catatan {

        private final String idTransaksi;
        private final LocalDateTime waktu;
        private final double total;
        private final double diskon;
        private final String metode;
        private final List<Item> items = new ArrayList<>();

        public Catatan(String idTransaksi, LocalDateTime waktu,
                double total, double diskon, String metode) {
            this.idTransaksi = idTransaksi;
            this.waktu = waktu;
            this.total = total;
            this.diskon = diskon;
            this.metode = metode;
        }

        public void tambahItem(Item item) {
            items.add(item);
        }

        public String getIdTransaksi() {
            return idTransaksi;
        }

        public LocalDateTime getWaktu() {
            return waktu;
        }

        public double getTotal() {
            return total;
        }

        public double getDiskon() {
            return diskon;
        }

        public String getMetode() {
            return metode;
        }

        public List<Item> getItems() {
            return new ArrayList<>(items);
        }

        @Override
        public String toString() {
            return idTransaksi + " - " + total;
        }
    }

    public static class Item {

        private final String kodeBarang;
        private final String namaBarang;
        private final int jumlah;
        private final double hargaJual;
        private final double hargaBeli;

        public Item(String kodeBarang, String namaBarang,
                int jumlah, double hargaJual, double hargaBeli) {
            this.kodeBarang = kodeBarang;
            this.namaBarang = namaBarang;
            this.jumlah = jumlah;
            this.hargaJual = hargaJual;
            this.hargaBeli = hargaBeli;
        }

        public String getKodeBarang() {
            return kodeBarang;
        }

        public String getNamaBarang() {
            return namaBarang;
        }

        public int getJumlah() {
            return jumlah;
        }

        public double getHargaJual() {
            return hargaJual;
        }

        public double getHargaBeli() {
            return hargaBeli;
        }

        public double getSubtotal() {
            return hargaJual * jumlah;
        }

        public double getLaba() {
            return (hargaJual - hargaBeli) * jumlah;
        }
    }
}
