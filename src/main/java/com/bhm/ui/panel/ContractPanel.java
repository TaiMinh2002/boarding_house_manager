package com.bhm.ui.panel;

import com.bhm.config.ThemeManager;
import com.bhm.model.ContractViewDTO;
import com.bhm.model.TerminationSettlementDTO;
import com.bhm.service.ContractService;
import com.bhm.ui.component.ResponsiveHeader;
import com.bhm.ui.component.StatusBadgeRenderer;
import com.bhm.ui.component.WrapPanel;
import com.bhm.ui.dialog.ContractDialog;
import com.bhm.ui.dialog.ExcelImportDialog;
import com.bhm.ui.dialog.RenewContractDialog;
import com.bhm.ui.dialog.RoomOccupantDialog;
import com.bhm.ui.dialog.TerminateContractDialog;
import com.bhm.ui.util.TableStyler;
import com.bhm.util.CurrencyUtils;
import com.bhm.util.DateUtils;
import com.bhm.util.DialogUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class ContractPanel extends JPanel {
    private final ContractService contractService = new ContractService();
    private List<ContractViewDTO> allContracts;

    private JTextField txtSearch;
    private JComboBox<String> cmbStatus;
    private JTable table;
    private DefaultTableModel tableModel;

    public ContractPanel() {
        setLayout(new BorderLayout(0, ThemeManager.scale(10)));
        ThemeManager.registerPadding(this, 14, 16, 14, 16);
        initHeader();
        initTable();
        refresh();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("📄 Hợp đồng thuê căn hộ");
        ThemeManager.registerFont(lblTitle, Font.BOLD, 20f);

        WrapPanel actionPanel = new WrapPanel(FlowLayout.RIGHT, 8, 6);

        JButton btnAdd = new JButton("+ Lập hợp đồng mới");
        ThemeManager.registerFont(btnAdd, Font.BOLD, 13f);
        btnAdd.setBackground(ThemeManager.primaryButtonBg());
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnOccupants = new JButton("👥 Người ở ghép");
        btnOccupants.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnRenew = new JButton("📅 Gia hạn");
        btnRenew.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnTerminate = new JButton("📋 Thanh lý trả phòng");
        btnTerminate.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnDelete = new JButton("✕ Xóa");
        btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnImport = new JButton("📥 Nhập Excel");
        btnImport.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnRefresh = new JButton("🔄 Làm mới");
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnAdd.addActionListener(e -> onAddContract());
        btnOccupants.addActionListener(e -> onManageOccupants());
        btnRenew.addActionListener(e -> onRenewContract());
        btnTerminate.addActionListener(e -> onTerminateContract());
        btnDelete.addActionListener(e -> onDeleteContract());
        btnImport.addActionListener(e -> onImportExcel());
        btnRefresh.addActionListener(e -> refresh());

        actionPanel.add(btnAdd);
        actionPanel.add(btnOccupants);
        actionPanel.add(btnRenew);
        actionPanel.add(btnTerminate);
        actionPanel.add(btnDelete);
        actionPanel.add(btnImport);
        actionPanel.add(btnRefresh);

        ResponsiveHeader topHeader = new ResponsiveHeader(lblTitle, actionPanel);
        headerPanel.add(topHeader);
        headerPanel.add(Box.createVerticalStrut(ThemeManager.scale(4)));

        WrapPanel filterRow = new WrapPanel(FlowLayout.LEFT, 8, 4);
        filterRow.add(new JLabel("Trạng thái:"));
        cmbStatus = new JComboBox<>(new String[]{"Tất cả", "Đang hiệu lực", "Hết hạn", "Đã thanh lý"});
        cmbStatus.addActionListener(e -> applyFilter());
        filterRow.add(cmbStatus);

        filterRow.add(new JLabel("Tìm kiếm:"));
        txtSearch = new JTextField(18);
        txtSearch.setToolTipText("Tìm theo mã căn hộ hoặc tên cư dân");
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
        });
        filterRow.add(txtSearch);

        headerPanel.add(filterRow);
        add(headerPanel, BorderLayout.NORTH);
    }

    private void initTable() {
        String[] cols = {
                "Mã HĐ", "Căn hộ", "Cư dân đại diện", "Ngày bắt đầu", "Ngày kết thúc",
                "Giá thuê", "Tiền cọc", "Số người", "Trạng thái", "Ghi chú"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        TableStyler.styleTable(table);

        TableStyler.configureColumns(table, 40, 120,
                TableStyler.ColumnSpec.center(65, 75, 95),
                TableStyler.ColumnSpec.center(75, 85, 110),
                TableStyler.ColumnSpec.wrap(140, 175),
                TableStyler.ColumnSpec.center(95, 105, 130),
                TableStyler.ColumnSpec.center(95, 105, 130),
                TableStyler.ColumnSpec.right(105, 120, 150),
                TableStyler.ColumnSpec.right(105, 120, 150),
                TableStyler.ColumnSpec.center(80, 90, 115),
                TableStyler.ColumnSpec.custom(110, 125, 150, new StatusBadgeRenderer()),
                TableStyler.ColumnSpec.wrap(150, 210)
        );

        JPopupMenu popup = new JPopupMenu();
        JMenuItem mOccupants = new JMenuItem("👥 Danh sách người ở ghép");
        JMenuItem mRenew = new JMenuItem("📅 Gia hạn hợp đồng");
        JMenuItem mTerm = new JMenuItem("📋 Thanh lý trả phòng");
        JMenuItem mDel = new JMenuItem("✕ Xóa hợp đồng");
        mOccupants.addActionListener(e -> onManageOccupants());
        mRenew.addActionListener(e -> onRenewContract());
        mTerm.addActionListener(e -> onTerminateContract());
        mDel.addActionListener(e -> onDeleteContract());
        popup.add(mOccupants);
        popup.add(mRenew);
        popup.add(mTerm);
        popup.addSeparator();
        popup.add(mDel);
        table.setComponentPopupMenu(popup);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    onRenewContract();
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void refresh() {
        allContracts = contractService.getAllContracts();
        applyFilter();
    }

    private void applyFilter() {
        String kw = txtSearch.getText().trim().toLowerCase();
        String statusSel = (String) cmbStatus.getSelectedItem();

        tableModel.setRowCount(0);
        if (allContracts == null) return;

        for (ContractViewDTO c : allContracts) {
            if (!kw.isEmpty()) {
                boolean match = c.getRoomNumber().toLowerCase().contains(kw)
                        || c.getTenantName().toLowerCase().contains(kw);
                if (!match) continue;
            }
            if (!"Tất cả".equals(statusSel)) {
                if (!c.getStatusLabel().equals(statusSel)) continue;
            }

            tableModel.addRow(new Object[]{
                    "#" + c.getContractId(),
                    c.getRoomNumber(),
                    c.getTenantName(),
                    DateUtils.formatDisplay(c.getStartDate()),
                    DateUtils.formatDisplay(c.getEndDate()),
                    CurrencyUtils.format(c.getAgreedPrice()),
                    CurrencyUtils.format(c.getDepositAmount()),
                    c.getNumOccupants() + " người",
                    c.getStatusLabel(),
                    c.getNote()
            });
        }
        SwingUtilities.invokeLater(() -> TableStyler.adjustRowHeights(table, 40, 120));
    }

    private ContractViewDTO getSelectedContract() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int modelRow = table.convertRowIndexToModel(row);
        if (allContracts == null || modelRow >= tableModel.getRowCount()) return null;
        String idStr = (String) tableModel.getValueAt(modelRow, 0);
        int contractId = Integer.parseInt(idStr.replace("#", ""));
        return allContracts.stream().filter(c -> c.getContractId() == contractId).findFirst().orElse(null);
    }

    private void onManageOccupants() {
        ContractViewDTO selected = getSelectedContract();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn một hợp đồng để xem danh sách người ở ghép.");
            return;
        }
        RoomOccupantDialog dlg = new RoomOccupantDialog(getParentFrame(), selected);
        dlg.setVisible(true);
    }

    private void onAddContract() {
        ContractDialog dlg = new ContractDialog(getParentFrame(), "Lập hợp đồng thuê mới");
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                contractService.createContract(dlg.getResult());
                DialogUtils.showSuccess(this, "Lập hợp đồng thành công!\nCăn hộ đã chuyển sang trạng thái ĐANG THUÊ.");
                refresh();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    private void onRenewContract() {
        ContractViewDTO selected = getSelectedContract();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn hợp đồng cần gia hạn trong bảng.");
            return;
        }
        if (!"ACTIVE".equals(selected.getStatus())) {
            DialogUtils.showError(this, "Chỉ có thể gia hạn hợp đồng đang có hiệu lực.");
            return;
        }

        RenewContractDialog dlg = new RenewContractDialog(getParentFrame(), selected);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                contractService.renewContract(selected.getContractId(), dlg.getNewEndDate(), dlg.getNewPrice());
                DialogUtils.showSuccess(this, "Gia hạn hợp đồng thành công!");
                refresh();
            } catch (Exception ex) {
                DialogUtils.showError(this, ex.getMessage());
            }
        }
    }

    private void onTerminateContract() {
        ContractViewDTO selected = getSelectedContract();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn hợp đồng cần thanh lý trong bảng.");
            return;
        }
        if ("TERMINATED".equals(selected.getStatus())) {
            DialogUtils.showError(this, "Hợp đồng này đã được thanh lý trước đó.");
            return;
        }

        try {
            TerminationSettlementDTO settlement = contractService.getTerminationSettlement(selected.getContractId());
            TerminateContractDialog dlg = new TerminateContractDialog(getParentFrame(), settlement);
            dlg.setVisible(true);
            if (dlg.isConfirmed()) {
                contractService.terminateContract(selected.getContractId());
                DialogUtils.showSuccess(this, "Thanh lý hợp đồng thành công!\nCăn hộ "
                        + selected.getRoomNumber() + " đã chuyển về trạng thái TRỐNG.");
                refresh();
            }
        } catch (Exception ex) {
            DialogUtils.showError(this, ex.getMessage());
        }
    }

    private void onDeleteContract() {
        ContractViewDTO selected = getSelectedContract();
        if (selected == null) {
            DialogUtils.showInfo(this, "Vui lòng chọn hợp đồng cần xóa trong bảng.");
            return;
        }
        if (!DialogUtils.confirm(this, "Xác nhận xóa hợp đồng #" + selected.getContractId() + " (Căn hộ " + selected.getRoomNumber() + ")?\n"
                + "Lưu ý: Chỉ xóa được hợp đồng chưa phát sinh hóa đơn tính tiền.")) {
            return;
        }
        try {
            contractService.deleteContract(selected.getContractId());
            DialogUtils.showSuccess(this, "Đã xóa hợp đồng #" + selected.getContractId() + " thành công!");
            refresh();
        } catch (Exception ex) {
            DialogUtils.showError(this, ex.getMessage());
        }
    }

    private void onImportExcel() {
        ExcelImportDialog dlg = new ExcelImportDialog(
                getParentFrame(),
                ExcelImportDialog.TargetType.CONTRACTS,
                this::refresh
        );
        dlg.setVisible(true);
    }

    private Frame getParentFrame() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }
}
