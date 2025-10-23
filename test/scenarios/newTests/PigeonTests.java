package scenarios.newTests;

import builder.JavaBeanFarm;
import builder.entities.npc.enemies.Pigeon;
import builder.entities.resources.Cabbage;
import builder.entities.tiles.Dirt;
import builder.ui.SpriteGallery;
import builder.world.WorldLoadException;
import engine.Engine;
import engine.game.Entity;
import engine.game.Game;
import engine.game.HasPosition;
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

public class PigeonTests {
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
        dirt = new Dirt(200, 200);
        cabbage = new Cabbage(200, 200);
        testPigeon = new Pigeon(0, 0, cabbage);
        this.details = new ScenarioDetails(PLAYER_X, PLAYER_Y, 9, 2);
        details.addEntity(dirt);
        dirt.getStackedEntities().add(cabbage);
//        details.addEntity(cabbage);
        details.addEntity(testPigeon);

//        details.addPigeonSpawner(0, 0, 100);
        this.game =
                new JavaBeanFarm(
                        dimensions,
                        new FileReader("resources/testmaps/pigeonTest.map"),
                        details.toReader());

        data = new AnalyserManager();
        final MockCore core = new MockCore(data);
        this.engine = new Engine(game, dimensions, core);
        MockEngineState state = new MockEngineState(dimensions);
        for (int i = 0; i < TICKS; i += 1) {
            state = state.withFrame(i);
            if (i == 40) { // flip to hive placer
                state = state.press('4').leftClick();
            }

            core.setState(state);
            engine.tick();
        }
    }


    MockEngineState mockEngineState = new MockEngineState();

    @Test
    public void checkConstructor() {
        Pigeon pigeon = new Pigeon(50, 50, cabbage);
        assertEquals(50, pigeon.getX());
        assertEquals(50, pigeon.getY());
        assertEquals(pigeon.getTrackedTarget(), cabbage);
    }

    @Test
    public void testNegativeSpawn() {
        Pigeon pigeon = new Pigeon(-1,-1, cabbage);
        assertEquals(pigeon.getSpawnX(), -1);
        assertEquals(pigeon.getSpawnY(), -1);
    }

    @Test
    public void testSetSpawn() {
        assertEquals("SpawnX should be set at 0.",0, testPigeon.getSpawnX());
        assertEquals("SpawnY should be set at 0.", 0, testPigeon.getSpawnY());
        testPigeon.setInitialSpawnY(50);
        testPigeon.setInitialSpawnX(50);
        assertEquals("SpawnX should be set at 50.",50, testPigeon.getSpawnX());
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

    public void setTarget() {
        Pigeon pigeon = new Pigeon(0, 0, null);
        pigeon.attack(cabbage, SpriteGallery.pigeon);
        assertEquals("Tracked target should be cabbage", cabbage, pigeon.getTrackedTarget());
    }

    @Test
    public void attackingIsABoolean() {
        Boolean attacking = testPigeon.getAttacking();
        assertNotNull("Attacking should not return null", attacking);
        assertTrue("Attacking Should be True", attacking);
    }

    @Test
    public void testSpeedCanBeZero() {
        testPigeon.setSpeed(0);
        assertEquals(0, testPigeon.getSpeed(), 1);
    }

    @Test
    public void negativeSpeed() {
        testPigeon.setSpeed(-1.2);
        assertEquals(-1.2, testPigeon.getSpeed(), 0.001);

    }

    @Test
    public void pigeonDirection() {
        if (testPigeon.getAttacking()) {
            double deltaX = cabbage.getX() - testPigeon.getX();
            double deltaY = cabbage.getY() - testPigeon.getY();
            testPigeon.changeDirection(cabbage.getX(), cabbage.getY());
            assertEquals(this.testPigeon.getDirection(), (int) Math.toDegrees(Math.atan2(deltaY, deltaX)));
        }
    }

    @Test
    public void pigeonMovesToCabbage() {

        int initialX = testPigeon.getX();
        int initialY = testPigeon.getY();

        // Tick to allow pigeon to find and move toward cabbage
        for (int i = 0; i < 50; i++) {
            testPigeon.tick(mockEngineState);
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
            testPigeon.tick(mockEngineState);
        }
        for (Entity entity : dirt.getStackedEntities()) {
            if (entity instanceof Cabbage) {
                hasCabbage = true;
            }

        }
        assertFalse("Should have no cabbage on the dirt", hasCabbage);

    }

    @Test
    public void testLifeSpan() {
        FixedTimer timer = new FixedTimer(5000);
        testPigeon.setLifespan(timer);
        for (int i = 0; i < 100; i++) {
            testPigeon.tick(mockEngineState);
        }
        assertEquals(testPigeon.getLifespan(), timer);
    }

    @Test
    public void multiplePigeonsCanExistSimultaneously() {
        Pigeon pigeon2 = new Pigeon(100, 100, null);

        // Both should tick without interference
        testPigeon.tick(mockEngineState);
        pigeon2.tick(mockEngineState);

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
        assertFalse("getAttacking should return false", testPigeon.getAttacking());
    }

    @Test
    public void testGetAttackingReturnsTrue() {
        testPigeon.setAttacking(true);
        assertTrue("getAttacking should return true", testPigeon.getAttacking());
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
        assertEquals("Tracked target should be the cabbage", cabbage, testPigeon.getTrackedTarget());
    }

    @Test
    public void testAttackingTrue() {
        testPigeon.setAttacking(true);
        assertTrue("Pigeon should be attacking", testPigeon.getAttacking());
    }

    @Test
    public void testPigeonMovesWhenTicked() {
        int initialX = testPigeon.getX();
        int initialY = testPigeon.getY();

        testPigeon.tick(mockEngineState);

        // Position should change after ticking (unless already at target)
        boolean moved = (testPigeon.getX() != initialX) || (testPigeon.getY() != initialY);
        assertTrue("Pigeon should move when ticked", moved);
    }

    @Test
    public void trackedTargetIsCabbage() {
        assertEquals("Tracked target should be the cabbage", cabbage, testPigeon.getTrackedTarget());
    }

    @Test
    public void testPigeonChangesDirection() {
        int oldDirection = testPigeon.getDirection();
        testPigeon.changeDirection(200, 200);

        // Direction should be calculated based on target position
        double deltaX = 200 - testPigeon.getX();
        double deltaY = 200 - testPigeon.getY();
        int expectedDirection = (int) Math.toDegrees(Math.atan2(deltaY, deltaX));

        assertEquals("Direction should be updated", expectedDirection, testPigeon.getDirection());
    }

    @Test
    public void testPigeonChangesSprite() {
        testPigeon.changeSprite(100, SpriteGallery.pigeon);
        assertNotNull("Sprite should be set", testPigeon.getSprite());
    }
}