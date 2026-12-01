package game;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.util.ArrayList;

public class Snake {

    private final int startX;
    private final int startY;

    private final Point head;
    private final ArrayList<Point> body;

    // Direction currently being travelled
    private int velocityX;
    private int velocityY;

    // Direction requested by the player, applied at the next tick
    private int pendingX;
    private int pendingY;

    public Snake(int startX, int startY) {
        this.startX = startX;
        this.startY = startY;

        head = new Point(startX, startY);
        body = new ArrayList<>();

        resetPosition();
    }

    public Point getHead() {
        return head;
    }

    public ArrayList<Point> getBody() {
        return body;
    }

    public int getLength() {
        return body.size() + 1;
    }

    // Queues a direction change. It is compared to the direction actually
    // travelled, so two quick key presses cannot reverse the snake into itself.
    public void setDirection(int x, int y) {

        if (velocityX == -x && velocityY == -y) {
            return;
        }

        pendingX = x;
        pendingY = y;
    }

    // Applies the queued direction; call once at the start of each tick
    public void applyDirection() {
        velocityX = pendingX;
        velocityY = pendingY;
    }

    // Shifts the whole snake (used when the grid expands on all sides)
    public void shift(int dx, int dy) {
        head.translate(dx, dy);
        for (Point part : body) {
            part.translate(dx, dy);
        }
    }

    // Where the head will be after the next move
    public Point getNextHead() {
        return new Point(head.x + velocityX, head.y + velocityY);
    }

    // Moves the snake one cell
    public void move(boolean grow) {

        // Grow at the tail
        if (grow) {
            if (body.isEmpty()) {
                body.add(new Point(head));
            } else {
                body.add(new Point(body.get(body.size() - 1)));
            }
        }

        // Move body from tail to head
        for (int i = body.size() - 1; i >= 0; i--) {
            if (i == 0) {
                body.get(i).setLocation(head);
            } else {
                body.get(i).setLocation(body.get(i - 1));
            }
        }

        // Move head
        head.x += velocityX;
        head.y += velocityY;
    }

    // Lose one segment
    public void takeDamage() {
        if (!body.isEmpty()) {
            body.remove(body.size() - 1);
        }
    }

    // HP is equal to the number of body segments
    public int getHealthPoints() {
        return body.size();
    }

    public boolean isAlive() {
        return !body.isEmpty();
    }

    // Reset to the starting position with the starting 3 segments
    public void resetPosition() {

        head.setLocation(startX, startY);

        body.clear();
        body.add(new Point(startX - 1, startY));
        body.add(new Point(startX - 2, startY));
        body.add(new Point(startX - 3, startY));

        velocityX = 1;
        velocityY = 0;
        pendingX = 1;
        pendingY = 0;
    }

    public void draw(Graphics g, int tileSize) {

        // Snake head
        g.setColor(Color.GREEN);

        g.fill3DRect(
            head.x * tileSize,
            head.y * tileSize,
            tileSize,
            tileSize,
            true
        );

        // Snake body
        g.setColor(new Color(0, 180, 0));

        for (Point part : body) {
            g.fill3DRect(
                part.x * tileSize,
                part.y * tileSize,
                tileSize,
                tileSize,
                true
            );
        }
    }
}
