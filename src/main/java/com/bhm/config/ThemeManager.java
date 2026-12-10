package com.bhm.config;

import com.bhm.dao.SettingDao;
import com.bhm.ui.util.TableStyler;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.logging.Logger;

public class ThemeManager {
    private static final Logger LOGGER = Logger.getLogger(ThemeManager.class.getName());
    public static final double MIN_SCALE = 0.85;
    public static final double MAX_SCALE = 1.40;
    private static final double[] ZOOM_STEPS = {0.85, 0.90, 1.00, 1.10, 1.20, 1.30, 1.40};

    private static final String KEY_FONT_STYLE = "bhm.fontStyle";
    private static final String KEY_FONT_SIZE = "bhm.fontSize";
    private static final String KEY_BASE_PADDING = "bhm.basePadding";

    private static boolean isDark = false;
    private static double uiScale = 1.0;
    private static Font baseUiFont;

    public interface ThemeAware {
        void onThemeOrScaleChanged();
    }

    public static void initFromSettings() {
        try {
            SettingDao dao = new SettingDao();
            String theme = dao.findValue("app_theme");
            isDark = "DARK".equalsIgnoreCase(theme);
            String scaleStr = dao.findValue("ui_scale");
            if (scaleStr != null && !scaleStr.isBlank()) {
                uiScale = clampScale(Double.parseDouble(scaleStr.trim()));
            }
        } catch (Exception e) {
            LOGGER.warning("Dùng cài đặt giao diện mặc định: " + e.getMessage());
        }
        applyLafSetup();
    }

    private static void applyLafSetup() {
        if (baseUiFont == null) {
            // Capture the clean base UI font once before applying custom scale
            if (isDark) FlatDarkLaf.setup();
            else        FlatLightLaf.setup();
            Font f = UIManager.getFont("defaultFont");
            if (f == null) f = UIManager.getFont("Label.font");
            baseUiFont = (f != null) ? f : new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        }

        Font scaledDefault = baseUiFont.deriveFont(Font.PLAIN, Math.max(10f, Math.round(13f * uiScale)));
        UIManager.put("defaultFont", scaledDefault);

        if (isDark) FlatDarkLaf.setup();
        else        FlatLightLaf.setup();

        setupTableDefaults();
    }

    public static void applyLight(Window... windows) {
        isDark = false;
        applyLafSetup();
        refreshWindows(windows);
        saveSetting("app_theme", "LIGHT");
    }

    public static void applyDark(Window... windows) {
        isDark = true;
        applyLafSetup();
        refreshWindows(windows);
        saveSetting("app_theme", "DARK");
    }

    public static void toggle(Window... windows) {
        if (isDark) applyLight(windows);
        else        applyDark(windows);
    }

    public static void applyZoom(double newScale, Window... windows) {
        double clamped = clampScale(newScale);
        if (Math.abs(clamped - uiScale) < 0.001) return;
        uiScale = clamped;
        applyLafSetup();
        refreshWindows(windows);
        saveSetting("ui_scale", String.format(java.util.Locale.US, "%.2f", uiScale));
    }

    public static void zoomIn(Window... windows) {
        for (double step : ZOOM_STEPS) {
            if (step > uiScale + 0.01) {
                applyZoom(step, windows);
                return;
            }
        }
    }

    public static void zoomOut(Window... windows) {
        for (int i = ZOOM_STEPS.length - 1; i >= 0; i--) {
            if (ZOOM_STEPS[i] < uiScale - 0.01) {
                applyZoom(ZOOM_STEPS[i], windows);
                return;
            }
        }
    }

    public static void resetZoom(Window... windows) {
        applyZoom(1.0, windows);
    }

    public static double getUiScale() {
        return uiScale;
    }

    public static int getZoomPercent() {
        return (int) Math.round(uiScale * 100.0);
    }

    public static int scale(int px) {
        return Math.max(1, (int) Math.round(px * uiScale));
    }

    public static Font font(int style, float baseSize) {
        Font root = baseUiFont != null ? baseUiFont : new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        float targetSize = Math.max(9f, Math.round(baseSize * uiScale));
        return root.deriveFont(style, targetSize);
    }

    /**
     * Registers a scaled font on a Swing component so subsequent UI scale or theme updates refresh it automatically.
     */
    public static void registerFont(JComponent comp, int style, float baseSize) {
        comp.putClientProperty(KEY_FONT_STYLE, style);
        comp.putClientProperty(KEY_FONT_SIZE, baseSize);
        comp.setFont(font(style, baseSize));
    }

    /**
     * Registers base empty border padding so UI scale updates scale spacing cleanly.
     */
    public static void registerPadding(JComponent comp, int top, int left, int bottom, int right) {
        comp.putClientProperty(KEY_BASE_PADDING, new int[]{top, left, bottom, right});
        comp.setBorder(BorderFactory.createEmptyBorder(scale(top), scale(left), scale(bottom), scale(right)));
    }

