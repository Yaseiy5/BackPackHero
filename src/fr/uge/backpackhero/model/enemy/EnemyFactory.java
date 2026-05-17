package fr.uge.backpackhero.model.enemy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Enemy factory using the <b>Factory Pattern</b>.
 * <p>
 * This class centralizes the creation of all enemy types used in the game.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public final class EnemyFactory {

    private static final Random RANDOM = new Random();

    /**
     * Private constructor to prevent instantiation.
     */
    private EnemyFactory() {
        throw new AssertionError("This class should not be instantiated");
    }

    /**
     * Creates an enemy of the specified type.
     *
     * @param type the type of enemy to create
     * @return a new enemy of the requested type
     */
    public static Enemy create(EnemyType type) {
        return switch (type) {
            case SMALL_RAT_WOLF -> new SmallRatWolf();
            case RAT_WOLF -> new RatWolf();
            case FROG_SORCERER -> new FrogSorcerer();
            case LIVING_SHADOW -> new LivingShadow();
            case QUEEN_BEE -> new QueenBee();
            case LIL_BEE -> new LilBee();
        };
    }

    /**
     * Creates a small rat-wolf.
     *
     * @return a new SmallRatWolf
     */
    public static SmallRatWolf createSmallRatWolf() {
        return new SmallRatWolf();
    }

    /**
     * Creates a rat-wolf.
     *
     * @return a new RatWolf
     */
    public static RatWolf createRatWolf() {
        return new RatWolf();
    }

    /**
     * Creates a frog sorcerer.
     *
     * @return a new FrogSorcerer
     */
    public static FrogSorcerer createFrogSorcerer() {
        return new FrogSorcerer();
    }

    /**
     * Creates a living shadow.
     *
     * @return a new LivingShadow
     */
    public static LivingShadow createLivingShadow() {
        return new LivingShadow();
    }

    /**
     * Creates a queen bee.
     *
     * @return a new QueenBee
     */
    public static QueenBee createQueenBee() {
        return new QueenBee();
    }

    /**
     * Creates a lil bee.
     *
     * @return a new LilBee
     */
    public static LilBee createLilBee() {
        return new LilBee();
    }

    /**
     * Creates a random enemy.
     *
     * @return a new enemy of a random type
     */
    public static Enemy createRandom() {
        // Exclude LIL_BEE from random (it's only summoned)
        EnemyType[] types = {
                EnemyType.SMALL_RAT_WOLF,
                EnemyType.RAT_WOLF,
                EnemyType.FROG_SORCERER,
                EnemyType.LIVING_SHADOW
        };
        return create(types[RANDOM.nextInt(types.length)]);
    }

    /**
     * Creates a group of random enemies.
     *
     * @param count number of enemies to create
     * @return list of created enemies
     */
    public static List<Enemy> createRandomGroup(int count) {
        var enemies = new ArrayList<Enemy>();
        for (var i = 0; i < count; i++) {
            enemies.add(createRandom());
        }
        return enemies;
    }

    /**
     * Creates a group of enemies suited for a dungeon floor.
     * <p>
     * Higher floors contain stronger enemies.
     * </p>
     *
     * @param floor floor number (1, 2 or 3)
     * @return list of enemies for this room
     */
    public static List<Enemy> createForFloor(int floor) {
        var enemies = new ArrayList<Enemy>();

        switch (floor) {
            case 1 -> {
                // Floor 1: 1-2 small rat-wolves or 1 frog sorcerer
                var roll = RANDOM.nextDouble();
                if (roll < 0.7) {
                    var count = RANDOM.nextInt(2) + 1;
                    for (var i = 0; i < count; i++) {
                        enemies.add(createSmallRatWolf());
                    }
                } else {
                    enemies.add(createFrogSorcerer());
                }
            }
            case 2 -> {
                // Floor 2: Mix of enemies, can include frog sorcerer or living shadow
                var roll = RANDOM.nextDouble();
                if (roll < 0.3) {
                    enemies.add(createSmallRatWolf());
                    enemies.add(createRatWolf());
                } else if (roll < 0.5) {
                    enemies.add(createFrogSorcerer());
                    enemies.add(createSmallRatWolf());
                } else if (roll < 0.7) {
                    enemies.add(createLivingShadow());
                } else {
                    enemies.add(createRatWolf());
                    enemies.add(createRatWolf());
                }
            }
            case 3 -> {
                // Floor 3: Stronger enemies, possible Queen Bee encounter
                var roll = RANDOM.nextDouble();
                if (roll < 0.25) {
                    // Queen Bee encounter!
                    enemies.add(createQueenBee());
                } else if (roll < 0.5) {
                    enemies.add(createLivingShadow());
                    enemies.add(createFrogSorcerer());
                } else if (roll < 0.75) {
                    enemies.add(createRatWolf());
                    enemies.add(createLivingShadow());
                } else {
                    var count = RANDOM.nextInt(2) + 1;
                    for (var i = 0; i < count; i++) {
                        enemies.add(createRatWolf());
                    }
                }
            }
            default -> enemies.add(createSmallRatWolf());
        }

        return enemies;
    }

    /**
     * Available enemy types.
     */
    public enum EnemyType {
        /**
         * Small rat-wolf (weak enemy)
         */
        SMALL_RAT_WOLF,
        /**
         * Rat-wolf (standard enemy)
         */
        RAT_WOLF,
        /**
         * Frog Sorcerer (magic enemy with poison)
         */
        FROG_SORCERER,
        /**
         * Living Shadow (unpredictable enemy)
         */
        LIVING_SHADOW,
        /**
         * Queen Bee (boss-like enemy that summons)
         */
        QUEEN_BEE,
        /**
         * Lil Bee (summoned minion)
         */
        LIL_BEE
    }
}