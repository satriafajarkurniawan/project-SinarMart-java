package server;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.AntreanKirim;


public class LayananServer {

    private static final Path FILE_KUNCI = Path.of("data", "server_kunci.txt");

    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/sinar_mart?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private final Set<String> kunciDiterima = new HashSet<>();
    private final List<String> log = new ArrayList<>();
    private boolean online = true;

    public LayananServer() {
        muatKunci();
    }

    public synchronized boolean terima(AntreanKirim.Item item) {
        if (!online) {
            log.add("OFFLINE - kiriman ditunda: " + item.getId());
            return false;
        }

        if (kunciDiterima.contains(item.getKunci())) {
            log.add("DUPLIKAT diabaikan: " + item.getId()
                    + " (kunci " + item.getKunciSingkat() + ")");
            return true;
        }

        boolean tersimpanDB = simpanKeDatabaseMySQL(item);

        kunciDiterima.add(item.getKunci());
        if (tersimpanDB) {
            log.add("DITERIMA & TERSIMPAN KE MYSQL (sinar_mart): " + item.getId() + " total " + item.getTotal());
        } else {
            log.add("DITERIMA (Lokal): " + item.getId() + " total " + item.getTotal());
        }
        simpanKunci();
        return true;
    }

    private int ambilAtauBuatShiftId(Connection conn) throws SQLException {
        String cekSql = "SELECT id FROM shift ORDER BY id DESC LIMIT 1";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(cekSql)) {
            if (rs.next()) {
                return rs.getInt("id");
            }
        }

       
        String insertShift = "INSERT INTO shift (kasir, modal_awal, waktu_buka, status) "
                           + "VALUES ('Satria', 0.00, NOW(), 'aktif')";
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(insertShift, Statement.RETURN_GENERATED_KEYS);
            try (ResultSet keys = st.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 1;
    }

    private boolean simpanKeDatabaseMySQL(AntreanKirim.Item item) {
        String sql = "INSERT IGNORE INTO transaksi "
                   + "(no_transaksi, kunci_idempoten, shift_id, waktu, subtotal, diskon, total, metode_bayar, nominal_bayar, kembalian, status) "
                   + "VALUES (?, ?, ?, NOW(), ?, 0.00, ?, 'tunai', ?, 0.00, 'lunas')";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            int shiftId = ambilAtauBuatShiftId(conn);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, item.getId());
                ps.setString(2, item.getKunci());
                ps.setInt(3, shiftId);
                ps.setDouble(4, item.getTotal());
                ps.setDouble(5, item.getTotal());
                ps.setDouble(6, item.getTotal());
                ps.executeUpdate();
                return true;
            }

        } catch (SQLException ex) {
            log.add("[Info MySQL] " + ex.getMessage());
            return false;
        }
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
        log.add(online ? "Koneksi tersambung" : "Koneksi terputus");
    }

    public List<String> getLog() {
        return new ArrayList<>(log);
    }

    public int jumlahKunciDiterima() {
        return kunciDiterima.size();
    }

    private void muatKunci() {
        if (!Files.exists(FILE_KUNCI)) {
            return;
        }

        try {
            for (String baris : Files.readAllLines(FILE_KUNCI, StandardCharsets.UTF_8)) {
                if (!baris.isBlank()) {
                    kunciDiterima.add(baris.trim());
                }
            }
        } catch (IOException ex) {
            System.err.println("Gagal membaca kunci server: " + ex.getMessage());
        }
    }

    private void simpanKunci() {
        try {
            Files.createDirectories(FILE_KUNCI.getParent());
            Files.write(FILE_KUNCI, kunciDiterima, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            System.err.println("Gagal menyimpan kunci server: " + ex.getMessage());
        }
    }
}