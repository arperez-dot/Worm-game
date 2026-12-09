package game;

import java.awt.Point;
import java.util.Random;

// Spawns the falling dirt and the bricks. Bricks appear faster and
// tougher the longer the game runs.
public class WallSpawner {

    private static final long DIRT_INTERVAL = 1000;          // 1 dirt block per second
    private static final long START_BRICK_INTERVAL = 6000;
    private static final long MIN_BRICK_INTERVAL = 1500;
    private static final long BRICK_INTERVAL_STEP = 250;     // faster after every brick

    private final Random random = new Random();

    private long lastDirt = 0;
    private long lastBrick = 0;
    private long brickInterval = START_BRICK_INTERVAL;
    private int bricksSpawned = 0;

    public void update(SnakeGame game) {

        long now = game.getClock();

        // Dirt is generated on a timer, not per tick, so speed-ups don't flood the grid
        if (now - lastDirt >= DIRT_INTERVAL) {
            game.getGrid().spawnDirt(game.occupiedCells());
            lastDirt = now;
        }

        if (now - lastBrick >= brickInterval) {
            spawnBrick(game);
            lastBrick = now;
            brickInterval = Math.max(MIN_BRICK_INTERVAL, brickInterval - BRICK_INTERVAL_STEP);
        }
    }

    private void spawnBrick(SnakeGame game) {

        Grid grid = game.getGrid();
        Point position = grid.randomFreePosition(game.occupiedCells());

        if (position == null) {
            return;
        }

        // Tougher bricks become possible as more bricks have spawned
        int maxDurability = Math.min(4, 2 + bricksSpawned / 4);
        int durability = 1 + random.nextInt(maxDurability);

        grid.addBrick(chooseType().create(position, durability, random));
        bricksSpawned++;
    }

    private BrickType chooseType() {

        if (bricksSpawned < 3) {
            return BrickType.PLAIN;   // the first few bricks have no guards
        }

        int roll = random.nextInt(100);

        if (roll < 55) return BrickType.PLAIN;
        if (roll < 85) return BrickType.SHIELDED;
        return BrickType.ARMORED;
    }
}
