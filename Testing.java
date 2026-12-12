package game;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Point;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * JUnit 5 tests for the game logic that doesn't need a window or a SnakeGame.
 * (SnakeGame is a JPanel with audio and high-score setup, so stepBall and the
 * CollisionType effects are not covered here.)
 */
class GameLogicTest {

    // ------------------------------------------------------------------
    // Brick
    // ------------------------------------------------------------------
    @Nested
    class BrickTests {

        private Brick plain(int durability) {
            return new Brick(new Point(3, 3), durability, EnumSet.noneOf(Brick.Side.class));
        }

        private Brick guarded(int durability, Brick.Side... sides) {
            EnumSet<Brick.Side> guards = EnumSet.noneOf(Brick.Side.class);
            for (Brick.Side s : sides) {
                guards.add(s);
            }
            return new Brick(new Point(3, 3), durability, guards);
        }

        @Test
        void plainBrickIsNotShieldedAndHeadCanBreakIt() {
            Brick brick = plain(2);
            assertFalse(brick.isShielded());
            assertTrue(brick.canBeBrokenByHead());
        }

        @Test
        void brickWithOneGuardIsShieldedAndHeadCannotBreakIt() {
            Brick brick = guarded(2, Brick.Side.UP);
            assertTrue(brick.isShielded());
            assertFalse(brick.canBeBrokenByHead());
        }

        @Test
        void brickWithTwoGuardsIsShielded() {
            Brick brick = guarded(2, Brick.Side.UP, Brick.Side.LEFT);
            assertTrue(brick.isShielded());
            assertFalse(brick.canBeBrokenByHead());
        }

        @Test
        void hitOnUnguardedSideLowersDurability() {
            Brick brick = plain(2);
            assertTrue(brick.hit(Brick.Side.LEFT));
            assertEquals(1, brick.getDurability());
        }

        @Test
        void hitOnGuardedSideDoesNothing() {
            Brick brick = guarded(2, Brick.Side.LEFT);
            assertFalse(brick.hit(Brick.Side.LEFT));
            assertEquals(2, brick.getDurability());
        }

        @Test
        void shieldedBrickStillTakesDamageOnItsUnguardedSides() {
            Brick brick = guarded(2, Brick.Side.LEFT);
            assertTrue(brick.hit(Brick.Side.RIGHT));
            assertEquals(1, brick.getDurability());
        }

        @Test
        void brickIsDestroyedWhenDurabilityReachesZero() {
            Brick brick = plain(2);
            brick.hit(Brick.Side.UP);
            assertFalse(brick.isDestroyed());
            brick.hit(Brick.Side.UP);
            assertTrue(brick.isDestroyed());
        }

        @Test
        void isGuardedReportsOnlyTheGuardedSides() {
            Brick brick = guarded(1, Brick.Side.UP);
            assertTrue(brick.isGuarded(Brick.Side.UP));
            assertFalse(brick.isGuarded(Brick.Side.DOWN));
        }

        @Test
        void shiftMovesThePosition() {
            Brick brick = plain(1);
            brick.shift(2, 2);
            assertEquals(new Point(5, 5), brick.getPosition());
        }

        @Test
        void constructorCopiesTheGuardSet() {
            EnumSet<Brick.Side> guards = EnumSet.noneOf(Brick.Side.class);
            Brick brick = new Brick(new Point(0, 0), 1, guards);
            guards.add(Brick.Side.UP);   // changing the original must not affect the brick
            assertFalse(brick.isShielded());
        }

        @Test
        void sideStruckByMatchesTravelDirection() {
            assertEquals(Brick.Side.LEFT,  Brick.Side.struckBy(1, 0));
            assertEquals(Brick.Side.RIGHT, Brick.Side.struckBy(-1, 0));
            assertEquals(Brick.Side.UP,    Brick.Side.struckBy(0, 1));
            assertEquals(Brick.Side.DOWN,  Brick.Side.struckBy(0, -1));
        }
    }

    // ------------------------------------------------------------------
    // BrickType (factory)
    // ------------------------------------------------------------------
    @Nested
    class BrickTypeTests {

        private int guardCount(Brick brick) {
            int count = 0;
            for (Brick.Side side : Brick.Side.values()) {
                if (brick.isGuarded(side)) {
                    count++;
                }
            }
            return count;
        }

        @Test
        void plainHasNoGuards() {
            Brick brick = BrickType.PLAIN.create(new Point(1, 1), 2, new Random(1));
            assertEquals(0, guardCount(brick));
            assertTrue(brick.canBeBrokenByHead());
        }

        @Test
        void shieldedHasExactlyOneGuard() {
            for (int seed = 0; seed < 20; seed++) {
                Brick brick = BrickType.SHIELDED.create(new Point(1, 1), 2, new Random(seed));
                assertEquals(1, guardCount(brick));
                assertFalse(brick.canBeBrokenByHead());
            }
        }

