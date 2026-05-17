package fr.uge.backpackhero.model.item;

import fr.uge.backpackhero.model.item.defense.Armor;
import fr.uge.backpackhero.model.item.defense.Shield;
import fr.uge.backpackhero.model.item.magic.MagicItem;
import fr.uge.backpackhero.model.item.magic.ManaStone;
import fr.uge.backpackhero.model.item.misc.EnergyStone;
import fr.uge.backpackhero.model.item.misc.Food;
import fr.uge.backpackhero.model.item.misc.Gold;
import fr.uge.backpackhero.model.item.misc.HealthStone;
import fr.uge.backpackhero.model.item.weapon.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Item factory using the <b>Factory Pattern</b>.
 * <p>
 * This class centralizes creation of all item types used in the game,
 * allowing consistent and extensible instantiation.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public final class ItemFactory {

    private static final Random RANDOM = new Random();

    /**
     * Private constructor to prevent instantiation.
     */
    private ItemFactory() {
        throw new AssertionError("This class should not be instantiated");
    }

    // ========== MELEE WEAPONS (SWORDS) ==========

    /**
     * Creates a wooden sword (starting equipment).
     * Wiki: 7 damage, 1 energy, 1x3 shape
     *
     * @return a new wooden sword
     */
    public static MeleeWeapon createWoodenSword() {
        return new MeleeWeapon("Wooden Sword", 1, 3, Item.Rarity.COMMON, 5, 7, 1);
    }

    /**
     * Creates an iron sword.
     *
     * @return a new iron sword
     */
    public static MeleeWeapon createIronSword() {
        return new MeleeWeapon("Iron Sword", 1, 3, Item.Rarity.UNCOMMON, 12, 9, 1);
    }

    // ========== DAGGERS ==========

    /**
     * Creates a dagger.
     * Wiki: 8 damage, 2 poison, 1 energy, 1 use/turn, 1x2 shape
     *
     * @return a new dagger
     */
    public static Dagger createDagger() {
        return new Dagger("Dagger", 1, 2, Item.Rarity.COMMON, 8, 8, 1, 2, 1);
    }

    // ========== SHIVS ==========

    /**
     * Creates a shiv.
     * Wiki: 2 damage, 0 energy, 1 use/turn, 1x1 shape
     *
     * @return a new shiv
     */
    public static Shiv createShiv() {
        return new Shiv("Shiv", 1, 1, Item.Rarity.COMMON, 3, 2, 1);
    }

    // ========== CLEAVERS ==========

    /**
     * Creates a cleaver.
     * Wiki: 4 damage, 1 energy, 2x2 shape
     *
     * @return a new cleaver
     */
    public static Cleaver createCleaver() {
        return new Cleaver("Cleaver", 2, 2, Item.Rarity.COMMON, 6, 4, 1);
    }

    // ========== BLUNT WEAPONS ==========

    /**
     * Creates a club.
     * Wiki: 9 damage, 3 weak, 1 energy, 1x3 shape
     *
     * @return a new club
     */
    public static BluntWeapon createClub() {
        return new BluntWeapon("Club", 1, 3, Item.Rarity.COMMON, 8, 9, 1, 3, 0);
    }

    /**
     * Creates a mace.
     * Wiki: 16 damage, 2 slow + 2 weak, 2 energy, 1x3 shape
     *
     * @return a new mace
     */
    public static BluntWeapon createMace() {
        return new BluntWeapon("Mace", 1, 3, Item.Rarity.UNCOMMON, 15, 16, 2, 2, 2);
    }

    /**
     * Creates a spiky club.
     * Wiki: 7 damage, 1 slow, 1 energy, 1x3 shape
     *
     * @return a new spiky club
     */
    public static BluntWeapon createSpikyClub() {
        return new BluntWeapon("Spiky Club", 1, 3, Item.Rarity.UNCOMMON, 10, 7, 1, 0, 1);
    }

    /**
     * Creates a poison dagger.
     *
     * @return a new poison dagger
     */
    public static PoisonWeapon createPoisonDagger() {
        return new PoisonWeapon("Poison Dagger", 1, 2, Item.Rarity.UNCOMMON, 10, 2, 1, 3);
    }

    /**
     * Creates a venomous blade.
     *
     * @return a new venomous blade
     */
    public static PoisonWeapon createVenomousBlade() {
        return new PoisonWeapon("Venomous Blade", 1, 3, Item.Rarity.RARE, 20, 3, 1, 5);
    }

    /**
     * Creates an ice shard.
     *
     * @return a new ice shard
     */
    public static FrostWeapon createIceShard() {
        return new FrostWeapon("Ice Shard", 1, 2, Item.Rarity.UNCOMMON, 8, 2, 1, 2);
    }

    /**
     * Creates a frost blade.
     *
     * @return a new frost blade
     */
    public static FrostWeapon createFrostBlade() {
        return new FrostWeapon("Frost Blade", 1, 3, Item.Rarity.RARE, 18, 4, 1, 3);
    }

    // ========== RANGED WEAPONS ==========

    /**
     * Creates a dart.
     *
     * @return a new dart
     */
    public static RangedWeapon createDart() {
        return new RangedWeapon("Dart", 1, 2, Item.Rarity.COMMON, 3, 3, 1);
    }

    /**
     * Creates a simple bow.
     *
     * @return a new bow
     */
    public static RangedWeapon createBow() {
        return new RangedWeapon("Bow", 2, 3, Item.Rarity.UNCOMMON, 10, 4, 1);
    }

    // ========== SHIELDS ==========

    /**
     * Creates a wooden shield (starting equipment).
     *
     * @return a new wooden shield
     */
    public static Shield createWoodenShield() {
        return new Shield("Wooden Shield", 2, 2, Item.Rarity.COMMON, 5, 4, 1);
    }

    /**
     * Creates an iron shield.
     *
     * @return a new iron shield
     */
    public static Shield createIronShield() {
        return new Shield("Iron Shield", 2, 2, Item.Rarity.UNCOMMON, 12, 6, 1);
    }

    // ========== ARMORS ==========

    /**
     * Creates leather armor.
     *
     * @return a new leather armor
     */
    public static Armor createLeatherArmor() {
        return new Armor("Leather Armor", 2, 3, Item.Rarity.COMMON, 8, 2);
    }

    /**
     * Creates iron armor.
     *
     * @return a new iron armor
     */
    public static Armor createIronArmor() {
        return new Armor("Iron Armor", 2, 3, Item.Rarity.UNCOMMON, 20, 5);
    }

    // ========== MAGIC ITEMS ==========

    /**
     * Creates a fire wand.
     *
     * @return a new fire wand
     */
    public static MagicItem createFireWand() {
        return new MagicItem("Fire Wand", 1, 2, Item.Rarity.UNCOMMON, 15, 1, 0, 4, 0, 0);
    }

    /**
     * Creates a healing ring.
     *
     * @return a new healing ring
     */
    public static MagicItem createHealingRing() {
        return new MagicItem("Healing Ring", 1, 1, Item.Rarity.RARE, 25, 1, 0, 0, 3, 0);
    }

    /**
     * Creates a protection orb.
     *
     * @return a new protection orb
     */
    public static MagicItem createProtectionOrb() {
        return new MagicItem("Protection Orb", 1, 1, Item.Rarity.UNCOMMON, 12, 1, 0, 0, 0, 5);
    }

    // ========== MANA STONES ==========

    /**
     * Creates a small mana stone.
     *
     * @return a new small mana stone
     */
    public static ManaStone createSmallManaStone() {
        return new ManaStone("Small Mana Stone", Item.Rarity.COMMON, 5, 1);
    }

    /**
     * Creates a large mana stone.
     *
     * @return a new large mana stone
     */
    public static ManaStone createLargeManaStone() {
        return new ManaStone("Large Mana Stone", Item.Rarity.UNCOMMON, 12, 2);
    }

    // ========== FOOD ==========

    /**
     * Creates canned tuna.
     *
     * @return a new canned tuna
     */
    public static Food createCannedTuna() {
        return new Food("Canned Tuna", 1, 2, Item.Rarity.COMMON, 3, 1, 0);
    }

    /**
     * Creates a survival ration.
     *
     * @return a new survival ration
     */
    public static Food createRation() {
        return new Food("Survival Ration", 1, 2, Item.Rarity.COMMON, 5, 0, 5);
    }

    // ========== HEALTH STONES ==========

    /**
     * Creates a small health stone.
     *
     * @return a new small health stone
     */
    public static HealthStone createSmallHealthStone() {
        return new HealthStone("Health Stone", Item.Rarity.COMMON, 8, 1, 1, 3);
    }

    /**
     * Creates a large health stone.
     *
     * @return a new large health stone
     */
    public static HealthStone createLargeHealthStone() {
        return new HealthStone("Large Health Stone", Item.Rarity.UNCOMMON, 15, 3, 1, 5);
    }

    // ========== ENERGY STONES ==========

    /**
     * Creates a small energy stone.
     *
     * @return a new small energy stone
     */
    public static EnergyStone createSmallEnergyStone() {
        return new EnergyStone("Energy Stone", Item.Rarity.UNCOMMON, 10, 1, 2, 4);
    }

    /**
     * Creates a large energy stone.
     *
     * @return a new large energy stone
     */
    public static EnergyStone createLargeEnergyStone() {
        return new EnergyStone("Large Energy Stone", Item.Rarity.RARE, 20, 2, 2, 6);
    }

    // ========== GOLD ==========

    /**
     * Creates a gold pouch with the specified amount.
     *
     * @param amount initial gold amount
     * @return a new gold pouch
     */
    public static Gold createGold(int amount) {
        return new Gold(amount);
    }

    // ========== RANDOM GENERATION ==========

    /**
     * Generates a random item based on drop rates.
     *
     * @return a new random item
     */
    public static Item createRandomItem() {
       	var possibleItems = new ArrayList<Item>();

        // Add all possible items
        // Swords
        possibleItems.add(createWoodenSword());
        possibleItems.add(createIronSword());
        // Daggers
        possibleItems.add(createDagger());
        // Shivs
        possibleItems.add(createShiv());
        // Cleavers
        possibleItems.add(createCleaver());
        // Blunt weapons
        possibleItems.add(createClub());
        possibleItems.add(createMace());
        possibleItems.add(createSpikyClub());
        // Ranged
        possibleItems.add(createDart());
        possibleItems.add(createBow());
        // Poison weapons
        possibleItems.add(createPoisonDagger());
        possibleItems.add(createVenomousBlade());
        // Frost weapons
        possibleItems.add(createIceShard());
        possibleItems.add(createFrostBlade());
        // Shields
        possibleItems.add(createWoodenShield());
        possibleItems.add(createIronShield());
        // Armor
        possibleItems.add(createLeatherArmor());
        // Magic
        possibleItems.add(createSmallManaStone());
        possibleItems.add(createLargeManaStone());
        possibleItems.add(createFireWand());
        // Food
        possibleItems.add(createCannedTuna());
        possibleItems.add(createRation());
        // Stones
        possibleItems.add(createSmallHealthStone());
        possibleItems.add(createSmallEnergyStone());

        // Filtrer par taux de drop
        var droppableItems = possibleItems.stream()
                .filter(item -> RANDOM.nextDouble() < item.getRarity().getDropRate())
                .toList();

        if (droppableItems.isEmpty()) {
            // Toujours retourner au moins un item commun
            return possibleItems.stream()
                    .filter(item -> item.getRarity() == Item.Rarity.COMMON)
                    .findFirst()
                    .orElse(createDagger());
        }

        return droppableItems.get(RANDOM.nextInt(droppableItems.size()));
    }

    /**
     * Generates a list of loot items after combat.
     *
     * @param count number of items to generate
     * @return list of generated items
     */
    public static List<Item> createLootItems(int count) {
        var loot = new ArrayList<Item>();
        for (var i = 0; i < count; i++) {
            loot.add(createRandomItem());
        }
        return loot;
    }
}