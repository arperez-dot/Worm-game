package game;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

// Context for the CollisionRule and BallObstacle strategies
public class CollisionManager {

    private final List<CollisionRule> rules;
    private final List<BallObstacle> obstacles;

    public CollisionManager() {
        this.rules = CollisionRules.defaults(this);
        this.obstacles = BallObstacles.defaults();
    }

    // Lets callers plug in their own strategies
    public CollisionManager(List<CollisionRule> rules, List<BallObstacle> obstacles) {
        this.rules = List.copyOf(rules);
        this.obstacles = List.copyOf(obstacles);
    }

    // Works out what the snake would hit by moving to nextHead
    public CollisionType classify(Point nextHead, Snake snake, Grid grid, Nutrient nutrient) {

        for (CollisionRule rule : rules) {
            Optional<CollisionType> type = rule.detect(nextHead, snake, grid, nutrient);
            if (type.isPresent()) {
                return type.get();
            }
        }

        return CollisionType.FREE;
    }

    // Moves a ball by one cell and handles whatever it runs into.
    // Returns true when the ball is finished (collected or out of bounces).
    public boolean stepBall(Ball ball, SnakeGame game) {

        Point next = ball.getNextPosition();

        // Back at the snake: the ball is collected
        if (game.snakeCells().contains(next)) {
            collectBall(game);
            return true;
        }

        boolean blocked = false;

        for (BallObstacle obstacle : obstacles) {
            if (obstacle.blocks(next, ball, game)) {
                blocked = true;
                break;
            }
        }

        if (blocked) {
            ball.bounce();
            game.getEvents().publish(GameEvent.BALL_BOUNCED);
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
