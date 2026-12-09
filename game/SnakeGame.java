package game;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class SnakeGame extends JPanel implements ActionListener {

    private static final int START_DELAY = 100;        // ms per move at the start

    // The world (rebuilt for every new game)
    private Grid grid;
    private Snake snake;
    private Nutrient nutrient;
    private PowerUpManager powerUps;
    private WallSpawner wallSpawner;
    private final List<Ball> balls = new ArrayList<>();

    // Game clock in ms. It only runs while the game is being played, so
    // pausing and freeze frames never count toward any timer.
    private long clock;

    private final CollisionManager collisionManager = new CollisionManager();

    // Observer pattern: these all react to the events published here
    private final GameEventPublisher events = new GameEventPublisher();
    private final ScoreManager scoreManager = new ScoreManager();
    private final HighScoreManager highScores;
    private final AudioManager audio = new AudioManager();

    private final Timer gameLoop;

    // State pattern: the current state decides how the game behaves
    private GameState state;

    public SnakeGame() {

        highScores = new HighScoreManager(scoreManager);

        events.subscribe(scoreManager);
        events.subscribe(highScores);
        events.subscribe(audio);

        gameLoop = new Timer(START_DELAY, this);

        // Entering the menu builds the first world
        setState(new MenuState());

        // The window is already as large as the biggest possible grid,
        // so expanding the grid never needs to resize the window.
        int size = grid.getMaxSize() * grid.getTileSize();
        setPreferredSize(new Dimension(size, size));
        setBackground(Color.BLACK);

        setFocusable(true);
        addKeyListener(new InputHandler(this));

        gameLoop.start();
    }

    // Builds a fresh world for a new game
    public void newGame() {
        grid = new Grid(20, 20, 25);
        snake = new Snake(5, 5);
        nutrient = new Nutrient(grid, snakeCells());
        powerUps = new PowerUpManager();
        wallSpawner = new WallSpawner();
        balls.clear();

        scoreManager.reset();
        clock = 0;
        gameLoop.setDelay(START_DELAY);
    }

    // Switches to another state, running exit/enter hooks
    public void setState(GameState next) {
        if (state != null) {
            state.exit(this);
        }

        state = next;
        state.enter(this);
        repaint();
    }

    public GameState getState() {
        return state;
    }

    public Grid getGrid() {
        return grid;
    }

    public Snake getSnake() {
        return snake;
    }

    public Nutrient getNutrient() {
        return nutrient;
    }

    public List<Ball> getBalls() {
        return balls;
    }

    public PowerUpManager getPowerUps() {
        return powerUps;
    }

    public WallSpawner getWallSpawner() {
        return wallSpawner;
    }

    public CollisionManager getCollisionManager() {
        return collisionManager;
    }

    public GameEventPublisher getEvents() {
        return events;
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    public HighScoreManager getHighScores() {
        return highScores;
    }

    public Timer getGameLoop() {
        return gameLoop;
    }

    public long getClock() {
        return clock;
    }

    // Moves the game clock forward by one tick
    public void advanceClock() {
        clock += gameLoop.getDelay();
    }

    // Launches a ball in the direction the snake is facing
    public void launchBall() {

        if (snake.getBallsAvailable() <= 0 || balls.size() >= snake.getMaxBallsInFlight()) {
            return;
        }

        snake.useBall();
        balls.add(new Ball(snake.getHead(), snake.getDirectionX(), snake.getDirectionY()));
        events.publish(GameEvent.BALL_LAUNCHED);
    }

    // The snake takes a hit. Returns false if a power-up cancelled it.
    public boolean damageSnake() {

        if (powerUps.absorbHit(this)) {
            events.publish(GameEvent.HIT_ABSORBED);
            return false;
        }

        snake.takeDamage();
        return true;
    }

    // Grows the playfield and moves everything so it keeps its place on screen
    public void expandGrid() {

        if (grid.expand()) {
            int margin = grid.getExpandMargin();

            snake.shift(margin, margin);
            nutrient.shift(margin, margin);

            for (Ball ball : balls) {
                ball.shift(margin, margin);
            }
        }
    }

    // Cells occupied by the snake
    public List<Point> snakeCells() {
        List<Point> cells = new ArrayList<>();
        cells.add(snake.getHead());
        cells.addAll(snake.getBody());
        return cells;
    }

    // Every cell that is not free for something new to spawn on
    public List<Point> occupiedCells() {
        List<Point> cells = snakeCells();
        cells.add(nutrient.getPosition());
        cells.addAll(grid.objectCells());

        for (Ball ball : balls) {
            cells.add(ball.getPosition());
        }

        return cells;
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        state.draw(this, g);
    }

    // Playfield: grid, dirt, bricks, power-ups, nutrient, balls and snake
    public void drawField(Graphics g) {

        int tileSize = grid.getTileSize();

        // Draw the playfield centered in the window
        int offsetX = (getWidth() - grid.getWidth()) / 2;
        int offsetY = (getHeight() - grid.getHeight()) / 2;

        Graphics field = g.create();
        field.translate(offsetX, offsetY);

        grid.draw(field);
        nutrient.draw(field, tileSize);

        for (Ball ball : balls) {
            ball.draw(field, tileSize);
        }

        snake.draw(field, tileSize);

        field.dispose();
    }

    // Score, health, balls and active power-ups
    public void drawHud(Graphics g) {

        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, getWidth(), 32);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));

        g.drawString("Score: " + scoreManager.getScore(), 10, 21);
        g.drawString("HP: " + snake.getHealthPoints(), 130, 21);

        // Balls the snake can still launch
        int x = 210;

        if (!Textures.draw(g, "ball", x, 6, 20, 20)) {
            g.setColor(Color.YELLOW);
            g.fillOval(x + 2, 8, 16, 16);
        }

        g.setColor(Color.WHITE);
        g.drawString("x" + snake.getBallsAvailable(), x + 26, 21);

        // Active power-ups: seconds left, or hits left
        x = 300;

        for (PowerUpManager.Active active : powerUps.getActive()) {

            PowerUpEffect effect = active.getEffect();

            if (!Textures.draw(g, effect.getTextureName(), x, 6, 20, 20)) {
                g.setColor(effect.getColor());
                g.fillRect(x, 6, 20, 20);
            }

            String label;

            if (effect.getDuration() > 0) {
                long secondsLeft = Math.max(0, (active.getExpiresAt() - clock + 999) / 1000);
                label = secondsLeft + "s";
            } else {
                label = "x" + active.getUsesLeft();
            }

            g.setColor(Color.WHITE);
            g.drawString(label, x + 26, 21);

            x += 80;
        }
    }

    // Darkens the whole window (menu, pause and game-over screens)
    public void drawOverlay(Graphics g) {
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    // Draws text centered horizontally using the current font
    public void drawCentered(Graphics g, String text, int y) {
        int x = (getWidth() - g.getFontMetrics().stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        state.update(this);
    }
}
