package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

// State pattern: game-over screen with the final score and the high scores
public class GameOverState implements GameState {

    @Override
    public void enter(SnakeGame game) {
        // Observers react: the score is saved and the music stops
        game.getEvents().publish(GameEvent.GAME_OVER);
    }

    @Override
    public void update(SnakeGame game) {
        // Nothing moves after game over
    }

    @Override
    public void draw(SnakeGame game, Graphics g) {

        game.drawField(g);
        game.drawHud(g);
        game.drawOverlay(g);

        int cy = game.getHeight() / 2;

        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 45));
        game.drawCentered(g, "GAME OVER", cy - 150);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 22));
        game.drawCentered(g, "Final Score: " + game.getScoreManager().getScore(), cy - 105);

        if (game.getHighScores().isNewHighScore()) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            game.drawCentered(g, "NEW HIGH SCORE!", cy - 75);
        }

        MenuState.drawHighScores(game, g, cy - 20);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        game.drawCentered(g, "Press ENTER to return to the menu", cy + 200);
    }

    @Override
    public void handleInput(SnakeGame game, InputHandler.Action action) {

        if (action == InputHandler.Action.CONFIRM) {
            game.setState(new MenuState());
        }
    }
}
