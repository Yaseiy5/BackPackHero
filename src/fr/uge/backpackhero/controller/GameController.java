package fr.uge.backpackhero.controller;

import fr.uge.backpackhero.model.GameState;
import fr.uge.backpackhero.model.GameState.GamePhase;
import fr.uge.backpackhero.model.combat.CombatState;
import fr.uge.backpackhero.model.item.Consumable;
import fr.uge.backpackhero.model.item.Usable;
import fr.uge.backpackhero.model.item.misc.EnergyStone;
import fr.uge.backpackhero.model.item.misc.Gold;
import fr.uge.backpackhero.model.item.misc.HealthStone;
import fr.uge.backpackhero.view.*;

import java.awt.*;
import java.awt.event.MouseEvent;

/**
 * Main game controller.
 * <p>
 * Manages user interactions and coordinates the model and view.
 * Part of the <b>MVC Pattern</b>.
 * </p>
 *
 * @author Yanis Mouffouk, Mohamed Majouli
 * @version 1.0
 */
public class GameController {

    private final GameState gameState;
    private final MainMenuView mainMenuView;
    private final HallOfFameView hallOfFameView;
    private final ExplorationView explorationView;
    private final CombatView combatView;
    private final MerchantView merchantView;
    private final HealerView healerView;
    private final TreasureView treasureView;
    private final CursePlacementView cursePlacementView;
    private final GameOverView victoryView;
    private final GameOverView defeatView;
    private int width = 800;
    private int height = 600;

    /**
     * Creates the game controller.
     */
    public GameController() {
        this.gameState = new GameState();
        this.mainMenuView = new MainMenuView();
        this.hallOfFameView = new HallOfFameView();
        this.explorationView = new ExplorationView();
        this.combatView = new CombatView();
        this.merchantView = new MerchantView();
        this.healerView = new HealerView();
        this.treasureView = new TreasureView();
        this.cursePlacementView = new CursePlacementView();
        this.victoryView = new GameOverView(true);
        this.defeatView = new GameOverView(false);
    }

    /**
     * Updates the window dimensions.
     *
     * @param width  window width
     * @param height window height
     */
    public void setDimensions(int width, int height) {
        this.width = width;
        this.height = height;
    }

    /**
     * Renders the current game state.
     *
     * @param g the graphics context
     */
    public void render(Graphics2D g) {
        var view = getCurrentView();
        if (view != null) {
            view.render(g, gameState, width, height);
        }
    }

    /**
     * Returns the view corresponding to the current phase.
     *
     * @return the active view
     */
    private GameView getCurrentView() {
        return switch (gameState.getPhase()) {
            case MAIN_MENU -> mainMenuView;
            case HALL_OF_FAME -> hallOfFameView;
            case EXPLORATION, BACKPACK -> explorationView;
            case COMBAT -> combatView;
            case MERCHANT -> merchantView;
            case HEALER -> healerView;
            case TREASURE -> treasureView;
            case CURSE_PLACEMENT -> cursePlacementView;
            case VICTORY -> victoryView;
            case GAME_OVER -> defeatView;
        };
    }

    /**
     * Handles a mouse click.
     *
     * @param e the mouse event
     */
    public void handleClick(MouseEvent e) {
        var x = e.getX();
        var y = e.getY();

        switch (gameState.getPhase()) {
            case MAIN_MENU -> handleMainMenuClick(x, y);
            case HALL_OF_FAME -> handleHallOfFameClick(x, y);
            case EXPLORATION, BACKPACK -> handleExplorationClick(x, y);
            case COMBAT -> handleCombatClick(x, y);
            case MERCHANT -> handleMerchantClick(x, y);
            case HEALER -> handleHealerClick(x, y);
            case TREASURE -> handleTreasureClick(x, y);
            case CURSE_PLACEMENT -> handleCursePlacementClick(x, y);
            case VICTORY, GAME_OVER -> handleGameOverClick(x, y);
        }
    }

    /**
     * Handles a click on the main menu.
     */
    private void handleMainMenuClick(int x, int y) {
        var newGame = mainMenuView.getNewGameButton();
        var hallOfFame = mainMenuView.getHallOfFameButton();
        var quit = mainMenuView.getQuitButton();

        if (newGame != null && newGame.contains(x, y)) {
            gameState.startNewGame("Hero");
        } else if (hallOfFame != null && hallOfFame.contains(x, y)) {
            showHallOfFame();
        } else if (quit != null && quit.contains(x, y)) {
            System.exit(0);
        }
    }

