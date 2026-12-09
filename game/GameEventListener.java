package game;

// Observer pattern: anything that wants to be told about game events
public interface GameEventListener {

    void onGameEvent(GameEvent event);
}
