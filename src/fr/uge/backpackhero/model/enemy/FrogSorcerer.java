package fr.uge.backpackhero.model.enemy;

import fr.uge.backpackhero.model.Hero;
import fr.uge.backpackhero.model.combat.StatusEffect;

/**
 * Frog Sorcerer - a magical enemy that uses poison and curses.
 * <p>
 * The Frog Sorcerer does not deal direct damage. Instead, it applies
 * poison and slow effects, and can curse the hero.
 * </p>
 * <p>
 * Stats: 45 HP, 8 XP, Poison: 4, Curse: Slime, Slow
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class FrogSorcerer extends Enemy {

    /**
     * Maximum health
     */
    private static final int MAX_HEALTH = 45;

    /**
     * Experience granted on death
     */
    private static final int XP_VALUE = 8;

    /**
     * Gold dropped on death
     */
    private static final int GOLD_DROP = 15;

    /**
     * Poison stacks applied per attack
     */
    private static final int POISON_STACKS = 4;

    /**
     * Slow stacks applied per attack
     */
    private static final int SLOW_STACKS = 2;

    /**
     * Creates a new Frog Sorcerer.
     */
    public FrogSorcerer() {
        super("Frog Sorcerer", MAX_HEALTH, XP_VALUE, GOLD_DROP);
    }

    /**
     * {@inheritDoc}
     * <p>
     * The Frog Sorcerer deals no direct damage - only poison.
     * </p>
     */
    @Override
    public int getAttackDamage() {
        return 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getAttackRange() {
        return "Poison " + POISON_STACKS;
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
     * Returns the poison stacks applied per attack.
     *
     * @return poison stacks
     */
    public int getPoisonStacks() {
        return POISON_STACKS;
    }

    /**
     * Returns the slow stacks applied per attack.
     *
     * @return slow stacks
     */
    public int getSlowStacks() {
        return SLOW_STACKS;
    }

    /**
     * {@inheritDoc}
     * <p>
     * The Frog Sorcerer applies poison and slow instead of dealing damage.
     * </p>
     */
    @Override
    public void executeAction(Hero hero) {
        // Always cast - apply poison and slow to hero
        hero.getStatusEffects().apply(StatusEffect.POISON, POISON_STACKS);
        hero.getStatusEffects().apply(StatusEffect.SLOW, SLOW_STACKS);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getNextActionDescription() {
        return "Cast (+" + POISON_STACKS + " poison, +" + SLOW_STACKS + " slow)";
    }

    /**
     * {@inheritDoc}
     * <p>
     * Frog Sorcerer always casts spells.
     * </p>
     */
    @Override
    public void decideNextAction() {
        setNextAction(EnemyAction.ATTACK);
    }

    /**
     * Returns the curse type this enemy inflicts.
     *
     * @return "SLIME" curse type identifier
     */
    public String getCurseType() {
        return "SLIME";
    }
}