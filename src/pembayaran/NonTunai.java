/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pembayaran;


public class NonTunai extends Pembayaran {

    private String jenisPembayaran;

    public NonTunai(double jumlahBayar,
            String jenisPembayaran) {

        super(jumlahBayar);

        if (jenisPembayaran == null ||
            jenisPembayaran.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Jenis pembayaran harus diisi"
            );
        }

        this.jenisPembayaran = jenisPembayaran;
    }

    @Override
    public String getMetode() {
        return jenisPembayaran;
    }
}

