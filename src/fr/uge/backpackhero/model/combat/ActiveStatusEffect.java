package fr.uge.backpackhero.model.combat;

/**
 * Represents an active status effect instance with stacks.
 * <p>
 * This class tracks individual status effect applications on heroes or enemies.
 * In Backpack Hero, all status effect stacks decrease by 1 every turn.
 * X = the number of stacks.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class ActiveStatusEffect {

    private final StatusEffect effect;
    private int stacks;

    /**
     * Creates a new active status effect.
     *
     * @param effect the type of status effect
     * @param stacks the number of stacks (X value)
     */
    public ActiveStatusEffect(StatusEffect effect, int stacks) {
        this.effect = effect;
        this.stacks = Math.max(1, stacks);
    }

    /**
     * Returns the status effect type.
     *
     * @return the effect type
     */
    public StatusEffect getEffect() {
        return effect;
    }

    /**
     * Returns the current number of stacks.
     *
     * @return the stacks (X value)
     */
    public int getStacks() {
        return stacks;
    }

    /**
     * Decreases the stacks by one at end of turn.
     * All status effect stacks decrease by 1 every turn.
     *
     * @return {@code true} if the effect has expired (stacks <= 0)
     */
    public boolean tick() {
        stacks--;
        return stacks <= 0;
    }

    /**
     * Adds stacks to this effect.
     *
     * @param amount amount to add
     */
    public void addStacks(int amount) {
        if (amount > 0) {
            stacks += amount;
        }
    }

    /**
     * Consumes one stack (used for Dodge).
     *
     * @return {@code true} if a stack was consumed, {@code false} if no stacks remain
     */
    public boolean consumeStack() {
        if (stacks > 0) {
            stacks--;
            return true;
        }
        return false;
    }

    /**
     * Calculates the damage dealt by this effect (for damage-over-time effects).
     * Poison: deals X damage at end of turn (ignores block and dodge)
     * Burn: deals X damage at start of turn
     *
     * @return damage amount equal to stacks, or 0 if not a damage effect
     */
    public int calculateDamage() {
        return switch (effect) {
            case POISON, BURN -> stacks;
            default -> 0;
        };
    }

    /**
     * Calculates the healing provided by this effect.
     * Regen: heals X HP at start of turn
     *
     * @return healing amount equal to stacks, or 0 if not a healing effect
     */
    public int calculateHealing() {
        return switch (effect) {
            case REGEN -> stacks;
            default -> 0;
        };
    }

    /**
     * Gets the weapon damage modifier from this effect.
     * Rage: +X damage
     * Weak: -X damage
     *
     * @return damage modifier (positive for bonus, negative for reduction)
     */
    public int getWeaponDamageModifier() {
        return switch (effect) {
            case RAGE -> stacks;
            case WEAK -> -stacks;
            default -> 0;
        };
    }

    /**
     * Gets the block modifier from this effect.
     * Haste: +X block
     * Slow: -X block
     *
     * @return block modifier (positive for bonus, negative for reduction)
     */
    public int getBlockModifier() {
        return switch (effect) {
            case HASTE -> stacks;
            case SLOW -> -stacks;
            default -> 0;
        };
    }

    /**
     * Gets the projectile damage reduction percentage.
     * Tough Hide: 50% reduction
     *
     * @return damage reduction as percentage (0.0 to 1.0)
     */
    public double getProjectileDamageReduction() {
        return switch (effect) {
            case TOUGH_HIDE -> 0.5;
            default -> 0.0;
        };
    }

    @Override
    public String toString() {
        return String.format("%s x%d", effect.getName(), stacks);
    }
}