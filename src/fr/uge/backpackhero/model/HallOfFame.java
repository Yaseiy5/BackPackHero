package fr.uge.backpackhero.model;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages the Hall of Fame - persistent storage of high scores.
 * <p>
 * The Hall of Fame stores the top 10 scores and persists them
 * to a file so they survive game restarts.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 1.0
 */
public class HallOfFame {

    /**
     * Maximum number of scores to keep
     */
    public static final int MAX_SCORES = 10;

    /**
     * File name for saving scores
     */
    private static final String SAVE_FILE = "hall_of_fame.dat";

    private final List<Score> scores;
    private final Path savePath;

    /**
     * Creates a new Hall of Fame instance and loads existing scores.
     */
    public HallOfFame() {
        this.scores = new ArrayList<>();
        this.savePath = Paths.get(System.getProperty("user.home"), ".backpackhero", SAVE_FILE);
        loadScores();
    }

    /**
     * Adds a new score to the Hall of Fame.
     * <p>
     * The score is added if it qualifies for the top 10.
     * Scores are automatically sorted and saved.
     * </p>
     *
     * @param score the score to add
     * @return true if the score was added to the hall of fame
     */
    public boolean addScore(Score score) {
        scores.add(score);
        Collections.sort(scores);

        // Keep only top MAX_SCORES
        while (scores.size() > MAX_SCORES) {
            scores.remove(scores.size() - 1);
        }

        saveScores();
        return scores.contains(score);
    }

    /**
     * Returns the list of high scores.
     *
     * @return unmodifiable list of scores
     */
    public List<Score> getScores() {
        return Collections.unmodifiableList(scores);
    }

    /**
     * Returns the top N scores.
     *
     * @param n number of scores to return
     * @return list of top N scores
     */
    public List<Score> getTopScores(int n) {
        var count = Math.min(n, scores.size());
        return new ArrayList<>(scores.subList(0, count));
    }

    /**
     * Checks if a score qualifies for the Hall of Fame.
     *
     * @param score the score to check
     * @return true if the score would be in the top 10
     */
    public boolean qualifiesForHallOfFame(int score) {
        if (scores.size() < MAX_SCORES) {
            return true;
        }
        return score > scores.get(scores.size() - 1).getTotalScore();
    }

    /**
     * Returns the rank a score would achieve.
     *
     * @param score the score to check
     * @return 1-based rank, or -1 if not in top 10
     */
    public int getRank(int score) {
        for (var i = 0; i < scores.size(); i++) {
            if (score >= scores.get(i).getTotalScore()) {
                return i + 1;
            }
        }
        if (scores.size() < MAX_SCORES) {
            return scores.size() + 1;
        }
        return -1;
    }

    /**
     * Clears all scores (for testing).
     */
    public void clearScores() {
        scores.clear();
        saveScores();
    }

    /**
     * Loads scores from the save file.
     */
    @SuppressWarnings("unchecked")
    private void loadScores() {
        if (!Files.exists(savePath)) {
            return;
        }

        try (var ois = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(savePath)))) {
            var loadedScores = (List<Score>) ois.readObject();
            scores.clear();
            scores.addAll(loadedScores);
            Collections.sort(scores);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Could not load Hall of Fame: " + e.getMessage());
            // Start fresh if file is corrupted
        }
    }

    /**
     * Saves scores to the save file.
     */
    private void saveScores() {
        try {
            // Create directory if it doesn't exist
            Files.createDirectories(savePath.getParent());

            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(savePath)))) {
                oos.writeObject(new ArrayList<>(scores));
            }
        } catch (IOException e) {
            System.err.println("Could not save Hall of Fame: " + e.getMessage());
        }
    }

    /**
     * Returns a string representation of the Hall of Fame.
     *
     * @return formatted hall of fame
     */
    @Override
    public String toString() {
        if (scores.isEmpty()) {
            return "Hall of Fame is empty";
        }

        var sb = new StringBuilder();
        sb.append("=== HALL OF FAME ===\n");
        for (var i = 0; i < scores.size(); i++) {
            var s = scores.get(i);
            sb.append(String.format("%2d. %-15s %6d pts  Floor %d  %s  %s\n",
                    i + 1, s.getPlayerName(), s.getTotalScore(),
                    s.getFloorReached(), s.isVictory() ? "WIN" : "LOSS",
                    s.getFormattedDate()));
        }
        return sb.toString();
    }
}