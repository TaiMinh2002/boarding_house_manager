package com.bhm.ui.panel;

import com.bhm.config.ThemeManager;
import com.bhm.dao.InvoiceDao;
import com.bhm.dao.SettingDao;
import com.bhm.service.BackupService;
import com.bhm.service.ExportService;
import com.bhm.ui.component.CurrencyField;
import com.bhm.ui.component.ResponsiveHeader;
import com.bhm.ui.component.WrapPanel;
import com.bhm.ui.util.TableStyler;
import com.bhm.util.CurrencyUtils;
import com.bhm.util.DialogUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.Year;
import java.util.List;
import java.util.Map;

public class SettingPanel extends JPanel implements ThemeManager.ThemeAware {
    private final SettingDao settingDao = new SettingDao();
    private final InvoiceDao invoiceDao = new InvoiceDao();
    private final ExportService exportService = new ExportService();
    private final BackupService backupService = new BackupService();

    // Section 1: Đơn giá
    private final CurrencyField txtElectricPrice = new CurrencyField(12);
    private final JComboBox<String> cmbWaterMode = new JComboBox<>(new String[]{
            "Theo đồng hồ đo nước (m³)", "Theo số lượng người ở"
    });
    private final CurrencyField txtWaterPrice = new CurrencyField(12);
    private final CurrencyField txtWifiFee = new CurrencyField(12);
    private final CurrencyField txtTrashFee = new CurrencyField(12);
    private final CurrencyField txtParkingFee = new CurrencyField(12);

    private JLabel lblHeaderPrices;
    private JLabel lblHeaderSystem;
    private JLabel lblZoomPercent;

    // Section 2: Doanh thu & Excel
    private JSpinner spnYear;
    private JTable tblYearStats;
    private DefaultTableModel modelYearStats;
    private JLabel lblSumYear;
    private JLabel lblSumRev;
    private JLabel lblSumDebt;
    private JLabel lblSumTotal;
    private JLabel lblSumRate;

    public SettingPanel() {
        setLayout(new BorderLayout());
        ThemeManager.registerPadding(this, 12, 12, 12, 12);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("⚙️ Đơn giá & Hệ thống", createGeneralTab());
        tabs.addTab("📊 Doanh thu năm & Báo cáo Excel", createReportTab());

        add(tabs, BorderLayout.CENTER);
        loadSettings();
        refreshReport();
    }

