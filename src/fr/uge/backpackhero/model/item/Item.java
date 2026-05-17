package fr.uge.backpackhero.model.item;

import java.util.Objects;

/**
 * Abstract class representing a game item.
 * <p>
 * Each item has a shape (width x height), a name, a rarity and a price.
 * Items can be rotated by 90° to ease placement in the backpack.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public abstract class Item {

    private final String name;
    private final int width;
    private final int height;
    private final Rarity rarity;
    private final int basePrice;
    private int rotation;
    private Curse curse;
    /**
     * Item constructor.
     *
     * @param name      item name (must not be null)
     * @param width     item width (must be positive)
     * @param height    item height (must be positive)
     * @param rarity    item rarity (must not be null)
     * @param basePrice base price of the item
     * @throws NullPointerException     if name or rarity is null
     * @throws IllegalArgumentException if dimensions are not positive
     */
    protected Item(String name, int width, int height, Rarity rarity, int basePrice) {
        Objects.requireNonNull(name, "Name cannot be null");
        Objects.requireNonNull(rarity, "Rarity cannot be null");
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive");
        }
        this.name = name;
        this.width = width;
        this.height = height;
        this.rarity = rarity;
        this.basePrice = basePrice;
        this.rotation = 0;
        this.curse = null;
    }

    /**
     * Returns the item's name.
     *
     * @return the item's name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the effective item width (after rotation).
     *
     * @return effective width
     */
    public int getWidth() {
        return (rotation == 90 || rotation == 270) ? height : width;
    }

    /**
     * Returns the effective item height (after rotation).
     *
     * @return effective height
     */
    public int getHeight() {
        return (rotation == 90 || rotation == 270) ? width : height;
    }

    /**
     * Returns the original item width (without rotation).
     *
     * @return original width
     */
    public int getOriginalWidth() {
        return width;
    }

    /**
     * Returns the original item height (without rotation).
     *
     * @return the original height
     */
    public int getOriginalHeight() {
        return height;
    }

    /**
     * Returns the item's rarity.
     *
     * @return the rarity
     */
    public Rarity getRarity() {
        return rarity;
    }

    /**
     * Returns the item's base price.
     *
     * @return the base price
     */
    public int getBasePrice() {
        return basePrice;
    }

    /**
     * Calculates the selling price of the item.
     * <p>
     * The selling price equals half the buying price.
     * </p>
     *
     * @return selling price
     */
    public int getSellPrice() {
        return basePrice * rarity.getPriceMultiplier() / 2;
    }

    /**
     * Calculates the buying price of the item.
     *
     * @return buying price
     */
    public int getBuyPrice() {
        return basePrice * rarity.getPriceMultiplier();
    }

    /**
     * Returns the current rotation of the item.
     *
     * @return rotation in degrees (0, 90, 180 or 270)
     */
    public int getRotation() {
        return rotation;
    }

    /**
     * Rotates the item 90 degrees clockwise.
     */
    public void rotate() {
        this.rotation = (this.rotation + 90) % 360;
    }

    /**
     * Resets the rotation to 0 degrees.
     */
    public void resetRotation() {
        this.rotation = 0;
    }

    /**
     * Returns the item shape as a boolean matrix.
     * <p>
     * By default returns a filled rectangle. Subclasses can override
     * this method for custom shapes.
     * </p>
     *
     * @return matrix representing the item shape
     */
    public boolean[][] getShape() {
        var shape = new boolean[getHeight()][getWidth()];
        for (var i = 0; i < getHeight(); i++) {
            for (var j = 0; j < getWidth(); j++) {
                shape[i][j] = true;
            }
        }
        return shape;
    }

    /**
     * Checks if the item can be used by the hero.
     *
     * @return {@code true} if the item can be used
     */
    public abstract boolean canBeUsed();

    /**
     * Returns the curse affecting this item, if any.
     *
     * @return the curse, or {@code null} if not cursed
     */
    public Curse getCurse() {
        return curse;
    }

    // ========== CURSE MANAGEMENT ==========

    /**
     * Applies a curse to this item.
     *
     * @param curse the curse to apply
     */
    public void applyCurse(Curse curse) {
        this.curse = curse;
    }

    /**
     * Removes the curse from this item.
     */
    public void removeCurse() {
        this.curse = null;
    }

    /**
     * Checks if this item is cursed.
     *
     * @return {@code true} if the item has a curse
     */
    public boolean isCursed() {
        return curse != null;
    }

    /**
     * Gets the effective energy cost modifier from the curse.
     *
     * @return additional energy cost (0 if not cursed or no energy modifier)
     */
    public int getCurseEnergyCost() {
        if (curse == Curse.HEAVY) {
            return 1;
        }
        return 0;
    }

    @Override
    public String toString() {
        var curseSuffix = isCursed() ? " [" + curse.getName() + "]" : "";
        return name + " (" + rarity + ")" + curseSuffix;
    }

    /**
     * Enumeration of item rarity levels.
     * <p>
     * The rarer an item is, the less likely it is to appear
     * and the higher its price multiplier.
     * </p>
     */
    public enum Rarity {
        /**
         * Common item - drop rate 100%, price multiplier x1
         */
        COMMON(1.0, 1),
        /**
         * Uncommon item - drop rate 50%, price multiplier x2
         */
        UNCOMMON(0.5, 2),
        /**
         * Rare item - drop rate 25%, price multiplier x4
         */
        RARE(0.25, 4),
        /**
         * Epic item - drop rate 10%, price multiplier x8
         */
        EPIC(0.1, 8),
        /**
         * Legendary item - drop rate 2%, price multiplier x20
         */
        LEGENDARY(0.02, 20);

        private final double dropRate;
        private final int priceMultiplier;

        /**
         * Rarity constructor.
         *
         * @param dropRate        drop rate (between 0 and 1)
         * @param priceMultiplier price multiplier
         */
        Rarity(double dropRate, int priceMultiplier) {
            this.dropRate = dropRate;
            this.priceMultiplier = priceMultiplier;
        }

        /**
         * Returns the drop rate of this rarity.
         *
         * @return the drop rate (between 0 and 1)
         */
        public double getDropRate() {
            return dropRate;
        }

        /**
         * Returns the price multiplier of this rarity.
         *
         * @return the price multiplier
         */
        public int getPriceMultiplier() {
            return priceMultiplier;
        }
    }
}