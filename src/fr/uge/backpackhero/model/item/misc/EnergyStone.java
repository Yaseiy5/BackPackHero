package fr.uge.backpackhero.model.item.misc;

import fr.uge.backpackhero.model.combat.CombatContext;
import fr.uge.backpackhero.model.item.Item;
import fr.uge.backpackhero.model.item.Usable;

/**
 * Energy stone that restores energy to the hero.
 * <p>
 * The energy stone is a reusable item that restores energy points to the hero.
 * Its use is limited to a certain number of times per combat.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class EnergyStone extends Item implements Usable {

    private final int energyProvided;
    private final int maxUsesPerCombat;
    private int usesThisCombat;
    private int durability;

    /**
     * Creates an energy stone.
     *
     * @param name             stone name
     * @param rarity           stone rarity
     * @param basePrice        base price of the stone
     * @param energyProvided   energy restored per use
     * @param maxUsesPerCombat maximum uses per combat
     * @param durability       total durability (uses before destruction)
     */
    public EnergyStone(String name, Rarity rarity, int basePrice,
                       int energyProvided, int maxUsesPerCombat, int durability) {
        super(name, 1, 1, rarity, basePrice);
        this.energyProvided = energyProvided;
        this.maxUsesPerCombat = maxUsesPerCombat;
        this.usesThisCombat = 0;
        this.durability = durability;
    }

    /**
     * Returns the energy restored per use.
     *
     * @return energy restored
     */
    public int getEnergyProvided() {
        return energyProvided;
    }

    /**
     * Returns the maximum uses per combat.
     *
     * @return max uses per combat
     */
    public int getMaxUsesPerCombat() {
        return maxUsesPerCombat;
    }

    /**
     * Returns the number of remaining uses this combat.
     *
     * @return remaining uses
     */
    public int getRemainingUses() {
        return maxUsesPerCombat - usesThisCombat;
    }

    /**
     * {@inheritDoc}
     * <p>
     * The energy stone has no energy cost.
     * </p>
     */
    @Override
    public int getEnergyCost() {
        return 0;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code false} because the energy stone does not target an enemy
     */
    @Override
    public boolean needsTarget() {
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code true} if the stone can still be used this combat
     */
    @Override
    public boolean canBeUsed() {
        return usesThisCombat < maxUsesPerCombat && durability > 0;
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
     * Restores energy to the hero and increments the usage counter.
     * Also decrements permanent durability.
     * </p>
     */
    @Override
    public void use(CombatContext context) {
        if (canBeUsed()) {
            context.addHeroEnergy(energyProvided);
            usesThisCombat++;
            durability--;
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * The energy stone does not reset between turns.
     * </p>
     */
    @Override
    public void resetForNewTurn() {
        // No-op - uses are per combat, not per turn
    }

    /**
     * {@inheritDoc}
     * <p>
     * Resets the usage counter for a new combat.
     * </p>
     */
    @Override
    public void resetForNewCombat() {
        usesThisCombat = 0;
    }
}