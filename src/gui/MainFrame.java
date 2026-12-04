package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import model.AntreanKirim;
import model.ArsipPO;
import model.ArsipPenerimaan;
import model.Barang;
import model.Gudang;
import model.Peran;
import model.Pengguna;
import model.ReturService;
import model.RiwayatPenjualan;
import model.Shift;
import model.Transaksi;
import server.LayananServer;

public class MainFrame extends JFrame {

    public static final String LOGIN = "LOGIN";
    public static final String BUKA = "BUKA";
    public static final String KASIR = "KASIR";
    public static final String RIWAYAT = "RIWAYAT";
    public static final String TUTUP = "TUTUP";
    public static final String ADMIN = "ADMIN";
    public static final String LAPORAN = "LAPORAN";
    public static final String RETUR = "RETUR";

    // Palet Warna Tema Emerald / Teal Modern
    private static final Color WARNA_SIDEBAR = new Color(17, 94, 89);      // Teal Gelap
    private static final Color WARNA_TOMBOL_NAV = new Color(15, 118, 110); // Teal Sedang
    private static final Color WARNA_HEADER_ATAS = new Color(240, 253, 250); // Mint Lembut
    private static final Color WARNA_TEKS_GELAP = new Color(19, 78, 74);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    private final AntreanKirim antrean = new AntreanKirim();
    private final LayananServer server = new LayananServer();
    private final Gudang gudang = new Gudang();
    private final RiwayatPenjualan riwayatPenjualan = new RiwayatPenjualan();
    private final ReturService returService = new ReturService();
    private final ArsipPenerimaan arsipPenerimaan = new ArsipPenerimaan();
    private final ArsipPO arsipPO = new ArsipPO();

    private final JLabel statusKoneksi = new JLabel();
    private final JLabel infoBawah = new JLabel();
    private final JButton tombolKoneksi = new JButton();

    private final JButton navKasir = new JButton("  Transaksi Kasir");
    private final JButton navRiwayat = new JButton("  Riwayat Lokal");
    private final JButton navTutup = new JButton("  Tutup Shift");
    private final JButton navBarang = new JButton("  Data Barang");
    private final JButton navLaporan = new JButton("  Laporan Penjualan");
    private final JButton navRetur = new JButton("  Retur Barang");
    private final JButton navKeluar = new JButton("  Keluar Akun");

    private final LoginPanel loginPanel;
    private final BukaShiftPanel bukaPanel;
    private final KasirPanel kasirPanel;
    private final RiwayatPanel riwayatPanel;
    private final TutupShiftPanel tutupPanel;
    private final AdminPanel adminPanel;
    private final LaporanPanel laporanPanel;
    private final ReturPanel returPanel;

    private Pengguna pengguna;
    private Shift shift;

    public MainFrame() {
        setTitle("Sistem POS Toko Sinar Mart — Satria Fajar Kurniawan (XI RPL)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setMinimumSize(new Dimension(1100, 700));
        setSize(1220, 780);

        loginPanel = new LoginPanel(this);
        bukaPanel = new BukaShiftPanel(this);
        kasirPanel = new KasirPanel(this, gudang.getDaftar());
        riwayatPanel = new RiwayatPanel(this);
        tutupPanel = new TutupShiftPanel(this);
        adminPanel = new AdminPanel(this, gudang, arsipPenerimaan, arsipPO);
        laporanPanel = new LaporanPanel(this);
        returPanel = new ReturPanel(this);

        cards.add(loginPanel, LOGIN);
        cards.add(bukaPanel, BUKA);
        cards.add(kasirPanel, KASIR);
        cards.add(riwayatPanel, RIWAYAT);
        cards.add(tutupPanel, TUTUP);
        cards.add(adminPanel, ADMIN);
        cards.add(laporanPanel, LAPORAN);
        cards.add(returPanel, RETUR);

        add(buatSidebar(), BorderLayout.WEST);

        JPanel areaKanan = new JPanel(new BorderLayout());
        areaKanan.add(buatTopBar(), BorderLayout.NORTH);
        areaKanan.add(cards, BorderLayout.CENTER);
        areaKanan.add(buatStatusBawah(), BorderLayout.SOUTH);

        add(areaKanan, BorderLayout.CENTER);

        tampilkan(LOGIN);
        perbaruiHeader();
        setLocationRelativeTo(null);
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(WARNA_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(215, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 20, 14));

        JLabel logo = new JLabel("SINAR MART");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 21));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Point of Sale System");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(153, 246, 228));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(2));
        sidebar.add(sub);
        sidebar.add(Box.createVerticalStrut(24));

