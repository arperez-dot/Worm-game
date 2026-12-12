package game;

import java.awt.Point;
import java.util.Optional;

// Strategy pattern: one way of recognising a kind of collision
public interface CollisionRule {

    // Returns the collision type if this rule applies to nextHead, otherwise empty
    Optional<CollisionType> detect(Point nextHead, Snake snake, Grid grid, Nutrient nutrient);
}
