package fr.uge.backpackhero;

import com.github.forax.zen.*;
import fr.uge.backpackhero.controller.GameController;

import java.awt.*;

/**
 * Main entry point for the Backpack Hero game.
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class BackpackHero {

    /**
     * Program entry point.
     *
     * @param args command line arguments (ignored)
     */
    public static void main(String[] args) {
        Application.run(Color.BLACK, context -> {
            GameController controller = new GameController();
            gameLoop(context, controller);
        });
    }

    /**
     * Main game loop.
     *
     * @param context    Zen application context
     * @param controller game controller
     */
    private static void gameLoop(ApplicationContext context, GameController controller) {
        var screenInfo = context.getScreenInfo();
        var width = screenInfo.width();
        var height = screenInfo.height();

        controller.setDimensions(width, height);

        var running = true;

        while (running) {
            context.renderFrame(g -> {
                g.setColor(Color.BLACK);
                g.fillRect(0, 0, width, height);

                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                controller.render(g);
            });

            // Event handling
            var event = context.pollOrWaitEvent(16); // ~60 FPS

            if (event == null) continue;

            switch (event) {
                case PointerEvent pe -> {
                    if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
                        controller.handleClick(createMouseEvent(pe));
                    } else if (pe.action() == PointerEvent.Action.POINTER_MOVE) {
                        controller.handleMouseMove(pe.location().x(), pe.location().y());
                    }
                }
                case KeyboardEvent ke -> {
                    if (ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
                        String keyName = ke.key().name().toUpperCase();
                        if (keyName.equals("Q") || keyName.equals("ESCAPE")) {
                            running = false;
                            context.dispose();
                            System.exit(0);
                        }
                    }
                }
                default -> {
                }
            }
        }
        context.dispose();
        System.exit(0);
    }

    /**
     * Creates a MouseEvent from a Zen PointerEvent.
     *
     * @param pe the pointer event
     * @return a simulated MouseEvent
     */
    private static java.awt.event.MouseEvent createMouseEvent(PointerEvent pe) {
        return new java.awt.event.MouseEvent(
                new Component() {
                },
                java.awt.event.MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(),
                0,
                pe.location().x(),
                pe.location().y(),
                1,
                false
        );
    }
}