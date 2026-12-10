package com.bhm.ui.util;

import com.bhm.config.ThemeManager;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.TableColumnModelEvent;
import javax.swing.event.TableColumnModelListener;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * Tiện ích chuẩn hóa giao diện bảng danh sách (JTable) trên toàn ứng dụng:
 * - Đường kẻ dọc/ngang thích ứng Sáng / Tối
 * - Tự động xuống dòng (Word Wrap) cho cột văn bản dài và tự động tính chiều
 * cao hàng khi resize
 * - Tự động giữ chiều rộng tối thiểu theo tiêu đề + nội dung:
 * + Khi màn hình rộng: tự giãn đầy viewport
 * + Khi màn hình thu nhỏ: bật thanh cuộn ngang mượt mà thay vì ép bẹp / mất chữ
 */
public final class TableStyler {

    private static final String KEY_STATE = "bhm.responsiveTableState";
    private static final String KEY_HOOKED = "bhm.responsiveTableHooked";
    private static final String KEY_ROW_HEIGHT_PENDING = "bhm.rowHeightPending";

    private TableStyler() {
    }

    public static Color getGridColor() {
        return ThemeManager.isDark()
                ? new Color(68, 78, 94)
                : new Color(195, 206, 218);
    }

    public static class ColumnSpec {
        public final int minWidth;
        public final int prefWidth;
        public final int maxWidth; // <= 0 nghĩa là không giới hạn (co giãn tự do)
        public final TableCellRenderer renderer;

        public ColumnSpec(int minWidth, int prefWidth, int maxWidth, TableCellRenderer renderer) {
            this.minWidth = minWidth;
            this.prefWidth = prefWidth;
            this.maxWidth = maxWidth;
            this.renderer = renderer;
        }

        public static ColumnSpec center(int minWidth, int prefWidth, int maxWidth) {
            return new ColumnSpec(minWidth, prefWidth, maxWidth, new CenterCellRenderer());
        }

        public static ColumnSpec right(int minWidth, int prefWidth, int maxWidth) {
            return new ColumnSpec(minWidth, prefWidth, maxWidth, new RightCellRenderer());
        }

        public static ColumnSpec wrap(int minWidth, int prefWidth) {
            return new ColumnSpec(minWidth, prefWidth, 0, new WordWrapCellRenderer());
        }

        public static ColumnSpec custom(int minWidth, int prefWidth, int maxWidth, TableCellRenderer renderer) {
            return new ColumnSpec(minWidth, prefWidth, maxWidth, renderer);
        }
    }

    private static class ResponsiveState {
        ColumnSpec[] specs;
        int baseRowHeight;
        int maxRowHeight;
        boolean autoMode;
        JViewport hookedViewport;
        ComponentAdapter viewportListener;
        boolean updatingColumns;
    }

