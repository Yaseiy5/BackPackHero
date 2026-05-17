package fr.uge.backpackhero.model.item.magic;

import fr.uge.backpackhero.model.item.Item;

/**
 * Mana stone that provides mana to the hero.
 * <p>
 * Mana stones are passive items that increase the hero's mana pool
 * at the start of each combat. Each stone automatically recharges between fights.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class ManaStone extends Item {

    private final int manaProvided;
    private boolean used;

    /**
     * Creates a mana stone.
     *
     * @param name         stone name
     * @param rarity       stone rarity
     * @param basePrice    base price of the stone
     * @param manaProvided amount of mana provided by the stone
     */
    public ManaStone(String name, Rarity rarity, int basePrice, int manaProvided) {
        super(name, 1, 1, rarity, basePrice);
        this.manaProvided = manaProvided;
        this.used = false;
    }

    /**
     * Returns the amount of mana provided by this stone.
     *
     * @return mana provided
     */
    public int getManaProvided() {
        return manaProvided;
    }

    /**
     * Checks if this stone's mana has been used this combat.
     *
     * @return {@code true} if the mana has been used
     */
    public boolean isUsed() {
        return used;
    }

    /**
     * Marks this stone's mana as used for this combat.
     */
    public void useMana() {
        this.used = true;
    }

    /**
     * Recharges the stone for a new combat.
     */
    public void recharge() {
        this.used = false;
    }

    /**
     * {@inheritDoc}
     *
     * @return always {@code false} because the mana stone is passive
     */
    @Override
    public boolean canBeUsed() {
        return false;
    }
}