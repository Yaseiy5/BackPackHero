package fr.uge.backpackhero.model.item.misc;

import fr.uge.backpackhero.model.combat.CombatContext;
import fr.uge.backpackhero.model.item.Item;
import fr.uge.backpackhero.model.item.Usable;

/**
 * Health stone that heals the hero.
 * <p>
 * The health stone is a reusable item that restores health to the hero.
 * Its use is limited to a maximum number of uses per turn.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class HealthStone extends Item implements Usable {

    private final int healing;
    private final int maxUsesPerTurn;
    private int usesThisTurn;
    private int durability;

    /**
     * Creates a health stone.
     *
     * @param name           stone name
     * @param rarity         stone rarity
     * @param basePrice      base price of the stone
     * @param healing        health points restored per use
     * @param maxUsesPerTurn maximum uses per turn
     * @param durability     total durability (uses before destruction)
     */
    public HealthStone(String name, Rarity rarity, int basePrice,
                       int healing, int maxUsesPerTurn, int durability) {
        super(name, 1, 1, rarity, basePrice);
        this.healing = healing;
        this.maxUsesPerTurn = maxUsesPerTurn;
        this.usesThisTurn = 0;
        this.durability = durability;
    }

    /**
     * Returns the health restored per use.
     *
     * @return health restored
     */
    public int getHealing() {
        return healing;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getMaxUsesPerTurn() {
        return maxUsesPerTurn;
    }

    /**
     * {@inheritDoc}
     * <p>
     * The health stone has no energy cost.
     * </p>
     */
    @Override
    public int getEnergyCost() {
        return 0;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code false} because the health stone does not target an enemy
     */
    @Override
    public boolean needsTarget() {
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code true} if the stone can still be used this turn
     */
    @Override
    public boolean canBeUsed() {
        return usesThisTurn < maxUsesPerTurn && durability > 0;
    }

    /**
     * Checks if the stone is destroyed (durability depleted).
     *
     * @return {@code true} if the stone should be removed from the bag
     */
    public boolean isDestroyed() {
        return durability <= 0;
    }

    /**
     * Returns the remaining durability.
     *
     * @return durability
     */
    public int getDurability() {
        return durability;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Restores health to the hero and increments the usage counter.
     * Also decrements permanent durability.
     * </p>
     */
    @Override
    public void use(CombatContext context) {
        if (canBeUsed()) {
            context.healHero(healing);
            usesThisTurn++;
            durability--;
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Resets the usage counter to zero.
     * </p>
     */
    @Override
    public void resetForNewTurn() {
        usesThisTurn = 0;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Resets the usage counter for a new combat.
     * </p>
     */
    @Override
    public void resetForNewCombat() {
        usesThisTurn = 0;
    }
}