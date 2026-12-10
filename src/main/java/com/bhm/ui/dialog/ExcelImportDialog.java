package com.bhm.ui.dialog;

import com.bhm.config.ThemeManager;
import com.bhm.model.*;
import com.bhm.service.ExcelImportService;
import com.bhm.ui.component.ResponsiveHeader;
import com.bhm.ui.component.WrapPanel;
import com.bhm.ui.util.TableStyler;
import com.bhm.util.DialogUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;

public class ExcelImportDialog extends JDialog {
    public enum TargetType {
        BUILDINGS("Tòa nhà", "Danh_Sach_Toa_Nha_Mau.xlsx"),
        ROOMS("Căn hộ / Phòng", "Danh_Sach_Can_Ho_Mau.xlsx"),
        TENANTS("Cư dân", "Danh_Sach_Cu_Dan_Mau.xlsx"),
        ASSETS("Trang thiết bị", "Danh_Sach_Trang_Thiet_Bi_Mau.xlsx"),
        OCCUPANTS("Người ở ghép", "Danh_Sach_Nguoi_O_Ghep_Mau.xlsx"),
        CONTRACTS("Hợp đồng thuê", "Danh_Sach_Hop_Dong_Mau.xlsx"),
        READINGS("Chỉ số điện nước", "Danh_Sach_Chi_So_Dien_Nuoc_Mau.xlsx");

        private final String label;
        private final String defaultTemplateName;

        TargetType(String label, String defaultTemplateName) {
            this.label = label;
            this.defaultTemplateName = defaultTemplateName;
        }

        public String getLabel() { return label; }
        public String getDefaultTemplateName() { return defaultTemplateName; }
    }

    private final TargetType targetType;
    private final int targetId;
    private final String targetMonth;
    private final Runnable onSuccess;
    private final ExcelImportService importService = new ExcelImportService();

    private final JTextField txtFilePath = new JTextField();
    private final JLabel lblSummary = new JLabel("Vui lòng chọn file Excel (.xlsx hoặc .xls) để xem trước.");
    private final JButton btnImport = new JButton("Xác nhận nhập dữ liệu");

    private JTable previewTable;
    private DefaultTableModel tableModel;

    private ExcelImportService.ImportPreview<Building> buildingPreview;
    private ExcelImportService.ImportPreview<Room> roomPreview;
    private ExcelImportService.ImportPreview<Tenant> tenantPreview;
    private ExcelImportService.ImportPreview<RoomAsset> assetPreview;
    private ExcelImportService.ImportPreview<RoomOccupant> occupantPreview;
    private ExcelImportService.ImportPreview<Contract> contractPreview;
    private ExcelImportService.ImportPreview<UtilityReading> readingPreview;

    public ExcelImportDialog(Window parent, TargetType targetType, int targetId, String targetMonth, Runnable onSuccess) {
        super(parent, "Nhập danh sách " + targetType.getLabel() + " từ Excel", ModalityType.APPLICATION_MODAL);
        this.targetType = targetType;
        this.targetId = targetId;
        this.targetMonth = targetMonth;
        this.onSuccess = onSuccess;

        initUI();
        DialogUtils.configureSizedDialog(this, parent, 980, 600, 560, 420);
    }

    public ExcelImportDialog(Window parent, TargetType targetType, int targetId, Runnable onSuccess) {
        this(parent, targetType, targetId, null, onSuccess);
    }

    public ExcelImportDialog(Window parent, TargetType targetType, Runnable onSuccess) {
        this(parent, targetType, 0, null, onSuccess);
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(0, ThemeManager.scale(10)));
        ThemeManager.registerPadding(main, 14, 16, 14, 16);

        // Top Banner & Template button (responsive)
        JPanel titlePanel = new JPanel(new MigLayout("insets 0, gapy 3, fillx, wrap 1", "[grow, fill]"));
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel("📥 Nhập dữ liệu " + targetType.getLabel() + " từ file Excel");
        ThemeManager.registerFont(lblTitle, Font.BOLD, 17f);

        JLabel lblDesc = new JLabel("<html>Hỗ trợ tệp .xlsx và .xls. Bạn có thể tải file mẫu chuẩn để điền dữ liệu.</html>");
        ThemeManager.registerFont(lblDesc, Font.PLAIN, 12f);
        lblDesc.setForeground(ThemeManager.mutedText());

        titlePanel.add(lblTitle, "wmin 0");
        titlePanel.add(lblDesc, "wmin 0");

        WrapPanel templateWrap = new WrapPanel(FlowLayout.RIGHT, 6, 4);
        JButton btnTemplate = new JButton("📄 Tải file mẫu Excel (.xlsx)");
        btnTemplate.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTemplate.setFocusPainted(false);
        btnTemplate.addActionListener(e -> onDownloadTemplate());
        templateWrap.add(btnTemplate);

        ResponsiveHeader topBanner = new ResponsiveHeader(titlePanel, templateWrap);

        // File selection bar
        JPanel fileBar = new JPanel(new MigLayout("insets 8 0 4 0, gap 8, fillx", "[pref!][grow, fill][pref!]"));
        fileBar.setOpaque(false);