        @Test
        void armoredHasExactlyTwoGuards() {
            for (int seed = 0; seed < 20; seed++) {
                Brick brick = BrickType.ARMORED.create(new Point(1, 1), 2, new Random(seed));
                assertEquals(2, guardCount(brick));
                assertFalse(brick.canBeBrokenByHead());
            }
        }

        @Test
        void createdBrickKeepsPositionAndDurability() {
            Brick brick = BrickType.PLAIN.create(new Point(4, 7), 3, new Random(1));
            assertEquals(new Point(4, 7), brick.getPosition());
            assertEquals(3, brick.getDurability());
        }
    }

    // ------------------------------------------------------------------
    // Ball
    // ------------------------------------------------------------------
    @Nested
    class BallTests {

        @Test
        void nextPositionIsOneCellAhead() {
            Ball ball = new Ball(new Point(5, 5), 1, 0);
            assertEquals(new Point(6, 5), ball.getNextPosition());
        }

        @Test
        void constructorCopiesTheStartPoint() {
            Point start = new Point(5, 5);
            Ball ball = new Ball(start, 1, 0);
            start.translate(10, 10);
            assertEquals(new Point(5, 5), ball.getPosition());
        }

        @Test
        void bounceReversesDirection() {
            Ball ball = new Ball(new Point(5, 5), 1, 0);
            ball.bounce();
            assertEquals(-1, ball.getDx());
            assertEquals(0, ball.getDy());
        }

        @Test
        void ballIsSpentAfterSixBounces() {
            Ball ball = new Ball(new Point(5, 5), 1, 0);

            for (int i = 0; i < 5; i++) {
                ball.bounce();
                assertFalse(ball.isSpent());
            }

            ball.bounce();
            assertTrue(ball.isSpent());
        }

        @Test
        void moveToAndShiftChangeThePosition() {
            Ball ball = new Ball(new Point(5, 5), 1, 0);
            ball.moveTo(new Point(8, 9));
            assertEquals(new Point(8, 9), ball.getPosition());
            ball.shift(2, 2);
            assertEquals(new Point(10, 11), ball.getPosition());
        }
    }

    // ------------------------------------------------------------------
    // Snake
    // ------------------------------------------------------------------
    @Nested
    class SnakeTests {

        private Snake snake;

        @BeforeEach
        void setUp() {
            snake = new Snake(5, 5);
        }

        @Test
        void startsWithHeadAndThreeSegmentsFacingRight() {
            assertEquals(new Point(5, 5), snake.getHead());
            assertEquals(3, snake.getHealthPoints());
            assertEquals(4, snake.getLength());
            assertEquals(1, snake.getDirectionX());
            assertEquals(0, snake.getDirectionY());
            assertTrue(snake.isAlive());
        }

        @Test
        void moveAdvancesTheHeadAndKeepsTheLength() {
            snake.move(false);
            assertEquals(new Point(6, 5), snake.getHead());
            assertEquals(new Point(5, 5), snake.getBody().get(0));
            assertEquals(4, snake.getLength());
        }

        @Test
        void moveWithGrowAddsASegment() {
            snake.move(true);
            assertEquals(5, snake.getLength());
        }

        @Test
        void queuedGrowthAddsOneSegmentPerMove() {
            snake.queueGrowth(2);
            assertTrue(snake.hasPendingGrowth());

            snake.move(false);
            assertEquals(5, snake.getLength());
            snake.move(false);
            assertEquals(6, snake.getLength());
            assertFalse(snake.hasPendingGrowth());

            snake.move(false);
            assertEquals(6, snake.getLength());
        }

        @Test
        void reversingIntoItselfIsIgnored() {
            snake.setDirection(-1, 0);
            snake.applyDirection();
            assertEquals(1, snake.getDirectionX());
            assertEquals(0, snake.getDirectionY());
        }

        @Test
        void turningWorksAfterApplyDirection() {
            snake.setDirection(0, -1);
            assertEquals(1, snake.getDirectionX());   // not applied yet
            snake.applyDirection();
            assertEquals(0, snake.getDirectionX());
            assertEquals(-1, snake.getDirectionY());
        }

        @Test
        void nextHeadDoesNotMoveTheSnake() {
            assertEquals(new Point(6, 5), snake.getNextHead());
            assertEquals(new Point(5, 5), snake.getHead());
        }

        @Test
        void takingDamageRemovesSegmentsAndSnakeDiesAtZero() {
            snake.takeDamage();
            snake.takeDamage();
            assertTrue(snake.isAlive());
            snake.takeDamage();
            assertFalse(snake.isAlive());
            assertEquals(0, snake.getHealthPoints());
        }

