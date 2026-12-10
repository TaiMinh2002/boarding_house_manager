package com.bhm.config;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.*;

public class DatabaseManager {
    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());
    private static final String DEFAULT_DB_PATH = "data/boarding_house.db";
    private static DatabaseManager instance;
    private final Path dbPath;

    private DatabaseManager() {
        dbPath = Paths.get(System.getProperty("bhm.db.path", DEFAULT_DB_PATH)).toAbsolutePath().normalize();
        initializeDatabase();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("PRAGMA journal_mode = WAL");
        }
        return conn;
    }

    private void initializeDatabase() {
        try {
            Files.createDirectories(dbPath.getParent());
            try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
                    Statement pragma = conn.createStatement()) {
                pragma.execute("PRAGMA foreign_keys = ON");
                runScript(conn, "/db/schema.sql");
                migrateColumns(conn);
                migratePaymentHistory(conn);
            }
            LOGGER.info("Database khởi tạo thành công: " + dbPath);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Lỗi khởi tạo database", e);
            throw new RuntimeException("Không thể khởi tạo cơ sở dữ liệu: " + e.getMessage(), e);
        }
    }

    private void migratePaymentHistory(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("""
                INSERT INTO payment_records(invoice_id, amount, payment_date, note, source)
                SELECT i.id, i.paid_amount, COALESCE(i.paid_date, date('now')),
                       'Số đã ghi nhận trước khi nâng cấp', 'MIGRATION'
                FROM invoices i WHERE i.paid_amount > 0
                  AND NOT EXISTS (SELECT 1 FROM payment_records p WHERE p.invoice_id = i.id)
                """);
        }
    }

    private void migrateColumns(Connection conn) {
        try (Statement st = conn.createStatement()) {
            // Check existing columns in rooms
            Set<String> roomCols = new HashSet<>();
            try (ResultSet rs = st.executeQuery("PRAGMA table_info(rooms)")) {
                while (rs.next()) {
                    roomCols.add(rs.getString("name").toLowerCase());
                }
            }

            if (!roomCols.contains("building_id")) {
                st.execute(
                        "ALTER TABLE rooms ADD COLUMN building_id INTEGER REFERENCES buildings(id) ON DELETE SET NULL");
                LOGGER.info("Đã bổ sung cột building_id vào bảng rooms");
            }
            if (!roomCols.contains("room_type")) {
                st.execute("ALTER TABLE rooms ADD COLUMN room_type TEXT NOT NULL DEFAULT 'STUDIO'");
                LOGGER.info("Đã bổ sung cột room_type vào bảng rooms");
            }
        } catch (SQLException e) {
            LOGGER.warning("Kiểm tra/cập nhật cột phòng: " + e.getMessage());
        }
    }

    public void seedDemoData() {
        try (Connection conn = getConnection()) {
            runScript(conn, "/db/seed.sql");
            migratePaymentHistory(conn);
            LOGGER.info("Đã nạp dữ liệu mẫu seed.sql");
        } catch (Exception e) {
            LOGGER.warning("Lỗi nạp dữ liệu mẫu: " + e.getMessage());
        }
    }

    public void clearAllData() {
        try (Connection conn = getConnection();
                Statement st = conn.createStatement()) {
            st.execute("DELETE FROM room_occupants");
            st.execute("DELETE FROM payment_records");
            st.execute("DELETE FROM invoice_adjustments");
            st.execute("DELETE FROM termination_settlements");
            st.execute("DELETE FROM invoices");
            st.execute("DELETE FROM utility_readings");
            st.execute("DELETE FROM contracts");
            st.execute("DELETE FROM room_assets");
            st.execute("DELETE FROM rooms");
            st.execute("DELETE FROM buildings");
            st.execute("DELETE FROM tenants");
            st.execute(
                    "DELETE FROM sqlite_sequence WHERE name IN ('buildings','rooms','room_assets','tenants','contracts','room_occupants','utility_readings','invoices','payment_records','invoice_adjustments')");
            st.execute("DELETE FROM settings");
            st.execute("""
                        INSERT INTO settings(key, value, description) VALUES
                            ('electric_unit_price', '3800',    'Đơn giá điện (đồng/kWh)'),
                            ('water_calc_mode',     'BY_METER','Cách tính tiền nước: BY_METER hoặc BY_PERSON'),
                            ('water_unit_price',    '25000',   'Đơn giá nước (đồng/m3 hoặc đồng/người)'),
                            ('wifi_fee',            '100000',  'Phí wifi mỗi phòng (đồng)'),
                            ('trash_fee',           '30000',   'Phí rác mỗi người (đồng)'),
                            ('parking_fee',         '100000',  'Phí đỗ xe mỗi người (đồng)'),
                            ('app_theme',           'LIGHT',   'Giao diện ứng dụng: LIGHT hoặc DARK')
                    """);
            LOGGER.info("Đã dọn sạch toàn bộ dữ liệu mẫu trong CSDL.");
        } catch (SQLException e) {
            LOGGER.warning("Lỗi xóa dữ liệu: " + e.getMessage());
        }
    }

    private void runScript(Connection conn, String resourcePath) throws Exception {
        try (InputStream is = DatabaseManager.class.getResourceAsStream(resourcePath)) {
            if (is == null)
                throw new IOException("Không tìm thấy: " + resourcePath);
            String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            for (String raw : sql.split(";")) {
                String stmt = raw.strip();
                boolean allComment = true;
                for (String line : stmt.split("\n")) {
                    String l = line.strip();
                    if (!l.isEmpty() && !l.startsWith("--")) {
                        allComment = false;
                        break;
                    }
                }
                if (stmt.isEmpty() || allComment)
                    continue;
                try (Statement st = conn.createStatement()) {
                    st.execute(stmt);
                } catch (SQLException e) {
                    LOGGER.warning("SQL skip: " + e.getMessage());
                }
            }
        }
    }

    public String getDbPath() {
        return dbPath.toString();
    }

    public static void resetInstance() {
        instance = null;
    }
}
