package fr.uge.backpackhero.model.item.weapon;

import fr.uge.backpackhero.model.Backpack;
import fr.uge.backpackhero.model.combat.CombatContext;
import fr.uge.backpackhero.model.item.AdjacencyBonus;

/**
 * Cleaver - a simple weapon that gains bonus damage from adjacent cleavers.
 * <p>
 * Cleavers are cheap, basic weapons. When placed near other cleavers,
 * they become more powerful.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class Cleaver extends Weapon implements AdjacencyBonus {

    /**
     * Creates a cleaver.
     *
     * @param name       weapon name
     * @param width      weapon width
     * @param height     weapon height
     * @param rarity     weapon rarity
     * @param basePrice  weapon base price
     * @param damage     damage dealt
     * @param energyCost energy cost to use
     */
    public Cleaver(String name, int width, int height, Rarity rarity,
                   int basePrice, int damage, int energyCost) {
        super(name, width, height, rarity, basePrice, damage, energyCost);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Cleavers gain +1 damage for each adjacent or diagonal cleaver.
     * </p>
     */
    @Override
    public int getAdjacencyDamageBonus(Backpack backpack) {
        return backpack.countAdjacentOfType(this, Cleaver.class);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void use(CombatContext context) {
        var totalDamage = getDamage() + getAdjacencyDamageBonus(context.getHero().getBackpack());
        context.dealDamageToTarget(totalDamage);
    }
}