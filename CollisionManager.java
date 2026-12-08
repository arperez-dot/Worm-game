package game;

import java.awt.Point;
import java.util.ArrayList;

public class CollisionManager {

    // Works out what the snake would hit by moving to nextHead
    public CollisionType classify(Point nextHead, Snake snake, Grid grid, Nutrient nutrient) {

        if (checkWallCollision(nextHead, grid)) {
            return CollisionType.WALL;
        }

        if (getCollidingDirt(nextHead, grid) != null) {
            return CollisionType.DIRT;
        }

        boolean grow = checkNutrientCollision(nextHead, nutrient);

        if (checkSelfCollision(nextHead, snake, grow)) {
            return CollisionType.SELF;
        }

        return grow ? CollisionType.NUTRIENT : CollisionType.FREE;
    }

    // Checks if two positions overlap
    public boolean checkCollision(Point a, Point b) {
        return a.x == b.x && a.y == b.y;
    }

    // Checks if the given head position lands on the nutrient
    public boolean checkNutrientCollision(Point nextHead, Nutrient nutrient) {
        return checkCollision(nextHead, nutrient.getPosition());
    }

    // Checks if the given head position hits the snake's own body.
    // When not growing, the tail cell is ignored because it moves away.
    public boolean checkSelfCollision(Point nextHead, Snake snake, boolean growing) {

        ArrayList<Point> body = snake.getBody();
        int limit = growing ? body.size() : body.size() - 1;

        for (int i = 0; i < limit; i++) {
            if (checkCollision(nextHead, body.get(i))) {
                return true;
            }
        }

        return false;
    }

    // Checks if the given head position is outside the grid
    public boolean checkWallCollision(Point nextHead, Grid grid) {
        return !grid.isInside(nextHead);
    }

    // Returns the dirt at the given position, or null
    public Point getCollidingDirt(Point nextHead, Grid grid) {

        for (Point dirt : grid.getDirt()) {
            if (checkCollision(nextHead, dirt)) {
                return new Point(dirt);
            }
        }

        return null;
    }
}
