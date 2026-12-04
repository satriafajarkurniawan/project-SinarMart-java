package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.ArsipPO;
import model.ArsipPenerimaan;
import model.Barang;
import model.Gudang;
import model.PenerimaanBarang;
import model.PurchaseOrder;

public class AdminPanel extends JPanel {

    private static final DateTimeFormatter FORMAT_WAKTU
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FORMAT_TGL
            = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final MainFrame frame;
    private final Gudang gudang;
    private final ArsipPenerimaan arsipPenerimaan;
    private final ArsipPO arsipPO;

    private final DefaultTableModel modelBarang;
    private final JTable tabelBarang;
    private final DefaultTableModel modelPO;
    private final JTable tabelPO;
    private final DefaultTableModel modelPenerimaan;
    private final DefaultTableModel modelMenipis;
    private final JComboBox<Barang> comboBarang = new JComboBox<>();
    private final JComboBox<Barang> comboBarangPO = new JComboBox<>();
    private final JComboBox<String> comboPemasokPO = new JComboBox<>(ArsipPO.DAFTAR_PEMASOK);
    private final JComboBox<String> comboMetodeBayarPO
            = new JComboBox<>(new String[]{"TUNAI", "UTANG_DAGANG"});
    private final JTextField jumlahOrderPO = new JTextField(10);

    private final JTextField jumlahDiterima = new JTextField(10);
    private final JTextField jumlahRusak = new JTextField(10);
    private final JTextField supplier = new JTextField(16);
    private final JTextField noFaktur = new JTextField(16);

    public AdminPanel(MainFrame frame, Gudang gudang,
            ArsipPenerimaan arsipPenerimaan, ArsipPO arsipPO) {
        this.frame = frame;
        this.gudang = gudang;
        this.arsipPenerimaan = arsipPenerimaan;
        this.arsipPO = arsipPO;

        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTabbedPane tab = new JTabbedPane();
        tab.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        modelBarang = modelBaru(
                new Object[]{"Kode", "Nama", "Kategori", "Satuan",
                    "Harga Beli", "Harga Jual", "Stok", "Min", "Status"});
        tabelBarang = tabelBaru(modelBarang);
        tab.addTab("Data Barang", buatTabBarang());

        modelPO = modelBaru(
                new Object[]{"No. PO", "Tgl Order", "Pemasok", "Barang",
                    "Order", "Total", "Pembayaran", "Jatuh Tempo", "Baik", "Rusak", "Status"});
        tabelPO = tabelBaru(modelPO);
        tab.addTab("Purchase Order (PO)", buatTabPO());

        modelPenerimaan = modelBaru(
                new Object[]{"Waktu", "ID", "Kode", "Barang",
                    "Baik", "Rusak", "Pemasok", "Faktur"});
        tab.addTab("Barang Masuk", buatTabPenerimaan());

        modelMenipis = modelBaru(
                new Object[]{"Kode", "Nama", "Stok", "Stok Minimum", "Satuan"});
        tab.addTab("Stok Menipis", buatTabMenipis());

        add(tab, BorderLayout.CENTER);
        refresh();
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
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return tabel;
    }

    private JPanel buatTabBarang() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JScrollPane scroll = new JScrollPane(tabelBarang);
        scroll.setBorder(BorderFactory.createTitledBorder(
                "Master barang (harga jual tidak boleh di bawah harga beli)"));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tombol.setOpaque(false);

        JButton tambah = new JButton("Tambah Barang");
        tambah.addActionListener(e -> {
            if (BarangDialog.tampilkan(frame, gudang, null, frame.isPemilik())) {
                frame.dataBerubah();
            }
        });

        JButton ubah = new JButton("Ubah");
        ubah.addActionListener(e -> {
            Barang barang = barangTerpilih();
            if (barang == null) {
                peringatan("Pilih barang terlebih dahulu.");
                return;
            }
            if (BarangDialog.tampilkan(frame, gudang, barang, frame.isPemilik())) {
                frame.dataBerubah();
            }
        });

