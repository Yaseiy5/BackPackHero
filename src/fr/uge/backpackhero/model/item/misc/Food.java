package fr.uge.backpackhero.model.item.misc;

import fr.uge.backpackhero.model.combat.CombatContext;
import fr.uge.backpackhero.model.item.Consumable;
import fr.uge.backpackhero.model.item.Item;
import fr.uge.backpackhero.model.item.Usable;

/**
 * Consumable food that grants bonuses to the hero.
 * <p>
 * Food is a single-use item destroyed after use. It can restore energy and/or health.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class Food extends Item implements Usable, Consumable {

    private final int energyGiven;
    private final int healthGiven;
    private boolean consumed;

    /**
     * Creates a food item.
     *
     * @param name        item name
     * @param width       item width
     * @param height      item height
     * @param rarity      item rarity
     * @param basePrice   item base price
     * @param energyGiven energy restored when consumed
     * @param healthGiven health restored when consumed
     */
    public Food(String name, int width, int height, Rarity rarity,
                int basePrice, int energyGiven, int healthGiven) {
        super(name, width, height, rarity, basePrice);
        this.energyGiven = energyGiven;
        this.healthGiven = healthGiven;
        this.consumed = false;
    }

    /**
     * Returns the energy restored by this food.
     *
     * @return energy points
     */
    public int getEnergyGiven() {
        return energyGiven;
    }

    /**
     * Returns the health restored by this food.
     *
     * @return health points
     */
    public int getHealthGiven() {
        return healthGiven;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isConsumed() {
        return consumed;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void consume() {
        this.consumed = true;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Food has no energy cost.
     * </p>
     */
    @Override
    public int getEnergyCost() {
        return 0;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code false} because food does not target an enemy
     */
    @Override
    public boolean needsTarget() {
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code true} if the food has not yet been consumed
     */
    @Override
    public boolean canBeUsed() {
        return !consumed;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Consumes the food, restoring energy and/or health to the hero.
     * The food is then marked as consumed and should be removed from the bag.
     * </p>
     */
    @Override
    public void use(CombatContext context) {
        if (!consumed) {
            if (energyGiven > 0) {
                context.addHeroEnergy(energyGiven);
            }
            if (healthGiven > 0) {
                context.healHero(healthGiven);
            }
            consume();
        }
    }
}