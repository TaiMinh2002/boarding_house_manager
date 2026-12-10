package com.bhm.ui.panel;

import com.bhm.config.ThemeManager;
import com.bhm.model.Tenant;
import com.bhm.service.TenantService;
import com.bhm.ui.component.ResponsiveHeader;
import com.bhm.ui.component.WrapPanel;
import com.bhm.ui.dialog.ExcelImportDialog;
import com.bhm.ui.dialog.TenantDialog;
import com.bhm.ui.util.TableStyler;
import com.bhm.util.DateUtils;
import com.bhm.util.DialogUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class TenantPanel extends JPanel {
    private final TenantService service = new TenantService();
    private List<Object[]> allData;

    private JTextField txtSearch;
    private JTable table;
    private DefaultTableModel tableModel;

    public TenantPanel() {
        setLayout(new BorderLayout(0, ThemeManager.scale(10)));
        ThemeManager.registerPadding(this, 14, 16, 14, 16);
        initHeader();
        initTable();
        refresh();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel lbl = new JLabel("👤 Quản lý Cư dân");
        ThemeManager.registerFont(lbl, Font.BOLD, 20f);

        WrapPanel actionPanel = new WrapPanel(FlowLayout.RIGHT, 8, 6);

        JButton btnAdd = new JButton("+ Thêm cư dân");
        ThemeManager.registerFont(btnAdd, Font.BOLD, 13f);
        btnAdd.setBackground(ThemeManager.primaryButtonBg());
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnEdit = new JButton("✎ Sửa");
        btnEdit.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnDelete = new JButton("✕ Xóa");
        btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnImport = new JButton("📥 Nhập Excel");
        btnImport.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnRefresh = new JButton("🔄 Làm mới");
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnAdd.addActionListener(e -> onAdd());
        btnEdit.addActionListener(e -> onEdit());
        btnDelete.addActionListener(e -> onDelete());
        btnImport.addActionListener(e -> onImportExcel());
        btnRefresh.addActionListener(e -> refresh());

        actionPanel.add(btnAdd);
        actionPanel.add(btnEdit);
        actionPanel.add(btnDelete);
        actionPanel.add(btnImport);
        actionPanel.add(btnRefresh);

        ResponsiveHeader topHeader = new ResponsiveHeader(lbl, actionPanel);
        headerPanel.add(topHeader);
        headerPanel.add(Box.createVerticalStrut(ThemeManager.scale(4)));

        WrapPanel searchRow = new WrapPanel(FlowLayout.LEFT, 8, 4);
        searchRow.add(new JLabel("Tìm kiếm:"));
        txtSearch = new JTextField(22);
        txtSearch.setToolTipText("Tìm theo tên, SĐT, CCCD hoặc biển số xe");
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
        });
        searchRow.add(txtSearch);

        headerPanel.add(searchRow);
        add(headerPanel, BorderLayout.NORTH);
    }

    private void initTable() {
        String[] cols = {"Họ tên", "CCCD/CMND", "Điện thoại", "Ngày sinh", "Quê quán", "Biển số xe", "Căn hộ đang thuê", "Ngày tạo"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        TableStyler.styleTable(table);

        TableStyler.configureColumns(table, 40, 120,
                TableStyler.ColumnSpec.wrap(140, 175),
                TableStyler.ColumnSpec.center(110, 125, 150),
                TableStyler.ColumnSpec.center(100, 115, 140),
                TableStyler.ColumnSpec.center(95, 105, 125),
                TableStyler.ColumnSpec.wrap(170, 250),
                TableStyler.ColumnSpec.center(95, 105, 130),
                TableStyler.ColumnSpec.center(115, 130, 165),
                TableStyler.ColumnSpec.center(95, 105, 125)
        );

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    onEdit();
                }
            }
        });

        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem itemEdit = new JMenuItem("✎ Sửa thông tin cư dân");
        JMenuItem itemDel = new JMenuItem("✕ Xóa cư dân");
        itemEdit.addActionListener(e -> onEdit());
        itemDel.addActionListener(e -> onDelete());
        popupMenu.add(itemEdit);
        popupMenu.add(itemDel);

        table.setComponentPopupMenu(popupMenu);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void refresh() {
        allData = service.getAllTenantsWithRoom();
        applyFilter();
    }

    private void applyFilter() {
        String kw = txtSearch.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        if (allData == null) return;
        for (Object[] row : allData) {
            Tenant t = (Tenant) row[0];
            String roomNum = (String) row[1];
            if (!kw.isEmpty()) {
                boolean match = t.getFullName().toLowerCase().contains(kw)
                        || t.getPhone().toLowerCase().contains(kw)
                        || t.getCccd().toLowerCase().contains(kw)
                        || t.getLicensePlate().toLowerCase().contains(kw);
                if (!match) continue;
            }
            tableModel.addRow(new Object[]{
                    t.getFullName(), t.getCccd(), t.getPhone(),
                    DateUtils.formatDisplay(t.getBirthDate()), t.getHometown(),
                    t.getLicensePlate(), roomNum, DateUtils.formatDisplay(t.getCreatedAt())
            });
        }
        SwingUtilities.invokeLater(() -> TableStyler.adjustRowHeights(table, 40, 120));
    }

    private Tenant getSelectedTenant() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int modelRow = table.convertRowIndexToModel(row);
        if (allData == null || modelRow >= tableModel.getRowCount()) return null;
        String cccd = (String) tableModel.getValueAt(modelRow, 1);
        return allData.stream()
                .map(d -> (Tenant) d[0])
                .filter(t -> t.getCccd().equals(cccd))
                .findFirst().orElse(null);
    }

    private void onAdd() {
        TenantDialog dlg = new TenantDialog(getParentFrame(), "Thêm Cư Dân", null);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                service.addTenant(dlg.getResult());
                DialogUtils.showSuccess(this, "Thêm cư dân thành công!");
                refresh();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    private void onEdit() {
        Tenant t = getSelectedTenant();
        if (t == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn cư dân cần sửa trong bảng hoặc nhấp đúp vào dòng.");
            return;
        }
        TenantDialog dlg = new TenantDialog(getParentFrame(), "Sửa Thông Tin Cư Dân", t);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                service.updateTenant(dlg.getResult());
                DialogUtils.showSuccess(this, "Cập nhật thành công!");
                refresh();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    private void onDelete() {
        Tenant t = getSelectedTenant();
        if (t == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn cư dân cần xóa trong bảng.");
            return;
        }
        if (!DialogUtils.confirm(this, "Xác nhận xóa cư dân \"" + t.getFullName() + "\"?")) return;
        try {
            service.deleteTenant(t.getId());
            DialogUtils.showSuccess(this, "Đã xóa cư dân " + t.getFullName());
            refresh();
        } catch (Exception ex) {
            DialogUtils.showError(this, ex.getMessage());
        }
    }

    private void onImportExcel() {
        ExcelImportDialog dlg = new ExcelImportDialog(
                getParentFrame(),
                ExcelImportDialog.TargetType.TENANTS,
                this::refresh
        );
        dlg.setVisible(true);
    }

    private Frame getParentFrame() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }
}
