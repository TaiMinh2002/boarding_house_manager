package com.bhm.ui.dialog;

import com.bhm.config.ThemeManager;
import com.bhm.model.UtilityReading;
import com.bhm.model.UtilityReadingViewDTO;
import com.bhm.ui.component.DateField;
import com.bhm.util.AppFormat;
import com.bhm.util.DateUtils;
import com.bhm.util.DialogUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class UtilityReadingDialog extends JDialog {
    private boolean confirmed = false;
    private UtilityReading result;

    private final JTextField txtNewElectric = new JTextField(10);
    private final JTextField txtNewWater = new JTextField(10);
    private final DateField  txtRecordedDate = new DateField(12);
    private final JLabel lblElectricDiff = new JLabel("0.0 kWh");
    private final JLabel lblWaterDiff = new JLabel("0.0 m³");

    private final UtilityReadingViewDTO dto;

    public UtilityReadingDialog(Frame parent, UtilityReadingViewDTO dto) {
        super(parent, "Chốt chỉ số điện nước - Phòng " + dto.getRoomNumber(), true);
        this.dto = dto;
        initUI();
        DialogUtils.configureResponsiveDialog(this, parent, 430, 380);
    }

    private void initUI() {
        JPanel content = new JPanel(new MigLayout("insets 18, gap 10, fillx, wrap 2", "[right, pref!][grow, fill]", "[]"));

        content.add(new JLabel("Phòng:"));
        JLabel lblRoom = new JLabel("Phòng " + dto.getRoomNumber() + " (" + dto.getTenantName() + ")");
        ThemeManager.registerFont(lblRoom, Font.BOLD, 13f);
        content.add(lblRoom, "wmin 0, growx");

        content.add(new JLabel("Kỳ chốt:"));
        content.add(new JLabel(AppFormat.formatMonth(dto.getBillingMonth()) + " (" + dto.getBillingMonth() + ")"), "wmin 0, growx");

        content.add(new JSeparator(), "span 2, growx");

        // Điện
        content.add(new JLabel("Chỉ số điện cũ:"));
        content.add(new JLabel(dto.getOldElectric() + " kWh"), "wmin 0, growx");

        content.add(new JLabel("Chỉ số điện mới: *"));
        txtNewElectric.setText(String.valueOf(dto.getNewElectric()));
        txtNewElectric.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateDiff(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateDiff(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateDiff(); }
        });
        content.add(txtNewElectric, "wmin 120, growx");

        content.add(new JLabel("Điện tiêu thụ:"));
        ThemeManager.registerFont(lblElectricDiff, Font.BOLD, 13f);
        lblElectricDiff.setForeground(ThemeManager.accentBlue());
        content.add(lblElectricDiff, "wmin 0, growx");

        content.add(new JSeparator(), "span 2, growx");

        // Nước
        content.add(new JLabel("Chỉ số nước cũ:"));
        content.add(new JLabel(dto.getOldWater() + " m³"), "wmin 0, growx");

        content.add(new JLabel("Chỉ số nước mới: *"));
        txtNewWater.setText(String.valueOf(dto.getNewWater()));
        txtNewWater.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateDiff(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateDiff(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateDiff(); }
        });
        content.add(txtNewWater, "wmin 120, growx");

        content.add(new JLabel("Nước tiêu thụ:"));
        ThemeManager.registerFont(lblWaterDiff, Font.BOLD, 13f);
        lblWaterDiff.setForeground(ThemeManager.accentGreen());
        content.add(lblWaterDiff, "wmin 0, growx");

        content.add(new JSeparator(), "span 2, growx");

        content.add(new JLabel("Ngày chốt (dd/MM/yyyy): *"));
        txtRecordedDate.setIsoDate(dto.getRecordedDate() != null && !dto.getRecordedDate().isBlank()
                ? dto.getRecordedDate() : DateUtils.today());
        content.add(txtRecordedDate, "wmin 140, growx");

        updateDiff();

        JButton btnOk = new JButton("Lưu chỉ số");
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

    private void updateDiff() {
        try {
            double newE = Double.parseDouble(txtNewElectric.getText().trim());
            double diffE = newE - dto.getOldElectric();
            lblElectricDiff.setText(String.format("%.1f kWh %s", diffE, diffE < 0 ? "(LỖI < SỐ CŨ)" : ""));
            lblElectricDiff.setForeground(diffE < 0 ? ThemeManager.accentRed() : ThemeManager.accentBlue());
        } catch (Exception ignored) {}

        try {
            double newW = Double.parseDouble(txtNewWater.getText().trim());
            double diffW = newW - dto.getOldWater();
            lblWaterDiff.setText(String.format("%.1f m³ %s", diffW, diffW < 0 ? "(LỖI < SỐ CŨ)" : ""));
            lblWaterDiff.setForeground(diffW < 0 ? ThemeManager.accentRed() : ThemeManager.accentGreen());
        } catch (Exception ignored) {}
    }

    private void onOk() {
        try {
            double newE = Double.parseDouble(txtNewElectric.getText().trim());
            double newW = Double.parseDouble(txtNewWater.getText().trim());

            if (newE < dto.getOldElectric()) {
                JOptionPane.showMessageDialog(this, "Chỉ số điện mới (" + newE + ") phải >= chỉ số cũ ("
                        + dto.getOldElectric() + ").", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (newW < dto.getOldWater()) {
                JOptionPane.showMessageDialog(this, "Chỉ số nước mới (" + newW + ") phải >= chỉ số cũ ("
                        + dto.getOldWater() + ").", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String recordedIso = txtRecordedDate.getIsoDate();
            if (recordedIso == null) {
                JOptionPane.showMessageDialog(this, "Ngày chốt không hợp lệ (dd/MM/yyyy). Ví dụ: 21/11/2026", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            result = new UtilityReading();
            result.setRoomId(dto.getRoomId());
            result.setBillingMonth(dto.getBillingMonth());
            result.setOldElectric(dto.getOldElectric());
            result.setNewElectric(newE);
            result.setOldWater(dto.getOldWater());
            result.setNewWater(newW);
            result.setRecordedDate(recordedIso);
            confirmed = true;
            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public UtilityReading getResult() { return result; }
}
