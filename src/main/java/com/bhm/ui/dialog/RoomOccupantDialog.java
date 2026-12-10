package com.bhm.ui.dialog;

import com.bhm.config.ThemeManager;
import com.bhm.model.ContractViewDTO;
import com.bhm.model.RoomOccupant;
import com.bhm.service.RoomOccupantService;
import com.bhm.ui.component.ResponsiveHeader;
import com.bhm.ui.component.WrapPanel;
import com.bhm.ui.util.TableStyler;
import com.bhm.util.DateUtils;
import com.bhm.util.DialogUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RoomOccupantDialog extends JDialog {
    private final ContractViewDTO contract;
    private final RoomOccupantService service = new RoomOccupantService();
    private List<RoomOccupant> occupantList;

    private JTable table;
    private DefaultTableModel tableModel;

    public RoomOccupantDialog(Window parent, ContractViewDTO contract) {
        super(parent, "Danh sách Cư dân ở ghép - HĐ #" + contract.getContractId(), ModalityType.APPLICATION_MODAL);
        this.contract = contract;
        initUI();
        refresh();
        DialogUtils.configureSizedDialog(this, parent, 900, 520, 540, 360);
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(0, ThemeManager.scale(10)));
        ThemeManager.registerPadding(main, 14, 16, 14, 16);

        String info = "👥 Căn hộ: " + contract.getRoomNumber()
                + " | Khách đại diện: " + contract.getTenantName()
                + " (HĐ #" + contract.getContractId() + ")";
        JLabel lblTitle = new JLabel(info);
        ThemeManager.registerFont(lblTitle, Font.BOLD, 16f);

        WrapPanel actions = new WrapPanel(FlowLayout.RIGHT, 6, 4);
        JButton btnAdd = new JButton("+ Thêm người ở ghép");
        btnAdd.setBackground(ThemeManager.primaryButtonBg());
        btnAdd.setForeground(Color.WHITE);
        ThemeManager.registerFont(btnAdd, Font.BOLD, 12.5f);
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));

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

        ResponsiveHeader topHeader = new ResponsiveHeader(lblTitle, actions);
        main.add(topHeader, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Họ và tên", "CCCD / CMND", "Điện thoại", "Quan hệ", "Biển số xe", "Ngày thêm"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableStyler.styleTable(table);

        TableStyler.configureColumns(table, 38, 120,
                TableStyler.ColumnSpec.center(50, 60, 80),
                TableStyler.ColumnSpec.wrap(145, 180),
                TableStyler.ColumnSpec.center(110, 120, 145),
                TableStyler.ColumnSpec.center(100, 110, 135),
                TableStyler.ColumnSpec.center(95, 110, 145),
                TableStyler.ColumnSpec.center(95, 105, 130),
                TableStyler.ColumnSpec.center(95, 105, 125)
        );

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
        occupantList = service.getOccupantsByContractId(contract.getContractId());
        tableModel.setRowCount(0);
        if (occupantList != null) {
            for (RoomOccupant o : occupantList) {
                tableModel.addRow(new Object[]{
                        o.getId(),
                        o.getFullName(),
                        o.getCccd(),
                        o.getPhone(),
                        o.getRelationship(),
                        o.getLicensePlate(),
                        DateUtils.formatDisplay(o.getCreatedAt())
                });
            }
        }
        SwingUtilities.invokeLater(() -> TableStyler.adjustRowHeights(table, 38, 120));
    }

    private RoomOccupant getSelectedOccupant() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int modelRow = table.convertRowIndexToModel(row);
        if (modelRow >= tableModel.getRowCount()) return null;
        int id = (int) tableModel.getValueAt(modelRow, 0);
        return occupantList.stream().filter(o -> o.getId() == id).findFirst().orElse(null);
    }

    private void onAdd() {
        OccupantEditDialog dlg = new OccupantEditDialog(this, "Thêm người ở ghép", null);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                RoomOccupant o = dlg.getResult();
                o.setContractId(contract.getContractId());
                service.addOccupant(o);
                refresh();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    private void onEdit() {
        RoomOccupant selected = getSelectedOccupant();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn người cần sửa trong bảng.");
            return;
        }
        OccupantEditDialog dlg = new OccupantEditDialog(this, "Sửa thông tin người ở ghép", selected);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                RoomOccupant o = dlg.getResult();
                o.setId(selected.getId());
                o.setContractId(contract.getContractId());
                service.updateOccupant(o);
                refresh();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    private void onDelete() {
        RoomOccupant selected = getSelectedOccupant();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn người cần xóa trong bảng.");
            return;
        }
        if (!DialogUtils.confirm(this, "Xác nhận xóa người ở ghép \"" + selected.getFullName() + "\"?")) return;
        service.deleteOccupant(selected.getId());
        refresh();
    }

    private void onImportExcel() {
        ExcelImportDialog dlg = new ExcelImportDialog(
                this,
                ExcelImportDialog.TargetType.OCCUPANTS,
                contract.getContractId(),
                this::refresh
        );
        dlg.setVisible(true);
    }

    private static class OccupantEditDialog extends JDialog {
        private boolean confirmed = false;
        private RoomOccupant result;

        private final JTextField txtFullName = new JTextField(20);
        private final JTextField txtCccd = new JTextField(15);
        private final JTextField txtPhone = new JTextField(15);
        private final JComboBox<String> cmbRelationship = new JComboBox<>(new String[]{
                "Bạn ở ghép", "Vợ/Chồng", "Con", "Bố/Mẹ", "Anh/Chị/Em", "Đồng nghiệp", "Khác"
        });
        private final JTextField txtLicensePlate = new JTextField(15);

        public OccupantEditDialog(Window parent, String title, RoomOccupant edit) {
            super(parent, title, ModalityType.APPLICATION_MODAL);
            cmbRelationship.setEditable(true);

            JPanel p = new JPanel(new MigLayout("insets 16, gap 10, fillx, wrap 2", "[right, pref!][grow, fill]", "[]"));
            p.add(new JLabel("Họ và tên: *"));
            p.add(txtFullName, "wmin 140, growx");
            p.add(new JLabel("CCCD / CMND:"));
            p.add(txtCccd, "wmin 140, growx");
            p.add(new JLabel("Số điện thoại:"));
            p.add(txtPhone, "wmin 140, growx");
            p.add(new JLabel("Mối quan hệ:"));
            p.add(cmbRelationship, "wmin 140, growx");
            p.add(new JLabel("Biển số xe:"));
            p.add(txtLicensePlate, "wmin 140, growx");

            if (edit != null) {
                txtFullName.setText(edit.getFullName());
                txtCccd.setText(edit.getCccd());
                txtPhone.setText(edit.getPhone());
                cmbRelationship.setSelectedItem(edit.getRelationship());
                txtLicensePlate.setText(edit.getLicensePlate());
            }

            JButton btnOk = new JButton("Lưu");
            btnOk.setBackground(ThemeManager.primaryButtonBg());
            btnOk.setForeground(Color.WHITE);
            JButton btnCancel = new JButton("Hủy");
            btnOk.addActionListener(e -> {
                String name = txtFullName.getText().trim();
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Vui lòng nhập họ và tên.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String cccd = txtCccd.getText().trim();
                if (!cccd.isEmpty() && !cccd.matches("\\d{9}|\\d{12}")) {
                    JOptionPane.showMessageDialog(this, "CCCD/CMND phải có 9 hoặc 12 chữ số.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                result = new RoomOccupant();
                result.setFullName(name);
                result.setCccd(cccd);
                result.setPhone(txtPhone.getText().trim());
                result.setRelationship((String) cmbRelationship.getSelectedItem());
                result.setLicensePlate(txtLicensePlate.getText().trim());
                confirmed = true;
                dispose();
            });
            btnCancel.addActionListener(e -> dispose());

            JPanel bp = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
            bp.add(btnOk);
            bp.add(btnCancel);

            setLayout(new BorderLayout());
            add(DialogUtils.wrapScrollable(p), BorderLayout.CENTER);
            add(bp, BorderLayout.SOUTH);
            DialogUtils.configureResponsiveDialog(this, parent, 410, 290);
        }

        public boolean isConfirmed() { return confirmed; }
        public RoomOccupant getResult() { return result; }
    }
}
