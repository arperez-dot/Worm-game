package game;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CollisionManager {

    // Works out what the snake would hit by moving to nextHead
    public CollisionType classify(Point nextHead, Snake snake, Grid grid, Nutrient nutrient) {

        if (checkWallCollision(nextHead, grid)) {
            return CollisionType.WALL;
        }

        if (grid.getBrickAt(nextHead) != null) {
            return CollisionType.BRICK;
        }

        if (getCollidingDirt(nextHead, grid) != null) {
            return CollisionType.DIRT;
        }

        boolean nutrientHit = checkNutrientCollision(nextHead, nutrient);

        // The tail doesn't move away on a tick where the snake grows
        boolean growing = nutrientHit || snake.hasPendingGrowth();

        if (checkSelfCollision(nextHead, snake, growing)) {
            return CollisionType.SELF;
        }

        if (grid.getPowerUpAt(nextHead) != null) {
            return CollisionType.POWERUP;
        }

        return nutrientHit ? CollisionType.NUTRIENT : CollisionType.FREE;
    }

    // Moves a ball by one cell and handles whatever it runs into.
    // Returns true when the ball is finished (collected or out of bounces).
    public boolean stepBall(Ball ball, SnakeGame game) {

        Grid grid = game.getGrid();
        GameEventPublisher events = game.getEvents();
        Point next = ball.getNextPosition();

        // Back at the snake: the ball is collected
        if (game.snakeCells().contains(next)) {
            collectBall(game);
            return true;
        }

        boolean blocked = false;

        if (!grid.isInside(next)) {
            blocked = true;
        } else if (grid.hasDirt(next)) {
            blocked = true;

            // The ball breaks the dirt it hits
            grid.removeDirt(next);
        } else {
            Brick brick = grid.getBrickAt(next);

            if (brick != null) {
                blocked = true;

                // Only an unguarded side takes damage
                Brick.Side side = Brick.Side.struckBy(ball.getDx(), ball.getDy());

                if (brick.hit(side)) {
                    if (brick.isDestroyed()) {
                        grid.removeBrick(brick);
                        events.publish(GameEvent.BRICK_DESTROYED);
                    } else {
                        events.publish(GameEvent.BRICK_DAMAGED);
                    }
                }
            } else if (grid.hasDirt(next)) {
                blocked = true;
            }
        }

        if (blocked) {
            ball.bounce();
            events.publish(GameEvent.BALL_BOUNCED);
            return ball.isSpent();
        }

        ball.moveTo(next);
        return false;
    }

    // Collects every ball that the snake is now touching
    public void collectBalls(SnakeGame game) {

        List<Point> snakeCells = game.snakeCells();
        Iterator<Ball> it = game.getBalls().iterator();

        while (it.hasNext()) {
            if (snakeCells.contains(it.next().getPosition())) {
                it.remove();
                collectBall(game);
            }
        }
    }

    private void collectBall(SnakeGame game) {
        game.getSnake().returnBall();
        game.getEvents().publish(GameEvent.BALL_COLLECTED);
    }

    // Checks if two positions overlap
    public boolean checkCollision(Point a, Point b) {
        return a.x == b.x && a.y == b.y;
    }

    // Checks if the given head position lands on the nutrient
    public boolean checkNutrientCollision(Point nextHead, Nutrient nutrient) {
        return checkCollision(nextHead, nutrient.getPosition());
    }

    // Checks if the given head position hits the snake's own body.
    // When not growing, the tail cell is ignored because it moves away.
    public boolean checkSelfCollision(Point nextHead, Snake snake, boolean growing) {

        ArrayList<Point> body = snake.getBody();
        int limit = growing ? body.size() : body.size() - 1;

        for (int i = 0; i < limit; i++) {
            if (checkCollision(nextHead, body.get(i))) {
                return true;
            }
        }

        return false;
    }

    // Checks if the given head position is outside the grid
    public boolean checkWallCollision(Point nextHead, Grid grid) {
        return !grid.isInside(nextHead);
    }

    // Returns the dirt at the given position, or null
    public Point getCollidingDirt(Point nextHead, Grid grid) {

        for (Point dirt : grid.getDirt()) {
            if (checkCollision(nextHead, dirt)) {
                return new Point(dirt);
            }
        }

        return null;
    }
}
