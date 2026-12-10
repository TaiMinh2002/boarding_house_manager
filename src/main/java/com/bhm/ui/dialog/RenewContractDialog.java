package com.bhm.ui.dialog;

import com.bhm.config.ThemeManager;
import com.bhm.model.ContractViewDTO;
import com.bhm.ui.component.CurrencyField;
import com.bhm.ui.component.DateField;
import com.bhm.util.AppFormat;
import com.bhm.util.DateUtils;
import com.bhm.util.DialogUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class RenewContractDialog extends JDialog {
    private boolean confirmed = false;
    private String newEndDate;
    private long newPrice;

    private final DateField txtNewEndDate = new DateField(12);
    private final CurrencyField txtNewPrice = new CurrencyField(12);

    private final ContractViewDTO contract;

    public RenewContractDialog(Frame parent, ContractViewDTO contract) {
        super(parent, "Gia hạn Hợp đồng phòng " + contract.getRoomNumber(), true);
        this.contract = contract;
        initUI();
        DialogUtils.configureResponsiveDialog(this, parent, 430, 310);
    }

    private void initUI() {
        JPanel content = new JPanel(new MigLayout("insets 18, gap 10, fillx, wrap 2", "[right, pref!][grow, fill]", "[]"));

        content.add(new JLabel("Mã phòng:"));
        JLabel lblRoom = new JLabel(contract.getRoomNumber());
        ThemeManager.registerFont(lblRoom, Font.BOLD, 13f);
        content.add(lblRoom, "wmin 0, growx");

        content.add(new JLabel("Khách thuê:"));
        JLabel lblTenant = new JLabel(contract.getTenantName());
        ThemeManager.registerFont(lblTenant, Font.BOLD, 13f);
        content.add(lblTenant, "wmin 0, growx");

        content.add(new JLabel("Ngày hết hạn hiện tại:"));
        JLabel lblCurEnd = new JLabel(AppFormat.formatDate(contract.getEndDate()));
        content.add(lblCurEnd, "wmin 0, growx");

        content.add(new JLabel("Giá thuê hiện tại:"));
        JLabel lblCurPrice = new JLabel(AppFormat.formatCurrency(contract.getAgreedPrice()));
        content.add(lblCurPrice, "wmin 0, growx");

        content.add(new JSeparator(), "span 2, growx");

        LocalDate curEndDate = AppFormat.parseDate(contract.getEndDate());
        LocalDate defNewEnd = curEndDate != null ? curEndDate.plusMonths(6) : LocalDate.now().plusMonths(6);
        txtNewEndDate.setDate(defNewEnd);
        txtNewPrice.setValue(contract.getAgreedPrice());

        content.add(new JLabel("Ngày kết thúc mới (dd/MM/yyyy): *"));
        content.add(txtNewEndDate, "wmin 140, growx");

        content.add(new JLabel("Giá thuê mới (đ): *"));
        content.add(txtNewPrice, "wmin 140, growx");

        JButton btnOk = new JButton("Xác nhận gia hạn");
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

    private void onOk() {
        String endDate = txtNewEndDate.getIsoDate();
        long price = txtNewPrice.getValue();

        LocalDate newDate = DateUtils.toLocalDate(endDate);
        LocalDate oldDate = DateUtils.toLocalDate(contract.getEndDate());

        if (newDate == null) {
            JOptionPane.showMessageDialog(this, "Định dạng ngày không hợp lệ (dd/MM/yyyy). Ví dụ: 21/11/2026", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (oldDate != null && !newDate.isAfter(oldDate)) {
            JOptionPane.showMessageDialog(this, "Ngày kết thúc mới phải sau ngày hết hạn hiện tại ("
                    + AppFormat.formatDate(contract.getEndDate()) + ").", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (price <= 0) {
            JOptionPane.showMessageDialog(this, "Giá thuê mới phải lớn hơn 0.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        this.newEndDate = endDate;
        this.newPrice = price;
        this.confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }
    public String getNewEndDate() { return newEndDate; }
    public long getNewPrice() { return newPrice; }
}
