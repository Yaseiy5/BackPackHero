package fr.uge.backpackhero.model.combat;

/**
 * Enumeration of possible combat states.
 * <p>
 * Used with the <b>State Pattern</b> to manage transitions
 * between the different phases of a combat.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public enum CombatState {

    /**
     * Combat has not started yet
     */
    NOT_STARTED,

    /**
     * It's the hero's turn
     */
    HERO_TURN,

    /**
     * It's the enemies' turn
     */
    ENEMY_TURN,

    /**
     * Combat finished: the hero won
     */
    VICTORY,

    /**
     * Combat finished: the hero lost
     */
    DEFEAT
}