package fr.uge.backpackhero.view;

import fr.uge.backpackhero.model.Backpack;
import fr.uge.backpackhero.model.GameState;
import fr.uge.backpackhero.model.Hero;
import fr.uge.backpackhero.model.dungeon.Room;
import fr.uge.backpackhero.model.item.Item;

import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Treasure room view.
 * <p>
 * Displays treasure items and allows the player to collect them
 * into their backpack with a clear and intuitive interface.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class TreasureView implements GameView {

    private static final int TREASURE_ITEM_SIZE = 80;
    private static final int TREASURE_ITEM_GAP = 15;
    private final Map<Item, Rectangle> treasureItemBounds = new HashMap<>();
    private final Map<Item, Rectangle> backpackItemBounds = new HashMap<>();
    /**
     * Dynamic cell size for the backpack (calculated based on panel size)
     */
    private int cellSize = 80;
    private Rectangle leaveButton;
    private Rectangle rotateButton;
    private Rectangle discardButton;
    private Item selectedTreasureItem;
    private Item selectedBackpackItem;
    private String feedbackMessage = "";
    private boolean feedbackSuccess = true;

    // For placement in backpack
    private int backpackStartX, backpackStartY;

    /**
     * Current backpack rows (updated during render)
     */
    private int currentRows;

    /**
     * Current backpack cols (updated during render)
     */
    private int currentCols;

    /**
     * Creates a new treasure room view.
     */
    public TreasureView() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(Graphics2D g, GameState state, int width, int height) {
        RenderUtils.enableAntialiasing(g);
        treasureItemBounds.clear();
        backpackItemBounds.clear();

        // Golden gradient background
        var bg = new GradientPaint(0, 0, new Color(50, 42, 25),
                width, height, new Color(70, 60, 35));
        g.setPaint(bg);
        g.fillRect(0, 0, width, height);

        var room = state.getCurrentRoom();
        var hero = state.getHero();
        if (room == null || hero == null) return;

        // Two-column layout
        var margin = 30;
        var columnGap = 30;
        var columnWidth = (width - 2 * margin - columnGap) / 2;
        var contentHeight = height - 2 * margin - 60;

        // === LEFT COLUMN: Available treasures ===
        var leftX = margin;
        var topY = margin;

        drawTreasurePanel(g, state, leftX, topY, columnWidth, contentHeight);

        // === RIGHT COLUMN: Backpack ===
        var rightX = margin + columnWidth + columnGap;

        drawBackpackPanel(g, hero.getBackpack(), rightX, topY, columnWidth, contentHeight);

        // === BOTTOM ZONE: Button + feedback ===
        var bottomY = height - margin - 50;

        // Feedback message
        if (!feedbackMessage.isEmpty()) {
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            g.setColor(feedbackSuccess ? new Color(100, 220, 100) : new Color(255, 100, 100));
            var fm = g.getFontMetrics();
            g.drawString(feedbackMessage, (width - fm.stringWidth(feedbackMessage)) / 2, bottomY - 10);
        }

        // Leave button
        var btnWidth = 220;
        var btnHeight = 45;
        var btnX = (width - btnWidth) / 2;
        var btnY = bottomY;

        leaveButton = new Rectangle(btnX, btnY, btnWidth, btnHeight);
        RenderUtils.drawButton(g, leaveButton, "Continue exploration", true, true);
    }

    /**
     * Draws the available treasures panel.
     */
    private void drawTreasurePanel(Graphics2D g, GameState state, int x, int y, int width, int height) {
        var room = state.getCurrentRoom();
        var treasures = room.getTreasureItems();

        // Panel background
        g.setColor(new Color(40, 35, 30, 220));
        g.fillRoundRect(x, y, width, height, 15, 15);
        g.setColor(new Color(200, 170, 80));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, width, height, 15, 15);
        g.setStroke(new BasicStroke(1));

        var padding = 20;
        var innerX = x + padding;
        var innerY = y + padding;
        var innerWidth = width - 2 * padding;

        // Title with icon
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        g.setColor(new Color(255, 215, 0));
        g.drawString("★ Treasures found", innerX, innerY + 20);

        // Instructions
        g.setFont(new Font("SansSerif", Font.ITALIC, 12));
        g.setColor(new Color(200, 180, 140));
        g.drawString("Click on a treasure to select it", innerX, innerY + 40);

        var itemY = innerY + 60;

        if (treasures.isEmpty()) {
            g.setFont(new Font("SansSerif", Font.ITALIC, 16));
            g.setColor(new Color(150, 140, 120));
            g.drawString("The chest is empty!", innerX, itemY + 40);
            g.drawString("All treasures have been collected.", innerX, itemY + 65);
        } else {
            // Display items in grid
            var itemsPerRow = Math.max(1, innerWidth / (TREASURE_ITEM_SIZE + TREASURE_ITEM_GAP));
            var itemX = innerX;

            for (var i = 0; i < treasures.size(); i++) {
                var item = treasures.get(i);
                var bounds = new Rectangle(itemX, itemY, TREASURE_ITEM_SIZE, TREASURE_ITEM_SIZE);
                treasureItemBounds.put(item, bounds);

                var isSelected = item == selectedTreasureItem;
                drawTreasureItem(g, item, itemX, itemY, TREASURE_ITEM_SIZE, isSelected);

                itemX += TREASURE_ITEM_SIZE + TREASURE_ITEM_GAP;
                if ((i + 1) % itemsPerRow == 0) {
                    itemX = innerX;
                    itemY += TREASURE_ITEM_SIZE + 30;
                }
            }
        }

        // Info on the selected item
        if (selectedTreasureItem != null) {
            var infoY = y + height - 110;

            g.setColor(new Color(60, 50, 35));
            g.fillRoundRect(innerX - 5, infoY, innerWidth + 10, 95, 10, 10);
            g.setColor(new Color(255, 215, 0, 150));
            g.drawRoundRect(innerX - 5, infoY, innerWidth + 10, 95, 10, 10);

            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            g.setColor(RenderUtils.getItemColor(selectedTreasureItem).brighter());
            g.drawString(selectedTreasureItem.getName(), innerX + 5, infoY + 22);

            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.setColor(Color.WHITE);
            g.drawString("Rarity: " + selectedTreasureItem.getRarity().name(), innerX + 5, infoY + 42);
            g.drawString("Size: " + selectedTreasureItem.getWidth() + " × " + selectedTreasureItem.getHeight() + " cells",
                    innerX + 5, infoY + 58);

            // Rotation button
            var rotateBtnWidth = 100;
            var rotateBtnHeight = 28;
            var rotateBtnX = innerX + innerWidth - rotateBtnWidth;
            var rotateBtnY = infoY + 40;
            rotateButton = new Rectangle(rotateBtnX, rotateBtnY, rotateBtnWidth, rotateBtnHeight);

            g.setColor(new Color(180, 140, 60));
            g.fillRoundRect(rotateBtnX, rotateBtnY, rotateBtnWidth, rotateBtnHeight, 8, 8);
            g.setColor(new Color(255, 215, 100));
            g.drawRoundRect(rotateBtnX, rotateBtnY, rotateBtnWidth, rotateBtnHeight, 8, 8);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            var fmBtn = g.getFontMetrics();
            var rotateText = "↻ Rotate";
            g.drawString(rotateText, rotateBtnX + (rotateBtnWidth - fmBtn.stringWidth(rotateText)) / 2,
                    rotateBtnY + (rotateBtnHeight + fmBtn.getAscent() - fmBtn.getDescent()) / 2);

            g.setColor(new Color(100, 255, 150));
            g.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g.drawString("→ Click on a green cell to place", innerX + 5, infoY + 88);
        } else {
            rotateButton = null;
        }
    }

    /**
     * Draws a treasure item.
     */
    private void drawTreasureItem(Graphics2D g, Item item, int x, int y, int size, boolean isSelected) {
        var itemColor = RenderUtils.getItemColor(item);

        // Selection effect
        if (isSelected) {
            g.setColor(new Color(255, 255, 100, 100));
            g.fillRoundRect(x - 6, y - 6, size + 12, size + 12, 12, 12);

            g.setColor(new Color(255, 255, 150));
            g.setStroke(new BasicStroke(3));
            g.drawRoundRect(x - 4, y - 4, size + 8, size + 8, 10, 10);
            g.setStroke(new BasicStroke(1));
        }

        // Gradient background
        var gp = new GradientPaint(
                x, y, itemColor.brighter(),
                x + size, y + size, itemColor.darker().darker()
        );
        g.setPaint(gp);
        g.fillRoundRect(x, y, size, size, 10, 10);

        // Border
        g.setColor(isSelected ? Color.WHITE : itemColor.brighter());
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, size, size, 10, 10);
        g.setStroke(new BasicStroke(1));

        // Icon in center (first letter)
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 28));
        var initial = item.getName().substring(0, 1).toUpperCase();
        var fm = g.getFontMetrics();
        var textX = x + (size - fm.stringWidth(initial)) / 2;
        var textY = y + (size + fm.getAscent() - fm.getDescent()) / 2 - 5;
        g.drawString(initial, textX, textY);

        // Name below
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        var name = item.getName();
        if (name.length() > 10) name = name.substring(0, 9) + "…";
        fm = g.getFontMetrics();
        g.setColor(isSelected ? new Color(255, 255, 200) : Color.WHITE);
        g.drawString(name, x + (size - fm.stringWidth(name)) / 2, y + size + 15);
    }

    /**
     * Draws the backpack panel.
     */
    private void drawBackpackPanel(Graphics2D g, Backpack backpack, int x, int y, int width, int height) {
        // Panel background
        g.setColor(new Color(35, 38, 50, 220));
        g.fillRoundRect(x, y, width, height, 15, 15);
        g.setColor(new Color(100, 120, 180));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, width, height, 15, 15);
        g.setStroke(new BasicStroke(1));

        var padding = 20;
        var innerX = x + padding;
        var innerY = y + padding;

        // Title
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        g.setColor(new Color(180, 200, 255));
        g.drawString("🎒 Your backpack", innerX, innerY + 20);

        // Instructions
        g.setFont(new Font("SansSerif", Font.ITALIC, 12));
        if (selectedTreasureItem != null) {
            g.setColor(new Color(100, 255, 150));
            g.drawString("Green cells = placement possible", innerX, innerY + 40);
        } else if (selectedBackpackItem != null) {
            g.setColor(new Color(255, 150, 100));
            g.drawString("Click on Discard to remove the item", innerX, innerY + 40);
        } else {
            g.setColor(new Color(150, 160, 180));
            g.drawString("Click on an item to discard it", innerX, innerY + 40);
        }

        // Dynamic cell size calculation based on available width
        var availableWidth = width - 2 * padding - 20;
        var rows = backpack.getRows();
        var cols = backpack.getCols();
        currentRows = rows;
        currentCols = cols;
        cellSize = availableWidth / cols;
        cellSize = Math.max(40, Math.min(100, cellSize)); // Reasonable limits

        // Grid size calculation
        var gridX = x + (width - cols * cellSize) / 2;
        var gridY = innerY + 60;
        backpackStartX = gridX;
        backpackStartY = gridY;

        // Grid background
        var gridWidth = cols * cellSize + 10;
        var gridHeight = rows * cellSize + 10;
        g.setColor(new Color(25, 28, 40));
        g.fillRoundRect(gridX - 5, gridY - 5, gridWidth, gridHeight, 10, 10);

        // Calculate cells where the item can be placed
        var canPlaceGrid = new boolean[rows][cols];
        if (selectedTreasureItem != null) {
            // For each possible starting position, check if placement is possible
            for (var row = 0; row < rows; row++) {
                for (var col = 0; col < cols; col++) {
                    if (backpack.canPlace(selectedTreasureItem, row, col)) {
                        // Mark all cells the item would occupy
                        var shape = selectedTreasureItem.getShape();
                        for (var i = 0; i < selectedTreasureItem.getHeight(); i++) {
                            for (var j = 0; j < selectedTreasureItem.getWidth(); j++) {
                                if (shape[i][j] && row + i < rows && col + j < cols) {
                                    canPlaceGrid[row + i][col + j] = true;
                                }
                            }
                        }
                    }
                }
            }
        }

        // Draw cells
        for (var row = 0; row < rows; row++) {
            for (var col = 0; col < cols; col++) {
                var cx = gridX + col * cellSize;
                var cy = gridY + row * cellSize;

                var item = backpack.getItemAt(row, col);
                var canPlace = canPlaceGrid[row][col];
                var isSelected = item != null && item == selectedBackpackItem;

                drawBackpackCell(g, cx, cy, cellSize, item, canPlace, isSelected);

                // Register bounds for items (only the first cell)
                if (item != null && !backpackItemBounds.containsKey(item)) {
                    var placement = backpack.getPlacedItems().stream()
                            .filter(pi -> pi.item() == item)
                            .findFirst();
                    if (placement.isPresent() && placement.get().row() == row && placement.get().col() == col) {
                        int itemW = item.getWidth() * cellSize;
                        int itemH = item.getHeight() * cellSize;
                        backpackItemBounds.put(item, new Rectangle(cx, cy, itemW, itemH));
                    }
                }
            }
        }

        // Discard button if a backpack item is selected
        if (selectedBackpackItem != null) {
            var discardBtnWidth = 120;
            var discardBtnHeight = 32;
            var discardBtnX = gridX + (cols * cellSize - discardBtnWidth) / 2;
            var discardBtnY = gridY + rows * cellSize + 10;
            discardButton = new Rectangle(discardBtnX, discardBtnY, discardBtnWidth, discardBtnHeight);

            g.setColor(new Color(180, 60, 60));
            g.fillRoundRect(discardBtnX, discardBtnY, discardBtnWidth, discardBtnHeight, 8, 8);
            g.setColor(new Color(255, 100, 100));
            g.drawRoundRect(discardBtnX, discardBtnY, discardBtnWidth, discardBtnHeight, 8, 8);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            var fmBtn = g.getFontMetrics();
            var discardText = "🗑 Discard";
            g.drawString(discardText, discardBtnX + (discardBtnWidth - fmBtn.stringWidth(discardText)) / 2,
                    discardBtnY + (discardBtnHeight + fmBtn.getAscent() - fmBtn.getDescent()) / 2);
        } else {
            discardButton = null;
        }

        // List of equipped items
        var listY = gridY + rows * cellSize + (selectedBackpackItem != null ? 55 : 25);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.setColor(new Color(180, 200, 255));
        g.drawString("Equipped items:", innerX, listY);

        listY += 18;
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));

        var placedItems = backpack.getPlacedItems();
        var maxDisplay = Math.min(placedItems.size(), 6);

        for (var i = 0; i < maxDisplay; i++) {
            var item = placedItems.get(i).item();
            var itemColor = RenderUtils.getItemColor(item);

            // Indicateur coloré
            g.setColor(itemColor);
            g.fillRoundRect(innerX, listY + i * 16 - 9, 6, 12, 3, 3);

            // Nom
            g.setColor(itemColor.brighter());
            g.drawString(item.getName(), innerX + 12, listY + i * 16);
        }

        if (placedItems.isEmpty()) {
            g.setColor(new Color(100, 110, 130));
            g.setFont(new Font("SansSerif", Font.ITALIC, 11));
            g.drawString("No equipment", innerX + 12, listY);
        } else if (placedItems.size() > maxDisplay) {
            g.setColor(new Color(100, 110, 130));
            g.drawString("+ " + (placedItems.size() - maxDisplay) + " more", innerX + 12, listY + maxDisplay * 16);
        }
    }

    /**
     * Draws a backpack cell.
     */
    private void drawBackpackCell(Graphics2D g, int x, int y, int size, Item item, boolean canPlace, boolean isSelected) {
        var innerSize = size - 4;
        var innerX = x + 2;
        var innerY = y + 2;

        if (item != null) {
            // Cell with item
            var itemColor = RenderUtils.getItemColor(item);

            // Selection effect for discarding
            if (isSelected) {
                g.setColor(new Color(255, 100, 100, 150));
                g.fillRoundRect(x - 2, y - 2, size + 4, size + 4, 10, 10);
            }

            var gp = new GradientPaint(
                    innerX, innerY, isSelected ? itemColor : itemColor.brighter(),
                    innerX + innerSize, innerY + innerSize, itemColor.darker()
            );
            g.setPaint(gp);
            g.fillRoundRect(innerX, innerY, innerSize, innerSize, 8, 8);

            // Border
            g.setColor(isSelected ? new Color(255, 100, 100) : itemColor.brighter());
            g.setStroke(new BasicStroke(isSelected ? 3 : 2));
            g.drawRoundRect(innerX, innerY, innerSize, innerSize, 8, 8);
            g.setStroke(new BasicStroke(1));

            // Initial
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 18));
            var initial = item.getName().substring(0, 1).toUpperCase();
            var fm = g.getFontMetrics();
            var textX = x + (size - fm.stringWidth(initial)) / 2;
            var textY = y + (size + fm.getAscent() - fm.getDescent()) / 2;
            g.drawString(initial, textX, textY);

        } else if (canPlace) {
            // Cell available for placement
            g.setColor(new Color(80, 200, 100, 180));
            g.fillRoundRect(innerX, innerY, innerSize, innerSize, 8, 8);

            g.setColor(new Color(120, 255, 150));
            g.setStroke(new BasicStroke(3));
            g.drawRoundRect(innerX, innerY, innerSize, innerSize, 8, 8);
            g.setStroke(new BasicStroke(1));

        } else {
            // Empty unavailable cell
            g.setColor(new Color(50, 53, 65));
            g.fillRoundRect(innerX, innerY, innerSize, innerSize, 8, 8);

            g.setColor(new Color(70, 73, 85));
            g.drawRoundRect(innerX, innerY, innerSize, innerSize, 8, 8);
        }
    }

    /**
     * Returns the button to leave the room.
     *
     * @return the button bounds
     */
    public Rectangle getLeaveButton() {
        return leaveButton;
    }

    /**
     * Returns the rotation button.
     *
     * @return the button bounds, or {@code null} if no item is selected
     */
    public Rectangle getRotateButton() {
        return rotateButton;
    }

    /**
     * Returns the treasure item at the given position.
     *
     * @param x X coordinate
     * @param y Y coordinate
     * @return the item, or {@code null} if none
     */
    public Item getTreasureItemAt(int x, int y) {
        for (var entry : treasureItemBounds.entrySet()) {
            if (entry.getValue().contains(x, y)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Returns the backpack position at the given coordinate.
     *
     * @param x X coordinate
     * @param y Y coordinate
     * @return array [row, col], or {@code null} if not in backpack
     */
    public int[] getBackpackPositionAt(int x, int y) {
        if (backpackStartX == 0) return null;

        var relX = x - backpackStartX;
        var relY = y - backpackStartY;

        if (relX < 0 || relY < 0) return null;
        if (relX >= currentCols * cellSize) return null;
        if (relY >= currentRows * cellSize) return null;

        var col = relX / cellSize;
        var row = relY / cellSize;

        if (row >= 0 && row < currentRows && col >= 0 && col < currentCols) {
            return new int[]{row, col};
        }
        return null;
    }

    /**
     * Returns the selected treasure item.
     *
     * @return the selected item
     */
    public Item getSelectedTreasureItem() {
        return selectedTreasureItem;
    }

    /**
     * Sets the selected treasure item.
     *
     * @param item the item to select
     */
    public void setSelectedTreasureItem(Item item) {
        this.selectedTreasureItem = item;
        if (item != null) {
            this.selectedBackpackItem = null; // Deselect backpack item
        }
    }

    /**
     * Returns the selected backpack item.
     *
     * @return the selected item
     */
    public Item getSelectedBackpackItem() {
        return selectedBackpackItem;
    }

    /**
     * Sets the selected backpack item.
     *
     * @param item the item to select
     */
    public void setSelectedBackpackItem(Item item) {
        this.selectedBackpackItem = item;
        if (item != null) {
            this.selectedTreasureItem = null; // Deselect treasure item
        }
    }

    /**
     * Returns the button to discard an item.
     *
     * @return the button bounds, or {@code null} if no item is selected
     */
    public Rectangle getDiscardButton() {
        return discardButton;
    }

    /**
     * Returns the backpack item at the given position.
     *
     * @param x X coordinate
     * @param y Y coordinate
     * @return the item, or {@code null} if none
     */
    public Item getBackpackItemAt(int x, int y) {
        for (var entry : backpackItemBounds.entrySet()) {
            if (entry.getValue().contains(x, y)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Shows a feedback message.
     *
     * @param message the message
     * @param success {@code true} for success, {@code false} for error
     */
    public void showFeedback(String message, boolean success) {
        this.feedbackMessage = message;
        this.feedbackSuccess = success;
    }

    /**
     * Clears the selection.
     */
    public void clearSelection() {
        selectedTreasureItem = null;
        selectedBackpackItem = null;
        feedbackMessage = "";
    }
}