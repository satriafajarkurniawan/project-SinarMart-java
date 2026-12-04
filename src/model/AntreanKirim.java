package model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import server.LayananServer;


public class AntreanKirim {

    public static final String MENUNGGU = "Menunggu kirim";
    public static final String TERKIRIM = "Terkirim";

    private static final DateTimeFormatter FORMAT_WAKTU
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Path FILE = Path.of("data", "antrean.json");
    private static final Pattern POLA_ITEM = Pattern.compile(
            "\\{\\s*\"kunci\"\\s*:\\s*\"([^\"]*)\"\\s*,"
            + "\\s*\"id\"\\s*:\\s*\"([^\"]*)\"\\s*,"
            + "\\s*\"total\"\\s*:\\s*([0-9.]+)\\s*,"
            + "\\s*\"waktu\"\\s*:\\s*\"([^\"]*)\"\\s*,"
            + "\\s*\"status\"\\s*:\\s*\"([^\"]*)\"\\s*\\}"
    );

    private final List<Item> daftar = new ArrayList<>();

    public AntreanKirim() {
        muat();
    }

    public boolean tambah(Transaksi transaksi) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh kosong");
        }

        for (Item item : daftar) {
            if (item.getKunci().equals(transaksi.getKunciUnik())) {
                return false;
            }
        }

        daftar.add(new Item(
                transaksi.getKunciUnik(),
                transaksi.getIdTransaksi(),
                transaksi.hitungTotal(),
                transaksi.getWaktu().format(FORMAT_WAKTU),
                MENUNGGU
        ));
        simpan();
        return true;
    }

    
    public int kirimSemua(LayananServer server) {
        if (server == null) {
            throw new IllegalArgumentException("Layanan server tidak boleh kosong");
        }

        int berhasil = 0;
        for (Item item : daftar) {
            if (MENUNGGU.equals(item.getStatus()) && server.terima(item)) {
                item.setStatus(TERKIRIM);
                berhasil++;
            }
        }

        if (berhasil > 0) {
            simpan();
        }
        return berhasil;
    }

    public List<Item> getDaftar() {
        return new ArrayList<>(daftar);
    }

    public int jumlahMenunggu() {
        int jumlah = 0;
        for (Item item : daftar) {
            if (MENUNGGU.equals(item.getStatus())) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public int jumlahTerkirim() {
        return daftar.size() - jumlahMenunggu();
    }

    private void muat() {
        if (!Files.exists(FILE)) {
            return;
        }

        try {
            String isi = Files.readString(FILE, StandardCharsets.UTF_8);
            Matcher matcher = POLA_ITEM.matcher(isi);
            while (matcher.find()) {
                daftar.add(new Item(
                        matcher.group(1),
                        matcher.group(2),
                        Double.parseDouble(matcher.group(3)),
                        matcher.group(4),
                        matcher.group(5)
                ));
            }
        } catch (IOException | NumberFormatException ex) {
            System.err.println("Gagal membaca antrean: " + ex.getMessage());
        }
    }

    private void simpan() {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < daftar.size(); i++) {
            Item item = daftar.get(i);
            sb.append(String.format(
                    "  {\"kunci\":\"%s\",\"id\":\"%s\",\"total\":%s,"
                    + "\"waktu\":\"%s\",\"status\":\"%s\"}",
                    item.getKunci(),
                    item.getId(),
                    item.getTotal(),
                    item.getWaktu(),
                    item.getStatus()
            ));
            if (i < daftar.size() - 1) {
                sb.append(',');
            }
            sb.append('\n');
        }
        sb.append("]\n");

        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            System.err.println("Gagal menyimpan antrean: " + ex.getMessage());
        }
    }

    public static class Item {

        private final String kunci;
        private final String id;
        private final double total;
        private final String waktu;
        private String status;

        public Item(String kunci, String id, double total, String waktu,
                String status) {
            this.kunci = kunci;
            this.id = id;
            this.total = total;
            this.waktu = waktu;
            this.status = status;
        }

        public String getKunci() {
            return kunci;
        }

        public String getId() {
            return id;
        }

        public double getTotal() {
            return total;
        }

        public String getWaktu() {
            return waktu;
        }

        public String getStatus() {
            return status;
        }

        void setStatus(String status) {
            this.status = status;
        }

        public String getKunciSingkat() {
            return kunci.length() <= 8 ? kunci : kunci.substring(0, 8);
        }
    }
}
