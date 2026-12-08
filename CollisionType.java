package game;

import java.awt.Point;

// Factory Method pattern: every constant is a concrete creator that
// overrides createEffect(), so the game never names the concrete effects.
public enum CollisionType {

    FREE {
        @Override
        public CollisionEffect createEffect(Point cell) {
            return new FreeMoveEffect();
        }
    },

    NUTRIENT {
        @Override
        public CollisionEffect createEffect(Point cell) {
            return new NutrientEffect();
        }
    },

    DIRT {
        @Override
        public CollisionEffect createEffect(Point cell) {
            return new DirtEffect(cell);
        }
    },

    SELF {
        @Override
        public CollisionEffect createEffect(Point cell) {
            return new SelfHitEffect();
        }
    },

    WALL {
        @Override
        public CollisionEffect createEffect(Point cell) {
            return new WallHitEffect();
        }
    };

    public abstract CollisionEffect createEffect(Point cell);
}
