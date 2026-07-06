package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Small, hand-drawn vector icons used throughout the app instead of emoji.
 *
 * Emoji glyphs (e.g. the surrogate-pair "supplementary plane" ones like
 * U+1F9D1 PERSON or U+1F4C5 CALENDAR) depend entirely on whichever font the
 * operating system substitutes for missing glyphs — and on many Windows
 * installs that substitution font has no color/emoji table at all, so the
 * character renders as an empty box. Drawing the icons ourselves with
 * Graphics2D means they look the same and always render correctly on every
 * machine, with no font dependency whatsoever.
 *
 * Each icon is a simple Swing Icon implementation that can be passed directly
 * to a JLabel/JButton, or painted standalone.
 */
public final class AppIcons {

    private AppIcons() {
    }

    private static final int SIZE = 18;

    public static Icon overview(Color color) {
        return new VectorIcon(SIZE, g -> {
            g.setColor(color);
            // Simple bar-chart glyph
            g.fillRoundRect(1, 9, 4, 8, 1, 1);
            g.fillRoundRect(7, 5, 4, 12, 1, 1);
            g.fillRoundRect(13, 1, 4, 16, 1, 1);
        });
    }

    public static Icon patient(Color color) {
        return new VectorIcon(SIZE, g -> {
            g.setColor(color);
            // Head
            g.fill(new Ellipse2D.Double(5.5, 1, 7, 7));
            // Shoulders
            g.fill(new RoundRectangle2D.Double(1, 10, 16, 7, 6, 6));
        });
    }

    public static Icon doctor(Color color) {
        return new VectorIcon(SIZE, g -> {
            g.setColor(color);
            // Head
            g.fill(new Ellipse2D.Double(5.5, 1, 7, 7));
            // Shoulders / coat
            g.fill(new RoundRectangle2D.Double(1, 10, 16, 7, 6, 6));
            // Stethoscope loop accent (small white notch)
            g.setColor(Color.WHITE);
            g.fillOval(7, 12, 4, 4);
            g.setColor(color);
            g.fillOval(8, 13, 2, 2);
        });
    }

    public static Icon appointment(Color color) {
        return new VectorIcon(SIZE, g -> {
            g.setColor(color);
            g.fillRoundRect(1, 3, 16, 14, 3, 3);
            g.setColor(Color.WHITE);
            g.fillRect(1, 3, 16, 4);
            g.setColor(color);
            g.fillRect(4, 0, 2, 5);
            g.fillRect(12, 0, 2, 5);
            g.setColor(Color.WHITE);
            g.fillRect(4, 9, 3, 3);
            g.fillRect(9, 9, 3, 3);
            g.fillRect(4, 13, 3, 3);
        });
    }

    public static Icon desk(Color color) {
        return new VectorIcon(SIZE, g -> {
            g.setColor(color);
            // Monitor
            g.fillRoundRect(2, 1, 14, 10, 2, 2);
            g.setColor(Color.WHITE);
            g.fillRoundRect(4, 3, 10, 6, 1, 1);
            g.setColor(color);
            // Stand
            g.fillRect(8, 11, 2, 3);
            g.fillRoundRect(5, 14, 8, 2, 1, 1);
        });
    }

    public static Icon logout(Color color) {
        return new VectorIcon(SIZE, g -> {
            g.setColor(color);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // Door frame
            g.drawRoundRect(1, 1, 9, 16, 2, 2);
            // Arrow shaft
            g.drawLine(8, 9, 17, 9);
            // Arrow head
            g.drawLine(13, 5, 17, 9);
            g.drawLine(13, 13, 17, 9);
        });
    }

    public static Icon plus(Color color) {
        return new VectorIcon(SIZE, g -> {
            g.setColor(color);
            g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(9, 2, 9, 16);
            g.drawLine(2, 9, 16, 9);
        });
    }

    public static Icon clock(Color color) {
        return new VectorIcon(SIZE, g -> {
            g.setColor(color);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawOval(1, 1, 16, 16);
            g.drawLine(9, 9, 9, 4);
            g.drawLine(9, 9, 13, 11);
        });
    }

    public static Icon medical(Color color) {
        return new VectorIcon(SIZE, g -> {
            g.setColor(color);
            // Cross shape
            g.fillRoundRect(7, 1, 4, 16, 2, 2);
            g.fillRoundRect(1, 7, 16, 4, 2, 2);
        });
    }

    public static Icon arrowRight(Color color) {
        return new VectorIcon(14, g -> {
            g.setColor(color);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(1, 7, 11, 7);
            g.drawLine(7, 2, 12, 7);
            g.drawLine(7, 12, 12, 7);
        });
    }

    public static Icon checkmark(Color color) {
        return new VectorIcon(SIZE, g -> {
            g.setColor(color);
            g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(2, 9, 7, 14);
            g.drawLine(7, 14, 16, 3);
        });
    }

    public static Icon cancel(Color color) {
        return new VectorIcon(SIZE, g -> {
            g.setColor(color);
            g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(3, 3, 15, 15);
            g.drawLine(15, 3, 3, 15);
        });
    }

    public static Icon refresh(Color color) {
        return new VectorIcon(SIZE, g -> {
            g.setColor(color);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawArc(2, 2, 14, 14, 30, 270);
            g.drawLine(13, 2, 16, 5);
            g.drawLine(13, 2, 13, 6);
        });
    }

    // ---- internal helper ----

    /** Functional drawing callback so each icon above stays a one-liner. */
    private interface Painter {
        void paint(Graphics2D g);
    }

    private static class VectorIcon implements Icon {
        private final int size;
        private final Painter painter;

        VectorIcon(int size, Painter painter) {
            this.size = size;
            this.painter = painter;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(x, y);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            painter.paint(g2);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }
}
