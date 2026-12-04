package model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class ArsipPO {

    private static final Path FILE = Path.of("data", "purchase_order.txt");
    private static final DateTimeFormatter FORMAT_ID = DateTimeFormatter.ofPattern("yyyyMMdd");

    public static final String[] DAFTAR_PEMASOK = {
        "PT Sumber Pangan Jaya",
        "CV Mitra Sembako Nusantara",
        "PT Tirta Segar Abadi",
        "UD Berkah Makmur",
        "PT Indofood Distribusi",
        "CV Cahaya Boga",
        "PT Sari Roti Sentosa",
        "UD Tani Sejahtera",
        "PT Minyak Kita Utama",
        "CV Gula Manis Indonesia",
        "PT Kopi Nusantara",
        "UD Grosir Jaya Mandiri"
    };

    private final List<PurchaseOrder> daftar = new ArrayList<>();
    private final Path file;

    public ArsipPO() {
        this(FILE);
    }

    public ArsipPO(Path file) {
        this.file = file;
        muat();
    }

    public List<PurchaseOrder> getDaftar() {
        return new ArrayList<>(daftar);
    }

    public synchronized PurchaseOrder buatPO(Barang barang, String pemasok,
            int jumlahOrder, String metodeBayar) {
        if (barang == null) {
            throw new IllegalArgumentException("Pilih barang yang akan dipesan");
        }
        if (pemasok == null || pemasok.trim().isEmpty()) {
            throw new IllegalArgumentException("Pilih pemasok terlebih dahulu");
        }
        if (jumlahOrder <= 0) {
            throw new IllegalArgumentException("Jumlah order minimal 1");
        }

        LocalDateTime sekarang = LocalDateTime.now();
        String nomorPo = String.format("PO-%s-%04d",
                sekarang.format(FORMAT_ID), daftar.size() + 1);
        boolean kredit = "UTANG_DAGANG".equalsIgnoreCase(metodeBayar);
        LocalDate jatuhTempo = kredit
                ? sekarang.toLocalDate().plusDays(30)
                : sekarang.toLocalDate();

        PurchaseOrder po = new PurchaseOrder(
                nomorPo,
                sekarang,
                pemasok.trim(),
                barang.getKodeBarang(),
                barang.getNamaBarang(),
                jumlahOrder,
                barang.getHargaBeli(),
                kredit ? "UTANG_DAGANG" : "TUNAI",
                jatuhTempo,
                "MENUNGGU_PENERIMAAN",
                0,
                0
        );
        daftar.add(po);
        simpan();
        return po;
    }

    public synchronized void terimaPO(PurchaseOrder po, int jumlahBaik,
            int jumlahRusak, Gudang gudang) {
        if (po == null) {
            throw new IllegalArgumentException("Pilih dokumen PO terlebih dahulu");
        }
        if (!"MENUNGGU_PENERIMAAN".equals(po.getStatus())) {
            throw new IllegalStateException("PO ini sudah diproses penerimaannya");
        }
        if (jumlahBaik < 0 || jumlahRusak < 0
                || (jumlahBaik + jumlahRusak) != po.getJumlahOrder()) {
            throw new IllegalArgumentException(
                    "Total baik + rusak harus sama dengan jumlah order (" + po.getJumlahOrder() + ")"
            );
        }

        Barang barang = gudang.cari(po.getKodeBarang());
        if (barang != null && jumlahBaik > 0) {
            barang.tambahStok(jumlahBaik);
            gudang.simpan();
        }

        po.setJumlahBaikDiterima(jumlahBaik);
        po.setJumlahRusakDiterima(jumlahRusak);
        po.setStatus(jumlahRusak > 0 ? "VERIFIKASI_RUSAK" : "SELESAI");
        simpan();
    }

    public synchronized void verifikasiReturPemasok(PurchaseOrder po, boolean pemilik) {
        if (!pemilik) {
            throw new SecurityException("Akses Ditolak: Hanya Pemilik yang dapat memverifikasi retur pemasok");
        }
        if (po == null || !"VERIFIKASI_RUSAK".equals(po.getStatus())) {
            throw new IllegalStateException("Pilih dokumen PO berstatus VERIFIKASI_RUSAK");
        }
        po.setStatus("DIRETUR_PEMASOK");
        simpan();
    }

    private void muat() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String baris : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (baris.isBlank()) continue;
                String[] b = baris.split("\t", -1);
                if (b.length < 12) continue;
                daftar.add(new PurchaseOrder(
                        b[0],
                        LocalDateTime.parse(b[1]),
                        b[2],
                        b[3],
                        b[4],
                        Integer.parseInt(b[5]),
                        Double.parseDouble(b[6]),
                        b[7],
                        LocalDate.parse(b[8]),
                        b[9],
                        Integer.parseInt(b[10]),
                        Integer.parseInt(b[11])
                ));
            }
        } catch (Exception ex) {
            System.err.println("Gagal membaca data PO: " + ex.getMessage());
        }
    }

    public void simpan() {
        StringBuilder sb = new StringBuilder();
        for (PurchaseOrder po : daftar) {
            sb.append(po.getNomorPo()).append('\t')
                    .append(po.getTanggalOrder()).append('\t')
                    .append(bersih(po.getPemasok())).append('\t')
                    .append(po.getKodeBarang()).append('\t')
                    .append(bersih(po.getNamaBarang())).append('\t')
                    .append(po.getJumlahOrder()).append('\t')
                    .append(po.getHargaBeliSatuan()).append('\t')
                    .append(po.getMetodeBayar()).append('\t')
                    .append(po.getJatuhTempo()).append('\t')
                    .append(po.getStatus()).append('\t')
                    .append(po.getJumlahBaikDiterima()).append('\t')
                    .append(po.getJumlahRusakDiterima()).append('\n');
        }
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            System.err.println("Gagal menyimpan data PO: " + ex.getMessage());
        }
    }

    private static String bersih(String teks) {
        if (teks == null) return "";
        return teks.replace("\t", " ").replace("\n", " ").replace("\r", " ");
    }
}
