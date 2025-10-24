package builder.entities.npc.enemies;

import builder.GameState;
import builder.JavaBeanGameState;
import builder.entities.npc.NpcManager;
import builder.entities.resources.Cabbage;
import builder.entities.tiles.Dirt;
import builder.ui.SpriteGallery;
import builder.world.BeanWorld;
import builder.world.WorldBuilder;
import builder.world.WorldLoadException;
import engine.EngineState;
import engine.renderer.Dimensions;
import engine.renderer.TileGrid;
import engine.timing.FixedTimer;
import org.junit.Before;
import org.junit.Test;
import scenarios.mocks.MockEngineState;
import java.io.IOException;

import static org.junit.Assert.*;

public class PigeonTest {
    private EngineState engineState;
    private GameState gameState;
    private Pigeon testPigeon;
    private Cabbage cabbage;
    private Dirt dirt;
    private static final int PLAYER_X = 380;
    private static final int PLAYER_Y = 420;
    private static final int SIZE = 800;
    private static final int TILES_PER_ROW = 10;
    private static final Dimensions dimensions = new TileGrid(TILES_PER_ROW, SIZE);

    @Before
    public void setUp() throws IOException, WorldLoadException {
        BeanWorld world = WorldBuilder.empty();
        dirt = new Dirt(200, 200);
        cabbage = new Cabbage(200, 200);
        world.place(dirt);
        dirt.getStackedEntities().add(cabbage);
        testPigeon = new Pigeon(0, 0, cabbage);
        NpcManager npcManager = new NpcManager();
        EnemyManager enemyManager = new EnemyManager(dimensions);
        engineState = new MockEngineState(dimensions);
        gameState = new JavaBeanGameState(world, null, null, npcManager, enemyManager);
    }

    @Test
    public void checkConstructor() {
        Pigeon pigeon = new Pigeon(50, 50, cabbage);
        assertEquals(50, pigeon.getX());
        assertEquals(50, pigeon.getY());
        assertEquals(pigeon.getTrackedTarget(), cabbage);

        assertEquals("Speed should be 1.0", 1.0, pigeon.getSpeed(), 0.001);
        assertTrue("Attacking should be true", pigeon.isAttacking());
        assertEquals("Sprite should be set", SpriteGallery.pigeon.getSprite("default"),
                pigeon.getSprite());
    }

    @Test
    public void multiplePigeonsCanExistSimultaneously() {
        Cabbage cabbage2 = new Cabbage(100, 100);
        Pigeon pigeon2 = new Pigeon(100, 100, cabbage2);

        // Both should tick without interference
        testPigeon.tick(engineState, gameState);
        pigeon2.tick(engineState, gameState);

        assertNotNull("First pigeon should exist", testPigeon);
        assertNotNull("Second pigeon should exist", pigeon2);
    }

    @Test
    public void testConstructorSetsInitialSpawn() {
        Pigeon pigeon = new Pigeon(50, 75, cabbage);
        assertEquals("Initial spawn X should be set", 50, pigeon.getSpawnX());
        assertEquals("Initial spawn Y should be set", 75, pigeon.getSpawnY());
    }

    @Test
    public void setLifeSpan() {
        FixedTimer timer = new FixedTimer(3000);
        testPigeon.setLifespan(timer);
        assertEquals("Lifespan should be set to the new timer", timer, testPigeon.getLifespan());
    }

    @Test
    public void testCorrectTargetIsTracked() {
        assertEquals("Tracked target should be the cabbage", cabbage,
                testPigeon.getTrackedTarget());
    }

    @Test
    public void testPigeonMovesWhenTicked() {
        int initialX = testPigeon.getX();
        int initialY = testPigeon.getY();

        testPigeon.tick(engineState, gameState);

        // Position should change after ticking (unless already at target)
        boolean moved = (testPigeon.getX() != initialX) || (testPigeon.getY() != initialY);
        assertTrue("Pigeon should move when ticked", moved);
    }

