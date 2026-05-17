package fr.uge.backpackhero.model.item.weapon;

import fr.uge.backpackhero.model.Backpack;
import fr.uge.backpackhero.model.combat.CombatContext;
import fr.uge.backpackhero.model.item.AdjacencyBonus;

/**
 * Melee weapon (sword, dagger, club, etc.).
 * <p>
 * Melee weapons deal damage to a targeted enemy in close combat.
 * They gain +2 damage for each adjacent weapon in the backpack.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class MeleeWeapon extends Weapon implements AdjacencyBonus {

    /**
     * Damage bonus per adjacent weapon
     */
    private static final int DAMAGE_PER_ADJACENT_WEAPON = 1;

    /**
     * Creates a melee weapon.
     *
     * @param name       weapon name
     * @param width      weapon width
     * @param height     weapon height
     * @param rarity     weapon rarity
     * @param basePrice  weapon base price
     * @param damage     damage dealt by the weapon
     * @param energyCost energy cost to use the weapon
     */
    public MeleeWeapon(String name, int width, int height, Rarity rarity,
                       int basePrice, int damage, int energyCost) {
        super(name, width, height, rarity, basePrice, damage, energyCost);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Melee weapons gain +2 damage for each adjacent weapon.
     * </p>
     */
    @Override
    public int getAdjacencyDamageBonus(Backpack backpack) {
        var adjacentWeapons = backpack.countAdjacentOfType(this, Weapon.class);
        return adjacentWeapons * DAMAGE_PER_ADJACENT_WEAPON;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Applies the weapon's damage (including adjacency bonus) to the currently targeted enemy.
     * </p>
     */
    @Override
    public void use(CombatContext context) {
        var totalDamage = getDamage() + getAdjacencyDamageBonus(context.getHero().getBackpack());
        context.dealDamageToTarget(totalDamage);
    }
}