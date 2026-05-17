package fr.uge.backpackhero.model.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/**
 * Manages item pools for different dungeon floors.
 * <p>
 * Different floors have access to different item pools, with higher floors
 * having access to rarer and more powerful items. This creates progression
 * as the player advances through the dungeon.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public final class DungeonItemPool {

    private static final Random RANDOM = new Random();

    /**
     * Chance for an item to be cursed (10%)
     */
    private static final double CURSE_CHANCE = 0.10;

    /**
     * Private constructor to prevent instantiation.
     */
    private DungeonItemPool() {
        throw new AssertionError("This class should not be instantiated");
    }

    /**
     * Gets the item pool for a specific floor.
     * <p>
     * All floors have access to common, uncommon, and rare items.
     * Higher floors have slightly better drop rates for rarer items.
     * </p>
     *
     * @param floorNumber the floor number (1-based)
     * @return list of item suppliers for this floor
     */
    public static List<Supplier<Item>> getItemPoolForFloor(int floorNumber) {
        var pool = new ArrayList<Supplier<Item>>();

        // Common items - always available
        pool.add(ItemFactory::createDagger);
        pool.add(ItemFactory::createDart);
        pool.add(ItemFactory::createWoodenShield);
        pool.add(ItemFactory::createCannedTuna);
        pool.add(ItemFactory::createRation);
        pool.add(ItemFactory::createSmallHealthStone);
        pool.add(ItemFactory::createSmallManaStone);

        // Uncommon items - always available
        pool.add(ItemFactory::createIronSword);
        pool.add(ItemFactory::createBow);
        pool.add(ItemFactory::createIronShield);
        pool.add(ItemFactory::createLeatherArmor);
        pool.add(ItemFactory::createLargeManaStone);
        pool.add(ItemFactory::createSmallEnergyStone);
        pool.add(ItemFactory::createFireWand);
        pool.add(ItemFactory::createProtectionOrb);
        pool.add(ItemFactory::createPoisonDagger);
        pool.add(ItemFactory::createIceShard);

        // Rare items - always available (drop rate handles rarity)
        pool.add(ItemFactory::createIronArmor);
        pool.add(ItemFactory::createHealingRing);
        pool.add(ItemFactory::createLargeHealthStone);
        pool.add(ItemFactory::createLargeEnergyStone);
        pool.add(ItemFactory::createVenomousBlade);
        pool.add(ItemFactory::createFrostBlade);

        return pool;
    }

    /**
     * Generates a random item appropriate for the given floor.
     * <p>
     * Items are selected based on the floor's item pool and filtered
     * by their rarity drop rates. There's also a chance for the item
     * to be cursed.
     * </p>
     *
     * @param floorNumber the floor number (1-based)
     * @return a random item from the floor's pool
     */
    public static Item generateRandomItem(int floorNumber) {
        var pool = getItemPoolForFloor(floorNumber);

        // Create candidates and filter by drop rate
        var candidates = new ArrayList<Item>();
        for (var supplier : pool) {
            var item = supplier.get();
            if (RANDOM.nextDouble() < item.getRarity().getDropRate()) {
                candidates.add(item);
            }
        }

        // If no items passed the drop rate check, pick a random common item
        if (candidates.isEmpty()) {
           var commonPool = pool.stream()
                    .filter(s -> s.get().getRarity() == Item.Rarity.COMMON)
                    .toList();
            if (!commonPool.isEmpty()) {
                var item = commonPool.get(RANDOM.nextInt(commonPool.size())).get();
                applyRandomCurse(item);
                return item;
            }
            // Fallback to dagger
            return ItemFactory.createDagger();
        }

        var selected = candidates.get(RANDOM.nextInt(candidates.size()));
        applyRandomCurse(selected);
        return selected;
    }

    /**
     * Generates combat loot based on floor and number of enemies defeated.
     *
     * @param floorNumber the floor number
     * @param enemyCount  number of enemies defeated
     * @return list of loot items
     */
    public static List<Item> generateCombatLoot(int floorNumber, int enemyCount) {
        var loot = new ArrayList<Item>();

        // Base loot: 1 item per enemy, max 3
        var itemCount = Math.min(enemyCount, 3);

        // Higher floors give slightly more loot
        if (floorNumber >= 2 && RANDOM.nextDouble() < 0.3) {
            itemCount++;
        }
        if (floorNumber >= 3 && RANDOM.nextDouble() < 0.2) {
            itemCount++;
        }

        for (var i = 0; i < itemCount; i++) {
            loot.add(generateRandomItem(floorNumber));
        }

        return loot;
    }

    /**
     * Generates treasure room items based on floor.
     *
     * @param floorNumber the floor number
     * @return list of treasure items
     */
    public static List<Item> generateTreasureItems(int floorNumber) {
        var treasure = new ArrayList<Item>();

        // Base: 2-3 items
        var itemCount = 2 + RANDOM.nextInt(2);

        // Higher floors have better treasure
        if (floorNumber >= 2) {
            itemCount++;
        }
        if (floorNumber >= 3) {
            itemCount++;
        }

        for (var i = 0; i < itemCount; i++) {
            treasure.add(generateRandomItem(floorNumber));
        }

        return treasure;
    }

    /**
     * Generates merchant shop items based on floor.
     *
     * @param floorNumber the floor number
     * @return list of items for sale
     */
    public static List<Item> generateMerchantItems(int floorNumber) {
        var shopItems = new ArrayList<Item>();
        var pool = getItemPoolForFloor(floorNumber);

        // Shop always has 4-6 items
        var itemCount = 4 + RANDOM.nextInt(3);

        for (var i = 0; i < itemCount; i++) {
            if (!pool.isEmpty()) {
            	var item = pool.get(RANDOM.nextInt(pool.size())).get();
                // Merchants don't sell cursed items
                shopItems.add(item);
            }
        }

        return shopItems;
    }

    /**
     * Applies a random curse to an item based on CURSE_CHANCE.
     *
     * @param item the item to potentially curse
     */
    private static void applyRandomCurse(Item item) {
        if (RANDOM.nextDouble() < CURSE_CHANCE) {
            var curses = Curse.values();
            item.applyCurse(curses[RANDOM.nextInt(curses.length)]);
        }
    }
}