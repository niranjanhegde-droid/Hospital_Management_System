package ui;

import javax.swing.*;
import java.awt.*;

/** A flat, rounded, colored button used throughout the app instead of plain default JButtons. */
public class RoundedButton extends JButton {

    private final Color baseColor;
    private final Color hoverColor;
    private final Color pressColor;
    private boolean outline = false;
    private Color outlineTextColor;

    public RoundedButton(String text, Color baseColor) {
        super(text);
        this.baseColor = baseColor;
        this.hoverColor = baseColor.darker();
        this.pressColor = hoverColor.darker();
        setFocusPainted(false);
        setForeground(Color.WHITE);
        setFont(Theme.FONT_BODY_BOLD);
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Outline variant: white/transparent fill, colored border + text. */
    public static RoundedButton outline(String text, Color color) {
        RoundedButton b = new RoundedButton(text, color);
        b.outline = true;
        b.outlineTextColor = color;
        b.setForeground(color);
        return b;
    }

    /** Toggle between filled and outline appearance at runtime (e.g. for a role switcher). */
    public void setOutline(boolean outline) {
        this.outline = outline;
        if (outlineTextColor == null) {
            outlineTextColor = baseColor;
        }
        setForeground(outline ? outlineTextColor : Color.WHITE);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (outline) {
            g2.setColor(getModel().isRollover() ? new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), 22) : Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(baseColor);
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 12, 12);
        } else {
            Color fill = baseColor;
            if (getModel().isPressed()) {
                fill = pressColor;
            } else if (getModel().isRollover()) {
                fill = hoverColor;
            }
            if (!isEnabled()) {
                fill = new Color(0xC9D4D2);
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
