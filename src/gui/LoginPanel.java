package gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import model.Peran;


public class LoginPanel extends JPanel {

    private final MainFrame frame;
    private final JTextField nama = new JTextField(18);
    private final JComboBox<Peran> peran
            = new JComboBox<>(Peran.values());
    private final JLabel keterangan = new JLabel();

    public LoginPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 250));

        JPanel kartu = new JPanel(new GridBagLayout());
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 222)),
                BorderFactory.createEmptyBorder(24, 36, 24, 36)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel judul = new JLabel("SINARMART POS");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 24));
        judul.setHorizontalAlignment(SwingConstants.CENTER);
        kartu.add(judul, gbc);

        gbc.gridy++;
        JLabel sub = new JLabel("Masuk sesuai hak akses pengguna");
        sub.setForeground(new Color(100, 106, 115));
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        kartu.add(sub, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        kartu.add(new JLabel("Nama pengguna"), gbc);
        gbc.gridy++;
        kartu.add(nama, gbc);

        gbc.gridy++;
        kartu.add(new JLabel("Peran"), gbc);
        gbc.gridy++;
        kartu.add(peran, gbc);

        gbc.gridy++;
        gbc.gridwidth = 2;
        keterangan.setForeground(new Color(80, 86, 95));
        keterangan.setHorizontalAlignment(SwingConstants.CENTER);
        kartu.add(keterangan, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(16, 6, 6, 6);
        JButton masuk = new JButton("Masuk");
        masuk.setFont(new Font("Segoe UI", Font.BOLD, 14));
        masuk.setBackground(new Color(25, 118, 210));
        masuk.setForeground(Color.WHITE);
        masuk.setFocusPainted(false);
        masuk.addActionListener(e -> login());
        kartu.add(masuk, gbc);

        add(kartu);

        peran.addActionListener(e -> perbaruiKeterangan());
        perbaruiKeterangan();
        nama.setText("Satria");
    }

    private void perbaruiKeterangan() {
        Peran p = (Peran) peran.getSelectedItem();
        if (p == null) {
            keterangan.setText("");
            return;
        }

        switch (p) {
            case KASIR:
                keterangan.setText("Kasir: transaksi, pembayaran, riwayat, dan tutup kasir");
                if (nama.getText().isBlank()) {
                    nama.setText("Satria");
                }
                break;
            case ADMIN_GUDANG:
                keterangan.setText("Admin gudang: kelola barang, stok, dan barang masuk");
                if (nama.getText().isBlank() || nama.getText().equals("Satria")) {
                    nama.setText("Budi");
                }
                break;
            default:
                keterangan.setText("Pemilik: semua menu, retur, dan laporan penjualan");
                if (nama.getText().isBlank() || nama.getText().equals("Budi")) {
                    nama.setText("Pak Hadi");
                }
                break;
        }
    }

    private void login() {
        String namaPengguna = nama.getText().trim();
        Peran p = (Peran) peran.getSelectedItem();

        if (namaPengguna.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama pengguna harus diisi.",
                    "Data belum lengkap",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        frame.login(namaPengguna, p);
    }

    public void reset() {
        peran.setSelectedItem(Peran.KASIR);
        nama.setText("Satria");
        perbaruiKeterangan();
        nama.requestFocusInWindow();
    }
}
