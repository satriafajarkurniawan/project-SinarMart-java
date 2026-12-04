package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;


public class StrukDialog extends JDialog {

    private final String teks;
    private final String idTransaksi;

    public StrukDialog(JFrame owner, String teks, String idTransaksi) {
        super(owner, "Struk " + idTransaksi, true);
        this.teks = teks;
        this.idTransaksi = idTransaksi;

        setLayout(new BorderLayout(0, 8));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTextArea area = new JTextArea(teks);
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        add(scroll, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        JLabel info = new JLabel("  Struk tercetak satu kali. Simpan sebagai berkas .txt bila diperlukan.");
        info.setForeground(new Color(100, 106, 115));
        bawah.add(info, BorderLayout.WEST);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton simpan = new JButton("Simpan .txt");
        simpan.addActionListener(e -> simpan());
        JButton tutup = new JButton("Tutup");
        tutup.addActionListener(e -> dispose());
        tombol.add(simpan);
        tombol.add(tutup);
        bawah.add(tombol, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);

        setSize(430, 560);
        setLocationRelativeTo(owner);
    }

    private void simpan() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan struk");
        chooser.setSelectedFile(new java.io.File(idTransaksi + ".txt"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path tujuan = chooser.getSelectedFile().toPath();
        if (!tujuan.getFileName().toString().toLowerCase().endsWith(".txt")) {
            tujuan = Path.of(tujuan.toString() + ".txt");
        }

        try {
            Files.writeString(tujuan, teks, StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this,
                    "Struk disimpan di:\n" + tujuan.toAbsolutePath(),
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan struk: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
