package scenarios.newTests;

import builder.JavaBeanFarm;
import builder.entities.npc.enemies.Pigeon;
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
    private static final Dimensions dimensions = new TileGrid(TILES_PER_ROW, SIZE);
    private AnalyserManager data;

    @Before
    public void setUp() throws IOException, WorldLoadException {
        ScenarioDetails details = new ScenarioDetails(PLAYER_X, PLAYER_Y, 9, 2);
        details.addCabbage(380, 350);
        details.addMagpieSpawner(0, 0, 100);
        final Game game =
                new JavaBeanFarm(
                        dimensions,
                        new FileReader("resources/testmaps/beeTest.map"),
                        details.toReader());

        data = new AnalyserManager();
        final MockCore core = new MockCore(data);
        final Engine engine = new Engine(game, dimensions, core);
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
    public void trackedTargetNotNull() {
        testPigeon.attack(pigeonTarget, SpriteGallery.pigeon);
        assertNotNull("Target should not be null", testPigeon.getTrackedTarget());
    }

    @Test
    public void attackingIsABoolean() {
        Boolean attacking = testPigeon.attacking;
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

    }

    @Test
    public void pigeonDirection() {
        if (testPigeon.attacking) {
            double deltaX = pigeonTarget.getX() - testPigeon.getX();
            double deltaY = pigeonTarget.getY() - testPigeon.getY();
            assertEquals(this.testPigeon.getDirection(), (int) Math.toDegrees(Math.atan2(deltaY, deltaX)));
        }
    }
}
