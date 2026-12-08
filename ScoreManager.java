package game;

// Observer pattern: keeps the score up to date by listening to game events
public class ScoreManager implements GameEventListener {

    private static final int NUTRIENT_POINTS = 100;
    private static final int HIT_PENALTY = 100;

    private int score = 0;

    public int getScore() {
        return score;
    }

    @Override
    public void onGameEvent(GameEvent event) {
        switch (event) {
            case NUTRIENT_EATEN:
                score += NUTRIENT_POINTS;
                break;
            case WALL_HIT:
            case SELF_HIT:
                score = Math.max(0, score - HIT_PENALTY);
                break;
            default:
                break;   // breaking dirt costs no points
        }
    }
}
