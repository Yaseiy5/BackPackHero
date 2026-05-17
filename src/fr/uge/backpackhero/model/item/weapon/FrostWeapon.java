package fr.uge.backpackhero.model.item.weapon;

import fr.uge.backpackhero.model.Backpack;
import fr.uge.backpackhero.model.combat.CombatContext;
import fr.uge.backpackhero.model.combat.StatusEffect;
import fr.uge.backpackhero.model.item.AdjacencyBonus;

/**
 * A weapon that slows enemies, reducing their block.
 * <p>
 * Frost weapons have moderate damage but can debuff enemies with Slow.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class FrostWeapon extends Weapon implements AdjacencyBonus {

    private final int slowStacks;

    /**
     * Creates a frost weapon.
     *
     * @param name       weapon name
     * @param width      weapon width
     * @param height     weapon height
     * @param rarity     weapon rarity
     * @param basePrice  weapon base price
     * @param damage     damage dealt
     * @param energyCost energy cost to use
     * @param slowStacks number of slow stacks to apply
     */
    public FrostWeapon(String name, int width, int height, Rarity rarity,
                       int basePrice, int damage, int energyCost, int slowStacks) {
        super(name, width, height, rarity, basePrice, damage, energyCost);
        this.slowStacks = slowStacks;
    }

    /**
     * Returns the slow stacks applied.
     *
     * @return number of slow stacks
     */
    public int getSlowStacks() {
        return slowStacks;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Frost weapons gain +1 slow stack for each adjacent frost weapon.
     * </p>
     */
    public int getAdjacencySlowBonus(Backpack backpack) {
        return backpack.countAdjacentOfType(this, FrostWeapon.class);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Deals damage and applies slow to the target.
     * </p>
     */
    @Override
    public void use(CombatContext context) {
        // Deal direct damage
        context.dealDamageToTarget(getDamage());

        // Apply slow with adjacency bonus
        var totalStacks = slowStacks + getAdjacencySlowBonus(context.getHero().getBackpack());
        context.applyEffectToTarget(StatusEffect.SLOW, totalStacks);
    }
}