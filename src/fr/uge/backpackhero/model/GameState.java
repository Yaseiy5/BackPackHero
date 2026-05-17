package fr.uge.backpackhero.model;

import fr.uge.backpackhero.model.combat.Combat;
import fr.uge.backpackhero.model.combat.StatusEffect;
import fr.uge.backpackhero.model.dungeon.Dungeon;
import fr.uge.backpackhero.model.dungeon.Floor;
import fr.uge.backpackhero.model.dungeon.Room;
import fr.uge.backpackhero.model.enemy.EnemyFactory;
import fr.uge.backpackhero.model.enemy.LilBee;
import fr.uge.backpackhero.model.enemy.QueenBee;
import fr.uge.backpackhero.model.item.DungeonItemPool;
import fr.uge.backpackhero.model.item.Item;
import fr.uge.backpackhero.model.item.ItemFactory;
import fr.uge.backpackhero.model.item.curse.CurseItem;
import fr.uge.backpackhero.model.item.misc.Gold;
import fr.uge.backpackhero.model.service.Healer;
import fr.uge.backpackhero.model.service.Merchant;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Global game state (Model in MVC pattern).
 * <p>
 * This class centralizes all game data and provides
 * methods to interact with the game state.
 * It uses the <b>Facade Pattern</b> to simplify access
 * to different game subsystems.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class GameState {

    private static final Random RANDOM = new Random();
    /**
     * Chance for enemies to inflict a curse after combat
     */
    private static final double CURSE_CHANCE = 0.35;
    // Score system
    private final HallOfFame hallOfFame;
    private Hero hero;
    private Dungeon dungeon;
    private Combat currentCombat;
    private Merchant currentMerchant;
    private Healer currentHealer;
    private GamePhase phase;
    private boolean gameStarted;

    // Curse system
    private CurseItem pendingCurse;
    private int curseRefusalCount;
    private List<CurseItem.RemovalPenalty> activeCursePenalties;
    private Score lastScore;
    /**
     * Creates a new game state.
     */
    public GameState() {
        this.phase = GamePhase.MAIN_MENU;
        this.gameStarted = false;
        this.activeCursePenalties = new ArrayList<>();
        this.hallOfFame = new HallOfFame();
        this.lastScore = null;
    }

    /**
     * Starts a new game.
     *
     * @param heroName hero name
     */
    public void startNewGame(String heroName) {
        this.hero = new Hero(heroName);
        this.dungeon = new Dungeon();
        this.currentCombat = null;
        this.currentMerchant = null;
        this.currentHealer = null;
        this.phase = GamePhase.EXPLORATION;
        this.gameStarted = true;
        this.pendingCurse = null;
        this.curseRefusalCount = 0;
        this.activeCursePenalties = new ArrayList<>();

        // Starting equipment
        setupStartingEquipment();
    }

    /**
     * Sets up the hero's starting equipment.
     * <p>
     * According to PDF Phase 1 specifications:
     * - Wooden sword (6 damage, 1 energy)
     * - Wooden shield (7 protection, 1 energy)
     * - Health stone (+1 HP, free, max 1/turn)
     * - Energy stone (+1 energy, max 2/combat)
     * - Canned tuna (+1 energy, consumable)
     * - Starting gold (added directly)
     * </p>
     */
    private void setupStartingEquipment() {
        var backpack = hero.getBackpack();

        // Wooden sword (1x3) - position (0,0)
        backpack.place(ItemFactory.createWoodenSword(), 0, 0);

        // Wooden shield (2x2) - position (0,1)
        backpack.place(ItemFactory.createWoodenShield(), 0, 1);

        // Health stone (1x1) - position (0,3)
        backpack.place(ItemFactory.createSmallHealthStone(), 0, 3);

        // Canned tuna (1x2) - position (0,4)
        backpack.place(ItemFactory.createCannedTuna(), 0, 4);

        // Starting gold - added directly to hero
        hero.addGold(20);

        // Energy stone (1x1) - position (1,3)
        backpack.place(ItemFactory.createSmallEnergyStone(), 1, 3);

        // Dart (1x2) - position (2,4)
        backpack.place(ItemFactory.createDart(), 2, 4);
    }

    /**
     * Returns the hero.
     *
     * @return the hero
     */
    public Hero getHero() {
        return hero;
    }

    // ========== GETTERS ==========

    /**
     * Returns the dungeon.
     *
     * @return the dungeon
     */
    public Dungeon getDungeon() {
        return dungeon;
    }

    /**
     * Returns the current combat.
     *
     * @return the combat, or {@code null} if not in combat
     */
    public Combat getCurrentCombat() {
        return currentCombat;
    }

    /**
     * Returns the current merchant.
     *
     * @return the merchant, or {@code null} if not at a merchant
     */
    public Merchant getCurrentMerchant() {
        return currentMerchant;
    }

    /**
     * Returns the current healer.
     *
     * @return the healer, or {@code null} if not at a healer
     */
    public Healer getCurrentHealer() {
        return currentHealer;
    }

    /**
     * Returns the current game phase.
     *
     * @return the game phase
     */
    public GamePhase getPhase() {
        return phase;
    }

    /**
     * Sets the current game phase.
     *
     * @param phase the new phase
     */
    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    /**
     * Checks if a game is in progress.
     *
     * @return {@code true} if a game is in progress
     */
    public boolean isGameStarted() {
        return gameStarted;
    }

    /**
     * Returns the current dungeon floor.
     *
     * @return the current floor
     */
    public Floor getCurrentFloor() {
        return dungeon != null ? dungeon.getCurrentFloor() : null;
    }

    /**
     * Returns the current room.
     *
     * @return the current room
     */
    public Room getCurrentRoom() {
        var floor = getCurrentFloor();
        return floor != null ? floor.getCurrentRoom() : null;
    }

    // ========== ACTIONS ==========

    /**
     * Attempts to move the hero to a room.
     *
     * @param row target room row
     * @param col target room column
     * @return {@code true} if movement succeeded
     */
    public boolean moveToRoom(int row, int col) {
        if (phase != GamePhase.EXPLORATION) {
            return false;
        }

        var floor = getCurrentFloor();
        if (floor == null) {
            return false;
        }

        if (!floor.moveTo(row, col)) {
            return false;
        }

        // Handle the room according to its type
        var room = floor.getCurrentRoom();
        handleRoomEntry(room);

        return true;
    }

    /**
     * Handles entry into a room.
     *
     * @param room the room the hero enters
     */
    private void handleRoomEntry(Room room) {
        switch (room.getType()) {
            case ENEMY -> {
                if (!room.isCleared()) {
                    startCombat(room);
                }
            }
            case MERCHANT -> {
                currentMerchant = new Merchant();
                phase = GamePhase.MERCHANT;
            }
            case HEALER -> {
                currentHealer = new Healer();
                phase = GamePhase.HEALER;
            }
            case TREASURE -> {
                if (!room.isCleared()) {
                    // Generate treasure items if empty
                    if (room.getTreasureItems().isEmpty()) {
                        generateTreasure(room);
                    }
                    phase = GamePhase.TREASURE;
                }
            }
            case EXIT -> {
                if (dungeon.isLastFloor()) {
                    endGameWithVictory();
                } else {
                    dungeon.goToNextFloor();
                }
            }
            default -> {
                // Corridor or start: nothing special
            }
        }
    }

    /**
     * Generates treasure items for a room.
     *
     * @param room the room where treasure is generated
     */
    private void generateTreasure(Room room) {
        // Generate 1-2 random items + gold
        room.addTreasureItem(ItemFactory.createRandomItem());
        if (Math.random() > 0.5) {
            room.addTreasureItem(ItemFactory.createRandomItem());
        }
        room.addTreasureItem(ItemFactory.createGold(5 + (int) (Math.random() * 10)));
    }

    /**
     * Starts combat in a room.
     *
     * @param room the room with enemies
     */
    private void startCombat(Room room) {
        currentCombat = new Combat(hero, room.getEnemies());
        setupQueenBeeSummonCallbacks();
        currentCombat.start();
        phase = GamePhase.COMBAT;
    }

    /**
     * Updates state after combat.
     */
    public void updateAfterCombat() {
        if (currentCombat == null) {
            return;
        }

        if (currentCombat.isVictory()) {
            var room = getCurrentRoom();
            if (room != null) {
                room.setCleared();

                // Generate combat loot based on floor and enemy count
                var floorNumber = dungeon.getCurrentFloorNumber();
                var enemyCount = currentCombat.getEnemies().size();
                var loot = DungeonItemPool.generateCombatLoot(floorNumber, enemyCount);

                // Add loot to the room for the player to pick up
                for (var item : loot) {
                    room.addTreasureItem(item);
                }

                // Check if enemies inflict a curse
                if (RANDOM.nextDouble() < CURSE_CHANCE) {
                    pendingCurse = CurseItem.createForFloor(floorNumber);
                    curseRefusalCount = 0;
                    currentCombat = null;
                    phase = GamePhase.CURSE_PLACEMENT;
                    return;
                }

                // If there's loot, go to treasure phase to pick it up
                if (!loot.isEmpty()) {
                    currentCombat = null;
                    phase = GamePhase.TREASURE;
                    return;
                }
            }
            currentCombat = null;
            phase = GamePhase.EXPLORATION;
        } else if (currentCombat.isDefeat()) {
            endGameWithDefeat();
        }
    }

    /**
     * Leaves the merchant.
     */
    public void leaveMerchant() {
        currentMerchant = null;
        phase = GamePhase.EXPLORATION;
    }

    /**
     * Leaves the healer.
     */
    public void leaveHealer() {
        currentHealer = null;
        phase = GamePhase.EXPLORATION;
    }

    /**
     * Leaves the treasure room.
     */
    public void leaveTreasure() {
        var room = getCurrentRoom();
        if (room != null) {
            room.setCleared();
        }
        phase = GamePhase.EXPLORATION;
    }

    // ========== CURSE SYSTEM ==========

    /**
     * Returns the pending curse to be placed or refused.
     *
     * @return the pending curse, or {@code null} if none
     */
    public CurseItem getPendingCurse() {
        return pendingCurse;
    }

    /**
     * Returns the current number of curse refusals.
     * <p>
     * Each refusal costs curseRefusalCount points of damage.
     * </p>
     *
     * @return the number of refusals so far
     */
    public int getCurseRefusalCount() {
        return curseRefusalCount;
    }

    /**
     * Returns the damage for refusing the curse again.
     * <p>
     * The k-th refusal costs k damage points.
     * </p>
     *
     * @return damage for next refusal
     */
    public int getNextRefusalDamage() {
        return curseRefusalCount + 1;
    }

    /**
     * Refuses to place the curse, taking damage instead.
     * <p>
     * The k-th refusal costs k damage points. After refusal,
     * a new curse of the same type is generated.
     * </p>
     *
     * @return the damage taken
     */
    public int refuseCurse() {
        if (phase != GamePhase.CURSE_PLACEMENT || pendingCurse == null) {
            return 0;
        }

        curseRefusalCount++;
        var damage = curseRefusalCount;
        hero.takeDamage(damage);

        // Check if hero died from curse refusal damage
        if (hero.isDead()) {
            phase = GamePhase.GAME_OVER;
            pendingCurse = null;
            return damage;
        }

        // Generate a new curse (same floor, same process)
        var floorNumber = dungeon.getCurrentFloorNumber();
        pendingCurse = CurseItem.createForFloor(floorNumber);

        return damage;
    }

    /**
     * Checks if the curse can be placed at the specified position.
     * <p>
     * The curse can overlap existing items (they will be discarded).
     * </p>
     *
     * @param row row position
     * @param col column position
     * @return {@code true} if the curse fits in the backpack at this position
     */
    public boolean canPlaceCurse(int row, int col) {
        if (pendingCurse == null) {
            return false;
        }

        var backpack = hero.getBackpack();
        var curseHeight = pendingCurse.getHeight();
        var curseWidth = pendingCurse.getWidth();

        // Check bounds only - items underneath will be discarded
        return row >= 0 && col >= 0 &&
                row + curseHeight <= backpack.getRows() &&
                col + curseWidth <= backpack.getCols();
    }

    /**
     * Gets the items that would be discarded if the curse is placed at the given position.
     *
     * @param row row position
     * @param col column position
     * @return list of items that would be discarded
     */
    public List<Item> getItemsUnderCurse(int row, int col) {
        var itemsToDiscard = new ArrayList<Item>();

        if (pendingCurse == null) {
            return itemsToDiscard;
        }

        var backpack = hero.getBackpack();
        var curseHeight = pendingCurse.getHeight();
        var curseWidth = pendingCurse.getWidth();

        for (var i = 0; i < curseHeight; i++) {
            for (var j = 0; j < curseWidth; j++) {
                var checkRow = row + i;
                var checkCol = col + j;

                if (checkRow < backpack.getRows() && checkCol < backpack.getCols()) {
                    var item = backpack.getItemAt(checkRow, checkCol);
                    if (item != null && !itemsToDiscard.contains(item)) {
                        itemsToDiscard.add(item);
                    }
                }
            }
        }

        return itemsToDiscard;
    }

    /**
     * Places the curse in the backpack at the specified position.
     * <p>
     * All items under the curse are discarded.
     * </p>
     *
     * @param row row position
     * @param col column position
     * @return {@code true} if the curse was placed successfully
     */
    public boolean placeCurse(int row, int col) {
        if (phase != GamePhase.CURSE_PLACEMENT || pendingCurse == null) {
            return false;
        }

        if (!canPlaceCurse(row, col)) {
            return false;
        }

        var backpack = hero.getBackpack();

        // Remove all items under the curse
        var itemsToDiscard = getItemsUnderCurse(row, col);
        for (var item : itemsToDiscard) {
            backpack.remove(item);
        }

        // Place the curse
        backpack.place(pendingCurse, row, col);

        // Reset curse state and proceed to treasure/exploration
        pendingCurse = null;
        curseRefusalCount = 0;

        // Check if there's loot to collect
        var room = getCurrentRoom();
        if (room != null && !room.getTreasureItems().isEmpty()) {
            phase = GamePhase.TREASURE;
        } else {
            phase = GamePhase.EXPLORATION;
        }

        return true;
    }

    /**
     * Removes a curse from the backpack and applies its penalty.
     *
     * @param curse the curse to remove
     * @return {@code true} if the curse was removed
     */
    public boolean removeCurseWithPenalty(CurseItem curse) {
        if (!hero.getBackpack().getAllItems().contains(curse)) {
            return false;
        }

        // Apply the penalty
        activeCursePenalties.add(curse.getRemovalPenalty());

        // Remove the curse
        hero.getBackpack().remove(curse);

        return true;
    }

    /**
     * Returns the list of active curse removal penalties.
     *
     * @return list of active penalties
     */
    public List<CurseItem.RemovalPenalty> getActiveCursePenalties() {
        return new ArrayList<>(activeCursePenalties);
    }

    /**
     * Clears curse penalties (called at end of combat).
     */
    public void clearCursePenalties() {
        activeCursePenalties.clear();
    }

    /**
     * Applies curse penalties at the start of combat.
     */
    public void applyCursePenaltiesAtCombatStart() {
        for (var penalty : activeCursePenalties) {
            switch (penalty) {
                case DAMAGE -> hero.takeDamage(3);
                case ENERGY_LOSS -> hero.useEnergy(1);
                case WEAKNESS -> hero.getStatusEffects().apply(
                        StatusEffect.WEAK, 2);
            }
        }
    }

    /**
     * Picks up a treasure item and places it in the backpack.
     *
     * @param item the item to pick up
     * @param row  row in the backpack
     * @param col  column in the backpack
     * @return {@code true} if the item was placed
     */
    public boolean pickupTreasureItem(Item item, int row, int col) {
        var room = getCurrentRoom();
        if (room == null || phase != GamePhase.TREASURE) {
            return false;
        }

        if (!room.getTreasureItems().contains(item)) {
            return false;
        }

        // Gold: add directly to hero
        if (item instanceof Gold gold) {
            hero.addGold(gold.getAmount());
            room.removeTreasureItem(item);
            return true;
        }

        if (hero.getBackpack().canPlace(item, row, col)) {
            hero.getBackpack().place(item, row, col);
            room.removeTreasureItem(item);
            return true;
        }

        return false;
    }

    /**
     * Opens backpack management.
     */
    public void openBackpack() {
        if (phase == GamePhase.EXPLORATION) {
            phase = GamePhase.BACKPACK;
        }
    }

    /**
     * Closes backpack management.
     */
    public void closeBackpack() {
        if (phase == GamePhase.BACKPACK) {
            phase = GamePhase.EXPLORATION;
        }
    }

    /**
     * Checks if the game is over.
     *
     * @return {@code true} if the game is over (victory or defeat)
     */
    public boolean isGameOver() {
        return phase == GamePhase.VICTORY || phase == GamePhase.GAME_OVER;
    }

    /**
     * Checks if the hero won.
     *
     * @return {@code true} if the hero won
     */
    public boolean isVictory() {
        return phase == GamePhase.VICTORY;
    }

    /**
     * Returns the Hall of Fame.
     *
     * @return the hall of fame
     */
    public HallOfFame getHallOfFame() {
        return hallOfFame;
    }

    // ========== SCORE SYSTEM ==========

    /**
     * Returns the last calculated score.
     *
     * @return the last score, or {@code null} if no game has ended
     */
    public Score getLastScore() {
        return lastScore;
    }

    /**
     * Calculates the total value of equipment in the hero's backpack.
     *
     * @return total equipment value
     */
    public int calculateEquipmentValue() {
        if (hero == null) return 0;

        var totalValue = 0;
        for (var item : hero.getBackpack().getAllItems()) {
            totalValue += item.getBasePrice();
        }
        return totalValue;
    }

    /**
     * Calculates and saves the final score when the game ends.
     * <p>
     * Score formula: (maxHealth * 10) + equipmentValue + (floorReached * 100) + (victory ? 500 : 0)
     * </p>
     *
     * @return the calculated score
     */
    public Score calculateAndSaveScore() {
        if (hero == null || dungeon == null) return null;

        var maxHealth = hero.getMaxHealth();
        var equipmentValue = calculateEquipmentValue();
        var floorReached = dungeon.getCurrentFloorNumber();
        var victory = phase == GamePhase.VICTORY;

        lastScore = new Score(hero.getName(), maxHealth, equipmentValue, floorReached, victory);
        hallOfFame.addScore(lastScore);

        return lastScore;
    }

    /**
     * Ends the game with a victory.
     */
    public void endGameWithVictory() {
        phase = GamePhase.VICTORY;
        calculateAndSaveScore();
    }

    /**
     * Ends the game with a defeat.
     */
    public void endGameWithDefeat() {
        phase = GamePhase.GAME_OVER;
        calculateAndSaveScore();
    }

    /**
     * Sets up summon callbacks for Queen Bees in the current combat.
     * <p>
     * When a Queen Bee summons, a Lil Bee is added to the combat.
     * </p>
     */
    public void setupQueenBeeSummonCallbacks() {
        if (currentCombat == null) return;

        for (var enemy : currentCombat.getEnemies()) {
            if (enemy instanceof QueenBee queen) {
                queen.setSummonCallback(() -> {
                    var lilBee = EnemyFactory.createLilBee();
                    currentCombat.addEnemy(lilBee);
                });
            }
        }
    }

    // ========== QUEEN BEE SUMMONING ==========

    /**
     * Notifies all Lil Bees that the hero used an item.
     * <p>
     * Each Lil Bee gains +1 rage when the hero uses an item.
     * </p>
     */
    public void notifyLilBeesOfItemUse() {
        if (currentCombat == null) return;

        for (var enemy : currentCombat.getEnemies()) {
            if (enemy instanceof LilBee lilBee) {
                lilBee.onHeroItemUsed();
            }
        }
    }

    /**
     * Enumeration of game phases.
     */
    public enum GamePhase {
        /**
         * Main menu
         */
        MAIN_MENU,
        /**
         * Hall of Fame display
         */
        HALL_OF_FAME,
        /**
         * Dungeon exploration (map)
         */
        EXPLORATION,
        /**
         * In combat
         */
        COMBAT,
        /**
         * At merchant
         */
        MERCHANT,
        /**
         * At healer
         */
        HEALER,
        /**
         * Treasure room
         */
        TREASURE,
        /**
         * Curse placement - player must place curse in backpack or take damage
         */
        CURSE_PLACEMENT,
        /**
         * Backpack management
         */
        BACKPACK,
        /**
         * Victory (game end)
         */
        VICTORY,
        /**
         * Defeat (game over)
         */
        GAME_OVER
    }
}