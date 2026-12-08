package game;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.Timer;

// State pattern: active gameplay. Also an Observer, so it can react to hits
// with the collision freeze frame.
public class PlayingState implements GameState, GameEventListener {

    private static final int MIN_DELAY = 40;           // fastest the snake can get
    private static final int SPEED_UP_INTERVAL = 10000; // speed up every 10 seconds
    private static final int SPEED_UP_STEP = 5;        // ms removed per speed-up
    private static final int FREEZE_DURATION = 200;    // ms the game freezes on a collision

    private long lastExpansionTime;
    private final int expansionInterval = 30000; // 30 seconds

    private long lastSpeedUpTime;

    private long freezeUntil = 0;   // game is frozen until this time (ms)

    private long lastDirtTime;
    private final int dirtInterval = 1000;       // 1 dirt block per second

    @Override
    public void enter(SnakeGame game) {
        long now = System.currentTimeMillis();
        lastExpansionTime = now;
        lastSpeedUpTime = now;
        lastDirtTime = now;

        game.getEvents().subscribe(this);
    }

    @Override
    public void exit(SnakeGame game) {
        game.getEvents().unsubscribe(this);
    }

    // Observer: every kind of hit triggers the freeze frame
    @Override
    public void onGameEvent(GameEvent event) {
        switch (event) {
            case WALL_HIT:
            case SELF_HIT:
            case DIRT_BROKEN:
                startFreeze();
                break;
            default:
                break;
        }
    }

    @Override
    public void update(SnakeGame game) {

        // Freeze frame: hold the current picture until the freeze ends
        if (System.currentTimeMillis() < freezeUntil) {
            game.repaint();
            return;
        }

        Snake snake = game.getSnake();
        Grid grid = game.getGrid();
        Nutrient nutrient = game.getNutrient();

        // Apply the player's queued direction, then look one step ahead
        snake.applyDirection();
        Point next = snake.getNextHead();

        // Strategy + Factory Method: find out what the snake is about to
        // hit, create the matching effect and apply it
        CollisionType hit = game.getCollisionManager().classify(next, snake, grid, nutrient);
        CollisionEffect effect = hit.createEffect(next);
        effect.apply(game);

        long now = System.currentTimeMillis();

        // Generate dirt on a timer (not per tick, so speed-ups don't flood the grid)
        if (now - lastDirtTime >= dirtInterval) {
            List<Point> occupied = game.snakeCells();
            occupied.add(nutrient.getPosition());
            grid.spawnDirt(occupied);
            lastDirtTime = now;
        }

        // Expand the grid on all four sides every 30 seconds
        if (now - lastExpansionTime >= expansionInterval) {
            if (grid.expand()) {
                int margin = grid.getExpandMargin();
                snake.shift(margin, margin);
                nutrient.shift(margin, margin);
            }
            lastExpansionTime = now;
        }

        // Make the snake faster over time
        if (now - lastSpeedUpTime >= SPEED_UP_INTERVAL) {
            Timer gameLoop = game.getGameLoop();
            int delay = Math.max(MIN_DELAY, gameLoop.getDelay() - SPEED_UP_STEP);
            gameLoop.setDelay(delay);
            lastSpeedUpTime = now;
        }

        // End game when HP reaches zero
        if (!snake.isAlive()) {
            game.setState(new GameOverState());
        }

        game.repaint();
    }

    @Override
    public void draw(SnakeGame game, Graphics g) {

        game.drawField(g);

        // Flash the screen red during a collision freeze frame
        if (System.currentTimeMillis() < freezeUntil) {
            g.setColor(new Color(255, 0, 0, 70));
            g.fillRect(0, 0, game.getWidth(), game.getHeight());
        }

        game.drawHud(g);
    }

    @Override
    public void keyPressed(SnakeGame game, KeyEvent e) {

        Snake snake = game.getSnake();

        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:    snake.setDirection(0, -1); break;
            case KeyEvent.VK_DOWN:  snake.setDirection(0, 1);  break;
            case KeyEvent.VK_LEFT:  snake.setDirection(-1, 0); break;
            case KeyEvent.VK_RIGHT: snake.setDirection(1, 0);  break;
        }
    }

    // Pauses the game briefly; the game's timers are pushed back so the
    // freeze doesn't count toward dirt, expansion or speed-up timing
    private void startFreeze() {
        freezeUntil = System.currentTimeMillis() + FREEZE_DURATION;

        lastDirtTime += FREEZE_DURATION;
        lastExpansionTime += FREEZE_DURATION;
        lastSpeedUpTime += FREEZE_DURATION;
    }
}
