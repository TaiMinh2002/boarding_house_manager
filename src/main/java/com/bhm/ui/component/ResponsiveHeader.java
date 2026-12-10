package com.bhm.ui.component;

import javax.swing.*;
import java.awt.*;

/**
 * Header đáp ứng linh hoạt:
 * - Khi màn hình đủ rộng: Tiêu đề nằm bên trái, thanh nút thao tác nằm bên phải trên cùng 1 hàng.
 * - Khi thu nhỏ màn hình hoặc phóng chữ lớn: Tự động tách xuống hàng dưới và tự động wrap nút,
 *   tuyệt đối không đè chữ lên nhau và không mất nút.
 */
public class ResponsiveHeader extends JPanel {
    private final JComponent titleComponent;
    private final WrapPanel actionsPanel;
    private final int hgap;
    private final int vgap;
    private int lastLayoutWidth = -1;

    public ResponsiveHeader(JComponent titleComponent, WrapPanel actionsPanel) {
        this(titleComponent, actionsPanel, 10, 6);
    }

    public ResponsiveHeader(JComponent titleComponent, WrapPanel actionsPanel, int hgap, int vgap) {
        this.titleComponent = titleComponent;
        this.actionsPanel = actionsPanel;
        this.hgap = hgap;
        this.vgap = vgap;

        setOpaque(false);
        if (actionsPanel != null) {
            actionsPanel.setAutoRevalidateOnWidthChange(false);
        }
        setLayout(new HeaderLayout());
        add(titleComponent);
        if (actionsPanel != null) {
            add(actionsPanel);
        }
    }

    public WrapPanel getActionsPanel() {
        return actionsPanel;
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
        if (widthChanged && width > 0 && width != lastLayoutWidth) {
            lastLayoutWidth = width;
            int neededH = getLayout().preferredLayoutSize(this).height;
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

    private int resolveAvailableWidth() {
        int w = getWidth();
        if (w > 0) return w;
        Container p = getParent();
        if (p != null && p.getWidth() > 0) {
            Insets pi = p.getInsets();
            int pw = p.getWidth() - pi.left - pi.right;
            if (pw > 0) return pw;
        }
        return Integer.MAX_VALUE;
    }

    private Dimension measureTitleForWidth(int maxW) {
        Dimension pref = titleComponent.getPreferredSize();
        if (maxW == Integer.MAX_VALUE || pref.width <= maxW) {
            return pref;
        }
        if (titleComponent instanceof JLabel lbl && lbl.getText() != null
                && lbl.getText().trim().toLowerCase().startsWith("<html>")) {
            // Allow HTML labels to wrap cleanly within maxW
            javax.swing.text.View v = (javax.swing.text.View) lbl.getClientProperty("html");
            if (v != null) {
                v.setSize(maxW, 0);
                return new Dimension(maxW, (int) Math.ceil(v.getPreferredSpan(javax.swing.text.View.Y_AXIS)));
            }
        }
        return new Dimension(maxW, pref.height);
    }

    private class HeaderLayout implements LayoutManager {
        @Override
        public void addLayoutComponent(String name, Component comp) {}

        @Override
        public void removeLayoutComponent(Component comp) {}

        @Override
        public Dimension preferredLayoutSize(Container parent) {
            Insets insets = parent.getInsets();
            int availW = resolveAvailableWidth();
            int innerMaxW = (availW == Integer.MAX_VALUE)
                    ? Integer.MAX_VALUE
                    : Math.max(1, availW - insets.left - insets.right);

            Dimension titlePref = titleComponent.getPreferredSize();
            if (actionsPanel == null || actionsPanel.getComponentCount() == 0) {
                Dimension tDim = measureTitleForWidth(innerMaxW);
                return new Dimension(
                        tDim.width + insets.left + insets.right,
                        tDim.height + insets.top + insets.bottom
                );
            }

            Dimension actionsSingle = actionsPanel.getSingleRowPreferredSize();
            if (innerMaxW == Integer.MAX_VALUE || titlePref.width + hgap + actionsSingle.width <= innerMaxW) {
                int w = titlePref.width + hgap + actionsSingle.width + insets.left + insets.right;
                int h = Math.max(titlePref.height, actionsSingle.height) + insets.top + insets.bottom;
                return new Dimension(w, h);
            }

            // Stacked layout
            Dimension titleWrapped = measureTitleForWidth(innerMaxW);
            int actionsH = actionsPanel.getPreferredHeightForWidth(innerMaxW);
            return new Dimension(
                    Math.max(titleWrapped.width, innerMaxW) + insets.left + insets.right,
                    titleWrapped.height + vgap + actionsH + insets.top + insets.bottom
            );
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            Insets insets = parent.getInsets();
            Dimension titleMin = titleComponent.getMinimumSize();
            int h = titleMin.height + insets.top + insets.bottom;
            return new Dimension(Math.min(220, Math.max(100, titleMin.width + insets.left + insets.right)), h);
        }

        @Override
        public void layoutContainer(Container parent) {
            Insets insets = parent.getInsets();
            int innerW = Math.max(1, parent.getWidth() - insets.left - insets.right);
            int x0 = insets.left;
            int y0 = insets.top;

            Dimension titlePref = titleComponent.getPreferredSize();
            if (actionsPanel == null || actionsPanel.getComponentCount() == 0) {
                Dimension tDim = measureTitleForWidth(innerW);
                titleComponent.setBounds(x0, y0, innerW, tDim.height);
                return;
            }

            Dimension actionsSingle = actionsPanel.getSingleRowPreferredSize();
            if (titlePref.width + hgap + actionsSingle.width <= innerW) {
                if (actionsPanel.getAlign() != FlowLayout.RIGHT) {
                    actionsPanel.setAlign(FlowLayout.RIGHT);
                }
                int rowH = Math.max(titlePref.height, actionsSingle.height);
                int titleY = y0 + (rowH - titlePref.height) / 2;
                int actionsY = y0 + (rowH - actionsSingle.height) / 2;
                titleComponent.setBounds(x0, titleY, titlePref.width, titlePref.height);
                int actionsX = x0 + innerW - actionsSingle.width;
                actionsPanel.setBounds(actionsX, actionsY, actionsSingle.width, actionsSingle.height);
            } else {
                if (actionsPanel.getAlign() != FlowLayout.LEFT) {
                    actionsPanel.setAlign(FlowLayout.LEFT);
                }
                Dimension titleWrapped = measureTitleForWidth(innerW);
                titleComponent.setBounds(x0, y0, innerW, titleWrapped.height);
                int actionsH = actionsPanel.getPreferredHeightForWidth(innerW);
                actionsPanel.setBounds(x0, y0 + titleWrapped.height + vgap, innerW, actionsH);
            }
        }
    }
}
