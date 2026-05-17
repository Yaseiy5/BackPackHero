package fr.uge.backpackhero.model.combat;

import fr.uge.backpackhero.model.Hero;
import fr.uge.backpackhero.model.enemy.Enemy;

import java.util.List;

/**
 * Combat context allowing items to interact with the combat.
 * <p>
 * This class encapsulates the combat state and provides methods
 * for items to apply their effects (damage, healing, protection, status effects).
 * </p>
 * <p>
 * It follows the <b>Dependency Inversion</b> principle: items do not
 * depend directly on the hero or enemies, but only on this context.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class CombatContext {

    private final Hero hero;
    private final List<Enemy> enemies;
    private Enemy currentTarget;

    /**
     * Creates a new combat context.
     *
     * @param hero    the hero participating in the combat
     * @param enemies the list of enemies to face
     */
    public CombatContext(Hero hero, List<Enemy> enemies) {
        this.hero = hero;
        this.enemies = enemies;
        if (!enemies.isEmpty()) {
            this.currentTarget = enemies.get(0);
        }
    }

    /**
     * Returns the hero of this combat.
     *
     * @return the hero
     */
    public Hero getHero() {
        return hero;
    }

    /**
     * Returns the list of all enemies (alive and dead).
     *
     * @return the list of enemies
     */
    public List<Enemy> getEnemies() {
        return enemies;
    }

    /**
     * Returns the list of enemies still alive.
     *
     * @return the list of living enemies
     */
    public List<Enemy> getAliveEnemies() {
        return enemies.stream().filter(Enemy::isAlive).toList();
    }

    /**
     * Returns the enemy currently targeted by the hero.
     *
     * @return the current target
     */
    public Enemy getCurrentTarget() {
        return currentTarget;
    }

    /**
     * Sets the hero's current target.
     * <p>
     * The new target must be in the enemy list and alive.
     * </p>
     *
     * @param target the new target
     */
    public void setCurrentTarget(Enemy target) {
        if (enemies.contains(target) && target.isAlive()) {
            this.currentTarget = target;
        }
    }

    // ========== DAMAGE METHODS ==========

    /**
     * Deals damage to the currently targeted enemy.
     * <p>
     * Damage is modified by the hero's status effects (strength/weakness).
     * </p>
     *
     * @param damage the base damage amount
     */
    public void dealDamageToTarget(int damage) {
        if (currentTarget != null && currentTarget.isAlive()) {
            var modifiedDamage = calculateModifiedDamage(damage);
            currentTarget.takeDamage(modifiedDamage);
        }
    }

    /**
     * Deals damage to all living enemies.
     * <p>
     * Damage is modified by the hero's status effects.
     * </p>
     *
     * @param damage the base damage to deal to each enemy
     */
    public void dealDamageToAll(int damage) {
        var modifiedDamage = calculateModifiedDamage(damage);
        for (var enemy : getAliveEnemies()) {
            enemy.takeDamage(modifiedDamage);
        }
    }

    /**
     * Calculates damage after applying hero's weapon damage modifiers.
     * Rage increases damage, Weak decreases damage.
     *
     * @param baseDamage the base damage
     * @return the modified damage
     */
    private int calculateModifiedDamage(int baseDamage) {
        return hero.getStatusEffects().calculateWeaponDamage(baseDamage);
    }

    // ========== HERO BUFF METHODS ==========

    /**
     * Adds protection to the hero.
     *
     * @param amount the protection amount to add
     */
    public void addHeroProtection(int amount) {
        hero.addProtection(amount);
    }

    /**
     * Heals the hero.
     *
     * @param amount the amount to heal
     */
    public void healHero(int amount) {
        hero.heal(amount);
    }

    /**
     * Adds energy to the hero.
     *
     * @param amount the energy amount to add
     */
    public void addHeroEnergy(int amount) {
        hero.addEnergy(amount);
    }

    // ========== STATUS EFFECT METHODS ==========

    /**
     * Applies a status effect to the current target.
     *
     * @param effect the effect type
     * @param stacks number of stacks to apply
     */
    public void applyEffectToTarget(StatusEffect effect, int stacks) {
        if (currentTarget != null && currentTarget.isAlive()) {
            currentTarget.getStatusEffects().apply(effect, stacks);
        }
    }

    /**
     * Applies a status effect to all living enemies.
     *
     * @param effect the effect type
     * @param stacks number of stacks to apply
     */
    public void applyEffectToAllEnemies(StatusEffect effect, int stacks) {
        for (var enemy : getAliveEnemies()) {
            enemy.getStatusEffects().apply(effect, stacks);
        }
    }

    /**
     * Applies a status effect to the hero.
     *
     * @param effect the effect type
     * @param stacks number of stacks to apply
     */
    public void applyEffectToHero(StatusEffect effect, int stacks) {
        hero.getStatusEffects().apply(effect, stacks);
    }

    // ========== UTILITY METHODS ==========

    /**
     * Checks whether all enemies are dead.
     *
     * @return {@code true} if no enemies are alive
     */
    public boolean allEnemiesDead() {
        return getAliveEnemies().isEmpty();
    }
}