package fr.uge.backpackhero.model.service;

import fr.uge.backpackhero.model.Hero;

/**
 * Healer service.
 * <p>
 * The healer allows the hero to restore health points
 * in exchange for gold.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class Healer {

    /**
     * Gold cost per HP healed
     */
    private static final int COST_PER_HP = 2;

    /**
     * Creates a new healer.
     */
    public Healer() {
    }

    /**
     * Returns the cost to heal a certain amount of HP.
     *
     * @param amount amount of HP to heal
     * @return the gold cost
     */
    public int getCost(int amount) {
        return amount * COST_PER_HP;
    }

    /**
     * Returns the cost to fully heal the hero.
     *
     * @param hero the hero
     * @return the gold cost for a full heal
     */
    public int getFullHealCost(Hero hero) {
        var missingHealth = hero.getMaxHealth() - hero.getCurrentHealth();
        return getCost(missingHealth);
    }

    /**
     * Returns the maximum amount of HP the hero can afford to heal.
     *
     * @param hero the hero
     * @return the maximum affordable heal amount
     */
    public int getMaxAffordableHeal(Hero hero) {
        var goldAmount = hero.getGoldAmount();
        var missingHealth = hero.getMaxHealth() - hero.getCurrentHealth();
        var maxFromGold = goldAmount / COST_PER_HP;
        return Math.min(maxFromGold, missingHealth);
    }

    /**
     * Checks if the hero can be healed.
     *
     * @param hero   the hero
     * @param amount amount of HP to heal
     * @return {@code true} if healing is possible
     */
    public boolean canHeal(Hero hero, int amount) {
        if (amount <= 0) {
            return false;
        }

        var missingHealth = hero.getMaxHealth() - hero.getCurrentHealth();
        if (amount > missingHealth) {
            return false;
        }

        var cost = getCost(amount);
        return hero.getGoldAmount() >= cost;
    }

    /**
     * Heals the hero.
     *
     * @param hero   the hero to heal
     * @param amount amount of HP to restore
     * @return {@code true} if healing was successful
     */
    public boolean heal(Hero hero, int amount) {
        if (!canHeal(hero, amount)) {
            return false;
        }

        var cost = getCost(amount);
        if (!hero.spendGold(cost)) {
            return false;
        }

        hero.heal(amount);
        return true;
    }

    /**
     * Fully heals the hero.
     *
     * @param hero the hero to heal
     * @return {@code true} if full healing was successful
     */
    public boolean fullHeal(Hero hero) {
        var missingHealth = hero.getMaxHealth() - hero.getCurrentHealth();
        return heal(hero, missingHealth);
    }
}