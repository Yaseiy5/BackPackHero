package fr.uge.backpackhero.model.item.weapon;

import fr.uge.backpackhero.model.Backpack;
import fr.uge.backpackhero.model.combat.CombatContext;
import fr.uge.backpackhero.model.item.AdjacencyBonus;

/**
 * Shiv - a small, fast weapon with no energy cost but limited uses per turn.
 * <p>
 * Shivs are weak but can be used for free (0 energy).
 * They can only be used once per turn.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class Shiv extends Weapon implements AdjacencyBonus {

    private final int maxUsesPerTurn;
    private int usesThisTurn;

    /**
     * Creates a shiv.
     *
     * @param name           weapon name
     * @param width          weapon width
     * @param height         weapon height
     * @param rarity         weapon rarity
     * @param basePrice      weapon base price
     * @param damage         damage dealt
     * @param maxUsesPerTurn maximum uses per turn
     */
    public Shiv(String name, int width, int height, Rarity rarity,
                int basePrice, int damage, int maxUsesPerTurn) {
        super(name, width, height, rarity, basePrice, damage, 0); // 0 energy cost
        this.maxUsesPerTurn = maxUsesPerTurn;
        this.usesThisTurn = 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getMaxUsesPerTurn() {
        return maxUsesPerTurn;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean canBeUsed() {
        return usesThisTurn < maxUsesPerTurn;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Shivs gain +1 damage for each adjacent shiv.
     * </p>
     */
    @Override
    public int getAdjacencyDamageBonus(Backpack backpack) {
        return backpack.countAdjacentOfType(this, Shiv.class);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void use(CombatContext context) {
        if (canBeUsed()) {
            var totalDamage = getDamage() + getAdjacencyDamageBonus(context.getHero().getBackpack());
            context.dealDamageToTarget(totalDamage);
            usesThisTurn++;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void resetForNewTurn() {
        usesThisTurn = 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void resetForNewCombat() {
        usesThisTurn = 0;
    }
}