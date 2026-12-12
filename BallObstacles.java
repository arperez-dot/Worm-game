package game;

import java.util.List;

// Concrete BallObstacle strategies
public final class BallObstacles {

    private BallObstacles() {}

    // The order matters: outOfBounds must run before the grid lookups
    public static List<BallObstacle> defaults() {
        return List.of(outOfBounds(), dirt(), brick());
    }

    public static BallObstacle outOfBounds() {
        return (next, ball, game) -> !game.getGrid().isInside(next);
    }

    // The ball breaks the dirt it hits
    public static BallObstacle dirt() {
        return (next, ball, game) -> {
            Grid grid = game.getGrid();
            if (!grid.hasDirt(next)) {
                return false;
            }
            grid.removeDirt(next);
            return true;
        };
    }

    // Only an unguarded side takes damage
    public static BallObstacle brick() {
        return (next, ball, game) -> {
            Grid grid = game.getGrid();
            Brick brick = grid.getBrickAt(next);
            if (brick == null) {
                return false;
            }

            Brick.Side side = Brick.Side.struckBy(ball.getDx(), ball.getDy());

            if (brick.hit(side)) {
                if (brick.isDestroyed()) {
                    grid.removeBrick(brick);
                    game.getEvents().publish(GameEvent.BRICK_DESTROYED);
                } else {
                    game.getEvents().publish(GameEvent.BRICK_DAMAGED);
                }
            }
            return true;
        };
    }
}
