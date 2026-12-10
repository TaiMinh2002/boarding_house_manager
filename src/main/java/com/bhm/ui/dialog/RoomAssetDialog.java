package com.bhm.ui.dialog;

import com.bhm.model.Room;
import com.bhm.model.RoomAsset;
import com.bhm.service.RoomAssetService;
import com.bhm.ui.util.TableStyler;
import com.bhm.ui.component.ResponsiveHeader;
import com.bhm.ui.component.WrapPanel;
import com.bhm.util.DialogUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RoomAssetDialog extends JDialog {
    private final Room room;
    private final RoomAssetService service = new RoomAssetService();
    private List<RoomAsset> assetList;

    private JTable table;
    private DefaultTableModel tableModel;

    public RoomAssetDialog(Window parent, Room room) {
        super(parent, "Trang thiết bị & Nội thất - Căn hộ " + room.getRoomNumber(), ModalityType.APPLICATION_MODAL);
        this.room = room;
        initUI();
        DialogUtils.configureSizedDialog(this, parent, 700, 480, 600, 420);
        refresh();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(0, 10));
        main.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        // Top info & actions
        String info = "<html><b style='font-size:14px;'>🛋 Danh sách thiết bị Căn hộ: " + room.getRoomNumber()
            + (room.getBuildingName() != null ? " (" + room.getBuildingName() + ")" : "") + "</b></html>";

        WrapPanel actions = new WrapPanel(FlowLayout.RIGHT, 6, 0);
        JButton btnAdd = new JButton("+ Thêm thiết bị");
        btnAdd.setBackground(new Color(37, 99, 235));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);

        JButton btnEdit = new JButton("✎ Sửa");
        JButton btnDelete = new JButton("✕ Xóa");
        JButton btnImport = new JButton("📥 Nhập Excel");
        JButton btnRefresh = new JButton("🔄 Làm mới");

        btnAdd.addActionListener(e -> onAdd());
        btnEdit.addActionListener(e -> onEdit());
        btnDelete.addActionListener(e -> onDelete());
        btnImport.addActionListener(e -> onImportExcel());
        btnRefresh.addActionListener(e -> refresh());

        actions.add(btnAdd);
        actions.add(btnEdit);
        actions.add(btnDelete);
        actions.add(btnImport);
        actions.add(btnRefresh);
        ResponsiveHeader top = new ResponsiveHeader(new JLabel(info), actions);

        main.add(top, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Tên thiết bị / Nội thất", "Số lượng", "Tình trạng", "Ghi chú"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowHeight(38);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableStyler.styleTable(table);

        table.getColumnModel().getColumn(0).setCellRenderer(new TableStyler.CenterCellRenderer());
        table.getColumnModel().getColumn(1).setCellRenderer(new TableStyler.WordWrapCellRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(new TableStyler.CenterCellRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(new TableStyler.CenterCellRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new TableStyler.WordWrapCellRenderer());

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(65);
        table.getColumnModel().getColumn(1).setPreferredWidth(210);
        table.getColumnModel().getColumn(2).setPreferredWidth(75);
        table.getColumnModel().getColumn(2).setMaxWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(95);
        table.getColumnModel().getColumn(4).setPreferredWidth(220);
        FontMetrics headerMetrics = table.getTableHeader().getFontMetrics(table.getTableHeader().getFont());
        for (int i = 0; i < table.getColumnCount(); i++) {
            javax.swing.table.TableColumn column = table.getColumnModel().getColumn(i);
            int minimum = headerMetrics.stringWidth(table.getColumnName(i)) + 12;
            column.setMaxWidth(Math.max(column.getMaxWidth(), minimum));
            column.setMinWidth(minimum);
            column.setPreferredWidth(Math.max(column.getPreferredWidth(), minimum));
        }

        main.add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom close button
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnClose = new JButton("Đóng");
        btnClose.addActionListener(e -> dispose());
        bottom.add(btnClose);
        main.add(bottom, BorderLayout.SOUTH);

        add(main);
    }

    private void refresh() {
        assetList = service.getAssetsByRoomId(room.getId());
        tableModel.setRowCount(0);
        if (assetList != null) {
            for (RoomAsset a : assetList) {
                tableModel.addRow(new Object[]{
                    a.getId(),
                    a.getAssetName(),
                    a.getQuantity(),
                    a.getCondition().getLabel(),
                    a.getNote()
                });
            }
        }
        SwingUtilities.invokeLater(() -> TableStyler.adjustRowHeights(table, 38, 90));
    }

    private RoomAsset getSelectedAsset() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int modelRow = table.convertRowIndexToModel(row);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        return assetList.stream().filter(a -> a.getId() == id).findFirst().orElse(null);
    }

    private void onAdd() {
        AssetEditDialog dlg = new AssetEditDialog(this, "Thêm thiết bị mới", null);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                RoomAsset a = dlg.getResult();
                a.setRoomId(room.getId());
                service.addAsset(a);
                refresh();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    private void onEdit() {
        RoomAsset selected = getSelectedAsset();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn thiết bị cần sửa.");
            return;
        }
        AssetEditDialog dlg = new AssetEditDialog(this, "Sửa thiết bị", selected);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                RoomAsset a = dlg.getResult();
                a.setId(selected.getId());
                a.setRoomId(room.getId());
                service.updateAsset(a);
                refresh();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    private void onDelete() {
        RoomAsset selected = getSelectedAsset();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn thiết bị cần xóa.");
            return;
        }
        if (!DialogUtils.confirm(this, "Xác nhận xóa thiết bị \"" + selected.getAssetName() + "\"?")) return;
        service.deleteAsset(selected.getId());
        refresh();
    }

    private void onImportExcel() {
        ExcelImportDialog dlg = new ExcelImportDialog(
            this,
            ExcelImportDialog.TargetType.ASSETS,
            room.getId(),
            this::refresh
        );
        dlg.setVisible(true);
    }

    private static class AssetEditDialog extends JDialog {
        private boolean confirmed = false;
        private RoomAsset result;

        private final JComboBox<String> cmbAssetName = new JComboBox<>(new String[]{
            "Điều hòa nhiệt độ", "Tủ lạnh", "Bình nóng lạnh", "Giường ngủ", "Tủ quần áo",
            "Bàn ghế làm việc", "Máy giặt", "Bếp từ âm", "Lò vi sóng", "Tivi Smart",
            "Khóa vân tay / thẻ từ", "Quạt trần", "Bàn ăn 4 ghế", "Sofa & Bàn trà"
        });
        private final JSpinner spnQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        private final JComboBox<String> cmbCondition = new JComboBox<>(new String[]{"Tốt", "Khá", "Cần sửa", "Hỏng"});
        private final JTextField txtNote = new JTextField(20);

        public AssetEditDialog(Window parent, String title, RoomAsset edit) {
            super(parent, title, ModalityType.APPLICATION_MODAL);
            cmbAssetName.setEditable(true);
            JPanel p = new JPanel(new MigLayout("insets 16, gap 10", "[140][grow]", "[]"));
            p.add(new JLabel("Tên thiết bị: *"), "right");
            p.add(cmbAssetName, "growx, wrap");
            p.add(new JLabel("Số lượng: *"), "right");
            p.add(spnQuantity, "growx, wrap");
            p.add(new JLabel("Tình trạng:"), "right");
            p.add(cmbCondition, "growx, wrap");
            p.add(new JLabel("Ghi chú:"), "right");
            p.add(txtNote, "growx, wrap");

            if (edit != null) {
                cmbAssetName.setSelectedItem(edit.getAssetName());
                spnQuantity.setValue(Math.max(1, edit.getQuantity()));
                cmbCondition.setSelectedItem(edit.getCondition().getLabel());
                txtNote.setText(edit.getNote());
            }

            JButton btnOk = new JButton("Lưu");
            JButton btnCancel = new JButton("Hủy");
            btnOk.addActionListener(e -> {
                String name = (String) cmbAssetName.getSelectedItem();
                if (name == null || name.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Vui lòng nhập hoặc chọn tên thiết bị.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                result = new RoomAsset();
                result.setAssetName(name.trim());
                result.setQuantity((int) spnQuantity.getValue());
                result.setCondition(RoomAsset.Condition.fromLabel((String) cmbCondition.getSelectedItem()));
                result.setNote(txtNote.getText().trim());
                confirmed = true;
                dispose();
            });
            btnCancel.addActionListener(e -> dispose());

            JPanel bp = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            bp.add(btnOk); bp.add(btnCancel);

            setLayout(new BorderLayout());
            add(p, BorderLayout.CENTER);
            add(bp, BorderLayout.SOUTH);
            pack();
            setLocationRelativeTo(parent);
        }

        public boolean isConfirmed() { return confirmed; }
        public RoomAsset getResult() { return result; }
    }
}
