package game;

import java.util.List;
import java.util.Optional;

// Concrete CollisionRule strategies
public final class CollisionRules {

    private CollisionRules() {}

    // The order matters: the first rule that applies wins
    public static List<CollisionRule> defaults(CollisionManager m) {
        return List.of(wall(m), brick(), dirt(m), self(m), powerUp(), nutrient(m));
    }

    public static CollisionRule wall(CollisionManager m) {
        return (head, snake, grid, nutrient) ->
                m.checkWallCollision(head, grid)
                        ? Optional.of(CollisionType.WALL) : Optional.empty();
    }

    public static CollisionRule brick() {
        return (head, snake, grid, nutrient) ->
                grid.getBrickAt(head) != null
                        ? Optional.of(CollisionType.BRICK) : Optional.empty();
    }

    public static CollisionRule dirt(CollisionManager m) {
        return (head, snake, grid, nutrient) ->
                m.getCollidingDirt(head, grid) != null
                        ? Optional.of(CollisionType.DIRT) : Optional.empty();
    }

    public static CollisionRule self(CollisionManager m) {
        return (head, snake, grid, nutrient) -> {
            // The tail doesn't move away on a tick where the snake grows
            boolean growing = m.checkNutrientCollision(head, nutrient)
                    || snake.hasPendingGrowth();
            return m.checkSelfCollision(head, snake, growing)
                    ? Optional.of(CollisionType.SELF) : Optional.empty();
        };
    }

    public static CollisionRule powerUp() {
        return (head, snake, grid, nutrient) ->
                grid.getPowerUpAt(head) != null
                        ? Optional.of(CollisionType.POWERUP) : Optional.empty();
    }

    public static CollisionRule nutrient(CollisionManager m) {
        return (head, snake, grid, nutrient) ->
                m.checkNutrientCollision(head, nutrient)
                        ? Optional.of(CollisionType.NUTRIENT) : Optional.empty();
    }
}
