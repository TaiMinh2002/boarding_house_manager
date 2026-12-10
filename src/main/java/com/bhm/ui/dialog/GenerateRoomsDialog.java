package com.bhm.ui.dialog;

import com.bhm.config.ThemeManager;
import com.bhm.model.Building;
import com.bhm.service.BuildingService;
import com.bhm.ui.component.CurrencyField;
import com.bhm.util.DialogUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class GenerateRoomsDialog extends JDialog {
    private final Building building;
    private final BuildingService service;
    private final Runnable onSuccess;

    private final JSpinner spnFloors = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final JSpinner spnRoomsPerFloor = new JSpinner(new SpinnerNumberModel(4, 1, 50, 1));
    private final JTextField txtPrefix = new JTextField(8);
    private final JComboBox<String> cmbRoomType = new JComboBox<>(new String[]{
            "Studio", "1 Phòng ngủ", "2 Phòng ngủ", "Duplex"
    });
    private final CurrencyField txtBasePrice = new CurrencyField(12);
    private final JTextField txtArea = new JTextField("25.0", 8);
    private final JLabel lblPreview = new JLabel();

    public GenerateRoomsDialog(Frame parent, Building building, BuildingService service, Runnable onSuccess) {
        super(parent, "⚡ Khởi tạo Căn hộ - " + building.getName(), true);
        this.building = building;
        this.service = service;
        this.onSuccess = onSuccess;

        spnFloors.setValue(Math.max(1, building.getFloors()));
        txtBasePrice.setValue(3500000L);

        initUI();
        updatePreview();
        DialogUtils.configureResponsiveDialog(this, parent, 440, 380);
    }

    private void initUI() {
        JPanel content = new JPanel(new MigLayout("insets 18 22 18 22, gap 10, fillx, wrap 2", "[right, pref!][grow, fill]", "[]"));

        JPanel headerCard = new JPanel(new MigLayout("insets 10 12 10 12, gap 4, fillx, wrap 1", "[grow, fill]", "[]"));
        headerCard.setBackground(ThemeManager.softSurface());
        headerCard.setBorder(BorderFactory.createLineBorder(ThemeManager.cardBorderColor(), 1, true));

        JLabel lblBName = new JLabel("🏢 " + building.getName());
        ThemeManager.registerFont(lblBName, Font.BOLD, 14f);

        JLabel lblSub = new JLabel("Thiết kế: " + building.getFloors() + " tầng | Hiện có: " + building.getRoomCount() + " căn hộ");
        ThemeManager.registerFont(lblSub, Font.PLAIN, 12f);
        lblSub.setForeground(ThemeManager.mutedText());

        headerCard.add(lblBName, "wmin 0");
        headerCard.add(lblSub, "wmin 0");
        content.add(headerCard, "span 2, wmin 0, growx, gapbottom 6");

        content.add(new JLabel("Số tầng tạo căn hộ: *"));
        content.add(spnFloors, "w 100!");

        content.add(new JLabel("Số căn mỗi tầng: *"));
        content.add(spnRoomsPerFloor, "w 100!");

        content.add(new JLabel("Tiền tố mã căn:"));
        txtPrefix.setToolTipText("Ví dụ: A, B, P. hoặc để trống (để trống sẽ tạo 101, 102...)");
        content.add(txtPrefix, "w 110!");

        content.add(new JLabel("Loại căn hộ:"));
        content.add(cmbRoomType, "wmin 140, growx");

        content.add(new JLabel("Giá thuê mặc định: *"));
        content.add(txtBasePrice, "wmin 140, growx");

        content.add(new JLabel("Diện tích TB (m²):"));
        content.add(txtArea, "w 100!");

        ThemeManager.registerFont(lblPreview, Font.BOLD, 12f);
        lblPreview.setForeground(ThemeManager.accentBlue());
        content.add(lblPreview, "span 2, wmin 0, growx, gaptop 6");

        spnFloors.addChangeListener(e -> updatePreview());
        spnRoomsPerFloor.addChangeListener(e -> updatePreview());
        txtPrefix.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updatePreview(); }
            public void removeUpdate(DocumentEvent e) { updatePreview(); }
            public void changedUpdate(DocumentEvent e) { updatePreview(); }
        });

        JButton btnSubmit = new JButton("⚡ Khởi tạo ngay");
        ThemeManager.registerFont(btnSubmit, Font.BOLD, 13f);
        btnSubmit.setBackground(ThemeManager.primaryButtonBg());
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnCancel = new JButton("Hủy");
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnSubmit.addActionListener(e -> onSubmit());
        btnCancel.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.add(btnSubmit);
        btnPanel.add(btnCancel);

        setLayout(new BorderLayout());
        add(DialogUtils.wrapScrollable(content), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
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

    private void onSubmit() {
        int floors = (int) spnFloors.getValue();
        int roomsPerFloor = (int) spnRoomsPerFloor.getValue();
        long price = txtBasePrice.getValue();
        if (price <= 0) {
            DialogUtils.showError(this, "Vui lòng nhập giá thuê mặc định lớn hơn 0.");
            return;
        }

        double area;
        try {
            area = Double.parseDouble(txtArea.getText().trim());
            if (area <= 0) throw new NumberFormatException();
        } catch (Exception ex) {
            DialogUtils.showError(this, "Diện tích trung bình không hợp lệ (phải là số > 0).");
            return;
        }

        String roomType = (String) cmbRoomType.getSelectedItem();
        String prefix = txtPrefix.getText().trim();

        try {
            int count = service.generateRoomsForBuilding(
                    building.getId(),
                    floors,
                    roomsPerFloor,
                    price,
                    area,
                    roomType,
                    prefix
            );
            DialogUtils.showSuccess(this, "Đã khởi tạo thành công " + count + " căn hộ cho tòa nhà \"" + building.getName() + "\"!");
            if (onSuccess != null) onSuccess.run();
            dispose();
        } catch (Exception ex) {
            DialogUtils.showError(this, ex.getMessage());
        }
    }
}