    /**
     * Shows the Hall of Fame view.
     */
    private void showHallOfFame() {
        gameState.setPhase(GameState.GamePhase.HALL_OF_FAME);
    }

    /**
     * Handles a click on the Hall of Fame view.
     */
    private void handleHallOfFameClick(int x, int y) {
        var back = hallOfFameView.getBackButton();
        if (back != null && back.contains(x, y)) {
            gameState.setPhase(GameState.GamePhase.MAIN_MENU);
        }
    }

    /**
     * Handles a click during exploration.
     */
    private void handleExplorationClick(int x, int y) {
        // First check if clicking on backpack for item reorganization
        var backpackPos = explorationView.getBackpackPositionAt(x, y);
        if (backpackPos != null) {
            handleBackpackClick(backpackPos[0], backpackPos[1]);
            return;
        }

        // Clear selection if clicking elsewhere
        explorationView.clearSelection();

        var clicked = explorationView.getRoomAt(x, y);
        if (clicked == null) return;

        var floor = gameState.getCurrentFloor();
        if (floor == null) return;

        var current = floor.getCurrentRoom();
        if (clicked == current) return;

        // Try to move to the clicked room
        gameState.moveToRoom(clicked.getRow(), clicked.getCol());
    }

    /**
     * Handles a click on the backpack grid for item reorganization.
     */
    private void handleBackpackClick(int row, int col) {
        var hero = gameState.getHero();
        if (hero == null) return;

        var backpack = hero.getBackpack();
        var clickedItem = backpack.getItemAt(row, col);
        var selectedItem = explorationView.getSelectedItem();

        if (selectedItem == null) {
            // No item selected - select the clicked item
            if (clickedItem != null) {
                explorationView.setSelectedItem(clickedItem);
            }
        } else {
            // Item is selected
            if (clickedItem != null && clickedItem != selectedItem) {
                // Clicked on a different item - swap selection to the new one
                explorationView.setSelectedItem(clickedItem);
            } else {
                // Clicked on empty cell OR on the selected item itself
                // Try to move the item to use this cell as the new top-left corner
                if (backpack.moveItem(selectedItem, row, col)) {
                    explorationView.clearSelection();
                } else if (clickedItem == selectedItem) {
                    // Move failed and clicked on same item - deselect (user wants to cancel)
                    explorationView.clearSelection();
                }
                // If move failed on empty cell, keep selection so user can try another spot
            }
        }
    }

    /**
     * Handles a click during combat.
     */
    private void handleCombatClick(int x, int y) {
        var combat = gameState.getCurrentCombat();
        if (combat == null) return;

        var state = combat.getState();

        // Handle confirmation popup for consumable
        if (combatView.hasPopupOpen()) {
            var confirm = combatView.getConfirmButton();
            var cancel = combatView.getCancelButton();

            if (confirm != null && confirm.contains(x, y)) {
                // Confirm consumable use
                var consumable = combatView.getPendingConsumable();
                if (consumable != null) {
                    combat.useItem(consumable);
                }
                combatView.cancelConsumable();
            } else if (cancel != null && cancel.contains(x, y)) {
                // Cancel
                combatView.cancelConsumable();
            }
            return; // Don't process other clicks when popup is open
        }

        // End turn or continue button
        var endTurn = combatView.getEndTurnButton();
        if (endTurn != null && endTurn.contains(x, y)) {
            if (combat.isOver()) {
                gameState.updateAfterCombat();
                combatView.clearSelection();
                return;
            } else if (state == CombatState.HERO_TURN) {
                combat.endHeroTurn();
                combatView.clearSelection();
                return;
            }
        }

        if (state != CombatState.HERO_TURN) return;

        // Item selection
        var clickedItem = combatView.getItemAt(x, y);
        if (clickedItem != null) {
            if (clickedItem instanceof Usable usable) {
                // If the item doesn't need a target, try to use it directly
                if (!usable.needsTarget()) {
                    if (gameState.getHero().canUseItem(clickedItem)) {
                        // Check if it's an item that requires confirmation (consumable or stone)
                        if (clickedItem instanceof Consumable ||
                                clickedItem instanceof EnergyStone ||
                                clickedItem instanceof HealthStone) {
                            combatView.setPendingConsumable(clickedItem);
                        } else {
                            combat.useItem(clickedItem);
                        }
                    }
                    // Even if we can't use it, don't select an item without target
                    combatView.setSelectedItem(null);
                } else {
                    // Item that needs a target: select or deselect
                    if (clickedItem == combatView.getSelectedItem()) {
                        combatView.setSelectedItem(null);
                    } else {
                        combatView.setSelectedItem(clickedItem);
                    }
                }
            }
            return;
        }

        // Enemy selection
        var clickedEnemy = combatView.getEnemyAt(x, y);
        if (clickedEnemy != null && clickedEnemy.isAlive()) {
            var selected = combatView.getSelectedItem();

            if (selected instanceof Usable) {
                // Target the enemy and use the item
                combat.setTarget(clickedEnemy);
                combat.useItem(selected);
                combatView.clearSelection();
            } else {
                // No item selected, target the enemy
                combat.setTarget(clickedEnemy);
                combatView.setSelectedEnemy(clickedEnemy);
            }
        }
    }

