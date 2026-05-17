package fr.uge.backpackhero.view;

import fr.uge.backpackhero.model.item.Item;

import java.awt.*;

/**
 * Rendering utilities for a consistent interface.
 * <p>
 * Provides methods to draw UI elements in a
 * professional and consistent manner.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public final class RenderUtils {

    /**
     * Private constructor
     */
    private RenderUtils() {
    }

    /**
     * Enables antialiasing for smoother rendering.
     *
     * @param g graphics context
     */
    public static void enableAntialiasing(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    /**
     * Draws a panel with shadow.
     *
     * @param g            graphics context
     * @param x            X position
     * @param y            Y position
     * @param width        width
     * @param height       height
     * @param cornerRadius corner radius
     */
    public static void drawPanel(Graphics2D g, int x, int y, int width, int height, int cornerRadius) {
        // Shadow
        g.setColor(new Color(0, 0, 0, 40));
        g.fillRoundRect(x + 3, y + 3, width, height, cornerRadius, cornerRadius);

        // Background
        g.setColor(GameColors.PANEL_BG);
        g.fillRoundRect(x, y, width, height, cornerRadius, cornerRadius);

        // Border
        g.setColor(GameColors.PANEL_BORDER);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(x, y, width, height, cornerRadius, cornerRadius);
        g.setStroke(new BasicStroke(1));
    }

    /**
     * Draws a styled button.
     *
     * @param g       graphics context
     * @param rect    button rectangle
     * @param text    button text
     * @param enabled if the button is active
     * @param primary if it's a primary button (accent color)
     */
    public static void drawButton(Graphics2D g, Rectangle rect, String text, boolean enabled, boolean primary) {
        // Shadow
        if (enabled) {
            g.setColor(new Color(0, 0, 0, 50));
            g.fillRoundRect(rect.x + 2, rect.y + 2, rect.width, rect.height, 10, 10);
        }

        // Background
        Color bgColor;
        if (!enabled) {
            bgColor = GameColors.BUTTON_DISABLED;
        } else if (primary) {
            bgColor = GameColors.BUTTON_PRIMARY;
        } else {
            bgColor = GameColors.BUTTON_BG;
        }
        g.setColor(bgColor);
        g.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);

        // Light effect at top
        if (enabled) {
            GradientPaint gradient = new GradientPaint(
                    rect.x, rect.y, new Color(255, 255, 255, 30),
                    rect.x, rect.y + rect.height / 2, new Color(255, 255, 255, 0)
            );
            g.setPaint(gradient);
            g.fillRoundRect(rect.x, rect.y, rect.width, rect.height / 2, 10, 10);
        }

        // Border
        g.setColor(enabled ? GameColors.PANEL_BORDER : new Color(60, 60, 70));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);
        g.setStroke(new BasicStroke(1));

        // Text
        g.setColor(enabled ? GameColors.BUTTON_TEXT : GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 14));
        var fm = g.getFontMetrics();
        var textX = rect.x + (rect.width - fm.stringWidth(text)) / 2;
        var textY = rect.y + (rect.height + fm.getAscent() - fm.getDescent()) / 2;
        g.drawString(text, textX, textY);
    }

    /**
     * Draws a button with an icon/prefix.
     */
    public static void drawButtonWithIcon(Graphics2D g, Rectangle rect, String icon, String text,
                                          boolean enabled, Color accentColor) {
        // Shadow
        if (enabled) {
            g.setColor(new Color(0, 0, 0, 50));
            g.fillRoundRect(rect.x + 2, rect.y + 2, rect.width, rect.height, 10, 10);
        }

        // Background
        var bgColor = enabled ? (accentColor != null ? accentColor : GameColors.BUTTON_BG)
                : GameColors.BUTTON_DISABLED;
        g.setColor(bgColor);
        g.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);

        // Border
        g.setColor(enabled ? GameColors.PANEL_BORDER : new Color(60, 60, 70));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);
        g.setStroke(new BasicStroke(1));

        // Icon
        g.setColor(enabled ? GameColors.TEXT_TITLE : GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 16));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(icon, rect.x + 12, rect.y + (rect.height + fm.getAscent() - fm.getDescent()) / 2);

        // Text
        g.setColor(enabled ? GameColors.BUTTON_TEXT : GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 13));
        fm = g.getFontMetrics();
        var textX = rect.x + 35;
        var textY = rect.y + (rect.height + fm.getAscent() - fm.getDescent()) / 2;
        g.drawString(text, textX, textY);
    }

    /**
     * Draws a progress bar (health, mana, etc.).
     *
     * @param g         graphics context
     * @param x         X position
     * @param y         Y position
     * @param width     width
     * @param height    height
     * @param current   current value
     * @param max       maximum value
     * @param fillColor fill color
     * @param bgColor   background color
     * @param label     text to display (null for none)
     */
    public static void drawProgressBar(Graphics2D g, int x, int y, int width, int height,
                                       int current, int max, Color fillColor, Color bgColor, String label) {
        // Background
        g.setColor(bgColor);
        g.fillRoundRect(x, y, width, height, 6, 6);

        // Fill
        var filledWidth = max > 0 ? (int) ((current / (float) max) * width) : 0;
        if (filledWidth > 0) {
            // Gradient for a more professional look
            var gradient = new GradientPaint(
                    x, y, fillColor.brighter(),
                    x, y + height, fillColor.darker()
            );
            g.setPaint(gradient);
            g.fillRoundRect(x, y, filledWidth, height, 6, 6);
        }

        // Border
        g.setColor(GameColors.PANEL_BORDER);
        g.drawRoundRect(x, y, width, height, 6, 6);

        // Text
        if (label != null) {
            g.setColor(GameColors.TEXT);
            g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, Math.max(9, height - 6)));
            var fm = g.getFontMetrics();
            var textX = x + (width - fm.stringWidth(label)) / 2;
            var textY = y + (height + fm.getAscent() - fm.getDescent()) / 2;
            g.drawString(label, textX, textY);
        }
    }

    /**
     * Draws a centered title.
     *
     * @param g     graphics context
     * @param text  title text
     * @param y     Y position
     * @param width total width (for centering)
     * @param size  font size
     */
    public static void drawCenteredTitle(Graphics2D g, String text, int y, int width, int size) {
        g.setColor(GameColors.TEXT_TITLE);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, size));
        var fm = g.getFontMetrics();
        var textX = (width - fm.stringWidth(text)) / 2;
        g.drawString(text, textX, y);
    }

    /**
     * Draws centered text.
     */
    public static void drawCenteredText(Graphics2D g, String text, int y, int width, int size, Color color) {
        g.setColor(color);
        g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, size));
        var fm = g.getFontMetrics();
        var textX = (width - fm.stringWidth(text)) / 2;
        g.drawString(text, textX, y);
    }

    /**
     * Draws a tooltip.
     */
    public static void drawTooltip(Graphics2D g, String text, int x, int y) {
        g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 11));
        var fm = g.getFontMetrics();
        var padding = 6;
        var width = fm.stringWidth(text) + padding * 2;
        var height = fm.getHeight() + padding;

        // Background
        g.setColor(new Color(20, 20, 30, 230));
        g.fillRoundRect(x, y, width, height, 5, 5);

        // Border
        g.setColor(GameColors.TEXT_TITLE);
        g.drawRoundRect(x, y, width, height, 5, 5);

        // Text
        g.setColor(GameColors.TEXT);
        g.drawString(text, x + padding, y + fm.getAscent() + padding / 2);
    }

    /**
     * Draws a stat icon with its value.
     *
     * @param g     graphics context
     * @param icon  icon character (e.g., "♥", "⚡", etc.)
     * @param value value to display
     * @param x     X position
     * @param y     Y position
     * @param color icon color
     */
    public static void drawStatIcon(Graphics2D g, String icon, String value, int x, int y, Color color) {
        g.setColor(color);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 14));
        g.drawString(icon, x, y);

        g.setColor(GameColors.TEXT);
        g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 13));
        g.drawString(value, x + 18, y);
    }

    /**
     * Returns the color of an item based on its rarity.
     */
    public static Color getItemColor(Item item) {
        return switch (item.getRarity()) {
            case COMMON -> GameColors.ITEM_COMMON;
            case UNCOMMON -> GameColors.ITEM_UNCOMMON;
            case RARE -> GameColors.ITEM_RARE;
            case EPIC -> GameColors.ITEM_EPIC;
            case LEGENDARY -> GameColors.ITEM_LEGENDARY;
        };
    }
}