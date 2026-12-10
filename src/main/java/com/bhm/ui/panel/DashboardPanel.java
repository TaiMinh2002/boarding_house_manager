package com.bhm.ui.panel;

import com.bhm.config.ThemeManager;
import com.bhm.model.DashboardStats;
import com.bhm.model.InvoiceDetailDTO;
import com.bhm.service.DashboardService;
import com.bhm.ui.component.ResponsiveHeader;
import com.bhm.ui.component.StatCard;
import com.bhm.ui.component.StatusBadgeRenderer;
import com.bhm.ui.component.WrapPanel;
import com.bhm.ui.util.TableStyler;
import com.bhm.util.CurrencyUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class DashboardPanel extends JPanel implements ThemeManager.ThemeAware {
    private final DashboardService service = new DashboardService();
    private StatCard cardRooms, cardRevenue, cardDebt, cardExpiring;
    private JTable tblUnrecorded, tblDebt;
    private DefaultTableModel modelUnrecorded, modelDebt;

    private JPanel kpiPanel;
    private JPanel tablesPanel;
    private JPanel unrecordedCard;
    private JPanel debtCard;
    private int currentKpiCols = 4;
    private int currentTableCols = 2;

    public DashboardPanel() {
        setLayout(new BorderLayout(0, ThemeManager.scale(12)));
        ThemeManager.registerPadding(this, 16, 16, 16, 16);
        initUI();
        refresh();
    }

    private void initUI() {
        JLabel lblTitle = new JLabel("Tổng quan hệ thống");
        ThemeManager.registerFont(lblTitle, Font.BOLD, 20f);

        JButton btnRefresh = new JButton("🔄 Làm mới");
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> refresh());

        WrapPanel actions = new WrapPanel(FlowLayout.RIGHT, 8, 4);
        actions.add(btnRefresh);

        ResponsiveHeader header = new ResponsiveHeader(lblTitle, actions);

        // KPI Cards
        cardRooms = new StatCard("🏠 Căn hộ & Tỷ lệ lấp đầy", "-", "-", new Color(0, 123, 255));
        cardRevenue = new StatCard("💰 Doanh thu tháng này", "-", "Thực thu", new Color(40, 167, 69));
        cardDebt = new StatCard("⚠️ Tổng công nợ", "-", "Chưa thu", new Color(220, 53, 69));
        cardExpiring = new StatCard("📋 Hợp đồng sắp hết hạn", "-", "Trong 30 ngày", new Color(217, 155, 0));

        int gap = ThemeManager.scale(12);
        kpiPanel = new JPanel(new GridLayout(1, 4, gap, gap));
        kpiPanel.setOpaque(false);
        kpiPanel.add(cardRooms);
        kpiPanel.add(cardRevenue);
        kpiPanel.add(cardDebt);
        kpiPanel.add(cardExpiring);

        // Warning tables
        modelUnrecorded = new DefaultTableModel(new String[] { "Căn hộ", "Tầng", "Trạng thái" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblUnrecorded = new JTable(modelUnrecorded);
        TableStyler.styleTable(tblUnrecorded);
        TableStyler.configureColumns(tblUnrecorded, 32, 100,
                TableStyler.ColumnSpec.center(70, 95, 140),
                TableStyler.ColumnSpec.center(65, 85, 125),
                TableStyler.ColumnSpec.custom(95, 115, 150, new StatusBadgeRenderer()));
        unrecordedCard = createTableCard("⚡ Căn hộ đang thuê chưa chốt điện nước tháng này", tblUnrecorded);

        modelDebt = new DefaultTableModel(new String[] { "Căn hộ", "Cư dân đại diện", "Kỳ", "Còn nợ" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblDebt = new JTable(modelDebt);
        TableStyler.styleTable(tblDebt);
        TableStyler.configureColumns(tblDebt, 32, 110,
                TableStyler.ColumnSpec.center(65, 80, 115),
                TableStyler.ColumnSpec.wrap(130, 185),
                TableStyler.ColumnSpec.center(70, 85, 115),
                TableStyler.ColumnSpec.right(95, 115, 150));
        debtCard = createTableCard("💸 Danh sách hóa đơn còn nợ", tblDebt);

        tablesPanel = new JPanel(new GridLayout(1, 2, gap, gap));
        tablesPanel.setOpaque(false);
        tablesPanel.add(unrecordedCard);
        tablesPanel.add(debtCard);

        JPanel body = new ScrollableDashboardBody();
        body.setLayout(new BorderLayout(0, ThemeManager.scale(14)));
        body.setOpaque(false);
        body.add(kpiPanel, BorderLayout.NORTH);
        body.add(tablesPanel, BorderLayout.CENTER);

        JScrollPane bodyScroll = new JScrollPane(body);
        bodyScroll.setBorder(BorderFactory.createEmptyBorder());
        bodyScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        bodyScroll.getVerticalScrollBar().setUnitIncrement(16);
        bodyScroll.setOpaque(false);
        bodyScroll.getViewport().setOpaque(false);

        add(header, BorderLayout.NORTH);
        add(bodyScroll, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateResponsiveGrid();
            }
        });
    }

    private JPanel createTableCard(String title, JTable table) {
        JPanel card = new JPanel(new BorderLayout(0, ThemeManager.scale(6)));
        card.setBorder(BorderFactory.createLineBorder(ThemeManager.cardBorderColor(), 1, true));

        JLabel lbl = new JLabel(title);
        lbl.setToolTipText(title);
        ThemeManager.registerFont(lbl, Font.BOLD, 13f);
        lbl.setBorder(BorderFactory.createEmptyBorder(
                ThemeManager.scale(8), ThemeManager.scale(10),
                ThemeManager.scale(4), ThemeManager.scale(10)));
        card.add(lbl, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeManager.cardBorderColor()));
        sp.setMinimumSize(new Dimension(ThemeManager.scale(200), ThemeManager.scale(180)));
        card.add(sp, BorderLayout.CENTER);
        card.setMinimumSize(new Dimension(ThemeManager.scale(220), ThemeManager.scale(220)));
        return card;
    }

    private void updateResponsiveGrid() {
        Insets ins = getInsets();
        int availW = getWidth() - ins.left - ins.right;
        if (availW <= 0)
            return;

        int targetKpiCols;
        if (availW >= ThemeManager.scale(900)) {
            targetKpiCols = 4;
        } else if (availW >= ThemeManager.scale(460)) {
            targetKpiCols = 2;
        } else {
            targetKpiCols = 1;
        }

        int targetTableCols = (availW >= ThemeManager.scale(820)) ? 2 : 1;

        boolean changed = false;
        int gap = ThemeManager.scale(12);
        if (targetKpiCols != currentKpiCols) {
            currentKpiCols = targetKpiCols;
            int rows = (int) Math.ceil(4.0 / currentKpiCols);
            kpiPanel.setLayout(new GridLayout(rows, currentKpiCols, gap, gap));
            changed = true;
        }
        if (targetTableCols != currentTableCols) {
            currentTableCols = targetTableCols;
            int rows = (currentTableCols == 1) ? 2 : 1;
            tablesPanel.setLayout(new GridLayout(rows, currentTableCols, gap, gap));
            changed = true;
        }
        if (changed) {
            kpiPanel.revalidate();
            tablesPanel.revalidate();
            revalidate();
        }
    }

    public void refresh() {
        SwingUtilities.invokeLater(() -> {
            try {
                DashboardStats stats = service.getStats();
                cardRooms.updateValue(stats.getOccupiedRooms() + " / " + stats.getTotalRooms() + " căn");
                cardRooms.updateSubtitle(String.format("Lấp đầy: %.1f%%", stats.getOccupancyRate()));
                cardRevenue.updateValue(CurrencyUtils.format(stats.getMonthlyRevenue()));
                cardDebt.updateValue(CurrencyUtils.format(stats.getTotalDebt()));
                cardExpiring.updateValue(stats.getExpiringCount() + " hợp đồng");

                modelUnrecorded.setRowCount(0);
                for (com.bhm.model.Room r : service.getUnrecordedRoomsCurrentMonth()) {
                    modelUnrecorded
                            .addRow(new Object[] { r.getRoomNumber(), "Tầng " + r.getFloor(), r.getStatusLabel() });
                }

                modelDebt.setRowCount(0);
                for (InvoiceDetailDTO inv : service.getUnpaidInvoices()) {
                    modelDebt.addRow(new Object[] { inv.getRoomNumber(), inv.getTenantName(),
                            inv.getBillingMonth(), CurrencyUtils.format(inv.getRemaining()) });
                }
                TableStyler.adjustRowHeights(tblUnrecorded, 32, 100);
                TableStyler.adjustRowHeights(tblDebt, 32, 110);
                updateResponsiveGrid();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    @Override
    public void onThemeOrScaleChanged() {
        Color border = ThemeManager.cardBorderColor();
        unrecordedCard.setBorder(BorderFactory.createLineBorder(border, 1, true));
        debtCard.setBorder(BorderFactory.createLineBorder(border, 1, true));
        updateResponsiveGrid();
    }

    private class ScrollableDashboardBody extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 72;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            if (getParent() instanceof JViewport vp) {
                int minTableArea = currentTableCols == 1 ? ThemeManager.scale(420) : ThemeManager.scale(220);
                int kpiH = kpiPanel.getPreferredSize().height;
                return vp.getHeight() >= kpiH + minTableArea + ThemeManager.scale(24);
            }
            return true;
        }
    }
}
