package game;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class SnakeGame extends JPanel implements ActionListener, KeyListener {

    private static final int START_DELAY = 100;        // ms per move at the start
    private static final int MIN_DELAY = 40;           // fastest the snake can get
    private static final int SPEED_UP_INTERVAL = 10000; // speed up every 10 seconds
    private static final int SPEED_UP_STEP = 5;        // ms removed per speed-up
    private static final int FREEZE_DURATION = 200;    // ms the game freezes on a collision

    private final Grid grid;
    private final Snake snake;
    private final Nutrient nutrient;
    private final CollisionManager collisionManager;

    private final Timer gameLoop;

    private boolean gameOver = false;
    private int score = 0;

    private long lastExpansionTime;
    private final int expansionInterval = 30000; // 30 seconds

    private long lastSpeedUpTime;

    private long freezeUntil = 0;   // game is frozen until this time (ms)

    private long lastDirtTime;
    private final int dirtInterval = 1000;       // 1 dirt block per second

    public SnakeGame() {

        grid = new Grid(20, 20, 25);
        snake = new Snake(5, 5);
        nutrient = new Nutrient(grid, snakeCells());
        collisionManager = new CollisionManager();

        // The window is already as large as the biggest possible grid,
        // so expanding the grid never needs to resize the window.
        int size = grid.getMaxSize() * grid.getTileSize();
        setPreferredSize(new Dimension(size, size));
        setBackground(Color.BLACK);

        setFocusable(true);
        addKeyListener(this);

        gameLoop = new Timer(START_DELAY, this);
        gameLoop.start();

        long now = System.currentTimeMillis();
        lastExpansionTime = now;
        lastSpeedUpTime = now;
        lastDirtTime = now;
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {

        int tileSize = grid.getTileSize();

        // Draw the playfield centered in the window
        int offsetX = (getWidth() - grid.getWidth()) / 2;
        int offsetY = (getHeight() - grid.getHeight()) / 2;

        Graphics field = g.create();
        field.translate(offsetX, offsetY);

        grid.draw(field);
        nutrient.draw(field, tileSize);
        snake.draw(field, tileSize);

        field.dispose();

        // Flash the screen red during a collision freeze frame
        if (!gameOver && System.currentTimeMillis() < freezeUntil) {
            g.setColor(new Color(255, 0, 0, 70));
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        // Score and health
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));

        g.drawString("Score: " + score, 10, 20);
        g.drawString("HP: " + snake.getHealthPoints(), 150, 20);
      
        // Game over screen
        if (gameOver) {

            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 35));

            g.drawString("GAME OVER",
                getWidth() / 2 - 110,
                getHeight() / 2);

            g.setFont(new Font("Arial", Font.PLAIN, 18));

            g.drawString("Final Score: " + score,
                getWidth() / 2 - 65,
                getHeight() / 2 + 35);
        }
    }

    public void moveGame() {

        if (gameOver) {
            return;
        }

        // Freeze frame: hold the current picture until the freeze ends
        if (System.currentTimeMillis() < freezeUntil) {
            repaint();
            return;
        }

        // Apply the player's queued direction, then look one step ahead
        snake.applyDirection();
        Point next = snake.getNextHead();

        boolean wallHit = collisionManager.checkWallCollision(next, grid);
        Point dirtHit = wallHit ? null : collisionManager.getCollidingDirt(next, grid);
        boolean grow = !wallHit && dirtHit == null
                && collisionManager.checkNutrientCollision(next, nutrient);
        boolean selfHit = !wallHit && collisionManager.checkSelfCollision(next, snake, grow);

        if (wallHit || dirtHit != null || selfHit) {

            if (dirtHit != null) {
                grid.breakDirt(dirtHit);   // breaking dirt costs no points
            } else {
                score = Math.max(0, score - 100);
            }

            snake.takeDamage();
            startFreeze();

            // Keep going straight through dirt or the snake's own body.
            // A wall can't be passed, so the snake stays put and keeps its
            // direction until the player steers away.
            if (snake.isAlive() && !wallHit) {
                snake.move(false);
            }

        } else {

            snake.move(grow);

            if (grow) {
                score += 100;
                nutrient.respawn(grid, snakeAndDirtCells());
            }
        }

        long now = System.currentTimeMillis();

        // Generate dirt on a timer (not per tick, so speed-ups don't flood the grid)
        if (now - lastDirtTime >= dirtInterval) {
            List<Point> occupied = snakeCells();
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
            int delay = Math.max(MIN_DELAY, gameLoop.getDelay() - SPEED_UP_STEP);
            gameLoop.setDelay(delay);
            lastSpeedUpTime = now;
        }

        // End game when HP reaches zero
        if (!snake.isAlive()) {
            gameOver = true;
            gameLoop.stop();
        }

        repaint();
    }

    // Pauses the game briefly; the game's timers are pushed back so the
    // freeze doesn't count toward dirt, expansion or speed-up timing
    private void startFreeze() {
        freezeUntil = System.currentTimeMillis() + FREEZE_DURATION;

        lastDirtTime += FREEZE_DURATION;
        lastExpansionTime += FREEZE_DURATION;
        lastSpeedUpTime += FREEZE_DURATION;
    }

    // Cells occupied by the snake
    private List<Point> snakeCells() {
        List<Point> cells = new ArrayList<>();
        cells.add(snake.getHead());
        cells.addAll(snake.getBody());
        return cells;
    }

    private List<Point> snakeAndDirtCells() {
        List<Point> cells = snakeCells();
        cells.addAll(grid.getDirt());
        return cells;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        moveGame();
    }

    @Override
    public void keyPressed(KeyEvent e) {

        if (gameOver) {
            return;
        }

        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:    snake.setDirection(0, -1); break;
            case KeyEvent.VK_DOWN:  snake.setDirection(0, 1);  break;
            case KeyEvent.VK_LEFT:  snake.setDirection(-1, 0); break;
            case KeyEvent.VK_RIGHT: snake.setDirection(1, 0);  break;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}
}
