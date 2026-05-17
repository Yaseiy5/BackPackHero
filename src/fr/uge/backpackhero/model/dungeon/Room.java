package fr.uge.backpackhero.model.dungeon;

import fr.uge.backpackhero.model.enemy.Enemy;
import fr.uge.backpackhero.model.item.Item;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a dungeon room.
 * <p>
 * Each room has a type (corridor, enemy, merchant, etc.) and a position
 * in the dungeon grid. It can contain enemies to fight or treasures to collect.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class Room {

    private final int row;
    private final int col;
    private final List<Enemy> enemies;
    private final List<Item> treasureItems;
    private RoomType type;
    private boolean visited;
    private boolean cleared;

    /**
     * Creates a new room.
     *
     * @param row  row of the room in the grid
     * @param col  column of the room in the grid
     * @param type the room type
     */
    public Room(int row, int col, RoomType type) {
        this.row = row;
        this.col = col;
        this.type = type;
        this.visited = false;
        this.cleared = type == RoomType.CORRIDOR || type == RoomType.START;
        this.enemies = new ArrayList<>();
        this.treasureItems = new ArrayList<>();
    }

    /**
     * Returns the room row.
     *
     * @return the row
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the room column.
     *
     * @return the column
     */
    public int getCol() {
        return col;
    }

    /**
     * Returns the room type.
     *
     * @return the type
     */
    public RoomType getType() {
        return type;
    }

    /**
     * Sets the room type.
     * <p>
     * When changing the room type, the cleared status is recalculated.
     * Only corridors and start rooms are cleared by default.
     * </p>
     *
     * @param type the new type
     */
    public void setType(RoomType type) {
        this.type = type;
        // Recalculate cleared status based on new type
        this.cleared = type == RoomType.CORRIDOR || type == RoomType.START;
    }

    /**
     * Checks if the room has been visited.
     *
     * @return {@code true} if visited
     */
    public boolean isVisited() {
        return visited;
    }

    /**
     * Marks the room as visited.
     */
    public void setVisited() {
        this.visited = true;
    }

    /**
     * Checks if the room has been cleared (enemies defeated, etc.).
     *
     * @return {@code true} if cleared
     */
    public boolean isCleared() {
        return cleared;
    }

    /**
     * Marks the room as cleared.
     */
    public void setCleared() {
        this.cleared = true;
    }

    /**
     * Returns the list of enemies in the room.
     *
     * @return the list of enemies
     */
    public List<Enemy> getEnemies() {
        return enemies;
    }

    /**
     * Adds an enemy to the room.
     *
     * @param enemy the enemy to add
     */
    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    /**
     * Adds multiple enemies to the room.
     *
     * @param newEnemies the enemies to add
     */
    public void addEnemies(List<Enemy> newEnemies) {
        enemies.addAll(newEnemies);
    }

    /**
     * Returns the list of treasures in the room.
     *
     * @return the list of treasure items
     */
    public List<Item> getTreasureItems() {
        return treasureItems;
    }

    /**
     * Adds an item to the room's treasure.
     *
     * @param item the item to add
     */
    public void addTreasureItem(Item item) {
        treasureItems.add(item);
    }

    /**
     * Removes an item from the room's treasure.
     *
     * @param item the item to remove
     */
    public void removeTreasureItem(Item item) {
        treasureItems.remove(item);
    }

    /**
     * Checks if the room can be traversed.
     * <p>
     * A room can be traversed if it has been visited (merchant, healer, treasure...),
     * cleared (combat finished), or if it is a corridor/start.
     * </p>
     *
     * @return {@code true} if the room is passable
     */
    public boolean isPassable() {
        // Visited or cleared rooms are passable
        if (visited || cleared) return true;
        // Corridors and start are always passable
        if (type == RoomType.CORRIDOR || type == RoomType.START) return true;
        // Rooms without enemies are passable (merchant, healer, treasure, exit)
        return type == RoomType.MERCHANT || type == RoomType.HEALER ||
                type == RoomType.TREASURE || type == RoomType.EXIT;
    }

    @Override
    public String toString() {
        return type.getDisplayName() + " (" + row + "," + col + ")";
    }
}