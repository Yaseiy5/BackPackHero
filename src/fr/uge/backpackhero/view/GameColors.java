package fr.uge.backpackhero.view;

import java.awt.*;

/**
 * Color constants for the graphical interface.
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public final class GameColors {

    /**
     * Default game font
     */
    public static final String FONT_NAME = "Segoe UI";

    // Base colors
    public static final Color BACKGROUND = new Color(25, 25, 35);
    public static final Color PANEL_BG = new Color(45, 45, 55);
    public static final Color PANEL_BORDER = new Color(70, 70, 90);
    public static final Color TEXT = new Color(245, 245, 245);
    public static final Color TEXT_DARK = new Color(160, 160, 175);
    public static final Color TEXT_TITLE = new Color(255, 220, 100);
    public static final Color TEXT_SUCCESS = new Color(100, 220, 100);
    public static final Color TEXT_ERROR = new Color(255, 100, 100);

    // Hero colors
    public static final Color HERO_HEALTH = new Color(220, 50, 50);
    public static final Color HERO_HEALTH_BG = new Color(80, 30, 30);
    public static final Color HERO_ENERGY = new Color(255, 200, 50);
    public static final Color HERO_MANA = new Color(100, 150, 255);
    public static final Color HERO_PROTECTION = new Color(150, 150, 150);

    // Enemy colors
    public static final Color ENEMY_HEALTH = new Color(200, 80, 80);
    public static final Color ENEMY_BG = new Color(60, 40, 40);
    public static final Color ENEMY_BORDER = new Color(150, 80, 80);
    public static final Color ENEMY_SELECTED = new Color(255, 200, 100);

    // Backpack colors
    public static final Color BACKPACK_CELL = new Color(70, 60, 50);
    public static final Color BACKPACK_CELL_EMPTY = new Color(50, 45, 40);
    public static final Color BACKPACK_BORDER = new Color(120, 100, 80);

    // Item colors by rarity
    public static final Color ITEM_COMMON = new Color(180, 180, 180);
    public static final Color ITEM_UNCOMMON = new Color(100, 200, 100);
    public static final Color ITEM_RARE = new Color(100, 150, 255);
    public static final Color ITEM_EPIC = new Color(200, 100, 255);
    public static final Color ITEM_LEGENDARY = new Color(255, 180, 50);

    // Room colors
    public static final Color ROOM_CORRIDOR = new Color(80, 80, 90);
    public static final Color ROOM_ENEMY = new Color(150, 60, 60);
    public static final Color ROOM_MERCHANT = new Color(60, 150, 60);
    public static final Color ROOM_HEALER = new Color(200, 150, 200);
    public static final Color ROOM_TREASURE = new Color(200, 170, 50);
    public static final Color ROOM_EXIT = new Color(100, 200, 255);
    public static final Color ROOM_START = new Color(255, 200, 100);
    public static final Color ROOM_CURRENT = new Color(255, 255, 100);
    public static final Color ROOM_VISITED = new Color(100, 100, 110);
    public static final Color ROOM_CLEARED = new Color(80, 120, 80);

    // Button colors
    public static final Color BUTTON_BG = new Color(65, 75, 105);
    public static final Color BUTTON_HOVER = new Color(85, 95, 135);
    public static final Color BUTTON_PRESSED = new Color(55, 65, 90);
    public static final Color BUTTON_DISABLED = new Color(45, 45, 55);
    public static final Color BUTTON_TEXT = new Color(245, 245, 245);
    public static final Color BUTTON_PRIMARY = new Color(80, 130, 200);
    public static final Color BUTTON_DANGER = new Color(180, 70, 70);

    // Action colors
    public static final Color ACTION_ATTACK = new Color(200, 80, 80);
    public static final Color ACTION_DEFEND = new Color(100, 150, 200);
    public static final Color ACTION_HEAL = new Color(100, 200, 100);
    public static final Color ACTION_SPECIAL = new Color(200, 150, 100);

    /**
     * Private constructor.
     */
    private GameColors() {
        throw new AssertionError("This class should not be instantiated");
    }
}