    /**
     * Handles a click at the merchant.
     */
    private void handleMerchantClick(int x, int y) {
        // Leave button
        var leave = merchantView.getLeaveButton();
        if (leave != null && leave.contains(x, y)) {
            merchantView.clearSelection();
            gameState.leaveMerchant();
            return;
        }

        var hero = gameState.getHero();
        var merchant = gameState.getCurrentMerchant();
        if (hero == null || merchant == null) return;

        // Click on a shop item
        var shopItem = merchantView.getShopItemAt(x, y);
        if (shopItem != null) {
            if (shopItem == merchantView.getSelectedShopItem()) {
                // Double-click = try to buy
                if (merchant.canBuy(hero, shopItem)) {
                    // Find an empty slot
                    var backpack = hero.getBackpack();
                    var placed = false;
                    for (var row = 0; row < backpack.getRows() && !placed; row++) {
                        for (var col = 0; col < backpack.getCols() && !placed; col++) {
                            if (merchant.buy(hero, shopItem, row, col)) {
                                placed = true;
                                merchantView.showFeedback("Bought: " + shopItem.getName(), true);
                            }
                        }
                    }
                    if (!placed) {
                        merchantView.showFeedback("No room in backpack!", false);
                    }
                } else {
                    merchantView.showFeedback("Not enough gold!", false);
                }
                merchantView.clearSelection();
            } else {
                merchantView.setSelectedShopItem(shopItem);
                merchantView.setSelectedPlayerItem(null);
            }
            return;
        }

        // Click on a player item
        var playerItem = merchantView.getPlayerItemAt(x, y);
        if (playerItem != null) {
            if (playerItem == merchantView.getSelectedPlayerItem()) {
                // Double-click = sell
                if (merchant.sell(hero, playerItem)) {
                    merchantView.showFeedback("Sold: " + playerItem.getName(), true);
                }
                merchantView.clearSelection();
            } else {
                merchantView.setSelectedPlayerItem(playerItem);
                merchantView.setSelectedShopItem(null);
            }
        }
    }

    /**
     * Handles a click at the healer.
     */
    private void handleHealerClick(int x, int y) {
        // Leave button
        var leave = healerView.getLeaveButton();
        if (leave != null && leave.contains(x, y)) {
            gameState.leaveHealer();
            return;
        }

        var hero = gameState.getHero();
        var healer = gameState.getCurrentHealer();
        if (hero == null || healer == null) return;

        var heal10 = healerView.getHeal10Button();
        var heal25 = healerView.getHeal25Button();
        var healFull = healerView.getHealFullButton();

        if (heal10 != null && heal10.contains(x, y)) {
            healer.heal(hero, Math.min(10, hero.getMaxHealth() - hero.getCurrentHealth()));
        } else if (heal25 != null && heal25.contains(x, y)) {
            healer.heal(hero, Math.min(25, hero.getMaxHealth() - hero.getCurrentHealth()));
        } else if (healFull != null && healFull.contains(x, y)) {
            healer.fullHeal(hero);
        }
    }

