package fr.uge.backpackhero.model.combat;

import fr.uge.backpackhero.model.Hero;
import fr.uge.backpackhero.model.enemy.Enemy;
import fr.uge.backpackhero.model.enemy.LilBee;
import fr.uge.backpackhero.model.item.Consumable;
import fr.uge.backpackhero.model.item.Item;
import fr.uge.backpackhero.model.item.Usable;
import fr.uge.backpackhero.model.item.misc.EnergyStone;
import fr.uge.backpackhero.model.item.misc.HealthStone;

import java.util.ArrayList;
import java.util.List;

/**
 * Combat manager using the <b>State Pattern</b>.
 * <p>
 * This class manages the turn-based flow of a combat between
 * the hero and a group of enemies.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class Combat {

    private final Hero hero;
    private final List<Enemy> enemies;
    private final CombatContext context;
    private final List<String> combatLog;
    private CombatState state;
    private int turnNumber;

    /**
     * Create a new combat instance.
     *
     * @param hero    the hero
     * @param enemies the list of enemies to face
     */
    public Combat(Hero hero, List<Enemy> enemies) {
        this.hero = hero;
        this.enemies = new ArrayList<>(enemies);
        this.context = new CombatContext(hero, this.enemies);
        this.state = CombatState.NOT_STARTED;
        this.turnNumber = 0;
        this.combatLog = new ArrayList<>();
    }

    /**
     * Returns the hero participating in this combat.
     *
     * @return the hero
     */
    public Hero getHero() {
        return hero;
    }

    /**
     * Returns the list of enemies.
     *
     * @return the enemies list
     */
    public List<Enemy> getEnemies() {
        return enemies;
    }

    /**
     * Adds a new enemy to the combat (e.g., summoned by Queen Bee).
     *
     * @param enemy the enemy to add
     */
    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
        enemy.decideNextAction();
        log(enemy.getName() + " has been summoned!");
        log(enemy.getName() + " prepares: " + enemy.getNextActionDescription());
    }

    /**
     * Returns the combat context.
     *
     * @return the combat context
     */
    public CombatContext getContext() {
        return context;
    }

    /**
     * Returns the current combat state.
     *
     * @return the combat state
     */
    public CombatState getState() {
        return state;
    }

    /**
     * Returns the current turn number.
     *
     * @return the current turn number
     */
    public int getTurnNumber() {
        return turnNumber;
    }

    /**
     * Returns the combat log.
     *
     * @return a copy of the combat log messages
     */
    public List<String> getCombatLog() {
        return new ArrayList<>(combatLog);
    }

    /**
     * Starts the combat.
     * <p>
     * Prepares the hero and enemies for the first turn.
     * </p>
     */
    public void start() {
        if (state != CombatState.NOT_STARTED) {
            return;
        }

        log("=== Combat Start ===");
        log("You face " + enemies.size() + " enemy(ies)!");

        hero.prepareForNewCombat();

        // Enemies decide their first actions
        for (var enemy : enemies) {
            enemy.decideNextAction();
            log(enemy.getName() + " prepares: " + enemy.getNextActionDescription());
        }

        startHeroTurn();
    }

    /**
     * Starts the hero's turn.
     */
    private void startHeroTurn() {
        turnNumber++;
        state = CombatState.HERO_TURN;
        hero.prepareForNewTurn();

        // Process start-of-turn status effects for hero
        processHeroStartOfTurnEffects();

        log("");
        log("=== Turn " + turnNumber + " - Your turn ===");
        log("HP: " + hero.getCurrentHealth() + "/" + hero.getMaxHealth() +
                " | Energy: " + hero.getEnergy() +
                " | Mana: " + hero.getMana() +
                " | Protection: " + hero.getProtection());

        // Log active status effects
        if (!hero.getStatusEffects().getAllEffects().isEmpty()) {
            log("Active effects: " + hero.getStatusEffects().getAllEffects());
        }

        // Check if hero died from status effects
        if (hero.isDead()) {
            state = CombatState.DEFEAT;
            log("");
            log("=== DEFEAT ===");
            log("You have been defeated by status effects...");
        }
    }

    /**
     * Processes start-of-turn status effects for the hero.
     */
    private void processHeroStartOfTurnEffects() {
        var results = hero.getStatusEffects().processStartOfTurn();
        for (var result : results) {
            switch (result.type()) {
                case DAMAGE -> {
                    hero.takeDamage(result.value());
                    log("You take " + result.value() + " " + result.effect().getName() + " damage!");
                }
                case HEALING -> {
                    hero.heal(result.value());
                    log("You heal " + result.value() + " HP from " + result.effect().getName() + "!");
                }
                default -> {
                }
            }
        }
    }

    /**
     * Use an item from the backpack.
     *
     * @param item the item to use
     * @return {@code true} if the item was used successfully
     */
    public boolean useItem(Item item) {
        if (state != CombatState.HERO_TURN) {
            return false;
        }

        if (!hero.canUseItem(item)) {
            log("Cannot use " + item.getName() + "!");
            return false;
        }

        if (!(item instanceof Usable usable)) {
            return false;
        }

        // Consume resources
        hero.useEnergy(usable.getEnergyCost());
        hero.useMana(usable.getManaCost());

        // Apply effects
        usable.use(context);

        log("You use " + item.getName() + "!");

        // Remove consumable items if they are consumed
        if (item instanceof Consumable consumable && consumable.isConsumed()) {
            hero.getBackpack().remove(item);
            log(item.getName() + " was consumed.");
        }

        // Remove stones if they broke (durability depleted)
        if (item instanceof EnergyStone stone && stone.isDestroyed()) {
            hero.getBackpack().remove(item);
            log(item.getName() + " broke!");
        }
        if (item instanceof HealthStone stone && stone.isDestroyed()) {
            hero.getBackpack().remove(item);
            log(item.getName() + " broke!");
        }

        // Notify Lil Bees that the hero used an item (+1 rage)
        notifyLilBeesOfItemUse();

        checkVictory();

        return true;
    }

    /**
     * Notifies all Lil Bees that the hero used an item.
     * Each Lil Bee gains +1 rage.
     */
    private void notifyLilBeesOfItemUse() {
        for (var enemy : enemies) {
            if (enemy instanceof LilBee lilBee && lilBee.isAlive()) {
                lilBee.onHeroItemUsed();
            }
        }
    }

    /**
     * Change the hero's target.
     *
     * @param enemy the new enemy to target
     */
    public void setTarget(Enemy enemy) {
        context.setCurrentTarget(enemy);
        log("You target " + enemy.getName() + ".");
    }

    /**
     * Ends the hero's turn and moves to the enemies' turn.
     */
    public void endHeroTurn() {
        if (state != CombatState.HERO_TURN) {
            return;
        }

        // Process end-of-turn effects for hero
        processHeroEndOfTurnEffects();

        if (hero.isDead()) {
            state = CombatState.DEFEAT;
            log("");
            log("=== DEFEAT ===");
            log("You have been defeated by status effects...");
            return;
        }

        state = CombatState.ENEMY_TURN;
        log("");
        log("=== Enemies' Turn ===");

        executeEnemyTurn();
    }

    /**
     * Processes end-of-turn status effects for the hero.
     */
    private void processHeroEndOfTurnEffects() {
        var results = hero.getStatusEffects().processEndOfTurn();
        for (var result : results) {
            switch (result.type()) {
                case DAMAGE -> {
                    hero.takeDamage(result.value());
                    log("You take " + result.value() + " " + result.effect().getName() + " damage!");
                }
                case DAMAGE_IGNORES_BLOCK -> {
                    hero.takeTrueDamage(result.value());
                    log("You take " + result.value() + " " + result.effect().getName() + " damage! (ignores block)");
                }
                case EXPIRED -> log(result.effect().getName() + " has worn off.");
                default -> {
                }
            }
        }
    }

    /**
     * Executes the enemies' turn.
     */
    private void executeEnemyTurn() {
        for (var enemy : context.getAliveEnemies()) {
            // Process start-of-turn effects for enemy
            processEnemyStartOfTurnEffects(enemy);

            if (enemy.isDead()) {
                log(enemy.getName() + " has died from status effects!");
                continue;
            }

            enemy.executeAction(hero);
            log(enemy.getName() + " performs: " + enemy.getNextActionDescription());

            if (hero.isDead()) {
                state = CombatState.DEFEAT;
                log("");
                log("=== DEFEAT ===");
                log("You have been defeated...");
                return;
            }
        }

        // Check victory after status effect damage
        checkVictory();
        if (state == CombatState.VICTORY) {
            return;
        }

        // Prepare enemies for the next turn
        for (var enemy : context.getAliveEnemies()) {
            processEnemyEndOfTurnEffects(enemy);
            enemy.prepareForNewTurn();
            enemy.decideNextAction();
        }

        // Show enemies' intentions
        log("");
        log("Enemies prepare their next actions:");
        for (var enemy : context.getAliveEnemies()) {
            log("  " + enemy.getName() + " : " + enemy.getNextActionDescription());
        }

        hero.resetProtection();

        startHeroTurn();
    }

    /**
     * Processes start-of-turn status effects for an enemy.
     */
    private void processEnemyStartOfTurnEffects(Enemy enemy) {
        var results = enemy.getStatusEffects().processStartOfTurn();
        for (var result : results) {
            switch (result.type()) {
                case DAMAGE -> {
                    enemy.takeDamage(result.value());
                    log(enemy.getName() + " takes " + result.value() + " " +
                            result.effect().getName() + " damage!");
                }
                default -> {
                }
            }
        }
    }

    /**
     * Processes end-of-turn status effects for an enemy.
     */
    private void processEnemyEndOfTurnEffects(Enemy enemy) {
        var results = enemy.getStatusEffects().processEndOfTurn();
        for (var result : results) {
            switch (result.type()) {
                case DAMAGE -> {
                    enemy.takeDamage(result.value());
                    log(enemy.getName() + " takes " + result.value() + " " +
                            result.effect().getName() + " damage!");
                }
                case DAMAGE_IGNORES_BLOCK -> {
                    enemy.takeTrueDamage(result.value());
                    log(enemy.getName() + " takes " + result.value() + " " +
                            result.effect().getName() + " damage! (ignores block)");
                }
                case EXPIRED -> log(enemy.getName() + "'s " + result.effect().getName() + " has worn off.");
                default -> {
                }
            }
        }
    }

    /**
     * Checks if the combat is won and handles rewards.
     */
    private void checkVictory() {
        if (context.allEnemiesDead()) {
            state = CombatState.VICTORY;
            log("");
            log("=== VICTORY ===");

            // Compute rewards
            var totalXp = enemies.stream().mapToInt(Enemy::getExperienceValue).sum();
            var totalGold = enemies.stream().mapToInt(Enemy::getGoldDrop).sum();

            log("You gain " + totalXp + " experience points!");
            log("You receive " + totalGold + " gold pieces!");

            // Add experience
            var leveledUp = hero.addExperience(totalXp);
            if (leveledUp) {
                log("You reach level " + hero.getLevel() + "!");
            }

            // Add gold directly to the hero
            hero.addGold(totalGold);
        }
    }

    /**
     * Checks if the combat is over.
     *
     * @return {@code true} if the combat has ended (victory or defeat)
     */
    public boolean isOver() {
        return state == CombatState.VICTORY || state == CombatState.DEFEAT;
    }

    /**
     * Checks if the hero won.
     *
     * @return {@code true} if the hero won
     */
    public boolean isVictory() {
        return state == CombatState.VICTORY;
    }

    /**
     * Checks if the hero lost.
     *
     * @return {@code true} if the hero lost
     */
    public boolean isDefeat() {
        return state == CombatState.DEFEAT;
    }

    /**
     * Appends a message to the combat log.
     *
     * @param message the message to append
     */
    private void log(String message) {
        combatLog.add(message);
    }
}