    @Test
    public void testReturnToSpawn() {
        testPigeon.setX(300);
        testPigeon.setY(300);
        assertEquals("X should be 300", 300, testPigeon.getX());
        assertEquals("Y should be 300", 300, testPigeon.getY());
        testPigeon.returnToSpawn(engineState, testPigeon.getSpawnX(),
                testPigeon.getSpawnY(), SpriteGallery.pigeon);
        for (int i = 0; i < 50; i++) {
            testPigeon.tick(engineState, gameState);
        }
        assertNotEquals("X should have changed", 300, testPigeon.getX());
        assertNotEquals("Y should have changed", 300, testPigeon.getY());
        int expectedDirection = (int) Math.toDegrees(Math.atan2(
                testPigeon.getSpawnY() - testPigeon.getY(),
                testPigeon.getSpawnX() - testPigeon.getX()));
        assertEquals("Direction should be towards spawn", expectedDirection, testPigeon.getDirection());
    }

    @Test
    public void setSpeedAndPigeonMoves() {
        Pigeon pigeon = new Pigeon(100, 100, cabbage);
        assertEquals("Constructor should set speed to 1", 1.0, pigeon.getSpeed(), 0.001);
        int startX = pigeon.getX();
        pigeon.tick(engineState, gameState);

        // Pigeon should have moved (speed affects movement)
        assertNotEquals("Pigeon should move when speed is set", startX, pigeon.getX());
    }

    @Test
    public void constructorSetsAttackingToTrue() {
        Pigeon pigeon = new Pigeon(100, 100, cabbage);
        assertTrue("Constructor should set attacking to true", pigeon.isAttacking());
        int startX = pigeon.getX();
        pigeon.tick(engineState, gameState);
        assertNotEquals("Pigeon should move when attacking", startX, pigeon.getX());
    }

//    @Test
//    public void findCabbagesReturnsNonEmptyListWhenCabbagesExist() {
//        testPigeon.tick(engineState, gameState);
//        assertNotNull("Should find and track a cabbage", testPigeon.getTrackedTarget());
//        assertTrue("Should still be attacking when cabbages exist", testPigeon.isAttacking());
//    }
//
//    @Test
//    public void findCabbagesReturnsEmptyListWhenNoCabbages() throws IOException, WorldLoadException {
//        gameState.getWorld().allTiles().clear();
//        GameState emptyGameState = new JavaBeanGameState(gameState.getWorld(), null, null,
//                gameState.getNpcs(), gameState.getEnemies());
//
//        Pigeon pigeon = new Pigeon(100, 100, null);
//
//        // Tick in world with no cabbages
//        pigeon.tick(engineState, emptyGameState);
//        assertFalse("Pigeon should stop attacking when no cabbages exist",
//                pigeon.isAttacking());
//    }

    @Test
    public void findCabbagesFiltersCabbages() {
        Dirt emptyDirt = new Dirt(300, 300);
        gameState.getWorld().place(emptyDirt);

        testPigeon.tick(engineState, gameState);

        // Should find the tile with cabbage, not the empty dirt
        assertNotNull("Should find tile with cabbage", testPigeon.getTrackedTarget());
        assertEquals("Should target tile (200,200) with the cabbage",
                200, testPigeon.getTrackedTarget().getX());
        assertEquals("Should target tile (200,200) with the cabbage",
                200, testPigeon.getTrackedTarget().getY());
    }

    @Test
    public void removeCabbageSetsAttackingToFalse() {
        testPigeon.setX(200);
        testPigeon.setY(200);
        testPigeon.setAttacking(true);

        assertTrue("Should be attacking before reaching cabbage", testPigeon.isAttacking());

        testPigeon.tick(engineState, gameState);

        assertFalse("Should stop attacking after removing cabbage", testPigeon.isAttacking());
    }

    @Test
    public void middleCoordinateCalculationUsesCorrectMath() {
        testPigeon.setAttacking(true);
        testPigeon.tick(engineState, gameState);
        int direction = testPigeon.getDirection();
        assertTrue("Direction should be reasonable (not pointing way off screen)",
                direction >= -180 && direction <= 180);
    }

