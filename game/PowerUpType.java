package game;

import java.awt.Point;

// Factory Method pattern: every constant is a concrete creator for one kind of power-up
public enum PowerUpType {

    GROWTH {
        @Override
        public PowerUp create(Point position) {
            return new PowerUp(position, new GrowthEffect());
        }
    },

    MULTIBALL {
        @Override
        public PowerUp create(Point position) {
            return new PowerUp(position, new MultiBallEffect());
        }
    },

    INVULNERABILITY {
        @Override
        public PowerUp create(Point position) {
            return new PowerUp(position, new InvulnerabilityEffect());
        }
    };

    public abstract PowerUp create(Point position);
}
