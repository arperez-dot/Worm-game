package game;

// Nothing in the way: the snake just moves
public class FreeMoveEffect implements CollisionEffect {

    @Override
    public void apply(SnakeGame game) {
        game.getSnake().move(false);
    }
}
