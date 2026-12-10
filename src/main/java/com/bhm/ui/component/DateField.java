package com.bhm.ui.component;

import com.bhm.util.AppFormat;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDate;

/**
 * Ô nhập liệu ngày tháng chuẩn dùng chung:
 * - Định dạng chuẩn người dùng: dd/MM/yyyy (ví dụ: 21/11/2026)
 * - Tự động chuẩn hóa khi rời khỏi ô (focusLost)
 * - Cung cấp getIsoDate() để lưu SQLite (yyyy-MM-dd) và setIsoDate(String)
 * - Cung cấp getDate() / setDate(LocalDate)
 * - Đổi màu chữ cảnh báo nếu ngày nhập không hợp lệ
 */
public class DateField extends JTextField {
    public DateField() {
        this(12);
    }

    public DateField(int columns) {
        super(columns);
        setToolTipText("Định dạng: ngày/tháng/năm (Ví dụ: " + AppFormat.todayDisplay() + ")");
        setupFormatting();
    }

    private void setupFormatting() {
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                normalizeDisplay();
            }
        });
    }

    /** Chuẩn hóa lại hiển thị khi rời chuột khỏi ô */
    public void normalizeDisplay() {
        String t = getText().trim();
        if (t.isEmpty()) {
            setForeground(UIManager.getColor("TextField.foreground"));
            return;
        }
        LocalDate d = AppFormat.parseDate(t);
        if (d != null) {
            setText(AppFormat.formatDate(d));
            setForeground(UIManager.getColor("TextField.foreground"));
        } else {
            setForeground(new Color(220, 38, 38));
        }
    }

    /** Lấy chuỗi ISO yyyy-MM-dd để lưu vào SQLite (null nếu không hợp lệ hoặc rỗng) */
    public String getIsoDate() {
        return AppFormat.toIsoDate(getText().trim());
    }

    /** Nhận chuỗi ISO yyyy-MM-dd từ CSDL và hiển thị dạng dd/MM/yyyy */
    public void setIsoDate(String isoDate) {
        setText(AppFormat.formatDate(isoDate));
        setForeground(UIManager.getColor("TextField.foreground"));
    }

    public LocalDate getDate() {
        return AppFormat.parseDate(getText().trim());
    }

    public void setDate(LocalDate date) {
        setText(AppFormat.formatDate(date));
        setForeground(UIManager.getColor("TextField.foreground"));
    }

    public boolean isValidDate() {
        return AppFormat.isValidDate(getText().trim());
    }

    public boolean isEmpty() {
        return getText().trim().isEmpty();
    }
}
