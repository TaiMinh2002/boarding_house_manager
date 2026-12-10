package com.bhm.ui.dialog;

import com.bhm.config.ThemeManager;
import com.bhm.model.Building;
import com.bhm.model.Room;
import com.bhm.service.BuildingService;
import com.bhm.ui.component.CurrencyField;
import com.bhm.util.DialogUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class RoomDialog extends JDialog {
    private boolean confirmed = false;
    private Room result;

    private final BuildingService buildingService = new BuildingService();

    private final JComboBox<BuildingItem> cmbBuilding = new JComboBox<>();
    private final JTextField txtRoomNumber = new JTextField(12);
    private final JComboBox<String> cmbRoomType = new JComboBox<>(new String[]{
            "Studio", "1 Phòng ngủ", "2 Phòng ngủ", "Duplex", "Penthouse"
    });
    private final JSpinner   spnFloor      = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
    private final JTextField txtArea       = new JTextField(10);
    private final CurrencyField txtBasePrice = new CurrencyField(12);
    private final JSpinner   spnMaxOccupants = new JSpinner(new SpinnerNumberModel(2, 1, 20, 1));
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Trống", "Đang thuê", "Bảo trì"});
    private final JTextArea  txtNote       = new JTextArea(3, 20);

    private Room editRoom;

    public static class BuildingItem {
        private final Integer id;
        private final String name;

        public BuildingItem(Integer id, String name) {
            this.id = id;
            this.name = name;
        }

        public Integer getId() { return id; }
        public String getName() { return name; }

        @Override
        public String toString() { return name; }
    }

    public RoomDialog(Frame parent, String title, Room editRoom) {
        super(parent, title, true);
        this.editRoom = editRoom;
        loadBuildings();
        initUI();
        if (editRoom != null) fillForm(editRoom);
        DialogUtils.configureResponsiveDialog(this, parent, 440, 410);
    }

    private void loadBuildings() {
        cmbBuilding.setPrototypeDisplayValue(new BuildingItem(null, "-- Tòa nhà mẫu (20 ký tự) --"));
        cmbBuilding.addItem(new BuildingItem(null, "-- Không chọn tòa nhà --"));
        List<Building> list = buildingService.getAllBuildings();
        for (Building b : list) {
            cmbBuilding.addItem(new BuildingItem(b.getId(), b.getName()));
        }
    }

    private void initUI() {
        txtNote.setLineWrap(true);
        txtNote.setWrapStyleWord(true);

        JPanel content = new JPanel(new MigLayout("insets 18, gap 10, fillx, wrap 2", "[right, pref!][grow, fill]", "[]"));

        content.add(new JLabel("Tòa nhà:"));
        content.add(cmbBuilding, "wmin 140, growx");

        content.add(new JLabel("Mã căn hộ: *"));
        content.add(txtRoomNumber, "wmin 140, growx");

        content.add(new JLabel("Loại căn hộ:"));
        content.add(cmbRoomType, "wmin 140, growx");

        content.add(new JLabel("Tầng: *"));
        content.add(spnFloor, "wmin 100, growx");

        content.add(new JLabel("Diện tích (m²):"));
        content.add(txtArea, "wmin 140, growx");

        content.add(new JLabel("Giá thuê (đ): *"));
        content.add(txtBasePrice, "wmin 140, growx");

        content.add(new JLabel("Số người tối đa:"));
        content.add(spnMaxOccupants, "wmin 100, growx");

        content.add(new JLabel("Trạng thái:"));
        content.add(cmbStatus, "wmin 140, growx");

        content.add(new JLabel("Ghi chú:"), "top");
        content.add(new JScrollPane(txtNote), "wmin 140, growx");

        if (editRoom != null) {
            JButton btnManageAssets = new JButton("🛋 Quản lý Trang thiết bị của căn hộ này");
            btnManageAssets.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnManageAssets.addActionListener(e -> {
                RoomAssetDialog assetDlg = new RoomAssetDialog(this, editRoom);
                assetDlg.setVisible(true);
            });
            content.add(new JLabel(""));
            content.add(btnManageAssets, "wmin 140, growx");
        }

        JButton btnOk = new JButton("Lưu");
        btnOk.setBackground(ThemeManager.primaryButtonBg());
        btnOk.setForeground(Color.WHITE);
        JButton btnCancel = new JButton("Hủy");
        btnOk.addActionListener(e -> onOk());
        btnCancel.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        btnPanel.add(btnOk);
        btnPanel.add(btnCancel);

        setLayout(new BorderLayout());
        add(DialogUtils.wrapScrollable(content), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void fillForm(Room r) {
        if (r.getBuildingId() != null) {
            for (int i = 0; i < cmbBuilding.getItemCount(); i++) {
                BuildingItem item = cmbBuilding.getItemAt(i);
                if (item.getId() != null && item.getId().equals(r.getBuildingId())) {
                    cmbBuilding.setSelectedIndex(i);
                    break;
                }
            }
        }
        txtRoomNumber.setText(r.getRoomNumber());
        cmbRoomType.setSelectedItem(r.getRoomTypeLabel());
        spnFloor.setValue(r.getFloor());
        txtArea.setText(String.valueOf(r.getAreaSqm()));
        txtBasePrice.setValue(r.getBasePrice());
        spnMaxOccupants.setValue(r.getMaxOccupants());
        cmbStatus.setSelectedItem(r.getStatusLabel());
        txtNote.setText(r.getNote());
    }

    private void onOk() {
        try {
            String roomNum = txtRoomNumber.getText().trim();
            if (roomNum.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập mã căn hộ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int floor = (int) spnFloor.getValue();
            double area = txtArea.getText().trim().isEmpty() ? 0 : Double.parseDouble(txtArea.getText().trim());
            long price = txtBasePrice.getValue();
            if (price <= 0) {
                JOptionPane.showMessageDialog(this, "Giá thuê phải lớn hơn 0.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int maxOcc = (int) spnMaxOccupants.getValue();
            Room.Status status = Room.fromStatusLabel((String) cmbStatus.getSelectedItem());

            BuildingItem selBuilding = (BuildingItem) cmbBuilding.getSelectedItem();
            Integer bId = selBuilding != null ? selBuilding.getId() : null;
            String roomType = Room.toRoomTypeCode((String) cmbRoomType.getSelectedItem());

            result = new Room();
            if (editRoom != null) result.setId(editRoom.getId());
            result.setBuildingId(bId);
            result.setRoomNumber(roomNum);
            result.setRoomType(roomType);
            result.setFloor(floor);
            result.setAreaSqm(area);
            result.setBasePrice(price);
            result.setMaxOccupants(maxOcc);
            result.setStatus(status);
            result.setNote(txtNote.getText().trim());
            confirmed = true;
            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Dữ liệu nhập không hợp lệ: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public Room getResult() { return result; }
}
