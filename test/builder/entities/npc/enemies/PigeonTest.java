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
    public void removeCabbageSetsAttackingToFalse() {
        testPigeon.setX(200);
        testPigeon.setY(200);
        testPigeon.setAttacking(true);

        assertTrue("Should be attacking before reaching cabbage", testPigeon.isAttacking());

        testPigeon.tick(engineState, gameState);

        assertFalse("Should stop attacking after removing cabbage", testPigeon.isAttacking());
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
}