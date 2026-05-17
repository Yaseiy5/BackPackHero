package fr.uge.backpackhero.model.combat;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Manages status effects for a combatant (hero or enemy).
 * <p>
 * This class tracks all active status effects, handles stacking,
 * and calculates combat modifiers according to Backpack Hero rules.
 * All status effect stacks decrease by 1 every turn.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class StatusEffectManager {

    private final Map<StatusEffect, ActiveStatusEffect> effects;

    /**
     * Creates a new status effect manager.
     */
    public StatusEffectManager() {
        this.effects = new EnumMap<>(StatusEffect.class);
    }

    /**
     * Applies a status effect with the given number of stacks.
     * <p>
     * If the effect already exists, stacks are added.
     * </p>
     *
     * @param effect the effect type to apply
     * @param stacks number of stacks to apply
     */
    public void apply(StatusEffect effect, int stacks) {
        if (stacks <= 0) return;

        if (effects.containsKey(effect)) {
            effects.get(effect).addStacks(stacks);
        } else {
            effects.put(effect, new ActiveStatusEffect(effect, stacks));
        }
    }

    /**
     * Removes a status effect completely.
     *
     * @param effect the effect to remove
     * @return {@code true} if the effect was removed
     */
    public boolean remove(StatusEffect effect) {
        return effects.remove(effect) != null;
    }

    /**
     * Clears all status effects.
     */
    public void clearAll() {
        effects.clear();
    }

    /**
     * Clears all debuff effects.
     */
    public void clearDebuffs() {
        effects.entrySet().removeIf(e -> e.getKey().isDebuff());
    }

    /**
     * Clears all buff effects.
     */
    public void clearBuffs() {
        effects.entrySet().removeIf(e -> e.getKey().isBuff());
    }

    /**
     * Checks if a specific effect is active.
     *
     * @param effect the effect to check
     * @return {@code true} if the effect is active
     */
    public boolean hasEffect(StatusEffect effect) {
        return effects.containsKey(effect);
    }

    /**
     * Gets the active instance of a specific effect.
     *
     * @param effect the effect type
     * @return the active effect, or {@code null} if not present
     */
    public ActiveStatusEffect getEffect(StatusEffect effect) {
        return effects.get(effect);
    }

    /**
     * Gets the number of stacks for a specific effect.
     *
     * @param effect the effect type
     * @return the number of stacks, or 0 if not present
     */
    public int getStacks(StatusEffect effect) {
        var active = effects.get(effect);
        return active != null ? active.getStacks() : 0;
    }

    /**
     * Gets all active effects.
     *
     * @return list of all active effects
     */
    public List<ActiveStatusEffect> getAllEffects() {
        return new ArrayList<>(effects.values());
    }

    /**
     * Processes start-of-turn effects and returns results.
     * <p>
     * Effects processed at start of turn:
     * - Burn: deals X damage
     * - Regen: heals X HP
     * </p>
     *
     * @return list of effect results
     */
    public List<EffectResult> processStartOfTurn() {
        var results = new ArrayList<EffectResult>();

        // Process Burn - deals X damage at start of turn
        if (hasEffect(StatusEffect.BURN)) {
            var burn = getEffect(StatusEffect.BURN);
            results.add(new EffectResult(StatusEffect.BURN,
                    EffectResultType.DAMAGE, burn.calculateDamage()));
        }

        // Process Regen - heals X HP at start of turn
        if (hasEffect(StatusEffect.REGEN)) {
            var regen = getEffect(StatusEffect.REGEN);
            results.add(new EffectResult(StatusEffect.REGEN,
                    EffectResultType.HEALING, regen.calculateHealing()));
        }

        return results;
    }

    /**
     * Processes end-of-turn effects and decreases all stacks by 1.
     * <p>
     * Effects processed at end of turn:
     * - Poison: deals X damage (ignores block and dodge)
     * Then all effect stacks decrease by 1.
     * </p>
     *
     * @return list of effect results
     */
    public List<EffectResult> processEndOfTurn() {
        var results = new ArrayList<EffectResult>();
        var expired = new ArrayList<StatusEffect>();

        // Process Poison - deals X damage at end of turn (ignores block and dodge)
        if (hasEffect(StatusEffect.POISON)) {
            var poison = getEffect(StatusEffect.POISON);
            results.add(new EffectResult(StatusEffect.POISON,
                    EffectResultType.DAMAGE_IGNORES_BLOCK, poison.calculateDamage()));
        }

        // Tick all effects (decrease stacks by 1) and collect expired ones
        for (var entry : effects.entrySet()) {
            if (entry.getValue().tick()) {
                expired.add(entry.getKey());
                results.add(new EffectResult(entry.getKey(),
                        EffectResultType.EXPIRED, 0));
            }
        }

        // Remove expired effects
        expired.forEach(effects::remove);

        return results;
    }

    /**
     * Gets the total weapon damage modifier from all effects.
     * Rage adds X damage, Weak subtracts X damage.
     *
     * @return total damage modifier
     */
    public int getTotalWeaponDamageModifier() {
        return effects.values().stream()
                .mapToInt(ActiveStatusEffect::getWeaponDamageModifier)
                .sum();
    }

    /**
     * Gets the total block modifier from all effects.
     * Haste adds X block, Slow subtracts X block.
     *
     * @return total block modifier
     */
    public int getTotalBlockModifier() {
        return effects.values().stream()
                .mapToInt(ActiveStatusEffect::getBlockModifier)
                .sum();
    }

    /**
     * Gets the projectile damage reduction percentage.
     * Tough Hide reduces projectile damage by 50%.
     *
     * @return damage reduction as percentage (0.0 to 1.0)
     */
    public double getProjectileDamageReduction() {
        if (hasEffect(StatusEffect.TOUGH_HIDE)) {
            return 0.5;
        }
        return 0.0;
    }

    /**
     * Attempts to dodge incoming damage.
     * Dodge can prevent damage up to X times.
     *
     * @return {@code true} if the damage was dodged
     */
    public boolean tryDodge() {
        if (hasEffect(StatusEffect.DODGE)) {
            var dodge = getEffect(StatusEffect.DODGE);
            if (dodge.consumeStack()) {
                // Remove if no stacks left
                if (dodge.getStacks() <= 0) {
                    effects.remove(StatusEffect.DODGE);
                }
                return true;
            }
        }
        return false;
    }

    /**
     * Calculates final weapon damage after applying status effects.
     *
     * @param baseDamage the base weapon damage
     * @return the modified damage (minimum 0)
     */
    public int calculateWeaponDamage(int baseDamage) {
        var modifier = getTotalWeaponDamageModifier();
        return Math.max(0, baseDamage + modifier);
    }

    /**
     * Calculates final block value after applying status effects.
     *
     * @param baseBlock the base block value
     * @return the modified block (minimum 0)
     */
    public int calculateBlock(int baseBlock) {
        var modifier = getTotalBlockModifier();
        return Math.max(0, baseBlock + modifier);
    }

    /**
     * Calculates projectile damage after applying Tough Hide.
     *
     * @param baseDamage the base projectile damage
     * @return the reduced damage
     */
    public int calculateProjectileDamage(int baseDamage) {
        var reduction = getProjectileDamageReduction();
        return (int) (baseDamage * (1.0 - reduction));
    }

    /**
     * Types of effect results.
     */
    public enum EffectResultType {
        /**
         * Normal damage (can be blocked/dodged)
         */
        DAMAGE,
        /**
         * Damage that ignores block and dodge (like Poison)
         */
        DAMAGE_IGNORES_BLOCK,
        /**
         * Healing
         */
        HEALING,
        /**
         * Effect has expired
         */
        EXPIRED
    }

    /**
     * Record representing the result of a status effect processing.
     *
     * @param effect the effect that triggered
     * @param type   the type of result
     * @param value  the numerical value (damage, healing, etc.)
     */
    public record EffectResult(StatusEffect effect, EffectResultType type, int value) {
    }
}