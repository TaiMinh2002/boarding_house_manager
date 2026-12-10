package com.bhm.ui.component;

import com.bhm.config.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class StatCard extends JPanel implements ThemeManager.ThemeAware {
    private final Color accentColor;
    private final JLabel titleLabel;
    private final JLabel valueLabel;
    private final JLabel subtitleLabel;

    public StatCard(String title, String value, String subtitle, Color accentColor) {
        this.accentColor = accentColor;
        setLayout(new BorderLayout(0, ThemeManager.scale(4)));
        applyCardBorderAndColors();

        titleLabel = new JLabel(title);
        titleLabel.setToolTipText(title);
        ThemeManager.registerFont(titleLabel, Font.BOLD, 13f);
        titleLabel.setForeground(accentColor);

        valueLabel = new JLabel(value);
        valueLabel.setToolTipText(value);
        ThemeManager.registerFont(valueLabel, Font.BOLD, 24f);

        subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setToolTipText(subtitle);
        ThemeManager.registerFont(subtitleLabel, Font.PLAIN, 12f);
        subtitleLabel.setForeground(ThemeManager.mutedText());

        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(subtitleLabel, BorderLayout.SOUTH);

        setMinimumSize(new Dimension(ThemeManager.scale(170), ThemeManager.scale(92)));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                fitLabelsToWidth();
            }
        });
    }

    public void updateValue(String value) {
        valueLabel.setText(value);
        valueLabel.setToolTipText(value);
        fitLabelsToWidth();
    }

    public void updateSubtitle(String subtitle) {
        subtitleLabel.setText(subtitle);
        subtitleLabel.setToolTipText(subtitle);
        fitLabelsToWidth();
    }

    private void applyCardBorderAndColors() {
        int v = ThemeManager.scale(12);
        int h = ThemeManager.scale(14);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 2, true),
                BorderFactory.createEmptyBorder(v, h, v, h)
        ));
        setBackground(UIManager.getColor("Panel.background"));
    }

    private void fitLabelsToWidth() {
        Insets ins = getInsets();
        int availW = getWidth() - ins.left - ins.right;
        if (availW <= 20) return;

        fitLabelFont(valueLabel, Font.BOLD, 24f, 14f, availW);
        fitLabelFont(titleLabel, Font.BOLD, 13f, 10.5f, availW);
        fitLabelFont(subtitleLabel, Font.PLAIN, 12f, 10f, availW);
    }

    private void fitLabelFont(JLabel label, int style, float maxBaseSize, float minBaseSize, int availW) {
        String text = label.getText();
        if (text == null || text.isEmpty()) return;
        float size = maxBaseSize;
        while (size > minBaseSize) {
            Font candidate = ThemeManager.font(style, size);
            int strW = label.getFontMetrics(candidate).stringWidth(text);
            if (strW <= availW) {
                label.setFont(candidate);
                return;
            }
            size -= 1f;
        }
        label.setFont(ThemeManager.font(style, minBaseSize));
    }

    @Override
    public void onThemeOrScaleChanged() {
        applyCardBorderAndColors();
        subtitleLabel.setForeground(ThemeManager.mutedText());
        setMinimumSize(new Dimension(ThemeManager.scale(170), ThemeManager.scale(92)));
        fitLabelsToWidth();
    }
}
