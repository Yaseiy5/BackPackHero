package fr.uge.backpackhero.model.item;

/**
 * Interface representing a consumable item.
 * <p>
 * Consumable items are destroyed after their first use
 * (e.g. food, single-use potions).
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public interface Consumable {

    /**
     * Checks if the item has been consumed.
     *
     * @return {@code true} if the item has been consumed and should be removed from the bag
     */
    boolean isConsumed();

    /**
     * Marks the item as consumed.
     * <p>
     * After this call, {@link #isConsumed()} will return {@code true}.
     * </p>
     */
    void consume();
}