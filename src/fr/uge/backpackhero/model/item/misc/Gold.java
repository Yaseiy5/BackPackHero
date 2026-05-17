package fr.uge.backpackhero.model.item.misc;

import fr.uge.backpackhero.model.item.Item;

/**
 * The hero's gold.
 * <p>
 * Gold is the game's currency. A single `Gold` object can contain multiple
 * coins. Gold occupies one backpack slot.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class Gold extends Item {

    private int amount;

    /**
     * Creates a gold pouch with the specified amount.
     *
     * @param amount initial gold amount (minimum 0)
     */
    public Gold(int amount) {
        super("Gold", 1, 1, Rarity.COMMON, 0);
        this.amount = Math.max(0, amount);
    }

    /**
     * Returns the current gold amount.
     *
     * @return the gold amount
     */
    public int getAmount() {
        return amount;
    }

    /**
     * Adds gold to the pouch.
     *
     * @param toAdd amount to add (ignored if non-positive)
     */
    public void add(int toAdd) {
        if (toAdd > 0) {
            this.amount += toAdd;
        }
    }

    /**
     * Removes gold from the pouch.
     *
     * @param toRemove amount to remove
     * @return {@code true} if removal succeeded, {@code false} if insufficient funds
     */
    public boolean remove(int toRemove) {
        if (toRemove > 0 && this.amount >= toRemove) {
            this.amount -= toRemove;
            return true;
        }
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * @return always {@code false} because gold is not usable in combat
     */
    @Override
    public boolean canBeUsed() {
        return false;
    }

    @Override
    public String toString() {
        return amount + " Gold";
    }
}