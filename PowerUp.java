package game;

import java.awt.Graphics;
import java.awt.Point;

// A collectible power-up item lying on the grid
public record PowerUp(Point position, PowerUpEffect effect) {

    public void shift(int dx, int dy) {
        position.translate(dx, dy);
    }

    public void draw(Graphics g, int tileSize) {

        int x = position.x * tileSize;
        int y = position.y * tileSize;

        Textures.draw(g, effect.getTextureName(), x, y, tileSize, tileSize);
    }
}
