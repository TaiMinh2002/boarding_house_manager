package com.bhm.ui.panel;

import com.bhm.config.ThemeManager;
import com.bhm.model.Building;
import com.bhm.model.Room;
import com.bhm.service.BuildingService;
import com.bhm.service.RoomService;
import com.bhm.ui.component.ResponsiveHeader;
import com.bhm.ui.component.RoomCard;
import com.bhm.ui.component.StatusBadgeRenderer;
import com.bhm.ui.component.WrapPanel;
import com.bhm.ui.dialog.ExcelImportDialog;
import com.bhm.ui.dialog.RoomAssetDialog;
import com.bhm.ui.dialog.RoomDialog;
import com.bhm.ui.util.TableStyler;
import com.bhm.util.CurrencyUtils;
import com.bhm.util.DialogUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class RoomPanel extends JPanel {
    private final RoomService service = new RoomService();
    private final BuildingService buildingService = new BuildingService();
    private List<Room> allRooms;
    private List<Building> allBuildings;

    // Filter controls
    private JComboBox<String> cmbBuilding;
    private JComboBox<String> cmbFloor;
    private JComboBox<String> cmbStatus;
    private JTextField txtSearch;
    private JToggleButton btnGrid;
    private JToggleButton btnTable;

    // Content area
    private final JPanel contentPanel = new JPanel(new CardLayout());
    private WrapPanel gridPanel;
    private JScrollPane gridScroll;
    private final List<RoomCard> currentCards = new ArrayList<>();
    private Room selectedGridRoom;
    private JTable table;
    private DefaultTableModel tableModel;

    public RoomPanel() {
        setLayout(new BorderLayout(0, ThemeManager.scale(10)));
        ThemeManager.registerPadding(this, 14, 16, 14, 16);
        initHeader();
        initGrid();
        initTable();
        add(contentPanel, BorderLayout.CENTER);
        refresh();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        // ROW 1: Tiêu đề + Các nút thao tác CRUD chính
        JLabel lblTitle = new JLabel("🏠 Quản lý Căn hộ / Phòng");
        ThemeManager.registerFont(lblTitle, Font.BOLD, 20f);

        WrapPanel actionPanel = new WrapPanel(FlowLayout.RIGHT, 8, 6);

        JButton btnAdd = new JButton("+ Thêm căn hộ");
        ThemeManager.registerFont(btnAdd, Font.BOLD, 13f);
        btnAdd.setBackground(ThemeManager.primaryButtonBg());
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnEdit = new JButton("✎ Sửa");
        btnEdit.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnDel = new JButton("✕ Xóa");
        btnDel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnAssets = new JButton("🛋 Trang thiết bị");
        btnAssets.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnImport = new JButton("📥 Nhập Excel");
        btnImport.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnRefresh = new JButton("🔄 Làm mới");
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnAdd.addActionListener(e -> onAdd());
        btnEdit.addActionListener(e -> onEdit());
        btnDel.addActionListener(e -> onDelete());
        btnAssets.addActionListener(e -> onManageAssets());
        btnImport.addActionListener(e -> onImportExcel());
        btnRefresh.addActionListener(e -> refresh());

        actionPanel.add(btnAdd);
        actionPanel.add(btnEdit);
        actionPanel.add(btnDel);
        actionPanel.add(btnAssets);
        actionPanel.add(btnImport);
        actionPanel.add(btnRefresh);

        ResponsiveHeader topHeader = new ResponsiveHeader(lblTitle, actionPanel);
        headerPanel.add(topHeader);
        headerPanel.add(Box.createVerticalStrut(ThemeManager.scale(6)));

        // ROW 2: Bộ lọc + Nút chuyển chế độ xem
        WrapPanel leftFilter = new WrapPanel(FlowLayout.LEFT, 8, 6);

        leftFilter.add(new JLabel("Tòa nhà:"));
        cmbBuilding = new JComboBox<>(new String[]{"Tất cả tòa nhà"});
        cmbBuilding.setPrototypeDisplayValue("Tòa nhà mẫu (20 ký tự)");
        cmbBuilding.addActionListener(e -> applyFilter());
        leftFilter.add(cmbBuilding);

        leftFilter.add(new JLabel("Tầng:"));
        cmbFloor = new JComboBox<>(new String[]{"Tất cả", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10"});
        cmbFloor.addActionListener(e -> applyFilter());
        leftFilter.add(cmbFloor);

        leftFilter.add(new JLabel("Trạng thái:"));
        cmbStatus = new JComboBox<>(new String[]{"Tất cả", "Trống", "Đang thuê", "Bảo trì"});
        cmbStatus.addActionListener(e -> applyFilter());
        leftFilter.add(cmbStatus);

        leftFilter.add(new JLabel("Tìm mã:"));
        txtSearch = new JTextField(10);
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
        });
        leftFilter.add(txtSearch);

        WrapPanel rightToggle = new WrapPanel(FlowLayout.RIGHT, 4, 4);
        ButtonGroup viewGroup = new ButtonGroup();
        btnGrid  = new JToggleButton("⊞ Lưới thẻ", true);
        btnTable = new JToggleButton("☰ Danh sách bảng", false);
        viewGroup.add(btnGrid);
        viewGroup.add(btnTable);
        btnGrid.addActionListener(e -> showGrid());
        btnTable.addActionListener(e -> showTable());
        rightToggle.add(btnGrid);
        rightToggle.add(btnTable);

        ResponsiveHeader filterBar = new ResponsiveHeader(leftFilter, rightToggle);
        headerPanel.add(filterBar);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void initGrid() {
        gridPanel = new WrapPanel(FlowLayout.LEFT, 12, 12);
        gridPanel.setOpaque(true);
        gridScroll = new JScrollPane(gridPanel);
        gridScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        gridScroll.getVerticalScrollBar().setUnitIncrement(18);
        gridScroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                gridPanel.revalidate();
            }
        });
        contentPanel.add(gridScroll, "GRID");
    }

    private void initTable() {
        String[] cols = {"Mã căn hộ", "Tòa nhà", "Loại", "Tầng", "Diện tích (m²)", "Giá thuê", "Tối đa người", "Trạng thái", "Ghi chú"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        TableStyler.styleTable(table);

        TableStyler.configureColumns(table, 40, 110,
                TableStyler.ColumnSpec.center(80, 90, 115),
                TableStyler.ColumnSpec.wrap(140, 180),
                TableStyler.ColumnSpec.center(90, 110, 145),
                TableStyler.ColumnSpec.center(55, 65, 85),
                TableStyler.ColumnSpec.center(95, 110, 135),
                TableStyler.ColumnSpec.right(105, 120, 155),
                TableStyler.ColumnSpec.center(95, 105, 130),
                TableStyler.ColumnSpec.custom(95, 110, 140, new StatusBadgeRenderer()),
                TableStyler.ColumnSpec.wrap(160, 220)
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
        JMenuItem itemEdit = new JMenuItem("✎ Sửa căn hộ");
        JMenuItem itemAssets = new JMenuItem("🛋 Quản lý trang thiết bị");
        JMenuItem itemDel = new JMenuItem("✕ Xóa căn hộ");
        itemEdit.addActionListener(e -> onEdit());
        itemAssets.addActionListener(e -> onManageAssets());
        itemDel.addActionListener(e -> onDelete());
        popupMenu.add(itemEdit);
        popupMenu.add(itemAssets);
        popupMenu.add(itemDel);

        table.setComponentPopupMenu(popupMenu);
        contentPanel.add(new JScrollPane(table), "TABLE");
    }

    private void showGrid() {
        ((CardLayout) contentPanel.getLayout()).show(contentPanel, "GRID");
        gridPanel.revalidate();
    }

    private void showTable() {
        ((CardLayout) contentPanel.getLayout()).show(contentPanel, "TABLE");
    }

    public void refresh() {
        String prevBuildingSel = (String) cmbBuilding.getSelectedItem();
        allBuildings = buildingService.getAllBuildings();
        cmbBuilding.removeAllItems();
        cmbBuilding.addItem("Tất cả tòa nhà");
        if (allBuildings != null) {
            for (Building b : allBuildings) {
                cmbBuilding.addItem(b.getName());
            }
        }
        if (prevBuildingSel != null) {
            cmbBuilding.setSelectedItem(prevBuildingSel);
        }

        allRooms = service.getAllRooms();
        applyFilter();
    }

    private void applyFilter() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        String buildingSel = (String) cmbBuilding.getSelectedItem();
        String floorSel = (String) cmbFloor.getSelectedItem();
        String statusSel = (String) cmbStatus.getSelectedItem();

        List<Room> filtered = allRooms == null ? List.of() : allRooms.stream().filter(r -> {
            boolean matchKw = keyword.isEmpty() || r.getRoomNumber().toLowerCase().contains(keyword);
            boolean matchBuilding = buildingSel == null || "Tất cả tòa nhà".equals(buildingSel)
                    || (r.getBuildingName() != null && r.getBuildingName().equals(buildingSel));
            boolean matchFloor = "Tất cả".equals(floorSel) || String.valueOf(r.getFloor()).equals(floorSel);
            boolean matchStatus = "Tất cả".equals(statusSel) || r.getStatusLabel().equals(statusSel);
            return matchKw && matchBuilding && matchFloor && matchStatus;
        }).toList();

        // Update grid
        gridPanel.removeAll();
        currentCards.clear();
        Integer selectedId = selectedGridRoom != null ? selectedGridRoom.getId() : null;
        selectedGridRoom = null;

        for (Room r : filtered) {
            RoomCard card = new RoomCard(r);
            if (selectedId != null && selectedId == r.getId()) {
                card.setSelected(true);
                selectedGridRoom = r;
            }
            card.setOnSelect(() -> selectCard(card));
            card.setOnDoubleClick(() -> editRoom(r));

            JPopupMenu cardPopup = new JPopupMenu();
            JMenuItem mEdit = new JMenuItem("✎ Sửa căn " + r.getRoomNumber());
            JMenuItem mAssets = new JMenuItem("🛋 Thiết bị căn " + r.getRoomNumber());
            JMenuItem mDel = new JMenuItem("✕ Xóa căn " + r.getRoomNumber());
            mEdit.addActionListener(e -> editRoom(r));
            mAssets.addActionListener(e -> {
                RoomAssetDialog dlg = new RoomAssetDialog(getParentFrame(), r);
                dlg.setVisible(true);
            });
            mDel.addActionListener(e -> deleteRoomDirect(r));
            cardPopup.add(mEdit);
            cardPopup.add(mAssets);
            cardPopup.add(mDel);
            card.setComponentPopupMenu(cardPopup);

            currentCards.add(card);
            gridPanel.add(card);
        }
        gridPanel.revalidate();
        gridPanel.repaint();

        // Update table
        tableModel.setRowCount(0);
        for (Room r : filtered) {
            tableModel.addRow(new Object[]{
                    r.getRoomNumber(),
                    r.getBuildingName() != null ? r.getBuildingName() : "--",
                    r.getRoomTypeLabel(),
                    r.getFloor(),
                    r.getAreaSqm(),
                    CurrencyUtils.format(r.getBasePrice()),
                    r.getMaxOccupants(),
                    r.getStatusLabel(),
                    r.getNote()
            });
        }
        SwingUtilities.invokeLater(() -> TableStyler.adjustRowHeights(table, 40, 110));
    }

    private void selectCard(RoomCard target) {
        selectedGridRoom = target.getRoom();
        for (RoomCard c : currentCards) {
            c.setSelected(c == target);
        }
    }

    private Room getSelectedRoom() {
        if (btnTable.isSelected()) {
            int row = table.getSelectedRow();
            if (row < 0) return null;
            int modelRow = table.convertRowIndexToModel(row);
            if (allRooms == null || modelRow >= tableModel.getRowCount()) return null;
            String roomNum = (String) tableModel.getValueAt(modelRow, 0);
            return allRooms.stream().filter(r -> r.getRoomNumber().equals(roomNum)).findFirst().orElse(null);
        } else {
            return selectedGridRoom;
        }
    }

    private void onAdd() {
        RoomDialog dlg = new RoomDialog(getParentFrame(), "Thêm Căn hộ / Phòng Mới", null);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                service.addRoom(dlg.getResult());
                DialogUtils.showSuccess(this, "Thêm căn hộ thành công!");
                refresh();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    private void onEdit() {
        Room selected = getSelectedRoom();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn một căn hộ (nhấp vào thẻ hoặc dòng trong bảng) để sửa.");
            return;
        }
        editRoom(selected);
    }

    private void editRoom(Room room) {
        RoomDialog dlg = new RoomDialog(getParentFrame(), "Sửa Căn hộ " + room.getRoomNumber(), room);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                service.updateRoom(dlg.getResult());
                DialogUtils.showSuccess(this, "Cập nhật căn hộ thành công!");
                refresh();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    private void onManageAssets() {
        Room selected = getSelectedRoom();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn một căn hộ để quản lý trang thiết bị.");
            return;
        }
        RoomAssetDialog dlg = new RoomAssetDialog(getParentFrame(), selected);
        dlg.setVisible(true);
    }

    private void onImportExcel() {
        ExcelImportDialog dlg = new ExcelImportDialog(
                getParentFrame(),
                ExcelImportDialog.TargetType.ROOMS,
                this::refresh
        );
        dlg.setVisible(true);
    }

    private void onDelete() {
        Room selected = getSelectedRoom();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn căn hộ cần xóa.");
            return;
        }
        deleteRoomDirect(selected);
    }

    private void deleteRoomDirect(Room room) {
        if (!DialogUtils.confirm(this, "Xác nhận xóa căn hộ " + room.getRoomNumber() + "?")) return;
        try {
            service.deleteRoom(room.getId());
            DialogUtils.showSuccess(this, "Đã xóa căn hộ " + room.getRoomNumber());
            refresh();
        } catch (Exception ex) {
            DialogUtils.showError(this, ex.getMessage());
        }
    }

    private Frame getParentFrame() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }
}
