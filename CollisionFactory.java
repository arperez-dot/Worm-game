package game;

import java.awt.Point;
import java.util.function.Supplier;

// Creator: declares the factory method and holds the shared logic
public abstract class CollisionFactory {

    // Factory method: subclasses decide which effect (strategy) is created
    protected abstract CollisionEffect createEffect(Point cell);

    // Shared logic that uses the product
    public final CollisionEffect create(Point cell) {
        return createEffect(cell);
    }

    // Shared helper used by several concrete creators
    protected static void advanceIfAlive(SnakeGame game) {
        if (game.getSnake().isAlive()) {
            game.getSnake().move(false);
        }
    }

    // ---- Concrete creators ----

    public static class Free extends CollisionFactory {
        @Override protected CollisionEffect createEffect(Point cell) {
            return game -> game.getSnake().move(false);
        }
    }

    public static class Nutrient extends CollisionFactory {
        @Override protected CollisionEffect createEffect(Point cell) {
            return game -> {
                game.getSnake().move(true);
                game.getNutrient().respawn(game.getGrid(), game.occupiedCells());
                game.getEvents().publish(GameEvent.NUTRIENT_EATEN);
            };
        }
    }

    public static class PowerUpPickup extends CollisionFactory {
        @Override protected CollisionEffect createEffect(Point cell) {
            return game -> {
                PowerUp powerUp = game.getGrid().getPowerUpAt(cell);
                game.getGrid().removePowerUp(powerUp);
                game.getSnake().move(false);
                game.getPowerUps().activate(powerUp.effect(), game);
                game.getEvents().publish(GameEvent.POWERUP_COLLECTED);
            };
        }
    }

    public static class Dirt extends CollisionFactory {
        @Override protected CollisionEffect createEffect(Point cell) {
            return game -> {
                game.getGrid().breakDirt(cell);
                if (game.damageSnake()) {
                    game.getEvents().publish(GameEvent.DIRT_BROKEN);
                }
                advanceIfAlive(game);
            };
        }
    }

    public static class BrickHit extends CollisionFactory {
        @Override protected CollisionEffect createEffect(Point cell) {
            return game -> {
                Grid grid = game.getGrid();
                Brick brick = grid.getBrickAt(cell);

                if (brick.isShielded()) {
                    if (game.damageSnake()) {
                        game.getEvents().publish(GameEvent.BRICK_RAMMED);
                    }
                    return;   // no move, the brick stays
                }

                grid.removeBrick(brick);
                if (game.damageSnake()) {
                    game.getEvents().publish(GameEvent.BRICK_RAMMED);
                }
                advanceIfAlive(game);
            };
        }
    }

    public static class SelfBite extends CollisionFactory {
        @Override protected CollisionEffect createEffect(Point cell) {
            return game -> {
                if (game.damageSnake()) {
                    game.getEvents().publish(GameEvent.SELF_HIT);
                }
                advanceIfAlive(game);
            };
        }
    }

    public static class Wall extends CollisionFactory {
        @Override protected CollisionEffect createEffect(Point cell) {
            return game -> {
                if (game.damageSnake()) {
                    game.getEvents().publish(GameEvent.WALL_HIT);
                }
            };
        }
    }
}

// ---- CollisionType.java ----
enum CollisionType {
    FREE(CollisionFactory.Free::new),
    NUTRIENT(CollisionFactory.Nutrient::new),
    POWERUP(CollisionFactory.PowerUpPickup::new),
    DIRT(CollisionFactory.Dirt::new),
    BRICK(CollisionFactory.BrickHit::new),
    SELF(CollisionFactory.SelfBite::new),
    WALL(CollisionFactory.Wall::new);

    private final CollisionFactory creator;

    CollisionType(Supplier<CollisionFactory> creatorFactory) {
        this.creator = creatorFactory.get();
    }

    public CollisionEffect createEffect(Point cell) {
        return creator.create(cell);
    }
}