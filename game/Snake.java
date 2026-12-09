package game;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.util.ArrayList;

public class Snake {

    public static final int STARTING_BALLS = 3;
    public static final int DEFAULT_MAX_BALLS_IN_FLIGHT = 1;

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

    // Segments still to be added (one per move), e.g. from a growth power-up
    private int pendingGrowth;

    // Balls the snake can still launch, and how many may be in flight at once
    private int ballsAvailable;
    private int maxBallsInFlight;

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

    public int getDirectionX() {
        return velocityX;
    }

    public int getDirectionY() {
        return velocityY;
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

    // Adds segments over the next few moves
    public void queueGrowth(int segments) {
        pendingGrowth += segments;
    }

    public boolean hasPendingGrowth() {
        return pendingGrowth > 0;
    }

    // Moves the snake one cell
    public void move(boolean grow) {

        boolean addSegment = grow || pendingGrowth > 0;

        if (!grow && pendingGrowth > 0) {
            pendingGrowth--;
        }

        // Grow at the tail
        if (addSegment) {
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

    // ---- Balls ----

    public int getBallsAvailable() {
        return ballsAvailable;
    }

    public int getMaxBallsInFlight() {
        return maxBallsInFlight;
    }

    public void setMaxBallsInFlight(int max) {
        maxBallsInFlight = max;
    }

    public void useBall() {
        ballsAvailable--;
    }

    public void returnBall() {
        ballsAvailable++;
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

        pendingGrowth = 0;
        ballsAvailable = STARTING_BALLS;
        maxBallsInFlight = DEFAULT_MAX_BALLS_IN_FLIGHT;
    }

    public void draw(Graphics g, int tileSize) {

        // Body first, so the head is drawn on top
        for (int i = 0; i < body.size(); i++) {

            Point part = body.get(i);
            Point ahead = (i == 0) ? head : body.get(i - 1);

            // A segment is horizontal when the one in front of it is on the same row
            String texture = (part.y == ahead.y) ? "body_horizontal" : "body_vertical";

            drawCell(g, texture, part, tileSize, new Color(0, 180, 0));
        }

        drawCell(g, headTexture(), head, tileSize, Color.GREEN);
    }

    private String headTexture() {

        if (velocityX > 0) return "head_right";
        if (velocityX < 0) return "head_left";
        if (velocityY > 0) return "head_down";
        return "head_up";
    }

    private void drawCell(Graphics g, String texture, Point cell, int tileSize, Color fallback) {

        int x = cell.x * tileSize;
        int y = cell.y * tileSize;

        if (!Textures.draw(g, texture, x, y, tileSize, tileSize)) {
            g.setColor(fallback);
            g.fill3DRect(x, y, tileSize, tileSize, true);
        }
    }
}
