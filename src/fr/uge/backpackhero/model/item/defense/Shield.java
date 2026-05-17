package fr.uge.backpackhero.model.item.defense;

import fr.uge.backpackhero.model.Backpack;
import fr.uge.backpackhero.model.combat.CombatContext;
import fr.uge.backpackhero.model.item.AdjacencyBonus;
import fr.uge.backpackhero.model.item.Item;
import fr.uge.backpackhero.model.item.Usable;

/**
 * Shield that increases the hero's protection.
 * <p>
 * The shield is an active equipment: the hero must use it to gain its protection.
 * The granted protection lasts until the end of the enemies' turn.
 * Shields gain +3 protection for each adjacent armor piece.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class Shield extends Item implements Usable, AdjacencyBonus {

    /**
     * Protection bonus per adjacent armor
     */
    private static final int PROTECTION_PER_ADJACENT_ARMOR = 2;

    private final int protection;
    private final int energyCost;

    /**
     * Creates a shield.
     *
     * @param name       shield name
     * @param width      shield width
     * @param height     shield height
     * @param rarity     shield rarity
     * @param basePrice  shield base price
     * @param protection protection points granted when used
     * @param energyCost energy cost to use the shield
     */
    public Shield(String name, int width, int height, Rarity rarity,
                  int basePrice, int protection, int energyCost) {
        super(name, width, height, rarity, basePrice);
        this.protection = protection;
        this.energyCost = energyCost;
    }

    /**
     * Returns the protection points granted by the shield.
     *
     * @return protection points
     */
    public int getProtection() {
        return protection;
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
     * @return always {@code true} for a shield
     */
    @Override
    public boolean canBeUsed() {
        return true;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Shields gain +3 protection for each adjacent armor.
     * </p>
     */
    @Override
    public int getAdjacencyProtectionBonus(Backpack backpack) {
        var adjacentArmor = backpack.countAdjacentOfType(this, Armor.class);
        return adjacentArmor * PROTECTION_PER_ADJACENT_ARMOR;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Adds the shield's protection points (including adjacency bonus) to the hero.
     * </p>
     */
    @Override
    public void use(CombatContext context) {
        var totalProtection = protection + getAdjacencyProtectionBonus(context.getHero().getBackpack());
        context.addHeroProtection(totalProtection);
    }
}