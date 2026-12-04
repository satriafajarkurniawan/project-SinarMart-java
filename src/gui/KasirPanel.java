package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.Barang;
import model.DetailTransaksi;
import model.NomorTransaksi;
import model.Shift;
import model.Struk;
import model.Transaksi;
import pembayaran.Pembayaran;


public class KasirPanel extends JPanel {

    private final MainFrame frame;
    private final List<Barang> daftarBarang;

    private final DefaultTableModel modelBarang;
    private final JTable tabelBarang;
    private final TableRowSorter<DefaultTableModel> sorterBarang;

    private final DefaultTableModel modelKeranjang;
    private final JTable tabelKeranjang;

    private final JTextField kolomCari = new JTextField();
    private final JLabel labelKasir = new JLabel();
    private final JLabel labelSubtotal = new JLabel("Rp0");
    private final JLabel labelDiskon = new JLabel("Rp0");
    private final JLabel labelTotal = new JLabel("Rp0");
    private final JLabel labelJumlahItem = new JLabel("Keranjang kosong");

    private Shift shift;
    private Transaksi transaksi;

    public KasirPanel(MainFrame frame, List<Barang> daftarBarang) {
        this.frame = frame;
        this.daftarBarang = daftarBarang;

        setLayout(new BorderLayout(0, 0));
        setBackground(new Color(245, 247, 250));

        modelBarang = new DefaultTableModel(
                new Object[]{"Kode", "Nama Barang", "Kategori", "Harga", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelBarang = new JTable(modelBarang);
        sorterBarang = new TableRowSorter<>(modelBarang);
        tabelBarang.setRowSorter(sorterBarang);
        aturTabel(tabelBarang);
        tabelBarang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        modelKeranjang = new DefaultTableModel(
                new Object[]{"Nama Barang", "Jumlah", "Harga", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelKeranjang = new JTable(modelKeranjang);
        aturTabel(tabelKeranjang);
        tabelKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(buatBagianAtas(), BorderLayout.NORTH);
        add(buatIsi(), BorderLayout.CENTER);

        isiTabelBarang();
        perbaruiRingkasan();
    }

    private JPanel buatBagianAtas() {
        JPanel atas = new JPanel(new BorderLayout(10, 0));
        atas.setBackground(Color.WHITE);
        atas.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        labelKasir.setFont(new Font("Segoe UI", Font.BOLD, 15));
        labelKasir.setText("Kasir: -");
        atas.add(labelKasir, BorderLayout.WEST);

        JPanel cari = new JPanel(new BorderLayout(6, 0));
        cari.setOpaque(false);
        cari.add(new JLabel("Cari barang:"), BorderLayout.WEST);
        kolomCari.setPreferredSize(new Dimension(260, 28));
        cari.add(kolomCari, BorderLayout.CENTER);
        atas.add(cari, BorderLayout.EAST);

        kolomCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                saring();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                saring();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                saring();
            }
        });

        return atas;
    }

    private JSplitPane buatIsi() {
        JPanel kiri = new JPanel(new BorderLayout(0, 8));
        kiri.setBackground(new Color(245, 247, 250));
        kiri.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 5));

        JScrollPane scrollBarang = new JScrollPane(tabelBarang);
        scrollBarang.setBorder(BorderFactory.createTitledBorder("Daftar Barang"));
        kiri.add(scrollBarang, BorderLayout.CENTER);

        JButton tombolTambah = new JButton("Tambah ke Keranjang");
        tombolTambah.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tombolTambah.addActionListener(e -> tambahBarangTerpilih());
        JPanel bawahKiri = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawahKiri.setOpaque(false);
        bawahKiri.add(tombolTambah);
        kiri.add(bawahKiri, BorderLayout.SOUTH);

