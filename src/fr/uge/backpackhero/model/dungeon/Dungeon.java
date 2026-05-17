package fr.uge.backpackhero.model.dungeon;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the game's dungeon.
 * <p>
 * The dungeon is composed of multiple floors the hero must traverse
 * to escape. For Phase 1 the dungeon contains three floors.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class Dungeon {

    /**
     * Total number of floors in the dungeon
     */
    public static final int TOTAL_FLOORS = 3;

    private final List<Floor> floors;
    private int currentFloorIndex;

    /**
     * Creates a new dungeon and generates all floors.
     */
    public Dungeon() {
        this.floors = new ArrayList<>();
        this.currentFloorIndex = 0;
        // generate all floors
        for (var i = 1; i <= TOTAL_FLOORS; i++) {
            floors.add(new Floor(i));
        }
    }

    /**
     * Returns the current floor.
     *
     * @return the active floor
     */
    public Floor getCurrentFloor() {
        return floors.get(currentFloorIndex);
    }

    /**
     * Returns the current floor number (1-based).
     *
     * @return the floor number (1..3)
     */
    public int getCurrentFloorNumber() {
        return currentFloorIndex + 1;
    }

    /**
     * Returns a floor by its 1-based number.
     *
     * @param floorNumber the floor number (1-based)
     * @return the corresponding floor or null if out of range
     */
    public Floor getFloor(int floorNumber) {
        if (floorNumber < 1 || floorNumber > floors.size()) {
            return null;
        }
        return floors.get(floorNumber - 1);
    }

    /**
     * Move to the next floor.
     *
     * @return {@code true} if moved to next floor, {@code false} if already on last floor
     */
    public boolean goToNextFloor() {
        if (currentFloorIndex < floors.size() - 1) {
            currentFloorIndex++;
            return true;
        }
        return false;
    }

    /**
     * Checks if the hero is on the last floor.
     *
     * @return {@code true} if on the last floor
     */
    public boolean isLastFloor() {
        return currentFloorIndex == floors.size() - 1;
    }

    /**
     * Checks whether the dungeon is completed.
     * <p>
     * The dungeon is completed when the hero reached the exit on the last floor.
     * </p>
     *
     * @return {@code true} if the dungeon is finished
     */
    public boolean isCompleted() {
        if (!isLastFloor()) {
            return false;
        }

        var currentRoom = getCurrentFloor().getCurrentRoom();
        return currentRoom != null && currentRoom.getType() == RoomType.EXIT;
    }

    /**
     * Returns the total number of floors in the dungeon.
     *
     * @return total floors
     */
    public int getTotalFloors() {
        return floors.size();
    }
}