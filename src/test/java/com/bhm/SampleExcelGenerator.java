package com.bhm;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Creates the seven import workbooks from one consistent set of fictional data. */
public class SampleExcelGenerator {
    private record Template(String fileName, String sheetName, Set<Integer> numberColumns) {}

    private static final List<Template> TEMPLATES = List.of(
            new Template("01_DanhSach_ToaNha", "DanhSachToaNha", Set.of(2)),
            new Template("02_DanhSach_CanHo", "DanhSachCanHo", Set.of(3, 4, 5, 6)),
            new Template("03_DanhSach_CuDan", "DanhSachCuDan", Set.of()),
            new Template("04_DanhSach_HopDong", "DanhSachHopDong", Set.of(4, 5, 6)),
            new Template("05_DanhSach_TrangThietBi", "DanhSachTrangThietBi", Set.of(1)),
            new Template("06_DanhSach_NguoiOGhep", "NguoiOGhep", Set.of()),
            new Template("07_DanhSach_ChiSoDienNuoc", "ChiSoDienNuoc", Set.of(2, 3, 4, 5))
    );

    public static void generateAll(File outDir) throws Exception {
        if (!outDir.exists() && !outDir.mkdirs()) {
            throw new IllegalStateException("Không tạo được thư mục: " + outDir);
        }
        for (Template template : TEMPLATES) {
            generate(template, new File(outDir, template.fileName() + ".xlsx"));
        }
        System.out.println("Đã tạo thành công 7 file Excel mẫu tại: " + outDir.getAbsolutePath());
    }

    private static void generate(Template template, File file) throws Exception {
        List<String[]> rows = readTsv(template.fileName() + ".tsv");
        if (rows.size() < 2) throw new IllegalStateException("Mẫu không có dữ liệu: " + template.fileName());

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(template.sheetName());
            sheet.setDefaultRowHeightInPoints(22);
            sheet.createFreezePane(0, 1);
            sheet.setDisplayGridlines(false);

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerFont.setFontHeightInPoints((short) 10);
            CellStyle header = workbook.createCellStyle();
            header.setFont(headerFont);
            header.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
            header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            header.setAlignment(HorizontalAlignment.CENTER);
            header.setVerticalAlignment(VerticalAlignment.CENTER);
            header.setWrapText(true);

            CellStyle text = dataStyle(workbook, false, false);
            CellStyle altText = dataStyle(workbook, true, false);
            CellStyle number = dataStyle(workbook, false, true);
            CellStyle altNumber = dataStyle(workbook, true, true);
            CellStyle decimal = workbook.createCellStyle();
            decimal.cloneStyleFrom(number);
            decimal.setDataFormat(workbook.createDataFormat().getFormat("0.0"));
            CellStyle altDecimal = workbook.createCellStyle();
            altDecimal.cloneStyleFrom(altNumber);
            altDecimal.setDataFormat(workbook.createDataFormat().getFormat("0.0"));

            int columns = rows.get(0).length;
            for (int r = 0; r < rows.size(); r++) {
                String[] values = rows.get(r);
                if (values.length != columns) {
                    throw new IllegalStateException("Sai số cột tại dòng " + (r + 1) + " của " + template.fileName());
                }
                Row row = sheet.createRow(r);
                row.setHeightInPoints(r == 0 ? 34 : 22);
                for (int c = 0; c < columns; c++) {
                    Cell cell = row.createCell(c);
                    if (r == 0) {
                        cell.setCellValue(values[c]);
                        cell.setCellStyle(header);
                    } else if (template.numberColumns().contains(c)) {
                        cell.setCellValue(Double.parseDouble(values[c]));
                        boolean area = template.fileName().equals("02_DanhSach_CanHo") && c == 4;
                        cell.setCellStyle(area ? (r % 2 == 0 ? altDecimal : decimal)
                                : (r % 2 == 0 ? altNumber : number));
                    } else {
                        cell.setCellValue(values[c]);
                        cell.setCellStyle(r % 2 == 0 ? altText : text);
                    }
                }
            }
            sheet.setAutoFilter(new CellRangeAddress(0, rows.size() - 1, 0, columns - 1));
            for (int c = 0; c < columns; c++) {
                sheet.autoSizeColumn(c);
                sheet.setColumnWidth(c, Math.min(11000, Math.max(4700, sheet.getColumnWidth(c) + 1100)));
            }
            try (FileOutputStream output = new FileOutputStream(file)) {
                workbook.write(output);
            }
        }
    }

    private static CellStyle dataStyle(XSSFWorkbook workbook, boolean alternate, boolean numeric) {
        CellStyle style = workbook.createCellStyle();
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setAlignment(numeric ? HorizontalAlignment.RIGHT : HorizontalAlignment.LEFT);
        style.setBorderBottom(BorderStyle.HAIR);
        style.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        if (alternate) {
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        if (numeric) style.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));
        return style;
    }

    private static List<String[]> readTsv(String name) throws Exception {
        try (InputStream input = SampleExcelGenerator.class.getResourceAsStream("/sample_excel/" + name)) {
            if (input == null) throw new IllegalStateException("Không tìm thấy dữ liệu mẫu: " + name);
            String content = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            List<String[]> rows = new ArrayList<>();
            for (String line : content.split("\\R")) {
                if (!line.isBlank()) rows.add(line.split("\\t", -1));
            }
            return rows;
        }
    }

    public static void main(String[] args) {
        try {
            generateAll(new File(args.length == 0 ? "mau_excel_import" : args[0]));
        } catch (Exception e) {
            throw new RuntimeException("Không tạo được bộ mẫu Excel", e);
        }
    }
}
