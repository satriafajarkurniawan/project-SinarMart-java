package model;

import java.time.LocalDateTime;


public class PenerimaanBarang {

    private final String idPenerimaan;
    private final String kodeBarang;
    private final String namaBarang;
    private final int jumlahBaik;
    private final int jumlahRusak;
    private final String supplier;
    private final String noFaktur;
    private final LocalDateTime waktu;

    public PenerimaanBarang(String idPenerimaan, String kodeBarang,
            String namaBarang, int jumlahBaik, int jumlahRusak,
            String supplier, String noFaktur, LocalDateTime waktu) {
        this.idPenerimaan = idPenerimaan;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.jumlahBaik = jumlahBaik;
        this.jumlahRusak = jumlahRusak;
        this.supplier = supplier;
        this.noFaktur = noFaktur;
        this.waktu = waktu;
    }

    public String getIdPenerimaan() {
        return idPenerimaan;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public int getJumlahBaik() {
        return jumlahBaik;
    }

    public int getJumlahRusak() {
        return jumlahRusak;
    }

    public String getSupplier() {
        return supplier;
    }

    public String getNoFaktur() {
        return noFaktur;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }
}
