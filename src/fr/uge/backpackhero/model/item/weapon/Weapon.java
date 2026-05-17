package fr.uge.backpackhero.model.item.weapon;

import fr.uge.backpackhero.model.item.Item;
import fr.uge.backpackhero.model.item.Usable;

/**
 * Abstract class representing a weapon.
 * <p>
 * Weapons allow the hero to deal damage to enemies during combat.
 * Each use costs energy.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public abstract class Weapon extends Item implements Usable {

    private final int damage;
    private final int energyCost;

    /**
     * Weapon constructor.
     *
     * @param name       weapon name
     * @param width      weapon width
     * @param height     weapon height
     * @param rarity     weapon rarity
     * @param basePrice  weapon base price
     * @param damage     damage dealt by the weapon
     * @param energyCost energy cost to use the weapon
     */
    protected Weapon(String name, int width, int height, Rarity rarity,
                     int basePrice, int damage, int energyCost) {
        super(name, width, height, rarity, basePrice);
        this.damage = damage;
        this.energyCost = energyCost;
    }

    /**
     * Returns the damage dealt by the weapon.
     *
     * @return weapon damage
     */
    public int getDamage() {
        return damage;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getEnergyCost() {
        return energyCost;
    }

    /**
     * {@inheritDoc}
     *
     * @return always {@code true} for a weapon
     */
    @Override
    public boolean canBeUsed() {
        return true;
    }
}