        siapkanTombolNav(navKasir, KASIR);
        siapkanTombolNav(navRiwayat, RIWAYAT);
        siapkanTombolNav(navTutup, TUTUP);
        siapkanTombolNav(navBarang, ADMIN);
        siapkanTombolNav(navLaporan, LAPORAN);
        siapkanTombolNav(navRetur, RETUR);

        sidebar.add(navKasir);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navRiwayat);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navTutup);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navBarang);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navLaporan);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navRetur);

        sidebar.add(Box.createVerticalGlue());

        siapkanTombolNav(navKeluar, null);
        navKeluar.setBackground(new Color(153, 27, 27));
        navKeluar.addActionListener(e -> logout());
        sidebar.add(navKeluar);

        return sidebar;
    }

    private JPanel buatTopBar() {
        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setBackground(WARNA_HEADER_ATAS);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(204, 251, 241)),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        JLabel judulHalaman = new JLabel("Aplikasi Kasir & Manajemen Toko Sinar Mart");
        judulHalaman.setFont(new Font("Segoe UI", Font.BOLD, 15));
        judulHalaman.setForeground(WARNA_TEKS_GELAP);
        topBar.add(judulHalaman, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);

        statusKoneksi.setOpaque(true);
        statusKoneksi.setForeground(Color.WHITE);
        statusKoneksi.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusKoneksi.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        statusKoneksi.setHorizontalAlignment(SwingConstants.CENTER);

        tombolKoneksi.setFocusPainted(false);
        tombolKoneksi.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tombolKoneksi.setBackground(Color.WHITE);
        tombolKoneksi.setForeground(WARNA_TEKS_GELAP);
        tombolKoneksi.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombolKoneksi.addActionListener(e -> toggleKoneksi());

        kanan.add(statusKoneksi);
        kanan.add(tombolKoneksi);
        topBar.add(kanan, BorderLayout.EAST);

        return topBar;
    }

    private void siapkanTombolNav(JButton tombol, String kartu) {
        tombol.setFocusPainted(false);
        tombol.setBackground(WARNA_TOMBOL_NAV);
        tombol.setForeground(Color.WHITE);
        tombol.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tombol.setHorizontalAlignment(SwingConstants.LEFT);
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tombol.setPreferredSize(new Dimension(185, 38));
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombol.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        if (kartu == null) {
            return;
        }

        tombol.addActionListener(e -> {
            if ((KASIR.equals(kartu) || TUTUP.equals(kartu)) && shift == null) {
                if (pengguna != null && pengguna.isPemilik() && KASIR.equals(kartu)) {
                    bukaPanel.reset();
                    tampilkan(BUKA);
                    return;
                }
                JOptionPane.showMessageDialog(this,
                        "Buka shift terlebih dahulu sebagai kasir.",
                        "Shift belum aktif",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            tampilkan(kartu);
        });
    }

    private JPanel buatStatusBawah() {
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(WARNA_HEADER_ATAS);
        bawah.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(204, 251, 241)),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)
        ));
        infoBawah.setFont(new Font("Segoe UI", Font.BOLD, 12));
        infoBawah.setForeground(WARNA_TEKS_GELAP);
        bawah.add(infoBawah, BorderLayout.WEST);

        JLabel versi = new JLabel("Satria Fajar Kurniawan | XI RPL");
        versi.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        versi.setForeground(new Color(15, 118, 110));
        bawah.add(versi, BorderLayout.EAST);
        return bawah;
    }

    public void login(String nama, Peran peran) {
        try {
            pengguna = new Pengguna(nama, peran);
            shift = null;
            perbaruiHeader();

            if (peran == Peran.KASIR) {
                bukaPanel.reset();
                tampilkan(BUKA);
            } else if (peran == Peran.ADMIN_GUDANG) {
                adminPanel.refresh();
                tampilkan(ADMIN);
            } else {
                laporanPanel.refresh();
                tampilkan(LAPORAN);
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Login gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        if (pengguna == null) {
            return;
        }

        if (shift != null && !shift.isTerkunci()) {
            JOptionPane.showMessageDialog(this,
                    "Tutup shift terlebih dahulu sebelum keluar.",
                    "Shift masih terbuka",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        shift = null;
        pengguna = null;
        loginPanel.reset();
        tampilkan(LOGIN);
        perbaruiHeader();
    }

    public void bukaShift(String namaKasir, double modalAwal) {
        if (pengguna == null
                || (!pengguna.isKasir() && !pengguna.isPemilik())) {
            JOptionPane.showMessageDialog(this,
                    "Hanya kasir atau pemilik yang dapat membuka shift.",
                    "Akses ditolak",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            shift = Shift.buka(namaKasir, modalAwal);
            kasirPanel.setShift(shift);
            tutupPanel.setShift(shift);
            riwayatPanel.refresh();
            perbaruiHeader();
            tampilkan(KASIR);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Shift gagal dibuka",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void transaksiSelesai(Transaksi transaksi) {
        if (transaksi != null && transaksi.isLunas()) {
            riwayatPenjualan.tambah(transaksi);
            gudang.simpan();
        }

        if (server.isOnline()) {
            antrean.kirimSemua(server);
        }

        dataBerubah();
    }

    public void dataBerubah() {
        gudang.simpan();
        kasirPanel.refreshBarang();
        adminPanel.refresh();
        laporanPanel.refresh();
        returPanel.refresh();
        riwayatPanel.refresh();
        perbaruiHeader();
    }

    public void kirimUlang() {
        if (!server.isOnline()) {
            JOptionPane.showMessageDialog(this,
                    "Koneksi sedang terputus. Sambungkan koneksi terlebih dahulu.",
                    "Masih offline",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int menungguSebelum = antrean.jumlahMenunggu();
        if (menungguSebelum == 0) {
            JOptionPane.showMessageDialog(this,
                    "Tidak ada transaksi yang menunggu dikirim.",
                    "Antrean kosong",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int berhasil = antrean.kirimSemua(server);
        riwayatPanel.refresh();
        perbaruiHeader();

        JOptionPane.showMessageDialog(this,
                berhasil + " transaksi berhasil dikirim.\n"
                + "Duplikat dengan kunci yang sama otomatis diabaikan server.",
                "Kirim ulang selesai",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void toggleKoneksi() {
        server.setOnline(!server.isOnline());

        if (server.isOnline()) {
            int berhasil = antrean.kirimSemua(server);
            riwayatPanel.refresh();
            perbaruiHeader();

            if (berhasil > 0) {
                JOptionPane.showMessageDialog(this,
                        "Koneksi tersambung. " + berhasil
                        + " transaksi dalam antrean berhasil dikirim.",
                        "Online",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            perbaruiHeader();
            riwayatPanel.refresh();
            JOptionPane.showMessageDialog(this,
                    "Koneksi diputus. Transaksi berikutnya akan disimpan lokal "
                    + "dan masuk antrean sampai koneksi tersambung kembali.",
                    "Mode offline",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void shiftDitutup() {
        perbaruiHeader();
        riwayatPanel.refresh();
    }

    public void shiftBaru() {
        shift = null;
        bukaPanel.reset();
        tampilkan(BUKA);
        perbaruiHeader();
    }

    private void perbaruiHeader() {
        boolean online = server.isOnline();
        boolean login = pengguna != null;
        boolean kasir = login && pengguna.isKasir();
        boolean admin = login && pengguna.isAdmin();
        boolean pemilik = login && pengguna.isPemilik();

        statusKoneksi.setText(online ? "● ONLINE" : "● OFFLINE");
        statusKoneksi.setBackground(online
                ? new Color(5, 150, 105)
                : new Color(220, 38, 38));
        tombolKoneksi.setText(online ? "Putuskan Koneksi" : "Sambungkan Koneksi");

        navKasir.setVisible(kasir || pemilik);
        navTutup.setVisible(kasir || pemilik);
        navRiwayat.setVisible(kasir || pemilik);
        navBarang.setVisible(admin || pemilik);
        navLaporan.setVisible(pemilik);
        navRetur.setVisible(kasir || pemilik);
        navKeluar.setVisible(login);

        boolean shiftAktif = shift != null && !shift.isTerkunci();
        navKasir.setEnabled(shiftAktif || (pemilik && shift == null));
        navTutup.setEnabled(shift != null);

        String info;
        if (pengguna == null) {
            info = "Silakan login untuk memulai operasional kasir";
        } else {
            info = "Pengguna: " + pengguna.getNama()
                    + " (" + pengguna.getPeran().getLabel() + ")";

            if (shift != null) {
                info += "   |   Shift: " + shift.getIdKasir()
                        + " (" + shift.getWaktuBukaTeks() + ")"
                        + (shift.isTerkunci() ? " [TERKUNCI]" : "");
            }

            info += "   |   Antrean Lokal: " + antrean.jumlahMenunggu()
                    + "   |   Stok Menipis: " + gudang.getStokMenipis().size();
        }
        infoBawah.setText(info);
    }

    private void tampilkan(String kartu) {
        if (pengguna != null) {
            boolean boleh = true;
            if ((KASIR.equals(kartu) || TUTUP.equals(kartu) || RIWAYAT.equals(kartu))
                    && !(pengguna.isKasir() || pengguna.isPemilik())) {
                boleh = false;
            } else if (ADMIN.equals(kartu)
                    && !(pengguna.isAdmin() || pengguna.isPemilik())) {
                boleh = false;
            } else if (LAPORAN.equals(kartu) && !pengguna.isPemilik()) {
                boleh = false;
            } else if (RETUR.equals(kartu)
                    && !(pengguna.isKasir() || pengguna.isPemilik())) {
                boleh = false;
            }
            if (!boleh) {
                JOptionPane.showMessageDialog(this,
                        "Akses Ditolak: Anda tidak memiliki wewenang untuk membuka modul ini.",
                        "Akses Ditolak",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        switch (kartu) {
            case RIWAYAT:
                riwayatPanel.refresh();
                break;
            case TUTUP:
                tutupPanel.refresh();
                break;
            case ADMIN:
                adminPanel.refresh();
                break;
            case LAPORAN:
                laporanPanel.refresh();
                break;
            case RETUR:
                returPanel.refresh();
                break;
            case KASIR:
                kasirPanel.refreshBarang();
                break;
            default:
                break;
        }
        cardLayout.show(cards, kartu);
    }

    public AntreanKirim getAntrean() {
        return antrean;
    }

    public LayananServer getServer() {
        return server;
    }

    public Shift getShift() {
        return shift;
    }

    public Gudang getGudang() {
        return gudang;
    }

    public RiwayatPenjualan getRiwayatPenjualan() {
        return riwayatPenjualan;
    }

    public ReturService getReturService() {
        return returService;
    }

    public ArsipPenerimaan getArsipPenerimaan() {
        return arsipPenerimaan;
    }

    public ArsipPO getArsipPO() {
        return arsipPO;
    }

    public List<Barang> getDaftarBarang() {
        return gudang.getDaftar();
    }

    public boolean isPemilik() {
        return pengguna != null && pengguna.isPemilik();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}