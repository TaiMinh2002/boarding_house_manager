package com.bhm.service;

import com.bhm.config.DatabaseManager;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

public class BackupService {
    private static final Logger LOGGER = Logger.getLogger(BackupService.class.getName());

    public File backup(File targetDir) throws Exception {
        Path dir = targetDir.toPath().toAbsolutePath();
        Files.createDirectories(dir);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
        Path dest = dir.resolve("boarding_house_backup_" + timestamp + ".db");
        Path temp = Files.createTempFile(dir, "bhm_backup_", ".db");
        Files.delete(temp);
        try {
            // VACUUM INTO includes committed WAL pages in a consistent snapshot.
            try (Connection conn = DatabaseManager.getInstance().getConnection();
                 PreparedStatement ps = conn.prepareStatement("VACUUM INTO ?")) {
                ps.setString(1, temp.toString());
                ps.execute();
            }
            validate(temp);
            Files.move(temp, dest);
            LOGGER.info("Đã sao lưu CSDL: " + dest);
            return dest.toFile();
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public void restore(File backupFile) throws Exception {
        Path source = backupFile.toPath().toAbsolutePath();
        validate(source);
        Path dest = Path.of(DatabaseManager.getInstance().getDbPath());
        if (Files.isSameFile(source, dest)) {
            throw new IOException("Tệp khôi phục trùng với cơ sở dữ liệu hiện tại.");
        }
        // Keep a recoverable snapshot before replacing anything.
        Path safety = dest.resolveSibling("boarding_house_before_restore_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS")) + ".db");
        File snapshot = backup(dest.getParent().toFile());
        Files.move(snapshot.toPath(), safety);
        Path staged = Files.createTempFile(dest.getParent(), "bhm_restore_", ".db");
        try {
            Files.copy(source, staged, StandardCopyOption.REPLACE_EXISTING);
            validate(staged);
            try (Connection conn = DatabaseManager.getInstance().getConnection();
                 Statement st = conn.createStatement()) {
                st.execute("PRAGMA wal_checkpoint(TRUNCATE)");
            }
            try {
                Files.move(staged, dest, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(staged, dest, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.deleteIfExists(Path.of(dest + "-wal"));
            Files.deleteIfExists(Path.of(dest + "-shm"));
            DatabaseManager.resetInstance();
            DatabaseManager.getInstance();
            LOGGER.info("Đã khôi phục CSDL từ " + source + "; bản dự phòng: " + safety);
        } finally {
            Files.deleteIfExists(staged);
        }
    }

    private void validate(Path file) throws Exception {
        if (!Files.isRegularFile(file) || !Files.isReadable(file) || Files.size(file) == 0) {
            throw new IOException("Tệp sao lưu không đọc được hoặc trống: " + file);
        }
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + file);
             Statement st = conn.createStatement()) {
            try (ResultSet rs = st.executeQuery("PRAGMA integrity_check")) {
                if (!rs.next() || !"ok".equalsIgnoreCase(rs.getString(1))) {
                    throw new IOException("Tệp sao lưu SQLite bị lỗi.");
                }
            }
            try (ResultSet rs = st.executeQuery(
                    "SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name IN ('rooms','contracts','invoices','settings')")) {
                if (!rs.next() || rs.getInt(1) != 4) {
                    throw new IOException("Tệp sao lưu không đúng định dạng ứng dụng.");
                }
            }
        } catch (SQLException e) {
            throw new IOException("Tệp sao lưu SQLite không hợp lệ: " + file, e);
        }
    }
}
