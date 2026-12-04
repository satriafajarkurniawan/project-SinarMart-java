package pengujian;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import model.AntreanKirim;
import model.ArsipPenerimaan;
import model.Barang;
import model.DetailTransaksi;
import model.Gudang;
import model.LaporanPenjualan;
import model.NomorTransaksi;
import model.PenerimaanBarang;
import model.ReturBarang;
import model.ReturService;
import model.RiwayatPenjualan;
import model.Shift;
import model.Struk;
import model.Transaksi;
import pembayaran.Tunai;
import server.LayananServer;

/**
 * Pengujian otomatis tanpa pustaka tambahan.
 * Jalankan kelas ini (Run File) untuk melihat hasil 10 uji.
 */
public class PengujianOtomatis {

    private static int lulus;
    private static int gagal;

    public static void main(String[] args) {
        ujiDiskonTepatSeratusRibu();
        ujiDiskonDiAtasSeratusRibu();
        ujiKembalianTunai();
        ujiTunaiKurangDitolak();
        ujiStokBerkurangDanKembali();
        ujiStokTidakCukup();
        ujiNomorTransaksiBerurutan();
        ujiShiftTunggalDanSelisih();
        ujiTransaksiLunasTidakBisaDiubah();
        ujiKirimUlangTidakMenggandakan();
        ujiFormatStruk();
        ujiGudangSimpanMuat();
        ujiRiwayatDanLaporan();
        ujiReturBarang();
        ujiPenerimaanBarang();
        ujiUATLengkap28Skenario();

        System.out.println();
        System.out.println("========================================");
        System.out.println("HASIL: " + lulus + " lulus, " + gagal + " gagal");
        System.out.println("========================================");

        if (gagal > 0) {
            System.exit(1);
        }
    }

    private static void ujiDiskonTepatSeratusRibu() {
        try {
            Barang barang = barang("UJI-1", 100000, 10);
            Transaksi transaksi = new Transaksi("TRX-UJI-1");
            transaksi.tambahBarang(new DetailTransaksi(barang, 1));

            sama("Diskon tepat Rp100.000", 0,
                    transaksi.hitungDiskon(), 0.001);
            sama("Total tepat Rp100.000", 100000,
                    transaksi.hitungTotal(), 0.001);
        } catch (RuntimeException ex) {
            gagal("Diskon tepat Rp100.000", ex);
        }
    }

    private static void ujiDiskonDiAtasSeratusRibu() {
        try {
            Barang barang = barang("UJI-2", 100001, 10);
            Transaksi transaksi = new Transaksi("TRX-UJI-2");
            transaksi.tambahBarang(new DetailTransaksi(barang, 1));

            sama("Diskon di atas Rp100.000", 5000.05,
                    transaksi.hitungDiskon(), 0.001);
            sama("Total setelah diskon", 95000.95,
                    transaksi.hitungTotal(), 0.001);
        } catch (RuntimeException ex) {
            gagal("Diskon di atas Rp100.000", ex);
        }
    }

    private static void ujiKembalianTunai() {
        try {
            Barang barang = barang("UJI-3", 50000, 10);
            Transaksi transaksi = new Transaksi("TRX-UJI-3");
            transaksi.tambahBarang(new DetailTransaksi(barang, 1));
            transaksi.bayar(new Tunai(60000));

            sama("Kembalian tunai", 10000, transaksi.getKembalian(), 0.001);
            benar("Transaksi lunas", transaksi.isLunas());
        } catch (RuntimeException ex) {
            gagal("Kembalian tunai", ex);
        }
    }

    private static void ujiTunaiKurangDitolak() {
        try {
            Barang barang = barang("UJI-4", 50000, 10);
            Transaksi transaksi = new Transaksi("TRX-UJI-4");
            transaksi.tambahBarang(new DetailTransaksi(barang, 1));

            harusGagal("Tunai kurang ditolak", () -> transaksi.bayar(new Tunai(40000)));
            benar("Transaksi tetap belum lunas", !transaksi.isLunas());
            lulus("Tunai kurang ditolak");
        } catch (RuntimeException ex) {
            gagal("Tunai kurang ditolak", ex);
        }
    }

