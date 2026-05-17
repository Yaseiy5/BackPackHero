package fr.uge.backpackhero.model.dungeon;

/**
 * Enumeration of dungeon room types.
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public enum RoomType {

    /**
     * Empty corridor, nothing special
     */
    CORRIDOR("Corridor"),

    /**
     * Room with enemies to fight
     */
    ENEMY("Enemies"),

    /**
     * Room with a merchant
     */
    MERCHANT("Merchant"),

    /**
     * Room with a healer
     */
    HEALER("Healer"),

    /**
     * Room with a treasure
     */
    TREASURE("Treasure"),

    /**
     * Exit door to the next floor
     */
    EXIT("Exit"),

    /**
     * Starting room
     */
    START("Start");

    private final String displayName;

    /**
     * Room type constructor.
     *
     * @param displayName display name of the type
     */
    RoomType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the display name of the room type.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }
}