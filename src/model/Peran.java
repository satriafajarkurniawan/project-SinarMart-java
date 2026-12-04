package model;

/**
 * Hak akses pengguna aplikasi (aturan bisnis nomor 10).
 */
public enum Peran {

    KASIR("Kasir"),
    ADMIN_GUDANG("Admin Gudang"),
    PEMILIK("Pemilik");

    private final String label;

    Peran(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