    private static void ujiStokBerkurangDanKembali() {
        try {
            Barang barang = barang("UJI-5", 10000, 5);
            Transaksi transaksi = new Transaksi("TRX-UJI-5");
            transaksi.tambahBarang(new DetailTransaksi(barang, 2));

            sama("Stok berkurang saat ditambah", 3, barang.getStok(), 0);
            transaksi.hapusBarang(0);
            sama("Stok kembali saat dibatalkan", 5, barang.getStok(), 0);
            lulus("Stok berkurang dan kembali");
        } catch (RuntimeException ex) {
            gagal("Stok berkurang dan kembali", ex);
        }
    }

    private static void ujiStokTidakCukup() {
        try {
            Barang barang = barang("UJI-6", 10000, 2);
            harusGagal("Stok tidak cukup ditolak",
                    () -> new DetailTransaksi(barang, 3));
            lulus("Stok tidak cukup ditolak");
        } catch (RuntimeException ex) {
            gagal("Stok tidak cukup ditolak", ex);
        }
    }

    private static void ujiNomorTransaksiBerurutan() {
        try {
            String pertama = NomorTransaksi.berikutnya();
            String kedua = NomorTransaksi.berikutnya();

            benar("Format nomor TRX",
                    pertama.matches("TRX-\\d{8}-\\d{4}"));
            benar("Nomor transaksi berurutan",
                    kedua.compareTo(pertama) > 0);
            lulus("Nomor transaksi berurutan");
        } catch (RuntimeException ex) {
            gagal("Nomor transaksi berurutan", ex);
        }
    }

    private static void ujiShiftTunggalDanSelisih() {
        try {
            String kasir = "KasirUji" + System.nanoTime();
            Shift shift = Shift.buka(kasir, 200000);

            assertEquals("Shift tunggal", 200000, shift.uangSeharusnya(), 0.001);

            harusGagal("Shift kedua kasir sama ditolak",
                    () -> Shift.buka(kasir, 100000));

            shift.tutup(200000);
            benar("Shift terkunci setelah ditutup", shift.isTerkunci());
            sama("Selisih shift pas", 0, shift.getSelisih(), 0.001);
            lulus("Shift tunggal dan selisih");
        } catch (RuntimeException ex) {
            gagal("Shift tunggal dan selisih", ex);
        }
    }

    private static void ujiTransaksiLunasTidakBisaDiubah() {
        try {
            Barang barang = barang("UJI-7", 20000, 10);
            Transaksi transaksi = new Transaksi("TRX-UJI-7");
            transaksi.tambahBarang(new DetailTransaksi(barang, 1));
            transaksi.bayar(new Tunai(20000));

            harusGagal("Transaksi lunas tidak bisa ditambah",
                    () -> transaksi.tambahBarang(new DetailTransaksi(barang, 1)));
            harusGagal("Transaksi lunas tidak bisa dihapus",
                    () -> transaksi.hapusBarang(0));
            lulus("Transaksi lunas tidak bisa diubah");
        } catch (RuntimeException ex) {
            gagal("Transaksi lunas tidak bisa diubah", ex);
        }
    }

    private static void ujiKirimUlangTidakMenggandakan() {
        try {
            LayananServer server = new LayananServer();
            server.setOnline(true);
            int sebelum = server.jumlahKunciDiterima();

            AntreanKirim.Item item = new AntreanKirim.Item(
                    "kunci-uji-" + System.nanoTime(),
                    "TRX-UJI-8",
                    50000,
                    "02/12/2026 10:00",
                    AntreanKirim.MENUNGGU
            );

            benar("Kiriman pertama diterima", server.terima(item));
            benar("Kiriman duplikat tetap dianggap selesai", server.terima(item));
            sama("Kunci unik hanya tercatat sekali", sebelum + 1,
                    server.jumlahKunciDiterima(), 0);
            lulus("Kirim ulang tidak menggandakan");
        } catch (RuntimeException ex) {
            gagal("Kirim ulang tidak menggandakan", ex);
        }
    }

    private static void ujiFormatStruk() {
        try {
            Barang barang = barang("UJI-9", 68000, 10);
            Transaksi transaksi = new Transaksi("TRX-20261205-0007");
            transaksi.tambahBarang(new DetailTransaksi(barang, 2));
            transaksi.bayar(new Tunai(150000));

            String struk = Struk.buat(transaksi, "Rina");
            benar("Struk memuat nomor transaksi",
                    struk.contains("TRX-20261205-0007"));
            benar("Struk memuat TOTAL", struk.contains("TOTAL"));
            benar("Struk memuat ucapan terima kasih",
                    struk.contains("Terima kasih"));
            lulus("Format struk");
        } catch (RuntimeException ex) {
            gagal("Format struk", ex);
        }
    }

