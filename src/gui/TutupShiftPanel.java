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
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import model.Shift;


public class TutupShiftPanel extends JPanel {

    private final MainFrame frame;

    private final JLabel labelKasir = new JLabel("-");
    private final JLabel labelModal = new JLabel("Rp0");
    private final JLabel labelTunai = new JLabel("Rp0");
    private final JLabel labelNonTunai = new JLabel("Rp0");
    private final JLabel labelJumlah = new JLabel("0");
    private final JLabel labelSeharusnya = new JLabel("Rp0");
    private final JTextField kolomFisik = new JTextField(16);
    private final JTextArea hasil = new JTextArea(7, 40);
    private final JButton tombolTutup = new JButton("Hitung & Tutup Shift");
    private final JButton tombolBaru = new JButton("Buka Shift Baru");

    private Shift shift;

    public TutupShiftPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 12));
        setBackground(new Color(240, 253, 250));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel kartu = new JPanel(new GridBagLayout());
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(204, 251, 241)),
                BorderFactory.createEmptyBorder(18, 24, 18, 24)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel judul = new JLabel("TUTUP SHIFT & REKAP KAS");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 19));
        judul.setForeground(new Color(17, 94, 89));
        kartu.add(judul, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        tambahBaris(kartu, gbc, "Kasir", labelKasir);
        tambahBaris(kartu, gbc, "Modal awal", labelModal);
        tambahBaris(kartu, gbc, "Penjualan tunai", labelTunai);
        tambahBaris(kartu, gbc, "Penjualan QRIS/transfer", labelNonTunai);
        tambahBaris(kartu, gbc, "Jumlah transaksi", labelJumlah);
        tambahBaris(kartu, gbc, "Uang seharusnya di laci", labelSeharusnya);

        gbc.gridx = 0;
        kartu.add(new JLabel("Uang fisik di laci (Rp)"), gbc);
        gbc.gridx = 1;
        kartu.add(kolomFisik, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel tombol = new JPanel();
        tombol.setOpaque(false);
        tombolTutup.setBackground(new Color(13, 148, 136));
        tombolTutup.setForeground(Color.WHITE);
        tombolTutup.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tombolTutup.setFocusPainted(false);
        tombolTutup.addActionListener(e -> tutupShift());

        tombolBaru.setEnabled(false);
        tombolBaru.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tombolBaru.setFocusPainted(false);
        tombolBaru.addActionListener(e -> frame.shiftBaru());

        tombol.add(tombolTutup);
        tombol.add(tombolBaru);
        kartu.add(tombol, gbc);

        add(kartu, BorderLayout.NORTH);

        hasil.setEditable(false);
        hasil.setFont(new Font("Consolas", Font.PLAIN, 13));
        hasil.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane scroll = new JScrollPane(hasil);
        scroll.setBorder(BorderFactory.createTitledBorder("Hasil tutup shift"));
        add(scroll, BorderLayout.CENTER);
    }

    private void tambahBaris(JPanel panel, GridBagConstraints gbc,
            String label, JLabel nilai) {
        gbc.gridx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        nilai.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nilai.setHorizontalAlignment(JLabel.RIGHT);
        panel.add(nilai, gbc);
        gbc.gridy++;
    }

    public void setShift(Shift shift) {
        this.shift = shift;
        this.hasil.setText("");
        this.kolomFisik.setText("");
        this.kolomFisik.setEnabled(true);
        this.tombolTutup.setEnabled(true);
        this.tombolBaru.setEnabled(false);
        refresh();
    }

    public void refresh() {
        if (shift == null) {
            return;
        }

        labelKasir.setText(shift.getIdKasir());
        labelModal.setText(FormatUang.rupiah(shift.getModalAwal()));
        labelTunai.setText(FormatUang.rupiah(shift.getTotalTunai()));
        labelNonTunai.setText(FormatUang.rupiah(shift.getTotalNonTunai()));
        labelJumlah.setText(String.valueOf(shift.getJumlahTransaksi()));
        labelSeharusnya.setText(FormatUang.rupiah(shift.uangSeharusnya()));

        if (shift.isTerkunci()) {
            tombolTutup.setEnabled(false);
            kolomFisik.setEnabled(false);
            tombolBaru.setEnabled(true);
        }
    }

    private void tutupShift() {
        if (shift == null) {
            return;
        }
        if (shift.isTerkunci()) {
            JOptionPane.showMessageDialog(this,
                    "Shift sudah ditutup dan terkunci.",
                    "Shift terkunci",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        double fisik;
        try {
            fisik = Angka.uang(kolomFisik.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Uang fisik harus berupa angka, contoh 308050.",
                    "Format salah",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (fisik < 0) {
            JOptionPane.showMessageDialog(this,
                    "Uang fisik tidak boleh negatif.",
                    "Nilai tidak valid",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        double selisih = shift.hitungSelisih(fisik);
        String status = selisih == 0 ? "PAS"
                : (selisih > 0 ? "LEBIH" : "KURANG");

        int jawab = JOptionPane.showConfirmDialog(this,
                "Uang seharusnya: " + FormatUang.rupiah(shift.uangSeharusnya())
                + "\nUang fisik: " + FormatUang.rupiah(fisik)
                + "\nSelisih: " + FormatUang.rupiah(selisih) + " (" + status + ")"
                + "\n\nTutup shift sekarang? Rekap akan terkunci.",
                "Konfirmasi tutup shift",
                JOptionPane.YES_NO_OPTION);

        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            shift.tutup(fisik);
            hasil.setText(
                    "REKAP SHIFT " + shift.getIdKasir() + "\n"
                    + "Buka   : " + shift.getWaktuBukaTeks() + "\n"
                    + "Tutup  : " + shift.getWaktuTutupTeks() + "\n"
                    + "----------------------------------------\n"
                    + String.format("Modal awal            : %s%n", FormatUang.rupiah(shift.getModalAwal()))
                    + String.format("Penjualan tunai       : %s%n", FormatUang.rupiah(shift.getTotalTunai()))
                    + String.format("QRIS/transfer         : %s%n", FormatUang.rupiah(shift.getTotalNonTunai()))
                    + String.format("Jumlah transaksi      : %d%n", shift.getJumlahTransaksi())
                    + String.format("Uang seharusnya       : %s%n", FormatUang.rupiah(shift.uangSeharusnya()))
                    + String.format("Uang fisik            : %s%n", FormatUang.rupiah(shift.getUangFisik()))
                    + String.format("Selisih (%s)      : %s%n", status, FormatUang.rupiah(shift.getSelisih()))
                    + "----------------------------------------\n"
                    + "Shift terkunci. Rekap tidak dapat diubah."
            );
            refresh();
            frame.shiftDitutup();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Gagal menutup shift",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}