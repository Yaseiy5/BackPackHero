package fr.uge.backpackhero.view;

import fr.uge.backpackhero.model.GameState;

import java.awt.*;

/**
 * Main menu view.
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class MainMenuView implements GameView {

    /**
     * "New Game" button rectangle
     */
    private Rectangle newGameButton;

    /**
     * "Hall of Fame" button rectangle
     */
    private Rectangle hallOfFameButton;

    /**
     * "Quit" button rectangle
     */
    private Rectangle quitButton;

    /**
     * Creates the main menu view.
     */
    public MainMenuView() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(Graphics2D g, GameState gameState, int width, int height) {
        RenderUtils.enableAntialiasing(g);

        // Fond dégradé
        var bgGradient = new GradientPaint(
                0, 0, new Color(35, 35, 50),
                0, height, GameColors.BACKGROUND
        );
        g.setPaint(bgGradient);
        g.fillRect(0, 0, width, height);

        // Decoration: border
        g.setColor(new Color(GameColors.PANEL_BORDER.getRed(),
                GameColors.PANEL_BORDER.getGreen(),
                GameColors.PANEL_BORDER.getBlue(), 100));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(25, 25, width - 50, height - 50, 25, 25);
        g.setStroke(new BasicStroke(1));

        // Main title with shadow
        var titleSize = Math.min(52, width / 14);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, titleSize));
        var title = "BACKPACK HERO";
        var fm = g.getFontMetrics();
        var titleX = (width - fm.stringWidth(title)) / 2;
        var titleY = height / 4;

        // Title shadow
        g.setColor(new Color(0, 0, 0, 80));
        g.drawString(title, titleX + 3, titleY + 3);

        // Title
        g.setColor(GameColors.TEXT_TITLE);
        g.drawString(title, titleX, titleY);

        // Subtitle
        g.setColor(GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 15));
        var subtitle = "Java Project - Phase 3";
        fm = g.getFontMetrics();
        g.drawString(subtitle, (width - fm.stringWidth(subtitle)) / 2, titleY + 38);

        // Description
        g.setColor(GameColors.TEXT);
        g.setFont(new Font(GameColors.FONT_NAME, Font.ITALIC, 13));
        var desc = "A roguelike where you manage your backpack to survive!";
        fm = g.getFontMetrics();
        g.drawString(desc, (width - fm.stringWidth(desc)) / 2, titleY + 68);

        // Centered buttons
        var buttonWidth = Math.min(240, width / 3);
        var buttonHeight = 55;
        var buttonX = (width - buttonWidth) / 2;
        var buttonY = height / 2 + 10;

        // New Game button
        newGameButton = new Rectangle(buttonX, buttonY, buttonWidth, buttonHeight);
        RenderUtils.drawButton(g, newGameButton, "New Game", true, true);

        // Hall of Fame button
        hallOfFameButton = new Rectangle(buttonX, buttonY + 70, buttonWidth, buttonHeight);
        RenderUtils.drawButton(g, hallOfFameButton, "Hall of Fame", true, false);

        // Quit button
        quitButton = new Rectangle(buttonX, buttonY + 140, buttonWidth, buttonHeight);
        RenderUtils.drawButton(g, quitButton, "Quit", true, false);

        // Instructions at bottom
        g.setColor(GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 11));
        String[] instructions = {
                "Controls: Left click to interact  |  Q or Escape to quit",
                "Objective: Traverse 3 dungeon floors by managing your equipment"
        };
        fm = g.getFontMetrics();
        var instrY = height - 55;
        for (var line : instructions) {
            g.drawString(line, (width - fm.stringWidth(line)) / 2, instrY);
            instrY += 18;
        }
    }

    /**
     * Returns the "New Game" button rectangle.
     *
     * @return the button rectangle
     */
    public Rectangle getNewGameButton() {
        return newGameButton;
    }

    /**
     * Returns the "Hall of Fame" button rectangle.
     *
     * @return the button rectangle
     */
    public Rectangle getHallOfFameButton() {
        return hallOfFameButton;
    }

    /**
     * Returns the "Quit" button rectangle.
     *
     * @return the button rectangle
     */
    public Rectangle getQuitButton() {
        return quitButton;
    }
}