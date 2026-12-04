/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pembayaran;

public abstract class Pembayaran {

    protected double jumlahBayar;

    public Pembayaran(double jumlahBayar) {
        if (jumlahBayar < 0) {
            throw new IllegalArgumentException(
                "Jumlah pembayaran tidak valid"
            );
        }

        this.jumlahBayar = jumlahBayar;
    }

    public double getJumlahBayar() {
        return jumlahBayar;
    }

    public abstract String getMetode();

    public double hitungKembalian(double total) {
        if (total < 0 || jumlahBayar < total) {
            throw new IllegalArgumentException(
                "Pembayaran tidak mencukupi"
            );
        }

        return jumlahBayar - total;
    }
}
