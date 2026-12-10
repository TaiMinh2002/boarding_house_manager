package com.bhm.ui.panel;

import com.bhm.config.ThemeManager;
import com.bhm.model.Building;
import com.bhm.service.BuildingService;
import com.bhm.ui.component.ResponsiveHeader;
import com.bhm.ui.component.WrapPanel;
import com.bhm.ui.dialog.BuildingDialog;
import com.bhm.ui.dialog.ExcelImportDialog;
import com.bhm.ui.dialog.GenerateRoomsDialog;
import com.bhm.ui.util.TableStyler;
import com.bhm.util.DateUtils;
import com.bhm.util.DialogUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class BuildingPanel extends JPanel {
    private final BuildingService service = new BuildingService();
    private List<Building> allBuildings;

    private JTextField txtSearch;
    private JTable table;
    private DefaultTableModel tableModel;

    public BuildingPanel() {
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

        JLabel lbl = new JLabel("🏢 Quản lý Tòa nhà");
        ThemeManager.registerFont(lbl, Font.BOLD, 20f);

        WrapPanel actionPanel = new WrapPanel(FlowLayout.RIGHT, 8, 6);

        JButton btnAdd = new JButton("+ Thêm tòa nhà");
        ThemeManager.registerFont(btnAdd, Font.BOLD, 13f);
        btnAdd.setBackground(ThemeManager.primaryButtonBg());
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnGenerate = new JButton("⚡ Khởi tạo căn hộ");
        ThemeManager.registerFont(btnGenerate, Font.BOLD, 12f);
        btnGenerate.setBackground(new Color(16, 185, 129));
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.setFocusPainted(false);
        btnGenerate.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGenerate.setToolTipText("Khởi tạo hàng loạt danh sách căn hộ theo tầng cho tòa nhà đang chọn");

        JButton btnEdit = new JButton("✎ Sửa");
        btnEdit.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnDelete = new JButton("✕ Xóa");
        btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnImport = new JButton("📥 Nhập Excel");
        btnImport.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnRefresh = new JButton("🔄 Làm mới");
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnAdd.addActionListener(e -> onAdd());
        btnGenerate.addActionListener(e -> onGenerateRooms());
        btnEdit.addActionListener(e -> onEdit());
        btnDelete.addActionListener(e -> onDelete());
        btnImport.addActionListener(e -> onImportExcel());
        btnRefresh.addActionListener(e -> refresh());

        actionPanel.add(btnAdd);
        actionPanel.add(btnGenerate);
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
        txtSearch.setToolTipText("Tìm theo tên tòa nhà hoặc địa chỉ");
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
        String[] cols = {"ID", "Tên tòa nhà", "Địa chỉ", "Số tầng", "Số căn hộ", "Mô tả / Tiện ích", "Ngày tạo"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        TableStyler.styleTable(table);

        TableStyler.configureColumns(table, 42, 140,
                TableStyler.ColumnSpec.center(50, 60, 80),
                TableStyler.ColumnSpec.wrap(150, 210),
                TableStyler.ColumnSpec.wrap(180, 280),
                TableStyler.ColumnSpec.center(75, 85, 110),
                TableStyler.ColumnSpec.center(85, 95, 120),
                TableStyler.ColumnSpec.wrap(180, 260),
                TableStyler.ColumnSpec.center(95, 105, 130)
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
        JMenuItem itemGenerate = new JMenuItem("⚡ Khởi tạo căn hộ theo tầng");
        JMenuItem itemEdit = new JMenuItem("✎ Sửa tòa nhà");
        JMenuItem itemDel = new JMenuItem("✕ Xóa tòa nhà");

        itemGenerate.addActionListener(e -> onGenerateRooms());
        itemEdit.addActionListener(e -> onEdit());
        itemDel.addActionListener(e -> onDelete());

        popupMenu.add(itemGenerate);
        popupMenu.addSeparator();
        popupMenu.add(itemEdit);
        popupMenu.add(itemDel);

        table.setComponentPopupMenu(popupMenu);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void refresh() {
        allBuildings = service.getAllBuildings();
        applyFilter();
    }

    private void applyFilter() {
        String kw = txtSearch.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        if (allBuildings == null) return;
        for (Building b : allBuildings) {
            if (!kw.isEmpty()) {
                boolean match = b.getName().toLowerCase().contains(kw)
                        || b.getAddress().toLowerCase().contains(kw);
                if (!match) continue;
            }
            tableModel.addRow(new Object[]{
                    b.getId(),
                    b.getName(),
                    b.getAddress(),
                    b.getFloors() + " tầng",
                    b.getRoomCount() + " căn",
                    b.getDescription(),
                    DateUtils.formatDisplay(b.getCreatedAt())
            });
        }
        SwingUtilities.invokeLater(() -> TableStyler.adjustRowHeights(table, 42, 140));
    }

    private Building getSelectedBuilding() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int modelRow = table.convertRowIndexToModel(row);
        if (allBuildings == null || modelRow >= tableModel.getRowCount()) return null;
        int id = (int) tableModel.getValueAt(modelRow, 0);
        return allBuildings.stream()
                .filter(b -> b.getId() == id)
                .findFirst().orElse(null);
    }

    private void onAdd() {
        BuildingDialog dlg = new BuildingDialog(getParentFrame(), "Thêm Tòa Nhà Mới", null);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                Building b = dlg.getResult();
                service.addBuilding(b);

                if (dlg.isAutoGenerateRooms()) {
                    int count = service.generateRoomsForBuilding(
                            b.getId(),
                            b.getFloors(),
                            dlg.getRoomsPerFloor(),
                            dlg.getDefaultBasePrice(),
                            dlg.getDefaultArea(),
                            dlg.getDefaultRoomType(),
                            dlg.getRoomPrefix()
                    );
                    DialogUtils.showSuccess(this, "Đã thêm tòa nhà \"" + b.getName() + "\" và tự động tạo " + count + " căn hộ!");
                } else {
                    DialogUtils.showSuccess(this, "Thêm tòa nhà thành công!");
                }
                refresh();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    private void onGenerateRooms() {
        Building b = getSelectedBuilding();
        if (b == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn một tòa nhà trong bảng để khởi tạo căn hộ.");
            return;
        }

        GenerateRoomsDialog dlg = new GenerateRoomsDialog(getParentFrame(), b, service, this::refresh);
        dlg.setVisible(true);
    }

    private void onEdit() {
        Building b = getSelectedBuilding();
        if (b == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn một tòa nhà trong bảng.");
            return;
        }
        BuildingDialog dlg = new BuildingDialog(getParentFrame(), "Sửa Thông Tin Tòa Nhà", b);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                service.updateBuilding(dlg.getResult());
                DialogUtils.showSuccess(this, "Cập nhật tòa nhà thành công!");
                refresh();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    private void onDelete() {
        Building b = getSelectedBuilding();
        if (b == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn tòa nhà cần xóa trong bảng.");
            return;
        }
        if (!DialogUtils.confirm(this, "Xác nhận xóa tòa nhà \"" + b.getName() + "\"?")) return;
        try {
            service.deleteBuilding(b.getId());
            DialogUtils.showSuccess(this, "Đã xóa tòa nhà " + b.getName());
            refresh();
        } catch (Exception ex) {
            DialogUtils.showError(this, ex.getMessage());
        }
    }

    private void onImportExcel() {
        ExcelImportDialog dlg = new ExcelImportDialog(
                getParentFrame(),
                ExcelImportDialog.TargetType.BUILDINGS,
                this::refresh
        );
        dlg.setVisible(true);
    }

    private Frame getParentFrame() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }
}
