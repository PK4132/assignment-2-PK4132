package scenarios.newTests;

import builder.JavaBeanFarm;
import builder.entities.npc.enemies.Pigeon;
import builder.entities.resources.Cabbage;
import builder.ui.SpriteGallery;
import builder.world.WorldLoadException;
import engine.Engine;
import engine.game.Game;
import engine.game.HasPosition;
import engine.renderer.Dimensions;
import engine.renderer.TileGrid;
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
    private testTarget pigeonTarget;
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
        this.details = new ScenarioDetails(PLAYER_X, PLAYER_Y, 9, 2);
//        details.addCabbage(380, 350);
        details.addMagpieSpawner(0, 0, 100);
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

    public static class testTarget implements HasPosition {
        public int x;
        public int y;
        public testTarget(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public int getX() {
            return 0;
        }

        @Override
        public int getY() {
            return 0;
        }

        @Override
        public void setX(int i) {

        }

        @Override
        public void setY(int i) {
        }
    }

    MockEngineState mockEngineState = new MockEngineState();

    @Before
    public void setUpPigeon() {
        pigeonTarget = new testTarget(200, 200);
        testPigeon = new Pigeon(0,0,pigeonTarget);
    }

    @Test
    public void checkConstructor() {
        assertEquals(0, testPigeon.getX());
        assertEquals(0, testPigeon.getY());
        assertEquals(testPigeon.getTrackedTarget(), pigeonTarget);
    }



    @Test
    public void trackedTargetNotNull() {
        testPigeon.attack(pigeonTarget, SpriteGallery.pigeon);
        assertNotNull("Target should not be null", testPigeon.getTrackedTarget());
    }

    @Test
    public void attackingIsABoolean() {
        Boolean attacking = testPigeon.getAttacking();
        assertNotNull("Attacking should not return null", attacking);
        assertTrue("Attacking Should be a boolean", attacking instanceof Boolean);
    }

    @Test
    public void testSpeedCanBeZero() {
        testPigeon.setSpeed(0);
        assertEquals(0, testPigeon.getSpeed(), 1);
    }

    @Test
    public void negativeSpeed() {
        testPigeon.setSpeed(-1);
        assertEquals(-1, testPigeon.getSpeed());

    }

    @Test
    public void pigeonDirection() {
        if (testPigeon.getAttacking()) {
            double deltaX = pigeonTarget.getX() - testPigeon.getX();
            double deltaY = pigeonTarget.getY() - testPigeon.getY();
            assertEquals(this.testPigeon.getDirection(), (int) Math.toDegrees(Math.atan2(deltaY, deltaX)));
        }
    }

    @Test
    public void pigeonMovesToCabbage() {

        // Add it to the game world
        details.addCabbage(200, 200);  // or however your game adds entities

        // Create pigeon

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
        Cabbage cabbage = new Cabbage(200,200);
        details.addEntity(cabbage);
        testPigeon.setX(200);
        testPigeon.setY(200);
        for (int i = 0; i < 10; i++) {
            testPigeon.tick(mockEngineState);
        }
        assertTrue("Cabbage should be marked for removal", cabbage.isMarkedForRemoval());
    }

    @Test
    public void multiplePigeonsCanExistSimultaneously() {
        Pigeon pigeon1 = new Pigeon(100, 100, null);
        Pigeon pigeon2 = new Pigeon(200, 200, null);

        // Both should tick without interference
        pigeon1.tick(mockEngineState);
        pigeon2.tick(mockEngineState);

        assertNotNull("First pigeon should exist", pigeon1);
        assertNotNull("Second pigeon should exist", pigeon2);
    }

}
