package com.bhm.ui.dialog;

import com.bhm.config.ThemeManager;
import com.bhm.model.InvoiceDetailDTO;
import com.bhm.ui.component.CurrencyField;
import com.bhm.util.AppFormat;
import com.bhm.util.DialogUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class ExtraFeeDialog extends JDialog {
    private boolean confirmed = false;
    private long extraFee;

    private final CurrencyField txtExtraFee = new CurrencyField(12, true);
    private final JLabel lblNewTotal = new JLabel();
    private final JTextField txtNote = new JTextField(20);
    private final InvoiceDetailDTO invoice;

    public ExtraFeeDialog(Frame parent, InvoiceDetailDTO invoice) {
        super(parent, "Phụ thu / Giảm trừ - Phòng " + invoice.getRoomNumber(), true);
        this.invoice = invoice;
        initUI();
        DialogUtils.configureResponsiveDialog(this, parent, 430, 280);
    }

    private void initUI() {
        JPanel content = new JPanel(new MigLayout("insets 18, gap 10, fillx, wrap 2", "[right, pref!][grow, fill]", "[]"));

        content.add(new JLabel("Phòng:"));
        content.add(new JLabel(invoice.getRoomNumber() + " - " + invoice.getTenantName()), "wmin 0, growx");

        content.add(new JLabel("Kỳ hóa đơn:"));
        content.add(new JLabel(AppFormat.formatMonth(invoice.getBillingMonth()) + " (" + invoice.getBillingMonth() + ")"), "wmin 0, growx");

        long subTotal = invoice.getRoomFee() + invoice.getElectricFee() + invoice.getWaterFee() + invoice.getServiceFee();
        content.add(new JLabel("Tiền phòng + dịch vụ:"));
        content.add(new JLabel(AppFormat.formatCurrency(subTotal)), "wmin 0, growx");

        content.add(new JLabel("Phụ thu (+) / Giảm trừ (-):"));
        txtExtraFee.setValue(invoice.getExtraFee());
        txtExtraFee.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updatePreview(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updatePreview(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updatePreview(); }
        });
        content.add(txtExtraFee, "wmin 140, growx");

        content.add(new JLabel("Tổng hóa đơn mới:"));
        ThemeManager.registerFont(lblNewTotal, Font.BOLD, 14f);
        content.add(lblNewTotal, "wmin 0, growx");
        content.add(new JLabel("Lý do điều chỉnh:"));
        content.add(txtNote, "wmin 140, growx");

        updatePreview();

        JButton btnOk = new JButton("Lưu thay đổi");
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

    private void updatePreview() {
        try {
            long fee = txtExtraFee.getValue();
            long subTotal = invoice.getRoomFee() + invoice.getElectricFee() + invoice.getWaterFee() + invoice.getServiceFee();
            long newTot = subTotal + fee;
            lblNewTotal.setText(AppFormat.formatCurrency(newTot));
            if (newTot < 0) {
                lblNewTotal.setForeground(ThemeManager.accentRed());
            } else {
                lblNewTotal.setForeground(ThemeManager.accentGreen());
            }
        } catch (Exception ex) {
            lblNewTotal.setText("Số nhập không hợp lệ");
            lblNewTotal.setForeground(ThemeManager.accentRed());
        }
    }

    private void onOk() {
        try {
            long fee = txtExtraFee.getValue();
            long subTotal = invoice.getRoomFee() + invoice.getElectricFee() + invoice.getWaterFee() + invoice.getServiceFee();
            if (subTotal + fee < 0) {
                JOptionPane.showMessageDialog(this, "Tổng hóa đơn không thể nhỏ hơn 0.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            this.extraFee = fee;
            this.confirmed = true;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Số nhập không hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public long getExtraFee() { return extraFee; }
    public String getNote() { return txtNote.getText().trim(); }
}
