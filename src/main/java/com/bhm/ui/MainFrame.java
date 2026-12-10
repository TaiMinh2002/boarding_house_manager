package com.bhm.ui;

import com.bhm.config.ThemeManager;
import com.bhm.ui.panel.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame implements ThemeManager.ThemeAware {
    private static final int SIDEBAR_EXPANDED_WIDTH = 224;
    private static final int SIDEBAR_COLLAPSED_WIDTH = 66;
    private static final Color SIDEBAR_BG = new Color(36, 41, 51);
    private static final Color SIDEBAR_BTN_IDLE = new Color(36, 41, 51);
    private static final Color SIDEBAR_BTN_ACTIVE = new Color(59, 130, 246);
    private static final Color SIDEBAR_BTN_SUBTLE = new Color(55, 65, 81);

    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final BuildingPanel buildingPanel = new BuildingPanel();
    private final RoomPanel roomPanel = new RoomPanel();
    private final TenantPanel tenantPanel = new TenantPanel();
    private final ContractPanel contractPanel = new ContractPanel();
    private final BillingPanel billingPanel = new BillingPanel();
    private final SettingPanel settingPanel = new SettingPanel();

    private final JPanel contentArea = new JPanel(new CardLayout());
    private final List<NavEntry> navEntries = new ArrayList<>();

    private JPanel sidebar;
    private JPanel topBar;
    private JLabel lblAppTitle;
    private JButton btnToggleSidebar;
    private JButton btnTheme;
    private JPanel zoomBar;
    private JButton btnZoomOut;
    private JButton btnZoomReset;
    private JButton btnZoomIn;
    private JButton activeBtn;

    private boolean sidebarCollapsed = false;
    private boolean autoCollapsed = false;
    private boolean userPinnedExpanded = false;

    private static class NavEntry {
        final JButton button;
        final String icon;
        final String text;

        NavEntry(JButton button, String icon, String text, String cardName) {
            this.button = button;
            this.icon = icon;
            this.text = text;
        }
    }

    public MainFrame() {
        super("Quản lý Chung cư mini & Căn hộ dịch vụ — Dữ liệu mô phỏng");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        applyInitialWindowBounds();
        initContent();
        initSidebar();
        installZoomShortcuts();
        installResizeResponsiveness();
    }

    private void applyInitialWindowBounds() {
        Rectangle maxBounds;
        try {
            maxBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        } catch (Exception e) {
            maxBounds = new Rectangle(0, 0, 1280, 800);
        }
        int minW = Math.min(maxBounds.width, ThemeManager.scale(760));
        int minH = Math.min(maxBounds.height, ThemeManager.scale(520));
        setMinimumSize(new Dimension(minW, minH));

        int w = Math.min(maxBounds.width, ThemeManager.scale(1280));
        int h = Math.min(maxBounds.height, ThemeManager.scale(820));
        setSize(Math.max(minW, w), Math.max(minH, h));
        setLocationRelativeTo(null);
    }

    private void initContent() {
        contentArea.add(dashboardPanel, "DASHBOARD");
        contentArea.add(buildingPanel, "BUILDINGS");
        contentArea.add(roomPanel, "ROOMS");
        contentArea.add(tenantPanel, "TENANTS");
        contentArea.add(contractPanel, "CONTRACTS");
        contentArea.add(billingPanel, "BILLING");
        contentArea.add(settingPanel, "SETTINGS");
    }

    private void initSidebar() {
        sidebar = new JPanel(new BorderLayout(0, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(60, 70, 85)));

        // Top bar: App brand + Collapse button
        topBar = new JPanel(new BorderLayout(6, 0));
        topBar.setBackground(SIDEBAR_BG);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(60, 70, 85)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        lblAppTitle = new JLabel("🏢 BHM Manager");
        lblAppTitle.setForeground(Color.WHITE);
        ThemeManager.registerFont(lblAppTitle, Font.BOLD, 14f);

        btnToggleSidebar = new JButton("◀");
        btnToggleSidebar.setToolTipText("Thu gọn / Mở rộng menu bên");
        styleControlButton(btnToggleSidebar, SIDEBAR_BTN_SUBTLE);
        btnToggleSidebar.setPreferredSize(new Dimension(ThemeManager.scale(34), ThemeManager.scale(30)));
        btnToggleSidebar.addActionListener(e -> {
            sidebarCollapsed = !sidebarCollapsed;
            autoCollapsed = false;
            userPinnedExpanded = !sidebarCollapsed;
            updateSidebarMode();
        });

        topBar.add(lblAppTitle, BorderLayout.CENTER);
        topBar.add(btnToggleSidebar, BorderLayout.EAST);
        sidebar.add(topBar, BorderLayout.NORTH);

        // Middle scrollable navigation list
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBackground(SIDEBAR_BG);
        navList.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));

        String[][] navItems = {
                { "📊", "Tổng quan", "DASHBOARD" },
                { "🏢", "Quản lý Tòa nhà", "BUILDINGS" },
                { "🏠", "Quản lý Căn hộ", "ROOMS" },
                { "👤", "Quản lý Cư dân", "TENANTS" },
                { "📄", "Hợp đồng thuê", "CONTRACTS" },
                { "⚡", "Chốt điện nước & HĐ", "BILLING" },
                { "⚙️", "Báo cáo & Cài đặt", "SETTINGS" }
        };

        JButton firstBtn = null;
        for (String[] item : navItems) {
            JButton btn = makeSidebarButton(item[0], item[1], item[2]);
            navList.add(btn);
            navList.add(Box.createVerticalStrut(4));
            if (firstBtn == null)
                firstBtn = btn;
        }
        navList.add(Box.createVerticalGlue());

        JScrollPane navScroll = new JScrollPane(navList);
        navScroll.setBorder(BorderFactory.createEmptyBorder());
        navScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        navScroll.getVerticalScrollBar().setUnitIncrement(14);
        navScroll.setBackground(SIDEBAR_BG);
        navScroll.getViewport().setBackground(SIDEBAR_BG);
        sidebar.add(navScroll, BorderLayout.CENTER);

        // Bottom controls: Zoom + Theme toggle
        JPanel bottomBar = new JPanel();
        bottomBar.setLayout(new BoxLayout(bottomBar, BoxLayout.Y_AXIS));
        bottomBar.setBackground(SIDEBAR_BG);
        bottomBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(60, 70, 85)),
                BorderFactory.createEmptyBorder(10, 8, 12, 8)));

        zoomBar = new JPanel(new GridLayout(1, 3, 4, 0));
        zoomBar.setOpaque(false);
        zoomBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, ThemeManager.scale(34)));

        btnZoomOut = new JButton("−");
        btnZoomOut.setToolTipText("Thu nhỏ giao diện (Ctrl/Cmd -)");
        styleControlButton(btnZoomOut, SIDEBAR_BTN_SUBTLE);
        btnZoomOut.addActionListener(e -> ThemeManager.zoomOut(this));

        btnZoomReset = new JButton(ThemeManager.getZoomPercent() + "%");
        btnZoomReset.setToolTipText("Khôi phục tỷ lệ 100% (Ctrl/Cmd 0)");
        styleControlButton(btnZoomReset, SIDEBAR_BTN_SUBTLE);
        btnZoomReset.addActionListener(e -> ThemeManager.resetZoom(this));

        btnZoomIn = new JButton("+");
        btnZoomIn.setToolTipText("Phóng to giao diện (Ctrl/Cmd +)");
        styleControlButton(btnZoomIn, SIDEBAR_BTN_SUBTLE);
        btnZoomIn.addActionListener(e -> ThemeManager.zoomIn(this));

        zoomBar.add(btnZoomOut);
        zoomBar.add(btnZoomReset);
        zoomBar.add(btnZoomIn);

        btnTheme = new JButton("🌓 Sáng / Tối");
        btnTheme.setToolTipText("Đổi giao diện Sáng / Tối");
        styleNavButton(btnTheme, SIDEBAR_BTN_SUBTLE);
        btnTheme.addActionListener(e -> ThemeManager.toggle(this));

        bottomBar.add(zoomBar);
        bottomBar.add(Box.createVerticalStrut(6));
        bottomBar.add(btnTheme);
        sidebar.add(bottomBar, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(contentArea, BorderLayout.CENTER);

        updateSidebarMode();
        if (firstBtn != null)
            firstBtn.doClick();
    }

    private JButton makeSidebarButton(String icon, String text, String cardName) {
        JButton btn = new JButton(icon + "  " + text);
        btn.setToolTipText(text);
        styleNavButton(btn, SIDEBAR_BTN_IDLE);
        navEntries.add(new NavEntry(btn, icon, text, cardName));

        btn.addActionListener(e -> {
            switchTo(cardName);
            if (activeBtn != null) {
                activeBtn.setBackground(SIDEBAR_BTN_IDLE);
            }
            btn.setBackground(SIDEBAR_BTN_ACTIVE);
            activeBtn = btn;

            switch (cardName) {
                case "DASHBOARD" -> dashboardPanel.refresh();
                case "BUILDINGS" -> buildingPanel.refresh();
                case "ROOMS" -> roomPanel.refresh();
                case "TENANTS" -> tenantPanel.refresh();
                case "CONTRACTS" -> contractPanel.refresh();
                case "BILLING" -> billingPanel.refresh();
                case "SETTINGS" -> settingPanel.refresh();
            }
        });
        return btn;
    }

    private void styleNavButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        ThemeManager.registerFont(btn, Font.PLAIN, 13f);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        applyNavButtonDimensions(btn);
    }

    private void applyNavButtonDimensions(JButton btn) {
        int h = ThemeManager.scale(42);
        btn.setPreferredSize(null);
        if (sidebarCollapsed) {
            btn.setHorizontalAlignment(SwingConstants.CENTER);
            btn.setBorder(BorderFactory.createEmptyBorder(0, ThemeManager.scale(4), 0, ThemeManager.scale(4)));
        } else {
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setBorder(BorderFactory.createEmptyBorder(0, ThemeManager.scale(12), 0, ThemeManager.scale(10)));
        }
        int naturalW = btn.getPreferredSize().width;
        int minW = Math.max(ThemeManager.scale(44), naturalW);
        btn.setMinimumSize(new Dimension(minW, h));
        btn.setPreferredSize(new Dimension(minW, h));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private void styleControlButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        ThemeManager.registerFont(btn, Font.BOLD, 12f);
        btn.setMargin(new Insets(2, 4, 2, 4));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void updateSidebarMode() {
        lblAppTitle.setVisible(!sidebarCollapsed);
        btnToggleSidebar.setText(sidebarCollapsed ? "▶" : "◀");
        btnToggleSidebar.setPreferredSize(new Dimension(ThemeManager.scale(34), ThemeManager.scale(30)));
        if (topBar != null) {
            topBar.removeAll();
            if (sidebarCollapsed) {
                topBar.add(btnToggleSidebar, BorderLayout.CENTER);
            } else {
                topBar.add(lblAppTitle, BorderLayout.CENTER);
                topBar.add(btnToggleSidebar, BorderLayout.EAST);
            }
            topBar.revalidate();
        }

        int maxBtnPrefW = 0;
        for (NavEntry entry : navEntries) {
            entry.button.setText(sidebarCollapsed ? entry.icon : (entry.icon + "  " + entry.text));
            applyNavButtonDimensions(entry.button);
            maxBtnPrefW = Math.max(maxBtnPrefW, entry.button.getPreferredSize().width);
        }

        btnTheme.setText(sidebarCollapsed ? "🌓" : "🌓 Sáng / Tối");
        applyNavButtonDimensions(btnTheme);
        maxBtnPrefW = Math.max(maxBtnPrefW, btnTheme.getPreferredSize().width);

        if (sidebarCollapsed) {
            zoomBar.setLayout(new GridLayout(3, 1, 0, 4));
            int btnH = Math.max(ThemeManager.scale(26), btnZoomReset.getPreferredSize().height);
            int totalH = btnH * 3 + 8;
            zoomBar.setMinimumSize(new Dimension(ThemeManager.scale(44), totalH));
            zoomBar.setPreferredSize(new Dimension(ThemeManager.scale(48), totalH));
            zoomBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, totalH));
        } else {
            zoomBar.setLayout(new GridLayout(1, 3, 4, 0));
            int btnH = Math.max(ThemeManager.scale(30), btnZoomReset.getPreferredSize().height);
            zoomBar.setMinimumSize(new Dimension(ThemeManager.scale(140), btnH));
            zoomBar.setPreferredSize(new Dimension(ThemeManager.scale(SIDEBAR_EXPANDED_WIDTH - 20), btnH));
            zoomBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnH));
        }
        btnZoomReset.setText(ThemeManager.getZoomPercent() + "%");

        int baseW = ThemeManager.scale(sidebarCollapsed ? SIDEBAR_COLLAPSED_WIDTH : SIDEBAR_EXPANDED_WIDTH);
        int targetW = Math.max(baseW, maxBtnPrefW + ThemeManager.scale(22));
        sidebar.setPreferredSize(new Dimension(targetW, 0));
        sidebar.setMinimumSize(new Dimension(targetW, 0));

        zoomBar.invalidate();
        if (zoomBar.getParent() != null) {
            zoomBar.getParent().invalidate();
        }
        sidebar.invalidate();
        sidebar.revalidate();
        sidebar.repaint();
        revalidate();
    }

    private void installResizeResponsiveness() {
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = getWidth();
                int collapseAt = ThemeManager.scale(920);
                int expandAt = ThemeManager.scale(1020);
                if (!userPinnedExpanded && !sidebarCollapsed && w < collapseAt) {
                    sidebarCollapsed = true;
                    autoCollapsed = true;
                    updateSidebarMode();
                } else if (autoCollapsed && w >= expandAt) {
                    sidebarCollapsed = false;
                    autoCollapsed = false;
                    updateSidebarMode();
                }
            }
        });
    }

    private void installZoomShortcuts() {
        JRootPane root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();
        int mask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, mask), "bhm.zoomIn");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_PLUS, mask), "bhm.zoomIn");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ADD, mask), "bhm.zoomIn");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, mask | InputEvent.SHIFT_DOWN_MASK), "bhm.zoomIn");

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, mask), "bhm.zoomOut");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SUBTRACT, mask), "bhm.zoomOut");

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_0, mask), "bhm.zoomReset");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD0, mask), "bhm.zoomReset");

        am.put("bhm.zoomIn", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ThemeManager.zoomIn(MainFrame.this);
            }
        });
        am.put("bhm.zoomOut", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ThemeManager.zoomOut(MainFrame.this);
            }
        });
        am.put("bhm.zoomReset", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ThemeManager.resetZoom(MainFrame.this);
            }
        });
    }

    private void switchTo(String cardName) {
        ((CardLayout) contentArea.getLayout()).show(contentArea, cardName);
    }

    @Override
    public void onThemeOrScaleChanged() {
        // Giữ nguyên bảng màu sidebar tối thanh lịch kể cả khi updateComponentTreeUI
        // chạy
        sidebar.setBackground(SIDEBAR_BG);
        for (NavEntry entry : navEntries) {
            entry.button.setBackground(entry.button == activeBtn ? SIDEBAR_BTN_ACTIVE : SIDEBAR_BTN_IDLE);
            entry.button.setForeground(Color.WHITE);
        }
        btnTheme.setBackground(SIDEBAR_BTN_SUBTLE);
        btnTheme.setForeground(Color.WHITE);
        btnToggleSidebar.setBackground(SIDEBAR_BTN_SUBTLE);
        btnToggleSidebar.setForeground(Color.WHITE);
        btnZoomOut.setBackground(SIDEBAR_BTN_SUBTLE);
        btnZoomOut.setForeground(Color.WHITE);
        btnZoomReset.setBackground(SIDEBAR_BTN_SUBTLE);
        btnZoomReset.setForeground(Color.WHITE);
        btnZoomIn.setBackground(SIDEBAR_BTN_SUBTLE);
        btnZoomIn.setForeground(Color.WHITE);

        Rectangle maxBounds;
        try {
            maxBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        } catch (Exception e) {
            maxBounds = new Rectangle(0, 0, 1280, 800);
        }
        int minW = Math.min(maxBounds.width, ThemeManager.scale(760));
        int minH = Math.min(maxBounds.height, ThemeManager.scale(520));
        setMinimumSize(new Dimension(minW, minH));

        updateSidebarMode();
    }
}