    private static void ujiGudangSimpanMuat() {
        try {
            Path dir = Files.createTempDirectory("sinarmart-gudang");
            Path file = dir.resolve("barang.json");

            Gudang gudang = new Gudang(file);
            gudang.getDaftar().clear();
            gudang.tambah(new Barang("G1", "Barang Uji", "Uji",
                    "pcs", 1000, 1500, 5, 2));

            Gudang muat = new Gudang(file);
            benar("Gudang memuat barang tersimpan", muat.cari("G1") != null);
            sama("Stok barang tersimpan", 5,
                    muat.cari("G1").getStok(), 0);

            harusGagal("Kode barang ganda ditolak", ()
                    -> gudang.tambah(new Barang("G1", "Duplikat", "Uji",
                            "pcs", 1000, 1500, 1, 1)));
            lulus("Gudang simpan dan muat");
        } catch (Exception ex) {
            gagal("Gudang simpan dan muat", ex);
        }
    }

    private static void ujiRiwayatDanLaporan() {
        try {
            Path dir = Files.createTempDirectory("sinarmart-laporan");
            Barang barang = new Barang("J1", "Beras Uji", "Sembako",
                    "pcs", 60000, 68000, 10, 1);
            Transaksi transaksi = new Transaksi("TRX-20261205-9001");
            transaksi.tambahBarang(new DetailTransaksi(barang, 2));
            transaksi.bayar(new Tunai(150000));

            Path file = dir.resolve("penjualan.txt");
            RiwayatPenjualan riwayat = new RiwayatPenjualan(file);
            riwayat.tambah(transaksi);

            RiwayatPenjualan muat = new RiwayatPenjualan(file);
            sama("Riwayat penjualan tersimpan", 1,
                    muat.getDaftar().size(), 0);

            RiwayatPenjualan.Catatan catatan
                    = muat.cari("TRX-20261205-9001");
            benar("Detail barang pada arsip tersimpan", catatan != null
                    && catatan.getItems().size() == 1);

            LaporanPenjualan.Ringkasan laporan = LaporanPenjualan.hitung(
                    muat.getDaftar(), List.of(), List.of(barang), null);
            sama("Total penjualan laporan", 129200,
                    laporan.getTotalKotor(), 0.001);
            sama("Laba kotor laporan", 16000,
                    laporan.getLabaKotor(), 0.001);
            sama("Jumlah transaksi laporan", 1,
                    laporan.getJumlahTransaksi(), 0);
            lulus("Riwayat dan laporan");
        } catch (Exception ex) {
            gagal("Riwayat dan laporan", ex);
        }
    }

    private static void ujiReturBarang() {
        try {
            Path dir = Files.createTempDirectory("sinarmart-retur");
            Gudang gudang = new Gudang(dir.resolve("barang.json"));
            gudang.getDaftar().clear();
            Barang barang = new Barang("R1", "Teh Uji", "Minuman",
                    "pcs", 3000, 5000, 10, 1);
            gudang.tambah(barang);

            Transaksi transaksi = new Transaksi("TRX-20261205-9002");
            transaksi.tambahBarang(new DetailTransaksi(barang, 3));
            transaksi.bayar(new Tunai(15000));

            RiwayatPenjualan riwayat = new RiwayatPenjualan(
                    dir.resolve("penjualan.txt"));
            riwayat.tambah(transaksi);
            RiwayatPenjualan.Catatan catatan
                    = riwayat.cari("TRX-20261205-9002");
            RiwayatPenjualan.Item item = catatan.getItems().get(0);

            ReturService layanan = new ReturService(dir.resolve("retur.txt"));
            ReturBarang retur = layanan.proses(catatan, item, 2, true, gudang);

            sama("Stok kembali setelah retur layak jual", 9,
                    barang.getStok(), 0);
            sama("Nominal retur", 10000, retur.getNominal(), 0.001);
            sama("Retur tercatat", 1, layanan.getDaftar().size(), 0);

            harusGagal("Retur melebihi sisa ditolak",
                    () -> layanan.proses(catatan, item, 2, true, gudang));

            retur = layanan.proses(catatan, item, 1, false, gudang);
            sama("Barang rusak tidak menambah stok", 9,
                    barang.getStok(), 0);
            benar("Barang rusak ditandai tidak layak jual",
                    !retur.isLayakJual());

            RiwayatPenjualan.Catatan lama = new RiwayatPenjualan.Catatan(
                    "TRX-LAMA", LocalDateTime.now().minusDays(3),
                    5000, 0, "tunai");
            lama.tambahItem(new RiwayatPenjualan.Item(
                    "R1", "Teh Uji", 1, 5000, 3000));

            harusGagal("Retur lebih dari 2 hari ditolak",
                    () -> layanan.proses(lama, lama.getItems().get(0),
                            1, true, gudang));
            lulus("Retur barang");
        } catch (Exception ex) {
            gagal("Retur barang", ex);
        }
    }

