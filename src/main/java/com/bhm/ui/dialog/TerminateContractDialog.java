package com.bhm.ui.dialog;

import com.bhm.config.ThemeManager;
import com.bhm.model.TerminationSettlementDTO;
import com.bhm.util.CurrencyUtils;
import com.bhm.util.DateUtils;
import com.bhm.util.DialogUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class TerminateContractDialog extends JDialog {
    private boolean confirmed = false;
    private final TerminationSettlementDTO settlement;
    private final JTextField txtNote = new JTextField(20);

    public TerminateContractDialog(Frame parent, TerminationSettlementDTO settlement) {
        super(parent, "Đối soát thanh lý hợp đồng phòng " + settlement.getRoomNumber(), true);
        this.settlement = settlement;
        initUI();
        DialogUtils.configureResponsiveDialog(this, parent, 460, 360);
    }

    private void initUI() {
        JPanel content = new JPanel(new MigLayout("insets 18, gap 10, fillx, wrap 2", "[right, pref!][grow, fill]", "[]"));

        JLabel lblTitle = new JLabel("BẢNG ĐỐI SOÁT & QUYẾT TOÁN THANH LÝ");
        ThemeManager.registerFont(lblTitle, Font.BOLD, 15f);
        lblTitle.setForeground(ThemeManager.accentBlue());
        content.add(lblTitle, "span 2, alignx left");

        content.add(new JSeparator(), "span 2, growx");

        content.add(new JLabel("Phòng:"));
        JLabel lblRoom = new JLabel("Phòng " + settlement.getRoomNumber());
        ThemeManager.registerFont(lblRoom, Font.BOLD, 13f);
        content.add(lblRoom, "wmin 0, growx");

        content.add(new JLabel("Khách thuê:"));
        JLabel lblTenant = new JLabel(settlement.getTenantName());
        ThemeManager.registerFont(lblTenant, Font.BOLD, 13f);
        content.add(lblTenant, "wmin 0, growx");

        content.add(new JLabel("Thời hạn hợp đồng:"));
        content.add(new JLabel(DateUtils.formatDisplay(settlement.getStartDate()) + " → " + DateUtils.formatDisplay(settlement.getEndDate())), "wmin 0, growx");

        content.add(new JLabel("Giá thuê hàng tháng:"));
        content.add(new JLabel(CurrencyUtils.format(settlement.getAgreedPrice())), "wmin 0, growx");

        content.add(new JSeparator(), "span 2, growx");

        content.add(new JLabel("1. Tiền đặt cọc đang giữ:"));
        JLabel lblDeposit = new JLabel(CurrencyUtils.format(settlement.getDepositAmount()));
        ThemeManager.registerFont(lblDeposit, Font.BOLD, 14f);
        lblDeposit.setForeground(ThemeManager.accentBlue());
        content.add(lblDeposit, "wmin 0, growx");

        content.add(new JLabel("2. Tổng nợ chưa thanh toán:"));
        JLabel lblDebt = new JLabel(CurrencyUtils.format(settlement.getUnpaidDebt()));
        ThemeManager.registerFont(lblDebt, Font.BOLD, 14f);
        if (settlement.getUnpaidDebt() > 0) {
            lblDebt.setForeground(ThemeManager.accentRed());
        }
        content.add(lblDebt, "wmin 0, growx");

        content.add(new JLabel("Cấn cọc vào công nợ:"));
        content.add(new JLabel(CurrencyUtils.format(Math.min(settlement.getDepositAmount(), settlement.getUnpaidDebt()))));
        content.add(new JLabel("Ghi chú quyết toán:"));
        content.add(txtNote, "wmin 140, growx");
        content.add(new JLabel("Dữ liệu mô phỏng, không xác nhận giao dịch thực."), "span 2");
        if (settlement.isCompleted()) {
            txtNote.setText(settlement.getNote());
            txtNote.setEditable(false);
            content.add(new JLabel("Ngày thanh lý:"));
            content.add(new JLabel(DateUtils.formatDisplay(settlement.getTerminationDate())));
        }
        content.add(new JSeparator(), "span 2, growx");

        content.add(new JLabel("=> HOÀN TRẢ THỰC TẾ:"));
        long net = settlement.getNetRefund();
        String netStr = (net >= 0 ? "+ " : "- ") + CurrencyUtils.format(Math.abs(net));
        JLabel lblNet = new JLabel(netStr);
        ThemeManager.registerFont(lblNet, Font.BOLD, 18f);
        if (net >= 0) {
            lblNet.setForeground(ThemeManager.accentGreen());
            content.add(lblNet, "wmin 0, growx");
            content.add(new JLabel(""));
            JLabel lblNote = new JLabel("(Chủ nhà hoàn trả cho khách)");
            ThemeManager.registerFont(lblNote, Font.ITALIC, 11.5f);
            lblNote.setForeground(ThemeManager.mutedText());
            content.add(lblNote, "wmin 0, growx");
        } else {
            lblNet.setForeground(ThemeManager.accentRed());
            content.add(lblNet, "wmin 0, growx");
            content.add(new JLabel(""));
            JLabel lblNote = new JLabel("(Khách còn phải nộp thêm tiền nợ)");
            ThemeManager.registerFont(lblNote, Font.ITALIC, 11.5f);
            lblNote.setForeground(ThemeManager.accentRed());
            content.add(lblNote, "wmin 0, growx");
        }

        if (settlement.getUnpaidDebt() > 0) {
            content.add(new JSeparator(), "span 2, growx");
            JLabel lblWarn = new JLabel("<html>⚠️ Khách thuê đang còn các khoản hóa đơn chưa thanh toán. Tiền cọc sẽ được cấn trừ vào công nợ trước khi hoàn trả.</html>");
            lblWarn.setForeground(ThemeManager.accentRed());
            content.add(lblWarn, "span 2, wmin 0, growx");
        }

        JButton btnConfirm = new JButton("Xác nhận thanh lý & Trả phòng");
        btnConfirm.setVisible(!settlement.isCompleted());
        btnConfirm.setBackground(new Color(220, 38, 38));
        btnConfirm.setForeground(Color.WHITE);
        JButton btnCancel = new JButton("Đóng");

        btnConfirm.addActionListener(e -> {
            int ret = JOptionPane.showConfirmDialog(this,
                    "Hành động này sẽ kết thúc hợp đồng và đưa phòng " + settlement.getRoomNumber()
                            + " về trạng thái TRỐNG.\nBạn có chắc chắn muốn thanh lý?",
                    "Xác nhận thanh lý", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ret == JOptionPane.YES_OPTION) {
                confirmed = true;
                dispose();
            }
        });
        btnCancel.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        btnPanel.add(btnConfirm);
        btnPanel.add(btnCancel);

        setLayout(new BorderLayout());
        add(DialogUtils.wrapScrollable(content), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    public boolean isConfirmed() { return confirmed; }
    public String getNote() { return txtNote.getText().trim(); }
}
