package game;

// Strategy pattern: what happens when the snake steps into the next cell
public interface CollisionEffect {

    void apply(SnakeGame game);
}
