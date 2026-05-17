package fr.uge.backpackhero.model.item.weapon;

import fr.uge.backpackhero.model.Backpack;
import fr.uge.backpackhero.model.combat.CombatContext;
import fr.uge.backpackhero.model.combat.StatusEffect;
import fr.uge.backpackhero.model.item.AdjacencyBonus;

/**
 * Dagger - a weapon that deals damage and applies poison.
 * <p>
 * Daggers can only be used once per turn but deal damage and apply poison.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class Dagger extends Weapon implements AdjacencyBonus {

    private final int poisonStacks;
    private final int maxUsesPerTurn;
    private int usesThisTurn;

    /**
     * Creates a dagger.
     *
     * @param name           weapon name
     * @param width          weapon width
     * @param height         weapon height
     * @param rarity         weapon rarity
     * @param basePrice      weapon base price
     * @param damage         damage dealt
     * @param energyCost     energy cost to use
     * @param poisonStacks   poison stacks to apply
     * @param maxUsesPerTurn maximum uses per turn
     */
    public Dagger(String name, int width, int height, Rarity rarity,
                  int basePrice, int damage, int energyCost,
                  int poisonStacks, int maxUsesPerTurn) {
        super(name, width, height, rarity, basePrice, damage, energyCost);
        this.poisonStacks = poisonStacks;
        this.maxUsesPerTurn = maxUsesPerTurn;
        this.usesThisTurn = 0;
    }

    /**
     * Returns the poison stacks applied on hit.
     *
     * @return poison stacks
     */
    public int getPoisonStacks() {
        return poisonStacks;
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
     * Daggers gain +1 damage for each adjacent dagger.
     * </p>
     */
    @Override
    public int getAdjacencyDamageBonus(Backpack backpack) {
        return backpack.countAdjacentOfType(this, Dagger.class);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Deals damage and applies poison to the target.
     * </p>
     */
    @Override
    public void use(CombatContext context) {
        if (canBeUsed()) {
            int totalDamage = getDamage() + getAdjacencyDamageBonus(context.getHero().getBackpack());
            context.dealDamageToTarget(totalDamage);

            if (poisonStacks > 0) {
                context.applyEffectToTarget(StatusEffect.POISON, poisonStacks);
            }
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