package fr.uge.backpackhero.model;

import fr.uge.backpackhero.model.combat.StatusEffectManager;
import fr.uge.backpackhero.model.item.Item;
import fr.uge.backpackhero.model.item.Usable;
import fr.uge.backpackhero.model.item.defense.Armor;
import fr.uge.backpackhero.model.item.magic.ManaStone;

/**
 * Represents the game's hero.
 * <p>
 * The hero is the main character controlled by the player.
 * They have health points, energy, mana, gold, and a backpack
 * in which they carry their equipment.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class Hero {

    /**
     * Initial maximum health points of the hero
     */
    public static final int INITIAL_MAX_HEALTH = 40;

    /**
     * Energy available at the start of each turn
     */
    public static final int ENERGY_PER_TURN = 3;
    /**
     * Minimum backpack slots gained on level up
     */
    private static final int MIN_SLOTS_PER_LEVEL = 3;
    /**
     * Maximum backpack slots gained on level up
     */
    private static final int MAX_SLOTS_PER_LEVEL = 4;
    private final String name;
    private final Backpack backpack;
    private final StatusEffectManager statusEffects;
    private int maxHealth;
    private int currentHealth;
    private int energy;
    private int mana;
    private int protection;
    private int level;
    private int experience;

    // ========== GETTERS ==========
    private int gold;

    /**
     * Creates a new hero with initial stats.
     *
     * @param name hero name
     */
    public Hero(String name) {
        this.name = name;
        this.maxHealth = INITIAL_MAX_HEALTH;
        this.currentHealth = INITIAL_MAX_HEALTH;
        this.energy = ENERGY_PER_TURN;
        this.mana = 0;
        this.protection = 0;
        this.level = 1;
        this.experience = 0;
        this.gold = 0;
        this.backpack = new Backpack();
        this.statusEffects = new StatusEffectManager();
    }

    /**
     * Returns the hero's name.
     *
     * @return the hero's name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the hero's maximum health points.
     *
     * @return maximum HP
     */
    public int getMaxHealth() {
        return maxHealth;
    }

    /**
     * Returns the hero's current health points.
     *
     * @return current HP
     */
    public int getCurrentHealth() {
        return currentHealth;
    }

    /**
     * Returns the hero's current energy.
     *
     * @return current energy
     */
    public int getEnergy() {
        return energy;
    }

    /**
     * Returns the hero's current mana.
     *
     * @return current mana
     */
    public int getMana() {
        return mana;
    }

    /**
     * Returns the hero's current protection level.
     *
     * @return current protection
     */
    public int getProtection() {
        return protection;
    }

    /**
     * Returns the hero's level.
     *
     * @return the level
     */
    public int getLevel() {
        return level;
    }

    /**
     * Returns the hero's accumulated experience.
     *
     * @return the experience
     */
    public int getExperience() {
        return experience;
    }

    // ========== HEALTH MANAGEMENT ==========

    /**
     * Returns the hero's backpack.
     *
     * @return the backpack
     */
    public Backpack getBackpack() {
        return backpack;
    }

    /**
     * Returns the hero's status effect manager.
     *
     * @return the status effect manager
     */
    public StatusEffectManager getStatusEffects() {
        return statusEffects;
    }

    /**
     * Inflicts damage to the hero.
     * <p>
     * Dodge can prevent damage. Protection (block) absorbs damage first.
     * Remaining damage is subtracted from the hero's health points.
     * </p>
     *
     * @param damage the damage to inflict
     * @return actual damage taken (after protection absorption)
     */
    public int takeDamage(int damage) {
        if (damage <= 0) return 0;

        // Try to dodge the damage
        if (statusEffects.tryDodge()) {
            return 0; // Damage dodged!
        }

        var effectiveDamage = damage;

        // Protection (block) absorbs damage
        if (protection > 0) {
            if (protection >= effectiveDamage) {
                protection -= effectiveDamage;
                return 0;
            } else {
                effectiveDamage -= protection;
                protection = 0;
            }
        }

        currentHealth = Math.max(0, currentHealth - effectiveDamage);
        return effectiveDamage;
    }

    /**
     * Inflicts true damage to the hero (ignores block and dodge).
     * <p>
     * This damage cannot be blocked or dodged. Used by effects like Poison.
     * </p>
     *
     * @param damage the damage to inflict
     * @return actual damage taken
     */
    public int takeTrueDamage(int damage) {
        if (damage <= 0) return 0;
        currentHealth = Math.max(0, currentHealth - damage);
        return damage;
    }

    /**
     * Heals the hero.
     * <p>
     * Health points cannot exceed the maximum.
     * </p>
     *
     * @param amount heal amount (ignored if negative or zero)
     */
    public void heal(int amount) {
        if (amount > 0) {
            currentHealth = Math.min(maxHealth, currentHealth + amount);
        }
    }

    // ========== ENERGY MANAGEMENT ==========

    /**
     * Checks if the hero is dead.
     *
     * @return {@code true} if the hero has no health points left
     */
    public boolean isDead() {
        return currentHealth <= 0;
    }

    /**
     * Checks if the hero is alive.
     *
     * @return {@code true} if the hero still has health points
     */
    public boolean isAlive() {
        return currentHealth > 0;
    }

    // ========== MANA MANAGEMENT ==========

    /**
     * Uses energy.
     *
     * @param amount amount of energy to use
     * @return {@code true} if energy was used, {@code false} if insufficient
     */
    public boolean useEnergy(int amount) {
        if (amount <= 0) return true;
        if (energy >= amount) {
            energy -= amount;
            return true;
        }
        return false;
    }

    /**
     * Adds energy to the hero.
     *
     * @param amount amount of energy to add (ignored if negative or zero)
     */
    public void addEnergy(int amount) {
        if (amount > 0) {
            energy += amount;
        }
    }

    // ========== PROTECTION MANAGEMENT ==========

    /**
     * Uses mana.
     *
     * @param amount amount of mana to use
     * @return {@code true} if mana was used, {@code false} if insufficient
     */
    public boolean useMana(int amount) {
        if (amount <= 0) return true;
        if (mana >= amount) {
            mana -= amount;
            return true;
        }
        return false;
    }

    /**
     * Adds mana to the hero.
     *
     * @param amount amount of mana to add (ignored if negative or zero)
     */
    public void addMana(int amount) {
        if (amount > 0) {
            mana += amount;
        }
    }

    // ========== EXPERIENCE MANAGEMENT ==========

    /**
     * Adds protection to the hero.
     *
     * @param amount amount of protection to add (ignored if negative or zero)
     */
    public void addProtection(int amount) {
        if (amount > 0) {
            protection += amount;
        }
    }

    /**
     * Resets protection to zero.
     */
    public void resetProtection() {
        protection = 0;
    }

    /**
     * Adds experience to the hero.
     * <p>
     * If accumulated experience reaches the required threshold, the hero levels up
     * and gains 3-4 additional backpack slots.
     * </p>
     *
     * @param xp experience points to add
     * @return {@code true} if the hero leveled up
     */
    public boolean addExperience(int xp) {
        if (xp <= 0) return false;

        experience += xp;
        var xpNeeded = getExperienceForNextLevel();

        if (experience >= xpNeeded) {
            experience -= xpNeeded;
            level++;

            // Expand backpack by 3-4 slots on level up
            var slotsToAdd = MIN_SLOTS_PER_LEVEL +
                    (int) (Math.random() * (MAX_SLOTS_PER_LEVEL - MIN_SLOTS_PER_LEVEL + 1));
            var actuallyAdded = backpack.expand(slotsToAdd);

            // Also increase max health slightly
            maxHealth += 5;
            currentHealth = Math.min(currentHealth + 5, maxHealth);

            return true;
        }
        return false;
    }

    /**
     * Gets the number of backpack slots that will be added on next level up.
     *
     * @return the slot range (3-4)
     */
    public String getNextLevelBackpackBonus() {
        return MIN_SLOTS_PER_LEVEL + "-" + MAX_SLOTS_PER_LEVEL + " slots";
    }

    /**
     * Calculates the experience needed to reach the next level.
     *
     * @return XP needed for the next level
     */
    public int getExperienceForNextLevel() {
        return level * 10;
    }

    // ========== GOLD MANAGEMENT ==========

    /**
     * Returns the hero's current gold amount.
     *
     * @return gold amount
     */
    public int getGoldAmount() {
        return gold;
    }

    /**
     * Adds gold to the hero.
     *
     * @param amount amount to add (ignored if negative or zero)
     */
    public void addGold(int amount) {
        if (amount > 0) {
            this.gold += amount;
        }
    }

    /**
     * Withdraws gold from the hero.
     *
     * @param amount amount to withdraw
     * @return {@code true} if withdrawal succeeded
     */
    public boolean spendGold(int amount) {
        if (amount > 0 && this.gold >= amount) {
            this.gold -= amount;
            return true;
        }
        return false;
    }

    // ========== TURN PREPARATION ==========

    /**
     * Prepares the hero for a new combat turn.
     * <p>
     * This method:
     * <ul>
     *   <li>Restores the hero's energy</li>
     *   <li>Resets protection</li>
     *   <li>Applies passive armor protection</li>
     *   <li>Resets items for the new turn</li>
     * </ul>
     * </p>
     */
    public void prepareForNewTurn() {
        energy = ENERGY_PER_TURN;
        protection = 0;

        // Calculate passive armor protection
        var passiveProtection = backpack.getAllItems().stream()
                .filter(item -> item instanceof Armor)
                .mapToInt(item -> ((Armor) item).getPassiveProtection())
                .sum();
        addProtection(passiveProtection);

        // Reset items for new turn
        for (var item : backpack.getAllItems()) {
            if (item instanceof Usable usable) {
                usable.resetForNewTurn();
            }
        }
    }

    /**
     * Prepares the hero for a new combat.
     * <p>
     * This method:
     * <ul>
     *   <li>Restores the hero's energy</li>
     *   <li>Resets protection</li>
     *   <li>Calculates total available mana</li>
     *   <li>Recharges mana stones</li>
     *   <li>Applies passive armor protection</li>
     *   <li>Resets all items</li>
     * </ul>
     * </p>
     */
    public void prepareForNewCombat() {
        energy = ENERGY_PER_TURN;
        protection = 0;

        // Calculate available mana
        mana = backpack.getAllItems().stream()
                .filter(item -> item instanceof ManaStone)
                .mapToInt(item -> ((ManaStone) item).getManaProvided())
                .sum();

        // Recharge mana stones
        for (var item : backpack.getAllItems()) {
            if (item instanceof ManaStone manaStone) {
                manaStone.recharge();
            }
            if (item instanceof Usable usable) {
                usable.resetForNewCombat();
            }
        }

        // Calculate passive armor protection
        var passiveProtection = backpack.getAllItems().stream()
                .filter(item -> item instanceof Armor)
                .mapToInt(item -> ((Armor) item).getPassiveProtection())
                .sum();
        addProtection(passiveProtection);
    }

    /**
     * Checks if the hero can use an item.
     * <p>
     * The item can be used if:
     * <ul>
     *   <li>It is a Usable item</li>
     *   <li>The item can be used (not consumed, max uses not reached)</li>
     *   <li>The hero has enough energy</li>
     *   <li>The hero has enough mana</li>
     * </ul>
     * </p>
     *
     * @param item the item to use
     * @return {@code true} if the item can be used
     */
    public boolean canUseItem(Item item) {
        if (!(item instanceof Usable usable)) {
            return false;
        }

        if (!item.canBeUsed()) {
            return false;
        }

        if (energy < usable.getEnergyCost()) {
            return false;
        }

        return mana >= usable.getManaCost();
    }

    @Override
    public String toString() {
        return String.format("%s (Lv.%d) - HP: %d/%d - Energy: %d - Mana: %d - Protection: %d",
                name, level, currentHealth, maxHealth, energy, mana, protection);
    }
}