package game;

import java.awt.Color;

// Increases the snake's length (and so its HP)
public class GrowthEffect implements PowerUpEffect {

    private static final int SEGMENTS = 3;

    @Override
    public String getTextureName() {
        return "growth";
    }

    @Override
    public Color getColor() {
        return Color.GREEN;
    }

    @Override
    public void apply(SnakeGame game) {
        game.getSnake().queueGrowth(SEGMENTS);
    }
}
