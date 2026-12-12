package game;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

// Tracks the active power-up effects (durations, remaining uses)
// and drops new power-up items onto the grid from time to time.
public class PowerUpManager {

    // One effect that is currently running
    public static class Active {

        private final PowerUpEffect effect;
        private long expiresAt;   // game clock time, 0 if not timed
        private int usesLeft;     // 0 if not use-based

        private Active(PowerUpEffect effect, long expiresAt, int usesLeft) {
            this.effect = effect;
            this.expiresAt = expiresAt;
            this.usesLeft = usesLeft;
        }

        public PowerUpEffect getEffect() {
            return effect;
        }

        public long getExpiresAt() {
            return expiresAt;
        }

        public int getUsesLeft() {
            return usesLeft;
        }
    }

    private static final long SPAWN_INTERVAL = 12000;
    private static final int MAX_ON_FIELD = 2;

    private final List<Active> active = new ArrayList<>();
    private final PowerUpSpawnStrategy spawnStrategy;

    private long lastSpawn = 0;

    public PowerUpManager() {
        this(new PowerUpSpawnStrategy.Random());
    }

    // Lets callers plug in their own way of choosing what spawns
    public PowerUpManager(PowerUpSpawnStrategy spawnStrategy) {
        this.spawnStrategy = spawnStrategy;
    }

    public List<Active> getActive() {
        return Collections.unmodifiableList(active);
    }

    // Applies an effect that was just picked up and tracks it if it lasts
    public void activate(PowerUpEffect effect, SnakeGame game) {

        effect.apply(game);

        if (effect.getDuration() <= 0 && effect.getUses() <= 0) {
            return;   // instant effect, nothing to track
        }

        long expiresAt = effect.getDuration() > 0
                ? game.getClock() + effect.getDuration() : 0;

        // Picking up the same kind again just refreshes it
        for (Active a : active) {
            if (a.effect.getClass() == effect.getClass()) {
                a.expiresAt = expiresAt;
                a.usesLeft = effect.getUses();
                return;
            }
        }

        active.add(new Active(effect, expiresAt, effect.getUses()));
    }

    // Called when the snake would take damage. Returns true if an active
    // effect cancelled the hit (and uses up one of its hits).
    public boolean absorbHit(SnakeGame game) {

        Iterator<Active> it = active.iterator();

        while (it.hasNext()) {
            Active a = it.next();

            if (a.effect.absorbsHit() && a.usesLeft > 0) {
                a.usesLeft--;

                if (a.usesLeft == 0) {
                    a.effect.remove(game);
                    it.remove();
                }

                return true;
            }
        }

        return false;
    }

    // Ends timed effects and spawns new power-up items
    public void update(SnakeGame game) {

        long now = game.getClock();

        Iterator<Active> it = active.iterator();

        while (it.hasNext()) {
            Active a = it.next();

            if (a.expiresAt > 0 && now >= a.expiresAt) {
                a.effect.remove(game);
                it.remove();
            }
        }

        if (now - lastSpawn >= SPAWN_INTERVAL) {
            lastSpawn = now;
            spawnPowerUp(game);
        }
    }

    private void spawnPowerUp(SnakeGame game) {

        Grid grid = game.getGrid();

        if (grid.getPowerUps().size() >= MAX_ON_FIELD) {
            return;
        }

        Point position = grid.randomFreePosition(game.occupiedCells());

        if (position == null) {
            return;
        }

        grid.addPowerUp(spawnStrategy.nextType().create(position));
    }
}
