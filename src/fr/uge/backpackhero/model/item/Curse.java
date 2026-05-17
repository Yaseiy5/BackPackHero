package fr.uge.backpackhero.model.item;

/**
 * Enumeration of curses that can affect items.
 * <p>
 * Cursed items provide drawbacks alongside their normal effects,
 * creating risk-reward gameplay decisions.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public enum Curse {

    /**
     * Fragile - Item has reduced durability and breaks faster.
     */
    FRAGILE("Fragile", "Item breaks 50% faster", -1),

    /**
     * Heavy - Item costs 1 additional energy to use.
     */
    HEAVY("Heavy", "+1 energy cost to use", 0),

    /**
     * Draining - Using the item damages the hero.
     */
    DRAINING("Draining", "Takes 2 damage when used", 0),

    /**
     * Unstable - Item has a chance to fail when used.
     */
    UNSTABLE("Unstable", "25% chance to fail", 0),

    /**
     * Sticky - Item cannot be sold or dropped.
     */
    STICKY("Sticky", "Cannot be removed from backpack", 0),

    /**
     * Hungry - Reduces hero's max energy by 1 while in backpack.
     */
    HUNGRY("Hungry", "-1 max energy while equipped", -1),

    /**
     * Corrupting - Applies poison to the hero at combat start.
     */
    CORRUPTING("Corrupting", "Applies 2 poison at combat start", 0);

    private final String name;
    private final String description;
    private final int statModifier;

    /**
     * Creates a new curse type.
     *
     * @param name         display name
     * @param description  curse description
     * @param statModifier general stat modifier
     */
    Curse(String name, String description, int statModifier) {
        this.name = name;
        this.description = description;
        this.statModifier = statModifier;
    }

    /**
     * Returns the display name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the description.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the stat modifier associated with this curse.
     *
     * @return the stat modifier
     */
    public int getStatModifier() {
        return statModifier;
    }
}