    // ==========================================
    // TAB 1: CÀI ĐẶT ĐƠN GIÁ & HỆ THỐNG
    // ==========================================
    private JComponent createGeneralTab() {
        JPanel panel = new JPanel(new MigLayout("insets 16, gap 12, fillx, wrap 2", "[right, pref!][grow, fill]", "[]"));

        lblHeaderPrices = new JLabel("CẤU HÌNH ĐƠN GIÁ DỊCH VỤ");
        ThemeManager.registerFont(lblHeaderPrices, Font.BOLD, 16f);
        lblHeaderPrices.setForeground(ThemeManager.accentBlue());
        panel.add(lblHeaderPrices, "span 2, alignx left");

        panel.add(new JLabel("Đơn giá điện (VNĐ/kWh): *"));
        panel.add(txtElectricPrice, "wmin 140, growx");

        panel.add(new JLabel("Cách tính tiền nước: *"));
        cmbWaterMode.setPrototypeDisplayValue("Theo đồng hồ đo nước (m³)");
        panel.add(cmbWaterMode, "wmin 140, growx");

        panel.add(new JLabel("Đơn giá nước (VNĐ/m³ hoặc người): *"));
        panel.add(txtWaterPrice, "wmin 140, growx");

        panel.add(new JLabel("Phí Wifi (VNĐ/phòng/tháng): *"));
        panel.add(txtWifiFee, "wmin 140, growx");

        panel.add(new JLabel("Phí vệ sinh, rác (VNĐ/người/tháng): *"));
        panel.add(txtTrashFee, "wmin 140, growx");

        panel.add(new JLabel("Phí gửi xe (VNĐ/người/tháng): *"));
        panel.add(txtParkingFee, "wmin 140, growx");

        JButton btnSavePrices = new JButton("💾 Lưu cài đặt đơn giá");
        btnSavePrices.setBackground(ThemeManager.primaryButtonBg());
        btnSavePrices.setForeground(Color.WHITE);
        ThemeManager.registerFont(btnSavePrices, Font.BOLD, 13f);
        btnSavePrices.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSavePrices.addActionListener(e -> savePrices());
        panel.add(btnSavePrices, "span 2, align right");

        panel.add(new JSeparator(), "span 2, growx, gapy 10 10");

        lblHeaderSystem = new JLabel("GIAO DIỆN, TỶ LỆ HIỂN THỊ & SAO LƯU");
        ThemeManager.registerFont(lblHeaderSystem, Font.BOLD, 16f);
        lblHeaderSystem.setForeground(ThemeManager.accentBlue());
        panel.add(lblHeaderSystem, "span 2, alignx left");

        panel.add(new JLabel("Giao diện ứng dụng:"));
        WrapPanel themeWrap = new WrapPanel(FlowLayout.LEFT, 6, 4);
        JButton btnToggleTheme = new JButton("🌓 Đổi giao diện Sáng / Tối ngay lập tức");
        btnToggleTheme.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnToggleTheme.addActionListener(e -> ThemeManager.toggle(getParentFrame()));
        themeWrap.add(btnToggleTheme);
        panel.add(themeWrap, "growx, wmin 0");

        panel.add(new JLabel("Thu phóng giao diện (Zoom):"));
        WrapPanel zoomWrap = new WrapPanel(FlowLayout.LEFT, 6, 4);
        JButton btnZoomOut = new JButton("− Thu nhỏ");
        lblZoomPercent = new JLabel(ThemeManager.getZoomPercent() + "%");
        ThemeManager.registerFont(lblZoomPercent, Font.BOLD, 13f);
        JButton btnZoomIn = new JButton("+ Phóng to");
        JButton btnZoomReset = new JButton("Mặc định (100%)");
        btnZoomOut.addActionListener(e -> ThemeManager.zoomOut(getParentFrame()));
        btnZoomIn.addActionListener(e -> ThemeManager.zoomIn(getParentFrame()));
        btnZoomReset.addActionListener(e -> ThemeManager.resetZoom(getParentFrame()));
        zoomWrap.add(btnZoomOut);
        zoomWrap.add(lblZoomPercent);
        zoomWrap.add(btnZoomIn);
        zoomWrap.add(btnZoomReset);
        panel.add(zoomWrap, "growx, wmin 0");

        panel.add(new JLabel("Sao lưu cơ sở dữ liệu:"));
        WrapPanel backupWrap = new WrapPanel(FlowLayout.LEFT, 6, 4);
        JButton btnBackup = new JButton("💾 Sao lưu CSDL ra file (.db)");
        btnBackup.setToolTipText("Xuất toàn bộ dữ liệu ra tệp sao lưu kèm ngày giờ");
        btnBackup.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBackup.addActionListener(e -> onBackup());
        backupWrap.add(btnBackup);
        panel.add(backupWrap, "growx, wmin 0");

        panel.add(new JLabel("Khôi phục cơ sở dữ liệu:"));
        WrapPanel restoreWrap = new WrapPanel(FlowLayout.LEFT, 6, 4);
        JButton btnRestore = new JButton("📥 Khôi phục CSDL từ file backup (.db)");
        btnRestore.setToolTipText("Chọn tệp sao lưu để khôi phục lại dữ liệu");
        btnRestore.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRestore.addActionListener(e -> onRestore());
        restoreWrap.add(btnRestore);
        panel.add(restoreWrap, "growx, wmin 0");

        return DialogUtils.wrapScrollable(panel);
    }

    private void loadSettings() {
        Map<String, String> s = settingDao.findAllAsMap();
        txtElectricPrice.setValue(Long.parseLong(s.getOrDefault("electric_unit_price", "3800")));
        String mode = s.getOrDefault("water_calc_mode", "BY_METER");
        cmbWaterMode.setSelectedIndex("BY_PERSON".equals(mode) ? 1 : 0);
        txtWaterPrice.setValue(Long.parseLong(s.getOrDefault("water_unit_price", "25000")));
        txtWifiFee.setValue(Long.parseLong(s.getOrDefault("wifi_fee", "100000")));
        txtTrashFee.setValue(Long.parseLong(s.getOrDefault("trash_fee", "30000")));
        txtParkingFee.setValue(Long.parseLong(s.getOrDefault("parking_fee", "100000")));
    }

