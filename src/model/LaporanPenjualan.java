package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public final class LaporanPenjualan {

    public enum Periode {
        HARIAN,
        MINGGUAN,
        BULANAN,
        SEMUA
    }

    private LaporanPenjualan() {
    }

    public static Ringkasan hitung(List<RiwayatPenjualan.Catatan> catatan,
            List<ReturBarang> retur, List<Barang> barang, LocalDate tanggal) {
        return hitung(catatan, retur, barang,
                tanggal == null ? Periode.SEMUA : Periode.HARIAN, tanggal);
    }

    public static Ringkasan hitung(List<RiwayatPenjualan.Catatan> catatan,
            List<ReturBarang> retur, List<Barang> barang,
            Periode periode, LocalDate acuan) {

        LocalDate ref = acuan == null ? LocalDate.now() : acuan;
        LocalDate awal = null;
        LocalDate akhir = null;

        if (periode == Periode.HARIAN) {
            awal = ref;
            akhir = ref;
        } else if (periode == Periode.MINGGUAN) {
            awal = ref.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            akhir = ref.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        } else if (periode == Periode.BULANAN) {
            awal = ref.withDayOfMonth(1);
            akhir = ref.with(TemporalAdjusters.lastDayOfMonth());
        }

        Ringkasan hasil = new Ringkasan();

        for (RiwayatPenjualan.Catatan c : catatan) {
            LocalDate tgl = c.getWaktu().toLocalDate();
            if (!masukRentang(tgl, awal, akhir)) {
                continue;
            }

            hasil.totalKotor += c.getTotal();
            hasil.jumlahTransaksi++;

            String metode = c.getMetode() == null ? "Lainnya" : c.getMetode();
            hasil.perMetode.merge(metode, c.getTotal(), Double::sum);

            for (RiwayatPenjualan.Item item : c.getItems()) {
                hasil.labaKotor += item.getLaba();
                hasil.terlaris.merge(item.getNamaBarang(), item.getJumlah(),
                        Integer::sum);
                hasil.labaPerBarang.merge(item.getNamaBarang(), item.getLaba(),
                        Double::sum);
            }
        }

        for (ReturBarang r : retur) {
            if ("DITOLAK".equals(r.getStatusPersetujuan())) {
                continue;
            }
            LocalDate tgl = r.getWaktu().toLocalDate();
            if (!masukRentang(tgl, awal, akhir)) {
                continue;
            }
            hasil.totalRetur += r.getNominal();
            hasil.labaKotor -= r.getLabaHilang();
        }

        hasil.totalBersih = hasil.totalKotor - hasil.totalRetur;

        for (Barang b : barang) {
            if (b.isAktif() && b.stokMenipis()) {
                hasil.stokMenipis.add(b);
            }
        }

        return hasil;
    }

    private static boolean masukRentang(LocalDate tgl, LocalDate awal, LocalDate akhir) {
        if (awal == null || akhir == null) {
            return true;
        }
        return !tgl.isBefore(awal) && !tgl.isAfter(akhir);
    }

    public static class Ringkasan {

        private double totalKotor;
        private double totalRetur;
        private double totalBersih;
        private double labaKotor;
        private int jumlahTransaksi;
        private final Map<String, Integer> terlaris = new LinkedHashMap<>();
        private final Map<String, Double> perMetode = new LinkedHashMap<>();
        private final Map<String, Double> labaPerBarang = new LinkedHashMap<>();
        private final List<Barang> stokMenipis = new ArrayList<>();

        public double getTotalKotor() { return totalKotor; }
        public double getTotalRetur() { return totalRetur; }
        public double getTotalBersih() { return totalBersih; }
        public double getLabaKotor() { return labaKotor; }
        public int getJumlahTransaksi() { return jumlahTransaksi; }
        public Map<String, Integer> getTerlaris() { return new LinkedHashMap<>(terlaris); }
        public Map<String, Double> getPerMetode() { return new LinkedHashMap<>(perMetode); }
        public Map<String, Double> getLabaPerBarang() { return new LinkedHashMap<>(labaPerBarang); }
        public List<Barang> getStokMenipis() { return new ArrayList<>(stokMenipis); }
    }
}
