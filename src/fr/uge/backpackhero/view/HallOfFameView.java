package fr.uge.backpackhero.view;

import fr.uge.backpackhero.model.GameState;
import fr.uge.backpackhero.model.HallOfFame;
import fr.uge.backpackhero.model.Score;

import java.awt.*;
import java.util.List;

/**
 * Hall of Fame view - displays the top 10 scores.
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class HallOfFameView implements GameView {

    /**
     * Back button rectangle
     */
    private Rectangle backButton;

    /**
     * Creates the Hall of Fame view.
     */
    public HallOfFameView() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(Graphics2D g, GameState gameState, int width, int height) {
        RenderUtils.enableAntialiasing(g);

        // Background gradient
        var bgGradient = new GradientPaint(
                0, 0, new Color(25, 25, 40),
                0, height, new Color(15, 15, 25)
        );
        g.setPaint(bgGradient);
        g.fillRect(0, 0, width, height);

        // Decorative border
        g.setColor(new Color(GameColors.ITEM_LEGENDARY.getRed(),
                GameColors.ITEM_LEGENDARY.getGreen(),
                GameColors.ITEM_LEGENDARY.getBlue(), 100));
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(20, 20, width - 40, height - 40, 20, 20);
        g.setStroke(new BasicStroke(1));

        // Title with glow effect
        var titleSize = Math.min(48, width / 16);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, titleSize));
        var title = "HALL OF FAME";
        var fm = g.getFontMetrics();
        var titleX = (width - fm.stringWidth(title)) / 2;
        var titleY = 80;

        // Title glow
        g.setColor(new Color(GameColors.ITEM_LEGENDARY.getRed(),
                GameColors.ITEM_LEGENDARY.getGreen(),
                GameColors.ITEM_LEGENDARY.getBlue(), 60));
        g.drawString(title, titleX - 2, titleY);
        g.drawString(title, titleX + 2, titleY);
        g.drawString(title, titleX, titleY - 2);
        g.drawString(title, titleX, titleY + 2);

        // Title
        g.setColor(GameColors.ITEM_LEGENDARY);
        g.drawString(title, titleX, titleY);

        // Subtitle
        g.setColor(GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.ITALIC, 14));
        var subtitle = "Top 10 Greatest Heroes";
        fm = g.getFontMetrics();
        g.drawString(subtitle, (width - fm.stringWidth(subtitle)) / 2, titleY + 30);

        // Get scores
        var hallOfFame = gameState.getHallOfFame();
        var scores = hallOfFame.getScores();

        // Score list panel
        var panelWidth = Math.min(600, width - 80);
        var panelHeight = Math.min(380, height - 200);
        var panelX = (width - panelWidth) / 2;
        var panelY = 130;

        // Panel background
        g.setColor(new Color(30, 30, 45, 200));
        g.fillRoundRect(panelX, panelY, panelWidth, panelHeight, 15, 15);
        g.setColor(new Color(GameColors.PANEL_BORDER.getRed(),
                GameColors.PANEL_BORDER.getGreen(),
                GameColors.PANEL_BORDER.getBlue(), 150));
        g.drawRoundRect(panelX, panelY, panelWidth, panelHeight, 15, 15);

        if (scores.isEmpty()) {
            // No scores message
            g.setColor(GameColors.TEXT_DARK);
            g.setFont(new Font(GameColors.FONT_NAME, Font.ITALIC, 16));
            var noScores = "No scores yet. Play some games to get ranked!";
            fm = g.getFontMetrics();
            g.drawString(noScores, (width - fm.stringWidth(noScores)) / 2, panelY + panelHeight / 2);
        } else {
            // Header row
            var rowHeight = 34;
            var startY = panelY + 15;
            var rankX = panelX + 20;
            var nameX = panelX + 80;
            var scoreX = panelX + panelWidth - 200;
            var detailsX = panelX + panelWidth - 120;

            g.setColor(GameColors.TEXT_DARK);
            g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 12));
            g.drawString("RANK", rankX, startY + 14);
            g.drawString("HERO", nameX, startY + 14);
            g.drawString("SCORE", scoreX, startY + 14);
            g.drawString("DETAILS", detailsX, startY + 14);

            // Separator line
            g.setColor(new Color(GameColors.PANEL_BORDER.getRed(),
                    GameColors.PANEL_BORDER.getGreen(),
                    GameColors.PANEL_BORDER.getBlue(), 100));
            g.drawLine(panelX + 15, startY + 22, panelX + panelWidth - 15, startY + 22);

            // Score rows
            var y = startY + 30;
            for (var i = 0; i < scores.size() && i < 10; i++) {
                var score = scores.get(i);
                var rank = i + 1;

                // Row highlight for top 3
                if (rank <= 3) {
                    var highlightColor = switch (rank) {
                        case 1 -> new Color(255, 215, 0, 30);  // Gold
                        case 2 -> new Color(192, 192, 192, 30); // Silver
                        case 3 -> new Color(205, 127, 50, 30);  // Bronze
                        default -> null;
                    };
                    if (highlightColor != null) {
                        g.setColor(highlightColor);
                        g.fillRect(panelX + 10, y - 5, panelWidth - 20, rowHeight);
                    }
                }

                // Rank with medal
                g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 16));
                var rankColor = switch (rank) {
                    case 1 -> new Color(255, 215, 0);   // Gold
                    case 2 -> new Color(192, 192, 192); // Silver
                    case 3 -> new Color(205, 127, 50);  // Bronze
                    default -> GameColors.TEXT;
                };
                g.setColor(rankColor);
                var rankStr = switch (rank) {
                    case 1 -> "1st";
                    case 2 -> "2nd";
                    case 3 -> "3rd";
                    default -> rank + "th";
                };
                g.drawString(rankStr, rankX, y + 18);

                // Player name
                g.setColor(GameColors.TEXT);
                g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 14));
                var name = score.getPlayerName();
                if (name.length() > 15) {
                    name = name.substring(0, 12) + "...";
                }
                g.drawString(name, nameX, y + 18);

                // Score value
                g.setColor(GameColors.TEXT_TITLE);
                g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 14));
                g.drawString(score.getTotalScore() + " pts", scoreX, y + 18);

                // Details (floor + win/loss)
                g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 12));
                var details = "F" + score.getFloorReached();
                if (score.isVictory()) {
                    g.setColor(GameColors.TEXT_SUCCESS);
                    details += " WIN";
                } else {
                    g.setColor(GameColors.TEXT_ERROR);
                    details += " LOSS";
                }
                g.drawString(details, detailsX, y + 18);

                y += rowHeight;
            }
        }

        // Back button
        var buttonWidth = 180;
        var buttonHeight = 50;
        var buttonX = (width - buttonWidth) / 2;
        var buttonY = height - 80;

        backButton = new Rectangle(buttonX, buttonY, buttonWidth, buttonHeight);
        RenderUtils.drawButton(g, backButton, "Back to Menu", true, false);
    }

    /**
     * Returns the back button rectangle.
     *
     * @return the button rectangle
     */
    public Rectangle getBackButton() {
        return backButton;
    }
}