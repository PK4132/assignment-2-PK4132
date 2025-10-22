package scenarios.newTests;

import builder.JavaBeanFarm;
import builder.entities.npc.enemies.Pigeon;
import builder.entities.resources.Cabbage;
import builder.entities.tiles.Dirt;
import builder.inventory.TinyInventory;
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
        dirt = new Dirt(200,200);
        cabbage = new Cabbage(200,200);
        testPigeon = new Pigeon(0,0, cabbage);
        this.details = new ScenarioDetails(PLAYER_X, PLAYER_Y, 9, 2);
        details.addEntity(dirt);
        details.addEntity(cabbage);
        details.addEntity(testPigeon);

//        details.addPigeonSpawner(0, 0, 100);
        this.game =
                new JavaBeanFarm(
                        dimensions,
                        new FileReader("resources/testmaps/beeTest.map"),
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
        assertEquals(0, testPigeon.getX());
        assertEquals(0, testPigeon.getY());
        assertEquals(testPigeon.getTrackedTarget(), cabbage);
    }



    @Test
    public void trackedTargetNotNull() {
        testPigeon.attack(cabbage, SpriteGallery.pigeon);
        assertNotNull("Target should not be null", testPigeon.getTrackedTarget());
    }

    @Test
    public void attackingIsABoolean() {
        Boolean attacking = testPigeon.getAttacking();
        assertNotNull("Attacking should not return null", attacking);
        assertTrue("Attacking Should be a boolean", attacking);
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
        boolean hasCabbage = true;
        for (int i = 0; i < 5; i++) {
            testPigeon.tick(mockEngineState);
        }
        for (Entity entity: dirt.getStackedEntities()) {
            hasCabbage = entity instanceof Cabbage;
        }
        assertFalse("Should have no cabbage on the dirt", hasCabbage);
        
    }

    @Test
    public void testLifeSpan() {
        FixedTimer timer = new FixedTimer(5000);
        testPigeon.setLifespan(timer);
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
}
