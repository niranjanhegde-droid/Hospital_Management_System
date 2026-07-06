package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.*;

public final class UiUtil {

    private UiUtil() {
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(Theme.FONT_BODY);
        table.setForeground(Theme.TEXT_DARK);
        table.setSelectionBackground(Theme.PRIMARY_SOFT);
        table.setSelectionForeground(Theme.TEXT_DARK);
        table.setGridColor(new Color(0xE7F1EF));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        JTableHeader header = table.getTableHeader();
        header.setFont(Theme.FONT_BODY_BOLD);
        header.setBackground(Theme.PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(100, 38));
        header.setReorderingAllowed(false);
    }

    public static JPanel card(String titleText) {
        JPanel card = new JPanel();
        card.setBackground(Theme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                roundedLineBorder(Theme.BORDER, 14),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));
        if (titleText != null) {
            card.setLayout(new BorderLayout(10, 10));
            JLabel title = new JLabel(titleText);
            title.setFont(Theme.FONT_SECTION);
            title.setForeground(Theme.TEXT_DARK);
            card.add(title, BorderLayout.NORTH);
        }
        return card;
    }

    public static Border roundedLineBorder(Color color, int radius) {
        return BorderFactory.createCompoundBorder(
                new RoundedBorder(color, radius),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
        );
    }

    public static JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_SECTION);
        label.setForeground(Theme.TEXT_DARK);
        return label;
    }

    /** Small stat card used on dashboards, e.g. "Today's Appointments: 5". */
    public static JPanel statCard(String label, String value, Color accent) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(Theme.BORDER, 14),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(Theme.FONT_BIG_NUMBER);
        valueLbl.setForeground(accent);

        JLabel textLbl = new JLabel(label);
        textLbl.setFont(Theme.FONT_BODY);
        textLbl.setForeground(Theme.TEXT_MUTED);

        p.add(valueLbl);
        p.add(Box.createVerticalStrut(4));
        p.add(textLbl);
        return p;
    }

    /** A clickable time-slot "chip" button used on the patient booking screen. */
    public static JToggleButton slotButton(String timeText, boolean taken) {
        JToggleButton btn = new JToggleButton(timeText);
        btn.setFont(Theme.FONT_SLOT);
        btn.setFocusPainted(false);
        btn.setEnabled(!taken);
        btn.setCursor(Cursor.getPredefinedCursor(taken ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(taken ? Theme.SLOT_TAKEN_BG : Theme.SLOT_OPEN_BORDER, 10),
                BorderFactory.createEmptyBorder(8, 6, 8, 6)
        ));
        btn.setBackground(taken ? Theme.SLOT_TAKEN_BG : Theme.SLOT_OPEN_BG);
        btn.setForeground(taken ? Theme.SLOT_TAKEN_FG : Theme.SLOT_OPEN_FG);
        btn.setToolTipText(taken ? "Already booked" : "Available — click to select");

        btn.addItemListener(e -> {
            if (!btn.isEnabled()) return;
            if (btn.isSelected()) {
                btn.setBackground(Theme.SLOT_SELECTED_BG);
                btn.setForeground(Theme.SLOT_SELECTED_FG);
                btn.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(Theme.PRIMARY_DARK, 10),
                        BorderFactory.createEmptyBorder(8, 6, 8, 6)
                ));
            } else {
                btn.setBackground(Theme.SLOT_OPEN_BG);
                btn.setForeground(Theme.SLOT_OPEN_FG);
                btn.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(Theme.SLOT_OPEN_BORDER, 10),
                        BorderFactory.createEmptyBorder(8, 6, 8, 6)
                ));
            }
        });
        return btn;
    }

    /** Simple rounded-rect border, used for cards and chips throughout the app. */
    public static class RoundedBorder implements Border {
        private final Color color;
        private final int radius;

        public RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(radius / 3, radius / 2, radius / 3, radius / 2);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
    }
}
