package fr.uge.backpackhero.view;

import fr.uge.backpackhero.model.GameState;
import fr.uge.backpackhero.model.Score;

import java.awt.*;

/**
 * Game over view.
 * <p>
 * Displays the victory or defeat screen.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class GameOverView implements GameView {

    /**
     * Indicates if this is a victory
     */
    private final boolean victory;
    /**
     * Main menu button rectangle
     */
    private Rectangle menuButton;
    /**
     * Hall of Fame button rectangle
     */
    private Rectangle hallOfFameButton;

    /**
     * Creates the game over view.
     *
     * @param victory true if victory, false if defeat
     */
    public GameOverView(boolean victory) {
        this.victory = victory;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(Graphics2D g, GameState gameState, int width, int height) {
        RenderUtils.enableAntialiasing(g);

        // Gradient background
        var topColor = victory ? new Color(25, 45, 30) : new Color(50, 25, 25);
        var bottomColor = GameColors.BACKGROUND;
        var bgGradient = new GradientPaint(0, 0, topColor, 0, height, bottomColor);
        g.setPaint(bgGradient);
        g.fillRect(0, 0, width, height);

        // Title
        var titleColor = victory ? GameColors.TEXT_SUCCESS : GameColors.TEXT_ERROR;
        g.setColor(titleColor);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 52));
        var title = victory ? "VICTORY!" : "DEFEAT";
        var fm = g.getFontMetrics();

        // Title shadow
        g.setColor(new Color(0, 0, 0, 100));
        g.drawString(title, (width - fm.stringWidth(title)) / 2 + 3, height / 4 + 3);
        g.setColor(titleColor);
        g.drawString(title, (width - fm.stringWidth(title)) / 2, height / 4);

        // Message
        g.setColor(GameColors.TEXT);
        g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 16));
        var message = victory
                ? "Congratulations! You have conquered the dungeon!"
                : "You have succumbed to the dangers of the dungeon...";
        fm = g.getFontMetrics();
        g.drawString(message, (width - fm.stringWidth(message)) / 2, height / 4 + 45);

        // Statistics panel
        if (gameState != null && gameState.getHero() != null) {
            var hero = gameState.getHero();
            var score = gameState.getLastScore();

            var panelWidth = Math.min(400, width - 80);
            var panelHeight = 200;
            var panelX = (width - panelWidth) / 2;
            var panelY = height / 3 + 30;

            RenderUtils.drawPanel(g, panelX, panelY, panelWidth, panelHeight, 12);

            var padding = 20;
            var contentX = panelX + padding;
            var contentY = panelY + padding;

            g.setColor(GameColors.TEXT_TITLE);
            g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 16));
            g.drawString("Final Score", contentX, contentY + 14);

            contentY += 35;
            g.setColor(GameColors.TEXT);
            g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 14));

            if (score != null) {
                // Score breakdown
                g.drawString("Max Health: " + score.getMaxHealth() + " × 10 = " + (score.getMaxHealth() * 10) + " pts", contentX, contentY);
                contentY += 22;

                g.drawString("Equipment Value: " + score.getEquipmentValue() + " pts", contentX, contentY);
                contentY += 22;

                g.drawString("Floor " + score.getFloorReached() + " × 100 = " + (score.getFloorReached() * 100) + " pts", contentX, contentY);
                contentY += 22;

                if (score.isVictory()) {
                    g.setColor(GameColors.TEXT_SUCCESS);
                    g.drawString("Victory Bonus: +500 pts", contentX, contentY);
                    contentY += 22;
                }

                contentY += 10;
                g.setColor(GameColors.TEXT_TITLE);
                g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 18));
                g.drawString("TOTAL: " + score.getTotalScore() + " pts", contentX, contentY);

                // Check if it's a high score
                var rank = gameState.getHallOfFame().getRank(score.getTotalScore());
                if (rank <= 3 && rank > 0) {
                    g.setColor(GameColors.ITEM_EPIC);
                    g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 14));
                    g.drawString("★ Rank #" + rank + " in Hall of Fame! ★", contentX + 150, contentY);
                }
            } else {
                // Fallback to old display
                g.drawString("Level reached:", contentX, contentY);
                g.setColor(GameColors.TEXT_TITLE);
                g.drawString(String.valueOf(hero.getLevel()), contentX + 130, contentY);

                contentY += 25;
                g.setColor(GameColors.TEXT);
                g.drawString("Experience:", contentX, contentY);
                g.setColor(GameColors.TEXT_TITLE);
                g.drawString(String.valueOf(hero.getExperience()), contentX + 130, contentY);

                contentY += 25;
                g.setColor(GameColors.TEXT);
                g.drawString("Gold collected:", contentX, contentY);
                g.setColor(GameColors.TEXT_TITLE);
                g.drawString(String.valueOf(hero.getGoldAmount()), contentX + 130, contentY);
            }
        }

        // Buttons
        var btnWidth = 180;
        var btnHeight = 45;
        var spacing = 20;
        var totalWidth = btnWidth * 2 + spacing;
        var startX = (width - totalWidth) / 2;

        menuButton = new Rectangle(startX, height * 3 / 4 + 20, btnWidth, btnHeight);
        RenderUtils.drawButton(g, menuButton, "New game", true, true);

        hallOfFameButton = new Rectangle(startX + btnWidth + spacing, height * 3 / 4 + 20, btnWidth, btnHeight);
        RenderUtils.drawButton(g, hallOfFameButton, "Hall of Fame", true, false);
    }

    /**
     * Returns the menu button rectangle.
     *
     * @return the rectangle
     */
    public Rectangle getMenuButton() {
        return menuButton;
    }

    /**
     * Returns the Hall of Fame button rectangle.
     *
     * @return the rectangle
     */
    public Rectangle getHallOfFameButton() {
        return hallOfFameButton;
    }

    /**
     * Indicates if this is a victory.
     *
     * @return true if victory
     */
    public boolean isVictory() {
        return victory;
    }
}