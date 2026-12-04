package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Layar pembukaan shift: nama kasir dan modal awal laci.
 */
public class BukaShiftPanel extends JPanel {

    private final MainFrame frame;
    private final JTextField namaKasir = new JTextField(18);
    private final JTextField modalAwal = new JTextField(18);

    public BukaShiftPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 250));

        JPanel kartu = new JPanel(new GridBagLayout());
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 222)),
                BorderFactory.createEmptyBorder(24, 32, 24, 32)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel judul = new JLabel("BUKA SHIFT KASIR");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        judul.setHorizontalAlignment(SwingConstants.CENTER);
        kartu.add(judul, gbc);

        gbc.gridy++;
        JLabel sub = new JLabel("Masukkan nama kasir dan modal awal laci");
        sub.setForeground(new Color(100, 106, 115));
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        kartu.add(sub, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        kartu.add(new JLabel("Nama kasir"), gbc);
        gbc.gridy++;
        kartu.add(namaKasir, gbc);

        gbc.gridy++;
        kartu.add(new JLabel("Modal awal (Rp)"), gbc);
        gbc.gridy++;
        kartu.add(modalAwal, gbc);

        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 6, 6, 6);
        JButton tombol = new JButton("Buka Shift");
        tombol.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tombol.setBackground(new Color(25, 118, 210));
        tombol.setForeground(Color.WHITE);
        tombol.setFocusPainted(false);
        tombol.addActionListener(e -> bukaShift());
        kartu.add(tombol, gbc);

        add(kartu);
        namaKasir.setText("Rina");
        modalAwal.setText("200000");
    }

    private void bukaShift() {
        String nama = namaKasir.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama kasir harus diisi.",
                    "Data belum lengkap",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        double modal;
        try {
            modal = Angka.uang(modalAwal.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Modal awal harus berupa angka, contoh 200000.",
                    "Format salah",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        frame.bukaShift(nama, modal);
    }

    public void reset() {
        namaKasir.setText("");
        modalAwal.setText("200000");
        namaKasir.requestFocusInWindow();
    }
}
