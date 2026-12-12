package game;

// Strategy pattern: how the next power-up type is chosen
public interface PowerUpSpawnStrategy {

    PowerUpType nextType();

    // Default strategy: uniformly random
    class Random implements PowerUpSpawnStrategy {

        private final java.util.Random random = new java.util.Random();

        @Override
        public PowerUpType nextType() {
            PowerUpType[] types = PowerUpType.values();
            return types[random.nextInt(types.length)];
        }
    }
}
