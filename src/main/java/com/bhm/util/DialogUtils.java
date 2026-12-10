package com.bhm.util;

import com.bhm.config.ThemeManager;

import javax.swing.*;
import java.awt.*;

public final class DialogUtils {
    private DialogUtils() {}

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Thành công", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Xác nhận",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static String prompt(Component parent, String message, String defaultValue) {
        return JOptionPane.showInputDialog(parent, message, defaultValue);
    }

    public static void showException(Component parent, Exception e) {
        showError(parent, "Đã xảy ra lỗi: " + e.getMessage());
    }

    /**
     * Bọc nội dung form vào JScrollPane không viền để khi thu nhỏ hộp thoại, mở trên màn hình nhỏ
     * hoặc phóng to chữ, nội dung vẫn cuộn mượt mà và không bị cắt mất trường nhập / nút bấm.
     */
    public static JScrollPane wrapScrollable(JComponent content) {
        JPanel holder = new ScrollableContentPanel(content);
        JScrollPane sp = new JScrollPane(holder);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getHorizontalScrollBar().setUnitIncrement(16);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        return sp;
    }

    /**
     * Cấu hình JDialog form tự động co giãn, giữ giới hạn hợp lý theo kích thước màn hình
     * và cho phép kéo giãn kích thước.
     */
    public static void configureResponsiveDialog(JDialog dialog, Window parent, int baseMinWidth, int baseMinHeight) {
        dialog.setResizable(true);
        dialog.pack();

        Rectangle bounds = getSafeScreenBounds(parent);
        int maxW = (int) (bounds.width * 0.92);
        int maxH = (int) (bounds.height * 0.92);

        Dimension pref = dialog.getPreferredSize();
        int minW = Math.min(maxW, ThemeManager.scale(baseMinWidth));
        int minH = Math.min(maxH, ThemeManager.scale(baseMinHeight));
        dialog.setMinimumSize(new Dimension(minW, minH));

        int w = Math.min(maxW, Math.max(minW, pref.width + ThemeManager.scale(24)));
        int h = Math.min(maxH, Math.max(minH, pref.height + ThemeManager.scale(16)));
        dialog.setSize(w, h);
        dialog.setLocationRelativeTo(parent);
    }

    /**
     * Cấu hình JDialog có kích thước khởi tạo cụ thể (ví dụ bảng danh sách) và giới hạn an toàn theo màn hình.
     */
    public static void configureSizedDialog(JDialog dialog, Window parent,
            int basePrefW, int basePrefH, int baseMinW, int baseMinH) {
        dialog.setResizable(true);

        Rectangle bounds = getSafeScreenBounds(parent);
        int maxW = (int) (bounds.width * 0.94);
        int maxH = (int) (bounds.height * 0.92);

        int minW = Math.min(maxW, ThemeManager.scale(baseMinW));
        int minH = Math.min(maxH, ThemeManager.scale(baseMinH));
        dialog.setMinimumSize(new Dimension(minW, minH));

        int w = Math.min(maxW, Math.max(minW, ThemeManager.scale(basePrefW)));
        int h = Math.min(maxH, Math.max(minH, ThemeManager.scale(basePrefH)));
        dialog.setSize(w, h);
        dialog.setLocationRelativeTo(parent);
    }

    private static Rectangle getSafeScreenBounds(Window parent) {
        try {
            if (parent != null && parent.getGraphicsConfiguration() != null) {
                Rectangle b = parent.getGraphicsConfiguration().getBounds();
                Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(parent.getGraphicsConfiguration());
                return new Rectangle(
                        b.x + insets.left,
                        b.y + insets.top,
                        Math.max(400, b.width - insets.left - insets.right),
                        Math.max(300, b.height - insets.top - insets.bottom)
                );
            }
            return GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        } catch (Exception e) {
            return new Rectangle(0, 0, 1280, 800);
        }
    }

    private static class ScrollableContentPanel extends JPanel implements Scrollable {
        ScrollableContentPanel(JComponent inner) {
            super(new BorderLayout());
            setOpaque(false);
            add(inner, BorderLayout.CENTER);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 20;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 60;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            if (getParent() instanceof JViewport vp) {
                return vp.getWidth() >= getMinimumSize().width;
            }
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
