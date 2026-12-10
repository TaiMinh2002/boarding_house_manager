package com.bhm;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;

public class SampleExcelGenerator {

    private static CellStyle createHeaderStyle(Workbook wb) {
        Font f = wb.createFont();
        f.setBold(true);
        f.setColor(IndexedColors.WHITE.getIndex());
        f.setFontHeightInPoints((short) 11);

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

    private static CellStyle createDataStyle(Workbook wb, boolean center, boolean right) {
        CellStyle s = wb.createCellStyle();
        s.setVerticalAlignment(VerticalAlignment.CENTER);
        s.setBorderBottom(BorderStyle.THIN);
        s.setBorderTop(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN);
        s.setBorderRight(BorderStyle.THIN);
        if (center) s.setAlignment(HorizontalAlignment.CENTER);
        else if (right) s.setAlignment(HorizontalAlignment.RIGHT);
        else s.setAlignment(HorizontalAlignment.LEFT);
        return s;
    }

    private static void autoSize(Sheet sheet, int cols) {
        for (int i = 0; i < cols; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i) + 1600, 4800));
        }
    }

    public static void generateAll(File outDir) throws Exception {
        if (!outDir.exists()) outDir.mkdirs();

        // 1. TÒA NHÀ
        generateBuildings(new File(outDir, "01_DanhSach_ToaNha.xlsx"));

        // 2. CĂN HỘ
        generateRooms(new File(outDir, "02_DanhSach_CanHo.xlsx"));

        // 3. CƯ DÂN
        generateTenants(new File(outDir, "03_DanhSach_CuDan.xlsx"));

        // 4. HỢP ĐỒNG
        generateContracts(new File(outDir, "04_DanhSach_HopDong.xlsx"));

        // 5. TRANG THIẾT BỊ NỘI THẤT
        generateAssets(new File(outDir, "05_DanhSach_TrangThietBi.xlsx"));

        // 6. NGƯỜI Ở GHÉP
        generateOccupants(new File(outDir, "06_DanhSach_NguoiOGhep.xlsx"));

        // 7. CHỈ SỐ ĐIỆN NƯỚC
        generateReadings(new File(outDir, "07_DanhSach_ChiSoDienNuoc.xlsx"));

        System.out.println("Đã tạo thành công toàn bộ 7 file Excel mẫu tại: " + outDir.getAbsolutePath());
    }

    private static void generateBuildings(File file) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("DanhSachToaNha");
            sheet.setDefaultRowHeightInPoints(24);
            CellStyle hStyle = createHeaderStyle(wb);
            CellStyle cStyle = createDataStyle(wb, false, false);
            CellStyle numStyle = createDataStyle(wb, true, false);

            String[] headers = {"Tên tòa nhà (*)", "Địa chỉ", "Số tầng", "Mô tả / Tiện ích"};
            Row hRow = sheet.createRow(0);
            hRow.setHeightInPoints(28);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hStyle);
            }

            Object[][] data = {
                {"Chung cư mini Cầu Giấy Home", "Số 45, Ngõ 165 Cầu Giấy, Phường Dịch Vọng, Quận Cầu Giấy, Hà Nội", 6, "Thang máy, khóa vân tay, camera 24/7, hầm để xe rộng, máy giặt chung sân thượng"},
                {"Căn hộ dịch vụ Mỹ Đình Residence", "Số 18, Ngõ 20 Mỹ Đình, Phường Mỹ Đình 2, Quận Nam Từ Liêm, Hà Nội", 7, "Full nội thất cao cấp, thang máy thẻ từ, bảo vệ 24/7, hệ thống PCCC đạt chuẩn"},
                {"Nhà trọ Sinh viên Thanh Xuân", "Số 82, Ngõ 328 Nguyễn Trãi, Phường Thanh Xuân Trung, Quận Thanh Xuân, Hà Nội", 5, "Phòng khép kín có gác xép, giờ giấc tự do, sân phơi rộng rãi, gần ga Cát Linh"}
            };

            for (int r = 0; r < data.length; r++) {
                Row row = sheet.createRow(r + 1);
                row.setHeightInPoints(22);
                for (int c = 0; c < data[r].length; c++) {
                    Cell cell = row.createCell(c);
                    if (data[r][c] instanceof Number n) {
                        cell.setCellValue(n.doubleValue());
                        cell.setCellStyle(numStyle);
                    } else {
                        cell.setCellValue(String.valueOf(data[r][c]));
                        cell.setCellStyle(cStyle);
                    }
                }
            }

            autoSize(sheet, headers.length);
            try (FileOutputStream fos = new FileOutputStream(file)) { wb.write(fos); }
        }
    }

    private static void generateRooms(File file) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("DanhSachCanHo");
            sheet.setDefaultRowHeightInPoints(24);
            CellStyle hStyle = createHeaderStyle(wb);
            CellStyle cStyle = createDataStyle(wb, false, false);
            CellStyle centerStyle = createDataStyle(wb, true, false);
            CellStyle rightStyle = createDataStyle(wb, false, true);

            String[] headers = {"Mã căn hộ (*)", "Tòa nhà", "Loại căn hộ", "Tầng (*)", "Diện tích (m2)", "Giá thuê (đ) (*)", "Số người tối đa", "Trạng thái", "Ghi chú"};
            Row hRow = sheet.createRow(0);
            hRow.setHeightInPoints(28);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hStyle);
            }

            Object[][] data = {
                {"101", "Chung cư mini Cầu Giấy Home", "Studio", 1, 25.0, 3500000, 2, "Trống", "Căn Studio tầng 1 view thoáng"},
                {"102", "Chung cư mini Cầu Giấy Home", "Studio", 1, 25.0, 3500000, 2, "Trống", "Căn Studio tầng 1 tiện đi lại"},
                {"201", "Chung cư mini Cầu Giấy Home", "1 Phòng ngủ", 2, 32.0, 4500000, 2, "Trống", "1PN + 1PK ban công riêng"},
                {"202", "Chung cư mini Cầu Giấy Home", "1 Phòng ngủ", 2, 32.0, 4500000, 2, "Trống", "1PN + 1PK thoáng mát"},
                {"301", "Chung cư mini Cầu Giấy Home", "2 Phòng ngủ", 3, 48.0, 6000000, 4, "Trống", "2PN cho gia đình trẻ"},
                {"MD101", "Căn hộ dịch vụ Mỹ Đình Residence", "Studio", 1, 28.0, 4200000, 2, "Trống", "Full đồ cao cấp"},
                {"MD201", "Căn hộ dịch vụ Mỹ Đình Residence", "1 Phòng ngủ", 2, 35.0, 5200000, 2, "Trống", "View đường lớn Mỹ Đình"},
                {"MD301", "Căn hộ dịch vụ Mỹ Đình Residence", "Duplex", 3, 40.0, 6500000, 3, "Trống", "Duplex thông tầng sang trọng"},
                {"TX101", "Nhà trọ Sinh viên Thanh Xuân", "Studio", 1, 20.0, 2500000, 2, "Trống", "Phòng gác xép khép kín"},
                {"TX201", "Nhà trọ Sinh viên Thanh Xuân", "Studio", 2, 22.0, 2800000, 2, "Trống", "Gần ga tàu điện trên cao"}
            };

            for (int r = 0; r < data.length; r++) {
                Row row = sheet.createRow(r + 1);
                row.setHeightInPoints(22);
                for (int c = 0; c < data[r].length; c++) {
                    Cell cell = row.createCell(c);
                    Object val = data[r][c];
                    if (val instanceof Number n) {
                        cell.setCellValue(n.doubleValue());
                        cell.setCellStyle(c == 5 ? rightStyle : centerStyle);
                    } else {
                        cell.setCellValue(String.valueOf(val));
                        cell.setCellStyle((c == 0 || c == 7) ? centerStyle : cStyle);
                    }
                }
            }

            autoSize(sheet, headers.length);
            try (FileOutputStream fos = new FileOutputStream(file)) { wb.write(fos); }
        }
    }

    private static void generateTenants(File file) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("DanhSachCuDan");
            sheet.setDefaultRowHeightInPoints(24);
            CellStyle hStyle = createHeaderStyle(wb);
            CellStyle cStyle = createDataStyle(wb, false, false);
            CellStyle centerStyle = createDataStyle(wb, true, false);

            String[] headers = {"Họ và tên (*)", "CCCD / CMND (*)", "Số điện thoại", "Ngày sinh (dd/MM/yyyy)", "Quê quán", "Biển số xe"};
            Row hRow = sheet.createRow(0);
            hRow.setHeightInPoints(28);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hStyle);
            }

            String[][] data = {
                {"Nguyễn Văn An", "001095001234", "0901234567", "15/03/1995", "Hà Nội", "29D1-123.45"},
                {"Trần Thị Bình", "001098005678", "0912345678", "22/07/1998", "Nam Định", "18B2-567.89"},
                {"Lê Hoàng Cường", "001093009012", "0923456789", "08/11/1993", "Thanh Hóa", "36B4-901.23"},
                {"Phạm Thùy Dung", "001099003456", "0934567890", "30/01/1999", "Nghệ An", "37C1-345.67"},
                {"Vũ Đức Em", "001097007890", "0945678901", "14/05/1997", "Hải Phòng", "15F1-789.01"},
                {"Hoàng Thu Giang", "001096008899", "0966778899", "18/09/1996", "Bắc Ninh", "99G1-888.99"}
            };

            for (int r = 0; r < data.length; r++) {
                Row row = sheet.createRow(r + 1);
                row.setHeightInPoints(22);
                for (int c = 0; c < data[r].length; c++) {
                    Cell cell = row.createCell(c);
                    cell.setCellValue(data[r][c]);
                    cell.setCellStyle((c == 1 || c == 2 || c == 3 || c == 5) ? centerStyle : cStyle);
                }
            }

            autoSize(sheet, headers.length);
            try (FileOutputStream fos = new FileOutputStream(file)) { wb.write(fos); }
        }
    }

    private static void generateContracts(File file) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("DanhSachHopDong");
            sheet.setDefaultRowHeightInPoints(24);
            CellStyle hStyle = createHeaderStyle(wb);
            CellStyle cStyle = createDataStyle(wb, false, false);
            CellStyle centerStyle = createDataStyle(wb, true, false);
            CellStyle rightStyle = createDataStyle(wb, false, true);

            String[] headers = {
                "Mã căn hộ (*)", "CCCD Cư dân đại diện (*)", "Ngày bắt đầu (dd/MM/yyyy) (*)",
                "Ngày kết thúc (dd/MM/yyyy) (*)", "Giá thuê thỏa thuận (đ) (*)", "Tiền đặt cọc (đ)",
                "Số người ở", "Ghi chú"
            };
            Row hRow = sheet.createRow(0);
            hRow.setHeightInPoints(28);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hStyle);
            }

            Object[][] data = {
                {"101", "001095001234", "01/01/2026", "31/12/2026", 3500000, 7000000, 2, "Hợp đồng thuê 1 năm, cọc 2 tháng"},
                {"201", "001098005678", "01/03/2026", "31/12/2026", 4500000, 4500000, 2, "Hợp đồng thuê 10 tháng, cọc 1 tháng"},
                {"MD101", "001093009012", "15/02/2026", "14/02/2027", 4200000, 8400000, 2, "Khách làm việc tại Duy Tân"},
                {"MD201", "001099003456", "01/04/2026", "31/03/2027", 5200000, 10400000, 2, "Thanh toán 3 tháng/lần"},
                {"TX101", "001097007890", "01/02/2026", "31/07/2026", 2500000, 2500000, 2, "Sinh viên năm 3 ĐH KHTN"}
            };

            for (int r = 0; r < data.length; r++) {
                Row row = sheet.createRow(r + 1);
                row.setHeightInPoints(22);
                for (int c = 0; c < data[r].length; c++) {
                    Cell cell = row.createCell(c);
                    Object val = data[r][c];
                    if (val instanceof Number n) {
                        cell.setCellValue(n.doubleValue());
                        cell.setCellStyle((c == 4 || c == 5) ? rightStyle : centerStyle);
                    } else {
                        cell.setCellValue(String.valueOf(val));
                        cell.setCellStyle((c == 0 || c == 1 || c == 2 || c == 3) ? centerStyle : cStyle);
                    }
                }
            }

            autoSize(sheet, headers.length);
            try (FileOutputStream fos = new FileOutputStream(file)) { wb.write(fos); }
        }
    }

    private static void generateAssets(File file) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("DanhSachTrangThietBi");
            sheet.setDefaultRowHeightInPoints(24);
            CellStyle hStyle = createHeaderStyle(wb);
            CellStyle cStyle = createDataStyle(wb, false, false);
            CellStyle centerStyle = createDataStyle(wb, true, false);

            String[] headers = {"Tên thiết bị / Nội thất (*)", "Số lượng", "Tình trạng", "Ghi chú"};
            Row hRow = sheet.createRow(0);
            hRow.setHeightInPoints(28);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hStyle);
            }

            Object[][] data = {
                {"Điều hòa Daikin Inverter 9000BTU", 1, "Tốt", "Mới bảo dưỡng, có điều khiển"},
                {"Tủ lạnh Casper 185 lít", 1, "Tốt", "Ngăn đá không đóng tuyết"},
                {"Bình nóng lạnh Rossi 20L", 1, "Tốt", "Đèn báo hoạt động chuẩn"},
                {"Giường ngủ gỗ sồi 1m6 x 2m", 1, "Tốt", "Kèm dát giường gỗ tự nhiên"},
                {"Tủ quần áo 3 cánh gỗ MDF", 1, "Tốt", "Có gương soi cánh giữa"},
                {"Bếp từ đôi Sunhouse", 1, "Khá", "Mặt kính cường lực"},
                {"Máy hút mùi Faster", 1, "Tốt", "Lưới lọc sạch sẽ"}
            };

            for (int r = 0; r < data.length; r++) {
                Row row = sheet.createRow(r + 1);
                row.setHeightInPoints(22);
                for (int c = 0; c < data[r].length; c++) {
                    Cell cell = row.createCell(c);
                    Object val = data[r][c];
                    if (val instanceof Number n) {
                        cell.setCellValue(n.doubleValue());
                        cell.setCellStyle(centerStyle);
                    } else {
                        cell.setCellValue(String.valueOf(val));
                        cell.setCellStyle(c == 2 ? centerStyle : cStyle);
                    }
                }
            }

            autoSize(sheet, headers.length);
            try (FileOutputStream fos = new FileOutputStream(file)) { wb.write(fos); }
        }
    }

    private static void generateOccupants(File file) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("NguoiOGhep");
            sheet.setDefaultRowHeightInPoints(24);
            CellStyle hStyle = createHeaderStyle(wb);
            CellStyle cStyle = createDataStyle(wb, false, false);
            CellStyle centerStyle = createDataStyle(wb, true, false);

            String[] headers = {"Họ và tên (*)", "CCCD / CMND (*)", "Số điện thoại", "Quan hệ", "Biển số xe"};
            Row hRow = sheet.createRow(0);
            hRow.setHeightInPoints(28);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hStyle);
            }

            String[][] data = {
                {"Nguyễn Hoàng Long", "001099008877", "0918889999", "Bạn ở ghép", "29H1-888.88"},
                {"Lê Mai Trang", "001098006655", "0987654321", "Vợ/Chồng", "30M2-666.55"},
                {"Trần Minh Tuấn", "001095004433", "0977112233", "Em trai", "18C1-444.33"}
            };

            for (int r = 0; r < data.length; r++) {
                Row row = sheet.createRow(r + 1);
                row.setHeightInPoints(22);
                for (int c = 0; c < data[r].length; c++) {
                    Cell cell = row.createCell(c);
                    cell.setCellValue(data[r][c]);
                    cell.setCellStyle((c == 1 || c == 2 || c == 4) ? centerStyle : cStyle);
                }
            }

            autoSize(sheet, headers.length);
            try (FileOutputStream fos = new FileOutputStream(file)) { wb.write(fos); }
        }
    }

    private static void generateReadings(File file) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("ChiSoDienNuoc");
            sheet.setDefaultRowHeightInPoints(24);
            CellStyle hStyle = createHeaderStyle(wb);
            CellStyle centerStyle = createDataStyle(wb, true, false);
            CellStyle rightStyle = createDataStyle(wb, false, true);

            String[] headers = {
                "Mã căn hộ (*)", "Kỳ chốt (YYYY-MM) (*)", "Điện cũ (kWh) (*)", "Điện mới (kWh) (*)",
                "Nước cũ (m³) (*)", "Nước mới (m³) (*)", "Ngày chốt (dd/MM/yyyy)"
            };
            Row hRow = sheet.createRow(0);
            hRow.setHeightInPoints(28);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hStyle);
            }

            Object[][] data = {
                {"101", "2026-11", 1200, 1295, 45, 53, "20/11/2026"},
                {"201", "2026-11", 850, 935, 30, 38, "20/11/2026"},
                {"MD101", "2026-11", 1500, 1630, 55, 66, "20/11/2026"},
                {"MD201", "2026-11", 920, 1010, 40, 49, "20/11/2026"},
                {"TX101", "2026-11", 640, 710, 25, 32, "20/11/2026"}
            };

            for (int r = 0; r < data.length; r++) {
                Row row = sheet.createRow(r + 1);
                row.setHeightInPoints(22);
                for (int c = 0; c < data[r].length; c++) {
                    Cell cell = row.createCell(c);
                    Object val = data[r][c];
                    if (val instanceof Number n) {
                        cell.setCellValue(n.doubleValue());
                        cell.setCellStyle(rightStyle);
                    } else {
                        cell.setCellValue(String.valueOf(val));
                        cell.setCellStyle(centerStyle);
                    }
                }
            }

            autoSize(sheet, headers.length);
            try (FileOutputStream fos = new FileOutputStream(file)) { wb.write(fos); }
        }
    }

    public static void main(String[] args) {
        try {
            File dir = new File("mau_excel_import");
            generateAll(dir);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
