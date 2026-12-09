package game;

import java.awt.Color;

// Lets the snake launch several balls at once for a limited time
public class MultiBallEffect implements PowerUpEffect {

    private static final long DURATION = 10000;
    private static final int MAX_BALLS = 3;

    @Override
    public String getTextureName() {
        return "multiball";
    }

    @Override
    public Color getColor() {
        return Color.CYAN;
    }

    @Override
    public void apply(SnakeGame game) {
        game.getSnake().setMaxBallsInFlight(MAX_BALLS);
    }

    @Override
    public void remove(SnakeGame game) {
        game.getSnake().setMaxBallsInFlight(Snake.DEFAULT_MAX_BALLS_IN_FLIGHT);
    }

    @Override
    public long getDuration() {
        return DURATION;
    }
}
