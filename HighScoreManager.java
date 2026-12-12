package game;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Observer pattern: saves the final score when the game ends and
// keeps the best scores in highscores.txt
public class HighScoreManager implements GameEventListener {

    private static final int MAX_SCORES = 5;
    private static final String FILE_NAME = "highscores.txt";

    private final ScoreManager scoreManager;
    private final List<Integer> scores = new ArrayList<>();
    private boolean newHighScore = false;

    public HighScoreManager(ScoreManager scoreManager) {
        this.scoreManager = scoreManager;
        load();
    }

    public List<Integer> getScores() {
        return Collections.unmodifiableList(scores);
    }

    // True if the score of the game that just ended is the best ever
    public boolean isNewHighScore() {
        return newHighScore;
    }

    @Override
    public void onGameEvent(GameEvent event) {
        if (event == GameEvent.GAME_OVER) {
            record(scoreManager.getScore());
        }
    }

    private void record(int score) {

        newHighScore = false;

        if (score <= 0) {
            return;
        }

        newHighScore = scores.isEmpty() || score > scores.get(0);

        scores.add(score);
        scores.sort(Collections.reverseOrder());

        while (scores.size() > MAX_SCORES) {
            scores.remove(scores.size() - 1);
        }

        save();
    }

    private void load() {

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {

            String line;

            while ((line = reader.readLine()) != null) {
                try {
                    scores.add(Integer.parseInt(line.trim()));
                } catch (NumberFormatException e) {
                    // skip bad lines
                }
            }

        } catch (IOException e) {
            // no file yet: start with an empty list
        }

        scores.sort(Collections.reverseOrder());
    }

    private void save() {

        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (int score : scores) {
                writer.println(score);
            }
        } catch (IOException e) {
            System.err.println("[HighScores] could not save " + FILE_NAME);
        }
    }
}
