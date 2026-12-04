package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.AntreanKirim;

/**
 * Riwayat transaksi lokal beserta status kirim dan log simulasi server.
 */
public class RiwayatPanel extends JPanel {

    private final MainFrame frame;
    private final DefaultTableModel model;
    private final JTable tabel;
    private final JLabel ringkasan = new JLabel();
    private final JTextArea logServer = new JTextArea();

    public RiwayatPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 8));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        model = new DefaultTableModel(
                new Object[]{"No", "ID Transaksi", "Waktu", "Total", "Status", "Kunci Unik"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(28);
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabel.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabel.setGridColor(new Color(230, 232, 236));
        tabel.setSelectionBackground(new Color(210, 230, 250));
        tabel.setSelectionForeground(Color.BLACK);
        tabel.setDefaultRenderer(Object.class, new RendererStatus());

        JScrollPane scrollTabel = new JScrollPane(tabel);
        scrollTabel.setBorder(BorderFactory.createTitledBorder("Riwayat transaksi lokal"));

        logServer.setEditable(false);
        logServer.setFont(new Font("Consolas", Font.PLAIN, 12));
        logServer.setBackground(new Color(250, 250, 250));
        JScrollPane scrollLog = new JScrollPane(logServer);
        scrollLog.setBorder(BorderFactory.createTitledBorder("Log Layanan Server"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollTabel, scrollLog);
        split.setResizeWeight(0.7);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);

        ringkasan.setForeground(new Color(80, 86, 95));
        bawah.add(ringkasan, BorderLayout.WEST);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        JButton muat = new JButton("Muat Ulang");
        muat.addActionListener(e -> refresh());
        JButton kirim = new JButton("Kirim Ulang Antrean");
        kirim.addActionListener(e -> frame.kirimUlang());
        tombol.add(muat);
        tombol.add(kirim);
        bawah.add(tombol, BorderLayout.EAST);

        add(bawah, BorderLayout.SOUTH);
    }

    public void refresh() {
        List<AntreanKirim.Item> daftar = frame.getAntrean().getDaftar();
        model.setRowCount(0);

        int no = 1;
        for (AntreanKirim.Item item : daftar) {
            model.addRow(new Object[]{
                no++,
                item.getId(),
                item.getWaktu(),
                FormatUang.rupiah(item.getTotal()),
                item.getStatus(),
                item.getKunciSingkat()
            });
        }

        int menunggu = frame.getAntrean().jumlahMenunggu();
        int terkirim = frame.getAntrean().jumlahTerkirim();
        ringkasan.setText("Menunggu kirim: " + menunggu
                + "   |   Terkirim: " + terkirim
                + "   |   Server: " + (frame.getServer().isOnline() ? "ONLINE" : "OFFLINE"));

        StringBuilder sb = new StringBuilder();
        for (String baris : frame.getServer().getLog()) {
            sb.append(baris).append('\n');
        }
        if (sb.length() == 0) {
            sb.append("Belum ada aktivitas pengiriman.\n");
        }
        logServer.setText(sb.toString());
        logServer.setCaretPosition(logServer.getDocument().getLength());
    }

    private class RendererStatus extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            if (!isSelected) {
                Object status = table.getValueAt(row, 4);
                if (AntreanKirim.MENUNGGU.equals(status)) {
                    c.setBackground(new Color(255, 243, 224));
                    c.setForeground(new Color(150, 75, 0));
                } else {
                    c.setBackground(new Color(232, 245, 233));
                    c.setForeground(new Color(21, 101, 52));
                }
            }
            return c;
        }
    }
}
