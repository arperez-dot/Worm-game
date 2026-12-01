package game;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        // Swing components must be created on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Snake Game");

            SnakeGame game = new SnakeGame();

            frame.add(game);

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.pack();

            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            game.requestFocusInWindow();
        });
    }
}