        txtFilePath.setEditable(false);

        JButton btnBrowse = new JButton("📁 Chọn file Excel...");
        btnBrowse.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBrowse.addActionListener(e -> onBrowseFile());

        fileBar.add(new JLabel("Đường dẫn file:"));
        fileBar.add(txtFilePath, "wmin 100, growx");
        fileBar.add(btnBrowse);

        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));
        northPanel.setOpaque(false);
        northPanel.add(topBanner);
        northPanel.add(fileBar);
        main.add(northPanel, BorderLayout.NORTH);

        // Center: Preview Table
        String[] defaultHeaders = {"Dòng", "Trạng thái", "Xem trước dữ liệu..."};
        tableModel = new DefaultTableModel(defaultHeaders, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        previewTable = new JTable(tableModel);
        previewTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableStyler.styleTable(previewTable);
        TableStyler.configureDynamicColumns(previewTable, 34, 140);

        main.add(new JScrollPane(previewTable), BorderLayout.CENTER);

        // Bottom: Summary & Action buttons (responsive)
        ThemeManager.registerFont(lblSummary, Font.PLAIN, 13f);

        WrapPanel btnPanel = new WrapPanel(FlowLayout.RIGHT, 8, 4);
        btnImport.setBackground(ThemeManager.primaryButtonBg());
        btnImport.setForeground(Color.WHITE);
        btnImport.setFocusPainted(false);
        btnImport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnImport.setEnabled(false);
        btnImport.addActionListener(e -> onExecuteImport());

        JButton btnCancel = new JButton("Đóng");
        btnCancel.addActionListener(e -> dispose());

        btnPanel.add(btnImport);
        btnPanel.add(btnCancel);

        ResponsiveHeader bottomBar = new ResponsiveHeader(lblSummary, btnPanel);
        bottomBar.setBorder(BorderFactory.createEmptyBorder(ThemeManager.scale(4), 0, 0, 0));

        main.add(bottomBar, BorderLayout.SOUTH);
        add(main);
    }

    private void onDownloadTemplate() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu file Excel mẫu " + targetType.getLabel());
        chooser.setSelectedFile(new File(targetType.getDefaultTemplateName()));
        chooser.setFileFilter(new FileNameExtensionFilter("Excel Workbook (*.xlsx)", "xlsx"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".xlsx")) {
                file = new File(file.getAbsolutePath() + ".xlsx");
            }
            try {
                switch (targetType) {
                    case BUILDINGS -> importService.generateBuildingTemplate(file);
                    case ROOMS     -> importService.generateRoomTemplate(file);
                    case TENANTS   -> importService.generateTenantTemplate(file);
                    case ASSETS    -> importService.generateAssetTemplate(file);
                    case OCCUPANTS -> importService.generateOccupantTemplate(file);
                    case CONTRACTS -> importService.generateContractTemplate(file);
                    case READINGS  -> importService.generateReadingTemplate(file);
                }
                DialogUtils.showSuccess(this, "Đã lưu file mẫu thành công:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                DialogUtils.showError(this, "Không thể tạo file mẫu: " + ex.getMessage());
            }
        }
    }

    private void onBrowseFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn file Excel cần nhập");
        chooser.setFileFilter(new FileNameExtensionFilter("Tệp Excel (*.xlsx, *.xls)", "xlsx", "xls"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            txtFilePath.setText(selectedFile.getAbsolutePath());
            loadPreview(selectedFile);
        }
    }

    private void loadPreview(File file) {
        try {
            switch (targetType) {
                case BUILDINGS -> {
                    buildingPreview = importService.previewBuildings(file);
                    populateTable(buildingPreview.getHeaders(), buildingPreview.getRows());
                    updateSummary(buildingPreview.getTotalRows(), buildingPreview.getValidCount(), buildingPreview.getInvalidCount());
                }
                case ROOMS -> {
                    roomPreview = importService.previewRooms(file);
                    populateTable(roomPreview.getHeaders(), roomPreview.getRows());
                    updateSummary(roomPreview.getTotalRows(), roomPreview.getValidCount(), roomPreview.getInvalidCount());
                }
                case TENANTS -> {
                    tenantPreview = importService.previewTenants(file);
                    populateTable(tenantPreview.getHeaders(), tenantPreview.getRows());
                    updateSummary(tenantPreview.getTotalRows(), tenantPreview.getValidCount(), tenantPreview.getInvalidCount());
                }
                case ASSETS -> {
                    assetPreview = importService.previewAssets(file, targetId);
                    populateTable(assetPreview.getHeaders(), assetPreview.getRows());
                    updateSummary(assetPreview.getTotalRows(), assetPreview.getValidCount(), assetPreview.getInvalidCount());
                }
                case OCCUPANTS -> {
                    occupantPreview = importService.previewOccupants(file, targetId);
                    populateTable(occupantPreview.getHeaders(), occupantPreview.getRows());
                    updateSummary(occupantPreview.getTotalRows(), occupantPreview.getValidCount(), occupantPreview.getInvalidCount());
                }
                case CONTRACTS -> {
                    contractPreview = importService.previewContracts(file);
                    populateTable(contractPreview.getHeaders(), contractPreview.getRows());
                    updateSummary(contractPreview.getTotalRows(), contractPreview.getValidCount(), contractPreview.getInvalidCount());
                }
                case READINGS -> {
                    readingPreview = importService.previewReadings(file, targetMonth);
                    populateTable(readingPreview.getHeaders(), readingPreview.getRows());
                    updateSummary(readingPreview.getTotalRows(), readingPreview.getValidCount(), readingPreview.getInvalidCount());
                }
            }
        } catch (Exception ex) {
            DialogUtils.showError(this, "Lỗi đọc file Excel: " + ex.getMessage());
        }
    }

    private void populateTable(String[] headers, java.util.List<? extends ExcelImportService.ImportRow<?>> rows) {
        tableModel.setDataVector(new Object[0][0], headers);
        for (ExcelImportService.ImportRow<?> r : rows) {
            tableModel.addRow(r.getPreviewValues());
        }

        if (previewTable.getColumnCount() > 0) {
            previewTable.getColumnModel().getColumn(0).setCellRenderer(new TableStyler.CenterCellRenderer());
        }
        if (previewTable.getColumnCount() > 1) {
            previewTable.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    String val = value != null ? value.toString() : "";
                    setToolTipText(val.isEmpty() ? null : val);
                    if (!isSelected) {
                        if (val.startsWith("✓")) {
                            setForeground(ThemeManager.accentGreen());
                            setFont(getFont().deriveFont(Font.BOLD));
                        } else if (val.startsWith("✕")) {
                            setForeground(ThemeManager.accentRed());
                            setFont(getFont().deriveFont(Font.BOLD));
                        } else {
                            setForeground(table.getForeground());
                        }
                    }
                    return c;
                }
            });
        }
        for (int i = 2; i < previewTable.getColumnCount(); i++) {
            previewTable.getColumnModel().getColumn(i).setCellRenderer(new TableStyler.WordWrapCellRenderer());
        }

        TableStyler.configureDynamicColumns(previewTable, 34, 140);
        previewTable.revalidate();
        previewTable.repaint();
    }

    private void updateSummary(int total, int valid, int invalid) {
        if (total == 0) {
            lblSummary.setText("File Excel không có dữ liệu!");
            lblSummary.setForeground(ThemeManager.accentRed());
            btnImport.setEnabled(false);
            btnImport.setText("Xác nhận nhập");
            return;
        }

        lblSummary.setForeground(UIManager.getColor("Label.foreground"));
        String okColor = ThemeManager.isDark() ? "#4ade80" : "#166534";
        String errColor = ThemeManager.isDark() ? "#f87171" : "#b91c1c";
        String text = String.format("<html>Tổng số: <b>%d</b> dòng | <font color='%s'><b>%d</b> dòng hợp lệ</font> | <font color='%s'><b>%d</b> dòng lỗi</font></html>",
                total, okColor, valid, errColor, invalid);
        lblSummary.setText(text);

        if (valid > 0) {
            btnImport.setEnabled(true);
            btnImport.setText("Xác nhận nhập (" + valid + " dòng hợp lệ)");
        } else {
            btnImport.setEnabled(false);
            btnImport.setText("Không có dòng hợp lệ");
        }
    }

    private void onExecuteImport() {
        ExcelImportService.ImportSummary summary = null;
        try {
            switch (targetType) {
                case BUILDINGS -> summary = importService.executeImportBuildings(buildingPreview.getRows());
                case ROOMS     -> summary = importService.executeImportRooms(roomPreview.getRows());
                case TENANTS   -> summary = importService.executeImportTenants(tenantPreview.getRows());
                case ASSETS    -> summary = importService.executeImportAssets(assetPreview.getRows(), targetId);
                case OCCUPANTS -> summary = importService.executeImportOccupants(occupantPreview.getRows(), targetId);
                case CONTRACTS -> summary = importService.executeImportContracts(contractPreview.getRows());
                case READINGS  -> summary = importService.executeImportReadings(readingPreview.getRows());
            }

            if (summary != null) {
                StringBuilder msg = new StringBuilder();
                msg.append("Đã nhập thành công ").append(summary.getSuccess()).append(" bản ghi vào CSDL!");
                if (summary.getSkipped() > 0) {
                    msg.append("\nBỏ qua/Lỗi: ").append(summary.getSkipped()).append(" bản ghi.");
                }
                if (!summary.getMessages().isEmpty()) {
                    msg.append("\n\nChi tiết lỗi:");
                    for (int i = 0; i < Math.min(5, summary.getMessages().size()); i++) {
                        msg.append("\n- ").append(summary.getMessages().get(i));
                    }
                    if (summary.getMessages().size() > 5) {
                        msg.append("\n... và ").append(summary.getMessages().size() - 5).append(" lỗi khác.");
                    }
                }
                DialogUtils.showSuccess(this, msg.toString());

                if (onSuccess != null) {
                    onSuccess.run();
                }
                dispose();
            }
        } catch (Exception ex) {
            DialogUtils.showError(this, "Quá trình nhập dữ liệu thất bại: " + ex.getMessage());
        }
    }
}
