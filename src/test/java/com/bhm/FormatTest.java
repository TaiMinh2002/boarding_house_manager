package com.bhm;

import com.bhm.ui.component.CurrencyField;
import com.bhm.ui.component.DateField;
import com.bhm.util.AppFormat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Kiểm thử Chuẩn định dạng dùng chung (AppFormat & UI Components)")
public class FormatTest {

    @Test
    @DisplayName("Format và Parse Tiền tệ VNĐ")
    void testCurrencyFormatting() {
        // Format hiển thị
        assertEquals("3.500.000 đ", AppFormat.formatCurrency(3500000L));
        assertEquals("0 đ", AppFormat.formatCurrency(0L));
        assertEquals("-200.000 đ", AppFormat.formatCurrency(-200000L));

        // Format không kèm đơn vị
        assertEquals("3.500.000", AppFormat.formatCurrencyPlain(3500000L));
        assertEquals("0", AppFormat.formatCurrencyPlain(0L));
        assertEquals("-200.000", AppFormat.formatCurrencyPlain(-200000L));

        // Parse từ nhiều nguồn chuỗi
        assertEquals(3500000L, AppFormat.parseCurrency("3.500.000 đ"));
        assertEquals(3500000L, AppFormat.parseCurrency("3.500.000"));
        assertEquals(3500000L, AppFormat.parseCurrency("3500000"));
        assertEquals(3500000L, AppFormat.parseCurrency("3,500,000"));
        assertEquals(-200000L, AppFormat.parseCurrency("-200.000"));
        assertEquals(-200000L, AppFormat.parseCurrency("-200.000 đ"));
        assertEquals(0L, AppFormat.parseCurrency(""));
        assertEquals(0L, AppFormat.parseCurrency(null));
    }

    @Test
    @DisplayName("Format và Parse Ngày tháng (Date)")
    void testDateFormatting() {
        // CSDL -> Hiển thị
        assertEquals("21/11/2026", AppFormat.formatDate("2026-11-21"));
        assertEquals("05/01/2026", AppFormat.formatDate("2026-01-05"));
        assertEquals("", AppFormat.formatDate((String) null));
        assertEquals("", AppFormat.formatDate(""));

        // LocalDate -> Hiển thị
        assertEquals("21/11/2026", AppFormat.formatDate(LocalDate.of(2026, 11, 21)));

        // Người dùng nhập -> CSDL ISO (yyyy-MM-dd)
        assertEquals("2026-11-21", AppFormat.toIsoDate("21/11/2026"));
        assertEquals("2026-11-21", AppFormat.toIsoDate("2026-11-21"));
        assertEquals("2026-05-01", AppFormat.toIsoDate("1/5/2026"));
        assertEquals("2026-11-21", AppFormat.toIsoDate("21-11-2026"));
        assertNull(AppFormat.toIsoDate("ngày không hợp lệ"));

        // Kiểm tra hợp lệ
        assertTrue(AppFormat.isValidDate("21/11/2026"));
        assertTrue(AppFormat.isValidDate("2026-11-21"));
        assertFalse(AppFormat.isValidDate("32/01/2026"));
        assertFalse(AppFormat.isValidDate("abc"));
    }

    @Test
    @DisplayName("Format và Parse Ngày giờ (DateTime)")
    void testDateTimeFormatting() {
        LocalDateTime dt = LocalDateTime.of(2026, 11, 21, 20, 30, 45);
        assertEquals("21/11/2026 20:30:45", AppFormat.formatDateTime(dt));

        assertEquals("21/11/2026 20:30:45", AppFormat.formatDateTime("2026-11-21 20:30:45"));
        assertEquals("21/11/2026 20:30:45", AppFormat.formatDateTime("2026-11-21T20:30:45"));

        // Fallback khi chỉ truyền chuỗi ngày
        assertEquals("21/11/2026", AppFormat.formatDateTime("2026-11-21"));

        assertEquals("2026-11-21 20:30:45", AppFormat.toIsoDateTime("21/11/2026 20:30:45"));
    }

    @Test
    @DisplayName("Format Kỳ thanh toán (Month)")
    void testMonthFormatting() {
        assertEquals("11/2026", AppFormat.formatMonth("2026-11"));
        assertEquals("01/2027", AppFormat.formatMonth("2027-01"));
        assertEquals("", AppFormat.formatMonth(""));
    }

    @Test
    @DisplayName("CurrencyField Component")
    void testCurrencyField() {
        CurrencyField field = new CurrencyField(12, true);
        field.setValue(4500000L);
        assertEquals("4.500.000", field.getText());
        assertEquals(4500000L, field.getValue());

        field.setValue(-150000L);
        assertEquals("-150.000", field.getText());
        assertEquals(-150000L, field.getValue());

        field.setText("12.000.000");
        assertEquals(12000000L, field.getValue());
    }

    @Test
    @DisplayName("DateField Component")
    void testDateField() {
        DateField field = new DateField();
        field.setIsoDate("2026-11-21");
        assertEquals("21/11/2026", field.getText());
        assertEquals("2026-11-21", field.getIsoDate());
        assertTrue(field.isValidDate());

        field.setText("01/05/2027");
        assertEquals("2027-05-01", field.getIsoDate());
        assertTrue(field.isValidDate());

        field.setText("sai định dạng");
        assertNull(field.getIsoDate());
        assertFalse(field.isValidDate());
    }

    @Test
    @DisplayName("TableStyler - Đường kẻ cột và bảng danh sách")
    void testTableStyler() {
        javax.swing.JTable table = new javax.swing.JTable(3, 4);
        com.bhm.ui.util.TableStyler.styleTable(table);

        assertTrue(table.getShowVerticalLines(), "Table must show vertical lines separating columns");
        assertTrue(table.getShowHorizontalLines(), "Table must show horizontal lines");
        assertEquals(1, table.getIntercellSpacing().width, "Intercell spacing width must be at least 1");
        assertEquals(1, table.getIntercellSpacing().height, "Intercell spacing height must be at least 1");
        assertNotNull(table.getGridColor(), "Grid color must not be null");
        assertNotNull(table.getTableHeader(), "Table header must not be null");

        // Test renderers
        com.bhm.ui.util.TableStyler.WordWrapCellRenderer wrapRenderer = new com.bhm.ui.util.TableStyler.WordWrapCellRenderer();
        assertTrue(wrapRenderer.getLineWrap());
        assertTrue(wrapRenderer.getWrapStyleWord());

        com.bhm.ui.util.TableStyler.CenterCellRenderer centerRenderer = new com.bhm.ui.util.TableStyler.CenterCellRenderer();
        assertEquals(javax.swing.SwingConstants.CENTER, centerRenderer.getHorizontalAlignment());

        com.bhm.ui.util.TableStyler.RightCellRenderer rightRenderer = new com.bhm.ui.util.TableStyler.RightCellRenderer();
        assertEquals(javax.swing.SwingConstants.RIGHT, rightRenderer.getHorizontalAlignment());

        // Test adjustRowHeights
        table.setValueAt("Dòng 1 văn bản dài cần xuống dòng trên ô bảng\nThêm dòng thứ 2\nThêm dòng thứ 3", 0, 0);
        table.getColumnModel().getColumn(0).setCellRenderer(wrapRenderer);
        table.getColumnModel().getColumn(0).setWidth(150);
        com.bhm.ui.util.TableStyler.adjustRowHeights(table, 40, 120);
        assertTrue(table.getRowHeight(0) >= 40, "Row height should be at least 40");
    }
}