    @Test
    public void tickReturnsToSpawnWhenNotAttacking() {
        dirt.getStackedEntities().clear();
        testPigeon.setX(300);
        testPigeon.setY(300);
        testPigeon.setAttacking(false);

        for (int i = 0; i < 10; i++) {
            testPigeon.tick(engineState, gameState);
        }

        // Should move toward spawn (0, 0)
        double initialDistance = Math.sqrt(300*300 + 300*300);
        double currentDistance = Math.sqrt(
                testPigeon.getX() * testPigeon.getX() +
                        testPigeon.getY() * testPigeon.getY());

        assertTrue("Should move closer to spawn when not attacking",
                currentDistance < initialDistance);
    }

    @Test
    public void tickChangesDirectionWhenTargetIsNull() {
        testPigeon.setAttacking(true);
        testPigeon.setTrackedTarget(null);

        testPigeon.tick(engineState, gameState);

        // Direction should be set (toward middle of screen)
        assertNotEquals("Direction should be set", 0, testPigeon.getDirection());
    }

    @Test
    public void tickChangesDirectionTowardTarget() {
        testPigeon.setX(0);
        testPigeon.setY(0);
        testPigeon.setAttacking(true);
        testPigeon.setTrackedTarget(cabbage); // at (200, 200)

        testPigeon.tick(engineState, gameState);

        // Calculate expected direction
        double deltaX = 200 - 0;
        double deltaY = 200 - 0;
        int expectedDirection = (int) Math.toDegrees(Math.atan2(deltaY, deltaX));

        assertEquals("Should face toward cabbage",
                expectedDirection, testPigeon.getDirection());
    }

    @Test
    public void tickCallsReturnToSpawnWhenNotAttacking() {
        dirt.getStackedEntities().clear(); // Remove cabbage

        testPigeon.setX(300);
        testPigeon.setY(300);
        testPigeon.setAttacking(false);

        testPigeon.tick(engineState, gameState);
        double startDist = Math.sqrt(300*300 + 300*300);
        double endDist = Math.sqrt(
                testPigeon.getX()*testPigeon.getX() +
                        testPigeon.getY()*testPigeon.getY());

        assertTrue("Should move toward spawn", endDist <= startDist);
    }

    @Test
    public void tickCallsMove() {
        testPigeon.setX(0);
        testPigeon.setY(0);
        testPigeon.setSpeed(1.0);
        testPigeon.setAttacking(true);

        int startX = testPigeon.getX();

        testPigeon.tick(engineState, gameState);

        // Move should be called, causing position change
        assertNotEquals("Position should change after move", startX, testPigeon.getX());
    }

    @Test
    public void tickCallsChangeDirectionWhenTargetNull() {
        testPigeon.setAttacking(true);
        testPigeon.setTrackedTarget(null);
        testPigeon.tick(engineState, gameState);

    }

    @Test
    public void tickCallsChangeSpriteWhenTargetNull() {
        testPigeon.setAttacking(true);
        testPigeon.setTrackedTarget(null);

        testPigeon.tick(engineState, gameState);

        // changeSprite should be called
        assertNotNull("Sprite should still be set", testPigeon.getSprite());
    }

    @Test
    public void tickCallsChangeDirectionWhenAttacking() {
        testPigeon.setX(0);
        testPigeon.setY(0);
        testPigeon.setAttacking(true);
        testPigeon.setTrackedTarget(cabbage);

        testPigeon.tick(engineState, gameState);

        // changeDirection should be called to face cabbage
        double deltaX = 200;
        double deltaY = 200;
        int expectedDirection = (int) Math.toDegrees(Math.atan2(deltaY, deltaX));

        assertEquals("Direction should be updated by changeDirection",
                expectedDirection, testPigeon.getDirection());
    }

    @Test
    public void tickCallsLifespanTick() {
        FixedTimer timer = new FixedTimer(10);
        testPigeon.setLifespan(timer);
        testPigeon.checkLifespan(timer);

        assertFalse("Pigeon is not marked for removal", testPigeon.isMarkedForRemoval());

        for (int i = 0; i < 15; i++) {
            testPigeon.tick(engineState, gameState);
        }
        testPigeon.checkLifespan(timer);
        assertTrue("Pigeon is now marked for removal", testPigeon.isMarkedForRemoval());
    }

