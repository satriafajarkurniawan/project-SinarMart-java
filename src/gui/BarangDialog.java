package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Barang;
import model.Gudang;


public class BarangDialog extends JDialog {

    private final Gudang gudang;
    private final Barang barang;
    private final boolean pemilik;
    private boolean tersimpan;

    private final JTextField kode = new JTextField(16);
    private final JTextField nama = new JTextField(16);
    private final JTextField kategori = new JTextField(16);
    private final JTextField satuan = new JTextField(16);
    private final JTextField hargaBeli = new JTextField(16);
    private final JTextField hargaJual = new JTextField(16);
    private final JTextField stok = new JTextField(16);
    private final JTextField stokMinimum = new JTextField(16);
    private final JCheckBox aktif = new JCheckBox("Barang aktif dijual");

    private BarangDialog(JFrame owner, Gudang gudang, Barang barang,
            boolean pemilik) {
        super(owner, barang == null ? "Tambah Barang" : "Ubah Barang", true);
        this.gudang = gudang;
        this.barang = barang;
        this.pemilik = pemilik;

        setLayout(new BorderLayout(0, 8));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBorder(BorderFactory.createEmptyBorder(14, 18, 8, 18));

        int baris = 0;
        tambahBaris(isi, baris++, "Kode barang", kode);
        tambahBaris(isi, baris++, "Nama barang", nama);
        tambahBaris(isi, baris++, "Kategori", kategori);
        tambahBaris(isi, baris++, "Satuan", satuan);
        tambahBaris(isi, baris++, "Harga beli (Rp)", hargaBeli);
        tambahBaris(isi, baris++, "Harga jual (Rp)", hargaJual);
        tambahBaris(isi, baris++, "Stok", stok);
        tambahBaris(isi, baris++, "Stok minimum", stokMinimum);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = baris;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 4, 4, 4);
        isi.add(aktif, gbc);

        JLabel catatan = new JLabel(
                "<html>Harga jual tidak boleh lebih rendah dari harga beli"
                + (pemilik ? " (pemilik dapat menyetujui pengecualian)." : ".")
                + "</html>"
        );
        catatan.setForeground(new Color(100, 106, 115));
        gbc.gridy++;
        gbc.gridwidth = 2;
        isi.add(catatan, gbc);

        add(isi, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton batal = new JButton("Batal");
        batal.addActionListener(e -> dispose());
        JButton simpan = new JButton("Simpan");
        simpan.setBackground(new Color(25, 118, 210));
        simpan.setForeground(Color.WHITE);
        simpan.setFocusPainted(false);
        simpan.addActionListener(e -> simpan());
        tombol.add(batal);
        tombol.add(simpan);
        add(tombol, BorderLayout.SOUTH);

        if (barang == null) {
            satuan.setText("pcs");
            stok.setText("0");
            stokMinimum.setText("5");
            aktif.setSelected(true);
        } else {
            isiData(barang);
        }

        pack();
        setLocationRelativeTo(owner);
    }

    public static boolean tampilkan(JFrame owner, Gudang gudang,
            Barang barang, boolean pemilik) {
        BarangDialog dialog = new BarangDialog(owner, gudang, barang, pemilik);
        dialog.setVisible(true);
        return dialog.tersimpan;
    }

    private void tambahBaris(JPanel panel, int baris, String label,
            JTextField field) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.gridx = 0;
        gbc.gridy = baris;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
    }

    private void isiData(Barang b) {
        kode.setText(b.getKodeBarang());
        kode.setEnabled(false);
        nama.setText(b.getNamaBarang());
        kategori.setText(b.getKategori());
        satuan.setText(b.getSatuan());
        hargaBeli.setText(Angka.tanpaDesimal(b.getHargaBeli()));
        hargaJual.setText(Angka.tanpaDesimal(b.getHargaJual()));
        stok.setText(String.valueOf(b.getStok()));
        stokMinimum.setText(String.valueOf(b.getStokMinimum()));
        aktif.setSelected(b.isAktif());
    }

    private void simpan() {
        String kodeBaru = kode.getText().trim();
        String namaBaru = nama.getText().trim();

        if (kodeBaru.isEmpty() || namaBaru.isEmpty()) {
            pesan("Kode dan nama barang harus diisi.");
            return;
        }

        try {
            double beli = angka(hargaBeli.getText());
            double jual = angka(hargaJual.getText());
            int jumlahStok = bilangan(stok.getText());
            int minimum = bilangan(stokMinimum.getText());

            if (beli < 0 || jual < 0 || jumlahStok < 0 || minimum < 0) {
                pesan("Harga dan stok tidak boleh negatif.");
                return;
            }
            if (!pemilik && jual < beli) {
                pesan("Harga jual tidak boleh lebih rendah dari harga beli.\n"
                        + "Pengecualian hanya dapat disetujui pemilik.");
                return;
            }

            if (barang == null) {
                Barang baru = new Barang(
                        kodeBaru, namaBaru,
                        kategori.getText().trim(),
                        satuan.getText().trim(),
                        beli, jual, jumlahStok, minimum
                );
                baru.setAktif(aktif.isSelected());
                gudang.tambah(baru);
            } else {
                barang.setNamaBarang(namaBaru);
                barang.setKategori(kategori.getText().trim());
                barang.setSatuan(satuan.getText().trim());
                barang.setHargaBeli(beli);
                barang.setHargaJual(jual);
                barang.setStok(jumlahStok);
                barang.setStokMinimum(minimum);
                barang.setAktif(aktif.isSelected());
                gudang.simpan();
            }

            tersimpan = true;
            dispose();
        } catch (NumberFormatException ex) {
            pesan("Harga dan stok harus berupa angka yang valid.");
        } catch (RuntimeException ex) {
            pesan(ex.getMessage());
        }
    }

    private double angka(String teks) {
        return Angka.uang(teks);
    }

    private int bilangan(String teks) {
        return Angka.bulat(teks);
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks,
                "Data tidak valid", JOptionPane.WARNING_MESSAGE);
    }
}