        @Test
        void shiftMovesHeadAndBody() {
            snake.shift(2, 2);
            assertEquals(new Point(7, 7), snake.getHead());
            assertEquals(new Point(6, 7), snake.getBody().get(0));
        }

        @Test
        void ballsAreUsedAndReturned() {
            assertEquals(Snake.STARTING_BALLS, snake.getBallsAvailable());
            snake.useBall();
            assertEquals(Snake.STARTING_BALLS - 1, snake.getBallsAvailable());
            snake.returnBall();
            assertEquals(Snake.STARTING_BALLS, snake.getBallsAvailable());
        }

        @Test
        void resetPositionRestoresTheStartingState() {
            snake.move(true);
            snake.takeDamage();
            snake.useBall();
            snake.setMaxBallsInFlight(3);

            snake.resetPosition();

            assertEquals(new Point(5, 5), snake.getHead());
            assertEquals(3, snake.getHealthPoints());
            assertEquals(Snake.STARTING_BALLS, snake.getBallsAvailable());
            assertEquals(Snake.DEFAULT_MAX_BALLS_IN_FLIGHT, snake.getMaxBallsInFlight());
        }
    }

    // ------------------------------------------------------------------
    // Grid
    // ------------------------------------------------------------------
    @Nested
    class GridTests {

        private Grid grid;

        @BeforeEach
        void setUp() {
            grid = new Grid(20, 20, 25);
        }

        @Test
        void isInsideChecksTheBounds() {
            assertTrue(grid.isInside(new Point(0, 0)));
            assertTrue(grid.isInside(new Point(19, 19)));
            assertFalse(grid.isInside(new Point(-1, 5)));
            assertFalse(grid.isInside(new Point(20, 5)));
            assertFalse(grid.isInside(new Point(5, 20)));
        }

        @Test
        void sizeIsCappedAtTheMaximum() {
            Grid big = new Grid(100, 100, 25);
            assertEquals(big.getMaxSize(), big.getColumns());
            assertEquals(big.getMaxSize(), big.getRows());
        }

        @Test
        void breakDirtRemovesDirtAndReportsIt() {
            grid.getDirt().add(new Point(2, 2));

            assertTrue(grid.hasDirt(new Point(2, 2)));
            assertTrue(grid.breakDirt(new Point(2, 2)));
            assertFalse(grid.hasDirt(new Point(2, 2)));
            assertFalse(grid.breakDirt(new Point(2, 2)));   // nothing left to break
        }

        @Test
        void removeDirtRemovesDirt() {
            grid.getDirt().add(new Point(2, 2));
            grid.removeDirt(new Point(2, 2));
            assertFalse(grid.hasDirt(new Point(2, 2)));
        }

        @Test
        void brickCanBeAddedFoundAndRemoved() {
            Brick brick = new Brick(new Point(4, 4), 1, EnumSet.noneOf(Brick.Side.class));

            grid.addBrick(brick);
            assertSame(brick, grid.getBrickAt(new Point(4, 4)));
            assertNull(grid.getBrickAt(new Point(5, 5)));

            grid.removeBrick(brick);
            assertNull(grid.getBrickAt(new Point(4, 4)));
        }

        @Test
        void objectCellsListsDirtAndBricks() {
            grid.getDirt().add(new Point(1, 1));
            grid.addBrick(new Brick(new Point(2, 2), 1, EnumSet.noneOf(Brick.Side.class)));

            List<Point> cells = grid.objectCells();

            assertTrue(cells.contains(new Point(1, 1)));
            assertTrue(cells.contains(new Point(2, 2)));
        }

        @Test
        void expandGrowsByFourAndShiftsObjects() {
            grid.getDirt().add(new Point(1, 1));
            Brick brick = new Brick(new Point(2, 2), 1, EnumSet.noneOf(Brick.Side.class));
            grid.addBrick(brick);

            assertTrue(grid.expand());

            assertEquals(24, grid.getColumns());
            assertEquals(24, grid.getRows());
            assertTrue(grid.hasDirt(new Point(3, 3)));
            assertEquals(new Point(4, 4), brick.getPosition());
        }

        @Test
        void expandStopsAtTheMaximumSize() {
            assertTrue(grid.expand());    // 24
            assertTrue(grid.expand());    // 28
            assertTrue(grid.expand());    // 32
            assertFalse(grid.expand());   // would be 36
            assertEquals(32, grid.getColumns());
        }

        @Test
        void randomFreePositionAvoidsOccupiedCells() {
            Grid small = new Grid(2, 2, 25);
            List<Point> occupied = new ArrayList<>();
            occupied.add(new Point(0, 0));
            occupied.add(new Point(0, 1));
            occupied.add(new Point(1, 0));

            assertEquals(new Point(1, 1), small.randomFreePosition(occupied));
        }

