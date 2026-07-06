package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/** Renders appointment status text as a colored pill/badge instead of plain text. */
public class StatusCellRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                     boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        label.setHorizontalAlignment(CENTER);
        label.setOpaque(true);
        label.setFont(Theme.FONT_BODY_BOLD);
        label.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        String status = value == null ? "" : value.toString();
        switch (status) {
            case "COMPLETED":
                label.setBackground(Theme.STATUS_COMPLETED_BG);
                label.setForeground(Theme.STATUS_COMPLETED_FG);
                break;
            case "CANCELLED":
                label.setBackground(Theme.STATUS_CANCELLED_BG);
                label.setForeground(Theme.STATUS_CANCELLED_FG);
                break;
            default: // SCHEDULED
                label.setBackground(Theme.STATUS_SCHEDULED_BG);
                label.setForeground(Theme.STATUS_SCHEDULED_FG);
        }
        if (isSelected) {
            label.setBackground(label.getBackground().darker());
        }
        return label;
    }
}
