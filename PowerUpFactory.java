package game;

import java.awt.Point;
import java.util.function.Supplier;

// Creator: declares the factory method and holds the shared logic
public abstract class PowerUpFactory {

    // Factory method: subclasses decide which effect is created
    protected abstract PowerUpEffect createEffect();

    // Shared logic that uses the product
    public final PowerUp create(Point position) {
        return new PowerUp(position, createEffect());
    }

    // Concrete creators
    public static class Growth extends PowerUpFactory {
        @Override protected PowerUpEffect createEffect() { return new GrowthEffect(); }
    }

    public static class MultiBall extends PowerUpFactory {
        @Override protected PowerUpEffect createEffect() { return new MultiBallEffect(); }
    }

    public static class Invulnerability extends PowerUpFactory {
        @Override protected PowerUpEffect createEffect() { return new InvulnerabilityEffect(); }
    }
}

enum PowerUpType {
    GROWTH(PowerUpFactory.Growth::new),
    MULTIBALL(PowerUpFactory.MultiBall::new),
    INVULNERABILITY(PowerUpFactory.Invulnerability::new);

    private final PowerUpFactory creator;

    PowerUpType(Supplier<PowerUpFactory> creatorFactory) {
        this.creator = creatorFactory.get();
    }

    public PowerUp create(Point position) {
        return creator.create(position);
    }
}