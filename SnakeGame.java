package game;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class SnakeGame extends JPanel implements ActionListener, KeyListener {

    private static final int START_DELAY = 100;        // ms per move at the start

    private final Grid grid;
    private final Snake snake;
    private final Nutrient nutrient;
    private final CollisionManager collisionManager;

    private final GameEventPublisher events;
    private final ScoreManager scoreManager;

    private final Timer gameLoop;

    // State pattern: the current state decides how the game behaves
    private GameState state;

    public SnakeGame() {

        grid = new Grid(20, 20, 25);
        snake = new Snake(5, 5);
        nutrient = new Nutrient(grid, snakeCells());
        collisionManager = new CollisionManager();

        // Observer pattern: the score is updated by listening to events
        events = new GameEventPublisher();
        scoreManager = new ScoreManager();
        events.subscribe(scoreManager);

        // The window is already as large as the biggest possible grid,
        // so expanding the grid never needs to resize the window.
        int size = grid.getMaxSize() * grid.getTileSize();
        setPreferredSize(new Dimension(size, size));
        setBackground(Color.BLACK);

        setFocusable(true);
        addKeyListener(this);

        gameLoop = new Timer(START_DELAY, this);
        setState(new PlayingState());
        gameLoop.start();
    }

    // Switches to another state, running exit/enter hooks
    public void setState(GameState next) {
        if (state != null) {
            state.exit(this);
        }

        state = next;
        state.enter(this);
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

    public CollisionManager getCollisionManager() {
        return collisionManager;
    }

    public GameEventPublisher getEvents() {
        return events;
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    public Timer getGameLoop() {
        return gameLoop;
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        state.draw(this, g);
    }

    // Playfield: grid, dirt, nutrient and snake
    public void drawField(Graphics g) {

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
    }

    // Score and health
    public void drawHud(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));

        g.drawString("Score: " + scoreManager.getScore(), 10, 20);
        g.drawString("HP: " + snake.getHealthPoints(), 150, 20);
    }

    // Cells occupied by the snake
    public List<Point> snakeCells() {
        List<Point> cells = new ArrayList<>();
        cells.add(snake.getHead());
        cells.addAll(snake.getBody());
        return cells;
    }

    public List<Point> snakeAndDirtCells() {
        List<Point> cells = snakeCells();
        cells.addAll(grid.getDirt());
        return cells;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        state.update(this);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        state.keyPressed(this, e);
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}
}