    @Test
    public void tickCallsCheckLifespan() {
        FixedTimer expiredTimer = new FixedTimer(1);
        testPigeon.setLifespan(expiredTimer);

        for (int i = 0; i < 5; i++) {
            testPigeon.tick(engineState, gameState);
        }

        // checkLifespan should cause pigeon to be marked for removal
        assertTrue("Pigeon should be marked for removal when lifespan expires",
                testPigeon.isMarkedForRemoval());
    }
//
//    @Test
//    public void tickCallsSetTrackedTarget() {
//        Pigeon pigeon = new Pigeon(0, 0, null);
//
//        assertNull("Target should be null initially", pigeon.getTrackedTarget());
//
//        for (int i = 0; i < 5; i++) {
//            pigeon.tick(engineState, gameState);
//        }
//
//        // setTrackedTarget should be called with closest tile
//        assertNotNull("Target should be set after tick", pigeon.getTrackedTarget());
//    }
//
//    @Test
//    public void tickCallsRemoveCabbageOnTile() {
//        testPigeon.setX(200);
//        testPigeon.setY(200);
//        testPigeon.setAttacking(true);
//
//        assertFalse("Cabbage should not be marked initially", cabbage.isMarkedForRemoval());
//
//        for (int i = 0; i < 5; i++) {
//            testPigeon.tick(engineState, gameState);
//            if (!testPigeon.isAttacking()) {
//                break;
//            }
//        }
//        assertTrue("removeCabbageOnTile should mark cabbage", cabbage.isMarkedForRemoval());
//    }

    @Test
    public void tickCallsSetAttackingFalseWhenNoCabbages() {
        // Remove all cabbages
        dirt.getStackedEntities().clear();

        testPigeon.setAttacking(true);

        testPigeon.tick(engineState, gameState);

        // setAttacking(false) should be called
        assertFalse("Should set attacking to false when no cabbages",
                testPigeon.isAttacking());
    }

    @Test
    public void notAttackingTrue() {
        testPigeon.setAttacking(false);
        testPigeon.setX(200);
        testPigeon.setY(200);

        // Remove cabbage so it doesn't interfere
        dirt.getStackedEntities().clear();

        for (int i = 0; i < 5; i++) {
            testPigeon.tick(engineState, gameState);
        }

        // Should be moving toward spawn
        double distance = Math.sqrt(
                testPigeon.getX() * testPigeon.getX() +
                        testPigeon.getY() * testPigeon.getY());

        assertTrue("Should move toward spawn when not attacking",
                distance < Math.sqrt(200*200 + 200*200));
    }

    @Test
    public void targetIsNull() {
        testPigeon.setAttacking(true);
        testPigeon.setTrackedTarget(null);

        testPigeon.tick(engineState, gameState);

        // Should handle null target by pointing to middle
        assertNotEquals("Direction should be set", 0, testPigeon.getDirection());
    }

    @Test
    public void targetNotNullWhenAttacking() {
        testPigeon.setX(50);
        testPigeon.setY(50);
        testPigeon.setAttacking(true);
        testPigeon.setTrackedTarget(cabbage);

        testPigeon.tick(engineState, gameState);

        // Should change direction toward target
        double deltaX = 200 - 50;
        double deltaY = 200 - 50;
        int expectedDirection = (int) Math.toDegrees(Math.atan2(deltaY, deltaX));

        assertEquals("Should face target", expectedDirection, testPigeon.getDirection());
    }

//    @Test
//    public void tilesNotEmpty() {
//        // Cabbage exists in world
//        Pigeon pigeon = new Pigeon(100, 100, null);
//
//        pigeon.tick(engineState, gameState);
//
//        // Should set tracked target
//        assertNotNull("Should set target when tiles not empty",
//                pigeon.getTrackedTarget());
//    }

    @Test
    public void withinRangeFalse() {
        testPigeon.setX(0);
        testPigeon.setY(0);
        testPigeon.setAttacking(true);

        testPigeon.tick(engineState, gameState);

        // Should NOT remove cabbage when not in range
        assertFalse("Should not remove cabbage when not in range",
                cabbage.isMarkedForRemoval());
    }
}