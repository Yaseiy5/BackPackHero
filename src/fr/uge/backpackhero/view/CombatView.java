package fr.uge.backpackhero.view;

import fr.uge.backpackhero.model.Backpack;
import fr.uge.backpackhero.model.GameState;
import fr.uge.backpackhero.model.Hero;
import fr.uge.backpackhero.model.combat.ActiveStatusEffect;
import fr.uge.backpackhero.model.combat.Combat;
import fr.uge.backpackhero.model.combat.CombatState;
import fr.uge.backpackhero.model.combat.StatusEffect;
import fr.uge.backpackhero.model.enemy.Enemy;
import fr.uge.backpackhero.model.enemy.EnemyAction;
import fr.uge.backpackhero.model.item.Consumable;
import fr.uge.backpackhero.model.item.Item;
import fr.uge.backpackhero.model.item.Usable;
import fr.uge.backpackhero.model.item.misc.EnergyStone;
import fr.uge.backpackhero.model.item.misc.HealthStone;

import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Combat view with intuitive interface.
 * <p>
 * Displays enemies, hero stats, the backpack
 * and guides the player through their actions.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class CombatView implements GameView {

    /**
     * Clickable item rectangles
     */
    private final Map<Item, Rectangle> itemRects = new HashMap<>();

    /**
     * Clickable enemy rectangles
     */
    private final Map<Enemy, Rectangle> enemyRects = new HashMap<>();

    /**
     * End turn button rectangle
     */
    private Rectangle endTurnButton;

    /**
     * Selected item
     */
    private Item selectedItem;

    /**
     * Selected enemy target
     */
    private Enemy selectedEnemy;

    /**
     * Item pending confirmation (consumable)
     */
    private Item pendingConsumable;

    /**
     * Confirm button rectangle
     */
    private Rectangle confirmButton;

    /**
     * Cancel button rectangle
     */
    private Rectangle cancelButton;

    /**
     * Creates the combat view.
     */
    public CombatView() {
    }

    @Override
    public void render(Graphics2D g, GameState gameState, int width, int height) {
        RenderUtils.enableAntialiasing(g);
        itemRects.clear();
        enemyRects.clear();

        // Gradient background
        var bgGradient = new GradientPaint(
                0, 0, GameColors.BACKGROUND,
                0, height, new Color(20, 15, 25)
        );
        g.setPaint(bgGradient);
        g.fillRect(0, 0, width, height);

        var combat = gameState.getCurrentCombat();
        var hero = gameState.getHero();

        if (combat == null || hero == null) return;

        var state = combat.getState();
        var isHeroTurn = state == CombatState.HERO_TURN;
        var isCombatOver = state == CombatState.VICTORY || state == CombatState.DEFEAT;

        var margin = 12;
        var topZoneHeight = 140;
        var bottomZoneHeight = 55;
        var middleZoneHeight = height - topZoneHeight - bottomZoneHeight - margin * 3;

        var logWidth = 260;
        var enemyWidth = width - logWidth - margin * 3;

        // Top left zone: enemies
        drawEnemyZone(g, combat, margin, margin, enemyWidth, topZoneHeight);

        // Top right zone: combat log
        drawCombatLog(g, combat, margin + enemyWidth + margin, margin, logWidth, topZoneHeight);

        // Middle zone: Hero stats (left) + Backpack (right, LARGE)
        var middleY = margin + topZoneHeight + margin;
        var heroWidth = 180;
        drawHeroPanel(g, hero, combat, margin, middleY, heroWidth, middleZoneHeight);
        drawBackpack(g, hero, hero.getBackpack(), combat, margin + heroWidth + margin, middleY,
                width - heroWidth - margin * 3, middleZoneHeight);

        // Bottom zone: Action bar (full width)
        var bottomY = middleY + middleZoneHeight + margin;
        drawActionBar(g, combat, isHeroTurn, isCombatOver, margin, bottomY,
                width - margin * 2, bottomZoneHeight - margin);

        // Confirmation popup for consumable
        if (pendingConsumable != null) {
            drawConsumablePopup(g, width, height);
        }
    }

    /**
     * Draws the confirmation popup for a consumable or stone.
     */
    private void drawConsumablePopup(Graphics2D g, int screenWidth, int screenHeight) {
        // Dark overlay
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, screenWidth, screenHeight);

        // Popup
        var popupWidth = 320;
        var popupHeight = 160;
        var popupX = (screenWidth - popupWidth) / 2;
        var popupY = (screenHeight - popupHeight) / 2;

        RenderUtils.drawPanel(g, popupX, popupY, popupWidth, popupHeight, 12);

        // Title
        g.setColor(GameColors.TEXT_TITLE);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 16));
        var title = "Use " + pendingConsumable.getName() + "?";
        var titleWidth = g.getFontMetrics().stringWidth(title);
        g.drawString(title, popupX + (popupWidth - titleWidth) / 2, popupY + 35);

        // Description adapted by item type
        g.setColor(GameColors.TEXT);
        g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 12));
        var desc = "";
        var desc2 = "";

        if (pendingConsumable instanceof EnergyStone stone) {
            desc = "Grants +" + stone.getEnergyProvided() + " energy";
            desc2 = "Remaining durability: " + stone.getDurability() + "/" + 4;
        } else if (pendingConsumable instanceof HealthStone stone) {
            desc = "Heals +" + stone.getHealing() + " HP";
            desc2 = "Remaining durability: " + stone.getDurability() + "/" + 3;
        } else if (pendingConsumable instanceof Consumable) {
            desc = "This item will be destroyed after use.";
        } else {
            desc = "Confirm use?";
        }

        var descWidth = g.getFontMetrics().stringWidth(desc);
        g.drawString(desc, popupX + (popupWidth - descWidth) / 2, popupY + 60);

        if (!desc2.isEmpty()) {
            int desc2Width = g.getFontMetrics().stringWidth(desc2);
            g.setColor(new Color(180, 150, 100));
            g.drawString(desc2, popupX + (popupWidth - desc2Width) / 2, popupY + 80);
        }

        // Boutons
        var btnWidth = 100;
        var btnHeight = 35;
        var btnY = popupY + popupHeight - 55;

        // Confirm button
        confirmButton = new Rectangle(popupX + 30, btnY, btnWidth, btnHeight);
        g.setColor(new Color(60, 150, 60));
        g.fillRoundRect(confirmButton.x, confirmButton.y, btnWidth, btnHeight, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 14));
        g.drawString("Confirm", confirmButton.x + 20, confirmButton.y + 23);

        // Cancel button
        cancelButton = new Rectangle(popupX + popupWidth - btnWidth - 30, btnY, btnWidth, btnHeight);
        g.setColor(new Color(150, 60, 60));
        g.fillRoundRect(cancelButton.x, cancelButton.y, btnWidth, btnHeight, 8, 8);
        g.setColor(Color.WHITE);
        g.drawString("Cancel", cancelButton.x + 25, cancelButton.y + 23);
    }

    /**
     * Draws the enemy zone.
     */
    private void drawEnemyZone(Graphics2D g, Combat combat, int x, int y, int width, int height) {
        RenderUtils.drawPanel(g, x, y, width, height, 12);

        // Title
        g.setColor(GameColors.TEXT_TITLE);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 14));
        g.drawString("ENEMIES", x + 15, y + 22);

        List<Enemy> enemies = combat.getEnemies();
        if (enemies.isEmpty()) return;

        // Calculate enemy card sizes
        var maxEnemyWidth = 180;
        var minEnemyWidth = 120;
        var spacing = 15;
        var totalNeeded = enemies.size() * (maxEnemyWidth + spacing) - spacing;
        var availableWidth = width - 30;

        var enemyWidth = totalNeeded <= availableWidth
                ? maxEnemyWidth
                : Math.max(minEnemyWidth, (availableWidth - (enemies.size() - 1) * spacing) / enemies.size());

        var startX = x + (width - (enemies.size() * (enemyWidth + spacing) - spacing)) / 2;
        var enemyHeight = height - 50;
        var startY = y + 35;

        for (var i = 0; i < enemies.size(); i++) {
            var enemy = enemies.get(i);
            var ex = startX + i * (enemyWidth + spacing);
            drawEnemyCard(g, enemy, ex, startY, enemyWidth, enemyHeight);
            enemyRects.put(enemy, new Rectangle(ex, startY, enemyWidth, enemyHeight));
        }
    }

    /**
     * Draws an enemy card.
     */
    private void drawEnemyCard(Graphics2D g, Enemy enemy, int x, int y, int width, int height) {
        var isSelected = enemy == selectedEnemy;
        var isAlive = enemy.isAlive();
        var canTarget = selectedItem instanceof Usable && isAlive;

        // Card background
        var bgColor = isAlive ? GameColors.ENEMY_BG : new Color(40, 40, 45);
        g.setColor(bgColor);
        g.fillRoundRect(x, y, width, height, 10, 10);

        // Border (thicker if selected or targetable)
        if (isSelected) {
            g.setColor(GameColors.ENEMY_SELECTED);
            g.setStroke(new BasicStroke(3));
        } else if (canTarget) {
            g.setColor(new Color(255, 200, 100, 150));
            g.setStroke(new BasicStroke(2));
        } else {
            g.setColor(GameColors.ENEMY_BORDER);
            g.setStroke(new BasicStroke(1.5f));
        }
        g.drawRoundRect(x, y, width, height, 10, 10);
        g.setStroke(new BasicStroke(1));

        if (!isAlive) {
            // Defeated enemy
            g.setColor(new Color(100, 200, 100));
            g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 14));
            FontMetrics fm = g.getFontMetrics();
            String text = "DEFEATED";
            g.drawString(text, x + (width - fm.stringWidth(text)) / 2, y + height / 2);
            return;
        }

        var padding = 8;
        var contentY = y + padding;

        // Enemy name
        g.setColor(GameColors.TEXT);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 12));
        var fm = g.getFontMetrics();
        var name = enemy.getName();
        if (fm.stringWidth(name) > width - padding * 2) {
            name = name.substring(0, Math.min(name.length(), 12)) + "..";
        }
        g.drawString(name, x + (width - fm.stringWidth(name)) / 2, contentY + fm.getAscent());
        contentY += fm.getHeight() + 5;

        // Enemy icon (colored circle)
        var iconSize = Math.min(40, height - 100);
        var iconX = x + (width - iconSize) / 2;
        g.setColor(new Color(150, 60, 60));
        g.fillOval(iconX, contentY, iconSize, iconSize);
        g.setColor(new Color(200, 80, 80));
        g.drawOval(iconX, contentY, iconSize, iconSize);
        contentY += iconSize + 8;

        // Health bar
        var barWidth = width - padding * 4;
        var barHeight = 16;
        var barX = x + (width - barWidth) / 2;
        var hpText = enemy.getCurrentHealth() + "/" + enemy.getMaxHealth();
        RenderUtils.drawProgressBar(g, barX, contentY, barWidth, barHeight,
                enemy.getCurrentHealth(), enemy.getMaxHealth(),
                GameColors.ENEMY_HEALTH, GameColors.HERO_HEALTH_BG, hpText);
        contentY += barHeight + 6;

        // Protection (if present)
        if (enemy.getProtection() > 0) {
            g.setColor(GameColors.HERO_PROTECTION);
            g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 11));
            var shield = "Defense: " + enemy.getProtection();
            fm = g.getFontMetrics();
            g.drawString(shield, x + (width - fm.stringWidth(shield)) / 2, contentY + fm.getAscent());
            contentY += fm.getHeight() + 3;
        }

        // Status effects (if any)
        var effects = enemy.getStatusEffects().getAllEffects();
        if (!effects.isEmpty()) {
            var effectSize = 16;
            var effectGap = 2;
            var totalEffectsWidth = effects.size() * (effectSize + effectGap) - effectGap;
            var effectX = x + (width - totalEffectsWidth) / 2;

            for (var effect : effects) {
                drawStatusEffectIcon(g, effect, effectX, contentY, effectSize);
                effectX += effectSize + effectGap;
            }
            contentY += effectSize + 4;
        }

        // Enemy intent
        var action = enemy.getNextAction();
        var intentColor = action == EnemyAction.ATTACK ? GameColors.ACTION_ATTACK : GameColors.ACTION_DEFEND;
        var intentText = action == EnemyAction.ATTACK
                ? "ATK " + enemy.getAttackRange()
                : "DEF " + enemy.getDefenseRange();

        // Intent background
        var intentWidth = width - padding * 2;
        var intentHeight = 22;
        var intentX = x + padding;
        var intentY = y + height - intentHeight - padding;

        g.setColor(new Color(intentColor.getRed(), intentColor.getGreen(), intentColor.getBlue(), 60));
        g.fillRoundRect(intentX, intentY, intentWidth, intentHeight, 6, 6);
        g.setColor(intentColor);
        g.drawRoundRect(intentX, intentY, intentWidth, intentHeight, 6, 6);

        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 11));
        fm = g.getFontMetrics();
        g.drawString(intentText, intentX + (intentWidth - fm.stringWidth(intentText)) / 2,
                intentY + (intentHeight + fm.getAscent() - fm.getDescent()) / 2);
    }

    /**
     * Draws the hero panel.
     */
    private void drawHeroPanel(Graphics2D g, Hero hero, Combat combat, int x, int y, int width, int height) {
        RenderUtils.drawPanel(g, x, y, width, height, 12);

        var padding = 15;
        var contentX = x + padding;
        var contentY = y + padding;

        // Title
        g.setColor(GameColors.TEXT_TITLE);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 14));
        g.drawString("YOUR HERO", contentX, contentY + 12);
        contentY += 30;

        // Health bar
        var barWidth = width - padding * 2;
        var hpLabel = "HP: " + hero.getCurrentHealth() + "/" + hero.getMaxHealth();
        RenderUtils.drawProgressBar(g, contentX, contentY, barWidth, 22,
                hero.getCurrentHealth(), hero.getMaxHealth(),
                GameColors.HERO_HEALTH, GameColors.HERO_HEALTH_BG, hpLabel);
        contentY += 35;

        // Stats in line
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 13));

        // Energy
        g.setColor(GameColors.HERO_ENERGY);
        var energyText = "Energy: " + hero.getEnergy() + "/3";
        g.drawString(energyText, contentX, contentY);
        contentY += 22;

        // Mana
        g.setColor(GameColors.HERO_MANA);
        var manaText = "Mana: " + hero.getMana();
        g.drawString(manaText, contentX, contentY);
        contentY += 22;

        // Protection
        g.setColor(GameColors.HERO_PROTECTION);
        var protText = "Defense: " + hero.getProtection();
        g.drawString(protText, contentX, contentY);
        contentY += 30;

        // Combat state
        var state = combat.getState();
        Color stateColor;
        var stateText = "";
        switch (state) {
            case HERO_TURN -> {
                stateColor = GameColors.TEXT_SUCCESS;
                stateText = "It's your turn!";
            }
            case ENEMY_TURN -> {
                stateColor = GameColors.TEXT_ERROR;
                stateText = "Enemy turn...";
            }
            case VICTORY -> {
                stateColor = GameColors.TEXT_SUCCESS;
                stateText = "VICTORY!";
            }
            case DEFEAT -> {
                stateColor = GameColors.TEXT_ERROR;
                stateText = "DEFEAT...";
            }
            default -> {
                stateColor = GameColors.TEXT_DARK;
                stateText = "";
            }
        }

        g.setColor(stateColor);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 13));
        g.drawString(stateText, contentX, contentY);
        contentY += 25;

        // Status effects
        var effects = hero.getStatusEffects().getAllEffects();
        if (!effects.isEmpty()) {
            g.setColor(GameColors.TEXT_TITLE);
            g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 11));
            g.drawString("Status Effects:", contentX, contentY);
            contentY += 16;

            var effectX = contentX;
            var effectY = contentY;
            var effectSize = 20;
            var effectGap = 4;

            for (var effect : effects) {
                if (effectX + effectSize > x + width - padding) {
                    effectX = contentX;
                    effectY += effectSize + effectGap;
                }
                drawStatusEffectIcon(g, effect, effectX, effectY, effectSize);
                effectX += effectSize + effectGap;
            }
            contentY = effectY + effectSize + 10;
        }

        // Selected item
        if (selectedItem != null) {
            contentY += 10;
            g.setColor(GameColors.TEXT_TITLE);
            g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 12));
            g.drawString("Selected:", contentX, contentY);
            contentY += 16;

            g.setColor(RenderUtils.getItemColor(selectedItem));
            g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 12));
            g.drawString(selectedItem.getName(), contentX, contentY);

            if (selectedItem instanceof Usable usable) {
                contentY += 16;
                g.setColor(GameColors.TEXT_DARK);
                g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 11));
                g.drawString("Cost: " + usable.getEnergyCost() + " energy", contentX, contentY);
                if (usable.getManaCost() > 0) {
                    contentY += 14;
                    g.drawString("Mana: " + usable.getManaCost(), contentX, contentY);
                }

                // Instruction
                contentY += 20;
                g.setColor(GameColors.TEXT_SUCCESS);
                g.setFont(new Font(GameColors.FONT_NAME, Font.ITALIC, 11));
                g.drawString("→ Click on an enemy", contentX, contentY);
            }
        }
    }

    /**
     * Draws the backpack.
     */
    private void drawBackpack(Graphics2D g, Hero hero, Backpack backpack, Combat combat,
                              int x, int y, int width, int height) {
        RenderUtils.drawPanel(g, x, y, width, height, 12);

        var padding = 15;

        // Title
        g.setColor(GameColors.TEXT_TITLE);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 14));
        g.drawString("BACKPACK", x + padding, y + padding + 12);

        var isHeroTurn = combat.getState() == CombatState.HERO_TURN;

        // Calculate cell size dynamically - use all available space
        var gridMargin = 10;
        var availableWidth = width - padding * 2 - gridMargin * 2;
        var availableHeight = height - 60 - gridMargin * 2;
        var rows = backpack.getRows();
        var cols = backpack.getCols();
        var cellSize = Math.min(availableWidth / cols, availableHeight / rows);
        cellSize = Math.max(60, Math.min(120, cellSize)); // Larger!

        var gridWidth = cols * cellSize;
        var gridHeight = rows * cellSize;
        var startX = x + (width - gridWidth) / 2;
        var startY = y + 45;

        var grid = backpack.getGrid();
        var drawnItems = new HashSet<>();

        // Draw empty cells
        for (var row = 0; row < rows; row++) {
            for (var col = 0; col < cols; col++) {
                var cellX = startX + col * cellSize;
                var cellY = startY + row * cellSize;

                g.setColor(GameColors.BACKPACK_CELL_EMPTY);
                g.fillRect(cellX, cellY, cellSize - 2, cellSize - 2);
                g.setColor(GameColors.BACKPACK_BORDER);
                g.drawRect(cellX, cellY, cellSize - 2, cellSize - 2);
            }
        }

        // Draw items
        for (var placed : backpack.getPlacedItems()) {
            var item = placed.item();
            if (drawnItems.contains(item)) continue;
            drawnItems.add(item);

            var row = placed.row();
            var col = placed.col();
            var itemWidth = item.getWidth();
            var itemHeight = item.getHeight();

            var itemX = startX + col * cellSize;
            var itemY = startY + row * cellSize;
            var itemW = itemWidth * cellSize - 2;
            var itemH = itemHeight * cellSize - 2;

            // Determine if the item can be used
            var canUse = isHeroTurn && item instanceof Usable && hero.canUseItem(item);
            var isSelected = item == selectedItem;

            // Item color
            var itemColor = RenderUtils.getItemColor(item);
            if (!canUse) {
                itemColor = new Color(
                        (itemColor.getRed() + 40) / 2,
                        (itemColor.getGreen() + 40) / 2,
                        (itemColor.getBlue() + 50) / 2
                );
            }

            // Background
            g.setColor(itemColor);
            g.fillRoundRect(itemX, itemY, itemW, itemH, 6, 6);

            // Border
            if (isSelected) {
                g.setColor(GameColors.TEXT_TITLE);
                g.setStroke(new BasicStroke(3));
            } else if (canUse) {
                g.setColor(new Color(255, 255, 255, 100));
                g.setStroke(new BasicStroke(1.5f));
            } else {
                g.setColor(GameColors.PANEL_BORDER);
                g.setStroke(new BasicStroke(1));
            }
            g.drawRoundRect(itemX, itemY, itemW, itemH, 6, 6);
            g.setStroke(new BasicStroke(1));

            // Item name - adjusted to available space
            g.setColor(GameColors.TEXT);
            // Adapt font size to item size
            var fontSize = Math.max(8, Math.min(12, Math.min(itemW, itemH) / 5));
            g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, fontSize));
            FontMetrics fm = g.getFontMetrics();

            var name = item.getName();
            var maxTextWidth = itemW - 8; // 4px margin on each side

            // Truncate if necessary
            if (fm.stringWidth(name) > maxTextWidth) {
                while (name.length() > 2 && fm.stringWidth(name + "..") > maxTextWidth) {
                    name = name.substring(0, name.length() - 1);
                }
                name += "..";
            }

            // Center the text
            var textX = itemX + (itemW - fm.stringWidth(name)) / 2;
            var textY = itemY + (itemH + fm.getAscent() - fm.getDescent()) / 2;
            g.drawString(name, textX, textY);

            itemRects.put(item, new Rectangle(itemX, itemY, itemW, itemH));
        }

        // Instructions at bottom
        g.setColor(GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.ITALIC, 10));
        var instr = isHeroTurn ? "Click on an item to select it" : "Wait for your turn...";
        var fm = g.getFontMetrics();
        g.drawString(instr, x + (width - fm.stringWidth(instr)) / 2, y + height - 12);
    }

    /**
     * Draws the action bar at the bottom.
     */
    private void drawActionBar(Graphics2D g, Combat combat, boolean isHeroTurn,
                               boolean isCombatOver, int x, int y, int width, int height) {
        // Semi-transparent background
        g.setColor(new Color(35, 35, 45, 220));
        g.fillRoundRect(x, y, width, height, 10, 10);
        g.setColor(GameColors.PANEL_BORDER);
        g.drawRoundRect(x, y, width, height, 10, 10);

        // Contextual help message on the left
        g.setColor(GameColors.TEXT);
        g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 13));

        var helpText = "";
        if (isCombatOver) {
            helpText = combat.getState() == CombatState.VICTORY
                    ? "Well done! Click Continue to proceed."
                    : "You have been defeated...";
        } else if (selectedItem instanceof Usable) {
            helpText = "→ Select an enemy to use " + selectedItem.getName();
        } else if (isHeroTurn) {
            helpText = "→ Select an item from your backpack to attack";
        } else {
            helpText = "Enemies are attacking...";
        }

        g.drawString(helpText, x + 15, y + (height + g.getFontMetrics().getAscent()) / 2 - 2);

        // End turn / continue button on the right
        var btnWidth = 140;
        var btnHeight = height - 12;
        var btnX = x + width - btnWidth - 10;
        var btnY = y + 6;

        endTurnButton = new Rectangle(btnX, btnY, btnWidth, btnHeight);

        var btnText = "";
        Color btnColor;
        boolean btnEnabled;

        if (isCombatOver) {
            btnText = combat.getState() == CombatState.VICTORY ? "Continue" : "End";
            btnColor = GameColors.BUTTON_PRIMARY;
            btnEnabled = true;
        } else {
            btnText = "End Turn";
            btnColor = isHeroTurn ? GameColors.BUTTON_BG : GameColors.BUTTON_DISABLED;
            btnEnabled = isHeroTurn;
        }

        // Draw the button
        if (btnEnabled) {
            g.setColor(new Color(0, 0, 0, 40));
            g.fillRoundRect(btnX + 2, btnY + 2, btnWidth, btnHeight, 8, 8);
        }

        g.setColor(btnColor);
        g.fillRoundRect(btnX, btnY, btnWidth, btnHeight, 8, 8);
        g.setColor(GameColors.PANEL_BORDER);
        g.drawRoundRect(btnX, btnY, btnWidth, btnHeight, 8, 8);

        g.setColor(btnEnabled ? GameColors.BUTTON_TEXT : GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 13));
        var fm = g.getFontMetrics();
        var textX = btnX + (btnWidth - fm.stringWidth(btnText)) / 2;
        var textY = btnY + (btnHeight + fm.getAscent() - fm.getDescent()) / 2;
        g.drawString(btnText, textX, textY);
    }

    /**
     * Draws the combat log.
     */
    private void drawCombatLog(Graphics2D g, Combat combat, int x, int y, int width, int height) {
        g.setColor(new Color(20, 20, 25, 200));
        g.fillRoundRect(x, y, width, height, 8, 8);
        g.setColor(new Color(60, 60, 70));
        g.drawRoundRect(x, y, width, height, 8, 8);

        g.setColor(GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 10));

        var logs = combat.getCombatLog();
        var maxLines = (height - 10) / 13;
        var startIndex = Math.max(0, logs.size() - maxLines);
        var logY = y + 12;

        for (var i = startIndex; i < logs.size(); i++) {
            var log = logs.get(i);
            var fm = g.getFontMetrics();
            if (fm.stringWidth(log) > width - 10) {
                while (log.length() > 5 && fm.stringWidth(log + "..") > width - 10) {
                    log = log.substring(0, log.length() - 1);
                }
                log += "..";
            }
            g.drawString(log, x + 5, logY);
            logY += 13;
        }
    }

    // --- Getters for the controller ---

    public Item getItemAt(int x, int y) {
        for (var entry : itemRects.entrySet()) {
            if (entry.getValue().contains(x, y)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public Enemy getEnemyAt(int x, int y) {
        for (var entry : enemyRects.entrySet()) {
            if (entry.getValue().contains(x, y)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public Rectangle getEndTurnButton() {
        return endTurnButton;
    }

    public Item getSelectedItem() {
        return selectedItem;
    }

    public void setSelectedItem(Item item) {
        this.selectedItem = item;
    }

    public Enemy getSelectedEnemy() {
        return selectedEnemy;
    }

    public void setSelectedEnemy(Enemy enemy) {
        this.selectedEnemy = enemy;
    }

    public void clearSelection() {
        selectedItem = null;
        selectedEnemy = null;
        pendingConsumable = null;
    }

    // === Consumable popup management ===

    public Item getPendingConsumable() {
        return pendingConsumable;
    }

    public void setPendingConsumable(Item item) {
        this.pendingConsumable = item;
    }

    public void cancelConsumable() {
        this.pendingConsumable = null;
    }

    public Rectangle getConfirmButton() {
        return confirmButton;
    }

    public Rectangle getCancelButton() {
        return cancelButton;
    }

    public boolean hasPopupOpen() {
        return pendingConsumable != null;
    }

    // === Status Effect Rendering ===

    /**
     * Draws a status effect icon with its remaining duration.
     */
    private void drawStatusEffectIcon(Graphics2D g, ActiveStatusEffect effect, int x, int y, int size) {
        var type = effect.getEffect();
        var color = getStatusEffectColor(type);

        // Background circle
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 180));
        g.fillRoundRect(x, y, size, size, 4, 4);

        // Border
        g.setColor(color);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(x, y, size, size, 4, 4);
        g.setStroke(new BasicStroke(1));

        // Symbol
        g.setColor(Color.WHITE);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, size - 6));
        String symbol = getStatusEffectSymbol(type);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(symbol, x + (size - fm.stringWidth(symbol)) / 2, y + size - 4);

        // Stacks badge
        var stacks = effect.getStacks();
        if (stacks > 0) {
            var badgeSize = 10;
            var badgeX = x + size - badgeSize + 2;
            var badgeY = y - 2;
            g.setColor(new Color(40, 40, 50));
            g.fillOval(badgeX, badgeY, badgeSize, badgeSize);
            g.setColor(Color.WHITE);
            g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 8));
            g.drawString(String.valueOf(stacks), badgeX + 2, badgeY + 8);
        }
    }

    /**
     * Returns the color associated with a status effect.
     */
    private Color getStatusEffectColor(StatusEffect effect) {
        return switch (effect) {
            case HASTE -> new Color(100, 200, 255);      // Light blue
            case RAGE -> new Color(220, 80, 80);         // Red
            case SLOW -> new Color(100, 100, 180);       // Blue-gray
            case WEAK -> new Color(150, 100, 150);       // Purple
            case POISON -> new Color(80, 180, 80);       // Green
            case BURN -> new Color(220, 100, 40);        // Orange
            case DODGE -> new Color(200, 200, 100);      // Yellow
            case REGEN -> new Color(100, 200, 100);      // Light green
            case TOUGH_HIDE -> new Color(139, 90, 43);   // Brown
        };
    }

    /**
     * Returns a single-character symbol for a status effect.
     */
    private String getStatusEffectSymbol(StatusEffect effect) {
        return switch (effect) {
            case HASTE -> "H";
            case RAGE -> "R";
            case SLOW -> "S";
            case WEAK -> "W";
            case POISON -> "P";
            case BURN -> "B";
            case DODGE -> "D";
            case REGEN -> "+";
            case TOUGH_HIDE -> "T";
        };
    }
}