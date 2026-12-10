package com.bhm.ui.component;

import javax.swing.*;
import java.awt.*;

/**
 * Panel tự động xuống dòng các thành phần con (nút bấm, bộ lọc) theo đúng chiều rộng hiện có,
 * khắc phục nhược điểm của FlowLayout mặc định (luôn báo chiều cao 1 dòng khiến hàng 2 bị cắt mất).
 */
public class WrapPanel extends JPanel implements Scrollable {
    private boolean autoRevalidateOnWidthChange = true;
    private int lastLayoutWidth = -1;

    public WrapPanel() {
        this(FlowLayout.LEFT, 8, 6);
    }

    public WrapPanel(int align, int hgap, int vgap) {
        super(new WrapLayout(align, hgap, vgap));
        setOpaque(false);
    }

    public void setAlign(int align) {
        if (getLayout() instanceof FlowLayout fl && fl.getAlignment() != align) {
            fl.setAlignment(align);
            revalidate();
        }
    }

    public int getAlign() {
        return (getLayout() instanceof FlowLayout fl) ? fl.getAlignment() : FlowLayout.LEFT;
    }

    /** Chiều rộng và chiều cao nếu xếp toàn bộ thành phần trên 1 hàng duy nhất. */
    public Dimension getSingleRowPreferredSize() {
        if (getLayout() instanceof WrapLayout wl) {
            return wl.layoutSizeForWidth(this, Integer.MAX_VALUE, true);
        }
        return getPreferredSize();
    }

    /** Chiều cao cần thiết khi đặt vào một chiều rộng cụ thể. */
    public int getPreferredHeightForWidth(int width) {
        if (getLayout() instanceof WrapLayout wl) {
            return wl.layoutSizeForWidth(this, width, true).height;
        }
        return getPreferredSize().height;
    }

    @Override
    public Dimension getMaximumSize() {
        Dimension pref = getPreferredSize();
        return new Dimension(Integer.MAX_VALUE, pref.height);
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        boolean widthChanged = width != getWidth();
        super.setBounds(x, y, width, height);
        if (autoRevalidateOnWidthChange && widthChanged && width > 0 && width != lastLayoutWidth) {
            lastLayoutWidth = width;
            int neededH = getPreferredHeightForWidth(width);
            if (neededH != height) {
                SwingUtilities.invokeLater(() -> {
                    revalidate();
                    Container p = getParent();
                    if (p != null) {
                        p.revalidate();
                    }
                });
            }
        }
    }

    public void setAutoRevalidateOnWidthChange(boolean enabled) {
        this.autoRevalidateOnWidthChange = enabled;
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 72;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }

    public static class WrapLayout extends FlowLayout {
        public WrapLayout() {
            super(LEFT, 8, 6);
        }

        public WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension min = layoutSize(target, false);
            Insets insets = target.getInsets();
            int widestChild = 0;
            synchronized (target.getTreeLock()) {
                for (int i = 0; i < target.getComponentCount(); i++) {
                    Component c = target.getComponent(i);
                    if (c.isVisible()) {
                        widestChild = Math.max(widestChild, c.getMinimumSize().width);
                    }
                }
            }
            min.width = Math.min(min.width, widestChild + insets.left + insets.right + getHgap() * 2);
            return min;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            int targetWidth = resolveAvailableWidth(target);
            return layoutSizeForWidth(target, targetWidth, preferred);
        }

        private int resolveAvailableWidth(Container target) {
            Container parent = target.getParent();
            if (parent instanceof JViewport vp) {
                int w = vp.getExtentSize().width;
                if (w > 0) return w;
            }
            int w = target.getWidth();
            if (w > 0) return w;
            if (parent != null && parent.getWidth() > 0) {
                Insets pi = parent.getInsets();
                int pw = parent.getWidth() - pi.left - pi.right;
                if (pw > 0) return pw;
            }
            return Integer.MAX_VALUE;
        }

        public Dimension layoutSizeForWidth(Container target, int targetWidth, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int horizontalInsetsAndGap = insets.left + insets.right + hgap * 2;
                int maxWidth = (targetWidth == Integer.MAX_VALUE)
                        ? Integer.MAX_VALUE
                        : Math.max(1, targetWidth - horizontalInsetsAndGap);

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;
                int visibleCount = 0;

                int nmembers = target.getComponentCount();
                for (int i = 0; i < nmembers; i++) {
                    Component m = target.getComponent(i);
                    if (!m.isVisible()) continue;
                    visibleCount++;
                    Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                    if (rowWidth > 0 && rowWidth + hgap + d.width > maxWidth) {
                        dim.width = Math.max(dim.width, rowWidth);
                        dim.height += rowHeight + vgap;
                        rowWidth = d.width;
                        rowHeight = d.height;
                    } else {
                        rowWidth = (rowWidth == 0) ? d.width : (rowWidth + hgap + d.width);
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }

                dim.width = Math.max(dim.width, rowWidth);
                dim.height += rowHeight;

                if (visibleCount > 0) {
                    dim.width += horizontalInsetsAndGap;
                    dim.height += insets.top + insets.bottom + vgap * 2;
                } else {
                    dim.width += insets.left + insets.right;
                    dim.height += insets.top + insets.bottom;
                }
                return dim;
            }
        }
    }
}
