package game;

import java.awt.Point;

// Strategy pattern: how a ball reacts to one kind of obstacle
public interface BallObstacle {

    // Returns true if this obstacle blocks the ball at next.
    // Any side effects (breaking dirt, damaging a brick) happen here.
    boolean blocks(Point next, Ball ball, SnakeGame game);
}
