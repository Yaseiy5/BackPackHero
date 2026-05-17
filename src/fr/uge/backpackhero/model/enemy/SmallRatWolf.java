package fr.uge.backpackhero.model.enemy;

import java.util.Random;

/**
 * Small rat-wolf, a weak enemy.
 * <p>
 * The small rat-wolf is a basic enemy the hero will meet early in the
 * adventure. It is relatively easy to defeat.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class SmallRatWolf extends Enemy {

    private static final Random RANDOM = new Random();

    /**
     * Maximum health of the small rat-wolf
     */
    private static final int MAX_HEALTH = 32;

    /**
     * Minimum attack damage
     */
    private static final int MIN_ATTACK = 7;

    /**
     * Maximum attack damage
     */
    private static final int MAX_ATTACK = 9;

    /**
     * Protection granted when defending
     */
    private static final int DEFENSE_VALUE = 14;

    /**
     * Experience granted on death
     */
    private static final int XP_VALUE = 6;

    /**
     * Gold dropped on death
     */
    private static final int GOLD_DROP = 5;

    /**
     * Creates a new SmallRatWolf.
     */
    public SmallRatWolf() {
        super("Small Rat-Wolf", MAX_HEALTH, XP_VALUE, GOLD_DROP);
    }

    /**
     * {@inheritDoc}
     * Returns a random value between 7 and 9.
     */
    @Override
    public int getAttackDamage() {
        return MIN_ATTACK + RANDOM.nextInt(MAX_ATTACK - MIN_ATTACK + 1);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getAttackRange() {
        return MIN_ATTACK + "-" + MAX_ATTACK;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getDefenseValue() {
        return DEFENSE_VALUE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDefenseRange() {
        return String.valueOf(DEFENSE_VALUE);
    }
}