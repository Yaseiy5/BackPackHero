package fr.uge.backpackhero.view;

import fr.uge.backpackhero.model.Backpack;
import fr.uge.backpackhero.model.GameState;
import fr.uge.backpackhero.model.Hero;
import fr.uge.backpackhero.model.dungeon.Floor;
import fr.uge.backpackhero.model.dungeon.Room;
import fr.uge.backpackhero.model.dungeon.RoomType;
import fr.uge.backpackhero.model.item.AdjacencyBonus;
import fr.uge.backpackhero.model.item.Item;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Dungeon exploration view (map).
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class ExplorationView implements GameView {

    /**
     * Clickable room rectangles
     */
    private final Map<Room, Rectangle> roomRects = new HashMap<>();

    /**
     * Backpack grid position tracking for item management
     */
    private int backpackGridX;
    private int backpackGridY;
    private int backpackCellSize;
    private int backpackCellGap;
    private int backpackRows;
    private int backpackCols;

    /**
     * Currently selected item for moving
     */
    private Item selectedItem;

    /**
     * Creates the exploration view.
     */
    public ExplorationView() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(Graphics2D g, GameState gameState, int width, int height) {
        RenderUtils.enableAntialiasing(g);
        roomRects.clear();

        // Background gradient
        var bgGradient = new GradientPaint(
                0, 0, new Color(30, 30, 45),
                0, height, GameColors.BACKGROUND
        );
        g.setPaint(bgGradient);
        g.fillRect(0, 0, width, height);

        var hero = gameState.getHero();
        var floor = gameState.getCurrentFloor();

        if (hero == null || floor == null) return;

        var margin = 15;

        // Upper zone: hero stats (fixed height)
        var statsHeight = 90;
        drawHeroStats(g, hero, margin, margin, width - 2 * margin, statsHeight);

        // Central zone: map (flexible)
        var mapY = margin + statsHeight + 10;
        var backpackHeight = 140;
        var mapHeight = height - mapY - backpackHeight - margin - 30;
        drawMap(g, floor, margin, mapY, width - 2 * margin, mapHeight);

        // Lower zone: simplified backpack
        var backpackY = height - backpackHeight - margin - 20;
        drawBackpackPreview(g, hero.getBackpack(), margin, backpackY, width - 2 * margin, backpackHeight);

// Instructions at bottom
        g.setColor(GameColors.TEXT_DARK);
        g.setFont(new Font("SansSerif", Font.ITALIC, 11));
        var instructions = "Click on a highlighted room to move | Green = safe | Red = combat | Q/Escape = quit";
        var fm = g.getFontMetrics();
        g.drawString(instructions, (width - fm.stringWidth(instructions)) / 2, height - 5);
    }

    /**
     * Draws the hero statistics.
     */
    private void drawHeroStats(Graphics2D g, Hero hero, int x, int y, int width, int height) {
        g.setColor(GameColors.PANEL_BG);
        g.fillRoundRect(x, y, width, height, 12, 12);
        g.setColor(GameColors.PANEL_BORDER);
        g.drawRoundRect(x, y, width, height, 12, 12);

        var padding = 12;
        var innerX = x + padding;
        var innerWidth = width - 2 * padding;

        // Name and level
        g.setColor(GameColors.TEXT_TITLE);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString(hero.getName() + " - Level " + hero.getLevel(), innerX, y + 22);

        // Stats line
        var statY = y + 45;
        var barWidth = Math.min(140, innerWidth / 4);
        var barHeight = 18;
        var spacing = 20;

        // Health bar
        drawStatBar(g, "HP", hero.getCurrentHealth(), hero.getMaxHealth(),
                GameColors.HERO_HEALTH, innerX, statY, barWidth, barHeight);

        var currentX = innerX + barWidth + spacing;

        // Énergie
        g.setColor(GameColors.HERO_ENERGY);
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        g.drawString("⚡ " + hero.getEnergy() + "/3", currentX, statY + 13);
        currentX += 60;

        // Mana
        g.setColor(GameColors.HERO_MANA);
        g.drawString("✦ " + hero.getMana(), currentX, statY + 13);
        currentX += 50;

        // Or
        g.setColor(GameColors.TEXT_TITLE);
        g.drawString("◉ " + hero.getGoldAmount(), currentX, statY + 13);
        currentX += 60;

        // Protection if present
        if (hero.getProtection() > 0) {
            g.setColor(GameColors.HERO_PROTECTION);
            g.drawString("🛡 " + hero.getProtection(), currentX, statY + 13);
        }

        // XP (below)
        g.setColor(GameColors.TEXT_DARK);
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g.drawString("XP: " + hero.getExperience() + "/" + hero.getExperienceForNextLevel(),
                innerX, y + height - 10);
    }

    /**
     * Draws a stat bar.
     */
    private void drawStatBar(Graphics2D g, String label, int current, int max,
                             Color color, int x, int y, int width, int height) {
        // Background
        g.setColor(GameColors.HERO_HEALTH_BG);
        g.fillRoundRect(x, y, width, height, 6, 6);

        // Bar
        var filledWidth = Math.max(0, (int) ((current / (float) max) * width));
        g.setColor(color);
        g.fillRoundRect(x, y, filledWidth, height, 6, 6);

        // Border
        g.setColor(GameColors.PANEL_BORDER);
        g.drawRoundRect(x, y, width, height, 6, 6);

        // Text
        g.setColor(GameColors.TEXT);
        g.setFont(new Font("SansSerif", Font.BOLD, 10));
        var text = label + ": " + current + "/" + max;
        var fm = g.getFontMetrics();
        var textX = x + (width - fm.stringWidth(text)) / 2;
        var textY = y + (height + fm.getAscent() - fm.getDescent()) / 2;
        g.drawString(text, textX, textY);
    }

    /**
     * Draws the dungeon map.
     */
    private void drawMap(Graphics2D g, Floor floor, int x, int y, int width, int height) {
        g.setColor(GameColors.PANEL_BG);
        g.fillRoundRect(x, y, width, height, 12, 12);
        g.setColor(GameColors.PANEL_BORDER);
        g.drawRoundRect(x, y, width, height, 12, 12);

        var padding = 12;

        // Title
        g.setColor(GameColors.TEXT_TITLE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("Floor " + floor.getFloorNumber() + " / 3", x + padding, y + 20);

        // Dynamic room size calculation
        var titleHeight = 30;
        var legendHeight = 25;
        var availableHeight = height - titleHeight - legendHeight - 2 * padding;
        var availableWidth = width - 2 * padding;

        var roomGap = 4;
        var roomSize = Math.min(
                (availableWidth - (Floor.COLS - 1) * roomGap) / Floor.COLS,
                (availableHeight - (Floor.ROWS - 1) * roomGap) / Floor.ROWS
        );
        roomSize = Math.max(25, Math.min(50, roomSize)); // Limit between 25 and 50

        var mapWidth = Floor.COLS * roomSize + (Floor.COLS - 1) * roomGap;
        var mapHeight = Floor.ROWS * roomSize + (Floor.ROWS - 1) * roomGap;
        var startX = x + (width - mapWidth) / 2;
        var startY = y + titleHeight + (availableHeight - mapHeight) / 2;

        var currentRoom = floor.getCurrentRoom();
        var rooms = floor.getRooms();

        // Draw connections first
        g.setColor(new Color(100, 100, 120));
        g.setStroke(new BasicStroke(2));

        for (var row = 0; row < Floor.ROWS; row++) {
            for (var col = 0; col < Floor.COLS; col++) {
                var room = rooms[row][col];
                if (room == null) continue;

                var roomX = startX + col * (roomSize + roomGap) + roomSize / 2;
                var roomY = startY + row * (roomSize + roomGap) + roomSize / 2;

                // Right connection
                if (col < Floor.COLS - 1 && rooms[row][col + 1] != null) {
                    var nextX = startX + (col + 1) * (roomSize + roomGap) + roomSize / 2;
                    g.drawLine(roomX, roomY, nextX, roomY);
                }

                // Bottom connection
                if (row < Floor.ROWS - 1 && rooms[row + 1][col] != null) {
                    var nextY = startY + (row + 1) * (roomSize + roomGap) + roomSize / 2;
                    g.drawLine(roomX, roomY, roomX, nextY);
                }
            }
        }

        g.setStroke(new BasicStroke(1));

        // Get reachable rooms via pathfinding
        var reachableRooms = floor.getReachableRooms();

        // Draw rooms
        for (var row = 0; row < Floor.ROWS; row++) {
            for (var col = 0; col < Floor.COLS; col++) {
                var room = rooms[row][col];
                if (room == null) continue;

                var roomX = startX + col * (roomSize + roomGap);
                var roomY = startY + row * (roomSize + roomGap);

                var isReachable = reachableRooms.contains(room);
                drawRoom(g, room, roomX, roomY, roomSize, room == currentRoom, isReachable);
                roomRects.put(room, new Rectangle(roomX, roomY, roomSize, roomSize));
            }
        }

        // Legend at bottom
        drawLegend(g, x + padding, y + height - legendHeight - 5);
    }

    /**
     * Draws a room.
     */
    private void drawRoom(Graphics2D g, Room room, int x, int y, int size,
                          boolean isCurrent, boolean isReachable) {
        var color = getRoomColor(room);

        // Highlight effect for clickable reachable rooms
        if (isReachable && !isCurrent) {
            // Glowing halo to indicate room is accessible
            Color haloColor;
            if (room.getType() == RoomType.ENEMY && !room.isCleared()) {
                // Red halo for enemies
                haloColor = new Color(255, 100, 100, 80);
            } else {
                // Green halo for safe rooms
                haloColor = new Color(100, 255, 150, 80);
            }
            g.setColor(haloColor);
            g.fillRoundRect(x - 4, y - 4, size + 8, size + 8, 12, 12);
        }

        // Current room with special effect
        if (isCurrent) {
            g.setColor(new Color(100, 200, 255, 60));
            g.fillRoundRect(x - 3, y - 3, size + 6, size + 6, 10, 10);
        }

        g.setColor(color);
        g.fillRoundRect(x, y, size, size, 8, 8);

        // Bordure
        if (isCurrent) {
            g.setColor(new Color(100, 220, 255));
            g.setStroke(new BasicStroke(3));
        } else if (isReachable) {
            if (room.getType() == RoomType.ENEMY && !room.isCleared()) {
                g.setColor(new Color(255, 130, 100));
            } else {
                g.setColor(new Color(100, 255, 180));
            }
            g.setStroke(new BasicStroke(2.5f));
        } else {
            g.setColor(new Color(80, 80, 100));
            g.setStroke(new BasicStroke(1));
        }
        g.drawRoundRect(x, y, size, size, 8, 8);
        g.setStroke(new BasicStroke(1));

        // Icône
        var icon = getRoomIcon(room.getType());
        if (!icon.isEmpty()) {
            g.setColor(isCurrent ? Color.WHITE : GameColors.TEXT);
            var fontSize = Math.max(12, size / 3);
            g.setFont(new Font("SansSerif", Font.BOLD, fontSize));
            var fm = g.getFontMetrics();
            var textX = x + (size - fm.stringWidth(icon)) / 2;
            var textY = y + (size + fm.getAscent() - fm.getDescent()) / 2;
            g.drawString(icon, textX, textY);
        }

        // "YOU" indicator for current room
        if (isCurrent && size >= 35) {
            g.setColor(new Color(100, 220, 255));
            g.setFont(new Font("SansSerif", Font.BOLD, 8));
            g.drawString("YOU", x + 2, y + size - 3);
        }
    }

    /**
     * Returns the color of a room.
     */
    private Color getRoomColor(Room room) {
        if (room.isCleared() && room.getType() == RoomType.ENEMY) {
            return GameColors.ROOM_CLEARED;
        }

        if (room.isVisited() && room.getType() == RoomType.CORRIDOR) {
            return GameColors.ROOM_VISITED;
        }

        return switch (room.getType()) {
            case START -> GameColors.ROOM_START;
            case CORRIDOR -> GameColors.ROOM_CORRIDOR;
            case ENEMY -> GameColors.ROOM_ENEMY;
            case MERCHANT -> GameColors.ROOM_MERCHANT;
            case HEALER -> GameColors.ROOM_HEALER;
            case TREASURE -> GameColors.ROOM_TREASURE;
            case EXIT -> GameColors.ROOM_EXIT;
            default -> GameColors.ROOM_CORRIDOR;
        };
    }

    /**
     * Returns the icon of a room type.
     */
    private String getRoomIcon(RoomType type) {
        return switch (type) {
            case START -> "S";
            case CORRIDOR -> "";
            case ENEMY -> "!";
            case MERCHANT -> "$";
            case HEALER -> "+";
            case TREASURE -> "★";
            case EXIT -> "E";
            default -> "";
        };
    }

    /**
     * Draws the map legend.
     */
    private void drawLegend(Graphics2D g, int x, int y) {
        g.setFont(new Font("SansSerif", Font.PLAIN, 9));

        var offsetX = 0;
        var itemSize = 10;
        var gap = 50;

        drawLegendItem(g, x + offsetX, y, itemSize, GameColors.ROOM_START, "Start");
        offsetX += gap;
        drawLegendItem(g, x + offsetX, y, itemSize, GameColors.ROOM_ENEMY, "Combat");
        offsetX += gap;
        drawLegendItem(g, x + offsetX, y, itemSize, GameColors.ROOM_MERCHANT, "Shop");
        offsetX += gap;
        drawLegendItem(g, x + offsetX, y, itemSize, GameColors.ROOM_HEALER, "Healer");
        offsetX += gap;
        drawLegendItem(g, x + offsetX, y, itemSize, GameColors.ROOM_TREASURE, "Treasure");
        offsetX += gap;
        drawLegendItem(g, x + offsetX, y, itemSize, GameColors.ROOM_EXIT, "Exit");
        offsetX += gap;
        drawLegendItem(g, x + offsetX, y, itemSize, GameColors.ROOM_CLEARED, "Done");
    }

    /**
     * Draws a legend item.
     */
    private void drawLegendItem(Graphics2D g, int x, int y, int size, Color color, String label) {
        g.setColor(color);
        g.fillRect(x, y, size, size);
        g.setColor(GameColors.PANEL_BORDER);
        g.drawRect(x, y, size, size);
        g.setColor(GameColors.TEXT_DARK);
        g.drawString(label, x + size + 3, y + size - 1);
    }

    /**
     * Draws a backpack preview with a clearer style.
     */
    private void drawBackpackPreview(Graphics2D g, Backpack backpack, int x, int y, int width, int height) {
        // Panel background
        g.setColor(new Color(35, 38, 52));
        g.fillRoundRect(x, y, width, height, 12, 12);
        g.setColor(new Color(70, 75, 95));
        g.drawRoundRect(x, y, width, height, 12, 12);

        var padding = 15;

        // Title with icon
        g.setColor(GameColors.TEXT_TITLE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("🎒 Backpack (click items to reorganize)", x + padding, y + 20);

        // Cell size calculation - larger for better visibility
        var gridStartY = y + 30;
        var availableHeight = height - 40;
        var rows = backpack.getRows();
        var cols = backpack.getCols();
        var cellSize = Math.min(60, (availableHeight - 6) / rows);
        var cellGap = 3;
        var gridWidth = cols * cellSize + (cols - 1) * cellGap;
        var gridHeight = rows * cellSize + (rows - 1) * cellGap;
        var startX = x + padding;

        // Store grid info for click detection
        this.backpackGridX = startX;
        this.backpackGridY = gridStartY;
        this.backpackCellSize = cellSize;
        this.backpackCellGap = cellGap;
        this.backpackRows = rows;
        this.backpackCols = cols;

        // Grid background
        g.setColor(new Color(25, 28, 38));
        g.fillRoundRect(startX - 4, gridStartY - 4, gridWidth + 8, gridHeight + 8, 8, 8);

        var grid = backpack.getGrid();

        for (var row = 0; row < rows; row++) {
            for (var col = 0; col < cols; col++) {
                var cellX = startX + col * (cellSize + cellGap);
                var cellY = gridStartY + row * (cellSize + cellGap);

                var item = grid[row][col];
                var isSelected = item != null && item == selectedItem;

                // Cell background
                if (item != null) {
                    var itemColor = getItemColor(item);

                    // Highlight selected item
                    if (isSelected) {
                        g.setColor(new Color(255, 255, 100, 80));
                        g.fillRoundRect(cellX - 2, cellY - 2, cellSize + 4, cellSize + 4, 8, 8);
                    }

                    // Gradient for 3D effect
                    var gp = new GradientPaint(
                            cellX, cellY, itemColor.brighter(),
                            cellX + cellSize, cellY + cellSize, itemColor.darker()
                    );
                    g.setPaint(gp);
                    g.fillRoundRect(cellX, cellY, cellSize, cellSize, 6, 6);

                    // Colored border (thicker if selected)
                    g.setColor(isSelected ? Color.YELLOW : itemColor.brighter());
                    g.setStroke(new BasicStroke(isSelected ? 3 : 2));
                    g.drawRoundRect(cellX, cellY, cellSize, cellSize, 6, 6);
                    g.setStroke(new BasicStroke(1));

                    // Adjacency bonus indicator
                    if (item instanceof AdjacencyBonus) {
                        g.setColor(new Color(100, 255, 100));
                        g.fillOval(cellX + cellSize - 8, cellY + 2, 6, 6);
                    }

                    // Item initial at center
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("SansSerif", Font.BOLD, 14));
                    var initial = item.getName().substring(0, 1).toUpperCase();
                    var fm = g.getFontMetrics();
                    var textX = cellX + (cellSize - fm.stringWidth(initial)) / 2;
                    var textY = cellY + (cellSize + fm.getAscent() - fm.getDescent()) / 2;
                    g.drawString(initial, textX, textY);
                } else {
                    // Empty cell - highlight if item is selected (valid drop target)
                    if (selectedItem != null) {
                        g.setColor(new Color(80, 120, 80));
                    } else {
                        g.setColor(new Color(45, 48, 60));
                    }
                    g.fillRoundRect(cellX, cellY, cellSize, cellSize, 6, 6);
                    g.setColor(selectedItem != null ? new Color(100, 160, 100) : new Color(60, 63, 75));
                    g.drawRoundRect(cellX, cellY, cellSize, cellSize, 6, 6);
                }
            }
        }

        // Item list on the right with improved style
        var listX = startX + gridWidth + 25;
        var listY = y + 28;
        var listWidth = width - gridWidth - padding * 2 - 30;

        // List title
        g.setColor(GameColors.TEXT);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.drawString("Active equipment:", listX, listY);
        listY += 16;

        var placedItems = backpack.getPlacedItems();
        var maxDisplay = Math.min(placedItems.size(), (height - 50) / 13);

        for (var i = 0; i < maxDisplay; i++) {
            var item = placedItems.get(i).item();
            var itemColor = getItemColor(item);

            // Small colored indicator
            g.setColor(itemColor);
            g.fillRoundRect(listX, listY + i * 13 - 8, 4, 10, 2, 2);

            // Item name
            g.setColor(itemColor.brighter());
            g.setFont(new Font("SansSerif", Font.PLAIN, 10));
            var name = item.getName();
            if (name.length() > 20) name = name.substring(0, 17) + "...";
            g.drawString(name, listX + 8, listY + i * 13);
        }

        if (placedItems.isEmpty()) {
            g.setColor(GameColors.TEXT_DARK);
            g.setFont(new Font("SansSerif", Font.ITALIC, 10));
            g.drawString("(empty)", listX + 8, listY);
        } else if (placedItems.size() > maxDisplay) {
            g.setColor(GameColors.TEXT_DARK);
            g.drawString("... +" + (placedItems.size() - maxDisplay) + " more", listX + 8, listY + maxDisplay * 13);
        }
    }

    /**
     * Returns the color of an item based on its rarity.
     */
    private Color getItemColor(Item item) {
        return switch (item.getRarity()) {
            case COMMON -> GameColors.ITEM_COMMON;
            case UNCOMMON -> GameColors.ITEM_UNCOMMON;
            case RARE -> GameColors.ITEM_RARE;
            case EPIC -> GameColors.ITEM_EPIC;
            case LEGENDARY -> GameColors.ITEM_LEGENDARY;
        };
    }

    /**
     * Returns the room at the given position.
     *
     * @param x X position of click
     * @param y Y position of click
     * @return the clicked room, or null
     */
    public Room getRoomAt(int x, int y) {
        for (var entry : roomRects.entrySet()) {
            if (entry.getValue().contains(x, y)) {
                return entry.getKey();
            }
        }
        return null;
    }

    // ========== INVENTORY MANAGEMENT ==========

    /**
     * Returns the backpack position at the given screen coordinates.
     *
     * @param x X screen coordinate
     * @param y Y screen coordinate
     * @return array [row, col], or null if not in backpack grid
     */
    public int[] getBackpackPositionAt(int x, int y) {
        if (backpackCellSize == 0 || backpackRows == 0 || backpackCols == 0) return null;

        var relX = x - backpackGridX;
        var relY = y - backpackGridY;

        if (relX < 0 || relY < 0) return null;

        // Calculate total cell size including gap
        var totalCellWidth = backpackCellSize + backpackCellGap;

        // Check if beyond the grid
        var gridTotalWidth = backpackCols * backpackCellSize + (backpackCols - 1) * backpackCellGap;
        var gridTotalHeight = backpackRows * backpackCellSize + (backpackRows - 1) * backpackCellGap;

        if (relX >= gridTotalWidth || relY >= gridTotalHeight) {
            return null;
        }

        // Calculate which cell we're in
        var col = relX / totalCellWidth;
        var row = relY / totalCellWidth;

        // Clamp to valid range (handle edge case at last cell)
        col = Math.min(col, backpackCols - 1);
        row = Math.min(row, backpackRows - 1);

        // Check if within grid bounds
        if (row < 0 || row >= backpackRows || col < 0 || col >= backpackCols) {
            return null;
        }

        return new int[]{row, col};
    }

    /**
     * Returns the currently selected item.
     *
     * @return the selected item, or null if none
     */
    public Item getSelectedItem() {
        return selectedItem;
    }

    /**
     * Sets the selected item.
     *
     * @param item the item to select, or null to deselect
     */
    public void setSelectedItem(Item item) {
        this.selectedItem = item;
    }

    /**
     * Clears the current selection.
     */
    public void clearSelection() {
        this.selectedItem = null;
    }
}