package com.bhm;

import com.bhm.config.DatabaseManager;
import com.bhm.config.ThemeManager;
import com.bhm.model.*;
import com.bhm.service.BillingService;
import com.bhm.service.BuildingService;
import com.bhm.service.ContractService;
import com.bhm.service.RoomService;
import com.bhm.ui.MainFrame;
import com.bhm.ui.component.ResponsiveHeader;
import com.bhm.ui.component.StatCard;
import com.bhm.ui.component.WrapPanel;
import com.bhm.ui.dialog.*;
import org.junit.jupiter.api.*;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Kiểm thử UI/UX Responsive khi Phóng to / Thu nhỏ & Zoom")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ResponsiveUiTest {

    @BeforeAll
    static void setup() {
        DatabaseManager.getInstance().clearAllData();
        DatabaseManager.getInstance().seedDemoData();
        ThemeManager.initFromSettings();
    }

    @AfterAll
    static void cleanup() {
        ThemeManager.applyLight();
        ThemeManager.applyZoom(1.0);
        DatabaseManager.getInstance().clearAllData();
    }

    @Test
    @Order(1)
    @DisplayName("MainFrame, tất cả 7 màn hình, các Tab phụ và Lưới/Bảng phòng không đè/mất chữ")
    void testMainFrameAllScreensAndTabsResponsive() throws Exception {
        int[][] sizes = {
                { 760, 520 },
                { 920, 620 },
                { 1260, 800 },
                { 1680, 1000 }
        };
        double[] scales = { 0.85, 1.0, 1.20, 1.40 };

        SwingUtilities.invokeAndWait(() -> {
            MainFrame frame = new MainFrame();
            try {
                for (boolean dark : new boolean[] { false, true }) {
                    if (dark)
                        ThemeManager.applyDark(frame);
                    else
                        ThemeManager.applyLight(frame);

                    for (double scale : scales) {
                        ThemeManager.applyZoom(scale, frame);
                        for (int[] sz : sizes) {
                            frame.setSize(sz[0], sz[1]);
                            stabilizeLayout(frame);

                            List<JButton> navButtons = findSidebarCardButtons(frame);
                            assertEquals(7, navButtons.size(), "Phải có đủ 7 nút điều hướng màn hình");

                            for (JButton navBtn : navButtons) {
                                navBtn.doClick();
                                stabilizeLayout(frame);

                                String baseCtx = (dark ? "DARK" : "LIGHT")
                                        + " scale=" + scale + " size=" + sz[0] + "x" + sz[1]
                                        + " screen=" + navBtn.getToolTipText();
                                assertNoOverlapOrClipping(frame.getContentPane(), baseCtx);

                                // Kiểm tra thêm tất cả JTabbedPane tabs (Tab 2 của BillingPanel & SettingPanel)
                                List<JTabbedPane> tabs = new ArrayList<>();
                                collectComponents(frame.getContentPane(), JTabbedPane.class, tabs);
                                for (JTabbedPane tp : tabs) {
                                    if (!tp.isShowing() && !tp.isVisible())
                                        continue;
                                    int origIdx = tp.getSelectedIndex();
                                    for (int t = 0; t < tp.getTabCount(); t++) {
                                        tp.setSelectedIndex(t);
                                        stabilizeLayout(frame);
                                        assertNoOverlapOrClipping(frame.getContentPane(),
                                                baseCtx + " tab=" + tp.getTitleAt(t));
                                    }
                                    tp.setSelectedIndex(origIdx);
                                }

                                // Kiểm tra cả Lưới thẻ và Danh sách bảng ở màn hình Quản lý Căn hộ
                                List<JToggleButton> toggles = new ArrayList<>();
                                collectComponents(frame.getContentPane(), JToggleButton.class, toggles);
                                for (JToggleButton tb : toggles) {
                                    if (tb.isVisible()) {
                                        tb.doClick();
                                        stabilizeLayout(frame);
                                        assertNoOverlapOrClipping(frame.getContentPane(),
                                                baseCtx + " view=" + tb.getText());
                                    }
                                }
                            }
                        }
                    }
                }
            } finally {
                frame.dispose();
                ThemeManager.applyLight();
                ThemeManager.applyZoom(1.0);
            }
        });
    }

    @Test
    @Order(2)
    @DisplayName("Tất cả Dialog đều cho phép co giãn và không đè chữ / mất nút khi thu nhỏ hoặc zoom")
    void testAllDialogsResponsive() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Frame dummyParent = new JFrame();
            dummyParent.setSize(1280, 800);
            try {
                Building b = new BuildingService().getAllBuildings().get(0);
                Room r = new RoomService().getAllRooms().get(0);
                ContractViewDTO c = new ContractService().getAllContracts().get(0);
                List<InvoiceDetailDTO> invs = new BillingService().getInvoicesByMonth("2026-10");
                InvoiceDetailDTO inv = invs.get(0);
                List<UtilityReadingViewDTO> readings = new BillingService().getReadingViewsByMonth("2026-10");
                UtilityReadingViewDTO reading = readings.get(0);
                TerminationSettlementDTO settlement = new ContractService().getTerminationSettlement(c.getContractId());

                for (double scale : new double[] { 0.85, 1.0, 1.30 }) {
                    ThemeManager.applyZoom(scale);
                    List<JDialog> dialogs = List.of(
                            new BuildingDialog(dummyParent, "Thêm Tòa Nhà", null),
                            new GenerateRoomsDialog(dummyParent, b, new BuildingService(), null),
                            new RoomDialog(dummyParent, "Sửa Phòng", r),
                            new TenantDialog(dummyParent, "Thêm Cư Dân", null),
                            new ContractDialog(dummyParent, "Lập Hợp Đồng"),
                            new RenewContractDialog(dummyParent, c),
                            new TerminateContractDialog(dummyParent, settlement),
                            new UtilityReadingDialog(dummyParent, reading),
                            new PaymentDialog(dummyParent, inv),
                            new ExtraFeeDialog(dummyParent, inv),
                            new RoomAssetDialog(dummyParent, r),
                            new RoomOccupantDialog(dummyParent, c),
                            new ExcelImportDialog(dummyParent, ExcelImportDialog.TargetType.ROOMS, null));

                    for (JDialog dlg : dialogs) {
                        assertTrue(dlg.isResizable(), dlg.getTitle() + " phải cho phép resize");
                        Dimension min = dlg.getMinimumSize();
                        dlg.setSize(min.width, min.height);
                        stabilizeLayout(dlg);
                        assertNoOverlapOrClipping(dlg.getContentPane(),
                                "scale=" + scale + " " + dlg.getTitle() + " [min]");

                        dlg.setSize(min.width + 280, min.height + 180);
                        stabilizeLayout(dlg);
                        assertNoOverlapOrClipping(dlg.getContentPane(),
                                "scale=" + scale + " " + dlg.getTitle() + " [enlarged]");

                        dlg.dispose();
                    }
                }
            } catch (Exception ex) {
                fail("Lỗi khởi tạo/kiểm tra dialog: " + ex.getMessage(), ex);
            } finally {
                dummyParent.dispose();
                ThemeManager.applyZoom(1.0);
            }
        });
    }

    @Test
    @Order(3)
    @DisplayName("ThemeManager hỗ trợ Zoom In / Zoom Out / Reset và đổi Light / Dark an toàn")
    void testZoomAndThemeSwitching() {
        ThemeManager.resetZoom();
        assertEquals(100, ThemeManager.getZoomPercent());

        ThemeManager.zoomIn();
        assertTrue(ThemeManager.getUiScale() > 1.0);
        ThemeManager.zoomIn();
        assertTrue(ThemeManager.getUiScale() >= 1.20);

        ThemeManager.zoomOut();
        ThemeManager.zoomOut();
        ThemeManager.zoomOut();
        assertTrue(ThemeManager.getUiScale() < 1.0);

        ThemeManager.resetZoom();
        assertEquals(1.0, ThemeManager.getUiScale(), 0.001);

        ThemeManager.applyDark();
        assertTrue(ThemeManager.isDark());
        ThemeManager.applyLight();
        assertFalse(ThemeManager.isDark());
    }

    private static void stabilizeLayout(Container root) {
        for (int pass = 0; pass < 3; pass++) {
            layoutTree(root);
            flushEdt();
        }
        layoutTree(root);
    }

    private static void flushEdt() {
        EventQueue eq = Toolkit.getDefaultToolkit().getSystemEventQueue();
        int guard = 0;
        while (eq.peekEvent() != null && guard++ < 250) {
            try {
                AWTEvent ev = eq.getNextEvent();
                Object src = ev.getSource();
                if (ev instanceof ActiveEvent ae) {
                    ae.dispatch();
                } else if (src instanceof Component c) {
                    c.dispatchEvent(ev);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private static void layoutTree(Container root) {
        root.invalidate();
        root.validate();
        doLayoutRecursive(root);
    }

    private static void doLayoutRecursive(Container c) {
        c.doLayout();
        for (Component child : c.getComponents()) {
            if (child instanceof Container sub) {
                doLayoutRecursive(sub);
            }
        }
    }

    private static List<JButton> findSidebarCardButtons(MainFrame frame) {
        List<JButton> result = new ArrayList<>();
        collectComponents(frame.getContentPane(), JButton.class, result);
        List<String> expectedTooltips = List.of(
                "Tổng quan", "Quản lý Tòa nhà", "Quản lý Căn hộ",
                "Quản lý Cư dân", "Hợp đồng thuê", "Chốt điện nước & HĐ", "Báo cáo & Cài đặt");
        List<JButton> nav = new ArrayList<>();
        for (JButton b : result) {
            if (b.getToolTipText() != null && expectedTooltips.contains(b.getToolTipText())) {
                nav.add(b);
            }
        }
        return nav;
    }

    private static <T extends Component> void collectComponents(Container c, Class<T> type, List<T> out) {
        for (Component child : c.getComponents()) {
            if (type.isInstance(child))
                out.add(type.cast(child));
            if (child instanceof Container sub)
                collectComponents(sub, type, out);
        }
    }

    private static void assertNoOverlapOrClipping(Container container, String context) {
        if (!container.isVisible() || container.getWidth() <= 0 || container.getHeight() <= 0)
            return;

        if (container instanceof WrapPanel wp) {
            int neededH = wp.getPreferredHeightForWidth(wp.getWidth());
            assertTrue(wp.getHeight() >= neededH - 2,
                    context + " -> WrapPanel bị cắt chiều cao! actualH=" + wp.getHeight() + " neededH=" + neededH
                            + " w=" + wp.getWidth());
        }

        if (container instanceof ResponsiveHeader rh) {
            int neededH = rh.getLayout().preferredLayoutSize(rh).height;
            assertTrue(rh.getHeight() >= neededH - 2,
                    context + " -> ResponsiveHeader bị cắt chiều cao! actualH=" + rh.getHeight() + " neededH="
                            + neededH);
        }

        if (container instanceof StatCard sc) {
            assertTrue(sc.getWidth() > 0 && sc.getHeight() > 0, context + " -> StatCard kích thước 0");
            for (Component child : sc.getComponents()) {
                if (child instanceof JLabel lbl && lbl.getText() != null && !lbl.getText().isEmpty()) {
                    int strW = lbl.getFontMetrics(lbl.getFont()).stringWidth(lbl.getText());
                    assertTrue(lbl.getWidth() + 4 >= strW,
                            context + " -> StatCard text '" + lbl.getText() + "' bị cắt! w=" + lbl.getWidth() + " strW="
                                    + strW);
                }
            }
        }

        if (container instanceof JTable table && table.getColumnCount() > 0) {
            JTableHeader hdr = table.getTableHeader();
            if (hdr != null) {
                FontMetrics fm = table.getFontMetrics(hdr.getFont());
                for (int i = 0; i < table.getColumnCount(); i++) {
                    String title = table.getColumnName(i);
                    int colW = table.getColumnModel().getColumn(i).getWidth();
                    int textW = fm.stringWidth(title != null ? title : "");
                    assertTrue(colW >= textW + 6,
                            context + " -> Cột bảng '" + title + "' bị ép quá nhỏ! colW=" + colW + " textW=" + textW);
                }
            }
            int lineH = table.getFontMetrics(table.getFont()).getHeight();
            for (int r = 0; r < table.getRowCount(); r++) {
                assertTrue(table.getRowHeight(r) >= lineH,
                        context + " -> Hàng " + r + " bảng bị cắt chữ theo chiều dọc!");
            }
            return;
        }

        LayoutManager lm = container.getLayout();
        boolean checkSiblings = !(lm instanceof CardLayout)
                && !(container instanceof JTabbedPane)
                && !(container instanceof JScrollPane)
                && !(container instanceof JViewport)
                && !(container instanceof JComboBox)
                && !(container instanceof JSpinner)
                && !(container instanceof JScrollBar);

        if (checkSiblings) {
            Component[] comps = container.getComponents();
            for (int i = 0; i < comps.length; i++) {
                Component a = comps[i];
                if (!a.isVisible() || a.getWidth() <= 0 || a.getHeight() <= 0)
                    continue;

                if (a instanceof AbstractButton btn && !(btn.getParent() instanceof JViewport)) {
                    Dimension pref = btn.getPreferredSize();
                    assertTrue(btn.getWidth() >= pref.width - 3,
                            context + " -> Nút '" + btn.getText() + "' bị cắt ngang! actualW=" + btn.getWidth()
                                    + " prefW=" + pref.width);
                    assertTrue(btn.getHeight() >= pref.height - 3,
                            context + " -> Nút '" + btn.getText() + "' bị cắt dọc! actualH=" + btn.getHeight()
                                    + " prefH=" + pref.height);
                }

                for (int j = i + 1; j < comps.length; j++) {
                    Component b = comps[j];
                    if (!b.isVisible() || b.getWidth() <= 0 || b.getHeight() <= 0)
                        continue;

                    Rectangle ra = a.getBounds();
                    Rectangle rb = b.getBounds();
                    if (ra.intersects(rb)) {
                        Rectangle inter = ra.intersection(rb);
                        if (inter.width > 1 && inter.height > 1) {
                            fail(context + " -> Hai thành phần bị đè lên nhau trong "
                                    + container.getClass().getSimpleName() + ": "
                                    + describe(a) + " " + ra + " vs " + describe(b) + " " + rb);
                        }
                    }
                }
            }
        }

        for (Component child : container.getComponents()) {
            if (child instanceof Container sub) {
                assertNoOverlapOrClipping(sub, context);
            }
        }
    }

    private static String describe(Component c) {
        if (c instanceof JLabel l)
            return "JLabel(" + l.getText() + ")";
        if (c instanceof AbstractButton b)
            return "Button(" + b.getText() + ")";
        return c.getClass().getSimpleName();
    }
}
