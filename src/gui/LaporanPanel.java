package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Barang;
import model.LaporanPenjualan;

public class LaporanPanel extends JPanel {

    private static final DateTimeFormatter FORMAT_TANGGAL
            = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final MainFrame frame;
    private final JComboBox<String> periode
            = new JComboBox<>(new String[]{"Hari ini", "Minggu ini", "Bulan ini", "Semua"});
    private final JLabel infoPeriode = new JLabel();

    private final JLabel nilaiPenjualan = new JLabel("Rp0");
    private final JLabel nilaiTransaksi = new JLabel("0");
    private final JLabel nilaiRetur = new JLabel("Rp0");
    private final JLabel nilaiBersih = new JLabel("Rp0");
    private final JLabel nilaiLaba = new JLabel("Rp0");
    private final JLabel nilaiMenipis = new JLabel("0");

    private final DefaultTableModel modelTerlaris;
    private final DefaultTableModel modelMetode;
    private final DefaultTableModel modelLabaBarang;
    private final DefaultTableModel modelMenipis;

    public LaporanPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 8));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);

        JPanel filter = new JPanel();
        filter.setOpaque(false);
        filter.add(new JLabel("Periode:"));
        filter.add(periode);
        JButton tampilkan = new JButton("Tampilkan");
        tampilkan.addActionListener(e -> refresh());
        filter.add(tampilkan);

        JButton ekspor = new JButton("Cetak / Ekspor CSV");
        ekspor.addActionListener(e -> eksporLaporan());
        filter.add(ekspor);

        infoPeriode.setForeground(new Color(100, 106, 115));
        filter.add(infoPeriode);
        atas.add(filter, BorderLayout.WEST);

        add(atas, BorderLayout.NORTH);

        JPanel kartu = new JPanel(new GridLayout(2, 3, 8, 8));
        kartu.setOpaque(false);
        kartu.add(kartu("Total Penjualan", nilaiPenjualan, new Color(25, 118, 210)));
        kartu.add(kartu("Jumlah Transaksi", nilaiTransaksi, new Color(46, 125, 50)));
        kartu.add(kartu("Retur", nilaiRetur, new Color(198, 40, 40)));
        kartu.add(kartu("Penjualan Bersih", nilaiBersih, new Color(2, 136, 209)));
        kartu.add(kartu("Laba Kotor", nilaiLaba, new Color(106, 27, 154)));
        kartu.add(kartu("Stok Menipis", nilaiMenipis, new Color(230, 81, 0)));

        modelTerlaris = modelBaru(new Object[]{"Nama Barang", "Terjual"});
        modelMetode = modelBaru(new Object[]{"Metode", "Total"});
        modelLabaBarang = modelBaru(new Object[]{"Kode", "Nama Barang", "Harga Beli", "Harga Jual", "Margin / Unit", "Laba Terjual", "Stok"});
        modelMenipis = modelBaru(new Object[]{"Kode", "Nama", "Stok", "Min"});

        JTabbedPane tab = new JTabbedPane();
        tab.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tab.addTab("Barang Terlaris", new JScrollPane(tabelBaru(modelTerlaris)));
        tab.addTab("Per Metode Bayar", new JScrollPane(tabelBaru(modelMetode)));
        tab.addTab("Laba Kotor per Barang", new JScrollPane(tabelBaru(modelLabaBarang)));
        tab.addTab("Stok Menipis", new JScrollPane(tabelBaru(modelMenipis)));

        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        tengah.setOpaque(false);
        tengah.add(kartu, BorderLayout.NORTH);
        tengah.add(tab, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        periode.addActionListener(e -> refresh());
        refresh();
    }

    private JPanel kartu(String judul, JLabel nilai, Color warna) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, warna),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JLabel label = new JLabel(judul);
        label.setForeground(new Color(100, 106, 115));
        panel.add(label, BorderLayout.NORTH);

        nilai.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nilai.setForeground(warna);
        panel.add(nilai, BorderLayout.CENTER);
        return panel;
    }

    private DefaultTableModel modelBaru(Object[] kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable tabelBaru(DefaultTableModel model) {
        JTable tabel = new JTable(model);
        tabel.setRowHeight(26);
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabel.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabel.setGridColor(new Color(230, 232, 236));
        tabel.setSelectionBackground(new Color(210, 230, 250));
        tabel.setSelectionForeground(Color.BLACK);
        return tabel;
    }

    public void refresh() {
        LocalDate tanggal = LocalDate.now();
        LaporanPenjualan.Periode p;
        switch (periode.getSelectedIndex()) {
            case 0:
                p = LaporanPenjualan.Periode.HARIAN;
                infoPeriode.setText("Tanggal " + tanggal.format(FORMAT_TANGGAL));
                break;
            case 1:
                p = LaporanPenjualan.Periode.MINGGUAN;
                infoPeriode.setText("Minggu ini (" + tanggal.format(FORMAT_TANGGAL) + ")");
                break;
            case 2:
                p = LaporanPenjualan.Periode.BULANAN;
                infoPeriode.setText("Bulan ini (" + tanggal.format(FORMAT_TANGGAL) + ")");
                break;
            default:
                p = LaporanPenjualan.Periode.SEMUA;
                infoPeriode.setText("Semua transaksi tersimpan");
                break;
        }

        LaporanPenjualan.Ringkasan r = LaporanPenjualan.hitung(
                frame.getRiwayatPenjualan().getDaftar(),
                frame.getReturService().getDaftar(),
                frame.getGudang().getDaftar(),
                p,
                tanggal
        );

        nilaiPenjualan.setText(FormatUang.rupiah(r.getTotalKotor()));
        nilaiTransaksi.setText(String.valueOf(r.getJumlahTransaksi()));
        nilaiRetur.setText(FormatUang.rupiah(r.getTotalRetur()));
        nilaiBersih.setText(FormatUang.rupiah(r.getTotalBersih()));
        nilaiLaba.setText(FormatUang.rupiah(r.getLabaKotor()));
        nilaiMenipis.setText(String.valueOf(r.getStokMenipis().size()));

        modelTerlaris.setRowCount(0);
        var terlaris = new ArrayList<>(r.getTerlaris().entrySet());
        terlaris.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        for (var entry : terlaris) {
            modelTerlaris.addRow(new Object[]{entry.getKey(), entry.getValue()});
        }

        modelMetode.setRowCount(0);
        for (Map.Entry<String, Double> entry : r.getPerMetode().entrySet()) {
            modelMetode.addRow(new Object[]{
                entry.getKey(),
                FormatUang.rupiah(entry.getValue())
            });
        }

        modelLabaBarang.setRowCount(0);
        Map<String, Double> labaMap = r.getLabaPerBarang();
        for (Barang b : frame.getGudang().getDaftar()) {
            double margin = b.getHargaJual() - b.getHargaBeli();
            double labaTerjual = labaMap.getOrDefault(b.getNamaBarang(), 0.0);
            modelLabaBarang.addRow(new Object[]{
                b.getKodeBarang(),
                b.getNamaBarang(),
                FormatUang.rupiah(b.getHargaBeli()),
                FormatUang.rupiah(b.getHargaJual()),
                FormatUang.rupiah(margin),
                FormatUang.rupiah(labaTerjual),
                b.getStok()
            });
        }

        modelMenipis.setRowCount(0);
        for (Barang b : r.getStokMenipis()) {
            modelMenipis.addRow(new Object[]{
                b.getKodeBarang(),
                b.getNamaBarang(),
                b.getStok(),
                b.getStokMinimum()
            });
        }
    }

    private void eksporLaporan() {
        try {
            Path out = Path.of("data", "laporan_penjualan_ekspor.csv");
            List<String> lines = new ArrayList<>();
            lines.add("Ringkasan;Nilai");
            lines.add("Periode;" + periode.getSelectedItem());
            lines.add("Total Penjualan;" + nilaiPenjualan.getText());
            lines.add("Jumlah Transaksi;" + nilaiTransaksi.getText());
            lines.add("Retur;" + nilaiRetur.getText());
            lines.add("Penjualan Bersih;" + nilaiBersih.getText());
            lines.add("Laba Kotor;" + nilaiLaba.getText());
            lines.add("");
            lines.add("Kode;Nama Barang;Harga Beli;Harga Jual;Margin per Unit;Stok");
            for (Barang b : frame.getGudang().getDaftar()) {
                double margin = b.getHargaJual() - b.getHargaBeli();
                lines.add(b.getKodeBarang() + ";" + b.getNamaBarang() + ";"
                        + b.getHargaBeli() + ";" + b.getHargaJual() + ";"
                        + margin + ";" + b.getStok());
            }
            Files.createDirectories(out.getParent());
            Files.write(out, lines, StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this,
                    "Laporan berhasil diekspor ke:\n" + out.toAbsolutePath(),
                    "Ekspor Laporan Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengekspor laporan: " + ex.getMessage(),
                    "Ekspor Gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}