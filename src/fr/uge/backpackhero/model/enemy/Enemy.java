package fr.uge.backpackhero.model.enemy;

import fr.uge.backpackhero.model.Hero;
import fr.uge.backpackhero.model.combat.StatusEffectManager;

import java.util.Objects;
import java.util.Random;

/**
 * Abstract class representing a game enemy.
 * <p>
 * Enemies face the hero in turn-based combat. Each enemy has health,
 * protection and announces its action before each turn (Strategy Pattern).
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public abstract class Enemy {

    /**
     * Shared random number generator
     */
    private static final Random RANDOM = new Random();

    private final String name;
    private final int maxHealth;
    private final int experienceValue;
    private final int goldDrop;
    private final StatusEffectManager statusEffects;
    private int currentHealth;
    private int protection;
    private EnemyAction nextAction;

    /**
     * Creates a new enemy.
     *
     * @param name            enemy name (must not be null)
     * @param maxHealth       maximum health points (must be positive)
     * @param experienceValue XP granted to the hero when this enemy dies
     * @param goldDrop        gold dropped when this enemy dies
     * @throws NullPointerException     if name is null
     * @throws IllegalArgumentException if maxHealth is not positive
     */
    protected Enemy(String name, int maxHealth, int experienceValue, int goldDrop) {
        Objects.requireNonNull(name, "Name cannot be null");
        if (maxHealth <= 0) {
            throw new IllegalArgumentException("Health points must be positive");
        }
        this.name = name;
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.protection = 0;
        this.experienceValue = experienceValue;
        this.goldDrop = goldDrop;
        this.nextAction = EnemyAction.ATTACK;
        this.statusEffects = new StatusEffectManager();
    }

    // ========== GETTERS ==========

    /**
     * Returns the enemy's name.
     *
     * @return the enemy's name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the enemy's maximum health points.
     *
     * @return maximum HP
     */
    public int getMaxHealth() {
        return maxHealth;
    }

    /**
     * Returns the enemy's current health points.
     *
     * @return current HP
     */
    public int getCurrentHealth() {
        return currentHealth;
    }

    /**
     * Returns the enemy's current protection level.
     *
     * @return current protection
     */
    public int getProtection() {
        return protection;
    }

    /**
     * Returns the experience granted to the hero when this enemy dies.
     *
     * @return the XP value
     */
    public int getExperienceValue() {
        return experienceValue;
    }

    /**
     * Returns the gold dropped when this enemy dies.
     *
     * @return the gold amount
     */
    public int getGoldDrop() {
        return goldDrop;
    }

    /**
     * Returns the next action the enemy will perform.
     *
     * @return the next action
     */
    public EnemyAction getNextAction() {
        return nextAction;
    }

    /**
     * Sets the next action the enemy will perform.
     *
     * @param action the next action
     */
    protected void setNextAction(EnemyAction action) {
        this.nextAction = action;
    }

    /**
     * Returns the enemy's status effect manager.
     *
     * @return the status effect manager
     */
    public StatusEffectManager getStatusEffects() {
        return statusEffects;
    }

    // ========== HEALTH MANAGEMENT ==========

    /**
     * Inflicts damage to the enemy.
     * <p>
     * Dodge can prevent damage. Protection (block) absorbs damage first.
     * </p>
     *
     * @param damage damage to apply
     * @return actual damage taken (after protection)
     */
    public int takeDamage(int damage) {
        if (damage <= 0) return 0;

        // Try to dodge the damage
        if (statusEffects.tryDodge()) {
            return 0; // Damage dodged!
        }

        var effectiveDamage = damage;

        // Protection (block) absorbs damage
        if (protection > 0) {
            if (protection >= effectiveDamage) {
                protection -= effectiveDamage;
                return 0;
            } else {
                effectiveDamage -= protection;
                protection = 0;
            }
        }

        currentHealth = Math.max(0, currentHealth - effectiveDamage);
        return effectiveDamage;
    }

    /**
     * Inflicts true damage to the enemy (ignores block and dodge).
     * <p>
     * This damage cannot be blocked or dodged. Used by effects like Poison.
     * </p>
     *
     * @param damage damage to apply
     * @return actual damage taken
     */
    public int takeTrueDamage(int damage) {
        if (damage <= 0) return 0;
        currentHealth = Math.max(0, currentHealth - damage);
        return damage;
    }

    /**
     * Checks if the enemy is dead.
     *
     * @return {@code true} if the enemy has no health points left
     */
    public boolean isDead() {
        return currentHealth <= 0;
    }

    /**
     * Checks if the enemy is alive.
     *
     * @return {@code true} if the enemy still has health points
     */
    public boolean isAlive() {
        return currentHealth > 0;
    }

    // ========== PROTECTION MANAGEMENT ==========

    /**
     * Adds protection to the enemy.
     *
     * @param amount amount of protection to add (ignored if negative or zero)
     */
    public void addProtection(int amount) {
        if (amount > 0) {
            protection += amount;
        }
    }

    /**
     * Resets protection to zero.
     */
    public void resetProtection() {
        protection = 0;
    }

    // ========== ENEMY ACTIONS ==========

    /**
     * Returns the attack damage of this enemy.
     * <p>
     * This abstract method must be implemented by each enemy type.
     * </p>
     *
     * @return attack damage
     */
    public abstract int getAttackDamage();

    /**
     * Returns the attack damage range as a display string (e.g., "7-9" or "5").
     *
     * @return attack range string for display
     */
    public abstract String getAttackRange();

    /**
     * Returns the protection granted when the enemy defends.
     * <p>
     * This abstract method must be implemented by each enemy type.
     * </p>
     *
     * @return protection points
     */
    public abstract int getDefenseValue();

    /**
     * Returns the defense value range as a display string (e.g., "13-16" or "14").
     *
     * @return defense range string for display
     */
    public abstract String getDefenseRange();

    /**
     * Randomly chooses the enemy's next action.
     * <p>
     * For Phase 1, the enemy randomly chooses between attacking and defending.
     * </p>
     */
    public void decideNextAction() {
        if (RANDOM.nextBoolean()) {
            nextAction = EnemyAction.ATTACK;
        } else {
            nextAction = EnemyAction.DEFEND;
        }
    }

    /**
     * Executes the enemy's action against the hero.
     *
     * @param hero the hero targeted by the action
     */
    public void executeAction(Hero hero) {
        switch (nextAction) {
            case ATTACK -> hero.takeDamage(getAttackDamage());
            case DEFEND -> addProtection(getDefenseValue());
        }
    }

    /**
     * Prepares the enemy for a new turn.
     * <p>
     * Protection does not persist between turns for enemies.
     * </p>
     */
    public void prepareForNewTurn() {
        resetProtection();
    }

    /**
     * Returns a textual description of the next action.
     *
     * @return action description with values
     */
    public String getNextActionDescription() {
        return switch (nextAction) {
            case ATTACK -> "Attack (" + getAttackRange() + " damage)";
            case DEFEND -> "Defend (+" + getDefenseRange() + " protection)";
        };
    }

    @Override
    public String toString() {
        return String.format("%s - HP: %d/%d - Protection: %d - Action: %s",
                name, currentHealth, maxHealth, protection, getNextActionDescription());
    }
}