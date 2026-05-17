package fr.uge.backpackhero.model.item.defense;

import fr.uge.backpackhero.model.item.Item;

/**
 * Armor worn by the hero.
 * <p>
 * Armor provides passive protection at the start of each turn.
 * Unlike a shield, armor does not need to be activated.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class Armor extends Item {

    private final int passiveProtection;

    /**
     * Creates an armor item.
     *
     * @param name              armor name
     * @param width             armor width
     * @param height            armor height
     * @param rarity            armor rarity
     * @param basePrice         armor base price
     * @param passiveProtection passive protection provided at the start of each turn
     */
    public Armor(String name, int width, int height, Rarity rarity,
                 int basePrice, int passiveProtection) {
        super(name, width, height, rarity, basePrice);
        this.passiveProtection = passiveProtection;
    }

    /**
     * Returns the passive protection provided by the armor.
     *
     * @return passive protection points
     */
    public int getPassiveProtection() {
        return passiveProtection;
    }

    /**
     * {@inheritDoc}
     *
     * @return always {@code false} because armor is passive
     */
    @Override
    public boolean canBeUsed() {
        return false;
    }
}