package model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Pembuat nomor transaksi otomatis berurutan dengan format
 * TRX-yyyymmdd-nnnn. Penghitung disimpan di data/nomor.txt agar tidak
 * kembali ke 0001 saat aplikasi ditutup.
 */
public final class NomorTransaksi {

    private static final DateTimeFormatter TANGGAL
            = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final Path FILE = Path.of("data", "nomor.txt");

    private static String tanggalTerakhir;
    private static int urutanTerakhir;

    static {
        muat();
    }

    private NomorTransaksi() {
    }

    public static synchronized String berikutnya() {
        String hariIni = LocalDate.now().format(TANGGAL);

        if (!hariIni.equals(tanggalTerakhir)) {
            tanggalTerakhir = hariIni;
            urutanTerakhir = 0;
        }

        urutanTerakhir++;
        simpan();

        return String.format("TRX-%s-%04d", hariIni, urutanTerakhir);
    }

    private static void muat() {
        try {
            if (Files.exists(FILE)) {
                String isi = Files.readString(FILE, StandardCharsets.UTF_8).trim();
                String[] bagian = isi.split(";");
                if (bagian.length == 2) {
                    tanggalTerakhir = bagian[0];
                    urutanTerakhir = Integer.parseInt(bagian[1]);
                }
            }
        } catch (IOException | NumberFormatException ex) {
            tanggalTerakhir = null;
            urutanTerakhir = 0;
        }
    }

    private static void simpan() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(
                    FILE,
                    tanggalTerakhir + ";" + urutanTerakhir,
                    StandardCharsets.UTF_8
            );
        } catch (IOException ex) {
            System.err.println("Gagal menyimpan nomor transaksi: " + ex.getMessage());
        }
    }
}
