/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pembayaran;

public class Tunai extends Pembayaran {

    public Tunai(double jumlahBayar) {
        super(jumlahBayar);
    }

    @Override
    public String getMetode() {
        return "tunai";
    }
}
