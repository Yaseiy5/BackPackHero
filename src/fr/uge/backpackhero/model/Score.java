package fr.uge.backpackhero.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a game score entry for the Hall of Fame.
 * <p>
 * The score is calculated based on:
 * - Hero's maximum health points
 * - Sum of all equipment prices in the backpack
 * - Floor reached
 * - Bonus for winning
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class Score implements Serializable, Comparable<Score> {

    private static final long serialVersionUID = 1L;

    private final String playerName;
    private final int totalScore;
    private final int maxHealth;
    private final int equipmentValue;
    private final int floorReached;
    private final boolean victory;
    private final LocalDateTime dateTime;

    /**
     * Creates a new score entry.
     *
     * @param playerName     the player's name
     * @param maxHealth      hero's max health at end of game
     * @param equipmentValue total value of equipment
     * @param floorReached   highest floor reached
     * @param victory        whether the player won
     */
    public Score(String playerName, int maxHealth, int equipmentValue, int floorReached, boolean victory) {
        this.playerName = playerName;
        this.maxHealth = maxHealth;
        this.equipmentValue = equipmentValue;
        this.floorReached = floorReached;
        this.victory = victory;
        this.dateTime = LocalDateTime.now();
        this.totalScore = calculateScore();
    }

    /**
     * Calculates the total score.
     * <p>
     * Formula: (maxHealth * 10) + equipmentValue + (floorReached * 100) + (victory ? 500 : 0)
     * </p>
     *
     * @return the calculated score
     */
    private int calculateScore() {
        var score = 0;
        // Base points from max health
        score += maxHealth * 10;
        // Points from equipment value
        score += equipmentValue;
        // Bonus for each floor reached
        score += floorReached * 100;
        // Victory bonus
        if (victory) {
            score += 500;
        }
        return score;
    }

    /**
     * Returns the player's name.
     *
     * @return player name
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Returns the total score.
     *
     * @return total score
     */
    public int getTotalScore() {
        return totalScore;
    }

    /**
     * Returns the hero's max health at game end.
     *
     * @return max health
     */
    public int getMaxHealth() {
        return maxHealth;
    }

    /**
     * Returns the total equipment value.
     *
     * @return equipment value
     */
    public int getEquipmentValue() {
        return equipmentValue;
    }

    /**
     * Returns the highest floor reached.
     *
     * @return floor reached
     */
    public int getFloorReached() {
        return floorReached;
    }

    /**
     * Returns whether this was a victory.
     *
     * @return true if victory
     */
    public boolean isVictory() {
        return victory;
    }

    /**
     * Returns the date and time of this score.
     *
     * @return date time
     */
    public LocalDateTime getDateTime() {
        return dateTime;
    }

    /**
     * Returns a formatted date string.
     *
     * @return formatted date
     */
    public String getFormattedDate() {
        return dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    @Override
    public int compareTo(Score other) {
        // Higher score first (descending order)
        return Integer.compare(other.totalScore, this.totalScore);
    }

    @Override
    public String toString() {
        return String.format("%s - %d pts (Floor %d, %s)",
                playerName, totalScore, floorReached, victory ? "Victory" : "Defeat");
    }
}