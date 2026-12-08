package game;

// The snake eats the nutrient: it grows and the nutrient respawns
public class NutrientEffect implements CollisionEffect {

    @Override
    public void apply(SnakeGame game) {
        game.getSnake().move(true);
        game.getNutrient().respawn(game.getGrid(), game.snakeAndDirtCells());
        game.getEvents().publish(GameEvent.NUTRIENT_EATEN);
    }
}
