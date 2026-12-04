package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import pembayaran.NonTunai;
import pembayaran.Pembayaran;
import pembayaran.Tunai;

/**
 * Dialog pembayaran: memilih metode, memasukkan nominal tunai, dan
 * menampilkan kembalian. Nominal kurang dari total ditolak.
 */
public class PembayaranDialog extends JDialog {

    private final double total;
    private final JComboBox<String> metode
            = new JComboBox<>(new String[]{"Tunai", "QRIS", "Transfer"});
    private final JTextField nominal = new JTextField(14);
    private final JLabel labelKembalian = new JLabel("Kembalian: Rp0");
    private Pembayaran hasil;

    private PembayaranDialog(JFrame owner, double total) {
        super(owner, "Pembayaran", true);
        this.total = total;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(0, 12));
        setResizable(false);

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBorder(BorderFactory.createEmptyBorder(18, 20, 10, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel judul = new JLabel("TOTAL BELANJA  " + FormatUang.rupiah(total));
        judul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        isi.add(judul, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        isi.add(new JLabel("Metode pembayaran"), gbc);
        gbc.gridy++;
        isi.add(metode, gbc);

        gbc.gridy++;
        isi.add(new JLabel("Nominal dibayar (Rp)"), gbc);
        gbc.gridy++;
        isi.add(nominal, gbc);

        gbc.gridy++;
        gbc.gridwidth = 2;
        labelKembalian.setFont(new Font("Segoe UI", Font.BOLD, 14));
        labelKembalian.setForeground(new Color(21, 101, 52));
        isi.add(labelKembalian, gbc);

        add(isi, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton batal = new JButton("Batal");
        batal.addActionListener(e -> dispose());
        JButton bayar = new JButton("Bayar");
        bayar.setBackground(new Color(25, 118, 210));
        bayar.setForeground(Color.WHITE);
        bayar.setFocusPainted(false);
        bayar.addActionListener(e -> prosesBayar());
        tombol.add(batal);
        tombol.add(bayar);
        add(tombol, BorderLayout.SOUTH);

        metode.addActionListener(e -> metodeBerubah());
        nominal.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                perbaruiKembalian();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                perbaruiKembalian();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                perbaruiKembalian();
            }
        });

        metodeBerubah();
        pack();
        setMinimumSize(new Dimension(380, getHeight()));
        setLocationRelativeTo(owner);
    }

    public static Pembayaran tampilkan(JFrame owner, double total) {
        PembayaranDialog dialog = new PembayaranDialog(owner, total);
        dialog.setVisible(true);
        return dialog.hasil;
    }

    private void metodeBerubah() {
        boolean tunai = "Tunai".equals(metode.getSelectedItem());
        nominal.setEnabled(tunai);

        if (tunai) {
            nominal.setText("");
            nominal.requestFocusInWindow();
        } else {
            nominal.setText(FormatUang.angka(total));
        }
        perbaruiKembalian();
    }

    private double bacaNominal() {
        try {
            return Angka.uang(nominal.getText());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private void perbaruiKembalian() {
        boolean tunai = "Tunai".equals(metode.getSelectedItem());
        double nilai = tunai ? bacaNominal() : total;

        if (tunai && nilai < 0) {
            labelKembalian.setForeground(new Color(180, 40, 40));
            labelKembalian.setText("Nominal belum valid");
        } else if (nilai < total) {
            labelKembalian.setForeground(new Color(180, 40, 40));
            labelKembalian.setText("Kurang " + FormatUang.rupiah(total - nilai));
        } else {
            labelKembalian.setForeground(new Color(21, 101, 52));
            labelKembalian.setText("Kembalian: " + FormatUang.rupiah(nilai - total));
        }
    }

    private void prosesBayar() {
        boolean tunai = "Tunai".equals(metode.getSelectedItem());
        double nilai = tunai ? bacaNominal() : total;

        if (nilai < 0) {
            JOptionPane.showMessageDialog(this,
                    "Nominal pembayaran harus berupa angka.",
                    "Format salah",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (nilai < total) {
            JOptionPane.showMessageDialog(this,
                    "Nominal pembayaran kurang " + FormatUang.rupiah(total - nilai)
                    + ". Pembayaran ditolak.",
                    "Pembayaran tidak mencukupi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (tunai) {
            hasil = new Tunai(nilai);
        } else {
            hasil = new NonTunai(total, (String) metode.getSelectedItem());
        }

        dispose();
    }
}
