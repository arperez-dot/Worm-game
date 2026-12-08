package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.KeyEvent;

// State pattern: game-over screen
public class GameOverState implements GameState {

    @Override
    public void enter(SnakeGame game) {
        game.getGameLoop().stop();
    }

    @Override
    public void update(SnakeGame game) {
        // Nothing moves after game over
    }

    @Override
    public void draw(SnakeGame game, Graphics g) {

        game.drawField(g);
        game.drawHud(g);

        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 35));

        g.drawString("GAME OVER",
            game.getWidth() / 2 - 110,
            game.getHeight() / 2);

        g.setFont(new Font("Arial", Font.PLAIN, 18));

        g.drawString("Final Score: " + game.getScoreManager().getScore(),
            game.getWidth() / 2 - 65,
            game.getHeight() / 2 + 35);
    }

    @Override
    public void keyPressed(SnakeGame game, KeyEvent e) {
        // Input is ignored after game over
    }
}
