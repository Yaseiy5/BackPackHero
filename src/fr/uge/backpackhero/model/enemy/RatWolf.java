package fr.uge.backpackhero.model.enemy;

import java.util.Random;

/**
 * Rat-wolf, a standard enemy.
 * <p>
 * The rat-wolf is stronger than the small rat-wolf. It deals more damage
 * and has higher health.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class RatWolf extends Enemy {

    private static final Random RANDOM = new Random();

    /**
     * Maximum health of the rat-wolf
     */
    private static final int MAX_HEALTH = 45;

    /**
     * Minimum attack damage
     */
    private static final int MIN_ATTACK = 7;

    /**
     * Maximum attack damage
     */
    private static final int MAX_ATTACK = 9;

    /**
     * Minimum protection when defending
     */
    private static final int MIN_DEFENSE = 13;

    /**
     * Maximum protection when defending
     */
    private static final int MAX_DEFENSE = 16;

    /**
     * Experience granted on death
     */
    private static final int XP_VALUE = 6;

    /**
     * Gold dropped on death
     */
    private static final int GOLD_DROP = 10;

    /**
     * Creates a new RatWolf.
     */
    public RatWolf() {
        super("Rat-Wolf", MAX_HEALTH, XP_VALUE, GOLD_DROP);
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
     * Returns a random value between 13 and 16.
     */
    @Override
    public int getDefenseValue() {
        return MIN_DEFENSE + RANDOM.nextInt(MAX_DEFENSE - MIN_DEFENSE + 1);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDefenseRange() {
        return MIN_DEFENSE + "-" + MAX_DEFENSE;
    }
}