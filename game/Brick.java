package game;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.util.EnumSet;
import java.util.Set;

public class Brick {

    public enum Side {
        UP, DOWN, LEFT, RIGHT;

        // The side of a brick that is struck by something moving in direction (dx, dy)
        public static Side struckBy(int dx, int dy) {
            if (dx > 0) return LEFT;
            if (dx < 0) return RIGHT;
            if (dy > 0) return UP;
            return DOWN;
        }
    }

    private static final String[] TEXTURES = {
        "brick_full", "brick_hit1", "brick_hit2", "brick_hit3"
    };

    private final Point position;
    private final int maxDurability;
    private int durability;
    private final Set<Side> guards;

    public Brick(Point position, int durability, Set<Side> guards) {
        this.position = position;
        this.maxDurability = durability;
        this.durability = durability;

        this.guards = EnumSet.noneOf(Side.class);
        this.guards.addAll(guards);
    }

    public Point getPosition() {
        return position;
    }
    public boolean isShielded() {
        return !guards.isEmpty();
    }
    public boolean canBeBrokenByHead() {
        return !isShielded();
    }
    public int getDurability() {
        return durability;
    }

    public boolean isGuarded(Side side) {
        return guards.contains(side);
    }

    // A ball hits the given side. Returns true if the brick lost durability.
    public boolean hit(Side side) {

        if (guards.contains(side)) {
            return false;
        }

        durability--;
        return true;
    }

    public boolean isDestroyed() {
        return durability <= 0;
    }

    public void shift(int dx, int dy) {
        position.translate(dx, dy);
    }

    public void draw(Graphics g, int tileSize) {

        int x = position.x * tileSize;
        int y = position.y * tileSize;

        int damage = Math.min(3, maxDurability - durability);

        if (!Textures.draw(g, TEXTURES[damage], x, y, tileSize, tileSize)) {
            int shade = 190 - damage * 40;
            g.setColor(new Color(shade, shade / 2, shade / 3));
            g.fill3DRect(x, y, tileSize, tileSize, true);
        }

        // Guards are drawn as a bar on each protected side
        int t = Math.max(3, tileSize / 6);
        g.setColor(new Color(120, 200, 255));

        if (guards.contains(Side.UP))    g.fillRect(x, y, tileSize, t);
        if (guards.contains(Side.DOWN))  g.fillRect(x, y + tileSize - t, tileSize, t);
        if (guards.contains(Side.LEFT))  g.fillRect(x, y, t, tileSize);
        if (guards.contains(Side.RIGHT)) g.fillRect(x + tileSize - t, y, t, tileSize);
    }
}
