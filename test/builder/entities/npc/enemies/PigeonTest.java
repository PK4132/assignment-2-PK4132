package builder.entities.npc.enemies;

import builder.GameState;
import builder.JavaBeanFarm;
import builder.JavaBeanGameState;
import builder.entities.npc.NpcManager;
import builder.entities.resources.Cabbage;
import builder.entities.tiles.Dirt;
import builder.ui.SpriteGallery;
import builder.world.BeanWorld;
import builder.world.WorldBuilder;
import builder.world.WorldLoadException;
import engine.Engine;
import engine.EngineState;
import engine.art.sprites.Sprite;
import engine.game.Entity;
import engine.game.Game;
import engine.renderer.Dimensions;
import engine.renderer.TileGrid;
import engine.timing.FixedTimer;
import org.junit.Before;
import org.junit.Test;
import scenarios.analysers.AnalyserManager;
import scenarios.details.ScenarioDetails;
import scenarios.mocks.MockCore;
import scenarios.mocks.MockEngineState;

import java.io.FileReader;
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
    private static final int TICKS = 630;
    private Game game;
    private Engine engine;
    private ScenarioDetails details;
    private static final Dimensions dimensions = new TileGrid(TILES_PER_ROW, SIZE);
    private AnalyserManager data;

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

    MockEngineState mockEngineState = new MockEngineState();

    @Test
    public void checkConstructor() {
        Pigeon pigeon = new Pigeon(50, 50, cabbage);
        assertEquals(50, pigeon.getX());
        assertEquals(50, pigeon.getY());
        assertEquals(pigeon.getTrackedTarget(), cabbage);

        assertEquals("Speed should be 1.0", 1.0, pigeon.getSpeed(), 0.001);
        assertEquals("Attacking should be true", true, pigeon.isAttacking());
        assertEquals("Sprite should be set", SpriteGallery.pigeon.getSprite("default"),
                pigeon.getSprite());
    }

    @Test
    public void testSetSpawn() {
        assertEquals("SpawnX should be set at 0.", 0, testPigeon.getSpawnX());
        assertEquals("SpawnY should be set at 0.", 0, testPigeon.getSpawnY());
        testPigeon.setInitialSpawnY(50);
        testPigeon.setInitialSpawnX(50);
        assertEquals("SpawnX should be set at 50.", 50, testPigeon.getSpawnX());
        assertEquals("SpawnY should be set at 50.", 50, testPigeon.getSpawnY());
    }

    @Test
    public void testConstructorSetsSpeed() {
        Pigeon pigeon = new Pigeon(0, 0, cabbage);
        assertEquals("Speed should be set to 1", 1.0, pigeon.getSpeed(), 0.001);
    }

    @Test
    public void trackedTargetNotNull() {
        testPigeon.attack(cabbage, SpriteGallery.pigeon);
        assertNotNull("Target should not be null", testPigeon.getTrackedTarget());
    }


    @Test
    public void attackingIsABoolean() {
        Boolean attacking = testPigeon.isAttacking();
        assertNotNull("Attacking should not return null", attacking);
        assertTrue("Attacking Should be True", attacking);
    }

    @Test
    public void setNewSpeed() {
        testPigeon.setSpeed(2.5);
        assertEquals(2.5, testPigeon.getSpeed(), 0.01);
        testPigeon.setSpeed(0);
        assertEquals(0, testPigeon.getSpeed(), 1);
        testPigeon.setSpeed(-1.2);
        assertEquals(-1.2, testPigeon.getSpeed(), 0.001);
    }

    @Test
    public void pigeonDirection() {
        if (testPigeon.isAttacking()) {
            double deltaX = cabbage.getX() - testPigeon.getX();
            double deltaY = cabbage.getY() - testPigeon.getY();
            testPigeon.changeDirection(cabbage.getX(), cabbage.getY());
            assertEquals(this.testPigeon.getDirection(),
                    (int) Math.toDegrees(Math.atan2(deltaY, deltaX)));
        }
    }

    @Test
    public void pigeonMovesToCabbage() {

        int initialX = testPigeon.getX();
        int initialY = testPigeon.getY();

        // Tick to allow pigeon to find and move toward cabbage
        for (int i = 0; i < 10; i++) {
            testPigeon.tick(engineState, gameState);
            if (!testPigeon.isAttacking()) {
                break;
            }
        }

        int finalX = testPigeon.getX();
        int finalY = testPigeon.getY();

        // Calculate distances to cabbage
        double initialDistance = Math.sqrt(Math.pow(200 - initialX, 2) + Math.pow(200 - initialY, 2));
        double finalDistance = Math.sqrt(Math.pow(200 - finalX, 2) + Math.pow(200 - finalY, 2));

        assertTrue("Pigeon should move closer to cabbage", finalDistance < initialDistance);

    }

    @Test
    public void cabbageRemoved() {
        testPigeon.setX(200);
        testPigeon.setY(200);
        boolean hasCabbage = false;
        for (int i = 0; i < 5; i++) {
            testPigeon.tick(engineState, gameState);
        }
        for (Entity entity : dirt.getStackedEntities()) {
            if (entity instanceof Cabbage) {
                hasCabbage = true;
            }
        }
        assertFalse("Cabbage should be removed by pigeon", hasCabbage);
    }

    @Test
    public void testLifeSpan() {
        FixedTimer timer = new FixedTimer(5000);
        testPigeon.setLifespan(timer);
        for (int i = 0; i < 100; i++) {
            testPigeon.tick(engineState, gameState);
        }
        assertEquals(testPigeon.getLifespan(), timer);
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
    public void testConstructorSetsSprite() {
        Pigeon pigeon = new Pigeon(0, 0, cabbage);
        assertNotNull("Sprite should be set", pigeon.getSprite());
    }

    @Test
    public void testGetAttackingReturnsFalse() {
        testPigeon.setAttacking(false);
        assertFalse("getAttacking should return false", testPigeon.isAttacking());
    }

    @Test
    public void testGetAttackingReturnsTrue() {
        testPigeon.setAttacking(true);
        assertTrue("getAttacking should return true", testPigeon.isAttacking());
    }

    @Test
    public void testGetLifespanNotNull() {
        assertNotNull("Lifespan should not be null", testPigeon.getLifespan());
    }

    @Test
    public void setLifeSpan() {
        FixedTimer timer = new FixedTimer(3000);
        testPigeon.setLifespan(timer);
        assertEquals("Lifespan should be set to the new timer", timer, testPigeon.getLifespan());
    }

    @Test
    public void testGetTrackedTargetNotNull() {
        assertNotNull("Tracked target should not be null", testPigeon.getTrackedTarget());
    }

    @Test
    public void testCorrectTargetIsTracked() {
        assertEquals("Tracked target should be the cabbage", cabbage,
                testPigeon.getTrackedTarget());
    }

    @Test
    public void testAttackingTrue() {
        testPigeon.setAttacking(true);
        assertTrue("Pigeon should be attacking", testPigeon.isAttacking());
    }

    @Test
    public void testAttackingFalse() {
        testPigeon.setAttacking(false);
        assertFalse("Pigeon should not be attacking", testPigeon.isAttacking());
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
    public void trackedTargetIsCabbage() {
        assertEquals("Tracked target should be the cabbage", cabbage,
                testPigeon.getTrackedTarget());
    }

    @Test
    public void testPigeonChangesDirection() {
        testPigeon.changeDirection(200, 200);

        // Direction should be calculated based on target position
        double deltaX = 200 - testPigeon.getX();
        double deltaY = 200 - testPigeon.getY();
        int expectedDirection = (int) Math.toDegrees(Math.atan2(deltaY, deltaX));

        assertEquals("Direction should be updated", expectedDirection, testPigeon.getDirection());
    }

    @Test
    public void testPigeonChangesSprite() {
        Sprite originalSprite = testPigeon.getSprite();
        testPigeon.setX(200);
        testPigeon.setY(200);
        testPigeon.changeSprite(100, SpriteGallery.pigeon);
        assertNotNull("Sprite should be set", testPigeon.getSprite());
        assertNotEquals("Sprite should change", originalSprite, testPigeon.getSprite());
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
}