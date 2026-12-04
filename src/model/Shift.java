package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;


public class Shift {

    private static final Map<String, Shift> SHIFT_AKTIF = new HashMap<>();
    private static final DateTimeFormatter FORMAT_WAKTU
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String idKasir;
    private final double modalAwal;
    private final LocalDateTime waktuBuka;
    private LocalDateTime waktuTutup;
    private boolean terkunci;
    private double totalTunai;
    private double totalNonTunai;
    private double pengeluaranLaci;
    private int jumlahTransaksi;
    private double uangFisik;
    private double selisih;

    private Shift(String idKasir, double modalAwal) {
        this.idKasir = idKasir;
        this.modalAwal = modalAwal;
        this.waktuBuka = LocalDateTime.now();
    }

    public static synchronized Shift buka(String idKasir, double modalAwal) {
        if (idKasir == null || idKasir.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kasir harus diisi");
        }
        if (modalAwal < 0) {
            throw new IllegalArgumentException("Modal awal tidak boleh negatif");
        }

        String nama = idKasir.trim();
        if (SHIFT_AKTIF.containsKey(nama)) {
            throw new IllegalStateException(
                    "Kasir " + nama + " masih memiliki shift terbuka"
            );
        }

        Shift shift = new Shift(nama, modalAwal);
        SHIFT_AKTIF.put(nama, shift);
        return shift;
    }

    public void catatTransaksi(Transaksi transaksi) {
        if (terkunci) {
            throw new IllegalStateException("Shift sudah ditutup dan terkunci");
        }
        if (transaksi == null || !transaksi.isLunas()) {
            throw new IllegalArgumentException("Hanya transaksi lunas yang dicatat");
        }

        jumlahTransaksi++;

        if ("tunai".equalsIgnoreCase(transaksi.getMetodePembayaran())) {
            totalTunai += transaksi.getJumlahDibayar() - transaksi.getKembalian();
        } else {
            totalNonTunai += transaksi.getJumlahDibayar();
        }
    }

    /**
     * Uang yang seharusnya ada di laci: modal awal + penjualan tunai.
     */
    public void catatPengeluaranLaci(double nominal, boolean izinPemilik) {
        if (terkunci) {
            throw new IllegalStateException("Shift sudah ditutup dan terkunci");
        }
        if (!izinPemilik) {
            throw new SecurityException("Pengeluaran kas laci memerlukan izin Pemilik");
        }
        if (nominal < 0) {
            throw new IllegalArgumentException("Pengeluaran kas tidak boleh negatif");
        }
        this.pengeluaranLaci += nominal;
    }

    public double getPengeluaranLaci() {
        return pengeluaranLaci;
    }

    /**
     * Uang yang seharusnya ada di laci: modal awal + penjualan tunai - pengeluaran kas izin pemilik.
     */
    public double uangSeharusnya() {
        return modalAwal + totalTunai - pengeluaranLaci;
    }

    
    public double hitungSelisih(double uangFisik) {
        if (uangFisik < 0) {
            throw new IllegalArgumentException("Uang fisik tidak boleh negatif");
        }
        return uangFisik - uangSeharusnya();
    }

    public void tutup(double uangFisik) {
        if (terkunci) {
            throw new IllegalStateException("Shift sudah ditutup");
        }

        this.selisih = hitungSelisih(uangFisik);
        this.uangFisik = uangFisik;
        this.waktuTutup = LocalDateTime.now();
        this.terkunci = true;

        synchronized (Shift.class) {
            SHIFT_AKTIF.remove(idKasir);
        }
    }

    public String getIdKasir() {
        return idKasir;
    }

    public double getModalAwal() {
        return modalAwal;
    }

    public LocalDateTime getWaktuBuka() {
        return waktuBuka;
    }

    public LocalDateTime getWaktuTutup() {
        return waktuTutup;
    }

    public boolean isTerkunci() {
        return terkunci;
    }

    public double getTotalTunai() {
        return totalTunai;
    }

    public double getTotalNonTunai() {
        return totalNonTunai;
    }

    public int getJumlahTransaksi() {
        return jumlahTransaksi;
    }

    public double getUangFisik() {
        return uangFisik;
    }

    public double getSelisih() {
        return selisih;
    }

    public String getWaktuBukaTeks() {
        return waktuBuka.format(FORMAT_WAKTU);
    }

    public String getWaktuTutupTeks() {
        return waktuTutup == null ? "-" : waktuTutup.format(FORMAT_WAKTU);
    }
}
