package fr.uge.backpackhero.view;

import fr.uge.backpackhero.model.Backpack;
import fr.uge.backpackhero.model.GameState;
import fr.uge.backpackhero.model.Hero;
import fr.uge.backpackhero.model.item.Item;
import fr.uge.backpackhero.model.item.curse.CurseItem;

import java.awt.*;
import java.util.List;

/**
 * View for curse placement phase.
 * <p>
 * When enemies inflict a curse, the player must either:
 * - Place the curse in their backpack (discarding items underneath)
 * - Refuse and take damage (k-th refusal = k damage)
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class CursePlacementView implements GameView {

    private int cellSize = 60;
    private final int cellGap = 4;

    private int backpackStartX, backpackStartY;
    private int currentRows, currentCols;

    private Rectangle refuseButton;
    private int hoveredRow = -1;
    private int hoveredCol = -1;
    private String feedbackMessage = "";

    /**
     * Creates a new curse placement view.
     */
    public CursePlacementView() {
    }

    @Override
    public void render(Graphics2D g, GameState state, int width, int height) {
        RenderUtils.enableAntialiasing(g);

        var hero = state.getHero();
        var curse = state.getPendingCurse();

        if (hero == null || curse == null) return;

        // Dark purple background for curse atmosphere
        var bg = new GradientPaint(0, 0, new Color(30, 15, 40),
                width, height, new Color(50, 20, 60));
        g.setPaint(bg);
        g.fillRect(0, 0, width, height);

        var margin = 30;

        // === HEADER: Curse warning ===
        g.setFont(new Font("SansSerif", Font.BOLD, 28));
        g.setColor(new Color(200, 50, 50));
        var title = "⚠ CURSE RECEIVED! ⚠";
        var fm = g.getFontMetrics();
        g.drawString(title, (width - fm.stringWidth(title)) / 2, margin + 30);

        // Curse info
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g.setColor(new Color(220, 180, 220));
        var info1 = "You must place the curse in your backpack or refuse it.";
        var info2 = "Items under the curse will be DISCARDED!";
        fm = g.getFontMetrics();
        g.drawString(info1, (width - fm.stringWidth(info1)) / 2, margin + 60);
        g.setColor(new Color(255, 150, 150));
        g.drawString(info2, (width - fm.stringWidth(info2)) / 2, margin + 82);

        // === LEFT: Curse preview ===
        var leftWidth = 280;
        var rightWidth = width - leftWidth - 3 * margin;
        var contentTop = margin + 100;
        var contentHeight = height - contentTop - margin - 80;

        drawCursePreview(g, curse, state, margin, contentTop, leftWidth, contentHeight);

        // === RIGHT: Backpack for placement ===
        drawBackpackForPlacement(g, hero.getBackpack(), curse, state,
                margin + leftWidth + margin, contentTop, rightWidth, contentHeight);

        // === BOTTOM: Refuse button and feedback ===
        var bottomY = height - margin - 60;

        // Feedback message
        if (!feedbackMessage.isEmpty()) {
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            g.setColor(new Color(255, 200, 100));
            fm = g.getFontMetrics();
            g.drawString(feedbackMessage, (width - fm.stringWidth(feedbackMessage)) / 2, bottomY - 15);
        }

        // Refuse button with damage warning
        var btnWidth = 280;
        var btnHeight = 50;
        var btnX = (width - btnWidth) / 2;

        refuseButton = new Rectangle(btnX, bottomY, btnWidth, btnHeight);

        var nextDamage = state.getNextRefusalDamage();
        var refusalCount = state.getCurseRefusalCount();
        var refuseText = refusalCount == 0
                ? "Refuse curse (take " + nextDamage + " damage)"
                : "Refuse again (take " + nextDamage + " damage)";

        g.setColor(new Color(120, 40, 40, 200));
        g.fillRoundRect(btnX, bottomY, btnWidth, btnHeight, 10, 10);
        g.setColor(new Color(200, 80, 80));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(btnX, bottomY, btnWidth, btnHeight, 10, 10);
        g.setStroke(new BasicStroke(1));

        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.setColor(new Color(255, 180, 180));
        fm = g.getFontMetrics();
        g.drawString(refuseText, btnX + (btnWidth - fm.stringWidth(refuseText)) / 2,
                bottomY + btnHeight / 2 + 5);

        // Hero HP display
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g.setColor(new Color(200, 200, 200));
        var hpText = "HP: " + hero.getCurrentHealth() + "/" + hero.getMaxHealth();
        g.drawString(hpText, margin, height - margin);
    }

    /**
     * Draws the curse preview panel.
     */
    private void drawCursePreview(Graphics2D g, CurseItem curse, GameState state,
                                  int x, int y, int width, int height) {
        // Panel background
        g.setColor(new Color(40, 20, 50, 230));
        g.fillRoundRect(x, y, width, height, 15, 15);
        g.setColor(new Color(180, 100, 180));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, width, height, 15, 15);
        g.setStroke(new BasicStroke(1));

        var padding = 20;
        var innerX = x + padding;
        var innerY = y + padding;

        // Title
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.setColor(new Color(255, 100, 100));
        g.drawString("☠ " + curse.getName(), innerX, innerY + 20);

        // Curse shape preview
        var previewSize = 40;
        var previewGap = 3;
        var curseWidth = curse.getWidth();
        var curseHeight = curse.getHeight();
        var previewX = innerX + (width - 2 * padding - curseWidth * (previewSize + previewGap)) / 2;
        var previewY = innerY + 50;

        for (var row = 0; row < curseHeight; row++) {
            for (var col = 0; col < curseWidth; col++) {
                var cellX = previewX + col * (previewSize + previewGap);
                var cellY = previewY + row * (previewSize + previewGap);

                // Dark red curse cell
                var curseBg = new GradientPaint(cellX, cellY, new Color(100, 30, 30),
                        cellX + previewSize, cellY + previewSize, new Color(60, 15, 15));
                g.setPaint(curseBg);
                g.fillRoundRect(cellX, cellY, previewSize, previewSize, 5, 5);

                g.setColor(new Color(180, 60, 60));
                g.drawRoundRect(cellX, cellY, previewSize, previewSize, 5, 5);

                // Skull symbol in center
                if (row == curseHeight / 2 && col == curseWidth / 2) {
                    g.setFont(new Font("SansSerif", Font.BOLD, 20));
                    g.setColor(new Color(200, 200, 200));
                    g.drawString("☠", cellX + previewSize / 2 - 8, cellY + previewSize / 2 + 7);
                }
            }
        }

        // Info text
        var infoY = previewY + curseHeight * (previewSize + previewGap) + 30;
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.setColor(new Color(200, 180, 200));
        g.drawString("Size: " + curseWidth + " × " + curseHeight, innerX, infoY);
        g.drawString(curse.getCurseType().getDescription(), innerX, infoY + 20);

        // Removal penalty info
        infoY += 50;
        g.setColor(new Color(255, 180, 100));
        g.drawString("Removal penalty:", innerX, infoY);
        g.setFont(new Font("SansSerif", Font.ITALIC, 12));
        g.setColor(new Color(220, 180, 140));
        g.drawString(curse.getRemovalPenaltyDescription(), innerX, infoY + 18);

        // Refusal counter
        var refusals = state.getCurseRefusalCount();
        if (refusals > 0) {
            infoY += 45;
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            g.setColor(new Color(255, 100, 100));
            g.drawString("Refusals: " + refusals, innerX, infoY);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.setColor(new Color(255, 180, 180));
            g.drawString("Total damage taken: " + (refusals * (refusals + 1) / 2), innerX, infoY + 18);
        }

        // Instructions
        var instrY = y + height - padding - 40;
        g.setFont(new Font("SansSerif", Font.ITALIC, 12));
        g.setColor(new Color(180, 160, 180));
        g.drawString("Click on your backpack to", innerX, instrY);
        g.drawString("place the curse there.", innerX, instrY + 16);
    }

    /**
     * Draws the backpack grid for curse placement.
     */
    private void drawBackpackForPlacement(Graphics2D g, Backpack backpack, CurseItem curse,
                                          GameState state, int x, int y, int width, int height) {
        // Panel background
        g.setColor(new Color(30, 25, 40, 230));
        g.fillRoundRect(x, y, width, height, 15, 15);
        g.setColor(new Color(100, 80, 120));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, width, height, 15, 15);
        g.setStroke(new BasicStroke(1));

        var padding = 20;
        var innerX = x + padding;
        var innerY = y + padding;
        var innerWidth = width - 2 * padding;
        var innerHeight = height - 2 * padding - 30;

        // Title
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.setColor(new Color(180, 160, 200));
        g.drawString("Your Backpack", innerX, innerY + 15);

        currentRows = backpack.getRows();
        currentCols = backpack.getCols();

        // Calculate cell size
        var gridTop = innerY + 30;
        var availableWidth = innerWidth;
        var availableHeight = innerHeight - 30;

        cellSize = Math.min(
                (availableWidth - (currentCols - 1) * cellGap) / currentCols,
                (availableHeight - (currentRows - 1) * cellGap) / currentRows
        );
        cellSize = Math.max(cellSize, 30);

        var gridWidth = currentCols * cellSize + (currentCols - 1) * cellGap;
        var gridHeight = currentRows * cellSize + (currentRows - 1) * cellGap;

        backpackStartX = innerX + (availableWidth - gridWidth) / 2;
        backpackStartY = gridTop + (availableHeight - gridHeight) / 2;

        // Draw grid cells
        var grid = backpack.getGrid();

        for (var row = 0; row < currentRows; row++) {
            for (var col = 0; col < currentCols; col++) {
                var cellX = backpackStartX + col * (cellSize + cellGap);
                var cellY = backpackStartY + row * (cellSize + cellGap);

                var item = grid[row][col];

                // Check if this cell is under the curse hover position
                var underCurse = isUnderCurseHover(row, col, curse);

                if (item != null) {
                    // Cell with item
                    if (underCurse) {
                        // Item will be discarded - red overlay
                        g.setColor(new Color(150, 50, 50, 200));
                    } else {
                        g.setColor(getRarityColor(item.getRarity()));
                    }
                    g.fillRoundRect(cellX, cellY, cellSize, cellSize, 6, 6);

                    if (underCurse) {
                        g.setColor(new Color(255, 100, 100));
                        g.setStroke(new BasicStroke(2));
                        g.drawRoundRect(cellX, cellY, cellSize, cellSize, 6, 6);
                        g.setStroke(new BasicStroke(1));

                        // X mark to show item will be discarded
                        g.setFont(new Font("SansSerif", Font.BOLD, 20));
                        g.setColor(new Color(255, 50, 50));
                        g.drawString("✕", cellX + cellSize / 2 - 8, cellY + cellSize / 2 + 7);
                    } else {
                        g.setColor(new Color(100, 100, 100));
                        g.drawRoundRect(cellX, cellY, cellSize, cellSize, 6, 6);
                    }
                } else {
                    // Empty cell
                    if (underCurse) {
                        // Curse will go here
                        g.setColor(new Color(100, 40, 40, 180));
                        g.fillRoundRect(cellX, cellY, cellSize, cellSize, 6, 6);
                        g.setColor(new Color(180, 80, 80));
                        g.setStroke(new BasicStroke(2));
                        g.drawRoundRect(cellX, cellY, cellSize, cellSize, 6, 6);
                        g.setStroke(new BasicStroke(1));
                    } else {
                        g.setColor(new Color(50, 45, 60, 180));
                        g.fillRoundRect(cellX, cellY, cellSize, cellSize, 6, 6);
                        g.setColor(new Color(80, 70, 100));
                        g.drawRoundRect(cellX, cellY, cellSize, cellSize, 6, 6);
                    }
                }
            }
        }

        // Show items that would be discarded
        if (hoveredRow >= 0 && hoveredCol >= 0 && state.canPlaceCurse(hoveredRow, hoveredCol)) {
            var toDiscard = state.getItemsUnderCurse(hoveredRow, hoveredCol);
            if (!toDiscard.isEmpty()) {
                var discardY = y + height - padding - 5;
                g.setFont(new Font("SansSerif", Font.BOLD, 12));
                g.setColor(new Color(255, 100, 100));
                var sb = new StringBuilder("Will discard: ");
                for (var i = 0; i < toDiscard.size(); i++) {
                    if (i > 0) sb.append(", ");
                    sb.append(toDiscard.get(i).getName());
                }
                var discardText = sb.toString();
                if (discardText.length() > 50) {
                    discardText = discardText.substring(0, 47) + "...";
                }
                g.drawString(discardText, innerX, discardY);
            }
        }
    }

    /**
     * Checks if a cell is under the curse hover position.
     */
    private boolean isUnderCurseHover(int row, int col, CurseItem curse) {
        if (hoveredRow < 0 || hoveredCol < 0) return false;

        var curseHeight = curse.getHeight();
        var curseWidth = curse.getWidth();

        return row >= hoveredRow && row < hoveredRow + curseHeight
                && col >= hoveredCol && col < hoveredCol + curseWidth;
    }

    /**
     * Returns color based on item rarity.
     */
    private Color getRarityColor(Item.Rarity rarity) {
        return switch (rarity) {
            case COMMON -> new Color(80, 80, 80);
            case UNCOMMON -> new Color(60, 100, 60);
            case RARE -> new Color(60, 80, 140);
            case EPIC -> new Color(100, 60, 120);
            case LEGENDARY -> new Color(140, 100, 40);
        };
    }

    /**
     * Handles mouse click.
     *
     * @param x     click X
     * @param y     click Y
     * @param state game state
     * @return true if the click was handled
     */
    public boolean handleClick(int x, int y, GameState state) {
        if (refuseButton != null && refuseButton.contains(x, y)) {
            var damage = state.refuseCurse();
            feedbackMessage = "You refused! Took " + damage + " damage. New curse appeared!";
            return true;
        }

        // Check backpack click for placement
        var gridPos = getGridPosition(x, y);
        if (gridPos != null) {
            var row = gridPos[0];
            var col = gridPos[1];

            if (state.canPlaceCurse(row, col)) {
                var discarded = state.getItemsUnderCurse(row, col);
                if (state.placeCurse(row, col)) {
                    if (!discarded.isEmpty()) {
                        feedbackMessage = "Curse placed! Discarded " + discarded.size() + " item(s).";
                    } else {
                        feedbackMessage = "Curse placed!";
                    }
                    return true;
                }
            } else {
                feedbackMessage = "Cannot place curse here!";
            }
        }

        return false;
    }

    /**
     * Handles mouse movement for hover effects.
     *
     * @param x mouse X
     * @param y mouse Y
     */
    public void handleMouseMove(int x, int y) {
        var gridPos = getGridPosition(x, y);
        if (gridPos != null) {
            hoveredRow = gridPos[0];
            hoveredCol = gridPos[1];
        } else {
            hoveredRow = -1;
            hoveredCol = -1;
        }
    }

    /**
     * Returns the grid position for a screen coordinate.
     *
     * @param x screen X
     * @param y screen Y
     * @return [row, col] or null if outside grid
     */
    private int[] getGridPosition(int x, int y) {
        if (x < backpackStartX || y < backpackStartY) return null;

        var gridWidth = currentCols * (cellSize + cellGap) - cellGap;
        var gridHeight = currentRows * (cellSize + cellGap) - cellGap;

        if (x > backpackStartX + gridWidth || y > backpackStartY + gridHeight) return null;

        var col = (x - backpackStartX) / (cellSize + cellGap);
        var row = (y - backpackStartY) / (cellSize + cellGap);

        if (row >= 0 && row < currentRows && col >= 0 && col < currentCols) {
            return new int[]{row, col};
        }

        return null;
    }

    /**
     * Clears the feedback message.
     */
    public void clearFeedback() {
        feedbackMessage = "";
    }
}