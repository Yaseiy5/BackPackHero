package fr.uge.backpackhero.model.item.weapon;

import fr.uge.backpackhero.model.Backpack;
import fr.uge.backpackhero.model.combat.CombatContext;
import fr.uge.backpackhero.model.combat.StatusEffect;
import fr.uge.backpackhero.model.item.AdjacencyBonus;

/**
 * Blunt weapon (club, mace, etc.).
 * <p>
 * Blunt weapons deal damage and apply debuffs (Weak and/or Slow) to enemies.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class BluntWeapon extends Weapon implements AdjacencyBonus {

    private final int weakStacks;
    private final int slowStacks;

    /**
     * Creates a blunt weapon.
     *
     * @param name       weapon name
     * @param width      weapon width
     * @param height     weapon height
     * @param rarity     weapon rarity
     * @param basePrice  weapon base price
     * @param damage     damage dealt
     * @param energyCost energy cost to use
     * @param weakStacks stacks of Weak to apply
     * @param slowStacks stacks of Slow to apply
     */
    public BluntWeapon(String name, int width, int height, Rarity rarity,
                       int basePrice, int damage, int energyCost,
                       int weakStacks, int slowStacks) {
        super(name, width, height, rarity, basePrice, damage, energyCost);
        this.weakStacks = weakStacks;
        this.slowStacks = slowStacks;
    }

    /**
     * Returns the Weak stacks applied on hit.
     *
     * @return weak stacks
     */
    public int getWeakStacks() {
        return weakStacks;
    }

    /**
     * Returns the Slow stacks applied on hit.
     *
     * @return slow stacks
     */
    public int getSlowStacks() {
        return slowStacks;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Blunt weapons gain +1 damage for each adjacent blunt weapon.
     * </p>
     */
    @Override
    public int getAdjacencyDamageBonus(Backpack backpack) {
        return backpack.countAdjacentOfType(this, BluntWeapon.class);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Deals damage and applies Weak and/or Slow to the target.
     * </p>
     */
    @Override
    public void use(CombatContext context) {
        var totalDamage = getDamage() + getAdjacencyDamageBonus(context.getHero().getBackpack());
        context.dealDamageToTarget(totalDamage);

        if (weakStacks > 0) {
            context.applyEffectToTarget(StatusEffect.WEAK, weakStacks);
        }
        if (slowStacks > 0) {
            context.applyEffectToTarget(StatusEffect.SLOW, slowStacks);
        }
    }
}