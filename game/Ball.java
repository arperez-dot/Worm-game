package game;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;

public class Ball {

    private static final int MAX_BOUNCES = 6;

    private final Point position;
    private int dx;
    private int dy;
    private int bouncesLeft = MAX_BOUNCES;

    public Ball(Point start, int dx, int dy) {
        this.position = new Point(start);
        this.dx = dx;
        this.dy = dy;
    }

    public Point getPosition() {
        return position;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    // The cell the ball will enter on its next step
    public Point getNextPosition() {
        return new Point(position.x + dx, position.y + dy);
    }

    public void moveTo(Point target) {
        position.setLocation(target);
    }

    // Reverses direction and uses up one bounce
    public void bounce() {
        dx = -dx;
        dy = -dy;
        bouncesLeft--;
    }

    // A ball with no bounces left disappears
    public boolean isSpent() {
        return bouncesLeft <= 0;
    }

    // Used when the grid expands on all sides
    public void shift(int shiftX, int shiftY) {
        position.translate(shiftX, shiftY);
    }

    public void draw(Graphics g, int tileSize) {

        int x = position.x * tileSize;
        int y = position.y * tileSize;

        Textures.draw(g, "ball", x, y, tileSize, tileSize);
    }
}
