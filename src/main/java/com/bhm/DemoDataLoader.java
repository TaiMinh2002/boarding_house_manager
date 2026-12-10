package com.bhm;

import com.bhm.config.DatabaseManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/** Creates a fresh, isolated demo database under Maven's target directory. */
public class DemoDataLoader {
    public static void main(String[] args) throws Exception {
        Path targetDir = Path.of("target").toAbsolutePath().normalize();
        Path dbPath = args.length == 0
                ? targetDir.resolve("demo.db")
                : Path.of(args[0]).toAbsolutePath().normalize();
        if (!dbPath.startsWith(targetDir) || !dbPath.toString().endsWith(".db")) {
            throw new IllegalArgumentException("Database demo phải là file .db trong thư mục target/");
        }
        if (Files.exists(dbPath)) {
            throw new IllegalStateException("File đã tồn tại, không ghi đè: " + dbPath);
        }

        System.setProperty("bhm.db.path", dbPath.toString());
        DatabaseManager database = DatabaseManager.getInstance();
        database.seedDemoData();
        try (Connection conn = database.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM buildings")) {
            if (!rs.next() || rs.getInt(1) == 0) {
                throw new IllegalStateException("Không nạp được dữ liệu mẫu vào " + dbPath);
            }
        }
        System.out.println("Đã tạo database demo: " + dbPath);
    }
}
