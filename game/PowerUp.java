package game;

import java.awt.Graphics;
import java.awt.Point;

// A collectible power-up item lying on the grid
public class PowerUp {

    private final Point position;
    private final PowerUpEffect effect;

    public PowerUp(Point position, PowerUpEffect effect) {
        this.position = position;
        this.effect = effect;
    }

    public Point getPosition() {
        return position;
    }

    public PowerUpEffect getEffect() {
        return effect;
    }

    public void shift(int dx, int dy) {
        position.translate(dx, dy);
    }

    public void draw(Graphics g, int tileSize) {

        int x = position.x * tileSize;
        int y = position.y * tileSize;

        Textures.draw(g, effect.getTextureName(), x, y, tileSize, tileSize);
    }
}
