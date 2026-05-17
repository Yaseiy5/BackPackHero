package fr.uge.backpackhero.model.enemy;

import fr.uge.backpackhero.model.Hero;
import fr.uge.backpackhero.model.combat.StatusEffect;

import java.util.Random;

/**
 * Queen Bee - a boss-like enemy that summons minions.
 * <p>
 * The Queen Bee is a powerful enemy that can summon Lil Bees
 * to fight alongside her. She also applies poison.
 * </p>
 * <p>
 * Stats: 74 HP, 20 XP, 15 attack, Summon: Lil Bee, Poison: 1
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class QueenBee extends Enemy {

    private static final Random RANDOM = new Random();

    /**
     * Maximum health
     */
    private static final int MAX_HEALTH = 74;

    /**
     * Experience granted on death
     */
    private static final int XP_VALUE = 20;

    /**
     * Gold dropped on death
     */
    private static final int GOLD_DROP = 25;

    /**
     * Base attack damage
     */
    private static final int ATTACK_DAMAGE = 15;

    /**
     * Poison stacks applied per attack
     */
    private static final int POISON_STACKS = 1;

    /**
     * Chance to summon a Lil Bee instead of attacking
     */
    private static final double SUMMON_CHANCE = 0.3;

    /**
     * Whether the queen will summon this turn
     */
    private boolean willSummon;

    /**
     * Callback for summoning a new bee
     */
    private Runnable summonCallback;

    /**
     * Creates a new Queen Bee.
     */
    public QueenBee() {
        super("Queen Bee", MAX_HEALTH, XP_VALUE, GOLD_DROP);
        this.willSummon = false;
    }

    /**
     * Sets the callback for when the queen summons a Lil Bee.
     *
     * @param callback the summon callback
     */
    public void setSummonCallback(Runnable callback) {
        this.summonCallback = callback;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getAttackDamage() {
        return ATTACK_DAMAGE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getAttackRange() {
        return String.valueOf(ATTACK_DAMAGE);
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
     * Returns whether the queen will summon this turn.
     *
     * @return true if summoning
     */
    public boolean willSummon() {
        return willSummon;
    }

    /**
     * {@inheritDoc}
     * <p>
     * The Queen Bee may choose to summon a Lil Bee instead of attacking.
     * </p>
     */
    @Override
    public void decideNextAction() {
        willSummon = RANDOM.nextDouble() < SUMMON_CHANCE;

        if (!willSummon) {
            setNextAction(EnemyAction.ATTACK);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Attacks deal damage and apply poison. Can also summon.
     * </p>
     */
    @Override
    public void executeAction(Hero hero) {
        if (willSummon) {
            // Summon a Lil Bee
            if (summonCallback != null) {
                summonCallback.run();
            }
            return;
        }

        // Attack - deal damage and apply poison
        hero.takeDamage(getAttackDamage());
        hero.getStatusEffects().apply(StatusEffect.POISON, POISON_STACKS);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getNextActionDescription() {
        if (willSummon) {
            return "Summon Lil Bee";
        }
        return "Sting (" + ATTACK_DAMAGE + " damage + " + POISON_STACKS + " poison)";
    }
}