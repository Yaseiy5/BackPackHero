package fr.uge.backpackhero.model.item;

import fr.uge.backpackhero.model.Backpack;

/**
 * Interface for items that gain bonuses from adjacent items in the backpack.
 * <p>
 * Items implementing this interface can have their stats modified
 * based on what items are placed next to them in the backpack grid.
 * This creates strategic depth in item placement.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public interface AdjacencyBonus {

    /**
     * Calculates the bonus damage from adjacent items.
     *
     * @param backpack the backpack to check for adjacent items
     * @return additional damage (can be 0)
     */
    default int getAdjacencyDamageBonus(Backpack backpack) {
        return 0;
    }

    /**
     * Calculates the bonus protection from adjacent items.
     *
     * @param backpack the backpack to check for adjacent items
     * @return additional protection (can be 0)
     */
    default int getAdjacencyProtectionBonus(Backpack backpack) {
        return 0;
    }

    /**
     * Calculates the bonus healing from adjacent items.
     *
     * @param backpack the backpack to check for adjacent items
     * @return additional healing (can be 0)
     */
    default int getAdjacencyHealingBonus(Backpack backpack) {
        return 0;
    }

    /**
     * Calculates the energy cost reduction from adjacent items.
     *
     * @param backpack the backpack to check for adjacent items
     * @return energy cost reduction (positive = costs less)
     */
    default int getAdjacencyEnergyCostReduction(Backpack backpack) {
        return 0;
    }

    /**
     * Generates a description of the current adjacency bonuses.
     *
     * @param backpack the backpack to check
     * @return description of active bonuses, or empty string if none
     */
    default String getAdjacencyBonusDescription(Backpack backpack) {
        var sb = new StringBuilder();

        var damageBonus = getAdjacencyDamageBonus(backpack);
        if (damageBonus > 0) {
            sb.append("+").append(damageBonus).append(" damage ");
        }

        var protectionBonus = getAdjacencyProtectionBonus(backpack);
        if (protectionBonus > 0) {
            sb.append("+").append(protectionBonus).append(" protection ");
        }

        var healingBonus = getAdjacencyHealingBonus(backpack);
        if (healingBonus > 0) {
            sb.append("+").append(healingBonus).append(" healing ");
        }

        var energyReduction = getAdjacencyEnergyCostReduction(backpack);
        if (energyReduction > 0) {
            sb.append("-").append(energyReduction).append(" energy ");
        }

        return sb.toString().trim();
    }
}