    /**
     * Renderer ô tự động xuống dòng (Word-Wrap) dùng cho các cột văn bản dài.
     */
    public static class WordWrapCellRenderer extends JTextArea implements TableCellRenderer {
        public WordWrapCellRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setEditable(false);
            setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            String text = (value != null) ? value.toString() : "";
            setText(text);
            setToolTipText(text.isEmpty() ? null : text);
            setFont(table.getFont());
            int vPad = ThemeManager.scale(5);
            int hPad = ThemeManager.scale(8);
            setBorder(BorderFactory.createEmptyBorder(vPad, hPad, vPad, hPad));

            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                setBackground(table.getBackground());
                setForeground(table.getForeground());
            }
            return this;
        }
    }

    /**
     * Renderer căn giữa (Center) dùng cho ID, Ngày tháng, Số tầng, Tầng, Số lượng,
     * Biển số xe.
     */
    public static class CenterCellRenderer extends DefaultTableCellRenderer {
        public CenterCellRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setVerticalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            int vPad = ThemeManager.scale(2);
            int hPad = ThemeManager.scale(6);
            setBorder(BorderFactory.createEmptyBorder(vPad, hPad, vPad, hPad));
            String s = (value != null) ? value.toString() : "";
            setToolTipText(s.isEmpty() ? null : s);
            return c;
        }
    }

    /**
     * Renderer căn phải (Right) dùng cho Giá tiền, Số tiền, Diện tích.
     */
    public static class RightCellRenderer extends DefaultTableCellRenderer {
        public RightCellRenderer() {
            setHorizontalAlignment(SwingConstants.RIGHT);
            setVerticalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            int vPad = ThemeManager.scale(2);
            int hPad = ThemeManager.scale(8);
            setBorder(BorderFactory.createEmptyBorder(vPad, hPad, vPad, hPad));
            String s = (value != null) ? value.toString() : "";
            setToolTipText(s.isEmpty() ? null : s);
            return c;
        }
    }

    /**
     * Áp dụng quy chuẩn đường kẻ cột, font và padding cơ bản cho JTable.
     */
    public static void styleTable(JTable table) {
        table.setShowGrid(true);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setGridColor(getGridColor());
        table.setFont(ThemeManager.font(Font.PLAIN, 13f));
        table.setFillsViewportHeight(true);

        int minLineHeight = table.getFontMetrics(table.getFont()).getHeight() + ThemeManager.scale(10);
        if (table.getRowHeight() < minLineHeight) {
            table.setRowHeight(minLineHeight);
        }

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setReorderingAllowed(false);
            header.setFont(ThemeManager.font(Font.BOLD, 13f));
            header.putClientProperty("FlatLaf.style", "showTrailingVerticalLine: true;");
        }

        // Default cell padding & tooltip
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (c instanceof JComponent jc) {
                    jc.setBorder(BorderFactory.createEmptyBorder(
                            ThemeManager.scale(2), ThemeManager.scale(8),
                            ThemeManager.scale(2), ThemeManager.scale(8)));
                    String s = (value != null) ? value.toString() : "";
                    jc.setToolTipText(s.isEmpty() ? null : s);
                }
                return c;
            }
        });
    }

    /**
     * Cấu hình độ rộng cột thích ứng & tự động tính lại chiều cao hàng khi dữ liệu
     * hoặc kích thước thay đổi.
     */
    public static void configureColumns(JTable table, int baseRowHeight, int maxRowHeight, ColumnSpec... specs) {
        ResponsiveState state = getOrCreateState(table);
        state.specs = specs;
        state.baseRowHeight = baseRowHeight;
        state.maxRowHeight = maxRowHeight;
        state.autoMode = false;

        applyColumnRenderers(table, specs);
        ensureResponsiveHooks(table, state);
        updateResponsiveColumnLayout(table);
        scheduleRowHeightAdjust(table);
    }

    /**
     * Cấu hình cột tự động cho các bảng động (ví dụ bảng xem trước Excel có số cột
     * thay đổi).
     */
    public static void configureDynamicColumns(JTable table, int baseRowHeight, int maxRowHeight) {
        ResponsiveState state = getOrCreateState(table);
        state.specs = null;
        state.baseRowHeight = baseRowHeight;
        state.maxRowHeight = maxRowHeight;
        state.autoMode = true;

        ensureResponsiveHooks(table, state);
        updateResponsiveColumnLayout(table);
        scheduleRowHeightAdjust(table);
    }

    /**
     * Được ThemeManager gọi khi đổi Light/Dark hoặc Zoom giao diện.
     */
    public static void refreshTableThemeAndScale(JTable table) {
        table.setGridColor(getGridColor());
        table.setFont(ThemeManager.font(Font.PLAIN, 13f));
        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setFont(ThemeManager.font(Font.BOLD, 13f));
        }

        Object obj = table.getClientProperty(KEY_STATE);
        if (obj instanceof @SuppressWarnings("unused") ResponsiveState state) {
            updateResponsiveColumnLayout(table);
            scheduleRowHeightAdjust(table);
        } else {
            int h = Math.max(ThemeManager.scale(30),
                    table.getFontMetrics(table.getFont()).getHeight() + ThemeManager.scale(10));
            table.setRowHeight(h);
        }
    }

    private static ResponsiveState getOrCreateState(JTable table) {
        Object obj = table.getClientProperty(KEY_STATE);
        if (obj instanceof ResponsiveState s) {
            return s;
        }
        ResponsiveState s = new ResponsiveState();
        table.putClientProperty(KEY_STATE, s);
        return s;
    }

    private static void applyColumnRenderers(JTable table, ColumnSpec[] specs) {
        if (specs == null)
            return;
        TableColumnModel cm = table.getColumnModel();
        int count = Math.min(cm.getColumnCount(), specs.length);
        for (int i = 0; i < count; i++) {
            if (specs[i] != null && specs[i].renderer != null) {
                cm.getColumn(i).setCellRenderer(specs[i].renderer);
            }
        }
    }

    private static void ensureResponsiveHooks(JTable table, ResponsiveState state) {
        if (Boolean.TRUE.equals(table.getClientProperty(KEY_HOOKED))) {
            attachViewportIfReady(table, state);
            return;
        }
        table.putClientProperty(KEY_HOOKED, Boolean.TRUE);

        table.addPropertyChangeListener("ancestor", e -> attachViewportIfReady(table, state));
        table.addPropertyChangeListener("model", e -> {
            if (table.getModel() != null) {
                attachModelListener(table);
            }
            if (state.specs != null) {
                applyColumnRenderers(table, state.specs);
            }
            updateResponsiveColumnLayout(table);
            scheduleRowHeightAdjust(table);
        });

        attachModelListener(table);

        table.getColumnModel().addColumnModelListener(new TableColumnModelListener() {
            @Override
            public void columnAdded(TableColumnModelEvent e) {
            }

            @Override
            public void columnRemoved(TableColumnModelEvent e) {
            }

            @Override
            public void columnMoved(TableColumnModelEvent e) {
            }

            @Override
            public void columnMarginChanged(ChangeEvent e) {
                if (!state.updatingColumns) {
                    scheduleRowHeightAdjust(table);
                }
            }

            @Override
            public void columnSelectionChanged(ListSelectionEvent e) {
            }
        });

        attachViewportIfReady(table, state);
    }

    private static void attachModelListener(JTable table) {
        TableModelListener listener = e -> {
            ResponsiveState st = (ResponsiveState) table.getClientProperty(KEY_STATE);
            if (st != null && st.autoMode && e.getFirstRow() == javax.swing.event.TableModelEvent.HEADER_ROW) {
                updateResponsiveColumnLayout(table);
            }
            scheduleRowHeightAdjust(table);
        };
        table.getModel().addTableModelListener(listener);
    }

    private static void attachViewportIfReady(JTable table, ResponsiveState state) {
        Container parent = table.getParent();
        if (parent instanceof JViewport vp && vp != state.hookedViewport) {
            if (state.hookedViewport != null && state.viewportListener != null) {
                state.hookedViewport.removeComponentListener(state.viewportListener);
            }
            state.hookedViewport = vp;
            state.viewportListener = new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    updateResponsiveColumnLayout(table);
                    scheduleRowHeightAdjust(table);
                }
            };
            vp.addComponentListener(state.viewportListener);
            updateResponsiveColumnLayout(table);
        }
    }

    public static void updateResponsiveColumnLayout(JTable table) {
        Object obj = table.getClientProperty(KEY_STATE);
        if (!(obj instanceof ResponsiveState state))
            return;

        TableColumnModel cm = table.getColumnModel();
        int colCount = cm.getColumnCount();
        if (colCount == 0)
            return;

        JTableHeader header = table.getTableHeader();
        Font headerFont = (header != null && header.getFont() != null)
                ? header.getFont()
                : ThemeManager.font(Font.BOLD, 13f);
        FontMetrics headerFm = table.getFontMetrics(headerFont);
        int sortGap = (table.getRowSorter() != null) ? ThemeManager.scale(18) : 0;

        int[] effMin = new int[colCount];
        int[] effPref = new int[colCount];
        int[] effMax = new int[colCount];

        int totalMin = 0;
        int totalPref = 0;

        for (int i = 0; i < colCount; i++) {
            String title = table.getColumnName(i);
            int headerMin = headerFm.stringWidth(title != null ? title : "") + ThemeManager.scale(22) + sortGap;

            int sMin, sPref, sMax;
            if (!state.autoMode && state.specs != null && i < state.specs.length && state.specs[i] != null) {
                ColumnSpec spec = state.specs[i];
                sMin = ThemeManager.scale(spec.minWidth);
                sPref = ThemeManager.scale(spec.prefWidth);
                sMax = spec.maxWidth > 0 ? ThemeManager.scale(spec.maxWidth) : Integer.MAX_VALUE;
            } else {
                sMin = (i == 0) ? ThemeManager.scale(52) : ThemeManager.scale(110);
                sPref = (i == 0) ? ThemeManager.scale(60) : ThemeManager.scale(150);
                sMax = (i == 0) ? ThemeManager.scale(90) : Integer.MAX_VALUE;
            }

            effMin[i] = Math.max(headerMin, sMin);
            effPref[i] = Math.max(effMin[i], sPref);
            effMax[i] = (sMax == Integer.MAX_VALUE) ? Integer.MAX_VALUE : Math.max(effPref[i], sMax);

            totalMin += effMin[i];
            totalPref += effPref[i];
        }

        int viewportWidth = (table.getParent() instanceof JViewport vp) ? vp.getWidth() : 0;

        state.updatingColumns = true;
        try {
            for (int i = 0; i < colCount; i++) {
                TableColumn col = cm.getColumn(i);
                col.setMinWidth(effMin[i]);
                col.setMaxWidth(effMax[i]);
            }

            if (viewportWidth > 0 && viewportWidth < totalMin) {
                // Viewport hẹp hơn tổng độ rộng tối thiểu: bật cuộn ngang để không mất chữ / đè
                // cột
                table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
                for (int i = 0; i < colCount; i++) {
                    TableColumn col = cm.getColumn(i);
                    col.setPreferredWidth(effPref[i]);
                    col.setWidth(effPref[i]);
                }
            } else {
                // Viewport đủ rộng: tự lấp đầy 100% chiều rộng bảng theo tỷ lệ hợp lý
                table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
                int targetWidth = viewportWidth > 0 ? viewportWidth : totalPref;
                int[] assigned = distributeWidths(targetWidth, effMin, effPref, effMax);
                for (int i = 0; i < colCount; i++) {
                    TableColumn col = cm.getColumn(i);
                    col.setPreferredWidth(assigned[i]);
                    if (viewportWidth > 0) {
                        col.setWidth(assigned[i]);
                    }
                }
            }
        } finally {
            state.updatingColumns = false;
        }
    }

    private static int[] distributeWidths(int targetWidth, int[] mins, int[] prefs, int[] maxs) {
        int n = mins.length;
        int[] widths = new int[n];
        int sumPref = 0;
        for (int i = 0; i < n; i++) {
            widths[i] = Math.max(mins[i], Math.min(maxs[i], prefs[i]));
            sumPref += widths[i];
        }

        int delta = targetWidth - sumPref;
        if (delta == 0)
            return widths;

        // Phân bổ phần dư (hoặc co bớt) vào các cột có thể co giãn
        for (int pass = 0; pass < 4 && delta != 0; pass++) {
            int flexibleWeight = 0;
            for (int i = 0; i < n; i++) {
                if (delta > 0 && widths[i] < maxs[i]) {
                    flexibleWeight += (maxs[i] == Integer.MAX_VALUE ? prefs[i] * 2 : prefs[i]);
                } else if (delta < 0 && widths[i] > mins[i]) {
                    flexibleWeight += widths[i] - mins[i];
                }
            }
            if (flexibleWeight <= 0)
                break;

            int remaining = delta;
            for (int i = 0; i < n; i++) {
                if (delta > 0 && widths[i] < maxs[i]) {
                    int w = (maxs[i] == Integer.MAX_VALUE ? prefs[i] * 2 : prefs[i]);
                    int add = (int) Math.round(delta * (w / (double) flexibleWeight));
                    int room = (maxs[i] == Integer.MAX_VALUE) ? Integer.MAX_VALUE : (maxs[i] - widths[i]);
                    int applied = Math.min(room, Math.min(remaining, Math.max(0, add)));
                    widths[i] += applied;
                    remaining -= applied;
                } else if (delta < 0 && widths[i] > mins[i]) {
                    int slack = widths[i] - mins[i];
                    int sub = (int) Math.round((-delta) * (slack / (double) flexibleWeight));
                    int applied = Math.min(slack, Math.min(-remaining, Math.max(0, sub)));
                    widths[i] -= applied;
                    remaining += applied;
                }
            }
            if (remaining == delta)
                break;
            delta = remaining;
        }
        return widths;
    }

    private static void scheduleRowHeightAdjust(JTable table) {
        if (Boolean.TRUE.equals(table.getClientProperty(KEY_ROW_HEIGHT_PENDING))) {
            return;
        }
        table.putClientProperty(KEY_ROW_HEIGHT_PENDING, Boolean.TRUE);
        SwingUtilities.invokeLater(() -> {
            table.putClientProperty(KEY_ROW_HEIGHT_PENDING, Boolean.FALSE);
            Object obj = table.getClientProperty(KEY_STATE);
            if (obj instanceof ResponsiveState state) {
                adjustRowHeights(table, state.baseRowHeight, state.maxRowHeight);
            } else {
                adjustRowHeights(table, 34, 180);
            }
        });
    }

    /**
     * Tự động tính toán lại chiều cao từng hàng để hiển thị đầy đủ văn bản nhiều
     * dòng
     * và không bị cắt chữ theo tỷ lệ zoom font hiện tại.
     */
    public static void adjustRowHeights(JTable table, int minHeight, int maxHeight) {
        int rowCount = table.getRowCount();
        int colCount = table.getColumnCount();
        int fontLineH = table.getFontMetrics(table.getFont()).getHeight() + ThemeManager.scale(10);
        int effectiveMin = Math.max(ThemeManager.scale(minHeight), fontLineH);
        int effectiveMax = maxHeight > 0 ? ThemeManager.scale(maxHeight) : 0;

        if (rowCount == 0 || colCount == 0) {
            if (table.getRowHeight() != effectiveMin) {
                table.setRowHeight(effectiveMin);
            }
            return;
        }

        for (int row = 0; row < rowCount; row++) {
            int targetH = effectiveMin;
            for (int col = 0; col < colCount; col++) {
                int colWidth = table.getColumnModel().getColumn(col).getWidth();
                TableCellRenderer renderer = table.getCellRenderer(row, col);
                Component comp = table.prepareRenderer(renderer, row, col);
                if (comp instanceof JTextArea ta) {
                    ta.setFont(table.getFont());
                    ta.setSize(colWidth > 0 ? colWidth : 150, Short.MAX_VALUE);
                    int prefH = ta.getPreferredSize().height + ThemeManager.scale(4);
                    if (prefH > targetH)
                        targetH = prefH;
                } else {
                    int prefH = comp.getPreferredSize().height + ThemeManager.scale(4);
                    if (prefH > targetH)
                        targetH = prefH;
                }
            }
            if (effectiveMax > 0 && targetH > effectiveMax)
                targetH = effectiveMax;
            if (table.getRowHeight(row) != targetH) {
                table.setRowHeight(row, targetH);
            }
        }
    }
}