    public static void setupTableDefaults() {
        Font scaledBody = font(Font.PLAIN, 13f);
        Font scaledBold = font(Font.BOLD, 13f);
        Font scaledSmall = font(Font.PLAIN, 12f);

        for (String key : List.of(
                "defaultFont", "Label.font", "Button.font", "ToggleButton.font",
                "TextField.font", "PasswordField.font", "TextArea.font",
                "ComboBox.font", "Spinner.font", "CheckBox.font", "RadioButton.font",
                "TabbedPane.font", "Table.font", "MenuItem.font", "Menu.font",
                "PopupMenu.font", "TitledBorder.font", "ToolTip.font", "List.font"
        )) {
            UIManager.put(key, key.equals("ToolTip.font") ? scaledSmall : scaledBody);
        }
        UIManager.put("TableHeader.font", scaledBold);

        Color gridColor = isDark ? new Color(68, 78, 94) : new Color(195, 206, 218);
        UIManager.put("Table.showVerticalLines", true);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.intercellSpacing", new Dimension(1, 1));
        UIManager.put("Table.gridColor", gridColor);
        UIManager.put("Table.rowHeight", scale(30));
        UIManager.put("TableHeader.showTrailingVerticalLine", true);
        UIManager.put("TableHeader.separatorColor", gridColor);
        UIManager.put("TableHeader.bottomSeparatorColor", gridColor);
    }

    public static boolean isDark() { return isDark; }

    public static Color accentBlue() {
        return isDark ? new Color(96, 165, 250) : new Color(30, 64, 175);
    }

    public static Color primaryButtonBg() {
        return new Color(37, 99, 235);
    }

    public static Color accentGreen() {
        return isDark ? new Color(74, 222, 128) : new Color(22, 163, 74);
    }

    public static Color accentRed() {
        return isDark ? new Color(248, 113, 113) : new Color(220, 38, 38);
    }

    public static Color mutedText() {
        return isDark ? new Color(160, 174, 192) : new Color(100, 116, 139);
    }

    public static Color softSurface() {
        return isDark ? new Color(45, 52, 64) : new Color(241, 245, 249);
    }

    public static Color cardBorderColor() {
        return isDark ? new Color(71, 85, 105) : new Color(203, 213, 225);
    }

    private static double clampScale(double val) {
        if (Double.isNaN(val) || Double.isInfinite(val)) return 1.0;
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, val));
    }

    private static void refreshWindows(Window[] windows) {
        Window[] targets = (windows != null && windows.length > 0) ? windows : Window.getWindows();
        for (Window w : targets) {
            if (w == null) continue;
            SwingUtilities.updateComponentTreeUI(w);
            applyTreeUpdates(w);
            if (w instanceof JDialog dlg && dlg.isResizable()) {
                Dimension pref = dlg.getPreferredSize();
                Dimension cur = dlg.getSize();
                Rectangle maxBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
                int maxW = (int) (maxBounds.width * 0.92);
                int maxH = (int) (maxBounds.height * 0.92);
                int targetW = Math.min(maxW, Math.max(cur.width, pref.width));
                int targetH = Math.min(maxH, Math.max(cur.height, pref.height));
                if (targetW != cur.width || targetH != cur.height) {
                    dlg.setSize(targetW, targetH);
                }
            }
            w.revalidate();
            w.repaint();
        }
    }

    private static void applyTreeUpdates(Component comp) {
        if (comp instanceof JComponent jc) {
            Object sizeObj = jc.getClientProperty(KEY_FONT_SIZE);
            if (sizeObj instanceof Number sizeNum) {
                Object styleObj = jc.getClientProperty(KEY_FONT_STYLE);
                int style = (styleObj instanceof Number n) ? n.intValue() : Font.PLAIN;
                jc.setFont(font(style, sizeNum.floatValue()));
            }
            Object padObj = jc.getClientProperty(KEY_BASE_PADDING);
            if (padObj instanceof int[] p && p.length == 4) {
                jc.setBorder(BorderFactory.createEmptyBorder(scale(p[0]), scale(p[1]), scale(p[2]), scale(p[3])));
            }
        }
        if (comp instanceof ThemeAware ta) {
            ta.onThemeOrScaleChanged();
        }
        if (comp instanceof JTable tbl) {
            TableStyler.refreshTableThemeAndScale(tbl);
        }
        if (comp instanceof Container container) {
            for (Component child : container.getComponents()) {
                applyTreeUpdates(child);
            }
        }
    }

    private static void saveSetting(String key, String value) {
        try {
            new SettingDao().upsert(key, value);
        } catch (Exception e) {
            LOGGER.warning("Không lưu được cài đặt " + key + ": " + e.getMessage());
        }
    }
}