        @Test
        void randomFreePositionReturnsNullWhenFull() {
            Grid small = new Grid(2, 2, 25);
            List<Point> occupied = new ArrayList<>();
            for (int x = 0; x < 2; x++) {
                for (int y = 0; y < 2; y++) {
                    occupied.add(new Point(x, y));
                }
            }

            assertNull(small.randomFreePosition(occupied));
        }

        @Test
        void spawnDirtUsesOnlyFreeCellsAndFailsWhenFull() {
            Grid small = new Grid(2, 2, 25);
            List<Point> occupied = new ArrayList<>();
            occupied.add(new Point(0, 0));
            occupied.add(new Point(0, 1));
            occupied.add(new Point(1, 0));

            assertTrue(small.spawnDirt(occupied));
            assertTrue(small.hasDirt(new Point(1, 1)));
            assertFalse(small.spawnDirt(occupied));   // the last free cell now has dirt
        }
    }

    // ------------------------------------------------------------------
    // CollisionManager
    // ------------------------------------------------------------------
    @Nested
    class CollisionManagerTests {

        private CollisionManager collisions;
        private Grid grid;
        private Snake snake;
        private Nutrient nutrient;

        @BeforeEach
        void setUp() {
            collisions = new CollisionManager();
            grid = new Grid(20, 20, 25);
            snake = new Snake(5, 5);   // head (5,5), body (4,5) (3,5) (2,5)

            List<Point> snakeCells = new ArrayList<>();
            snakeCells.add(snake.getHead());
            snakeCells.addAll(snake.getBody());
            nutrient = new Nutrient(grid, snakeCells);
            nutrient.getPosition().setLocation(15, 15);   // keep it out of the way
        }

        private CollisionType classify(int x, int y) {
            return collisions.classify(new Point(x, y), snake, grid, nutrient);
        }

        @Test
        void emptyCellIsFree() {
            assertEquals(CollisionType.FREE, classify(6, 5));
        }

        @Test
        void outsideTheGridIsWall() {
            assertEquals(CollisionType.WALL, classify(-1, 5));
            assertEquals(CollisionType.WALL, classify(20, 5));
            assertEquals(CollisionType.WALL, classify(5, -1));
            assertEquals(CollisionType.WALL, classify(5, 20));
        }

        @Test
        void plainBrickIsBrick() {
            grid.addBrick(BrickType.PLAIN.create(new Point(6, 5), 2, new Random(1)));
            assertEquals(CollisionType.BRICK, classify(6, 5));
        }

        @Test
        void shieldedAndArmoredBricksAreStillBrick() {
            // CollisionType.ramBrick decides what happens, so classify must not special-case them
            grid.addBrick(BrickType.SHIELDED.create(new Point(6, 5), 2, new Random(1)));
            grid.addBrick(BrickType.ARMORED.create(new Point(7, 5), 2, new Random(1)));

            assertEquals(CollisionType.BRICK, classify(6, 5));
            assertEquals(CollisionType.BRICK, classify(7, 5));
        }

        @Test
        void dirtIsDirt() {
            grid.getDirt().add(new Point(6, 5));
            assertEquals(CollisionType.DIRT, classify(6, 5));
        }

        @Test
        void nutrientIsNutrient() {
            assertEquals(CollisionType.NUTRIENT, classify(15, 15));
        }

        @Test
        void bodyCellIsSelf() {
            assertEquals(CollisionType.SELF, classify(4, 5));
        }

        @Test
        void tailCellIsFreeBecauseItMovesAway() {
            assertEquals(CollisionType.FREE, classify(2, 5));
        }

        @Test
        void tailCellIsSelfWhenTheSnakeIsGrowing() {
            snake.queueGrowth(1);
            assertEquals(CollisionType.SELF, classify(2, 5));
        }

        @Test
        void collisionHelpersCompareCoordinates() {
            assertTrue(collisions.checkCollision(new Point(3, 4), new Point(3, 4)));
            assertFalse(collisions.checkCollision(new Point(3, 4), new Point(4, 3)));
            assertTrue(collisions.checkWallCollision(new Point(-1, 0), grid));
            assertFalse(collisions.checkWallCollision(new Point(0, 0), grid));
        }

        @Test
        void getCollidingDirtReturnsACopyOrNull() {
            Point dirt = new Point(6, 5);
            grid.getDirt().add(dirt);

            Point found = collisions.getCollidingDirt(new Point(6, 5), grid);

            assertEquals(dirt, found);
            assertNotSame(dirt, found);
            assertNull(collisions.getCollidingDirt(new Point(7, 5), grid));
        }
    }
}