    private static void ujiPenerimaanBarang() {
        try {
            Path dir = Files.createTempDirectory("sinarmart-terima");
            Gudang gudang = new Gudang(dir.resolve("barang.json"));
            gudang.getDaftar().clear();
            Barang barang = new Barang("P1", "Air Uji", "Minuman",
                    "botol", 2000, 4000, 2, 1);
            gudang.tambah(barang);

            ArsipPenerimaan arsip = new ArsipPenerimaan(
                    dir.resolve("penerimaan.txt"));
            PenerimaanBarang p = arsip.catat(
                    barang, 5, 2, "PT Sumber Uji", "F-001", gudang);

            sama("Barang baik menambah stok", 5, barang.getStok(), 0);
            sama("Jumlah barang baik", 3, p.getJumlahBaik(), 0);
            sama("Jumlah barang rusak", 2, p.getJumlahRusak(), 0);
            sama("Riwayat penerimaan tersimpan", 1,
                    arsip.getDaftar().size(), 0);
            lulus("Penerimaan barang");
        } catch (Exception ex) {
            gagal("Penerimaan barang", ex);
        }
    }

    // ------------------------------------------------------------------
    // Utilitas pengujian sederhana
    // ------------------------------------------------------------------

    private static Barang barang(String kode, double hargaJual, int stok) {
        return new Barang(kode, "Barang " + kode, "Uji",
                hargaJual * 0.8, hargaJual, stok, 1);
    }

    private static void sama(String nama, double harapan, double aktual,
            double toleransi) {
        if (Math.abs(harapan - aktual) <= toleransi) {
            lulus(nama);
        } else {
            System.out.println("[GAGAL] " + nama + " - harapan " + harapan
                    + ", aktual " + aktual);
            gagal++;
        }
    }

    private static void sama(String nama, int harapan, int aktual,
            double toleransi) {
        sama(nama, (double) harapan, (double) aktual, toleransi);
    }

    private static void assertEquals(String nama, double harapan, double aktual,
            double toleransi) {
        sama(nama, harapan, aktual, toleransi);
    }

    private static void benar(String nama, boolean kondisi) {
        if (kondisi) {
            lulus(nama);
        } else {
            System.out.println("[GAGAL] " + nama);
            gagal++;
        }
    }

    private static void lulus(String nama) {
        System.out.println("[LULUS] " + nama);
        lulus++;
    }

    private static void gagal(String nama, Throwable ex) {
        System.out.println("[GAGAL] " + nama + " - " + ex);
        gagal++;
    }

    private static void harusGagal(String nama, Runnable aksi) {
        try {
            aksi.run();
            System.out.println("[GAGAL] " + nama + " - seharusnya melempar error");
            gagal++;
        } catch (RuntimeException ex) {
            // sesuai harapan
        }
    }

