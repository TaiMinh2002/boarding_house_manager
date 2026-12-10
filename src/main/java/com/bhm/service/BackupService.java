package com.bhm.service;

import com.bhm.config.DatabaseManager;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

public class BackupService {
    private static final Logger LOGGER = Logger.getLogger(BackupService.class.getName());

    public File backup(File targetDir) throws Exception {
        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }
        String srcPath = DatabaseManager.getInstance().getDbPath();
        File srcFile = new File(srcPath);
        if (!srcFile.exists()) {
            throw new IOException("Không tìm thấy tệp cơ sở dữ liệu gốc: " + srcPath);
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        File destFile = new File(targetDir, "boarding_house_backup_" + timestamp + ".db");

        // Sao chép tệp db
        Files.copy(srcFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        LOGGER.info("Đã sao lưu CSDL thành công ra: " + destFile.getAbsolutePath());
        return destFile;
    }

    public void restore(File backupFile) throws Exception {
        if (!backupFile.exists() || !backupFile.canRead()) {
            throw new IOException("Không thể đọc tệp sao lưu: " + backupFile.getAbsolutePath());
        }

        String destPath = DatabaseManager.getInstance().getDbPath();
        Path dest = Paths.get(destPath);

        // Xóa các file WAL / SHM phụ nếu có để tránh xung đột
        try {
            Files.deleteIfExists(Paths.get(destPath + "-wal"));
            Files.deleteIfExists(Paths.get(destPath + "-shm"));
        } catch (Exception ignored) {}

        // Ghi đè file db
        Files.copy(backupFile.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);

        // Khởi tạo lại kết nối DatabaseManager
        DatabaseManager.resetInstance();
        DatabaseManager.getInstance();
        LOGGER.info("Đã khôi phục CSDL thành công từ: " + backupFile.getAbsolutePath());
    }
}
