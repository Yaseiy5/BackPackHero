package fr.uge.backpackhero.view;

import fr.uge.backpackhero.model.GameState;

import java.awt.*;

/**
 * Interface for game views.
 * <p>
 * Each view represents a different game screen and knows
 * how to draw itself. Part of the <b>Strategy Pattern</b>
 * for rendering.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public interface GameView {

    /**
     * Draws the view on the graphics context.
     *
     * @param g         the graphics context
     * @param gameState the game state
     * @param width     window width
     * @param height    window height
     */
    void render(Graphics2D g, GameState gameState, int width, int height);
}