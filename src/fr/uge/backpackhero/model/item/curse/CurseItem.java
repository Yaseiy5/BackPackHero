package fr.uge.backpackhero.model.item.curse;

import fr.uge.backpackhero.model.item.Item;

import java.util.Random;

/**
 * A curse item that enemies can inflict on the hero.
 * <p>
 * Curse items are special equipment that take up space in the backpack
 * but provide no benefits. They cannot be rotated when being placed.
 * When a curse is placed, all items underneath it are discarded.
 * </p>
 * <p>
 * Curses can be removed from the backpack, but doing so inflicts a
 * penalty on the hero until the end of the next combat.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class CurseItem extends Item {

    private static final Random RANDOM = new Random();
    private final CurseType curseType;
    private final RemovalPenalty removalPenalty;
    private boolean rotationLocked;
    /**
     * Creates a new curse item.
     *
     * @param curseType the type of curse
     */
    public CurseItem(CurseType curseType) {
        super(curseType.getName(), curseType.getWidth(), curseType.getHeight(),
                Rarity.COMMON, 0);
        this.curseType = curseType;
        this.removalPenalty = RemovalPenalty.values()[RANDOM.nextInt(RemovalPenalty.values().length)];
        this.rotationLocked = true;
    }

    /**
     * Creates a random curse item.
     *
     * @return a new random curse
     */
    public static CurseItem createRandom() {
        var types = CurseType.values();
        return new CurseItem(types[RANDOM.nextInt(types.length)]);
    }

    /**
     * Creates a random curse appropriate for the floor level.
     * <p>
     * Higher floors produce more severe curses.
     * </p>
     *
     * @param floorNumber the current floor number
     * @return a new curse appropriate for the floor
     */
    public static CurseItem createForFloor(int floorNumber) {
        CurseType type;
        var roll = RANDOM.nextDouble();

        if (floorNumber == 1) {
            // Floor 1: mostly minor curses
            type = roll < 0.7 ? CurseType.MINOR : CurseType.STANDARD;
        } else if (floorNumber == 2) {
            // Floor 2: mix of minor and standard
            if (roll < 0.4) type = CurseType.MINOR;
            else if (roll < 0.85) type = CurseType.STANDARD;
            else type = CurseType.MAJOR;
        } else {
            // Floor 3+: can get any curse
            if (roll < 0.2) type = CurseType.MINOR;
            else if (roll < 0.5) type = CurseType.STANDARD;
            else if (roll < 0.85) type = CurseType.MAJOR;
            else type = CurseType.SEVERE;
        }

        return new CurseItem(type);
    }

    /**
     * Returns the curse type.
     *
     * @return the curse type
     */
    public CurseType getCurseType() {
        return curseType;
    }

    /**
     * Returns the penalty applied when removing this curse.
     *
     * @return the removal penalty
     */
    public RemovalPenalty getRemovalPenalty() {
        return removalPenalty;
    }

    /**
     * Returns the description of the removal penalty.
     *
     * @return penalty description
     */
    public String getRemovalPenaltyDescription() {
        return switch (removalPenalty) {
            case DAMAGE -> "Take " + (getWidth() * getHeight()) + " damage";
            case ENERGY_LOSS -> "Start next combat with -1 energy";
            case WEAKNESS -> "Start next combat with 2 weak stacks";
        };
    }

    /**
     * {@inheritDoc}
     * <p>
     * Curse items cannot be rotated when being placed.
     * </p>
     */
    @Override
    public void rotate() {
        if (!rotationLocked) {
            super.rotate();
        }
        // Otherwise, do nothing - curses cannot be rotated during placement
    }

    /**
     * Unlocks rotation (for after placement).
     */
    public void unlockRotation() {
        this.rotationLocked = false;
    }

    /**
     * Checks if rotation is locked.
     *
     * @return {@code true} if the curse cannot be rotated
     */
    public boolean isRotationLocked() {
        return rotationLocked;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Curse items cannot be used.
     * </p>
     */
    @Override
    public boolean canBeUsed() {
        return false;
    }

    @Override
    public String toString() {
        return getName() + " (" + getWidth() + "x" + getHeight() + ") - " + curseType.getDescription();
    }

    /**
     * Enumeration of curse types with different shapes and effects.
     */
    public enum CurseType {
        /**
         * Small curse - 1x2 shape
         */
        MINOR("Minor Curse", 1, 2, "Slightly hinders the hero"),
        /**
         * Medium curse - 2x2 shape
         */
        STANDARD("Curse", 2, 2, "Hinders the hero"),
        /**
         * Large curse - 2x3 shape
         */
        MAJOR("Major Curse", 2, 3, "Greatly hinders the hero"),
        /**
         * Very large curse - 3x3 shape
         */
        SEVERE("Severe Curse", 3, 3, "Severely hinders the hero"),
        /**
         * Slime curse from Frog Sorcerer - 2x2 sticky shape
         */
        SLIME("Slime Curse", 2, 2, "Sticky slime from a Frog Sorcerer"),
        /**
         * Big curse from Living Shadow - 3x2 large shape
         */
        BIG("Shadow Curse", 3, 2, "A large dark curse from a Living Shadow");

        private final String name;
        private final int width;
        private final int height;
        private final String description;

        CurseType(String name, int width, int height, String description) {
            this.name = name;
            this.width = width;
            this.height = height;
            this.description = description;
        }

        public String getName() {
            return name;
        }

        public int getWidth() {
            return width;
        }

        public int getHeight() {
            return height;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Penalty applied when a curse is removed.
     */
    public enum RemovalPenalty {
        /**
         * Take damage equal to curse size
         */
        DAMAGE,
        /**
         * Lose energy at start of next combat
         */
        ENERGY_LOSS,
        /**
         * Start next combat with weakness
         */
        WEAKNESS
    }
}