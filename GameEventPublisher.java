package game;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// Observer pattern: the subject that listeners subscribe to
public class GameEventPublisher {

    // Copy-on-write so a listener can unsubscribe while being notified
    private final List<GameEventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(GameEventListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(GameEventListener listener) {
        listeners.remove(listener);
    }

    public void publish(GameEvent event) {
        for (GameEventListener listener : listeners) {
            listener.onGameEvent(event);
        }
    }
}
