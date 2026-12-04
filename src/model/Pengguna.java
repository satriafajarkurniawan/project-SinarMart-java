package model;

/**
 * Pengguna yang sedang login beserta perannya.
 */
public class Pengguna {

    private final String nama;
    private final Peran peran;

    public Pengguna(String nama, Peran peran) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pengguna harus diisi");
        }
        if (peran == null) {
            throw new IllegalArgumentException("Peran harus dipilih");
        }

        this.nama = nama.trim();
        this.peran = peran;
    }

    public String getNama() {
        return nama;
    }

    public Peran getPeran() {
        return peran;
    }

    public boolean isKasir() {
        return peran == Peran.KASIR;
    }

    public boolean isAdmin() {
        return peran == Peran.ADMIN_GUDANG;
    }

    public boolean isPemilik() {
        return peran == Peran.PEMILIK;
    }
}