    /**
     * Handles a click in the treasure room.
     */
    private void handleTreasureClick(int x, int y) {
        // Leave button
        var leave = treasureView.getLeaveButton();
        if (leave != null && leave.contains(x, y)) {
            treasureView.clearSelection();
            gameState.leaveTreasure();
            return;
        }

        // Rotate button (for treasure item)
        var rotate = treasureView.getRotateButton();
        if (rotate != null && rotate.contains(x, y)) {
            var selected = treasureView.getSelectedTreasureItem();
            if (selected != null) {
                selected.rotate();
                treasureView.showFeedback("Rotation: " + selected.getWidth() + "×" + selected.getHeight(), true);
            }
            return;
        }

        // Discard button (for backpack item)
        var discard = treasureView.getDiscardButton();
        if (discard != null && discard.contains(x, y)) {
            var backpackItem = treasureView.getSelectedBackpackItem();
            if (backpackItem != null) {
                var hero = gameState.getHero();
                if (hero != null && hero.getBackpack().remove(backpackItem)) {
                    treasureView.showFeedback("Discarded: " + backpackItem.getName(), true);
                    treasureView.setSelectedBackpackItem(null);
                }
            }
            return;
        }

        var hero = gameState.getHero();
        if (hero == null) return;

        // Click on a treasure item
        var treasureItem = treasureView.getTreasureItemAt(x, y);
        if (treasureItem != null) {
            if (treasureView.getSelectedTreasureItem() == treasureItem) {
                // Click on the same item: deselect
                treasureView.setSelectedTreasureItem(null);
            } else {
                // Gold: collect automatically
                if (treasureItem instanceof Gold gold) {
                    if (gameState.pickupTreasureItem(treasureItem, 0, 0)) {
                        treasureView.showFeedback("Collected: " + gold.getAmount() + " gold", true);
                    }
                } else {
                    treasureView.setSelectedTreasureItem(treasureItem);
                }
            }
            return;
        }

        // Check if clicking on a backpack cell
        var pos = treasureView.getBackpackPositionAt(x, y);
        if (pos != null) {
            var backpack = hero.getBackpack();
            var backpackItem = backpack.getItemAt(pos[0], pos[1]);

            // If a treasure item is selected, try to place it
            var selectedTreasure = treasureView.getSelectedTreasureItem();
            if (selectedTreasure != null) {
                if (gameState.pickupTreasureItem(selectedTreasure, pos[0], pos[1])) {
                    treasureView.showFeedback("Collected: " + selectedTreasure.getName(), true);
                    treasureView.setSelectedTreasureItem(null);
                } else {
                    // Try with automatic rotation
                    var placed = false;
                    for (var r = 0; r < 4 && !placed; r++) {
                        selectedTreasure.rotate();
                        if (gameState.pickupTreasureItem(selectedTreasure, pos[0], pos[1])) {
                            treasureView.showFeedback("Collected (rotated): " + selectedTreasure.getName(), true);
                            treasureView.setSelectedTreasureItem(null);
                            placed = true;
                        }
                    }
                    if (!placed) {
                        treasureView.showFeedback("Cannot place here!", false);
                    }
                }
            } else if (backpackItem != null) {
                // Otherwise, select the backpack item to discard it
                if (treasureView.getSelectedBackpackItem() == backpackItem) {
                    treasureView.setSelectedBackpackItem(null); // Deselect if already selected
                } else {
                    treasureView.setSelectedBackpackItem(backpackItem);
                }
            }
        }
    }

    /**
     * Handles a click on the game over screen.
     */
    private void handleGameOverClick(int x, int y) {
        var view = gameState.getPhase() == GamePhase.VICTORY ? victoryView : defeatView;
        var menu = view.getMenuButton();
        var hallOfFame = view.getHallOfFameButton();

        if (menu != null && menu.contains(x, y)) {
            gameState.startNewGame("Hero");
        } else if (hallOfFame != null && hallOfFame.contains(x, y)) {
            showHallOfFame();
        }
    }

    /**
     * Handles a click during curse placement.
     */
    private void handleCursePlacementClick(int x, int y) {
        cursePlacementView.handleClick(x, y, gameState);
    }

    /**
     * Handles mouse movement for hover effects.
     *
     * @param x mouse X
     * @param y mouse Y
     */
    public void handleMouseMove(int x, int y) {
        if (gameState.getPhase() == GamePhase.CURSE_PLACEMENT) {
            cursePlacementView.handleMouseMove(x, y);
        }
    }

    /**
     * Returns the game state.
     *
     * @return the game state
     */
    public GameState getGameState() {
        return gameState;
    }
}