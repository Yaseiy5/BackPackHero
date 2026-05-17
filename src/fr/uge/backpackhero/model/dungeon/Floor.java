package fr.uge.backpackhero.model.dungeon;

import fr.uge.backpackhero.model.enemy.EnemyFactory;
import fr.uge.backpackhero.model.item.DungeonItemPool;

import java.util.*;

/**
 * Represents one floor of the dungeon.
 * <p>
 * Each floor is a 5 rows × 11 columns grid containing
 * different types of rooms. The floor is generated randomly
 * with required room types: 3 enemies, 1 merchant, 1 healer, 2 treasures, exit.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class Floor {

    /**
     * Number of rows in the floor
     */
    public static final int ROWS = 5;

    /**
     * Number of columns in the floor
     */
    public static final int COLS = 11;

    private static final Random RANDOM = new Random();

    private final int floorNumber;
    private final Room[][] rooms;
    private Room currentRoom;

    /**
     * Creates a new floor.
     *
     * @param floorNumber the floor number (1, 2 or 3)
     */
    public Floor(int floorNumber) {
        this.floorNumber = floorNumber;
        this.rooms = new Room[ROWS][COLS];
        generateFloor();
    }

    /**
     * Returns the floor number.
     *
     * @return the floor number
     */
    public int getFloorNumber() {
        return floorNumber;
    }

    /**
     * Returns the room at the given position.
     *
     * @param row row
     * @param col column
     * @return the room, or {@code null} if out of bounds
     */
    public Room getRoom(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return null;
        }
        return rooms[row][col];
    }

    /**
     * Returns the hero's current room.
     *
     * @return the current room
     */
    public Room getCurrentRoom() {
        return currentRoom;
    }

    /**
     * Moves the hero to a specified room.
     *
     * @param room the destination room
     */
    public void setCurrentRoom(Room room) {
        if (room != null) {
            this.currentRoom = room;
            room.setVisited();
        }
    }

    /**
     * Generates the floor layout dynamically.
     * <p>
     * Each floor contains:
     * - 3 enemy rooms
     * - 1 merchant room
     * - 1 healer room
     * - 2 treasure rooms
     * - Multiple corridors
     * - 1 exit
     * </p>
     */
    private void generateFloor() {
        // Initialize all rooms as null (no room)
        for (var row = 0; row < ROWS; row++) {
            for (var col = 0; col < COLS; col++) {
                rooms[row][col] = null;
            }
        }

        // Generate a random main path
        generateRandomFloor();
    }

    /**
     * Generates a random floor layout with all required room types.
     * <p>
     * Uses a randomized approach that guarantees all rooms are connected.
     * </p>
     */
    private void generateRandomFloor() {
        // Start position: left side, random row
        var startRow = RANDOM.nextInt(ROWS);
        rooms[startRow][0] = new Room(startRow, 0, RoomType.START);
        currentRoom = rooms[startRow][0];
        currentRoom.setVisited();

        // Create a main path from left to right
        var mainPath = generateMainPath(startRow);

        // Add random branches for more variety
        addRandomBranches(mainPath);

        // Place special rooms along the path
        placeSpecialRooms(mainPath);

        // Ensure all rooms are connected
        ensureFullConnectivity();

        // Populate treasure rooms with items
        populateTreasureRooms();
    }

    /**
     * Adds random branches off the main path for more variety.
     *
     * @param mainPath the main path positions
     */
    private void addRandomBranches(List<int[]> mainPath) {
        // Add 2-4 random branch corridors
        var branchCount = 2 + RANDOM.nextInt(3);
        var shuffledPath = new ArrayList<int[]>(mainPath);
        Collections.shuffle(shuffledPath, RANDOM);

        for (var i = 0; i < branchCount && i < shuffledPath.size(); i++) {
            var pos = shuffledPath.get(i);
            int[] directions = {-1, 1};

            for (var dir : directions) {
                var branchRow = pos[0] + dir;
                if (branchRow >= 0 && branchRow < ROWS && rooms[branchRow][pos[1]] == null) {
                    rooms[branchRow][pos[1]] = new Room(branchRow, pos[1], RoomType.CORRIDOR);

                    // Sometimes extend the branch further
                    if (RANDOM.nextDouble() < 0.3) {
                        var extendRow = branchRow + dir;
                        if (extendRow >= 0 && extendRow < ROWS && rooms[extendRow][pos[1]] == null) {
                            rooms[extendRow][pos[1]] = new Room(extendRow, pos[1], RoomType.CORRIDOR);
                        }
                    }
                    break;
                }
            }
        }
    }

    /**
     * Ensures all rooms on the floor are connected using Union-Find.
     * <p>
     * If any room is disconnected, corridors are added to connect it.
     * </p>
     */
    private void ensureFullConnectivity() {
        var allRooms = getAllRooms();
        if (allRooms.isEmpty()) return;

        // Use a simple flood fill from start to find connected rooms
        var connected = new HashSet<Room>();
        var queue = new LinkedList<Room>();
        queue.add(currentRoom);
        connected.add(currentRoom);

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        while (!queue.isEmpty()) {
            Room current = queue.poll();

            for (var dir : directions) {
            		var newRow = current.getRow() + dir[0];
            		var newCol = current.getCol() + dir[1];
            		var neighbor = getRoom(newRow, newCol);

                if (neighbor != null && !connected.contains(neighbor)) {
                    connected.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        // Find any disconnected rooms and connect them
        for (var room : allRooms) {
            if (!connected.contains(room)) {
                connectRoomToSet(room, connected);
            }
        }
    }

    /**
     * Connects a disconnected room to the connected set by adding corridors.
     *
     * @param room      the disconnected room
     * @param connected set of already connected rooms
     */
    private void connectRoomToSet(Room room, Set<Room> connected) {
        // Find the nearest connected room and create a path
        Room nearest = null;
        var minDistance = Integer.MAX_VALUE;

        for (var connectedRoom : connected) {
        		var dist = Math.abs(room.getRow() - connectedRoom.getRow())
                    + Math.abs(room.getCol() - connectedRoom.getCol());
            if (dist < minDistance) {
                minDistance = dist;
                nearest = connectedRoom;
            }
        }

        if (nearest == null) return;

        // Create a path from room to nearest
        var currentRow = room.getRow();
        var currentCol = room.getCol();
        var targetRow = nearest.getRow();
        var targetCol = nearest.getCol();

        // Move horizontally first, then vertically
        while (currentCol != targetCol) {
            currentCol += (targetCol > currentCol) ? 1 : -1;
            if (rooms[currentRow][currentCol] == null) {
                rooms[currentRow][currentCol] = new Room(currentRow, currentCol, RoomType.CORRIDOR);
            }
            connected.add(rooms[currentRow][currentCol]);
        }

        while (currentRow != targetRow) {
            currentRow += (targetRow > currentRow) ? 1 : -1;
            if (rooms[currentRow][currentCol] == null) {
                rooms[currentRow][currentCol] = new Room(currentRow, currentCol, RoomType.CORRIDOR);
            }
            connected.add(rooms[currentRow][currentCol]);
        }

        connected.add(room);
    }

    /**
     * Generates the main path from start to exit.
     *
     * @param startRow starting row
     * @return list of positions [row, col] along the path
     */
    private List<int[]> generateMainPath(int startRow) {
        var path = new ArrayList<int[]>();
        path.add(new int[]{startRow, 0});

        var currentRow = startRow;

        // Create path columns 1 to 9 (exit at 10)
        for (var col = 1; col < COLS - 1; col++) {
            // Sometimes change row for variety
            if (RANDOM.nextDouble() < 0.3 && col < COLS - 2) {
                var direction = RANDOM.nextBoolean() ? 1 : -1;
                var newRow = currentRow + direction;
                if (newRow >= 0 && newRow < ROWS) {
                    // Create a connector room at current position
                    if (rooms[currentRow][col] == null) {
                        rooms[currentRow][col] = new Room(currentRow, col, RoomType.CORRIDOR);
                        path.add(new int[]{currentRow, col});
                    }
                    currentRow = newRow;
                }
            }

            if (rooms[currentRow][col] == null) {
                rooms[currentRow][col] = new Room(currentRow, col, RoomType.CORRIDOR);
                path.add(new int[]{currentRow, col});
            }
        }

        // Exit at the rightmost column
        rooms[currentRow][COLS - 1] = new Room(currentRow, COLS - 1, RoomType.EXIT);
        path.add(new int[]{currentRow, COLS - 1});

        return path;
    }

    /**
     * Places special rooms (enemies, merchant, healer, treasures) along the path.
     *
     * @param mainPath the main path positions
     */
    private void placeSpecialRooms(List<int[]> mainPath) {
        // Filter path positions excluding start and exit
       	var availablePositions = new ArrayList<int[]>();
        for (var pos : mainPath) {
            if (pos[1] > 0 && pos[1] < COLS - 1) {
                availablePositions.add(pos);
            }
        }

        Collections.shuffle(availablePositions, RANDOM);

        var posIndex = 0;

        // Place 3 enemy rooms
        for (var i = 0; i < 3 && posIndex < availablePositions.size(); i++) {
            var pos = availablePositions.get(posIndex++);
            var room = rooms[pos[0]][pos[1]];
            if (room != null) {
                room.setType(RoomType.ENEMY);
                room.addEnemies(EnemyFactory.createForFloor(floorNumber));
            }
        }

        // Place merchant and healer in side branches
        placeSideBranchRoom(RoomType.MERCHANT, availablePositions);
        placeSideBranchRoom(RoomType.HEALER, availablePositions);

        // Place 2 treasure rooms in side branches
        placeSideBranchRoom(RoomType.TREASURE, availablePositions);
        placeSideBranchRoom(RoomType.TREASURE, availablePositions);
    }

    /**
     * Places a special room in a side branch off the main path.
     *
     * @param type              the room type to place
     * @param mainPathPositions positions on the main path
     */
    private void placeSideBranchRoom(RoomType type, List<int[]> mainPathPositions) {
        // Try to find a position to branch off from
        var shuffledPositions = new ArrayList<int[]>(mainPathPositions);
        Collections.shuffle(shuffledPositions, RANDOM);

        for (var pos : shuffledPositions) {
            // Try to place above or below
            var directions = RANDOM.nextBoolean() ? new int[]{-1, 1} : new int[]{1, -1};

            for (var dir : directions) {
                var branchRow = pos[0] + dir;
                if (branchRow >= 0 && branchRow < ROWS && rooms[branchRow][pos[1]] == null) {
                    rooms[branchRow][pos[1]] = new Room(branchRow, pos[1], type);
                    return;
                }
            }
        }

        // Fallback: place on a corridor position
        for (var pos : shuffledPositions) {
            var room = rooms[pos[0]][pos[1]];
            if (room != null && room.getType() == RoomType.CORRIDOR) {
                room.setType(type);
                return;
            }
        }
    }

    /**
     * Connects all rooms to ensure reachability via corridors.
     */
    private void connectAllRooms() {
        // Find all special rooms that need to be connected
        var specialRooms = new ArrayList<Room>();
        for (var row = 0; row < ROWS; row++) {
            for (var col = 0; col < COLS; col++) {
                var room = rooms[row][col];
                if (room != null && room.getType() != RoomType.CORRIDOR && room.getType() != RoomType.START) {
                    specialRooms.add(room);
                }
            }
        }

        // Ensure each special room has at least one adjacent corridor
        for (var room : specialRooms) {
            var hasAdjacent = false;
            int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

            for (var dir : directions) {
                var adjRow = room.getRow() + dir[0];
                var adjCol = room.getCol() + dir[1];
                var adj = getRoom(adjRow, adjCol);
                if (adj != null) {
                    hasAdjacent = true;
                    break;
                }
            }

            if (!hasAdjacent) {
                // Create a corridor to connect this room
                for (var dir : directions) {
                    var adjRow = room.getRow() + dir[0];
                    var adjCol = room.getCol() + dir[1];
                    if (adjRow >= 0 && adjRow < ROWS && adjCol >= 0 && adjCol < COLS && rooms[adjRow][adjCol] == null) {
                        rooms[adjRow][adjCol] = new Room(adjRow, adjCol, RoomType.CORRIDOR);
                        break;
                    }
                }
            }
        }
    }

    /**
     * Populates treasure rooms with random items based on floor number.
     */
    private void populateTreasureRooms() {
        for (var row = 0; row < ROWS; row++) {
            for (var col = 0; col < COLS; col++) {
                var room = rooms[row][col];
                if (room != null && room.getType() == RoomType.TREASURE) {
                    room.getTreasureItems().addAll(DungeonItemPool.generateTreasureItems(floorNumber));
                }
            }
        }
    }

    /**
     * Checks whether a path exists between two rooms.
     * <p>
     * Uses a breadth-first search (BFS) algorithm.
     * </p>
     *
     * @param from source room
     * @param to   destination room
     * @return {@code true} if a path exists via traversable rooms
     */
    public boolean hasPath(Room from, Room to) {
        if (from == null || to == null) {
            return false;
        }

        if (from == to) {
            return true;
        }

        // BFS to find a path
        var visited = new HashSet<Room>();
        var queue = new LinkedList<Room>();
        queue.add(from);
        visited.add(from);

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        while (!queue.isEmpty()) {
            var current = queue.poll();

            for (var dir : directions) {
                var newRow = current.getRow() + dir[0];
                var newCol = current.getCol() + dir[1];
                var neighbor = getRoom(newRow, newCol);

                if (neighbor != null && !visited.contains(neighbor)) {
                    if (neighbor == to) {
                        return true;
                    }

                    // We can only traverse passable rooms
                    if (neighbor.isPassable()) {
                        visited.add(neighbor);
                        queue.add(neighbor);
                    }
                }
            }
        }

        return false;
    }

    /**
     * Attempts to move the hero to an accessible room.
     * <p>
     * Movement is possible to any room reachable via a path of traversable rooms
     * (no undefeated enemies on the path).
     * </p>
     *
     * @param targetRow row of the target room
     * @param targetCol column of the target room
     * @return {@code true} if the move succeeded
     */
    public boolean moveTo(int targetRow, int targetCol) {
        var target = getRoom(targetRow, targetCol);

        if (target == null) {
            return false;
        }

        // Check that the room is accessible via a path
        if (!canReach(target)) {
            return false;
        }

        setCurrentRoom(target);
        return true;
    }

    /**
     * Checks if a room can be reached from the current room.
     * <p>
     * A room is reachable if a path exists via traversable rooms
     * (no undefeated enemies on the path).
     * </p>
     *
     * @param target the target room
     * @return {@code true} if the room is reachable
     */
    public boolean canReach(Room target) {
        if (target == null || currentRoom == null) return false;
        if (target == currentRoom) return false;

        // Target room can be a room with undefeated enemies (we'll fight them)
        // But we cannot TRAVERSE a room with enemies

        // BFS to find a path
        var visited = new HashSet<Room>();
        var queue = new LinkedList<Room>();
        queue.add(currentRoom);
        visited.add(currentRoom);

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        while (!queue.isEmpty()) {
            var current = queue.poll();

            for (var dir : directions) {
                var newRow = current.getRow() + dir[0];
                var newCol = current.getCol() + dir[1];
                var neighbor = getRoom(newRow, newCol);

                if (neighbor != null && !visited.contains(neighbor)) {
                    // If it's the target, we can go there
                    if (neighbor == target) {
                        return true;
                    }

                    // We can traverse only passable rooms (no undefeated enemies)
                    if (neighbor.isPassable()) {
                        visited.add(neighbor);
                        queue.add(neighbor);
                    }
                }
            }
        }

        return false;
    }

    /**
     * Returns all rooms accessible from the current room.
     *
     * @return set of reachable rooms
     */
    public Set<Room> getReachableRooms() {
        var reachable = new HashSet<Room>();
        if (currentRoom == null) return reachable;

        var visited = new HashSet<Room>();
        var queue = new LinkedList<Room>();
        queue.add(currentRoom);
        visited.add(currentRoom);

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        while (!queue.isEmpty()) {
            var current = queue.poll();

            for (var dir : directions) {
                var newRow = current.getRow() + dir[0];
                var newCol = current.getCol() + dir[1];
                var neighbor = getRoom(newRow, newCol);

                if (neighbor != null && !visited.contains(neighbor)) {
                    visited.add(neighbor);

                    // Adjacent room to a visited room = reachable
                    reachable.add(neighbor);

                    // Continue traversing only through passable rooms
                    if (neighbor.isPassable()) {
                        queue.add(neighbor);
                    }
                }
            }
        }

        return reachable;
    }

    /**
     * Checks if a room is adjacent to the current room.
     * <p>
     * A room is accessible if it is adjacent to the current room.
     * </p>
     *
     * @param target the target room
     * @return {@code true} if the room is accessible
     */
    public boolean isAccessible(Room target) {
        return target != null && isAdjacent(currentRoom, target);
    }

    /**
     * Checks if two rooms are adjacent.
     *
     * @param a first room
     * @param b second room
     * @return {@code true} if the rooms are adjacent
     */
    public boolean isAdjacent(Room a, Room b) {
        if (a == null || b == null) return false;
        var rowDiff = Math.abs(a.getRow() - b.getRow());
        var colDiff = Math.abs(a.getCol() - b.getCol());
        return (rowDiff == 1 && colDiff == 0) || (rowDiff == 0 && colDiff == 1);
    }

    /**
     * Returns all rooms on the floor.
     *
     * @return list of all non-null rooms
     */
    public List<Room> getAllRooms() {
        var allRooms = new ArrayList<Room>();
        for (var row = 0; row < ROWS; row++) {
            for (var col = 0; col < COLS; col++) {
                if (rooms[row][col] != null) {
                    allRooms.add(rooms[row][col]);
                }
            }
        }
        return allRooms;
    }

    /**
     * Returns the rooms grid.
     *
     * @return the rooms grid
     */
    public Room[][] getRooms() {
        return rooms;
    }
}