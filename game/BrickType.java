package game;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;

// Factory Method pattern: every constant is a concrete creator for one kind of brick
public enum BrickType {

    PLAIN {
        @Override
        public Brick create(Point position, int durability, Random random) {
            return new Brick(position, durability, EnumSet.noneOf(Brick.Side.class));
        }
    },

    SHIELDED {   // one guarded side
        @Override
        public Brick create(Point position, int durability, Random random) {
            return new Brick(position, durability, randomSides(1, random));
        }
    },

    ARMORED {    // two guarded sides
        @Override
        public Brick create(Point position, int durability, Random random) {
            return new Brick(position, durability, randomSides(2, random));
        }
    };

    public abstract Brick create(Point position, int durability, Random random);

    private static EnumSet<Brick.Side> randomSides(int count, Random random) {

        List<Brick.Side> sides = new ArrayList<>(Arrays.asList(Brick.Side.values()));
        Collections.shuffle(sides, random);

        EnumSet<Brick.Side> guards = EnumSet.noneOf(Brick.Side.class);
        guards.addAll(sides.subList(0, count));
        return guards;
    }
}