        JButton aktif = new JButton("Aktif / Nonaktif");
        aktif.addActionListener(e -> {
            Barang barang = barangTerpilih();
            if (barang == null) {
                peringatan("Pilih barang terlebih dahulu.");
                return;
            }
            barang.setAktif(!barang.isAktif());
            gudang.simpan();
            frame.dataBerubah();
        });

        JButton segarkan = new JButton("Segarkan");
        segarkan.addActionListener(e -> refresh());

        tombol.add(tambah);
        tombol.add(ubah);
        tombol.add(aktif);
        tombol.add(segarkan);
        panel.add(tombol, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatTabPO() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 220, 226)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        gbc.gridx = 0;
        form.add(new JLabel("Barang"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        form.add(comboBarangPO, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        form.add(new JLabel("Pemasok (12 Tetap)"), gbc);
        gbc.gridx = 1;
        form.add(comboPemasokPO, gbc);
        gbc.gridx = 2;
        form.add(new JLabel("Jumlah order"), gbc);
        gbc.gridx = 3;
        form.add(jumlahOrderPO, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        form.add(new JLabel("Pembayaran pengadaan"), gbc);
        gbc.gridx = 1;
        form.add(comboMetodeBayarPO, gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 2;
        JButton buatPoBtn = new JButton("Terbitkan Dokumen PO");
        buatPoBtn.setBackground(new Color(15, 118, 110));
        buatPoBtn.setForeground(Color.WHITE);
        buatPoBtn.setFocusPainted(false);
        buatPoBtn.addActionListener(e -> terbitkanPO());
        form.add(buatPoBtn, gbc);

        panel.add(form, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(tabelPO);
        scroll.setBorder(BorderFactory.createTitledBorder("Daftar Purchase Order (PO) & Kartu Utang Dagang"));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        bawah.setOpaque(false);

        JButton terimaPoBtn = new JButton("Terima Fisik PO (Pisah Baik/Rusak)");
        terimaPoBtn.addActionListener(e -> prosesTerimaPO());

        JButton verifRusakBtn = new JButton("Verifikasi Pemilik & Retur Pemasok");
        verifRusakBtn.addActionListener(e -> prosesVerifikasiRusakPO());

        bawah.add(terimaPoBtn);
        bawah.add(verifRusakBtn);
        panel.add(bawah, BorderLayout.SOUTH);

        return panel;
    }

    private void terbitkanPO() {
        Barang barang = (Barang) comboBarangPO.getSelectedItem();
        if (barang == null) {
            peringatan("Pilih barang terlebih dahulu.");
            return;
        }
        try {
            int qty = Integer.parseInt(jumlahOrderPO.getText().trim());
            String pemasok = (String) comboPemasokPO.getSelectedItem();
            String metode = (String) comboMetodeBayarPO.getSelectedItem();

            PurchaseOrder po = arsipPO.buatPO(barang, pemasok, qty, metode);
            jumlahOrderPO.setText("");
            refresh();

            JOptionPane.showMessageDialog(this,
                    "Dokumen PO berhasil diterbitkan.\n"
                    + "Nomor PO: " + po.getNomorPo() + "\n"
                    + "Pembayaran: " + po.getMetodeBayar()
                    + ("UTANG_DAGANG".equals(po.getMetodeBayar())
                            ? " (Jatuh tempo: " + po.getJatuhTempo().format(FORMAT_TGL) + ")" : "")
                    + "\nStatus: " + po.getStatus(),
                    "PO Diterbitkan",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            peringatan("Jumlah order harus berupa angka bulat.");
        } catch (RuntimeException ex) {
            peringatan(ex.getMessage());
        }
    }

    private void prosesTerimaPO() {
        int baris = tabelPO.getSelectedRow();
        if (baris < 0) {
            peringatan("Pilih dokumen PO pada tabel terlebih dahulu.");
            return;
        }
        PurchaseOrder po = arsipPO.getDaftar().get(baris);
        if (!"MENUNGGU_PENERIMAAN".equals(po.getStatus())) {
            peringatan("PO ini sudah diproses penerimaannya (Status: " + po.getStatus() + ").");
            return;
        }

        String baikStr = JOptionPane.showInputDialog(this,
                "Total Order: " + po.getJumlahOrder() + " " + po.getNamaBarang()
                + "\nMasukkan jumlah kondisi BAIK:",
                po.getJumlahOrder());
        if (baikStr == null) {
            return;
        }

        String rusakStr = JOptionPane.showInputDialog(this,
                "Masukkan jumlah kondisi RUSAK / PENYOK:",
                "0");
        if (rusakStr == null) {
            return;
        }

        try {
            int baik = Integer.parseInt(baikStr.trim());
            int rusak = Integer.parseInt(rusakStr.trim());
            arsipPO.terimaPO(po, baik, rusak, gudang);
            frame.dataBerubah();
            refresh();

            JOptionPane.showMessageDialog(this,
                    "Penerimaan PO dicatat.\n"
                    + "Baik (masuk stok jual): " + baik + "\n"
                    + "Rusak (ditahan): " + rusak + "\n"
                    + "Status PO: " + po.getStatus(),
                    "Penerimaan PO",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            peringatan("Jumlah baik dan rusak harus berupa angka bulat.");
        } catch (RuntimeException ex) {
            peringatan(ex.getMessage());
        }
    }

    private void prosesVerifikasiRusakPO() {
        int baris = tabelPO.getSelectedRow();
        if (baris < 0) {
            peringatan("Pilih dokumen PO berstatus VERIFIKASI_RUSAK terlebih dahulu.");
            return;
        }
        PurchaseOrder po = arsipPO.getDaftar().get(baris);
        try {
            arsipPO.verifikasiReturPemasok(po, frame.isPemilik());
            refresh();
            JOptionPane.showMessageDialog(this,
                    "Verifikasi pemilik berhasil.\n"
                    + po.getJumlahRusakDiterima() + " unit rusak pada " + po.getNomorPo()
                    + " dicatat sebagai RETUR PEMASOK dan kebutuhan pengadaan diperbarui.",
                    "Verifikasi Pemilik Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Verifikasi Ditolak",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel buatTabPenerimaan() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 220, 226)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        gbc.gridx = 0;
        form.add(new JLabel("Barang"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        form.add(comboBarang, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        form.add(new JLabel("Jumlah diterima"), gbc);
        gbc.gridx = 1;
        form.add(jumlahDiterima, gbc);
        gbc.gridx = 2;
        form.add(new JLabel("Jumlah rusak"), gbc);
        gbc.gridx = 3;
        form.add(jumlahRusak, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        form.add(new JLabel("Pemasok"), gbc);
        gbc.gridx = 1;
        form.add(supplier, gbc);
        gbc.gridx = 2;
        form.add(new JLabel("No. faktur"), gbc);
        gbc.gridx = 3;
        form.add(noFaktur, gbc);

        gbc.gridy++;
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        JButton catat = new JButton("Catat Barang Masuk");
        catat.setBackground(new Color(25, 118, 210));
        catat.setForeground(Color.WHITE);
        catat.setFocusPainted(false);
        catat.addActionListener(e -> catatPenerimaan());
        form.add(catat, gbc);

        JLabel info = new JLabel(
                "Stok bertambah hanya dari barang baik. Barang rusak dicatat terpisah.");
        info.setForeground(new Color(100, 106, 115));
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        form.add(info, gbc);

        panel.add(form, BorderLayout.NORTH);

        JTable tabel = tabelBaru(modelPenerimaan);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createTitledBorder("Riwayat penerimaan"));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatTabMenipis() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTable tabel = tabelBaru(modelMenipis);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createTitledBorder(
                "Barang dengan stok di bawah/sama dengan batas minimum"));
        panel.add(scroll, BorderLayout.CENTER);

        JButton segarkan = new JButton("Segarkan");
        segarkan.addActionListener(e -> refresh());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.setOpaque(false);
        bawah.add(segarkan);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    public void refresh() {
        Barang terpilih = (Barang) comboBarang.getSelectedItem();
        Barang terpilihPO = (Barang) comboBarangPO.getSelectedItem();

        modelBarang.setRowCount(0);
        for (Barang b : gudang.getDaftar()) {
            modelBarang.addRow(new Object[]{
                b.getKodeBarang(),
                b.getNamaBarang(),
                b.getKategori(),
                b.getSatuan(),
                FormatUang.rupiah(b.getHargaBeli()),
                FormatUang.rupiah(b.getHargaJual()),
                b.getStok(),
                b.getStokMinimum(),
                b.isAktif() ? "Aktif" : "Nonaktif"
            });
        }

        modelPO.setRowCount(0);
        for (PurchaseOrder po : arsipPO.getDaftar()) {
            modelPO.addRow(new Object[]{
                po.getNomorPo(),
                po.getTanggalOrder().format(FORMAT_WAKTU),
                po.getPemasok(),
                po.getNamaBarang(),
                po.getJumlahOrder(),
                FormatUang.rupiah(po.getTotalNominal()),
                po.getMetodeBayar(),
                po.getJatuhTempo().format(FORMAT_TGL),
                po.getJumlahBaikDiterima(),
                po.getJumlahRusakDiterima(),
                po.getStatus()
            });
        }

        modelMenipis.setRowCount(0);
        for (Barang b : gudang.getStokMenipis()) {
            modelMenipis.addRow(new Object[]{
                b.getKodeBarang(),
                b.getNamaBarang(),
                b.getStok(),
                b.getStokMinimum(),
                b.getSatuan()
            });
        }

        modelPenerimaan.setRowCount(0);
        for (PenerimaanBarang p : arsipPenerimaan.getDaftar()) {
            modelPenerimaan.addRow(new Object[]{
                p.getWaktu().format(FORMAT_WAKTU),
                p.getIdPenerimaan(),
                p.getKodeBarang(),
                p.getNamaBarang(),
                p.getJumlahBaik(),
                p.getJumlahRusak(),
                p.getSupplier(),
                p.getNoFaktur()
            });
        }

        comboBarang.removeAllItems();
        comboBarangPO.removeAllItems();
        for (Barang b : gudang.getDaftar()) {
            comboBarang.addItem(b);
            comboBarangPO.addItem(b);
        }
        if (terpilih != null) {
            for (int i = 0; i < comboBarang.getItemCount(); i++) {
                Barang b = comboBarang.getItemAt(i);
                if (b.getKodeBarang().equalsIgnoreCase(terpilih.getKodeBarang())) {
                    comboBarang.setSelectedIndex(i);
                    break;
                }
            }
        }
        if (terpilihPO != null) {
            for (int i = 0; i < comboBarangPO.getItemCount(); i++) {
                Barang b = comboBarangPO.getItemAt(i);
                if (b.getKodeBarang().equalsIgnoreCase(terpilihPO.getKodeBarang())) {
                    comboBarangPO.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private Barang barangTerpilih() {
        int baris = tabelBarang.getSelectedRow();
        if (baris < 0) {
            return null;
        }
        return gudang.getDaftar().get(baris);
    }

    private void catatPenerimaan() {
        Barang barang = (Barang) comboBarang.getSelectedItem();
        if (barang == null) {
            peringatan("Pilih barang yang diterima.");
            return;
        }

        try {
            int total = Integer.parseInt(jumlahDiterima.getText().trim());
            int rusak = jumlahRusak.getText().trim().isEmpty()
                    ? 0 : Integer.parseInt(jumlahRusak.getText().trim());

            PenerimaanBarang p = arsipPenerimaan.catat(
                    barang, total, rusak,
                    supplier.getText(), noFaktur.getText(), gudang
            );

            jumlahDiterima.setText("");
            jumlahRusak.setText("");
            noFaktur.setText("");

            frame.dataBerubah();
            refresh();

            JOptionPane.showMessageDialog(this,
                    "Barang masuk dicatat.\n"
                    + "Baik: " + p.getJumlahBaik()
                    + ", rusak: " + p.getJumlahRusak()
                    + "\nStok " + barang.getNamaBarang()
                    + " sekarang: " + barang.getStok(),
                    "Penerimaan berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            peringatan("Jumlah diterima dan rusak harus berupa angka bulat.");
        } catch (RuntimeException ex) {
            peringatan(ex.getMessage());
        }
    }

    private void peringatan(String teks) {
        JOptionPane.showMessageDialog(this, teks,
                "Perhatian", JOptionPane.WARNING_MESSAGE);
    }
}