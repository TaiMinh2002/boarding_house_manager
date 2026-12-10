package com.bhm.ui.dialog;

import com.bhm.config.ThemeManager;
import com.bhm.model.InvoiceDetailDTO;
import com.bhm.ui.component.CurrencyField;
import com.bhm.util.AppFormat;
import com.bhm.util.DialogUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class PaymentDialog extends JDialog {
    private boolean confirmed = false;
    private long paymentAmount;

    private final CurrencyField txtAmount = new CurrencyField(12);
    private final JTextField txtNote = new JTextField(20);
    private final InvoiceDetailDTO invoice;

    public PaymentDialog(Frame parent, InvoiceDetailDTO invoice) {
        super(parent, "Ghi nhận thu tiền (mô phỏng) - Phòng " + invoice.getRoomNumber(), true);
        this.invoice = invoice;
        initUI();
        DialogUtils.configureResponsiveDialog(this, parent, 440, 330);
    }

    private void initUI() {
        JPanel content = new JPanel(new MigLayout("insets 18, gap 10, fillx, wrap 2", "[right, pref!][grow, fill]", "[]"));

        content.add(new JLabel("Phòng:"));
        JLabel lblRoom = new JLabel("Phòng " + invoice.getRoomNumber() + " - Khách: " + invoice.getTenantName());
        ThemeManager.registerFont(lblRoom, Font.BOLD, 13f);
        content.add(lblRoom, "wmin 0, growx");

        content.add(new JLabel("Kỳ hóa đơn:"));
        content.add(new JLabel(AppFormat.formatMonth(invoice.getBillingMonth()) + " (" + invoice.getBillingMonth() + ")"), "wmin 0, growx");

        content.add(new JLabel("Tổng hóa đơn:"));
        content.add(new JLabel(AppFormat.formatCurrency(invoice.getTotalAmount())), "wmin 0, growx");

        content.add(new JLabel("Đã thanh toán:"));
        content.add(new JLabel(AppFormat.formatCurrency(invoice.getPaidAmount())), "wmin 0, growx");

        content.add(new JLabel("Số tiền còn nợ:"));
        JLabel lblRemaining = new JLabel(AppFormat.formatCurrency(invoice.getRemaining()));
        ThemeManager.registerFont(lblRemaining, Font.BOLD, 15f);
        lblRemaining.setForeground(ThemeManager.accentRed());
        content.add(lblRemaining, "wmin 0, growx");

        content.add(new JSeparator(), "span 2, growx");

        content.add(new JLabel("Số tiền đóng lần này: *"));
        JPanel payInputPanel = new JPanel(new BorderLayout(6, 0));
        payInputPanel.setOpaque(false);
        txtAmount.setValue(invoice.getRemaining());
        payInputPanel.add(txtAmount, BorderLayout.CENTER);

        JButton btnPayFull = new JButton("Đóng đủ");
        btnPayFull.setToolTipText("Điền toàn bộ số tiền còn nợ");
        btnPayFull.addActionListener(e -> txtAmount.setValue(invoice.getRemaining()));
        payInputPanel.add(btnPayFull, BorderLayout.EAST);

        content.add(payInputPanel, "wmin 140, growx");

        content.add(new JLabel("Ghi chú thu tiền:"));
        content.add(txtNote, "wmin 140, growx");

        JButton btnOk = new JButton("Ghi nhận thu tiền (mô phỏng)");
        btnOk.setBackground(new Color(22, 163, 74));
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

    private void onOk() {
        long amount = txtAmount.getValue();
        if (amount <= 0) {
            JOptionPane.showMessageDialog(this, "Số tiền thanh toán phải lớn hơn 0.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (amount > invoice.getRemaining()) {
            JOptionPane.showMessageDialog(this, "Số tiền thanh toán (" + AppFormat.formatCurrency(amount)
                    + ") không được lớn hơn số còn nợ (" + AppFormat.formatCurrency(invoice.getRemaining()) + ").", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        this.paymentAmount = amount;
        this.confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }
    public long getPaymentAmount() { return paymentAmount; }
    public String getPaymentNote() { return txtNote.getText().trim(); }
}
