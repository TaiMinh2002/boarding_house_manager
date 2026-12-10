package com.bhm.ui.panel;

import com.bhm.config.ThemeManager;
import com.bhm.model.InvoiceDetailDTO;
import com.bhm.model.UtilityReadingViewDTO;
import com.bhm.service.BillingService;
import com.bhm.service.ExportService;
import com.bhm.ui.component.ResponsiveHeader;
import com.bhm.ui.component.StatusBadgeRenderer;
import com.bhm.ui.component.WrapPanel;
import com.bhm.ui.dialog.ExcelImportDialog;
import com.bhm.ui.dialog.ExtraFeeDialog;
import com.bhm.ui.dialog.PaymentDialog;
import com.bhm.ui.dialog.UtilityReadingDialog;
import com.bhm.ui.util.TableStyler;
import com.bhm.util.CurrencyUtils;
import com.bhm.util.DateUtils;
import com.bhm.util.DialogUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class BillingPanel extends JPanel {
    private final BillingService billingService = new BillingService();
    private final ExportService exportService = new ExportService();

    private final JTabbedPane tabbedPane = new JTabbedPane();

    // Tab 1: Chốt chỉ số
    private JComboBox<String> cmbReadingMonth;
    private JTable tblReadings;
    private DefaultTableModel modelReadings;
    private List<UtilityReadingViewDTO> readingList;

    // Tab 2: Hóa đơn & Thanh toán
    private JComboBox<String> cmbInvoiceMonth;
    private JComboBox<String> cmbInvoiceStatus;
    private JTextField txtInvoiceSearch;
    private JTable tblInvoices;
    private DefaultTableModel modelInvoices;
    private List<InvoiceDetailDTO> invoiceList;

    public BillingPanel() {
        setLayout(new BorderLayout());
        initTab1();
        initTab2();

        add(tabbedPane, BorderLayout.CENTER);
        refresh();
    }

    private String[] generateRecentMonths() {
        List<String> months = new ArrayList<>();
        YearMonth ym = YearMonth.now().plusMonths(1);
        for (int i = 0; i < 12; i++) {
            months.add(ym.minusMonths(i).format(DateUtils.FMT_MONTH));
        }
        return months.toArray(new String[0]);
    }

    // ==========================================
    // TAB 1: CHỐT CHỈ SỐ ĐIỆN NƯỚC
    // ==========================================
    private void initTab1() {
        JPanel panel = new JPanel(new BorderLayout(0, ThemeManager.scale(8)));
        ThemeManager.registerPadding(panel, 12, 14, 12, 14);

        JLabel lblTitle = new JLabel("Chốt chỉ số điện nước");
        ThemeManager.registerFont(lblTitle, Font.BOLD, 18f);

        WrapPanel toolbar = new WrapPanel(FlowLayout.RIGHT, 8, 6);
        toolbar.add(new JLabel("Kỳ chốt:"));
        cmbReadingMonth = new JComboBox<>(generateRecentMonths());
        cmbReadingMonth.setSelectedItem(DateUtils.currentMonth());
        cmbReadingMonth.addActionListener(e -> refreshReadings());
        toolbar.add(cmbReadingMonth);

        JButton btnRecord = new JButton("✏️ Ghi chỉ số");
        btnRecord.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRecord.addActionListener(e -> onRecordSelected());
        toolbar.add(btnRecord);

        JButton btnDeleteReading = new JButton("✕ Xóa chỉ số");
        btnDeleteReading.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDeleteReading.addActionListener(e -> onDeleteReading());
        toolbar.add(btnDeleteReading);

        JButton btnImportReadings = new JButton("📥 Nhập Excel");
        btnImportReadings.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnImportReadings.addActionListener(e -> onImportExcelReadings());
        toolbar.add(btnImportReadings);

        JButton btnRefresh = new JButton("🔄 Làm mới");
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> refreshReadings());
        toolbar.add(btnRefresh);

        ResponsiveHeader header = new ResponsiveHeader(lblTitle, toolbar);
        panel.add(header, BorderLayout.NORTH);

        // Table
        String[] cols = {
                "Phòng", "Khách thuê", "Kỳ",
                "Điện cũ (kWh)", "Điện mới (kWh)", "Tiêu thụ điện",
                "Nước cũ (m³)", "Nước mới (m³)", "Tiêu thụ nước",
                "Ngày chốt", "Trạng thái"
        };
        modelReadings = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblReadings = new JTable(modelReadings);
        tblReadings.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableStyler.styleTable(tblReadings);

        TableStyler.configureColumns(tblReadings, 34, 100,
                TableStyler.ColumnSpec.center(65, 75, 100),
                TableStyler.ColumnSpec.wrap(135, 175),
                TableStyler.ColumnSpec.center(70, 80, 105),
                TableStyler.ColumnSpec.right(95, 105, 135),
                TableStyler.ColumnSpec.right(95, 105, 135),
                TableStyler.ColumnSpec.right(95, 110, 140),
                TableStyler.ColumnSpec.right(90, 100, 130),
                TableStyler.ColumnSpec.right(90, 100, 130),
                TableStyler.ColumnSpec.right(95, 110, 140),
                TableStyler.ColumnSpec.center(95, 105, 130),
                TableStyler.ColumnSpec.custom(95, 110, 140, new StatusBadgeRenderer())
        );

        JPopupMenu popupReadings = new JPopupMenu();
        JMenuItem mRecord = new JMenuItem("✏️ Ghi / Sửa chỉ số");
        JMenuItem mDelReading = new JMenuItem("✕ Xóa chỉ số");
        mRecord.addActionListener(e -> onRecordSelected());
        mDelReading.addActionListener(e -> onDeleteReading());
        popupReadings.add(mRecord);
        popupReadings.add(mDelReading);
        tblReadings.setComponentPopupMenu(popupReadings);

        tblReadings.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) onRecordSelected();
            }
        });

        panel.add(new JScrollPane(tblReadings), BorderLayout.CENTER);
        tabbedPane.addTab("⚡ Chốt chỉ số điện nước", panel);
    }

    private void refreshReadings() {
        String month = (String) cmbReadingMonth.getSelectedItem();
        if (month == null) month = DateUtils.currentMonth();
        readingList = billingService.getReadingViewsByMonth(month);

        modelReadings.setRowCount(0);
        for (UtilityReadingViewDTO r : readingList) {
            modelReadings.addRow(new Object[]{
                    r.getRoomNumber(),
                    r.getTenantName(),
                    r.getBillingMonth(),
                    r.getOldElectric(),
                    r.getNewElectric(),
                    String.format("%.1f kWh", r.getElectricUsage()),
                    r.getOldWater(),
                    r.getNewWater(),
                    String.format("%.1f m³", r.getWaterUsage()),
                    DateUtils.formatDisplay(r.getRecordedDate()),
                    r.getStatusLabel()
            });
        }
        SwingUtilities.invokeLater(() -> TableStyler.adjustRowHeights(tblReadings, 34, 100));
    }

    private void onRecordSelected() {
        int row = tblReadings.getSelectedRow();
        if (row < 0) {
            DialogUtils.showInfo(this, "Vui lòng chọn một phòng trong danh sách để ghi chỉ số.");
            return;
        }
        int modelRow = tblReadings.convertRowIndexToModel(row);
        if (readingList == null || modelRow >= readingList.size()) return;
        UtilityReadingViewDTO dto = readingList.get(modelRow);

        UtilityReadingDialog dlg = new UtilityReadingDialog(getParentFrame(), dto);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                billingService.saveReading(dlg.getResult());
                DialogUtils.showSuccess(this, "Đã lưu chỉ số phòng " + dto.getRoomNumber() + " thành công!");
                refreshReadings();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    // ==========================================
    // TAB 2: HÓA ĐƠN & THANH TOÁN
    // ==========================================
    private void initTab2() {
        JPanel panel = new JPanel(new BorderLayout(0, ThemeManager.scale(8)));
        ThemeManager.registerPadding(panel, 12, 14, 12, 14);

        JPanel headerBox = new JPanel();
        headerBox.setLayout(new BoxLayout(headerBox, BoxLayout.Y_AXIS));
        headerBox.setOpaque(false);

        JLabel lblTitle = new JLabel("Hóa đơn & Thanh toán");
        ThemeManager.registerFont(lblTitle, Font.BOLD, 18f);

        WrapPanel actions = new WrapPanel(FlowLayout.RIGHT, 8, 6);

        JButton btnGenerate = new JButton("⚡ Tạo hóa đơn hàng loạt");
        ThemeManager.registerFont(btnGenerate, Font.BOLD, 13f);
        btnGenerate.setBackground(ThemeManager.primaryButtonBg());
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.setFocusPainted(false);
        btnGenerate.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGenerate.setToolTipText("Sinh hóa đơn cho tất cả hợp đồng đang hiệu lực trong kỳ này");
        btnGenerate.addActionListener(e -> onGenerateInvoices());
        actions.add(btnGenerate);

        JButton btnPay = new JButton("💳 Ghi nhận thu tiền (mô phỏng)");
        btnPay.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPay.addActionListener(e -> onPaySelected());
        actions.add(btnPay);

        JButton btnExtra = new JButton("✏️ Phụ thu");
        btnExtra.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExtra.addActionListener(e -> onExtraFeeSelected());
        actions.add(btnExtra);

        JButton btnPdf = new JButton("📄 Xuất PDF");
        btnPdf.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPdf.setToolTipText("Xuất phiếu thu phòng ra tệp PDF");
        btnPdf.addActionListener(e -> onExportPdf());
        actions.add(btnPdf);

        JButton btnDeleteInvoice = new JButton("✕ Xóa HĐ");
        btnDeleteInvoice.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDeleteInvoice.addActionListener(e -> onDeleteInvoice());
        actions.add(btnDeleteInvoice);

        JButton btnRefresh = new JButton("🔄 Làm mới");
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> refreshInvoices());
        actions.add(btnRefresh);

        ResponsiveHeader topHeader = new ResponsiveHeader(lblTitle, actions);
        headerBox.add(topHeader);
        headerBox.add(Box.createVerticalStrut(ThemeManager.scale(4)));

        WrapPanel filterRow = new WrapPanel(FlowLayout.LEFT, 8, 4);
        filterRow.add(new JLabel("Kỳ:"));
        cmbInvoiceMonth = new JComboBox<>(generateRecentMonths());
        cmbInvoiceMonth.setSelectedItem(DateUtils.currentMonth());
        cmbInvoiceMonth.addActionListener(e -> refreshInvoices());
        filterRow.add(cmbInvoiceMonth);

        filterRow.add(new JLabel("Trạng thái:"));
        cmbInvoiceStatus = new JComboBox<>(new String[]{"Tất cả", "Chưa thanh toán", "Thanh toán một phần", "Đã thanh toán"});
        cmbInvoiceStatus.addActionListener(e -> applyInvoiceFilter());
        filterRow.add(cmbInvoiceStatus);

        filterRow.add(new JLabel("Tìm:"));
        txtInvoiceSearch = new JTextField(14);
        txtInvoiceSearch.setToolTipText("Tìm theo số phòng hoặc tên khách thuê");
        txtInvoiceSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyInvoiceFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyInvoiceFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyInvoiceFilter(); }
        });
        filterRow.add(txtInvoiceSearch);

        headerBox.add(filterRow);
        panel.add(headerBox, BorderLayout.NORTH);

        // Table
        String[] cols = {
                "Mã HĐ", "Phòng", "Khách thuê", "Kỳ",
                "Tiền phòng", "Tiền điện", "Tiền nước", "Dịch vụ",
                "Phụ thu", "Tổng cộng", "Đã đóng", "Còn nợ", "Trạng thái", "Ngày đóng"
        };
        modelInvoices = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblInvoices = new JTable(modelInvoices);
        tblInvoices.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblInvoices.setAutoCreateRowSorter(true);
        TableStyler.styleTable(tblInvoices);

        TableStyler.configureColumns(tblInvoices, 34, 110,
                TableStyler.ColumnSpec.center(65, 72, 95),
                TableStyler.ColumnSpec.center(65, 72, 95),
                TableStyler.ColumnSpec.wrap(135, 170),
                TableStyler.ColumnSpec.center(70, 78, 100),
                TableStyler.ColumnSpec.right(95, 108, 135),
                TableStyler.ColumnSpec.right(90, 102, 130),
                TableStyler.ColumnSpec.right(90, 102, 130),
                TableStyler.ColumnSpec.right(85, 98, 125),
                TableStyler.ColumnSpec.right(85, 98, 125),
                TableStyler.ColumnSpec.right(100, 112, 140),
                TableStyler.ColumnSpec.right(95, 108, 135),
                TableStyler.ColumnSpec.right(95, 108, 135),
                TableStyler.ColumnSpec.custom(148, 158, 185, new StatusBadgeRenderer()),
                TableStyler.ColumnSpec.center(95, 105, 130)
        );

        JPopupMenu popupInvoices = new JPopupMenu();
        JMenuItem mPay = new JMenuItem("💳 Ghi nhận thu tiền (mô phỏng)");
        JMenuItem mHistory = new JMenuItem("📋 Lịch sử ghi nhận");
        JMenuItem mExtra = new JMenuItem("✏️ Phụ thu");
        JMenuItem mPdf = new JMenuItem("📄 Xuất PDF");
        JMenuItem mDelInv = new JMenuItem("✕ Xóa hóa đơn");
        mPay.addActionListener(e -> onPaySelected());
        mHistory.addActionListener(e -> onPaymentHistory());
        mExtra.addActionListener(e -> onExtraFeeSelected());
        mPdf.addActionListener(e -> onExportPdf());
        mDelInv.addActionListener(e -> onDeleteInvoice());
        popupInvoices.add(mPay);
        popupInvoices.add(mHistory);
        popupInvoices.add(mExtra);
        popupInvoices.add(mPdf);
        popupInvoices.addSeparator();
        popupInvoices.add(mDelInv);
        tblInvoices.setComponentPopupMenu(popupInvoices);

        tblInvoices.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) onPaySelected();
            }
        });

        panel.add(new JScrollPane(tblInvoices), BorderLayout.CENTER);
        tabbedPane.addTab("💰 Hóa đơn & Thanh toán", panel);
    }

    private void refreshInvoices() {
        String month = (String) cmbInvoiceMonth.getSelectedItem();
        if (month == null) month = DateUtils.currentMonth();
        invoiceList = billingService.getInvoicesByMonth(month);
        applyInvoiceFilter();
    }

    private void applyInvoiceFilter() {
        String kw = txtInvoiceSearch.getText().trim().toLowerCase();
        String statusSel = (String) cmbInvoiceStatus.getSelectedItem();

        modelInvoices.setRowCount(0);
        if (invoiceList == null) return;

        for (InvoiceDetailDTO inv : invoiceList) {
            if (!kw.isEmpty()) {
                boolean match = inv.getRoomNumber().toLowerCase().contains(kw)
                        || inv.getTenantName().toLowerCase().contains(kw);
                if (!match) continue;
            }
            if (!"Tất cả".equals(statusSel)) {
                if (!inv.getStatusLabel().equals(statusSel)) continue;
            }

            modelInvoices.addRow(new Object[]{
                    "#" + inv.getInvoiceId(),
                    inv.getRoomNumber(),
                    inv.getTenantName(),
                    inv.getBillingMonth(),
                    CurrencyUtils.format(inv.getRoomFee()),
                    CurrencyUtils.format(inv.getElectricFee()),
                    CurrencyUtils.format(inv.getWaterFee()),
                    CurrencyUtils.format(inv.getServiceFee()),
                    CurrencyUtils.format(inv.getExtraFee()),
                    CurrencyUtils.format(inv.getTotalAmount()),
                    CurrencyUtils.format(inv.getPaidAmount()),
                    CurrencyUtils.format(inv.getRemaining()),
                    inv.getStatusLabel(),
                    DateUtils.formatDisplay(inv.getPaidDate())
            });
        }
        SwingUtilities.invokeLater(() -> TableStyler.adjustRowHeights(tblInvoices, 34, 110));
    }

    private InvoiceDetailDTO getSelectedInvoice() {
        int row = tblInvoices.getSelectedRow();
        if (row < 0) return null;
        int modelRow = tblInvoices.convertRowIndexToModel(row);
        if (invoiceList == null || modelRow >= modelInvoices.getRowCount()) return null;
        String idStr = (String) modelInvoices.getValueAt(modelRow, 0);
        int invoiceId = Integer.parseInt(idStr.replace("#", ""));
        return invoiceList.stream().filter(i -> i.getInvoiceId() == invoiceId).findFirst().orElse(null);
    }

    private void onGenerateInvoices() {
        String month = (String) cmbInvoiceMonth.getSelectedItem();
        if (month == null) month = DateUtils.currentMonth();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Tự động tính tiền và lập hóa đơn cho tất cả phòng đang thuê trong kỳ " + month + "?\n"
                        + "(Hệ thống sẽ lấy chỉ số điện nước đã chốt và đơn giá cài đặt để tính toán)",
                "Tạo hóa đơn hàng loạt", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            int count = billingService.generateInvoices(month);
            if (count > 0) {
                DialogUtils.showSuccess(this, "Đã tạo thành công " + count + " hóa đơn cho kỳ " + month + "!");
            } else {
                DialogUtils.showInfo(this, "Tất cả các phòng đang thuê đã có hóa đơn trong kỳ " + month + ".");
            }
            refreshInvoices();
        } catch (Exception ex) {
            DialogUtils.showError(this, "Lỗi tạo hóa đơn: " + ex.getMessage());
        }
    }

    private void onPaySelected() {
        InvoiceDetailDTO selected = getSelectedInvoice();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn hóa đơn cần thu tiền.");
            return;
        }
        if ("PAID".equals(selected.getStatus())) {
            DialogUtils.showInfo(this, "Hóa đơn này đã được thanh toán đầy đủ (" + CurrencyUtils.format(selected.getTotalAmount()) + ").");
            return;
        }

        PaymentDialog dlg = new PaymentDialog(getParentFrame(), selected);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                billingService.recordPayment(selected.getInvoiceId(), dlg.getPaymentAmount(), dlg.getPaymentNote());
                DialogUtils.showSuccess(this, "Đã ghi nhận thu tiền mô phỏng.");
                refreshInvoices();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    private void onPaymentHistory() {
        InvoiceDetailDTO selected = getSelectedInvoice();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn hóa đơn cần xem lịch sử.");
            return;
        }
        String[] columns = {"Ngày", "Số tiền", "Nguồn", "Ghi chú", "Thời điểm tạo"};
        DefaultTableModel historyModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        for (com.bhm.model.PaymentRecord p : billingService.getPaymentHistory(selected.getInvoiceId())) {
            String source = switch (p.source()) {
                case "DEPOSIT_OFFSET" -> "Cấn cọc";
                case "MIGRATION" -> "Dữ liệu cũ";
                default -> "Ghi nhận thu tiền";
            };
            historyModel.addRow(new Object[]{p.paymentDate(), CurrencyUtils.format(p.amount()),
                    source, p.note(), p.createdAt()});
        }
        JTable historyTable = new JTable(historyModel);
        historyTable.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(historyTable);
        scroll.setPreferredSize(new Dimension(700, 250));
        JOptionPane.showMessageDialog(this, scroll,
                "Lịch sử ghi nhận hóa đơn #" + selected.getInvoiceId(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void onExtraFeeSelected() {
        InvoiceDetailDTO selected = getSelectedInvoice();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn hóa đơn cần điều chỉnh phụ thu/giảm trừ.");
            return;
        }

        ExtraFeeDialog dlg = new ExtraFeeDialog(getParentFrame(), selected);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                billingService.updateExtraFee(selected.getInvoiceId(), dlg.getExtraFee(), dlg.getNote());
                DialogUtils.showSuccess(this, "Cập nhật phụ thu / giảm trừ thành công!");
                refreshInvoices();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    private void onExportPdf() {
        InvoiceDetailDTO selected = getSelectedInvoice();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn hóa đơn cần xuất phiếu thu PDF.");
            return;
        }

        String defFileName = String.format("PhieuThu_Phong%s_%s.pdf",
                selected.getRoomNumber(), selected.getBillingMonth());
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Lưu phiếu báo tiền phòng (PDF)");
        fc.setSelectedFile(new File(defFileName));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Document (*.pdf)", "pdf"));

        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".pdf")) {
                file = new File(file.getParentFile(), file.getName() + ".pdf");
            }
            try {
                exportService.exportInvoicePdf(selected, file);
                int open = JOptionPane.showConfirmDialog(this,
                        "Xuất phiếu thu PDF thành công!\nĐường dẫn: " + file.getAbsolutePath() + "\n\nBạn có muốn mở tệp vừa xuất không?",
                        "Thành công", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
                if (open == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                }
            } catch (Exception ex) {
                DialogUtils.showError(this, "Lỗi xuất PDF: " + ex.getMessage());
            }
        }
    }

    private void onDeleteReading() {
        int row = tblReadings.getSelectedRow();
        if (row < 0) {
            DialogUtils.showInfo(this, "Vui lòng chọn phòng cần xóa chỉ số.");
            return;
        }
        int modelRow = tblReadings.convertRowIndexToModel(row);
        if (readingList == null || modelRow >= readingList.size()) return;
        UtilityReadingViewDTO dto = readingList.get(modelRow);
        if (!dto.isRecorded() || dto.getReadingId() <= 0) {
            DialogUtils.showInfo(this, "Phòng " + dto.getRoomNumber() + " chưa có bản ghi chỉ số trong kỳ này.");
            return;
        }
        if (!DialogUtils.confirm(this, "Xác nhận xóa chỉ số kỳ " + dto.getBillingMonth() + " của phòng " + dto.getRoomNumber() + "?")) {
            return;
        }
        try {
            billingService.deleteReading(dto.getReadingId());
            DialogUtils.showSuccess(this, "Đã xóa chỉ số thành công!");
            refreshReadings();
        } catch (Exception ex) {
            DialogUtils.showError(this, ex.getMessage());
        }
    }

    private void onImportExcelReadings() {
        String month = (String) cmbReadingMonth.getSelectedItem();
        ExcelImportDialog dlg = new ExcelImportDialog(
                getParentFrame(),
                ExcelImportDialog.TargetType.READINGS,
                0,
                month,
                this::refreshReadings
        );
        dlg.setVisible(true);
    }

    private void onDeleteInvoice() {
        InvoiceDetailDTO selected = getSelectedInvoice();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn hóa đơn cần xóa.");
            return;
        }
        if (!DialogUtils.confirm(this, "Xác nhận xóa hóa đơn #" + selected.getInvoiceId()
                + " (Phòng " + selected.getRoomNumber() + ")? Chỉ hóa đơn chưa ghi nhận mới được xóa.")) {
            return;
        }
        try {
            billingService.deleteInvoice(selected.getInvoiceId());
            DialogUtils.showSuccess(this, "Đã xóa hóa đơn #" + selected.getInvoiceId() + " thành công!");
            refreshInvoices();
        } catch (Exception ex) {
            DialogUtils.showError(this, ex.getMessage());
        }
    }

    public void refresh() {
        refreshReadings();
        refreshInvoices();
    }

    private Frame getParentFrame() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }
}
