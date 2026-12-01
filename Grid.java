package game;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Grid {

    private static final int MAX_SIZE = 32;
    private static final int EXPAND_MARGIN = 2;

    private int columns;
    private int rows;
    private final int tileSize;

    private final ArrayList<Point> dirt;
    private final Random random;

    public Grid(int columns, int rows, int tileSize) {
        this.columns = Math.min(columns, MAX_SIZE);
        this.rows = Math.min(rows, MAX_SIZE);
        this.tileSize = tileSize;

        dirt = new ArrayList<>();
        random = new Random();
    }

    public int getColumns() {
        return columns;
    }

    public int getRows() {
        return rows;
    }

    public int getTileSize() {
        return tileSize;
    }

    public int getWidth() {
        return columns * tileSize;
    }

    public int getHeight() {
        return rows * tileSize;
    }

    public int getMaxSize() {
        return MAX_SIZE;
    }

    // Checks whether a position is inside the grid
    public boolean isInside(Point position) {
        return position.x >= 0 && position.x < columns &&
               position.y >= 0 && position.y < rows;
    }

    // Number of cells added on EACH side when the grid expands
    public int getExpandMargin() {
        return EXPAND_MARGIN;
    }

    // Expands the grid on all four sides (2 cells per side). Existing cells
    // move by the margin so everything keeps its place on screen; dirt is
    // shifted here, the caller must shift the snake and nutrient.
    public boolean expand() {

        int growth = EXPAND_MARGIN * 2;

        if (columns + growth <= MAX_SIZE && rows + growth <= MAX_SIZE) {

            columns += growth;
            rows += growth;

            for (Point d : dirt) {
                d.translate(EXPAND_MARGIN, EXPAND_MARGIN);
            }

            return true;
        }

        return false;
    }

    // Returns a random cell that is not in the given collection,
    // or null if every cell is taken
    public Point randomFreePosition(Collection<Point> occupied) {

        Set<Point> taken = new HashSet<>(occupied);
        List<Point> free = new ArrayList<>();

        for (int x = 0; x < columns; x++) {
            for (int y = 0; y < rows; y++) {
                Point p = new Point(x, y);
                if (!taken.contains(p)) {
                    free.add(p);
                }
            }
        }

        if (free.isEmpty()) {
            return null;
        }

        return free.get(random.nextInt(free.size()));
    }

    // Adds dirt on a free cell (not on existing dirt or the given cells)
    public boolean spawnDirt(Collection<Point> occupied) {

        Set<Point> taken = new HashSet<>(occupied);
        taken.addAll(dirt);

        Point position = randomFreePosition(taken);

        if (position == null) {
            return false;
        }

        dirt.add(position);
        return true;
    }

    public boolean breakDirt(Point position) {
        return dirt.removeIf(d -> d.equals(position));
    }

    public ArrayList<Point> getDirt() {
        return dirt;
    }

    public void removeDirt(Point position) {
        dirt.remove(position);
    }

    public void draw(Graphics g) {

        // Playfield background
        g.setColor(new Color(15, 15, 15));
        g.fillRect(0, 0, getWidth(), getHeight());

        // Grid lines
        g.setColor(Color.DARK_GRAY);

        for (int i = 0; i <= columns; i++) {
            g.drawLine(i * tileSize, 0,
                       i * tileSize, getHeight());
        }

        for (int i = 0; i <= rows; i++) {
            g.drawLine(0, i * tileSize,
                       getWidth(), i * tileSize);
        }

        // Dirt
        g.setColor(new Color(139, 69, 19));

        for (Point position : dirt) {
            g.fill3DRect(
                position.x * tileSize,
                position.y * tileSize,
                tileSize,
                tileSize,
                true
            );
        }
    }
}
