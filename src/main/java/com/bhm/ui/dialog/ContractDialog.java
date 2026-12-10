package com.bhm.ui.dialog;

import com.bhm.config.ThemeManager;
import com.bhm.model.Contract;
import com.bhm.model.Room;
import com.bhm.model.Tenant;
import com.bhm.service.RoomService;
import com.bhm.service.TenantService;
import com.bhm.ui.component.CurrencyField;
import com.bhm.ui.component.DateField;
import com.bhm.util.DateUtils;
import com.bhm.util.DialogUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class ContractDialog extends JDialog {
    private boolean confirmed = false;
    private Contract result;

    private final RoomService roomService = new RoomService();
    private final TenantService tenantService = new TenantService();

    private final JComboBox<Room> cmbRoom = new JComboBox<>();
    private final JComboBox<Tenant> cmbTenant = new JComboBox<>();
    private final DateField txtStartDate = new DateField(12);
    private final DateField txtEndDate = new DateField(12);
    private final CurrencyField txtAgreedPrice = new CurrencyField(12);
    private final CurrencyField txtDepositAmount = new CurrencyField(12);
    private final JSpinner spnOccupants = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    private final JTextArea txtNote = new JTextArea(3, 22);

    public ContractDialog(Frame parent, String title) {
        super(parent, title, true);
        initData();
        initUI();
        DialogUtils.configureResponsiveDialog(this, parent, 460, 400);
    }

    private void initData() {
        Room protoRoom = new Room();
        protoRoom.setBuildingName("Tòa nhà mẫu (16 ký tự)");
        protoRoom.setRoomNumber("101");
        cmbRoom.setPrototypeDisplayValue(protoRoom);

        Tenant protoTenant = new Tenant();
        protoTenant.setFullName("Nguyễn Văn Mẫu (20 ký tự)");
        cmbTenant.setPrototypeDisplayValue(protoTenant);

        List<Room> availableRooms = roomService.getAvailableRooms();
        for (Room r : availableRooms) {
            cmbRoom.addItem(r);
        }

        List<Tenant> tenants = tenantService.getAllTenants();
        for (Tenant t : tenants) {
            cmbTenant.addItem(t);
        }

        LocalDate today = LocalDate.now();
        txtStartDate.setDate(today);
        txtEndDate.setDate(today.plusYears(1));

        cmbRoom.addActionListener(e -> updateRoomPricing());
        updateRoomPricing();
    }

    private void updateRoomPricing() {
        Room r = (Room) cmbRoom.getSelectedItem();
        if (r != null) {
            txtAgreedPrice.setValue(r.getBasePrice());
            txtDepositAmount.setValue(r.getBasePrice() * 2);
            spnOccupants.setModel(new SpinnerNumberModel(1, 1, Math.max(1, r.getMaxOccupants()), 1));
        }
    }

    private void initUI() {
        txtNote.setLineWrap(true);
        txtNote.setWrapStyleWord(true);

        JPanel content = new JPanel(new MigLayout("insets 18, gap 10, fillx, wrap 2", "[right, pref!][grow, fill]", "[]"));

        content.add(new JLabel("Chọn phòng trống: *"));
        content.add(cmbRoom, "wmin 140, growx");

        content.add(new JLabel("Khách thuê: *"));
        JPanel tenantPanel = new JPanel(new BorderLayout(6, 0));
        tenantPanel.setOpaque(false);
        tenantPanel.add(cmbTenant, BorderLayout.CENTER);
        JButton btnAddTenant = new JButton("+ Mới");
        btnAddTenant.setToolTipText("Thêm khách thuê mới");
        btnAddTenant.addActionListener(e -> {
            TenantDialog dlg = new TenantDialog((Frame) getParent(), "Thêm khách thuê", null);
            dlg.setVisible(true);
            if (dlg.isConfirmed()) {
                try {
                    tenantService.addTenant(dlg.getResult());
                    cmbTenant.removeAllItems();
                    for (Tenant t : tenantService.getAllTenants()) cmbTenant.addItem(t);
                    cmbTenant.setSelectedItem(dlg.getResult());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        tenantPanel.add(btnAddTenant, BorderLayout.EAST);
        content.add(tenantPanel, "wmin 140, growx");

        content.add(new JLabel("Ngày bắt đầu (dd/MM/yyyy): *"));
        content.add(txtStartDate, "wmin 140, growx");

        content.add(new JLabel("Ngày kết thúc (dd/MM/yyyy): *"));
        content.add(txtEndDate, "wmin 140, growx");

        content.add(new JLabel("Giá thuê thỏa thuận (đ): *"));
        content.add(txtAgreedPrice, "wmin 140, growx");

        content.add(new JLabel("Tiền đặt cọc (đ): *"));
        content.add(txtDepositAmount, "wmin 140, growx");

        content.add(new JLabel("Số người ở:"));
        content.add(spnOccupants, "wmin 100, growx");

        content.add(new JLabel("Ghi chú hợp đồng:"), "top");
        content.add(new JScrollPane(txtNote), "wmin 140, growx");

        JButton btnOk = new JButton("Lập hợp đồng");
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
        Room room = (Room) cmbRoom.getSelectedItem();
        Tenant tenant = (Tenant) cmbTenant.getSelectedItem();
        if (room == null) {
            JOptionPane.showMessageDialog(this, "Không có phòng trống để lập hợp đồng.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (tenant == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách thuê.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String start = txtStartDate.getIsoDate();
        String end = txtEndDate.getIsoDate();
        long price = txtAgreedPrice.getValue();
        long deposit = txtDepositAmount.getValue();
        int occupants = (int) spnOccupants.getValue();

        try {
            LocalDate startDate = DateUtils.toLocalDate(start);
            LocalDate endDate = DateUtils.toLocalDate(end);
            if (startDate == null || endDate == null) {
                JOptionPane.showMessageDialog(this, "Định dạng ngày không hợp lệ (dd/MM/yyyy). Ví dụ: 21/11/2026", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!endDate.isAfter(startDate)) {
                JOptionPane.showMessageDialog(this, "Ngày kết thúc phải sau ngày bắt đầu.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (price <= 0) {
                JOptionPane.showMessageDialog(this, "Giá thuê phải lớn hơn 0.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            result = new Contract();
            result.setRoomId(room.getId());
            result.setTenantId(tenant.getId());
            result.setStartDate(start);
            result.setEndDate(end);
            result.setAgreedPrice(price);
            result.setDepositAmount(deposit);
            result.setNumOccupants(occupants);
            result.setStatus(Contract.Status.ACTIVE);
            result.setNote(txtNote.getText().trim());
            confirmed = true;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi nhập liệu: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public Contract getResult() { return result; }
}
