package fr.uge.backpackhero.model;

import fr.uge.backpackhero.model.item.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Hero's backpack containing equipment.
 * <p>
 * The backpack is a dynamic grid where the hero can place equipment.
 * It starts with a base size and can be expanded when the hero levels up.
 * </p>
 * <p>
 * Each item occupies one or more cells according to its shape.
 * An item cannot extend beyond the grid or overlap another item.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class Backpack {

    /**
     * Initial number of rows in the backpack
     */
    public static final int INITIAL_ROWS = 3;

    /**
     * Initial number of columns in the backpack
     */
    public static final int INITIAL_COLS = 5;

    /**
     * Maximum number of rows the backpack can have
     */
    public static final int MAX_ROWS = 6;

    /**
     * Maximum number of columns the backpack can have
     */
    public static final int MAX_COLS = 8;
    /**
     * List of items placed in the backpack with their position
     */
    private final List<PlacedItem> placedItems;
    /**
     * Current number of rows
     */
    private int rows;
    /**
     * Current number of columns
     */
    private int cols;
    /**
     * Grid representing cell occupancy (reference to the occupying item)
     */
    private final Item[][] grid;

    /**
     * Creates a new empty backpack with initial size.
     */
    public Backpack() {
        this.rows = INITIAL_ROWS;
        this.cols = INITIAL_COLS;
        this.grid = new Item[MAX_ROWS][MAX_COLS];
        this.placedItems = new ArrayList<>();
    }

    /**
     * Returns the current number of rows.
     *
     * @return the number of rows
     */
    public int getRows() {
        return rows;
    }

    /**
     * Returns the current number of columns.
     *
     * @return the number of columns
     */
    public int getCols() {
        return cols;
    }

    /**
     * Expands the backpack by adding more slots.
     * <p>
     * Adds slots by alternating between adding a row and adding a column,
     * up to the maximum size.
     * </p>
     *
     * @param slots number of slots to add (approximately, since we add rows/cols)
     * @return the actual number of new cells added
     */
    public int expand(int slots) {
        var addedCells = 0;
        var slotsToAdd = slots;

        while (slotsToAdd > 0) {
            // Prefer adding a column first (adds 'rows' cells)
            if (cols < MAX_COLS && (rows >= MAX_ROWS || cols <= rows)) {
                cols++;
                addedCells += rows;
                slotsToAdd -= rows;
            }
            // Then try adding a row (adds 'cols' cells)
            else if (rows < MAX_ROWS) {
                rows++;
                addedCells += cols;
                slotsToAdd -= cols;
            } else {
                // Cannot expand further
                break;
            }
        }

        return addedCells;
    }

    /**
     * Gets the total capacity of the backpack.
     *
     * @return total number of cells
     */
    public int getCapacity() {
        return rows * cols;
    }

    /**
     * Checks if an item can be placed at the given position.
     * <p>
     * The item can be placed if:
     * <ul>
     *   <li>It does not extend beyond the backpack boundaries</li>
     *   <li>All cells it would occupy are free</li>
     * </ul>
     * </p>
     *
     * @param item the item to place
     * @param row  starting row (top-left corner)
     * @param col  starting column (top-left corner)
     * @return {@code true} if the item can be placed
     */
    public boolean canPlace(Item item, int row, int col) {
        if (item == null) return false;

        var shape = item.getShape();
        var itemHeight = item.getHeight();
        var itemWidth = item.getWidth();

        // Check that the item doesn't exceed backpack bounds
        if (row < 0 || col < 0 || row + itemHeight > rows || col + itemWidth > cols) {
            return false;
        }

        // Check that the cells are free
        for (var i = 0; i < itemHeight; i++) {
            for (var j = 0; j < itemWidth; j++) {
                if (shape[i][j] && grid[row + i][col + j] != null) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * Places an item in the backpack at the given position.
     *
     * @param item the item to place
     * @param row  starting row (top-left corner)
     * @param col  starting column (top-left corner)
     * @return {@code true} if the item was placed successfully
     */
    public boolean place(Item item, int row, int col) {
        if (!canPlace(item, row, col)) {
            return false;
        }

        var shape = item.getShape();
        var itemHeight = item.getHeight();
        var itemWidth = item.getWidth();

        // Place the item in the grid
        for (var i = 0; i < itemHeight; i++) {
            for (var j = 0; j < itemWidth; j++) {
                if (shape[i][j]) {
                    grid[row + i][col + j] = item;
                }
            }
        }

        placedItems.add(new PlacedItem(item, row, col));
        return true;
    }

    /**
     * Removes an item from the backpack.
     * <p>
     * Removes all references to the item in the grid.
     * </p>
     *
     * @param item the item to remove
     * @return {@code true} if the item was removed
     */
    public boolean remove(Item item) {
        var found = placedItems.stream()
                .filter(pi -> pi.item() == item)
                .findFirst();

        if (found.isEmpty()) {
            return false;
        }

        // Traverse the entire grid to remove all references to the item
        // This avoids issues if the item was rotated after placement
        for (var row = 0; row < MAX_ROWS; row++) {
            for (var col = 0; col < MAX_COLS; col++) {
                if (grid[row][col] == item) {
                    grid[row][col] = null;
                }
            }
        }

        placedItems.remove(found.get());
        return true;
    }

    /**
     * Moves an item to a new position in the backpack.
     * <p>
     * Temporarily removes the item then tries to place it at the new position.
     * If placement fails, the item is restored to its original position.
     * </p>
     *
     * @param item   the item to move
     * @param newRow new row position
     * @param newCol new column position
     * @return {@code true} if the move was successful
     */
    public boolean moveItem(Item item, int newRow, int newCol) {
        // Find current position
        var found = placedItems.stream()
                .filter(pi -> pi.item() == item)
                .findFirst();

        if (found.isEmpty()) {
            return false;
        }

        var oldRow = found.get().row();
        var oldCol = found.get().col();

        // Remove from current position
        remove(item);

        // Try to place at new position
        if (place(item, newRow, newCol)) {
            return true;
        }

        // Restore to original position if placement failed
        place(item, oldRow, oldCol);
        return false;
    }

    /**
     * Gets the position of an item in the backpack.
     *
     * @param item the item to find
     * @return the PlacedItem record, or null if not found
     */
    public PlacedItem getItemPosition(Item item) {
        return placedItems.stream()
                .filter(pi -> pi.item() == item)
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets the item at a given position.
     *
     * @param row row
     * @param col column
     * @return the item at this position, or {@code null} if empty
     */
    public Item getItemAt(int row, int col) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            return null;
        }
        return grid[row][col];
    }

    /**
     * Checks if a cell is free.
     *
     * @param row row
     * @param col column
     * @return {@code true} if the cell is free
     */
    public boolean isFree(int row, int col) {
        return getItemAt(row, col) == null;
    }

    /**
     * Returns the list of all placed items with their position.
     *
     * @return copy of the placed items list
     */
    public List<PlacedItem> getPlacedItems() {
        return new ArrayList<>(placedItems);
    }

    /**
     * Returns all items in the backpack.
     *
     * @return list of items
     */
    public List<Item> getAllItems() {
        return placedItems.stream().map(PlacedItem::item).toList();
    }

    /**
     * Finds the position of an item in the backpack.
     *
     * @param item the item to find
     * @return the position (PlacedItem) or {@code Optional.empty()} if not found
     */
    public Optional<PlacedItem> findItem(Item item) {
        return placedItems.stream()
                .filter(pi -> pi.item() == item)
                .findFirst();
    }

    /**
     * Returns a copy of the backpack grid.
     *
     * @return copy of the grid
     */
    public Item[][] getGrid() {
        var copy = new Item[rows][cols];
        for (var i = 0; i < rows; i++) {
            System.arraycopy(grid[i], 0, copy[i], 0, cols);
        }
        return copy;
    }

    /**
     * Counts the number of free cells in the backpack.
     *
     * @return number of free cells
     */
    public int getFreeSpaceCount() {
        var count = 0;
        for (var i = 0; i < rows; i++) {
            for (var j = 0; j < cols; j++) {
                if (grid[i][j] == null) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Clears the entire backpack.
     */
    public void clear() {
        for (var i = 0; i < MAX_ROWS; i++) {
            for (var j = 0; j < MAX_COLS; j++) {
                grid[i][j] = null;
            }
        }
        placedItems.clear();
    }

    /**
     * Gets all items adjacent to the given item.
     * <p>
     * Adjacent items are those that share at least one edge (not diagonal)
     * with any cell occupied by the given item.
     * </p>
     *
     * @param item the item to find neighbors for
     * @return list of adjacent items (without duplicates)
     */
    public List<Item> getAdjacentItems(Item item) {
        var adjacent = new ArrayList<Item>();
        var placed = findItem(item);

        if (placed.isEmpty()) {
            return adjacent;
        }

        var pi = placed.get();
        var shape = item.getShape();
        var itemHeight = item.getHeight();
        var itemWidth = item.getWidth();

        // Check all cells around the item
        for (var i = 0; i < itemHeight; i++) {
            for (var j = 0; j < itemWidth; j++) {
                if (!shape[i][j]) continue;

                var cellRow = pi.row() + i;
                var cellCol = pi.col() + j;

                // Check 4 directions (up, down, left, right)
                int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
                for (int[] dir : directions) {
                    var newRow = cellRow + dir[0];
                    var newCol = cellCol + dir[1];

                    if (newRow >= 0 && newRow < rows && newCol >= 0 && newCol < cols) {
                        var neighbor = grid[newRow][newCol];
                        if (neighbor != null && neighbor != item && !adjacent.contains(neighbor)) {
                            adjacent.add(neighbor);
                        }
                    }
                }
            }
        }

        return adjacent;
    }

    // ========== ADJACENCY SYSTEM ==========

    /**
     * Checks if two items are adjacent in the backpack.
     *
     * @param item1 first item
     * @param item2 second item
     * @return {@code true} if the items share at least one edge
     */
    public boolean areAdjacent(Item item1, Item item2) {
        return getAdjacentItems(item1).contains(item2);
    }

    /**
     * Counts how many items of a specific type are adjacent to the given item.
     *
     * @param item the item to check
     * @param type the class of items to count
     * @return number of adjacent items of the specified type
     */
    public int countAdjacentOfType(Item item, Class<? extends Item> type) {
        return (int) getAdjacentItems(item).stream()
                .filter(type::isInstance)
                .count();
    }

    /**
     * Record representing an item placed in the backpack with its position.
     *
     * @param item the placed item
     * @param row  row position (top-left corner)
     * @param col  column position (top-left corner)
     */
    public record PlacedItem(Item item, int row, int col) {
    }
}