    private void savePrices() {
        try {
            long elec = txtElectricPrice.getValue();
            long water = txtWaterPrice.getValue();
            long wifi = txtWifiFee.getValue();
            long trash = txtTrashFee.getValue();
            long park = txtParkingFee.getValue();

            if (elec <= 0 || water <= 0) {
                DialogUtils.showError(this, "Đơn giá điện và nước phải lớn hơn 0.");
                return;
            }

            String mode = cmbWaterMode.getSelectedIndex() == 1 ? "BY_PERSON" : "BY_METER";

            settingDao.upsert("electric_unit_price", String.valueOf(elec));
            settingDao.upsert("water_calc_mode", mode);
            settingDao.upsert("water_unit_price", String.valueOf(water));
            settingDao.upsert("wifi_fee", String.valueOf(wifi));
            settingDao.upsert("trash_fee", String.valueOf(trash));
            settingDao.upsert("parking_fee", String.valueOf(park));

            DialogUtils.showSuccess(this, "Đã lưu cài đặt đơn giá thành công!");
        } catch (Exception ex) {
            DialogUtils.showError(this, "Lỗi lưu cài đặt: " + ex.getMessage());
        }
    }

    private void onBackup() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Chọn thư mục lưu bản sao lưu");
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File saved = backupService.backup(fc.getSelectedFile());
                DialogUtils.showSuccess(this, "Sao lưu CSDL thành công!\nTệp đã tạo:\n" + saved.getAbsolutePath());
            } catch (Exception ex) {
                DialogUtils.showError(this, "Lỗi sao lưu: " + ex.getMessage());
            }
        }
    }

    private void onRestore() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Khôi phục cơ sở dữ liệu sẽ ghi đè toàn bộ dữ liệu hiện tại bằng tệp sao lưu.\nBạn có chắc chắn muốn tiếp tục?",
                "Cảnh báo khôi phục", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Chọn tệp sao lưu (.db) để khôi phục");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("SQLite Database (*.db)", "db"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                backupService.restore(fc.getSelectedFile());
                DialogUtils.showSuccess(this, "Khôi phục dữ liệu thành công!\nVui lòng nhấp lại các tab để cập nhật dữ liệu.");
                loadSettings();
                refreshReport();
            } catch (Exception ex) {
                DialogUtils.showError(this, "Lỗi khôi phục: " + ex.getMessage());
            }
        }
    }

    // ==========================================
    // TAB 2: DOANH THU & XUẤT BÁO CÁO EXCEL
    // ==========================================
    private JPanel createReportTab() {
        JPanel panel = new JPanel(new BorderLayout(0, ThemeManager.scale(10)));
        ThemeManager.registerPadding(panel, 12, 12, 12, 12);

        JLabel lblTitle = new JLabel("Doanh thu theo năm");
        ThemeManager.registerFont(lblTitle, Font.BOLD, 17f);

        WrapPanel controls = new WrapPanel(FlowLayout.RIGHT, 8, 6);
        controls.add(new JLabel("Năm:"));
        spnYear = new JSpinner(new SpinnerNumberModel(Year.now().getValue(), 2020, 2035, 1));
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spnYear, "#");
        spnYear.setEditor(editor);
        spnYear.addChangeListener(e -> refreshReport());
        controls.add(spnYear);

        JButton btnRefresh = new JButton("🔄 Xem");
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> refreshReport());
        controls.add(btnRefresh);

        JButton btnExportExcel = new JButton("📊 Xuất báo cáo Excel (.xlsx)");
        btnExportExcel.setBackground(new Color(22, 163, 74));
        btnExportExcel.setForeground(Color.WHITE);
        ThemeManager.registerFont(btnExportExcel, Font.BOLD, 13f);
        btnExportExcel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExportExcel.addActionListener(e -> onExportExcel());
        controls.add(btnExportExcel);

        ResponsiveHeader topHeader = new ResponsiveHeader(lblTitle, controls);
        panel.add(topHeader, BorderLayout.NORTH);

        // Table
        String[] cols = {
                "Tháng", "Doanh thu thực thu", "Công nợ chưa thu", "Tổng tiền hóa đơn",
                "Số HĐ đã thu", "Tổng số HĐ", "Tỷ lệ thu hồi"
        };
        modelYearStats = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblYearStats = new JTable(modelYearStats);
        TableStyler.styleTable(tblYearStats);
        TableStyler.configureColumns(tblYearStats, 32, 80,
                TableStyler.ColumnSpec.center(85, 100, 130),
                TableStyler.ColumnSpec.right(130, 155, 220),
                TableStyler.ColumnSpec.right(125, 150, 220),
                TableStyler.ColumnSpec.right(130, 155, 220),
                TableStyler.ColumnSpec.center(100, 115, 150),
                TableStyler.ColumnSpec.center(90, 105, 140),
                TableStyler.ColumnSpec.center(95, 110, 145)
        );

        panel.add(new JScrollPane(tblYearStats), BorderLayout.CENTER);

        // Bottom wrapping summary bar
        WrapPanel summaryBar = new WrapPanel(FlowLayout.LEFT, 14, 6);
        summaryBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeManager.cardBorderColor()));

        lblSumYear = new JLabel("Tổng cộng:");
        ThemeManager.registerFont(lblSumYear, Font.BOLD, 14f);

        lblSumRev = new JLabel("Thực thu: 0 đ");
        ThemeManager.registerFont(lblSumRev, Font.BOLD, 13.5f);
        lblSumRev.setForeground(ThemeManager.accentGreen());

        lblSumDebt = new JLabel("Còn nợ: 0 đ");
        ThemeManager.registerFont(lblSumDebt, Font.BOLD, 13.5f);
        lblSumDebt.setForeground(ThemeManager.accentRed());

        lblSumTotal = new JLabel("Tổng hóa đơn: 0 đ");
        ThemeManager.registerFont(lblSumTotal, Font.BOLD, 13.5f);

        lblSumRate = new JLabel("Tỷ lệ thu hồi: 0.0%");
        ThemeManager.registerFont(lblSumRate, Font.BOLD, 13.5f);

        summaryBar.add(lblSumYear);
        summaryBar.add(lblSumRev);
        summaryBar.add(lblSumDebt);
        summaryBar.add(lblSumTotal);
        summaryBar.add(lblSumRate);

        panel.add(summaryBar, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshReport() {
        int year = (int) spnYear.getValue();
        List<InvoiceDao.MonthlyStat> stats = invoiceDao.getMonthlyStatsForYear(year);

        modelYearStats.setRowCount(0);
        long sumRev = 0, sumDebt = 0, sumTotal = 0;

        for (InvoiceDao.MonthlyStat s : stats) {
            double rate = s.totalInvoiced > 0 ? (s.revenue * 100.0 / s.totalInvoiced) : 0.0;
            modelYearStats.addRow(new Object[]{
                    "Tháng " + s.month,
                    CurrencyUtils.format(s.revenue),
                    CurrencyUtils.format(s.debt),
                    CurrencyUtils.format(s.totalInvoiced),
                    s.paidCount,
                    s.totalCount,
                    String.format("%.1f%%", rate)
            });

            sumRev += s.revenue;
            sumDebt += s.debt;
            sumTotal += s.totalInvoiced;
        }

        double totalRate = sumTotal > 0 ? (sumRev * 100.0 / sumTotal) : 0.0;
        lblSumYear.setText("Tổng năm " + year + ":");
        lblSumRev.setText("Thực thu: " + CurrencyUtils.format(sumRev));
        lblSumDebt.setText("Còn nợ: " + CurrencyUtils.format(sumDebt));
        lblSumTotal.setText("Tổng hóa đơn: " + CurrencyUtils.format(sumTotal));
        lblSumRate.setText(String.format("Tỷ lệ thu hồi: %.1f%%", totalRate));
        SwingUtilities.invokeLater(() -> TableStyler.adjustRowHeights(tblYearStats, 32, 80));
    }

    private void onExportExcel() {
        int year = (int) spnYear.getValue();
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Lưu báo cáo doanh thu Excel");
        fc.setSelectedFile(new File("BaoCaoDoanhThu_Nam" + year + ".xlsx"));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel Workbook (*.xlsx)", "xlsx"));

        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".xlsx")) {
                file = new File(file.getParentFile(), file.getName() + ".xlsx");
            }
            try {
                exportService.exportMonthlyRevenueExcel(year, file);
                int open = JOptionPane.showConfirmDialog(this,
                        "Xuất báo cáo Excel thành công!\nĐường dẫn: " + file.getAbsolutePath() + "\n\nBạn có muốn mở tệp vừa xuất không?",
                        "Thành công", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
                if (open == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                }
            } catch (Exception ex) {
                DialogUtils.showError(this, "Lỗi xuất Excel: " + ex.getMessage());
            }
        }
    }

    public void refresh() {
        loadSettings();
        refreshReport();
    }

    private Frame getParentFrame() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }

    @Override
    public void onThemeOrScaleChanged() {
        if (lblHeaderPrices != null) lblHeaderPrices.setForeground(ThemeManager.accentBlue());
        if (lblHeaderSystem != null) lblHeaderSystem.setForeground(ThemeManager.accentBlue());
        if (lblZoomPercent != null) lblZoomPercent.setText(ThemeManager.getZoomPercent() + "%");
        if (lblSumRev != null) lblSumRev.setForeground(ThemeManager.accentGreen());
        if (lblSumDebt != null) lblSumDebt.setForeground(ThemeManager.accentRed());
    }
}
