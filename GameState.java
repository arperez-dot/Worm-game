package game;

import java.awt.Graphics;
import java.awt.event.KeyEvent;

// State pattern: common behavior of every game state
public interface GameState {

    // Called once when the game switches to this state
    default void enter(SnakeGame game) {}

    // Called once when the game leaves this state
    default void exit(SnakeGame game) {}

    // One tick of the game loop
    void update(SnakeGame game);

    void draw(SnakeGame game, Graphics g);

    void keyPressed(SnakeGame game, KeyEvent e);
}
