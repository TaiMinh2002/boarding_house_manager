package com.bhm.ui.dialog;

import com.bhm.config.ThemeManager;
import com.bhm.model.Building;
import com.bhm.ui.component.CurrencyField;
import com.bhm.ui.component.WrapPanel;
import com.bhm.util.DialogUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class BuildingDialog extends JDialog {
    private boolean confirmed = false;
    private Building result;
    private final Building editBuilding;

    private final JTextField txtName        = new JTextField(22);
    private final JTextArea  txtAddress     = new JTextArea(2, 22);
    private final JSpinner   spnFloors      = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final JTextArea  txtDescription = new JTextArea(3, 22);

    private final JCheckBox  chkAutoGenerate  = new JCheckBox("⚡ Tự động tạo danh sách căn hộ cho tòa nhà", true);
    private final JSpinner   spnRoomsPerFloor = new JSpinner(new SpinnerNumberModel(4, 1, 50, 1));
    private final JTextField txtPrefix        = new JTextField(6);
    private final JComboBox<String> cmbRoomType = new JComboBox<>(new String[]{
            "Studio", "1 Phòng ngủ", "2 Phòng ngủ", "Duplex"
    });
    private final CurrencyField txtBasePrice  = new CurrencyField(12);
    private final JTextField txtArea          = new JTextField("25.0", 6);
    private final JLabel     lblPreview       = new JLabel();
    private JPanel genPanel;

    public BuildingDialog(Frame parent, String title, Building editBuilding) {
        super(parent, title, true);
        this.editBuilding = editBuilding;
        initUI();
        if (editBuilding != null) {
            fillForm(editBuilding);
        } else {
            txtBasePrice.setValue(3500000L);
            updatePreview();
        }
        DialogUtils.configureResponsiveDialog(this, parent, 460, editBuilding == null ? 460 : 340);
    }

    private void initUI() {
        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);

        JPanel content = new JPanel(new MigLayout("insets 16 20 16 20, gap 8, fillx, wrap 2", "[right, pref!][grow, fill]", "[]"));

        JLabel lblSec1 = new JLabel("🏢 Thông tin tòa nhà");
        ThemeManager.registerFont(lblSec1, Font.BOLD, 13.5f);
        lblSec1.setForeground(ThemeManager.accentBlue());
        content.add(lblSec1, "span 2, alignx left");

        content.add(new JLabel("Tên tòa nhà: *"));
        content.add(txtName, "wmin 140, growx");

        content.add(new JLabel("Địa chỉ:"), "top");
        content.add(new JScrollPane(txtAddress), "wmin 140, growx");

        content.add(new JLabel("Số tầng: *"));
        content.add(spnFloors, "w 100!");

        content.add(new JLabel("Mô tả / Tiện ích:"), "top");
        content.add(new JScrollPane(txtDescription), "wmin 140, growx");

        if (editBuilding == null) {
            content.add(new JSeparator(), "span 2, growx, gaptop 6, gapbottom 4");

            ThemeManager.registerFont(chkAutoGenerate, Font.BOLD, 12.5f);
            chkAutoGenerate.setForeground(ThemeManager.accentGreen());
            chkAutoGenerate.addActionListener(e -> setGenFieldsEnabled(chkAutoGenerate.isSelected()));
            content.add(chkAutoGenerate, "span 2, alignx left");

            genPanel = new JPanel(new MigLayout("insets 10, gap 8, fillx, wrap 2", "[right, pref!][grow, fill]", "[]"));
            genPanel.setBorder(BorderFactory.createLineBorder(ThemeManager.cardBorderColor(), 1, true));

            genPanel.add(new JLabel("Số căn mỗi tầng: *"));
            WrapPanel roomGenRow = new WrapPanel(FlowLayout.LEFT, 8, 2);
            spnRoomsPerFloor.setPreferredSize(new Dimension(ThemeManager.scale(80), spnRoomsPerFloor.getPreferredSize().height));
            roomGenRow.add(spnRoomsPerFloor);
            roomGenRow.add(new JLabel("Tiền tố căn:"));
            txtPrefix.setToolTipText("Ví dụ: A, B, P. hoặc để trống (khi để trống sẽ đánh số 101, 102...)");
            roomGenRow.add(txtPrefix);
            genPanel.add(roomGenRow, "wmin 0, growx");

            genPanel.add(new JLabel("Loại căn hộ:"));
            genPanel.add(cmbRoomType, "wmin 130, growx");

            genPanel.add(new JLabel("Giá thuê mặc định: *"));
            genPanel.add(txtBasePrice, "wmin 130, growx");

            genPanel.add(new JLabel("Diện tích TB (m²):"));
            genPanel.add(txtArea, "w 100!");

            ThemeManager.registerFont(lblPreview, Font.PLAIN, 12f);
            lblPreview.setForeground(ThemeManager.accentBlue());
            genPanel.add(lblPreview, "span 2, wmin 0, growx, gaptop 4");

            content.add(genPanel, "span 2, wmin 0, growx");

            spnFloors.addChangeListener(e -> updatePreview());
            spnRoomsPerFloor.addChangeListener(e -> updatePreview());
            txtPrefix.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { updatePreview(); }
                public void removeUpdate(DocumentEvent e) { updatePreview(); }
                public void changedUpdate(DocumentEvent e) { updatePreview(); }
            });
        }

        JButton btnOk = new JButton("Lưu");
        ThemeManager.registerFont(btnOk, Font.BOLD, 13f);
        btnOk.setBackground(ThemeManager.primaryButtonBg());
        btnOk.setForeground(Color.WHITE);

        JButton btnCancel = new JButton("Hủy");
        btnOk.addActionListener(e -> onOk());
        btnCancel.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.add(btnOk);
        btnPanel.add(btnCancel);

        setLayout(new BorderLayout());
        add(DialogUtils.wrapScrollable(content), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void setGenFieldsEnabled(boolean enabled) {
        if (genPanel == null) return;
        spnRoomsPerFloor.setEnabled(enabled);
        txtPrefix.setEnabled(enabled);
        cmbRoomType.setEnabled(enabled);
        txtBasePrice.setEnabled(enabled);
        txtArea.setEnabled(enabled);
        lblPreview.setEnabled(enabled);
    }

    private void updatePreview() {
        int floors = (int) spnFloors.getValue();
        int roomsPerFloor = (int) spnRoomsPerFloor.getValue();
        int total = floors * roomsPerFloor;
        String pfx = txtPrefix.getText().trim();
        String first = pfx.isEmpty() ? "101" : pfx + "101";
        String last = pfx.isEmpty()
                ? String.format("%d%02d", floors, roomsPerFloor)
                : String.format("%s%d%02d", pfx, floors, roomsPerFloor);

        lblPreview.setText(String.format(
                "<html>👉 Sẽ tạo: <b>%d căn hộ</b> (%d tầng × %d căn/tầng, từ <b>%s</b> đến <b>%s</b>)</html>",
                total, floors, roomsPerFloor, first, last
        ));
    }

    private void fillForm(Building b) {
        txtName.setText(b.getName());
        txtAddress.setText(b.getAddress());
        spnFloors.setValue(Math.max(1, b.getFloors()));
        txtDescription.setText(b.getDescription());
    }

    private void onOk() {
        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên tòa nhà.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (editBuilding == null && chkAutoGenerate.isSelected()) {
            if (txtBasePrice.getValue() <= 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập giá thuê mặc định lớn hơn 0.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                double a = Double.parseDouble(txtArea.getText().trim());
                if (a <= 0) throw new NumberFormatException();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Diện tích trung bình không hợp lệ (phải là số > 0).", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        result = new Building();
        if (editBuilding != null) result.setId(editBuilding.getId());
        result.setName(name);
        result.setAddress(txtAddress.getText().trim());
        result.setFloors((int) spnFloors.getValue());
        result.setDescription(txtDescription.getText().trim());
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }
    public Building getResult() { return result; }

    public boolean isAutoGenerateRooms() { return editBuilding == null && chkAutoGenerate.isSelected(); }
    public int getRoomsPerFloor() { return (int) spnRoomsPerFloor.getValue(); }
    public String getRoomPrefix() { return txtPrefix.getText().trim(); }
    public String getDefaultRoomType() { return (String) cmbRoomType.getSelectedItem(); }
    public long getDefaultBasePrice() { return txtBasePrice.getValue(); }
    public double getDefaultArea() {
        try {
            return Double.parseDouble(txtArea.getText().trim());
        } catch (Exception e) {
            return 25.0;
        }
    }
}
