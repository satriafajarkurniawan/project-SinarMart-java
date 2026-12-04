/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;


public class DetailTransaksi {

    private Barang barang;
    private int jumlah;

    public DetailTransaksi(Barang barang, int jumlah) {
        if (barang == null) {
            throw new IllegalArgumentException(
                "Barang tidak boleh kosong"
            );
        }

        if (jumlah <= 0 || jumlah > barang.getStok()) {
            throw new IllegalArgumentException(
                "Jumlah barang tidak valid"
            );
        }

        this.barang = barang;
        this.jumlah = jumlah;
    }

    public Barang getBarang() {
        return barang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public double getSubtotal() {
        return barang.getHargaJual() * jumlah;
    }

    public void ubahJumlah(int jumlahBaru) {
        if (jumlahBaru <= 0 ||
            jumlahBaru > barang.getStok()) {
            throw new IllegalArgumentException(
                "Jumlah tidak valid"
            );
        }

        this.jumlah = jumlahBaru;
    }

    
    void terapkanJumlah(int jumlahBaru) {
        this.jumlah = jumlahBaru;
    }
}

