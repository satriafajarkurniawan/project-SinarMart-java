package model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Gudang menyimpan master barang dan stok. Data disimpan ke
 * data/barang.json agar perubahan admin/pemilik tetap ada saat aplikasi
 * dibuka kembali.
 */
public class Gudang {

    private static final Path FILE = Path.of("data", "barang.json");
    private static final Pattern POLA_BARANG = Pattern.compile(
            "\\{\\s*\"kode\"\\s*:\\s*\"([^\"]*)\"\\s*,"
            + "\\s*\"nama\"\\s*:\\s*\"([^\"]*)\"\\s*,"
            + "\\s*\"kategori\"\\s*:\\s*\"([^\"]*)\"\\s*,"
            + "\\s*\"satuan\"\\s*:\\s*\"([^\"]*)\"\\s*,"
            + "\\s*\"hargaBeli\"\\s*:\\s*([0-9.]+)\\s*,"
            + "\\s*\"hargaJual\"\\s*:\\s*([0-9.]+)\\s*,"
            + "\\s*\"stok\"\\s*:\\s*(-?[0-9]+)\\s*,"
            + "\\s*\"stokMinimum\"\\s*:\\s*(-?[0-9]+)\\s*,"
            + "\\s*\"aktif\"\\s*:\\s*(true|false)\\s*\\}"
    );

    private final List<Barang> daftar = new ArrayList<>();
    private final Path file;

    public Gudang() {
        this(FILE);
    }

    public Gudang(Path file) {
        this.file = file;
        muat();

        if (daftar.isEmpty()) {
            daftar.addAll(DataBarang.daftarContoh());
            simpan();
        }
    }

    public List<Barang> getDaftar() {
        return daftar;
    }

    public List<Barang> getBarangAktif() {
        List<Barang> hasil = new ArrayList<>();
        for (Barang barang : daftar) {
            if (barang.isAktif()) {
                hasil.add(barang);
            }
        }
        return hasil;
    }

    public List<Barang> getStokMenipis() {
        List<Barang> hasil = new ArrayList<>();
        for (Barang barang : daftar) {
            if (barang.isAktif() && barang.stokMenipis()) {
                hasil.add(barang);
            }
        }
        return hasil;
    }

    public Barang cari(String kode) {
        for (Barang barang : daftar) {
            if (barang.getKodeBarang().equalsIgnoreCase(kode)) {
                return barang;
            }
        }
        return null;
    }

    public void tambah(Barang barang) {
        if (barang == null) {
            throw new IllegalArgumentException("Barang tidak boleh kosong");
        }
        if (cari(barang.getKodeBarang()) != null) {
            throw new IllegalArgumentException(
                    "Kode barcode sudah digunakan (" + barang.getKodeBarang() + ")"
            );
        }

        daftar.add(barang);
        simpan();
    }

    public void simpan() {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < daftar.size(); i++) {
            Barang barang = daftar.get(i);
            sb.append(String.format(
                    "  {\"kode\":\"%s\",\"nama\":\"%s\",\"kategori\":\"%s\","
                    + "\"satuan\":\"%s\",\"hargaBeli\":%s,\"hargaJual\":%s,"
                    + "\"stok\":%d,\"stokMinimum\":%d,\"aktif\":%s}",
                    bersih(barang.getKodeBarang()),
                    bersih(barang.getNamaBarang()),
                    bersih(barang.getKategori()),
                    bersih(barang.getSatuan()),
                    barang.getHargaBeli(),
                    barang.getHargaJual(),
                    barang.getStok(),
                    barang.getStokMinimum(),
                    barang.isAktif()
            ));
            if (i < daftar.size() - 1) {
                sb.append(',');
            }
            sb.append('\n');
        }
        sb.append("]\n");

        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            System.err.println("Gagal menyimpan data barang: " + ex.getMessage());
        }
    }

    private static String bersih(String teks) {
        if (teks == null) {
            return "";
        }
        return teks.replace("\\", "/").replace("\"", "'").replace("\n", " ");
    }

    private void muat() {
        if (!Files.exists(file)) {
            return;
        }

        try {
            String isi = Files.readString(file, StandardCharsets.UTF_8);
            Matcher matcher = POLA_BARANG.matcher(isi);
            while (matcher.find()) {
                Barang barang = new Barang(
                        matcher.group(1),
                        matcher.group(2),
                        matcher.group(3),
                        matcher.group(4),
                        Double.parseDouble(matcher.group(5)),
                        Double.parseDouble(matcher.group(6)),
                        Integer.parseInt(matcher.group(7)),
                        Integer.parseInt(matcher.group(8))
                );
                barang.setAktif(Boolean.parseBoolean(matcher.group(9)));
                daftar.add(barang);
            }
        } catch (IOException | NumberFormatException ex) {
            System.err.println("Gagal membaca data barang: " + ex.getMessage());
        }
    }
}
