package game;

// The snake bites its own body: it loses a segment but keeps going
public class SelfHitEffect implements CollisionEffect {

    @Override
    public void apply(SnakeGame game) {
        Snake snake = game.getSnake();

        snake.takeDamage();
        game.getEvents().publish(GameEvent.SELF_HIT);

        if (snake.isAlive()) {
            snake.move(false);
        }
    }
}
