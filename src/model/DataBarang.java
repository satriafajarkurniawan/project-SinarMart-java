package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Data contoh barang untuk menjalankan aplikasi kasir.
 */
public final class DataBarang {

    private DataBarang() {
    }

    public static List<Barang> daftarContoh() {
        List<Barang> daftar = new ArrayList<>();
        daftar.add(new Barang("B001", "Beras 5 kg", "Sembako", 60000, 68000, 20, 5));
        daftar.add(new Barang("B002", "Minyak 1 L", "Sembako", 15000, 18000, 25, 5));
        daftar.add(new Barang("B003", "Teh Botol", "Minuman", 3500, 5000, 40, 10));
        daftar.add(new Barang("B004", "Gula Pasir 1 kg", "Sembako", 13000, 15000, 18, 5));
        daftar.add(new Barang("B005", "Telur 1 kg", "Sembako", 25000, 29000, 12, 4));
        daftar.add(new Barang("B006", "Mi Instan", "Makanan", 2500, 3500, 50, 10));
        daftar.add(new Barang("B007", "Air Mineral 600 ml", "Minuman", 2500, 4000, 35, 10));
        daftar.add(new Barang("B008", "Sabun Mandi", "Perlengkapan Mandi", 4000, 6000, 22, 5));
        daftar.add(new Barang("B009", "Sampo 170 ml", "Perlengkapan Mandi", 15000, 19000, 15, 4));
        daftar.add(new Barang("B010", "Kopi Sachet", "Minuman", 1500, 2500, 60, 15));
        daftar.add(new Barang("B011", "Biskuit", "Makanan", 7000, 9500, 28, 6));
        daftar.add(new Barang("B012", "Detergen 800 g", "Rumah Tangga", 14000, 18000, 16, 4));
        return daftar;
    }
}
