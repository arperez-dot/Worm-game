package game;

// The snake hits a wall: it loses a segment and stays put, keeping its
// direction until the player steers away
public class WallHitEffect implements CollisionEffect {

    @Override
    public void apply(SnakeGame game) {
        game.getSnake().takeDamage();
        game.getEvents().publish(GameEvent.WALL_HIT);
    }
}
