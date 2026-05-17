package fr.uge.backpackhero.model.combat;

/**
 * Enumeration of status effects that can be applied during combat.
 * <p>
 * Status effects modify the behavior of heroes and enemies, providing
 * tactical depth to combat encounters. All status effect stacks decrease by 1 every turn.
 * X = the number of stacks.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public enum StatusEffect {

    /**
     * Haste - Increases amount of block given by any item by X.
     */
    HASTE("Haste", "Increases block given by items by X", true),

    /**
     * Rage - Increases damage dealt by weapons by X.
     */
    RAGE("Rage", "Increases weapon damage by X", true),

    /**
     * Slow - Decreases the amount of block given by any item by X.
     */
    SLOW("Slow", "Decreases block given by items by X", false),

    /**
     * Weak - Decreases the damage dealt by weapons by X.
     */
    WEAK("Weak", "Decreases weapon damage by X", false),

    /**
     * Poison - Deals X damage at the end of turn. This damage ignores block and dodge.
     */
    POISON("Poison", "Deals X damage at end of turn (ignores block and dodge)", false),

    /**
     * Burn - Deals X damage at the start of turn.
     */
    BURN("Burn", "Deals X damage at start of turn", false),

    /**
     * Dodge - Can prevent damage taken up to X times.
     */
    DODGE("Dodge", "Can prevent damage up to X times", true),

    /**
     * Regen - Heals X health points at the beginning of turn.
     */
    REGEN("Regen", "Heals X HP at start of turn", true),

    /**
     * Tough Hide - Decreases projectile damage taken by 50%.
     */
    TOUGH_HIDE("Tough Hide", "Decreases projectile damage taken by 50%", true);

    private final String name;
    private final String description;
    private final boolean isBuff;

    /**
     * Creates a new status effect type.
     *
     * @param name        display name
     * @param description effect description
     * @param isBuff      whether this is a positive effect
     */
    StatusEffect(String name, String description, boolean isBuff) {
        this.name = name;
        this.description = description;
        this.isBuff = isBuff;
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
     * Checks if this is a positive (buff) effect.
     *
     * @return {@code true} if this is a buff
     */
    public boolean isBuff() {
        return isBuff;
    }

    /**
     * Checks if this is a negative (debuff) effect.
     *
     * @return {@code true} if this is a debuff
     */
    public boolean isDebuff() {
        return !isBuff;
    }
}