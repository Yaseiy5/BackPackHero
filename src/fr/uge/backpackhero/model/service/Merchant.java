package fr.uge.backpackhero.model.service;

import fr.uge.backpackhero.model.Hero;
import fr.uge.backpackhero.model.item.Item;
import fr.uge.backpackhero.model.item.ItemFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Merchant service.
 * <p>
 * The merchant allows the hero to buy and sell equipment
 * in exchange for gold.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class Merchant {

    private final List<Item> inventory;

    /**
     * Creates a new merchant with a random inventory.
     */
    public Merchant() {
        this.inventory = new ArrayList<>();
        generateInventory();
    }

    /**
     * Generates the merchant's inventory.
     */
    private void generateInventory() {
        inventory.add(ItemFactory.createIronSword());
        inventory.add(ItemFactory.createIronShield());
        inventory.add(ItemFactory.createDart());
        inventory.add(ItemFactory.createSmallManaStone());
        inventory.add(ItemFactory.createFireWand());
        inventory.add(ItemFactory.createRation());
        inventory.add(ItemFactory.createSmallHealthStone());
        inventory.add(ItemFactory.createSmallEnergyStone());
    }

    /**
     * Returns the merchant's inventory.
     *
     * @return the list of items for sale
     */
    public List<Item> getInventory() {
        return new ArrayList<>(inventory);
    }

    /**
     * Checks if the hero can buy an item.
     *
     * @param hero the hero
     * @param item the item to buy
     * @return {@code true} if purchase is possible
     */
    public boolean canBuy(Hero hero, Item item) {
        if (!inventory.contains(item)) {
            return false;
        }
        return hero.getGoldAmount() >= item.getBuyPrice();
    }

    /**
     * Allows the hero to buy an item.
     *
     * @param hero the hero
     * @param item the item to buy
     * @param row  row to place the item in the backpack
     * @param col  column to place the item in the backpack
     * @return {@code true} if purchase was successful
     */
    public boolean buy(Hero hero, Item item, int row, int col) {
        if (!canBuy(hero, item)) {
            return false;
        }

        if (!hero.getBackpack().canPlace(item, row, col)) {
            return false;
        }

        // Take the gold
        if (!hero.spendGold(item.getBuyPrice())) {
            return false;
        }

        // Place the item
        hero.getBackpack().place(item, row, col);
        inventory.remove(item);

        return true;
    }

    /**
     * Checks if the hero can sell an item.
     *
     * @param hero the hero
     * @param item the item to sell
     * @return {@code true} if sale is possible
     */
    public boolean canSell(Hero hero, Item item) {
        return hero.getBackpack().getAllItems().contains(item);
    }

    /**
     * Allows the hero to sell an item.
     *
     * @param hero the hero
     * @param item the item to sell
     * @return {@code true} if sale was successful
     */
    public boolean sell(Hero hero, Item item) {
        if (!canSell(hero, item)) {
            return false;
        }

        // Remove the item from the backpack
        if (!hero.getBackpack().remove(item)) {
            return false;
        }

        // Add the gold
        hero.addGold(item.getSellPrice());

        return true;
    }
}