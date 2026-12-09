package game;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

// Turns raw key presses into game actions and hands them to the current state
public class InputHandler extends KeyAdapter {

    public enum Action {
        UP, DOWN, LEFT, RIGHT, LAUNCH, PAUSE, CONFIRM
    }

    private final SnakeGame game;

    public InputHandler(SnakeGame game) {
        this.game = game;
    }

    @Override
    public void keyPressed(KeyEvent e) {

        Action action = toAction(e.getKeyCode());

        if (action != null) {
            game.getState().handleInput(game, action);
        }
    }

    private Action toAction(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:      return Action.UP;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:      return Action.DOWN;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:      return Action.LEFT;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:      return Action.RIGHT;
            case KeyEvent.VK_SPACE:  return Action.LAUNCH;
            case KeyEvent.VK_P:
            case KeyEvent.VK_ESCAPE: return Action.PAUSE;
            case KeyEvent.VK_ENTER:  return Action.CONFIRM;
            default:                 return null;
        }
    }
}
