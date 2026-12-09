package game;

import java.awt.Point;

// Factory Method pattern: every constant is a concrete creator that
// overrides createEffect(), so the game never names the concrete effects.
// The effects themselves are the strategies (CollisionEffect).
public enum CollisionType {

    FREE {
        @Override
        public CollisionEffect createEffect(Point cell) {
            return game -> game.getSnake().move(false);
        }
    },

    NUTRIENT {
        @Override
        public CollisionEffect createEffect(Point cell) {
            return CollisionType::eatNutrient;
        }
    },

    POWERUP {
        @Override
        public CollisionEffect createEffect(Point cell) {
            return game -> collectPowerUp(game, cell);
        }
    },

    DIRT {
        @Override
        public CollisionEffect createEffect(Point cell) {
            return game -> gnawDirt(game, cell);
        }
    },

    BRICK {
        @Override
        public CollisionEffect createEffect(Point cell) {
            return game -> ramBrick(game, cell);
        }
    },

    SELF {
        @Override
        public CollisionEffect createEffect(Point cell) {
            return CollisionType::biteSelf;
        }
    },

    WALL {
        @Override
        public CollisionEffect createEffect(Point cell) {
            return CollisionType::hitWall;
        }
    };

    public abstract CollisionEffect createEffect(Point cell);

    // The snake eats the nutrient: it grows and the nutrient respawns
    private static void eatNutrient(SnakeGame game) {
        game.getSnake().move(true);
        game.getNutrient().respawn(game.getGrid(), game.occupiedCells());
        game.getEvents().publish(GameEvent.NUTRIENT_EATEN);
    }

    // The snake picks up a power-up and its effect starts
    private static void collectPowerUp(SnakeGame game, Point cell) {
        PowerUp powerUp = game.getGrid().getPowerUpAt(cell);

        game.getGrid().removePowerUp(powerUp);
        game.getSnake().move(false);
        game.getPowerUps().activate(powerUp.getEffect(), game);
        game.getEvents().publish(GameEvent.POWERUP_COLLECTED);
    }

    // The snake gnaws through dirt: it loses a segment but keeps going
    private static void gnawDirt(SnakeGame game, Point cell) {
        game.getGrid().breakDirt(cell);

        if (game.damageSnake()) {
            game.getEvents().publish(GameEvent.DIRT_BROKEN);
        }

        advanceIfAlive(game);
    }

    // The snake rams a brick: the brick is destroyed, the snake loses a segment
	 private static void ramBrick(SnakeGame game, Point cell) {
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
	 }

    // The snake bites its own body: it loses a segment but keeps going
    private static void biteSelf(SnakeGame game) {
        if (game.damageSnake()) {
            game.getEvents().publish(GameEvent.SELF_HIT);
        }

        advanceIfAlive(game);
    }

    // The snake hits a wall: it loses a segment and stays put, keeping its
    // direction until the player steers away
    private static void hitWall(SnakeGame game) {
        if (game.damageSnake()) {
            game.getEvents().publish(GameEvent.WALL_HIT);
        }
    }

    private static void advanceIfAlive(SnakeGame game) {
        if (game.getSnake().isAlive()) {
            game.getSnake().move(false);
        }
    }
}
