package fr.uge.backpackhero.model.item.weapon;

import fr.uge.backpackhero.model.Backpack;
import fr.uge.backpackhero.model.combat.CombatContext;
import fr.uge.backpackhero.model.combat.StatusEffect;
import fr.uge.backpackhero.model.item.AdjacencyBonus;

/**
 * A weapon that applies poison to enemies on hit.
 * <p>
 * Poison weapons deal less direct damage but apply poison stacks
 * that deal damage at the end of each turn (ignores block and dodge).
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class PoisonWeapon extends Weapon implements AdjacencyBonus {

    private final int poisonStacks;

    /**
     * Creates a poison weapon.
     *
     * @param name         weapon name
     * @param width        weapon width
     * @param height       weapon height
     * @param rarity       weapon rarity
     * @param basePrice    weapon base price
     * @param damage       direct damage dealt
     * @param energyCost   energy cost to use
     * @param poisonStacks poison stacks to apply
     */
    public PoisonWeapon(String name, int width, int height, Rarity rarity,
                        int basePrice, int damage, int energyCost,
                        int poisonStacks) {
        super(name, width, height, rarity, basePrice, damage, energyCost);
        this.poisonStacks = poisonStacks;
    }

    /**
     * Returns the poison stacks applied on hit.
     *
     * @return poison stacks
     */
    public int getPoisonStacks() {
        return poisonStacks;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Poison weapons gain +1 poison stack for each adjacent poison weapon.
     * </p>
     */
    @Override
    public int getAdjacencyDamageBonus(Backpack backpack) {
        // Poison weapons get bonus poison stacks, not damage
        return 0;
    }

    /**
     * Gets bonus poison stacks from adjacent poison weapons.
     *
     * @param backpack the backpack to check
     * @return bonus poison stacks
     */
    public int getAdjacencyPoisonBonus(Backpack backpack) {
        return backpack.countAdjacentOfType(this, PoisonWeapon.class);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Deals damage and applies poison to the target.
     * Poison deals X damage at end of turn, ignoring block and dodge.
     * </p>
     */
    @Override
    public void use(CombatContext context) {
        // Deal direct damage
        context.dealDamageToTarget(getDamage());

        // Apply poison with adjacency bonus
        var totalPoison = poisonStacks + getAdjacencyPoisonBonus(context.getHero().getBackpack());
        context.applyEffectToTarget(StatusEffect.POISON, totalPoison);
    }
}