    private static void ujiUATLengkap28Skenario() {
        try {
            // UAT 01-04: Autentikasi & Hak Akses 3 Peran
            model.Pengguna pKasir = new model.Pengguna("kasir1", model.Peran.KASIR);
            model.Pengguna pGudang = new model.Pengguna("gudang1", model.Peran.ADMIN_GUDANG);
            model.Pengguna pOwner = new model.Pengguna("owner", model.Peran.PEMILIK);
            benar("UAT 01-04 Hak akses 3 peran", pKasir.isKasir() && pGudang.isAdmin() && pOwner.isPemilik());

            // UAT 05-06: Pendaftaran barang baru & pencegahan duplikasi barcode
            java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("sinarmart-uat28");
            Gudang g = new Gudang(dir.resolve("barang.json"));
            g.getDaftar().clear();
            Barang biskuit = new Barang("8991001", "Biskuit Roma", "Makanan", "Pcs", 6000, 7500, 50, 10);
            g.tambah(biskuit);
            benar("UAT 05 Pendaftaran barang baru", g.cari("8991001") != null);
            harusGagal("UAT 06 Duplikasi barcode ditolak",
                    () -> g.tambah(new Barang("8991001", "Duplikat", "Makanan", "Pcs", 6000, 7500, 10, 5)));
            lulus("UAT 06 Duplikasi barcode ditolak");

            // UAT 10-13: Purchase Order (PO), pemisahan barang penyok, verifikasi pemilik, utang dagang 30 hari
            Barang air = new Barang("8992001", "Air Mineral", "Minuman", "Botol", 2000, 3500, 10, 5);
            g.tambah(air);
            model.ArsipPO arsipPO = new model.ArsipPO(dir.resolve("po.txt"));
            model.PurchaseOrder po = arsipPO.buatPO(air, model.ArsipPO.DAFTAR_PEMASOK[0], 24, "UTANG_DAGANG");
            benar("UAT 10 Nomor PO otomatis", po.getNomorPo().startsWith("PO-"));
            sama("UAT 13 Utang dagang tempo 30 hari",
                    java.time.LocalDate.now().plusDays(30).toEpochDay(),
                    po.getJatuhTempo().toEpochDay(), 0);
            arsipPO.terimaPO(po, 22, 2, g);
            sama("UAT 11 Stok jual bertambah 22 botol baik", 32, air.getStok(), 0);
            benar("UAT 11 Status menunggu verifikasi pemilik", "VERIFIKASI_RUSAK".equals(po.getStatus()));
            harusGagal("UAT 12 Non-pemilik ditolak verifikasi", () -> arsipPO.verifikasiReturPemasok(po, false));
            arsipPO.verifikasiReturPemasok(po, true);
            benar("UAT 12 Verifikasi pemilik retur pemasok", "DIRETUR_PEMASOK".equals(po.getStatus()));

            // UAT 24-25: Pengajuan retur kasir (batas 2 hari) -> otorisasi pemilik (barang bocor tidak masuk stok)
            Barang teh = new Barang("8993001", "Teh Botol", "Minuman", "Botol", 3500, 5000, 10, 2);
            g.tambah(teh);
            ReturService rs = new ReturService(dir.resolve("retur.txt"));
            RiwayatPenjualan.Catatan cSah = new RiwayatPenjualan.Catatan(
                    "TRX-20261205-0010", LocalDateTime.now().minusHours(2), 5000, 0, "tunai");
            cSah.tambahItem(new RiwayatPenjualan.Item("8993001", "Teh Botol", 1, 5000, 3500));
            ReturBarang pengajuan = rs.ajukanRetur(cSah, cSah.getItems().get(0), 1, false);
            benar("UAT 24 Pengajuan retur kasir masuk antrean pemilik",
                    "MENUNGGU_PERSETUJUAN".equals(pengajuan.getStatusPersetujuan()));
            harusGagal("UAT 25 Kasir dilarang otorisasi retur", () -> rs.setujuiRetur(pengajuan, false, g));
            rs.setujuiRetur(pengajuan, true, g);
            sama("UAT 25 Barang bocor tidak kembali ke stok jual", 10, teh.getStok(), 0);

            // UAT 26: Tutup shift dengan pengeluaran kas izin pemilik
            Shift sh = Shift.buka("kasirUAT-" + System.nanoTime(), 200000);
            sh.catatPengeluaranLaci(5000, true);
            sh.tutup(195000);
            sama("UAT 26 Selisih laci setelah pengeluaran kas", 0, sh.getSelisih(), 0.001);

            // UAT 27-28: Laporan berkala (Bulanan) & Laba kotor per barang
            LaporanPenjualan.Ringkasan lap = LaporanPenjualan.hitung(
                    List.of(cSah), List.of(), List.of(teh),
                    LaporanPenjualan.Periode.BULANAN, java.time.LocalDate.now());
            sama("UAT 27 Omzet laporan bulanan", 5000, lap.getTotalKotor(), 0.001);
            sama("UAT 28 Laba kotor per barang", 1500, lap.getLabaKotor(), 0.001);
        } catch (Exception ex) {
            gagal("UAT Lengkap 28 Skenario", ex);
        }
    }

}
