package fr.uge.backpackhero.model.enemy;

import fr.uge.backpackhero.model.combat.StatusEffect;

import java.util.Random;

/**
 * Lil Bee - a small bee summoned by the Queen Bee.
 * <p>
 * The Lil Bee is weaker but gains rage when the hero uses items.
 * This makes it progressively more dangerous as combat continues.
 * </p>
 * <p>
 * Stats: 16 HP, 4 XP, 7-13 attack, 14 shield
 * Special: +1 rage when hero uses items
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class LilBee extends Enemy {

    private static final Random RANDOM = new Random();

    /**
     * Maximum health
     */
    private static final int MAX_HEALTH = 16;

    /**
     * Experience granted on death
     */
    private static final int XP_VALUE = 4;

    /**
     * Gold dropped on death
     */
    private static final int GOLD_DROP = 5;

    /**
     * Minimum attack damage
     */
    private static final int MIN_ATTACK = 7;

    /**
     * Maximum attack damage
     */
    private static final int MAX_ATTACK = 13;

    /**
     * Protection when defending
     */
    private static final int DEFENSE_VALUE = 14;

    /**
     * Creates a new Lil Bee.
     */
    public LilBee() {
        super("Lil Bee", MAX_HEALTH, XP_VALUE, GOLD_DROP);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getAttackDamage() {
        var baseDamage = MIN_ATTACK + RANDOM.nextInt(MAX_ATTACK - MIN_ATTACK + 1);
        // Apply rage bonus
        var rageBonus = getStatusEffects().getStacks(StatusEffect.RAGE);
        return baseDamage + rageBonus;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getAttackRange() {
        var rageBonus = getStatusEffects().getStacks(StatusEffect.RAGE);
        if (rageBonus > 0) {
            return (MIN_ATTACK + rageBonus) + "-" + (MAX_ATTACK + rageBonus) + " (+" + rageBonus + " rage)";
        }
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

    /**
     * Called when the hero uses an item. Adds +1 rage to this bee.
     */
    public void onHeroItemUsed() {
        getStatusEffects().apply(StatusEffect.RAGE, 1);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Lil Bee always tries to defend on its first turn.
     * </p>
     */
    @Override
    public void decideNextAction() {
        // 50/50 attack or defend
        super.decideNextAction();
    }
}