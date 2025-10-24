package builder.entities.npc;

import builder.GameState;
import builder.JavaBeanFarm;
import builder.JavaBeanGameState;
import builder.entities.npc.enemies.EnemyManager;
import builder.entities.npc.enemies.Pigeon;
import builder.inventory.TinyInventory;
import builder.player.ChickenFarmer;
import builder.player.Player;
import builder.world.BeanWorld;
import builder.world.WorldBuilder;
import builder.world.WorldLoadException;
import engine.Engine;
import engine.EngineState;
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

public class GuardBeeTest {
    private GuardBee testBee;
    private Player player;
    private Pigeon enemyPigeon;
    private EngineState engine;
    private GameState gameState;
    private TinyInventory tinyInventory;
    private static final int PLAYER_X = 380;
    private static final int PLAYER_Y = 420;
    private static final int SIZE = 800;
    private static final int TILES_PER_ROW = 10;
    private static final Dimensions dimensions = new TileGrid(TILES_PER_ROW, SIZE);
    private AnalyserManager data;

    @Before
    public void setUp() throws IOException, WorldLoadException {
        enemyPigeon = new Pigeon(200, 200, null);
        testBee = new GuardBee(0, 0, enemyPigeon);
        engine = new MockEngineState(dimensions);
        player = new ChickenFarmer(PLAYER_X, PLAYER_Y);
        BeanWorld world = WorldBuilder.empty();
        tinyInventory = new TinyInventory(5, 10, 10);
        NpcManager npcManager = new NpcManager();
        EnemyManager enemyManager = new EnemyManager(dimensions);
        gameState = new JavaBeanGameState(world, player, tinyInventory, npcManager, enemyManager);

    }

    @Test
    public void checkConstructor() {
        GuardBee bee = new GuardBee(50, 50, enemyPigeon);
        assertEquals(50, bee.getX());
        assertEquals(50, bee.getY());
        assertEquals(bee.getTrackedTarget(), enemyPigeon);
    }

    @Test
    public void testSetSpawn() {
        assertEquals("SpawnX should be set at 0.",0, testBee.getX());
        assertEquals("SpawnY should be set at 0.", 0, testBee.getY());
        testBee.setX(50);
        testBee.setY(50);
        assertEquals("SpawnX should be set at 50.",50, testBee.getX());
        assertEquals("SpawnY should be set at 50.", 50, testBee.getY());
    }

    @Test
    public void setNewSpeed() {
        testBee.setSpeed(2.5);
        assertEquals(2.5, testBee.getSpeed(), 0.01);
    }

    @Test
    public void setNewDirection() {
        testBee.setDirection(90);
        assertEquals(90, testBee.getDirection());
    }

    @Test
    public void ConstructorSetsSpeed() {
        GuardBee bee = new GuardBee(0, 0, enemyPigeon);
        assertEquals("Speed should be set to 2", 2.0, bee.getSpeed(), 0.001);
    }

    @Test
    public void trackedTargetNotNull() {
        assertNotNull("Target should not be null", testBee.getTrackedTarget());
    }

    @Test
    public void testLifespanSetterGetter() {
        FixedTimer timer = new FixedTimer(100);
        testBee.setLifespan(timer);
        assertEquals("Lifespan should be set to 100", timer, testBee.getLifespan());
    }

    @Test
    public void movesTowardsPigeon() {
        int initialX = testBee.getX();
        int initialY = testBee.getY();

        // Tick to allow pigeon to find and move toward cabbage
        for (int i = 0; i < 50; i++) {
            testBee.tick(engine, gameState);
        }

        int finalX = testBee.getX();
        int finalY = testBee.getY();

        // Calculate distances to cabbage
        double initialDistance = Math.sqrt(Math.pow(200 - initialX, 2) + Math.pow(200 - initialY, 2));
        double finalDistance = Math.sqrt(Math.pow(200 - finalX, 2) + Math.pow(200 - finalY, 2));

        assertTrue("Pigeon should move closer to cabbage", finalDistance < initialDistance);
    }
}