        tabelBarang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    tambahBarangTerpilih();
                }
            }
        });

        JPanel kanan = new JPanel(new BorderLayout(0, 8));
        kanan.setBackground(new Color(245, 247, 250));
        kanan.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));

        JScrollPane scrollKeranjang = new JScrollPane(tabelKeranjang);
        scrollKeranjang.setBorder(BorderFactory.createTitledBorder("Keranjang"));
        kanan.add(scrollKeranjang, BorderLayout.CENTER);
        kanan.add(buatPanelKeranjang(), BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, kiri, kanan);
        split.setResizeWeight(0.52);
        split.setBorder(null);
        return split;
    }

    private JPanel buatPanelKeranjang() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);

        labelJumlahItem.setForeground(new Color(100, 106, 115));
        panel.add(labelJumlahItem, BorderLayout.NORTH);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        aksi.setOpaque(false);
        JButton ubah = new JButton("Ubah Jumlah");
        ubah.addActionListener(e -> ubahJumlah());
        JButton batal = new JButton("Batalkan Item");
        batal.addActionListener(e -> batalkanItem());
        JButton kosong = new JButton("Kosongkan");
        kosong.addActionListener(e -> kosongkanKeranjang());
        aksi.add(ubah);
        aksi.add(batal);
        aksi.add(kosong);
        panel.add(aksi, BorderLayout.CENTER);

        JPanel ringkasan = new JPanel(new GridBagLayout());
        ringkasan.setBackground(Color.WHITE);
        ringkasan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 220, 226)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        tambahBarisRingkasan(ringkasan, gbc, "Subtotal", labelSubtotal, false);
        tambahBarisRingkasan(ringkasan, gbc, "Diskon 5% (di atas Rp100.000)", labelDiskon, false);
        tambahBarisRingkasan(ringkasan, gbc, "TOTAL", labelTotal, true);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 4, 4, 4);
        JButton bayar = new JButton("BAYAR");
        bayar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        bayar.setBackground(new Color(25, 118, 210));
        bayar.setForeground(Color.WHITE);
        bayar.setFocusPainted(false);
        bayar.setPreferredSize(new Dimension(0, 44));
        bayar.addActionListener(e -> bayar());
        ringkasan.add(bayar, gbc);

        panel.add(ringkasan, BorderLayout.SOUTH);
        return panel;
    }

    private void tambahBarisRingkasan(JPanel panel, GridBagConstraints gbc,
            String label, JLabel nilai, boolean tebal) {
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        JLabel kiri = new JLabel(label);
        kiri.setFont(new Font("Segoe UI", tebal ? Font.BOLD : Font.PLAIN, tebal ? 16 : 13));
        nilai.setFont(new Font("Segoe UI", Font.BOLD, tebal ? 17 : 13));
        nilai.setHorizontalAlignment(JLabel.RIGHT);
        panel.add(kiri, gbc);

        gbc.gridx = 1;
        panel.add(nilai, gbc);
        gbc.gridy++;
    }

    private void aturTabel(JTable tabel) {
        tabel.setRowHeight(26);
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabel.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabel.setGridColor(new Color(230, 232, 236));
        tabel.setSelectionBackground(new Color(210, 230, 250));
        tabel.setSelectionForeground(Color.BLACK);
    }

    public void setShift(Shift shift) {
        this.shift = shift;
        this.transaksi = null;
        labelKasir.setText("Kasir: " + shift.getIdKasir()
                + "   |   Buka: " + shift.getWaktuBukaTeks());
        kolomCari.setText("");
        isiTabelBarang();
        modelKeranjang.setRowCount(0);
        perbaruiRingkasan();
    }

    private void isiTabelBarang() {
        modelBarang.setRowCount(0);
        for (Barang barang : daftarBarang) {
            if (!barang.isAktif()) {
                continue;
            }
            modelBarang.addRow(new Object[]{
                barang.getKodeBarang(),
                barang.getNamaBarang(),
                barang.getKategori(),
                FormatUang.rupiah(barang.getHargaJual()),
                barang.getStok()
            });
        }
    }

   
    public void refreshBarang() {
        isiTabelBarang();
        perbaruiRingkasan();
    }

    private void saring() {
        String teks = kolomCari.getText().trim();
        if (teks.isEmpty()) {
            sorterBarang.setRowFilter(null);
        } else {
            sorterBarang.setRowFilter(RowFilter.regexFilter(
                    "(?i)" + Pattern.quote(teks)
            ));
        }
    }

    private Barang barangTerpilih() {
        int baris = tabelBarang.getSelectedRow();
        if (baris < 0) {
            return null;
        }
        int model = tabelBarang.convertRowIndexToModel(baris);
        return daftarBarang.get(model);
    }

    private void tambahBarangTerpilih() {
        Barang barang = barangTerpilih();
        if (barang == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih barang pada daftar terlebih dahulu.",
                    "Belum ada barang dipilih",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!barang.isAktif()) {
            JOptionPane.showMessageDialog(this,
                    "Barang " + barang.getNamaBarang() + " sudah dinonaktifkan.",
                    "Barang tidak dijual",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (barang.getStok() <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Stok " + barang.getNamaBarang() + " habis.",
                    "Stok tidak mencukupi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int index = cariDiKeranjang(barang);

            if (index >= 0) {
                DetailTransaksi detail = transaksi.getDaftarBarang().get(index);
                transaksi.ubahJumlah(index, detail.getJumlah() + 1);
            } else {
                if (transaksi == null) {
                    transaksi = new Transaksi(NomorTransaksi.berikutnya());
                }
                transaksi.tambahBarang(new DetailTransaksi(barang, 1));
            }

            perbaruiKeranjang();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Transaksi ditolak",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private int cariDiKeranjang(Barang barang) {
        if (transaksi == null) {
            return -1;
        }
        List<DetailTransaksi> daftar = transaksi.getDaftarBarang();
        for (int i = 0; i < daftar.size(); i++) {
            if (daftar.get(i).getBarang() == barang) {
                return i;
            }
        }
        return -1;
    }

    private void perbaruiKeranjang() {
        modelKeranjang.setRowCount(0);

        if (transaksi != null) {
            for (DetailTransaksi detail : transaksi.getDaftarBarang()) {
                modelKeranjang.addRow(new Object[]{
                    detail.getBarang().getNamaBarang(),
                    detail.getJumlah(),
                    FormatUang.rupiah(detail.getBarang().getHargaJual()),
                    FormatUang.rupiah(detail.getSubtotal())
                });
            }
        }

        isiTabelBarang();
        perbaruiRingkasan();
    }

    private void perbaruiRingkasan() {
        double subtotal = 0;
        double diskon = 0;
        double total = 0;
        int jumlahItem = 0;

        if (transaksi != null) {
            subtotal = transaksi.hitungSubtotal();
            diskon = transaksi.hitungDiskon();
            total = transaksi.hitungTotal();
            for (DetailTransaksi detail : transaksi.getDaftarBarang()) {
                jumlahItem += detail.getJumlah();
            }
        }

        labelSubtotal.setText(FormatUang.rupiah(subtotal));
        labelDiskon.setText(diskon > 0
                ? "-" + FormatUang.rupiah(diskon)
                : FormatUang.rupiah(0));
        labelTotal.setText(FormatUang.rupiah(total));
        labelJumlahItem.setText(jumlahItem == 0
                ? "Keranjang kosong"
                : jumlahItem + " item dalam keranjang");
    }

    private void ubahJumlah() {
        if (transaksi == null || tabelKeranjang.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih barang di keranjang terlebih dahulu.",
                    "Belum ada barang dipilih",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int index = tabelKeranjang.getSelectedRow();
        int jumlahSekarang = transaksi.getDaftarBarang().get(index).getJumlah();
        String input = JOptionPane.showInputDialog(this,
                "Jumlah baru untuk "
                + transaksi.getDaftarBarang().get(index).getBarang().getNamaBarang() + ":",
                jumlahSekarang);

        if (input == null) {
            return;
        }

        try {
            int jumlahBaru = Integer.parseInt(input.trim());
            transaksi.ubahJumlah(index, jumlahBaru);
            perbaruiKeranjang();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Jumlah harus berupa angka bulat.",
                    "Format salah",
                    JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Jumlah ditolak",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void batalkanItem() {
        if (transaksi == null || tabelKeranjang.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih barang di keranjang terlebih dahulu.",
                    "Belum ada barang dipilih",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        transaksi.hapusBarang(tabelKeranjang.getSelectedRow());
        perbaruiKeranjang();
    }

    private void kosongkanKeranjang() {
        if (transaksi == null || transaksi.getDaftarBarang().isEmpty()) {
            return;
        }

        int jawab = JOptionPane.showConfirmDialog(this,
                "Kosongkan seluruh keranjang?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (jawab == JOptionPane.YES_OPTION) {
            while (!transaksi.getDaftarBarang().isEmpty()) {
                transaksi.hapusBarang(0);
            }
            perbaruiKeranjang();
        }
    }

    private void bayar() {
        if (transaksi == null || transaksi.getDaftarBarang().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Keranjang masih kosong.",
                    "Tidak ada transaksi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (shift == null) {
            JOptionPane.showMessageDialog(this,
                    "Shift belum dibuka.",
                    "Shift tidak aktif",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        double total = transaksi.hitungTotal();
        Pembayaran pembayaran = PembayaranDialog.tampilkan(
                (javax.swing.JFrame) javax.swing.SwingUtilities.getWindowAncestor(this),
                total
        );

        if (pembayaran == null) {
            return;
        }

        try {
            transaksi.bayar(pembayaran);
            shift.catatTransaksi(transaksi);
            frame.getAntrean().tambah(transaksi);
            frame.transaksiSelesai(transaksi);

            String teksStruk = Struk.buat(transaksi, shift.getIdKasir());
            String id = transaksi.getIdTransaksi();

            transaksi = null;
            perbaruiKeranjang();

            new StrukDialog(
                    (javax.swing.JFrame) javax.swing.SwingUtilities.getWindowAncestor(this),
                    teksStruk,
                    id
            ).setVisible(true);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Pembayaran gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
