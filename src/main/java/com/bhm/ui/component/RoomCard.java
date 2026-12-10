package com.bhm.ui.component;

import com.bhm.config.ThemeManager;
import com.bhm.model.Room;
import com.bhm.util.CurrencyUtils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class RoomCard extends JPanel implements ThemeManager.ThemeAware {
    private static final Color COLOR_AVAILABLE   = new Color(40, 167, 69);
    private static final Color COLOR_OCCUPIED    = new Color(37, 99, 235);
    private static final Color COLOR_MAINTENANCE = new Color(108, 117, 125);

    private final Room room;
    private final JLabel buildingLabel;
    private final JLabel numLabel;
    private final JLabel statusLabel;
    private final JLabel priceLabel;
    private final JLabel floorLabel;

    private Runnable onSelect;
    private Runnable onDoubleClick;
    private boolean selected = false;

    public RoomCard(Room room) {
        this.room = room;
        setLayout(new MigLayout("insets 8 10 8 10, gapy 4, fillx, wrap 1", "[grow, center]"));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        String buildingPrefix = (room.getBuildingName() != null && !room.getBuildingName().isEmpty())
                ? room.getBuildingName() + " · " : "";
        String subTitle = buildingPrefix + room.getRoomTypeLabel();
        String tooltip = (room.getBuildingName() != null && !room.getBuildingName().isEmpty()
                ? "[" + room.getBuildingName() + "] " : "")
                + "Căn hộ " + room.getRoomNumber() + " · " + room.getRoomTypeLabel()
                + " · " + room.getStatusLabel() + " · " + CurrencyUtils.format(room.getBasePrice());
        setToolTipText(tooltip);

        buildingLabel = new JLabel(subTitle, SwingConstants.CENTER);
        ThemeManager.registerFont(buildingLabel, Font.PLAIN, 11f);
        buildingLabel.setToolTipText(subTitle);

        numLabel = new JLabel("Căn " + room.getRoomNumber(), SwingConstants.CENTER);
        ThemeManager.registerFont(numLabel, Font.BOLD, 15f);

        statusLabel = new JLabel(room.getStatusLabel(), SwingConstants.CENTER);
        ThemeManager.registerFont(statusLabel, Font.BOLD, 11f);
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(getStatusColor());
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));

        priceLabel = new JLabel(CurrencyUtils.format(room.getBasePrice()), SwingConstants.CENTER);
        ThemeManager.registerFont(priceLabel, Font.BOLD, 12.5f);

        floorLabel = new JLabel("Tầng " + room.getFloor() + " · " + room.getAreaSqm() + " m²", SwingConstants.CENTER);
        ThemeManager.registerFont(floorLabel, Font.PLAIN, 11f);

        add(buildingLabel, "growx, wmin 0");
        add(numLabel, "growx, wmin 0");
        add(statusLabel, "align center");
        add(priceLabel, "growx, wmin 0");
        add(floorLabel, "growx, wmin 0");

        applyVisualStyle();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (onSelect != null) onSelect.run();
                if (e.getClickCount() == 2 && onDoubleClick != null) onDoubleClick.run();
            }
        });
    }

    private void applyVisualStyle() {
        Color statusColor = getStatusColor();
        Color baseBg = UIManager.getColor("Panel.background");
        if (baseBg == null) baseBg = ThemeManager.isDark() ? new Color(43, 45, 48) : Color.WHITE;
        float tintRatio = ThemeManager.isDark()
                ? (selected ? 0.28f : 0.16f)
                : (selected ? 0.18f : 0.09f);
        setBackground(blend(baseBg, statusColor, tintRatio));

        int borderThickness = selected ? 3 : 2;
        Color borderColor = selected ? new Color(245, 158, 11) : statusColor;
        setBorder(BorderFactory.createLineBorder(borderColor, borderThickness, true));

        buildingLabel.setForeground(ThemeManager.mutedText());
        numLabel.setForeground(ThemeManager.isDark() ? brighten(statusColor, 0.35f) : statusColor.darker());
        priceLabel.setForeground(UIManager.getColor("Label.foreground"));
        floorLabel.setForeground(ThemeManager.mutedText());

        int w = ThemeManager.scale(192);
        int h = ThemeManager.scale(148);
        setPreferredSize(new Dimension(w, h));
        setMinimumSize(new Dimension(w, h));
    }

    private static Color blend(Color base, Color accent, float ratio) {
        int r = Math.min(255, Math.max(0, Math.round(base.getRed() * (1 - ratio) + accent.getRed() * ratio)));
        int g = Math.min(255, Math.max(0, Math.round(base.getGreen() * (1 - ratio) + accent.getGreen() * ratio)));
        int b = Math.min(255, Math.max(0, Math.round(base.getBlue() * (1 - ratio) + accent.getBlue() * ratio)));
        return new Color(r, g, b);
    }

    private static Color brighten(Color c, float amount) {
        return blend(c, Color.WHITE, amount);
    }

    private Color getStatusColor() {
        return switch (room.getStatus()) {
            case AVAILABLE   -> COLOR_AVAILABLE;
            case OCCUPIED    -> COLOR_OCCUPIED;
            case MAINTENANCE -> COLOR_MAINTENANCE;
        };
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        applyVisualStyle();
        repaint();
    }

    public boolean isSelected() { return selected; }
    public Room getRoom() { return room; }
    public void setOnSelect(Runnable action) { this.onSelect = action; }
    public void setOnDoubleClick(Runnable action) { this.onDoubleClick = action; }

    @Override
    public void onThemeOrScaleChanged() {
        applyVisualStyle();
        revalidate();
        repaint();
    }
}
