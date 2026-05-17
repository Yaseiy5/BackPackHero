package fr.uge.backpackhero.model.item;

import fr.uge.backpackhero.model.combat.CombatContext;

/**
 * Interface representing an item usable in combat.
 * <p>
 * Usable items can be activated by the hero during their combat turn,
 * at the cost of energy and/or mana.
 * </p>
 * <p>
 * This interface is part of the <b>Strategy Pattern</b> allowing different
 * usage behaviors for items.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public interface Usable {

    /**
     * Returns the energy cost to use this item.
     *
     * @return the energy cost (0 or more)
     */
    int getEnergyCost();

    /**
     * Returns the mana cost to use this item.
     * <p>
     * By default returns 0 (no mana cost).
     * </p>
     *
     * @return mana cost (0 or more)
     */
    default int getManaCost() {
        return 0;
    }

    /**
     * Returns the maximum number of uses per turn.
     * <p>
     * A value of 0 means unlimited uses.
     * </p>
     *
     * @return the max number of uses per turn (0 = unlimited)
     */
    default int getMaxUsesPerTurn() {
        return 0;
    }

    /**
     * Indicates if this item requires a target to be used.
     * <p>
     * Weapons require a target (an enemy), while energy or health stones
     * can be used directly.
     * </p>
     *
     * @return {@code true} if a target is required, {@code false} otherwise
     */
    default boolean needsTarget() {
        return true;
    }

    /**
     * Uses the item within the given combat context.
     * <p>
     * This method applies the item's effects (damage, healing, protection, etc.)
     * according to the current combat context.
     * </p>
     *
     * @param context the current combat context
     */
    void use(CombatContext context);

    /**
     * Resets the item at the start of a new turn.
     * <p>
     * This method is called automatically at the beginning of each
     * hero's turn to reset usage counters.
     * </p>
     */
    default void resetForNewTurn() {
    }

    /**
     * Resets the item at the start of a new combat.
     * <p>
     * This method is called automatically at the beginning of each combat to
     * fully reset the item state.
     * </p>
     */
    default void resetForNewCombat() {
    }
}