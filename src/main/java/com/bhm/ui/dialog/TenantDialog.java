package com.bhm.ui.dialog;

import com.bhm.config.ThemeManager;
import com.bhm.model.Tenant;
import com.bhm.ui.component.DateField;
import com.bhm.util.DialogUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class TenantDialog extends JDialog {
    private boolean confirmed = false;
    private Tenant result;
    private Tenant editTenant;

    private final JTextField txtFullName     = new JTextField(20);
    private final JTextField txtCccd         = new JTextField(15);
    private final JTextField txtPhone        = new JTextField(15);
    private final DateField  txtBirthDate    = new DateField(12);
    private final JTextArea  txtHometown     = new JTextArea(2, 20);
    private final JTextField txtLicensePlate = new JTextField(15);

    public TenantDialog(Frame parent, String title, Tenant editTenant) {
        super(parent, title, true);
        this.editTenant = editTenant;
        initUI();
        if (editTenant != null) fillForm(editTenant);
        DialogUtils.configureResponsiveDialog(this, parent, 440, 340);
    }

    private void initUI() {
        txtHometown.setLineWrap(true);
        txtHometown.setWrapStyleWord(true);

        JPanel content = new JPanel(new MigLayout("insets 18, gap 10, fillx, wrap 2", "[right, pref!][grow, fill]", "[]"));
        content.add(new JLabel("Họ và tên: *"));
        content.add(txtFullName, "wmin 140, growx");
        content.add(new JLabel("CCCD/CMND: *"));
        content.add(txtCccd, "wmin 140, growx");
        content.add(new JLabel("Số điện thoại:"));
        content.add(txtPhone, "wmin 140, growx");
        content.add(new JLabel("Ngày sinh (dd/MM/yyyy):"));
        content.add(txtBirthDate, "wmin 140, growx");
        content.add(new JLabel("Quê quán:"), "top");
        content.add(new JScrollPane(txtHometown), "wmin 140, growx");
        content.add(new JLabel("Biển số xe:"));
        content.add(txtLicensePlate, "wmin 140, growx");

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

    private void fillForm(Tenant t) {
        txtFullName.setText(t.getFullName());
        txtCccd.setText(t.getCccd());
        txtPhone.setText(t.getPhone());
        txtBirthDate.setIsoDate(t.getBirthDate());
        txtHometown.setText(t.getHometown());
        txtLicensePlate.setText(t.getLicensePlate());
    }

    private void onOk() {
        String name = txtFullName.getText().trim();
        String cccd = txtCccd.getText().trim();
        if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Vui lòng nhập họ tên.", "Lỗi", JOptionPane.ERROR_MESSAGE); return; }
        if (cccd.isEmpty()) { JOptionPane.showMessageDialog(this, "Vui lòng nhập CCCD/CMND.", "Lỗi", JOptionPane.ERROR_MESSAGE); return; }
        if (!cccd.matches("\\d{9}|\\d{12}")) { JOptionPane.showMessageDialog(this, "CCCD/CMND phải có 9 hoặc 12 chữ số.", "Lỗi", JOptionPane.ERROR_MESSAGE); return; }

        String birthDateIso = "";
        if (!txtBirthDate.isEmpty()) {
            birthDateIso = txtBirthDate.getIsoDate();
            if (birthDateIso == null) {
                JOptionPane.showMessageDialog(this, "Ngày sinh không đúng định dạng (dd/MM/yyyy). Ví dụ: 20/05/1998", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        result = new Tenant();
        if (editTenant != null) result.setId(editTenant.getId());
        result.setFullName(name);
        result.setCccd(cccd);
        result.setPhone(txtPhone.getText().trim());
        result.setBirthDate(birthDateIso);
        result.setHometown(txtHometown.getText().trim());
        result.setLicensePlate(txtLicensePlate.getText().trim());
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }
    public Tenant getResult() { return result; }
}
