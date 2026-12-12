package game;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

// Declares the factory method and holds the shared logic
public abstract class BrickFactory {

    // Factory method: subclasses decide which sides are guarded
    protected abstract EnumSet<Brick.Side> createGuards(Random random);

    // Shared logic that uses the product
    public final Brick create(Point position, int durability, Random random) {
        return new Brick(position, durability, createGuards(random));
    }

    // Helper shared by the concrete creators
    protected static EnumSet<Brick.Side> randomSides(int count, Random random) {
        List<Brick.Side> sides = new ArrayList<>(Arrays.asList(Brick.Side.values()));
        Collections.shuffle(sides, random);

        EnumSet<Brick.Side> guards = EnumSet.noneOf(Brick.Side.class);
        guards.addAll(sides.subList(0, count));
        return guards;
    }

    // Concrete creators
    public static class Plain extends BrickFactory {
        @Override protected EnumSet<Brick.Side> createGuards(Random random) {
            return EnumSet.noneOf(Brick.Side.class);
        }
    }

    public static class Shielded extends BrickFactory {   // one guarded side
        @Override protected EnumSet<Brick.Side> createGuards(Random random) {
            return randomSides(1, random);
        }
    }

    public static class Armored extends BrickFactory {    // two guarded sides
        @Override protected EnumSet<Brick.Side> createGuards(Random random) {
            return randomSides(2, random);
        }
    }
}

// ---- BrickType.java ----
enum BrickType {
    PLAIN(BrickFactory.Plain::new),
    SHIELDED(BrickFactory.Shielded::new),
    ARMORED(BrickFactory.Armored::new);

    private final BrickFactory creator;

    BrickType(Supplier<BrickFactory> creatorFactory) {
        this.creator = creatorFactory.get();
    }

    public Brick create(Point position, int durability, Random random) {
        return creator.create(position, durability, random);
    }
}
