package fr.uge.backpackhero.view;

import fr.uge.backpackhero.model.GameState;
import fr.uge.backpackhero.model.Hero;
import fr.uge.backpackhero.model.service.Healer;

import java.awt.*;

/**
 * Healer view with intuitive interface.
 * <p>
 * Allows healing the hero for gold with visual feedback.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class HealerView implements GameView {

    /**
     * Rectangle for 10 HP heal
     */
    private Rectangle heal10Button;

    /**
     * Rectangle for 25 HP heal
     */
    private Rectangle heal25Button;

    /**
     * Rectangle for full heal
     */
    private Rectangle healFullButton;

    /**
     * Leave button rectangle
     */
    private Rectangle leaveButton;

    /**
     * Creates the healer view.
     */
    public HealerView() {
    }

    @Override
    public void render(Graphics2D g, GameState gameState, int width, int height) {
        RenderUtils.enableAntialiasing(g);

        // Purple/pink gradient background
        var bgGradient = new GradientPaint(
                0, 0, new Color(35, 25, 40),
                0, height, GameColors.BACKGROUND
        );
        g.setPaint(bgGradient);
        g.fillRect(0, 0, width, height);

        var hero = gameState.getHero();
        var healer = gameState.getCurrentHealer();

        if (hero == null || healer == null) return;

        // Title
        RenderUtils.drawCenteredTitle(g, "HEALER", 50, width, 32);

        // Quote
        g.setColor(GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.ITALIC, 13));
        var quote = "\"I can heal your wounds... for a few gold coins.\"";
        var fm = g.getFontMetrics();
        g.drawString(quote, (width - fm.stringWidth(quote)) / 2, 80);

        // Main panel
        var panelWidth = Math.min(450, width - 60);
        var panelHeight = Math.min(400, height - 160);
        var panelX = (width - panelWidth) / 2;
        var panelY = 100;

        RenderUtils.drawPanel(g, panelX, panelY, panelWidth, panelHeight, 15);

        var padding = 25;
        var contentX = panelX + padding;
        var contentY = panelY + padding;
        var contentWidth = panelWidth - padding * 2;

        // Section: Hero state
        g.setColor(GameColors.TEXT_TITLE);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 15));
        g.drawString("Your current state", contentX, contentY + 12);
        contentY += 30;

        // Health bar
        var barHeight = 28;
        var hpLabel = "HP: " + hero.getCurrentHealth() + " / " + hero.getMaxHealth();
        RenderUtils.drawProgressBar(g, contentX, contentY, contentWidth, barHeight,
                hero.getCurrentHealth(), hero.getMaxHealth(),
                GameColors.HERO_HEALTH, GameColors.HERO_HEALTH_BG, hpLabel);
        contentY += barHeight + 20;

        // Gold info and rate
        g.setColor(GameColors.TEXT_TITLE);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 14));
        g.drawString("Available gold: " + hero.getGoldAmount(), contentX, contentY);

        g.setColor(GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 12));
        g.drawString("Rate: " + healer.getCost(1) + " gold per HP", contentX + contentWidth / 2 + 20, contentY);
        contentY += 35;

        // Separator
        g.setColor(GameColors.PANEL_BORDER);
        g.drawLine(contentX, contentY, contentX + contentWidth, contentY);
        contentY += 20;

        // Healing options
        g.setColor(GameColors.TEXT);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 14));
        g.drawString("Healing options", contentX, contentY);
        contentY += 20;

        var btnWidth = contentWidth;
        var btnHeight = 50;
        var btnSpacing = 12;

        var missingHealth = hero.getMaxHealth() - hero.getCurrentHealth();

        // Heal 10 HP
        var heal10Amount = Math.min(10, missingHealth);
        var heal10Cost = healer.getCost(heal10Amount);
        var can10 = healer.canHeal(hero, heal10Amount) && missingHealth > 0;
        heal10Button = new Rectangle(contentX, contentY, btnWidth, btnHeight);
        drawHealOption(g, heal10Button, "+10 HP", heal10Cost, can10, heal10Amount);
        contentY += btnHeight + btnSpacing;

        // Heal 25 HP
        var heal25Amount = Math.min(25, missingHealth);
        var heal25Cost = healer.getCost(heal25Amount);
        var can25 = healer.canHeal(hero, heal25Amount) && missingHealth > 0;
        heal25Button = new Rectangle(contentX, contentY, btnWidth, btnHeight);
        drawHealOption(g, heal25Button, "+25 HP", heal25Cost, can25, heal25Amount);
        contentY += btnHeight + btnSpacing;

        // Full heal
        var fullCost = healer.getFullHealCost(hero);
        var canFull = hero.getGoldAmount() >= fullCost && missingHealth > 0;
        healFullButton = new Rectangle(contentX, contentY, btnWidth, btnHeight);
        drawHealOption(g, healFullButton, "Full heal (+" + missingHealth + " HP)", fullCost, canFull, missingHealth);

        // Message if full health
        if (missingHealth == 0) {
            contentY += btnHeight + 20;
            g.setColor(GameColors.TEXT_SUCCESS);
            g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 13));
            String fullText = "You are at full health!";
            fm = g.getFontMetrics();
            g.drawString(fullText, contentX + (contentWidth - fm.stringWidth(fullText)) / 2, contentY);
        }

        // Leave button
        var leaveBtnWidth = 160;
        var leaveBtnHeight = 45;
        leaveButton = new Rectangle((width - leaveBtnWidth) / 2,
                panelY + panelHeight + 20,
                leaveBtnWidth, leaveBtnHeight);
        RenderUtils.drawButton(g, leaveButton, "Leave", true, false);
    }

    /**
     * Draws a heal option.
     */
    private void drawHealOption(Graphics2D g, Rectangle rect, String label, int cost,
                                boolean enabled, int healAmount) {
        // Background
        Color bgColor;
        if (!enabled) {
            bgColor = GameColors.BUTTON_DISABLED;
        } else {
            bgColor = new Color(60, 100, 70);
        }
        g.setColor(bgColor);
        g.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);

        // Border
        g.setColor(enabled ? new Color(100, 160, 100) : GameColors.PANEL_BORDER);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);
        g.setStroke(new BasicStroke(1));

        // Heal icon (cross)
        var iconSize = 24;
        var iconX = rect.x + 15;
        var iconY = rect.y + (rect.height - iconSize) / 2;

        g.setColor(enabled ? GameColors.TEXT_SUCCESS : GameColors.TEXT_DARK);
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(iconX + iconSize / 2, iconY + 4, iconX + iconSize / 2, iconY + iconSize - 4);
        g.drawLine(iconX + 4, iconY + iconSize / 2, iconX + iconSize - 4, iconY + iconSize / 2);
        g.setStroke(new BasicStroke(1));

        // Label
        g.setColor(enabled ? GameColors.TEXT : GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 14));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(label, iconX + iconSize + 15, rect.y + (rect.height + fm.getAscent()) / 2 - 2);

        // Cost (right)
        var costText = cost + " gold";
        g.setColor(enabled ? GameColors.TEXT_TITLE : GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 15));
        fm = g.getFontMetrics();
        var costX = rect.x + rect.width - fm.stringWidth(costText) - 15;
        g.drawString(costText, costX, rect.y + (rect.height + fm.getAscent()) / 2 - 2);

        // Indication if not enough gold
        if (!enabled && healAmount > 0) {
            g.setColor(GameColors.TEXT_ERROR);
            g.setFont(new Font(GameColors.FONT_NAME, Font.ITALIC, 10));
            g.drawString("Not enough gold", costX - 85, rect.y + rect.height - 8);
        }
    }

    // --- Getters for the controller ---

    public Rectangle getHeal10Button() {
        return heal10Button;
    }

    public Rectangle getHeal25Button() {
        return heal25Button;
    }

    public Rectangle getHealFullButton() {
        return healFullButton;
    }

    public Rectangle getLeaveButton() {
        return leaveButton;
    }
}