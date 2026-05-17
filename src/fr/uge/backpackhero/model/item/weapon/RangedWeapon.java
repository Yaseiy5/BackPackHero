package fr.uge.backpackhero.model.item.weapon;

import fr.uge.backpackhero.model.combat.CombatContext;

/**
 * Ranged weapon (dart, bow, etc.).
 * <p>
 * Ranged weapons allow attacking enemies from a distance. Some may require
 * ammunition (not implemented in Phase 1).
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class RangedWeapon extends Weapon {

    /**
     * Creates a ranged weapon.
     *
     * @param name       weapon name
     * @param width      weapon width
     * @param height     weapon height
     * @param rarity     weapon rarity
     * @param basePrice  weapon base price
     * @param damage     damage dealt by the weapon
     * @param energyCost energy cost to use the weapon
     */
    public RangedWeapon(String name, int width, int height, Rarity rarity,
                        int basePrice, int damage, int energyCost) {
        super(name, width, height, rarity, basePrice, damage, energyCost);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Applies the weapon's damage to the currently targeted enemy.
     * </p>
     */
    @Override
    public void use(CombatContext context) {
        context.dealDamageToTarget(getDamage());
    }
}