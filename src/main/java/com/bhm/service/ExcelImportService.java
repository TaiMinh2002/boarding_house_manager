package com.bhm.service;

import com.bhm.dao.*;
import com.bhm.model.*;
import com.bhm.util.AppFormat;
import com.bhm.util.CurrencyUtils;
import com.bhm.util.DateUtils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;

public class ExcelImportService {
    private final BuildingDao buildingDao = new BuildingDao();
    private final RoomDao roomDao = new RoomDao();
    private final TenantDao tenantDao = new TenantDao();
    private final RoomAssetDao assetDao = new RoomAssetDao();
    private final RoomOccupantDao occupantDao = new RoomOccupantDao();
    private final UtilityReadingDao readingDao = new UtilityReadingDao();
    private final ContractService contractService = new ContractService();

    // ==========================================
    // DTO Classes for Preview & Result
    // ==========================================
    public static class ImportRow<T> {
        private final int rowNumber;
        private final boolean valid;
        private final String errorMessage;
        private final T data;
        private final Object[] previewValues;

        public ImportRow(int rowNumber, boolean valid, String errorMessage, T data, Object[] previewValues) {
            this.rowNumber = rowNumber;
            this.valid = valid;
            this.errorMessage = errorMessage != null ? errorMessage : "";
            this.data = data;
            this.previewValues = previewValues;
        }

        public int getRowNumber() { return rowNumber; }
        public boolean isValid() { return valid; }
        public String getErrorMessage() { return errorMessage; }
        public T getData() { return data; }
        public Object[] getPreviewValues() { return previewValues; }
    }

    public static class ImportPreview<T> {
        private final String[] headers;
        private final List<ImportRow<T>> rows;

        public ImportPreview(String[] headers, List<ImportRow<T>> rows) {
            this.headers = headers;
            this.rows = rows;
        }

        public String[] getHeaders() { return headers; }
        public List<ImportRow<T>> getRows() { return rows; }
        public int getTotalRows() { return rows.size(); }
        public int getValidCount() { return (int) rows.stream().filter(ImportRow::isValid).count(); }
        public int getInvalidCount() { return (int) rows.stream().filter(r -> !r.isValid()).count(); }
    }

    public static class ImportSummary {
        private int total;
        private int success;
        private int skipped;
        private final List<String> messages = new ArrayList<>();

        public int getTotal() { return total; }
        public int getSuccess() { return success; }
        public int getSkipped() { return skipped; }
        public List<String> getMessages() { return messages; }
    }

