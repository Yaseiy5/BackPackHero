package fr.uge.backpackhero.model.item.magic;

import fr.uge.backpackhero.model.combat.CombatContext;
import fr.uge.backpackhero.model.item.Item;
import fr.uge.backpackhero.model.item.Usable;

/**
 * Magic item that uses mana.
 * <p>
 * Magic items are powerful equipment that consume mana instead of (or in
 * addition to) energy. They can have various effects: damage, healing or protection.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class MagicItem extends Item implements Usable {

    private final int manaCost;
    private final int energyCost;
    private final int damage;
    private final int healing;
    private final int protection;

    /**
     * Creates a magic item.
     *
     * @param name       item name
     * @param width      item width
     * @param height     item height
     * @param rarity     item rarity
     * @param basePrice  item base price
     * @param manaCost   mana cost to use the item
     * @param energyCost energy cost to use the item
     * @param damage     damage dealt to the targeted enemy
     * @param healing    health restored to the hero
     * @param protection protection points added to the hero
     */
    public MagicItem(String name, int width, int height, Rarity rarity,
                     int basePrice, int manaCost, int energyCost,
                     int damage, int healing, int protection) {
        super(name, width, height, rarity, basePrice);
        this.manaCost = manaCost;
        this.energyCost = energyCost;
        this.damage = damage;
        this.healing = healing;
        this.protection = protection;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getManaCost() {
        return manaCost;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getEnergyCost() {
        return energyCost;
    }

    /**
     * Returns the damage dealt by this magic item.
     *
     * @return damage (0 if the item does not deal damage)
     */
    public int getDamage() {
        return damage;
    }

    /**
     * Returns the healing provided by this magic item.
     *
     * @return healing (0 if the item does not heal)
     */
    public int getHealing() {
        return healing;
    }

    /**
     * Returns the protection points granted by this magic item.
     *
     * @return protection (0 if the item does not provide protection)
     */
    public int getProtection() {
        return protection;
    }

    /**
     * {@inheritDoc}
     *
     * @return always {@code true} for a magic item
     */
    @Override
    public boolean canBeUsed() {
        return true;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Applies all effects of the magic item: damage, healing and protection.
     * </p>
     */
    @Override
    public void use(CombatContext context) {
        if (damage > 0) {
            context.dealDamageToTarget(damage);
        }
        if (healing > 0) {
            context.healHero(healing);
        }
        if (protection > 0) {
            context.addHeroProtection(protection);
        }
    }
}