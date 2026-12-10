package com.bhm.service;

import com.bhm.dao.ContractDao;
import com.bhm.dao.InvoiceDao;
import com.bhm.dao.SettingDao;
import com.bhm.model.Contract;
import com.bhm.model.InvoiceDetailDTO;
import com.bhm.util.CurrencyUtils;
import com.bhm.util.DateUtils;

// OpenPDF explicit imports (tránh xung đột Cell/Row với POI)
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

// Apache POI explicit imports
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class ExportService {
    private static final Logger LOGGER = Logger.getLogger(ExportService.class.getName());

    private final InvoiceDao invoiceDao = new InvoiceDao();
    private final SettingDao settingDao = new SettingDao();
    private final ContractDao contractDao = new ContractDao();

    /**
     * Dò tìm font TrueType hỗ trợ tiếng Việt trên macOS, Windows hoặc hệ thống.
     */
    private BaseFont loadVietnameseFont() {
        String[] fontPaths = {
            "/System/Library/Fonts/Supplemental/Arial.ttf",
            "/System/Library/Fonts/Supplemental/Tahoma.ttf",
            "/Library/Fonts/Arial.ttf",
            "/Library/Fonts/Tahoma.ttf",
            "C:/Windows/Fonts/arial.ttf",
            "C:/Windows/Fonts/tahoma.ttf",
            "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
        };

        for (String path : fontPaths) {
            File f = new File(path);
            if (f.exists() && f.canRead()) {
                try {
                    return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                } catch (Exception e) {
                    LOGGER.warning("Không nạp được font từ " + path + ": " + e.getMessage());
                }
            }
        }

        // Fallback sang Helvetica chuẩn
        try {
            return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
        } catch (Exception e) {
            throw new RuntimeException("Không thể nạp font cho PDF: " + e.getMessage(), e);
        }
    }

    /**
     * Xuất phiếu báo tiền phòng ra file PDF tiếng Việt đẹp và đầy đủ chi tiết.
     */
    public void exportInvoicePdf(InvoiceDetailDTO dto, File outputFile) throws Exception {
        BaseFont baseFont = loadVietnameseFont();
        com.lowagie.text.Font titleFont = new com.lowagie.text.Font(baseFont, 16, com.lowagie.text.Font.BOLD, new java.awt.Color(30, 64, 175));
        com.lowagie.text.Font subTitleFont = new com.lowagie.text.Font(baseFont, 11, com.lowagie.text.Font.ITALIC, java.awt.Color.GRAY);
        com.lowagie.text.Font headerFont = new com.lowagie.text.Font(baseFont, 10, com.lowagie.text.Font.BOLD, java.awt.Color.WHITE);
        com.lowagie.text.Font regularFont = new com.lowagie.text.Font(baseFont, 10, com.lowagie.text.Font.NORMAL);
        com.lowagie.text.Font boldFont = new com.lowagie.text.Font(baseFont, 10, com.lowagie.text.Font.BOLD);
        com.lowagie.text.Font totalFont = new com.lowagie.text.Font(baseFont, 12, com.lowagie.text.Font.BOLD, new java.awt.Color(30, 64, 175));
        com.lowagie.text.Font debtFont = new com.lowagie.text.Font(baseFont, 12, com.lowagie.text.Font.BOLD, new java.awt.Color(220, 38, 38));

        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(doc, new FileOutputStream(outputFile));
        doc.open();

        // 1. Header
        Paragraph pTitle = new Paragraph("PHIẾU BÁO TIỀN PHÒNG & DỊCH VỤ", titleFont);
        pTitle.setAlignment(Element.ALIGN_CENTER);
        doc.add(pTitle);
        Paragraph simulation = new Paragraph("DỮ LIỆU MÔ PHỎNG - Không xác nhận giao dịch thực", subTitleFont);
        simulation.setAlignment(Element.ALIGN_CENTER);
        doc.add(simulation);

        Paragraph pMonth = new Paragraph("Kỳ thanh toán: " + dto.getBillingMonth() + "  |  Ngày in: " + DateUtils.formatDisplay(DateUtils.today()), subTitleFont);
        pMonth.setAlignment(Element.ALIGN_CENTER);
        pMonth.setSpacingAfter(15);
        doc.add(pMonth);

        // 2. Thông tin khách & phòng
        Contract contract = contractDao.findById(dto.getContractId());
        int numOccupants = contract != null ? contract.getNumOccupants() : 1;

        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setWidths(new float[]{50, 50});
        infoTable.setSpacingAfter(15);

        infoTable.addCell(createNoBorderCell("Phòng số: " + dto.getRoomNumber(), boldFont));
        infoTable.addCell(createNoBorderCell("Khách thuê: " + dto.getTenantName(), boldFont));
        infoTable.addCell(createNoBorderCell("Số người ở: " + numOccupants + " người", regularFont));
        infoTable.addCell(createNoBorderCell("Trạng thái: " + dto.getStatusLabel(), regularFont));

        doc.add(infoTable);

        // 3. Bảng chi tiết từng khoản thu
        Map<String, String> settings = settingDao.findAllAsMap();
        long elecUnitPrice = Long.parseLong(settings.getOrDefault("electric_unit_price", "3800"));
        long waterUnitPrice = Long.parseLong(settings.getOrDefault("water_unit_price", "25000"));
        String waterMode = settings.getOrDefault("water_calc_mode", "BY_METER");

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{30, 14, 14, 14, 14, 14});
        table.setSpacingAfter(15);

        // Table Header
        java.awt.Color thBg = new java.awt.Color(37, 99, 235);
        table.addCell(createHeaderCell("Khoản thu", headerFont, thBg));
        table.addCell(createHeaderCell("Chỉ số cũ", headerFont, thBg));
        table.addCell(createHeaderCell("Chỉ số mới", headerFont, thBg));
        table.addCell(createHeaderCell("Số lượng", headerFont, thBg));
        table.addCell(createHeaderCell("Đơn giá", headerFont, thBg));
        table.addCell(createHeaderCell("Thành tiền", headerFont, thBg));

        // Rows
        // 1. Tiền phòng
        addRow(table, "Tiền thuê phòng", "-", "-", "Theo ngày thuê", CurrencyUtils.formatPlain(dto.getRoomFee()), CurrencyUtils.formatPlain(dto.getRoomFee()), regularFont);

        // 2. Tiền điện
        double elecUsage = Math.max(0, dto.getNewElectric() - dto.getOldElectric());
        addRow(table, "Tiền điện", String.valueOf(dto.getOldElectric()), String.valueOf(dto.getNewElectric()),
            String.format("%.1f kWh", elecUsage), CurrencyUtils.formatPlain(elecUnitPrice), CurrencyUtils.formatPlain(dto.getElectricFee()), regularFont);

        // 3. Tiền nước
        double waterUsage = Math.max(0, dto.getNewWater() - dto.getOldWater());
        String waterQty = "BY_METER".equals(waterMode) ? String.format("%.1f m³", waterUsage) : (numOccupants + " người");
        addRow(table, "Tiền nước (" + ("BY_METER".equals(waterMode) ? "Đồng hồ" : "Theo người") + ")",
            "BY_METER".equals(waterMode) ? String.valueOf(dto.getOldWater()) : "-",
            "BY_METER".equals(waterMode) ? String.valueOf(dto.getNewWater()) : "-",
            waterQty, CurrencyUtils.formatPlain(waterUnitPrice), CurrencyUtils.formatPlain(dto.getWaterFee()), regularFont);

        // 4. Dịch vụ chung
        addRow(table, "Dịch vụ (Wifi, rác, gửi xe)", "-", "-", numOccupants + " người", "-", CurrencyUtils.formatPlain(dto.getServiceFee()), regularFont);

        // 5. Phụ thu / giảm trừ
        if (dto.getExtraFee() != 0) {
            String sign = dto.getExtraFee() > 0 ? "+" : "";
            addRow(table, "Phụ thu / Giảm trừ", "-", "-", "-", "-", sign + CurrencyUtils.formatPlain(dto.getExtraFee()), regularFont);
        }

        doc.add(table);

        // 4. Bảng tổng kết thanh toán
        PdfPTable summary = new PdfPTable(2);
        summary.setWidthPercentage(50);
        summary.setHorizontalAlignment(Element.ALIGN_RIGHT);
        summary.setWidths(new float[]{50, 50});
        summary.setSpacingAfter(25);

        summary.addCell(createNoBorderCell("TỔNG TIỀN PHẢI ĐÓNG:", boldFont));
        summary.addCell(createNoBorderCell(CurrencyUtils.format(dto.getTotalAmount()), totalFont));

        summary.addCell(createNoBorderCell("Đã thanh toán:", regularFont));
        summary.addCell(createNoBorderCell(CurrencyUtils.format(dto.getPaidAmount()), boldFont));

        summary.addCell(createNoBorderCell("CÒN PHẢI NỘP:", boldFont));
        summary.addCell(createNoBorderCell(CurrencyUtils.format(dto.getRemaining()), dto.getRemaining() > 0 ? debtFont : boldFont));

        doc.add(summary);

        // 5. Phần chữ ký xác nhận
        PdfPTable signTable = new PdfPTable(2);
        signTable.setWidthPercentage(100);
        signTable.setWidths(new float[]{50, 50});

        PdfPCell cSignLeft = new PdfPCell();
        cSignLeft.setBorder(Rectangle.NO_BORDER);
        Paragraph pLeft = new Paragraph("NGƯỜI NỘP TIỀN\n(Ký và ghi rõ họ tên)\n\n\n\n", boldFont);
        pLeft.setAlignment(Element.ALIGN_CENTER);
        cSignLeft.addElement(pLeft);

        PdfPCell cSignRight = new PdfPCell();
        cSignRight.setBorder(Rectangle.NO_BORDER);
        Paragraph pRight = new Paragraph("NGƯỜI LẬP PHIẾU\n(Ký và ghi rõ họ tên)\n\n\n\n", boldFont);
        pRight.setAlignment(Element.ALIGN_CENTER);
        cSignRight.addElement(pRight);

        signTable.addCell(cSignLeft);
        signTable.addCell(cSignRight);
        doc.add(signTable);

        doc.close();
        LOGGER.info("Xuất PDF thành công: " + outputFile.getAbsolutePath());
    }

    private PdfPCell createHeaderCell(String text, com.lowagie.text.Font font, java.awt.Color bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bg);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(6);
        return cell;
    }

    private PdfPCell createNoBorderCell(String text, com.lowagie.text.Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(3);
        return cell;
    }

    private void addRow(PdfPTable table, String col0, String col1, String col2, String col3, String col4, String col5, com.lowagie.text.Font font) {
        PdfPCell c0 = new PdfPCell(new Phrase(col0, font)); c0.setPadding(5); table.addCell(c0);
        PdfPCell c1 = new PdfPCell(new Phrase(col1, font)); c1.setPadding(5); c1.setHorizontalAlignment(Element.ALIGN_CENTER); table.addCell(c1);
        PdfPCell c2 = new PdfPCell(new Phrase(col2, font)); c2.setPadding(5); c2.setHorizontalAlignment(Element.ALIGN_CENTER); table.addCell(c2);
        PdfPCell c3 = new PdfPCell(new Phrase(col3, font)); c3.setPadding(5); c3.setHorizontalAlignment(Element.ALIGN_CENTER); table.addCell(c3);
        PdfPCell c4 = new PdfPCell(new Phrase(col4, font)); c4.setPadding(5); c4.setHorizontalAlignment(Element.ALIGN_RIGHT); table.addCell(c4);
        PdfPCell c5 = new PdfPCell(new Phrase(col5, font)); c5.setPadding(5); c5.setHorizontalAlignment(Element.ALIGN_RIGHT); table.addCell(c5);
    }

    /**
     * Xuất báo cáo doanh thu cả năm ra file Excel .xlsx
     */
    public void exportMonthlyRevenueExcel(int year, File outputFile) throws Exception {
        List<InvoiceDao.MonthlyStat> stats = invoiceDao.getMonthlyStatsForYear(year);

        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Doanh Thu " + year);

            // Styles
            org.apache.poi.ss.usermodel.Font titleFont = wb.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setColor(IndexedColors.DARK_BLUE.getIndex());

            CellStyle titleStyle = wb.createCellStyle();
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);

            org.apache.poi.ss.usermodel.Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = wb.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            DataFormat df = wb.createDataFormat();
            CellStyle moneyStyle = wb.createCellStyle();
            moneyStyle.setDataFormat(df.getFormat("#,##0 \"đ\""));
            moneyStyle.setBorderBottom(BorderStyle.THIN);
            moneyStyle.setBorderTop(BorderStyle.THIN);
            moneyStyle.setBorderLeft(BorderStyle.THIN);
            moneyStyle.setBorderRight(BorderStyle.THIN);

            CellStyle centerStyle = wb.createCellStyle();
            centerStyle.setAlignment(HorizontalAlignment.CENTER);
            centerStyle.setBorderBottom(BorderStyle.THIN);
            centerStyle.setBorderTop(BorderStyle.THIN);
            centerStyle.setBorderLeft(BorderStyle.THIN);
            centerStyle.setBorderRight(BorderStyle.THIN);

            org.apache.poi.ss.usermodel.Font totalFont = wb.createFont();
            totalFont.setBold(true);

            CellStyle totalMoneyStyle = wb.createCellStyle();
            totalMoneyStyle.setFont(totalFont);
            totalMoneyStyle.setDataFormat(df.getFormat("#,##0 \"đ\""));
            totalMoneyStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            totalMoneyStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            totalMoneyStyle.setBorderBottom(BorderStyle.DOUBLE);
            totalMoneyStyle.setBorderTop(BorderStyle.THIN);
            totalMoneyStyle.setBorderLeft(BorderStyle.THIN);
            totalMoneyStyle.setBorderRight(BorderStyle.THIN);

            CellStyle totalCenterStyle = wb.createCellStyle();
            totalCenterStyle.setFont(totalFont);
            totalCenterStyle.setAlignment(HorizontalAlignment.CENTER);
            totalCenterStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            totalCenterStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            totalCenterStyle.setBorderBottom(BorderStyle.DOUBLE);
            totalCenterStyle.setBorderTop(BorderStyle.THIN);
            totalCenterStyle.setBorderLeft(BorderStyle.THIN);
            totalCenterStyle.setBorderRight(BorderStyle.THIN);

            // Title row
            Row r0 = sheet.createRow(0);
            Cell cTitle = r0.createCell(0);
            cTitle.setCellValue("BÁO CÁO DOANH THU & CÔNG NỢ NĂM " + year);
            cTitle.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));

            Row rSub = sheet.createRow(1);
            Cell cSub = rSub.createCell(0);
            cSub.setCellValue("Ngày xuất báo cáo: " + DateUtils.formatDisplay(DateUtils.today()));
            CellStyle subStyle = wb.createCellStyle();
            subStyle.setAlignment(HorizontalAlignment.CENTER);
            cSub.setCellStyle(subStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 6));

            // Header row (index 3)
            String[] headers = {
                "Tháng", "Doanh thu thực thu", "Công nợ còn lại", "Tổng tiền hóa đơn",
                "Số HĐ đã thu", "Tổng số HĐ", "Tỷ lệ thu hồi"
            };
            Row hRow = sheet.createRow(3);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(headerStyle);
            }

            // Data rows
            long sumRev = 0, sumDebt = 0, sumTotal = 0;
            int sumPaidCnt = 0, sumTotalCnt = 0;

            int rowIdx = 4;
            for (InvoiceDao.MonthlyStat s : stats) {
                Row r = sheet.createRow(rowIdx++);

                Cell c0 = r.createCell(0); c0.setCellValue("Tháng " + s.month); c0.setCellStyle(centerStyle);
                Cell c1 = r.createCell(1); c1.setCellValue(s.revenue); c1.setCellStyle(moneyStyle);
                Cell c2 = r.createCell(2); c2.setCellValue(s.debt); c2.setCellStyle(moneyStyle);
                Cell c3 = r.createCell(3); c3.setCellValue(s.totalInvoiced); c3.setCellStyle(moneyStyle);
                Cell c4 = r.createCell(4); c4.setCellValue(s.paidCount); c4.setCellStyle(centerStyle);
                Cell c5 = r.createCell(5); c5.setCellValue(s.totalCount); c5.setCellStyle(centerStyle);

                double rate = s.totalInvoiced > 0 ? (s.revenue * 100.0 / s.totalInvoiced) : 0.0;
                Cell c6 = r.createCell(6); c6.setCellValue(String.format("%.1f%%", rate)); c6.setCellStyle(centerStyle);

                sumRev += s.revenue;
                sumDebt += s.debt;
                sumTotal += s.totalInvoiced;
                sumPaidCnt += s.paidCount;
                sumTotalCnt += s.totalCount;
            }

            // Summary Total row
            Row totRow = sheet.createRow(rowIdx);
            Cell t0 = totRow.createCell(0); t0.setCellValue("TỔNG CẢ NĂM"); t0.setCellStyle(totalCenterStyle);
            Cell t1 = totRow.createCell(1); t1.setCellValue(sumRev); t1.setCellStyle(totalMoneyStyle);
            Cell t2 = totRow.createCell(2); t2.setCellValue(sumDebt); t2.setCellStyle(totalMoneyStyle);
            Cell t3 = totRow.createCell(3); t3.setCellValue(sumTotal); t3.setCellStyle(totalMoneyStyle);
            Cell t4 = totRow.createCell(4); t4.setCellValue(sumPaidCnt); t4.setCellStyle(totalCenterStyle);
            Cell t5 = totRow.createCell(5); t5.setCellValue(sumTotalCnt); t5.setCellStyle(totalCenterStyle);

            double totRate = sumTotal > 0 ? (sumRev * 100.0 / sumTotal) : 0.0;
            Cell t6 = totRow.createCell(6); t6.setCellValue(String.format("%.1f%%", totRate)); t6.setCellStyle(totalCenterStyle);

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i) + 1200, 3600));
            }

            try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                wb.write(fos);
            }
            LOGGER.info("Xuất Excel thành công: " + outputFile.getAbsolutePath());
        }
    }
}
