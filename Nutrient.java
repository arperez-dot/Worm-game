package game;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.util.Collection;

public class Nutrient {

    private Point position;

    // Spawns on a cell that is not in 'occupied'
    public Nutrient(Grid grid, Collection<Point> occupied) {
        position = grid.randomFreePosition(occupied);
        if (position == null) {
            position = new Point(0, 0);
        }
    }

    public Point getPosition() {
        return position;
    }

    // Shifts the nutrient (used when the grid expands on all sides)
    public void shift(int dx, int dy) {
        position.translate(dx, dy);
    }

    // Places nutrient at a new free position (keeps old one if grid is full)
    public void respawn(Grid grid, Collection<Point> occupied) {
        Point next = grid.randomFreePosition(occupied);
        if (next != null) {
            position = next;
        }
    }

    public void draw(Graphics g, int tileSize) {

        int x = position.x * tileSize;
        int y = position.y * tileSize;

        // Uses textures/nutrient.png if it exists, otherwise the red block
        if (!Textures.draw(g, "nutrient", x, y, tileSize, tileSize)) {
            g.setColor(Color.RED);
            g.fill3DRect(x, y, tileSize, tileSize, true);
        }
    }
}
