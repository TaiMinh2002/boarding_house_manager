package com.bhm.ui.component;

import com.bhm.config.ThemeManager;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class StatusBadgeRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setHorizontalAlignment(CENTER);
        setVerticalAlignment(CENTER);
        setOpaque(true);
        setFont(table.getFont().deriveFont(Font.BOLD));

        String val = value == null ? "" : value.toString();
        setToolTipText(val.isEmpty() ? null : val);

        if (!isSelected) {
            switch (val) {
                case "Trống", "AVAILABLE"           -> { setBackground(new Color(40, 167, 69));  setForeground(Color.WHITE); }
                case "Đang thuê", "OCCUPIED"        -> { setBackground(new Color(0, 123, 255));  setForeground(Color.WHITE); }
                case "Bảo trì", "MAINTENANCE"       -> { setBackground(new Color(108, 117, 125)); setForeground(Color.WHITE); }
                case "Đang hiệu lực", "ACTIVE"      -> { setBackground(new Color(40, 167, 69));  setForeground(Color.WHITE); }
                case "Hết hạn", "EXPIRED"           -> { setBackground(new Color(255, 193, 7));  setForeground(Color.BLACK); }
                case "Đã thanh lý", "TERMINATED"    -> { setBackground(new Color(220, 53, 69));  setForeground(Color.WHITE); }
                case "Đã thanh toán", "PAID"        -> { setBackground(new Color(40, 167, 69));  setForeground(Color.WHITE); }
                case "Thanh toán một phần","PARTIAL"-> { setBackground(new Color(255, 193, 7));  setForeground(Color.BLACK); }
                case "Chưa thanh toán","UNPAID"     -> { setBackground(new Color(220, 53, 69));  setForeground(Color.WHITE); }
                case "Đã chốt"                      -> { setBackground(new Color(40, 167, 69));  setForeground(Color.WHITE); }
                case "Chưa chốt"                    -> { setBackground(new Color(220, 53, 69));  setForeground(Color.WHITE); }
                default -> { setBackground(table.getBackground()); setForeground(table.getForeground()); }
            }
        }
        int vPad = ThemeManager.scale(2);
        int hPad = ThemeManager.scale(8);
        setBorder(BorderFactory.createEmptyBorder(vPad, hPad, vPad, hPad));
        return this;
    }
}
