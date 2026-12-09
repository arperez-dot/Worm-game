package game;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.util.Iterator;
import javax.swing.Timer;

// State pattern: active gameplay. Also an Observer, so it can react to hits
// with the collision freeze frame.
public class PlayingState implements GameState, GameEventListener {

    private static final int MIN_DELAY = 40;              // fastest the snake can get
    private static final long SPEED_UP_INTERVAL = 10000;  // speed up every 10 seconds
    private static final int SPEED_UP_STEP = 5;           // ms removed per speed-up
    private static final long EXPANSION_INTERVAL = 30000; // grid grows every 30 seconds
    private static final int FREEZE_DURATION = 200;       // ms the game freezes on a hit
    private static final int BALL_STEPS = 2;              // balls move faster than the snake

    // Times on the game clock, which only runs while the game is being played
    private long lastExpansion = 0;
    private long lastSpeedUp = 0;

    private long freezeUntil = 0;   // real time (ms) the freeze frame ends

    @Override
    public void enter(SnakeGame game) {
        game.getEvents().subscribe(this);
    }

    @Override
    public void exit(SnakeGame game) {
        game.getEvents().unsubscribe(this);
    }

    // Observer: every hit that hurts the snake triggers the freeze frame
    @Override
    public void onGameEvent(GameEvent event) {
        switch (event) {
            case WALL_HIT:
            case SELF_HIT:
            case DIRT_BROKEN:
            case BRICK_RAMMED:
                freezeUntil = System.currentTimeMillis() + FREEZE_DURATION;
                break;
            default:
                break;
        }
    }

    @Override
    public void update(SnakeGame game) {

        // Freeze frame: hold the current picture. The game clock stays
        // still, so the freeze doesn't count toward any timer.
        if (System.currentTimeMillis() < freezeUntil) {
            game.repaint();
            return;
        }

        game.advanceClock();

        Snake snake = game.getSnake();
        CollisionManager collisions = game.getCollisionManager();

        // Balls move first
        Iterator<Ball> it = game.getBalls().iterator();

        while (it.hasNext()) {
            Ball ball = it.next();
            boolean finished = false;

            for (int i = 0; i < BALL_STEPS && !finished; i++) {
                finished = collisions.stepBall(ball, game);
            }

            if (finished) {
                it.remove();
            }
        }

        // Apply the player's queued direction, then look one step ahead
        snake.applyDirection();
        Point next = snake.getNextHead();

        // Strategy + Factory Method: find out what the snake is about to
        // hit, create the matching effect and apply it
        CollisionType hit = collisions.classify(next, snake, game.getGrid(), game.getNutrient());
        CollisionEffect effect = hit.createEffect(next);
        effect.apply(game);

        // Balls the snake ran into are collected
        collisions.collectBalls(game);

        game.getPowerUps().update(game);
        game.getWallSpawner().update(game);

        long now = game.getClock();

        // Expand the grid on all four sides every 30 seconds
        if (now - lastExpansion >= EXPANSION_INTERVAL) {
            game.expandGrid();
            lastExpansion = now;
        }

        // Make the snake faster over time
        if (now - lastSpeedUp >= SPEED_UP_INTERVAL) {
            Timer gameLoop = game.getGameLoop();
            int delay = Math.max(MIN_DELAY, gameLoop.getDelay() - SPEED_UP_STEP);
            gameLoop.setDelay(delay);
            lastSpeedUp = now;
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
    public void handleInput(SnakeGame game, InputHandler.Action action) {

        Snake snake = game.getSnake();

        switch (action) {
            case UP:     snake.setDirection(0, -1); break;
            case DOWN:   snake.setDirection(0, 1);  break;
            case LEFT:   snake.setDirection(-1, 0); break;
            case RIGHT:  snake.setDirection(1, 0);  break;
            case LAUNCH: game.launchBall();         break;
            case PAUSE:  game.setState(new PausedState(this)); break;
            default:                                break;
        }
    }
}
