package fr.uge.backpackhero.model.enemy;

/**
 * Enumeration of possible enemy actions.
 * <p>
 * This enum is part of the <b>Strategy Pattern</b> used to define
 * enemy behaviors.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public enum EnemyAction {

    /**
     * The enemy attacks the hero
     */
    ATTACK("Attack"),

    /**
     * The enemy defends
     */
    DEFEND("Defend");

    private final String displayName;

    /**
     * Action constructor.
     *
     * @param displayName display name of the action
     */
    EnemyAction(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the display name of the action.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }
}