    // ==========================================
    // Helper Methods to safely parse cells
    // ==========================================
    private static String getCellString(Row row, int colIndex) {
        if (row == null) return "";
        Cell cell = row.getCell(colIndex);
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    java.util.Date d = cell.getDateCellValue();
                    yield new SimpleDateFormat("dd/MM/yyyy").format(d);
                }
                double val = cell.getNumericCellValue();
                if (val == Math.floor(val) && !Double.isInfinite(val)) {
                    yield BigDecimal.valueOf(val).toBigInteger().toString();
                } else {
                    yield BigDecimal.valueOf(val).toPlainString();
                }
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    yield cell.getStringCellValue().trim();
                } catch (Exception e) {
                    try {
                        double val = cell.getNumericCellValue();
                        if (val == Math.floor(val) && !Double.isInfinite(val)) {
                            yield BigDecimal.valueOf(val).toBigInteger().toString();
                        } else {
                            yield BigDecimal.valueOf(val).toPlainString();
                        }
                    } catch (Exception ex) {
                        yield "";
                    }
                }
            }
            default -> "";
        };
    }

    public static String normalizeCccd(String raw) {
        if (raw == null) return "";
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() == 8) digits = "0" + digits;
        else if (digits.length() == 11) digits = "0" + digits;
        return digits;
    }

    public static String normalizePhone(String raw) {
        if (raw == null) return "";
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() == 9 && "35789".indexOf(digits.charAt(0)) >= 0) {
            digits = "0" + digits;
        }
        return digits;
    }

    private static boolean isRowEmpty(Row row) {
        if (row == null) return true;
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String val = getCellString(row, c);
                if (!val.trim().isEmpty()) return false;
            }
        }
        return true;
    }

    // ==========================================
    // 1. BUILDINGS (Tòa nhà)
    // ==========================================
    public void generateBuildingTemplate(File file) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("DanhSachToaNha");
            CellStyle hStyle = createHeaderStyle(wb);

            String[] headers = {"Tên tòa nhà (*)", "Địa chỉ", "Số tầng", "Mô tả / Tiện ích"};
            Row hRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hStyle);
            }

            // Sample rows
            Object[][] samples = {
                {"Tòa Sky Diamond (Block A)", "Đường Mẫu A, Phường Mẫu, TP.HCM", 5, "Thang máy, bảo vệ 24/7, hầm để xe"},
                {"Tòa Green Park (Block B)", "Đường Mẫu B, Phường Mẫu, Hà Nội", 4, "View công viên, khóa vân tay cửa chính"}
            };
            for (int r = 0; r < samples.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < samples[r].length; c++) {
                    Cell cell = row.createCell(c);
                    if (samples[r][c] instanceof Number n) {
                        cell.setCellValue(n.doubleValue());
                    } else {
                        cell.setCellValue(String.valueOf(samples[r][c]));
                    }
                }
            }

            autoSize(sheet, headers.length);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                wb.write(fos);
            }
        }
    }

    public ImportPreview<Building> previewBuildings(File file) throws Exception {
        String[] headers = {"Dòng", "Trạng thái", "Tên tòa nhà", "Địa chỉ", "Số tầng", "Mô tả"};
        List<ImportRow<Building>> rows = new ArrayList<>();
        Set<String> seenNames = new HashSet<>();

        try (InputStream is = new FileInputStream(file);
             Workbook wb = WorkbookFactory.create(is)) {
            Sheet sheet = wb.getSheetAt(0);
            int lastRow = sheet.getLastRowNum();

            for (int r = 1; r <= lastRow; r++) {
                Row row = sheet.getRow(r);
                if (isRowEmpty(row)) continue;

                int rowNum = r + 1;
                String name = getCellString(row, 0);
                String address = getCellString(row, 1);
                String floorsStr = getCellString(row, 2);
                String desc = getCellString(row, 3);

                boolean valid = true;
                String err = null;
                int floors = 1;

                if (name.isEmpty()) {
                    valid = false;
                    err = "Tên tòa nhà không được để trống";
                } else if (seenNames.contains(name.toLowerCase())) {
                    valid = false;
                    err = "Tên tòa nhà bị trùng trong file Excel";
                } else if (buildingDao.existsByName(name, 0)) {
                    valid = false;
                    err = "Tên tòa nhà đã tồn tại trong CSDL";
                } else {
                    seenNames.add(name.toLowerCase());
                }

                if (valid && !floorsStr.isEmpty()) {
                    try {
                        floors = Integer.parseInt(floorsStr.replace(".0", ""));
                        if (floors <= 0) {
                            valid = false;
                            err = "Số tầng phải lớn hơn 0";
                        }
                    } catch (NumberFormatException e) {
                        valid = false;
                        err = "Số tầng không hợp lệ: " + floorsStr;
                    }
                }

                Building b = new Building(0, name, address, floors, desc);
                Object[] previewVals = {rowNum, valid ? "✓ Hợp lệ" : ("✕ " + err), name, address, floors + " tầng", desc};
                rows.add(new ImportRow<>(rowNum, valid, err, b, previewVals));
            }
        }
        return new ImportPreview<>(headers, rows);
    }

    public ImportSummary executeImportBuildings(List<ImportRow<Building>> rows) {
        ImportSummary summary = new ImportSummary();
        summary.total = rows.size();
        for (ImportRow<Building> r : rows) {
            if (!r.isValid() || r.getData() == null) {
                summary.skipped++;
                continue;
            }
            try {
                buildingDao.insert(r.getData());
                summary.success++;
            } catch (Exception ex) {
                summary.skipped++;
                summary.messages.add("Dòng " + r.getRowNumber() + ": " + ex.getMessage());
            }
        }
        return summary;
    }

    // ==========================================
    // 2. ROOMS (Căn hộ / Phòng)
    // ==========================================
    public void generateRoomTemplate(File file) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("DanhSachCanHo");
            CellStyle hStyle = createHeaderStyle(wb);

            String[] headers = {
                "Mã căn hộ (*)", "Tên tòa nhà", "Loại căn hộ", "Tầng (*)",
                "Diện tích m2", "Giá thuê (VNĐ) (*)", "Số người tối đa", "Trạng thái", "Ghi chú"
            };
            Row hRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hStyle);
            }

            Object[][] samples = {
                {"101", "Tòa A (Sky Garden)", "Studio", 1, 25.0, 3000000, 2, "Trống", "Tiêu chuẩn tầng 1"},
                {"102", "Tòa A (Sky Garden)", "Studio", 1, 20.0, 2500000, 1, "Trống", "Căn đơn nhỏ"},
                {"201", "Tòa A (Sky Garden)", "1 Phòng ngủ", 2, 35.0, 4200000, 2, "Trống", "Ban công thoáng mát"},
                {"301", "Tòa B (Green House)", "2 Phòng ngủ", 3, 50.0, 5500000, 4, "Trống", "Căn góc 2 mặt thoáng"}
            };
            for (int r = 0; r < samples.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < samples[r].length; c++) {
                    Cell cell = row.createCell(c);
                    if (samples[r][c] instanceof Number n) {
                        cell.setCellValue(n.doubleValue());
                    } else {
                        cell.setCellValue(String.valueOf(samples[r][c]));
                    }
                }
            }

            autoSize(sheet, headers.length);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                wb.write(fos);
            }
        }
    }

    public ImportPreview<Room> previewRooms(File file) throws Exception {
        String[] headers = {"Dòng", "Trạng thái", "Mã căn", "Tòa nhà", "Loại", "Tầng", "Diện tích", "Giá thuê", "Số người", "Trạng thái phòng", "Ghi chú"};
        List<ImportRow<Room>> rows = new ArrayList<>();
        Set<String> seenRoomNumbers = new HashSet<>();

        try (InputStream is = new FileInputStream(file);
             Workbook wb = WorkbookFactory.create(is)) {
            Sheet sheet = wb.getSheetAt(0);
            int lastRow = sheet.getLastRowNum();

            for (int r = 1; r <= lastRow; r++) {
                Row row = sheet.getRow(r);
                if (isRowEmpty(row)) continue;

                int rowNum = r + 1;
                String roomNum = getCellString(row, 0);
                String buildingName = getCellString(row, 1);
                String roomTypeStr = getCellString(row, 2);
                String floorStr = getCellString(row, 3);
                String areaStr = getCellString(row, 4);
                String priceStr = getCellString(row, 5);
                String maxOccStr = getCellString(row, 6);
                String statusStr = getCellString(row, 7);
                String note = getCellString(row, 8);

                boolean valid = true;
                String err = null;

                if (roomNum.isEmpty()) {
                    valid = false;
                    err = "Mã căn hộ không được để trống";
                } else if (seenRoomNumbers.contains(roomNum.toLowerCase())) {
                    valid = false;
                    err = "Mã căn hộ bị trùng lặp trong file Excel";
                } else if (roomDao.existsByRoomNumber(roomNum, 0)) {
                    valid = false;
                    err = "Mã căn hộ đã tồn tại trong CSDL";
                } else {
                    seenRoomNumbers.add(roomNum.toLowerCase());
                }

                int floor = 1;
                if (valid) {
                    try {
                        floor = Integer.parseInt(floorStr.replace(".0", ""));
                        if (floor <= 0) { valid = false; err = "Tầng phải > 0"; }
                    } catch (Exception e) {
                        valid = false; err = "Tầng không hợp lệ: " + floorStr;
                    }
                }

                double area = 20.0;
                if (valid && !areaStr.isEmpty()) {
                    try {
                        area = Double.parseDouble(areaStr);
                    } catch (Exception e) {
                        valid = false; err = "Diện tích không hợp lệ: " + areaStr;
                    }
                }

                long price = 0;
                if (valid) {
                    try {
                        String cleanPrice = priceStr.replaceAll("[^0-9]", "");
                        price = Long.parseLong(cleanPrice);
                        if (price <= 0) { valid = false; err = "Giá thuê phải > 0"; }
                    } catch (Exception e) {
                        valid = false; err = "Giá thuê không hợp lệ: " + priceStr;
                    }
                }

                int maxOcc = 2;
                if (valid && !maxOccStr.isEmpty()) {
                    try {
                        maxOcc = Integer.parseInt(maxOccStr.replace(".0", ""));
                    } catch (Exception ignored) {}
                }

                Room.Status status = Room.fromStatusLabel(statusStr);
                String roomTypeCode = Room.toRoomTypeCode(roomTypeStr);

                Room room = new Room(0, null, roomNum, roomTypeCode, floor, area, price, maxOcc, status, note);
                room.setBuildingName(buildingName);

                Object[] previewVals = {
                    rowNum,
                    valid ? "✓ Hợp lệ" : ("✕ " + err),
                    roomNum,
                    buildingName.isEmpty() ? "--" : buildingName,
                    room.getRoomTypeLabel(),
                    "Tầng " + floor,
                    area + " m²",
                    CurrencyUtils.format(price),
                    maxOcc + " người",
                    room.getStatusLabel(),
                    note
                };
                rows.add(new ImportRow<>(rowNum, valid, err, room, previewVals));
            }
        }
        return new ImportPreview<>(headers, rows);
    }

    public ImportSummary executeImportRooms(List<ImportRow<Room>> rows) {
        ImportSummary summary = new ImportSummary();
        summary.total = rows.size();
        for (ImportRow<Room> r : rows) {
            if (!r.isValid() || r.getData() == null) {
                summary.skipped++;
                continue;
            }
            try {
                Room room = r.getData();
                // Resolve or auto-create building
                if (room.getBuildingName() != null && !room.getBuildingName().trim().isEmpty()) {
                    String bName = room.getBuildingName().trim();
                    Building b = buildingDao.findByName(bName);
                    if (b != null) {
                        room.setBuildingId(b.getId());
                    } else {
                        // Auto create building
                        Building newB = new Building(0, bName, "", Math.max(1, room.getFloor()), "Tự động tạo khi import Excel");
                        int newId = buildingDao.insert(newB);
                        if (newId > 0) room.setBuildingId(newId);
                    }
                }
                roomDao.insert(room);
                summary.success++;
            } catch (Exception ex) {
                summary.skipped++;
                summary.messages.add("Dòng " + r.getRowNumber() + ": " + ex.getMessage());
            }
        }
        return summary;
    }

    // ==========================================
    // 3. TENANTS (Cư dân)
    // ==========================================
    public void generateTenantTemplate(File file) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("DanhSachCuDan");
            CellStyle hStyle = createHeaderStyle(wb);

            String[] headers = {
                "Họ và tên (*)", "CCCD / CMND (*)", "Số điện thoại",
                "Ngày sinh (dd/MM/yyyy)", "Quê quán", "Biển số xe"
            };
            Row hRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hStyle);
            }

            Object[][] samples = {
                {"Khách mẫu An", "000000000001", "0000000001", "15/03/1995", "Địa chỉ mẫu", "XE-MAU-01"},
                {"Khách mẫu Bình", "000000000002", "0000000002", "22/07/1998", "Địa chỉ mẫu", "XE-MAU-02"},
                {"Khách mẫu Cường", "000000000003", "0000000003", "08/11/1993", "Địa chỉ mẫu", "XE-MAU-03"}
            };
            for (int r = 0; r < samples.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < samples[r].length; c++) {
                    Cell cell = row.createCell(c);
                    cell.setCellValue(String.valueOf(samples[r][c]));
                }
            }

            autoSize(sheet, headers.length);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                wb.write(fos);
            }
        }
    }

    public ImportPreview<Tenant> previewTenants(File file) throws Exception {
        String[] headers = {"Dòng", "Trạng thái", "Họ và tên", "CCCD / CMND", "Điện thoại", "Ngày sinh", "Quê quán", "Biển số xe"};
        List<ImportRow<Tenant>> rows = new ArrayList<>();
        Set<String> seenCccd = new HashSet<>();

        try (InputStream is = new FileInputStream(file);
             Workbook wb = WorkbookFactory.create(is)) {
            Sheet sheet = wb.getSheetAt(0);
            int lastRow = sheet.getLastRowNum();

            for (int r = 1; r <= lastRow; r++) {
                Row row = sheet.getRow(r);
                if (isRowEmpty(row)) continue;

                int rowNum = r + 1;
                String name = getCellString(row, 0);
                String rawCccd = getCellString(row, 1);
                String rawPhone = getCellString(row, 2);
                String rawBirthDate = getCellString(row, 3);
                String hometown = getCellString(row, 4);
                String licensePlate = getCellString(row, 5);

                String cccd = normalizeCccd(rawCccd);
                String phone = normalizePhone(rawPhone);

                boolean valid = true;
                String err = null;

                if (name.isEmpty()) {
                    valid = false;
                    err = "Họ tên không được để trống";
                } else if (cccd.isEmpty()) {
                    valid = false;
                    err = "CCCD/CMND không được để trống";
                } else if (!cccd.matches("\\d{9}|\\d{12}")) {
                    valid = false;
                    err = "CCCD/CMND phải có 9 hoặc 12 số (đọc được: " + cccd + ")";
                } else if (seenCccd.contains(cccd)) {
                    valid = false;
                    err = "CCCD/CMND bị trùng lặp trong file Excel";
                } else if (tenantDao.existsByCccd(cccd, 0)) {
                    valid = false;
                    err = "CCCD/CMND đã tồn tại trong CSDL";
                } else {
                    seenCccd.add(cccd);
                }

                String isoBirthDate = "";
                if (valid && !rawBirthDate.isEmpty()) {
                    isoBirthDate = AppFormat.toIsoDate(rawBirthDate);
                    if (isoBirthDate == null) {
                        valid = false;
                        err = "Ngày sinh không đúng định dạng dd/MM/yyyy: " + rawBirthDate;
                    }
                }

                Tenant tenant = new Tenant(0, name, cccd, phone, isoBirthDate, hometown, licensePlate, null);
                Object[] previewVals = {
                    rowNum,
                    valid ? "✓ Hợp lệ" : ("✕ " + err),
                    name,
                    cccd,
                    phone,
                    DateUtils.formatDisplay(isoBirthDate),
                    hometown,
                    licensePlate
                };
                rows.add(new ImportRow<>(rowNum, valid, err, tenant, previewVals));
            }
        }
        return new ImportPreview<>(headers, rows);
    }

    public ImportSummary executeImportTenants(List<ImportRow<Tenant>> rows) {
        ImportSummary summary = new ImportSummary();
        summary.total = rows.size();
        for (ImportRow<Tenant> r : rows) {
            if (!r.isValid() || r.getData() == null) {
                summary.skipped++;
                continue;
            }
            try {
                tenantDao.insert(r.getData());
                summary.success++;
            } catch (Exception ex) {
                summary.skipped++;
                summary.messages.add("Dòng " + r.getRowNumber() + ": " + ex.getMessage());
            }
        }
        return summary;
    }

    // ==========================================
    // 4. ROOM ASSETS (Trang thiết bị nội thất)
    // ==========================================
    public void generateAssetTemplate(File file) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("DanhSachTrangThietBi");
            CellStyle hStyle = createHeaderStyle(wb);

            String[] headers = {"Tên thiết bị (*)", "Số lượng", "Tình trạng", "Ghi chú"};
            Row hRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hStyle);
            }

            Object[][] samples = {
                {"Điều hòa nhiệt độ Daikin", 1, "Tốt", "Mới bảo dưỡng"},
                {"Tủ lạnh Panasonic 180L", 1, "Tốt", ""},
                {"Bình nóng lạnh Rossi 20L", 1, "Tốt", ""},
                {"Giường ngủ gỗ sồi 1m6", 1, "Tốt", ""},
                {"Khóa vân tay thông minh", 1, "Tốt", "Pin tốt"}
            };
            for (int r = 0; r < samples.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < samples[r].length; c++) {
                    Cell cell = row.createCell(c);
                    if (samples[r][c] instanceof Number n) {
                        cell.setCellValue(n.doubleValue());
                    } else {
                        cell.setCellValue(String.valueOf(samples[r][c]));
                    }
                }
            }

            autoSize(sheet, headers.length);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                wb.write(fos);
            }
        }
    }

    public ImportPreview<RoomAsset> previewAssets(File file, int roomId) throws Exception {
        String[] headers = {"Dòng", "Trạng thái", "Tên thiết bị", "Số lượng", "Tình trạng", "Ghi chú"};
        List<ImportRow<RoomAsset>> rows = new ArrayList<>();

        try (InputStream is = new FileInputStream(file);
             Workbook wb = WorkbookFactory.create(is)) {
            Sheet sheet = wb.getSheetAt(0);
            int lastRow = sheet.getLastRowNum();

            for (int r = 1; r <= lastRow; r++) {
                Row row = sheet.getRow(r);
                if (isRowEmpty(row)) continue;

                int rowNum = r + 1;
                String name = getCellString(row, 0);
                String qtyStr = getCellString(row, 1);
                String condStr = getCellString(row, 2);
                String note = getCellString(row, 3);

                boolean valid = true;
                String err = null;

                if (name.isEmpty()) {
                    valid = false;
                    err = "Tên thiết bị không được để trống";
                }

                int qty = 1;
                if (valid && !qtyStr.isEmpty()) {
                    try {
                        qty = Integer.parseInt(qtyStr.replace(".0", ""));
                        if (qty <= 0) { valid = false; err = "Số lượng phải > 0"; }
                    } catch (Exception e) {
                        valid = false; err = "Số lượng không hợp lệ: " + qtyStr;
                    }
                }

                RoomAsset.Condition cond = RoomAsset.Condition.fromLabel(condStr);
                RoomAsset a = new RoomAsset(0, roomId, name, qty, cond, note);
                Object[] previewVals = {
                    rowNum,
                    valid ? "✓ Hợp lệ" : ("✕ " + err),
                    name,
                    qty,
                    cond.getLabel(),
                    note
                };
                rows.add(new ImportRow<>(rowNum, valid, err, a, previewVals));
            }
        }
        return new ImportPreview<>(headers, rows);
    }

    public ImportSummary executeImportAssets(List<ImportRow<RoomAsset>> rows, int roomId) {
        ImportSummary summary = new ImportSummary();
        summary.total = rows.size();
        for (ImportRow<RoomAsset> r : rows) {
            if (!r.isValid() || r.getData() == null) {
                summary.skipped++;
                continue;
            }
            try {
                RoomAsset a = r.getData();
                a.setRoomId(roomId);
                assetDao.insert(a);
                summary.success++;
            } catch (Exception ex) {
                summary.skipped++;
                summary.messages.add("Dòng " + r.getRowNumber() + ": " + ex.getMessage());
            }
        }
        return summary;
    }

    // ==========================================
    // 5. ROOM OCCUPANTS (Người ở ghép)
    // ==========================================
    public void generateOccupantTemplate(File file) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("NguoiOGhep");
            CellStyle hStyle = createHeaderStyle(wb);

            String[] headers = {"Họ và tên (*)", "CCCD / CMND (*)", "Số điện thoại", "Quan hệ", "Biển số xe"};
            Row hRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hStyle);
            }

            Object[][] samples = {
                {"Người ở ghép mẫu 1", "000000000007", "0000000007", "Bạn ở ghép", "XE-MAU-07"},
                {"Người ở ghép mẫu 2", "000000000008", "0000000008", "Vợ/Chồng", "XE-MAU-08"}
            };
            for (int r = 0; r < samples.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < samples[r].length; c++) {
                    Cell cell = row.createCell(c);
                    cell.setCellValue(String.valueOf(samples[r][c]));
                }
            }

            autoSize(sheet, headers.length);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                wb.write(fos);
            }
        }
    }

    public ImportPreview<RoomOccupant> previewOccupants(File file, int contractId) throws Exception {
        String[] headers = {"Dòng", "Trạng thái", "Họ và tên", "CCCD / CMND", "Điện thoại", "Quan hệ", "Biển số xe"};
        List<ImportRow<RoomOccupant>> rows = new ArrayList<>();

        try (InputStream is = new FileInputStream(file);
             Workbook wb = WorkbookFactory.create(is)) {
            Sheet sheet = wb.getSheetAt(0);
            int lastRow = sheet.getLastRowNum();

            for (int r = 1; r <= lastRow; r++) {
                Row row = sheet.getRow(r);
                if (isRowEmpty(row)) continue;

                int rowNum = r + 1;
                String name = getCellString(row, 0);
                String cccdRaw = getCellString(row, 1);
                String phoneRaw = getCellString(row, 2);
                String rel = getCellString(row, 3);
                String plate = getCellString(row, 4);

                boolean valid = true;
                String err = null;

                if (name.isEmpty()) {
                    valid = false;
                    err = "Họ tên không được để trống";
                }

                String cccd = normalizeCccd(cccdRaw);
                if (valid && (cccd.length() != 9 && cccd.length() != 12)) {
                    valid = false;
                    err = "CCCD/CMND phải gồm 9 hoặc 12 số (hiện có: " + cccdRaw + ")";
                }

                String phone = normalizePhone(phoneRaw);

                RoomOccupant o = new RoomOccupant(0, contractId, name, cccd, phone, rel, plate);
                Object[] previewVals = {
                    rowNum,
                    valid ? "✓ Hợp lệ" : ("✕ " + err),
                    name,
                    cccd,
                    phone,
                    rel,
                    plate
                };
                rows.add(new ImportRow<>(rowNum, valid, err, o, previewVals));
            }
        }
        return new ImportPreview<>(headers, rows);
    }

    public ImportSummary executeImportOccupants(List<ImportRow<RoomOccupant>> rows, int contractId) {
        ImportSummary summary = new ImportSummary();
        summary.total = rows.size();
        for (ImportRow<RoomOccupant> r : rows) {
            if (!r.isValid() || r.getData() == null) {
                summary.skipped++;
                continue;
            }
            try {
                RoomOccupant o = r.getData();
                o.setContractId(contractId);
                occupantDao.insert(o);
                summary.success++;
            } catch (Exception ex) {
                summary.skipped++;
                summary.messages.add("Dòng " + r.getRowNumber() + ": " + ex.getMessage());
            }
        }
        return summary;
    }

    // ==========================================
    // 6. CONTRACTS (Hợp đồng thuê)
    // ==========================================
    public void generateContractTemplate(File file) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("DanhSachHopDong");
            CellStyle hStyle = createHeaderStyle(wb);

            String[] headers = {
                "Mã căn hộ (*)", "CCCD Cư dân đại diện (*)", "Ngày bắt đầu (dd/MM/yyyy) (*)",
                "Ngày kết thúc (dd/MM/yyyy) (*)", "Giá thuê thỏa thuận (đ) (*)", "Tiền đặt cọc (đ)",
                "Số người ở", "Ghi chú"
            };
            Row hRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hStyle);
            }

            Object[][] samples = {
                {"101", "000000000001", "01/01/2026", "31/12/2026", 3500000, 7000000, 2, "Hợp đồng 1 năm"},
                {"201", "000000000002", "01/03/2026", "31/12/2026", 4000000, 8000000, 1, "Hợp đồng 10 tháng"}
            };
            for (int r = 0; r < samples.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < samples[r].length; c++) {
                    Cell cell = row.createCell(c);
                    if (samples[r][c] instanceof Number n) {
                        cell.setCellValue(n.doubleValue());
                    } else {
                        cell.setCellValue(String.valueOf(samples[r][c]));
                    }
                }
            }

            autoSize(sheet, headers.length);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                wb.write(fos);
            }
        }
    }

    public ImportPreview<Contract> previewContracts(File file) throws Exception {
        String[] headers = {
            "Dòng", "Trạng thái", "Căn hộ", "Cư dân đại diện", "Bắt đầu", "Kết thúc",
            "Giá thuê", "Tiền cọc", "Số người", "Ghi chú"
        };
        List<ImportRow<Contract>> rows = new ArrayList<>();

        try (InputStream is = new FileInputStream(file);
             Workbook wb = WorkbookFactory.create(is)) {
            Sheet sheet = wb.getSheetAt(0);
            int lastRow = sheet.getLastRowNum();

            for (int r = 1; r <= lastRow; r++) {
                Row row = sheet.getRow(r);
                if (isRowEmpty(row)) continue;

                int rowNum = r + 1;
                String roomNum = getCellString(row, 0);
                String cccdRaw = getCellString(row, 1);
                String rawStart = getCellString(row, 2);
                String rawEnd = getCellString(row, 3);
                String priceStr = getCellString(row, 4);
                String depositStr = getCellString(row, 5);
                String occStr = getCellString(row, 6);
                String note = getCellString(row, 7);

                boolean valid = true;
                String err = null;

                Room room = null;
                if (roomNum.isEmpty()) {
                    valid = false;
                    err = "Mã căn hộ không được để trống";
                } else {
                    room = roomDao.findByRoomNumber(roomNum);
                    if (room == null) {
                        valid = false;
                        err = "Không tìm thấy căn hộ \"" + roomNum + "\"";
                    } else if (room.getStatus() != Room.Status.AVAILABLE) {
                        valid = false;
                        err = "Căn hộ " + roomNum + " đang " + room.getStatusLabel() + ", không thể lập HĐ";
                    }
                }

                Tenant tenant = null;
                String cccd = normalizeCccd(cccdRaw);
                if (valid) {
                    if (cccd.isEmpty()) {
                        valid = false;
                        err = "CCCD cư dân không được để trống";
                    } else {
                        tenant = tenantDao.findByCccd(cccd);
                        if (tenant == null) {
                            valid = false;
                            err = "Không tìm thấy cư dân có CCCD " + cccd;
                        }
                    }
                }

                String startIso = null;
                String endIso = null;
                if (valid) {
                    startIso = AppFormat.toIsoDate(rawStart);
                    if (startIso == null) {
                        valid = false;
                        err = "Ngày bắt đầu không hợp lệ: " + rawStart;
                    }
                }
                if (valid) {
                    endIso = AppFormat.toIsoDate(rawEnd);
                    if (endIso == null) {
                        valid = false;
                        err = "Ngày kết thúc không hợp lệ: " + rawEnd;
                    }
                }
                if (valid && startIso != null && endIso != null) {
                    LocalDate dStart = DateUtils.toLocalDate(startIso);
                    LocalDate dEnd = DateUtils.toLocalDate(endIso);
                    if (dStart != null && dEnd != null && !dEnd.isAfter(dStart)) {
                        valid = false;
                        err = "Ngày kết thúc phải sau ngày bắt đầu";
                    }
                }

                long price = 0;
                if (valid) {
                    try {
                        String cleanPrice = priceStr.replaceAll("[^0-9]", "");
                        price = Long.parseLong(cleanPrice);
                        if (price <= 0) { valid = false; err = "Giá thuê phải > 0"; }
                    } catch (Exception e) {
                        valid = false; err = "Giá thuê không hợp lệ: " + priceStr;
                    }
                }

                long deposit = 0;
                if (valid && !depositStr.isEmpty()) {
                    try {
                        String cleanDeposit = depositStr.replaceAll("[^0-9]", "");
                        deposit = Long.parseLong(cleanDeposit);
                        if (deposit < 0) { valid = false; err = "Tiền cọc không được âm"; }
                    } catch (Exception e) {
                        valid = false; err = "Tiền cọc không hợp lệ: " + depositStr;
                    }
                }

                int occupants = 1;
                if (valid && !occStr.isEmpty()) {
                    try {
                        occupants = Integer.parseInt(occStr.replace(".0", ""));
                        if (occupants <= 0) { valid = false; err = "Số người ở phải > 0"; }
                    } catch (Exception e) {
                        valid = false; err = "Số người ở không hợp lệ: " + occStr;
                    }
                }

                Contract c = null;
                if (valid && room != null && tenant != null) {
                    c = new Contract();
                    c.setRoomId(room.getId());
                    c.setTenantId(tenant.getId());
                    c.setStartDate(startIso);
                    c.setEndDate(endIso);
                    c.setAgreedPrice(price);
                    c.setDepositAmount(deposit);
                    c.setNumOccupants(occupants);
                    c.setStatus(Contract.Status.ACTIVE);
                    c.setNote(note);
                }

                Object[] previewVals = {
                    rowNum,
                    valid ? "✓ Hợp lệ" : ("✕ " + err),
                    roomNum,
                    tenant != null ? (tenant.getFullName() + " (" + cccd + ")") : cccdRaw,
                    startIso != null ? AppFormat.formatDate(startIso) : rawStart,
                    endIso != null ? AppFormat.formatDate(endIso) : rawEnd,
                    valid ? CurrencyUtils.format(price) : priceStr,
                    valid ? CurrencyUtils.format(deposit) : depositStr,
                    occupants,
                    note
                };
                rows.add(new ImportRow<>(rowNum, valid, err, c, previewVals));
            }
        }
        return new ImportPreview<>(headers, rows);
    }

    public ImportSummary executeImportContracts(List<ImportRow<Contract>> rows) {
        ImportSummary summary = new ImportSummary();
        summary.total = rows.size();
        for (ImportRow<Contract> r : rows) {
            if (!r.isValid() || r.getData() == null) {
                summary.skipped++;
                continue;
            }
            try {
                Contract c = r.getData();
                contractService.createContract(c);
                summary.success++;
            } catch (Exception ex) {
                summary.skipped++;
                summary.messages.add("Dòng " + r.getRowNumber() + ": " + ex.getMessage());
            }
        }
        return summary;
    }

    // ==========================================
    // 7. UTILITY READINGS (Chỉ số điện nước)
    // ==========================================
    public void generateReadingTemplate(File file) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("ChiSoDienNuoc");
            CellStyle hStyle = createHeaderStyle(wb);

            String[] headers = {
                "Mã căn hộ (*)", "Kỳ chốt (YYYY-MM) (*)", "Điện cũ (kWh) (*)", "Điện mới (kWh) (*)",
                "Nước cũ (m³) (*)", "Nước mới (m³) (*)", "Ngày chốt (dd/MM/yyyy)"
            };
            Row hRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hStyle);
            }

            Object[][] samples = {
                {"101", DateUtils.currentMonth(), 1200, 1285, 45, 52, DateUtils.todayDisplay()},
                {"201", DateUtils.currentMonth(), 850, 920, 30, 36, DateUtils.todayDisplay()}
            };
            for (int r = 0; r < samples.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < samples[r].length; c++) {
                    Cell cell = row.createCell(c);
                    if (samples[r][c] instanceof Number n) {
                        cell.setCellValue(n.doubleValue());
                    } else {
                        cell.setCellValue(String.valueOf(samples[r][c]));
                    }
                }
            }

            autoSize(sheet, headers.length);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                wb.write(fos);
            }
        }
    }

    public ImportPreview<UtilityReading> previewReadings(File file, String defaultMonth) throws Exception {
        String[] headers = {
            "Dòng", "Trạng thái", "Căn hộ", "Kỳ chốt",
            "Điện cũ", "Điện mới", "Tiêu thụ điện",
            "Nước cũ", "Nước mới", "Tiêu thụ nước", "Ngày chốt"
        };
        List<ImportRow<UtilityReading>> rows = new ArrayList<>();

        try (InputStream is = new FileInputStream(file);
             Workbook wb = WorkbookFactory.create(is)) {
            Sheet sheet = wb.getSheetAt(0);
            int lastRow = sheet.getLastRowNum();

            for (int r = 1; r <= lastRow; r++) {
                Row row = sheet.getRow(r);
                if (isRowEmpty(row)) continue;

                int rowNum = r + 1;
                String roomNum = getCellString(row, 0);
                String monthRaw = getCellString(row, 1);
                String oldElecStr = getCellString(row, 2);
                String newElecStr = getCellString(row, 3);
                String oldWaterStr = getCellString(row, 4);
                String newWaterStr = getCellString(row, 5);
                String dateRaw = getCellString(row, 6);

                boolean valid = true;
                String err = null;

                Room room = null;
                if (roomNum.isEmpty()) {
                    valid = false;
                    err = "Mã căn hộ không được để trống";
                } else {
                    room = roomDao.findByRoomNumber(roomNum);
                    if (room == null) {
                        valid = false;
                        err = "Không tìm thấy căn hộ \"" + roomNum + "\"";
                    }
                }

                String month = monthRaw.trim();
                if (month.isEmpty()) {
                    month = (defaultMonth != null && !defaultMonth.isBlank()) ? defaultMonth : DateUtils.currentMonth();
                } else if (!month.matches("^\\d{4}-(0[1-9]|1[0-2])$")) {
                    valid = false;
                    err = "Kỳ chốt không đúng định dạng YYYY-MM: " + monthRaw;
                }

                double oldElec = 0;
                double newElec = 0;
                if (valid) {
                    try {
                        oldElec = Double.parseDouble(oldElecStr.replace(",", "."));
                        newElec = Double.parseDouble(newElecStr.replace(",", "."));
                        if (newElec < oldElec) {
                            valid = false;
                            err = "Điện mới (" + newElec + ") phải >= điện cũ (" + oldElec + ")";
                        }
                    } catch (Exception e) {
                        valid = false;
                        err = "Chỉ số điện không hợp lệ";
                    }
                }

                double oldWater = 0;
                double newWater = 0;
                if (valid) {
                    try {
                        oldWater = Double.parseDouble(oldWaterStr.replace(",", "."));
                        newWater = Double.parseDouble(newWaterStr.replace(",", "."));
                        if (newWater < oldWater) {
                            valid = false;
                            err = "Nước mới (" + newWater + ") phải >= nước cũ (" + oldWater + ")";
                        }
                    } catch (Exception e) {
                        valid = false;
                        err = "Chỉ số nước không hợp lệ";
                    }
                }

                String dateIso = null;
                if (valid) {
                    if (dateRaw.isEmpty()) {
                        dateIso = DateUtils.today();
                    } else {
                        dateIso = AppFormat.toIsoDate(dateRaw);
                        if (dateIso == null) dateIso = DateUtils.today();
                    }
                }

                UtilityReading ur = null;
                if (valid && room != null) {
                    ur = new UtilityReading();
                    ur.setRoomId(room.getId());
                    ur.setBillingMonth(month);
                    ur.setOldElectric(oldElec);
                    ur.setNewElectric(newElec);
                    ur.setOldWater(oldWater);
                    ur.setNewWater(newWater);
                    ur.setRecordedDate(dateIso);
                }

                Object[] previewVals = {
                    rowNum,
                    valid ? "✓ Hợp lệ" : ("✕ " + err),
                    roomNum,
                    month,
                    oldElec,
                    newElec,
                    String.format("%.1f kWh", (newElec - oldElec)),
                    oldWater,
                    newWater,
                    String.format("%.1f m³", (newWater - oldWater)),
                    dateIso != null ? AppFormat.formatDate(dateIso) : dateRaw
                };
                rows.add(new ImportRow<>(rowNum, valid, err, ur, previewVals));
            }
        }
        return new ImportPreview<>(headers, rows);
    }

    public ImportSummary executeImportReadings(List<ImportRow<UtilityReading>> rows) {
        ImportSummary summary = new ImportSummary();
        summary.total = rows.size();
        for (ImportRow<UtilityReading> r : rows) {
            if (!r.isValid() || r.getData() == null) {
                summary.skipped++;
                continue;
            }
            try {
                UtilityReading ur = r.getData();
                readingDao.insertOrUpdate(ur);
                summary.success++;
            } catch (Exception ex) {
                summary.skipped++;
                summary.messages.add("Dòng " + r.getRowNumber() + ": " + ex.getMessage());
            }
        }
        return summary;
    }

    // ==========================================
    // Common Styles
    // ==========================================
    private CellStyle createHeaderStyle(Workbook wb) {
        org.apache.poi.ss.usermodel.Font f = wb.createFont();
        f.setBold(true);
        f.setColor(IndexedColors.WHITE.getIndex());

        CellStyle s = wb.createCellStyle();
        s.setFont(f);
        s.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        s.setAlignment(HorizontalAlignment.CENTER);
        s.setVerticalAlignment(VerticalAlignment.CENTER);
        s.setBorderBottom(BorderStyle.THIN);
        s.setBorderTop(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN);
        s.setBorderRight(BorderStyle.THIN);
        return s;
    }

    private void autoSize(Sheet sheet, int cols) {
        for (int i = 0; i < cols; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i) + 1400, 4200));
        }
    }
}
