package ui;

import java.awt.Color;
import java.awt.Font;

/** Central place for the app's color palette and fonts — calming medical/healthcare theme. */
public final class Theme {

    // Core brand — teal / healthcare green
    public static final Color PRIMARY = new Color(0x0D9488);        // teal-600
    public static final Color PRIMARY_DARK = new Color(0x0F766E);   // teal-700
    public static final Color PRIMARY_LIGHT = new Color(0x5EEAD4);  // teal-300
    public static final Color PRIMARY_SOFT = new Color(0xE6FFFA);   // very light teal wash
    public static final Color ACCENT = new Color(0x14B8A6);         // teal-500
    public static final Color ACCENT_GREEN = new Color(0x22C55E);   // success green

    // Neutrals
    public static final Color SIDEBAR_BG = new Color(0x0F3D3A);       // deep teal-charcoal
    public static final Color SIDEBAR_HOVER = new Color(0x18534F);
    public static final Color SIDEBAR_TEXT = new Color(0xD7F2EE);
    public static final Color SIDEBAR_TEXT_MUTED = new Color(0x8FC2BC);
    public static final Color APP_BG = new Color(0xF4FBFA);          // near-white teal tint
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER = new Color(0xD3E8E4);
    public static final Color TEXT_DARK = new Color(0x0B2624);
    public static final Color TEXT_MUTED = new Color(0x5B7A77);

    // Status colors
    public static final Color STATUS_SCHEDULED_BG = new Color(0xDDF3FF);
    public static final Color STATUS_SCHEDULED_FG = new Color(0x0369A1);
    public static final Color STATUS_COMPLETED_BG = new Color(0xDCFCE7);
    public static final Color STATUS_COMPLETED_FG = new Color(0x15803D);
    public static final Color STATUS_CANCELLED_BG = new Color(0xFEE2E2);
    public static final Color STATUS_CANCELLED_FG = new Color(0xB91C1C);

    // Slot button states (patient booking screen)
    public static final Color SLOT_OPEN_BG = new Color(0xECFDF5);
    public static final Color SLOT_OPEN_BORDER = new Color(0x22C55E);
    public static final Color SLOT_OPEN_FG = new Color(0x166534);
    public static final Color SLOT_TAKEN_BG = new Color(0xF1F5F4);
    public static final Color SLOT_TAKEN_FG = new Color(0xA3B3B1);
    public static final Color SLOT_SELECTED_BG = new Color(0x0D9488);
    public static final Color SLOT_SELECTED_FG = Color.WHITE;

    // Danger / warn
    public static final Color DANGER = new Color(0xDC2626);
    public static final Color WARNING = new Color(0xD97706);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 21);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_NAV = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SLOT = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_BIG_NUMBER = new Font("Segoe UI", Font.BOLD, 26);

    private Theme() {
    }
}
