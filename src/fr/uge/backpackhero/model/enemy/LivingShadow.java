package fr.uge.backpackhero.model.enemy;

import fr.uge.backpackhero.model.Hero;

import java.util.Random;

/**
 * Living Shadow - a mysterious enemy that occasionally skips turns.
 * <p>
 * The Living Shadow is unpredictable. It sometimes phases out
 * and passes its turn, but when it attacks, it hits hard.
 * </p>
 * <p>
 * Stats: 50 HP, 25 XP, occasionally passes turn, Curse: Big
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class LivingShadow extends Enemy {

    private static final Random RANDOM = new Random();

    /**
     * Maximum health
     */
    private static final int MAX_HEALTH = 50;

    /**
     * Experience granted on death
     */
    private static final int XP_VALUE = 25;

    /**
     * Gold dropped on death
     */
    private static final int GOLD_DROP = 20;

    /**
     * Minimum attack damage
     */
    private static final int MIN_ATTACK = 10;

    /**
     * Maximum attack damage
     */
    private static final int MAX_ATTACK = 15;

    /**
     * Chance to skip turn (phase out)
     */
    private static final double PHASE_OUT_CHANCE = 0.25;

    /**
     * Whether the shadow is phased out this turn
     */
    private boolean phasedOut;

    /**
     * Creates a new Living Shadow.
     */
    public LivingShadow() {
        super("Living Shadow", MAX_HEALTH, XP_VALUE, GOLD_DROP);
        this.phasedOut = false;
    }

    /**
     * {@inheritDoc}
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
        return 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDefenseRange() {
        return "0";
    }

    /**
     * Returns whether the shadow is currently phased out.
     *
     * @return true if phased out
     */
    public boolean isPhasedOut() {
        return phasedOut;
    }

    /**
     * {@inheritDoc}
     * <p>
     * The Living Shadow may randomly phase out and skip its turn.
     * </p>
     */
    @Override
    public void decideNextAction() {
        // Check if phasing out this turn
        phasedOut = RANDOM.nextDouble() < PHASE_OUT_CHANCE;

        if (!phasedOut) {
            setNextAction(EnemyAction.ATTACK);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * If phased out, the shadow does nothing.
     * </p>
     */
    @Override
    public void executeAction(Hero hero) {
        if (phasedOut) {
            // Do nothing - phased out
            return;
        }
        super.executeAction(hero);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getNextActionDescription() {
        if (phasedOut) {
            return "Phased Out (skips turn)";
        }
        return super.getNextActionDescription();
    }

    /**
     * Returns the curse type this enemy inflicts.
     *
     * @return "BIG" curse type identifier
     */
    public String getCurseType() {
        return "BIG";
    }
}