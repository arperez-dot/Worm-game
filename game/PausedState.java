package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

// State pattern: the game is paused. It remembers the PlayingState so
// resuming continues exactly where the game stopped.
public class PausedState implements GameState {

    private final GameState playing;

    public PausedState(GameState playing) {
        this.playing = playing;
    }

    @Override
    public void enter(SnakeGame game) {
        game.getEvents().publish(GameEvent.GAME_PAUSED);
    }

    @Override
    public void exit(SnakeGame game) {
        game.getEvents().publish(GameEvent.GAME_RESUMED);
    }

    @Override
    public void update(SnakeGame game) {
        // The game clock does not advance while paused
    }

    @Override
    public void draw(SnakeGame game, Graphics g) {

        playing.draw(game, g);
        game.drawOverlay(g);

        int cy = game.getHeight() / 2;

        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.BOLD, 44));
        game.drawCentered(g, "PAUSED", cy);

        g.setFont(new Font("Monospaced", Font.PLAIN, 18));
        game.drawCentered(g, "Press P to resume", cy + 35);
    }

    @Override
    public void handleInput(SnakeGame game, InputHandler.Action action) {

        if (action == InputHandler.Action.PAUSE || action == InputHandler.Action.CONFIRM) {
            game.setState(playing);
        }
    }
}
