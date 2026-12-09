package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.List;

// State pattern: main menu
public class MenuState implements GameState {

    @Override
    public void enter(SnakeGame game) {
        game.newGame();   // always show a fresh world behind the menu
    }

    @Override
    public void update(SnakeGame game) {
        // Nothing moves in the menu
    }

    @Override
    public void draw(SnakeGame game, Graphics g) {

        game.drawField(g);
        game.drawOverlay(g);

        int cy = game.getHeight() / 2;

        g.setColor(new Color(0, 200, 0));
        g.setFont(new Font("Monospaced", Font.BOLD, 52));
        game.drawCentered(g, "BRICK WORM", cy - 150);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        game.drawCentered(g, "Press ENTER to start", cy - 90);

        g.setFont(new Font("Monospaced", Font.PLAIN, 16));
        game.drawCentered(g, "Arrow keys / WASD - move", cy - 50);
        game.drawCentered(g, "SPACE - launch a ball", cy - 28);
        game.drawCentered(g, "P - pause", cy - 6);

        drawHighScores(game, g, cy + 50);
    }

    static void drawHighScores(SnakeGame game, Graphics g, int y) {

        List<Integer> scores = game.getHighScores().getScores();

        g.setColor(Color.YELLOW);
        g.setFont(new Font("Monospaced", Font.BOLD, 20));
        game.drawCentered(g, "HIGH SCORES", y);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.PLAIN, 18));

        if (scores.isEmpty()) {
            game.drawCentered(g, "No scores yet", y + 30);
            return;
        }

        for (int i = 0; i < scores.size(); i++) {
            game.drawCentered(g, (i + 1) + ".  " + scores.get(i), y + 30 + i * 26);
        }
    }

    @Override
    public void handleInput(SnakeGame game, InputHandler.Action action) {

        if (action == InputHandler.Action.CONFIRM) {
            game.getEvents().publish(GameEvent.GAME_STARTED);
            game.setState(new PlayingState());
        }
    }
}
