package game;

// Observer pattern: the events the game can announce
public enum GameEvent {

    // Game flow
    GAME_STARTED,
    GAME_PAUSED,
    GAME_RESUMED,
    GAME_OVER,

    // Snake
    NUTRIENT_EATEN,
    DIRT_BROKEN,      // the snake gnawed dirt and lost a segment
    WALL_HIT,
    SELF_HIT,
    BRICK_RAMMED,     // the snake crashed into a brick and lost a segment
    HIT_ABSORBED,     // invulnerability cancelled the damage
    POWERUP_COLLECTED,

    // Balls and bricks
    BALL_LAUNCHED,
    BALL_BOUNCED,
    BALL_COLLECTED,
    BRICK_DAMAGED,
    BRICK_DESTROYED
}
