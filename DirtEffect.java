package game;

import java.awt.Point;

// The snake gnaws through dirt: it loses a segment but keeps going
public class DirtEffect implements CollisionEffect {

    private final Point dirt;

    public DirtEffect(Point dirt) {
        this.dirt = dirt;
    }

    @Override
    public void apply(SnakeGame game) {
        Snake snake = game.getSnake();

        game.getGrid().breakDirt(dirt);
        snake.takeDamage();
        game.getEvents().publish(GameEvent.DIRT_BROKEN);

        if (snake.isAlive()) {
            snake.move(false);
        }
    }
}
