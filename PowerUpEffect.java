package game;

import java.awt.Color;

// Strategy pattern: the behavior of one kind of power-up
public interface PowerUpEffect {

    // Name of the texture file (without .png) used for the item and HUD icon
    String getTextureName();

    // Fallback color when the texture is missing
    Color getColor();

    // Runs when the snake picks the power-up up
    void apply(SnakeGame game);

    // Runs when a timed or limited-use effect ends
    default void remove(SnakeGame game) {}

    // Duration in game milliseconds, 0 if the effect is not timed
    default long getDuration() {
        return 0;
    }

    // Number of hits the effect lasts for, 0 if the effect is not use-based
    default int getUses() {
        return 0;
    }

    // True if the effect cancels damage to the snake
    default boolean absorbsHit() {
        return false;
    }
}
