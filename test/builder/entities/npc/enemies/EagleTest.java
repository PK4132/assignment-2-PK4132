package builder.entities.npc.enemies;

import builder.JavaBeanFarm;
import builder.entities.resources.Cabbage;
import builder.entities.tiles.Dirt;
import builder.world.WorldLoadException;
import engine.Engine;
import engine.game.Game;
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

import static org.junit.Assert.assertEquals;

public class EagleTest {
    private Eagle testEagle;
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
        testEagle = new Eagle(0, 0, cabbage);
        this.details = new ScenarioDetails(PLAYER_X, PLAYER_Y, 9, 2);
        details.addEntity(dirt);
        dirt.getStackedEntities().add(cabbage);
        details.addEntity(testEagle);
        this.game =
                new JavaBeanFarm(
                        dimensions,
                        new FileReader("resources/testmaps/eagleTest.map"),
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

    @Test
    public void testConstructor() {
        Eagle eagle = new Eagle(100, 150, cabbage);
        assertEquals(100, eagle.getX());
        assertEquals(150, eagle.getY());
        assertEquals(cabbage, eagle.getTrackedTarget());
    }

    @Test
    public void testSetterMethods() {
        assertEquals(0, testEagle.getX());
        assertEquals(0, testEagle.getY());
        testEagle.setX(50);
        testEagle.setY(100);
        assertEquals(50, testEagle.getX());
        assertEquals(100, testEagle.getY());
    }
}