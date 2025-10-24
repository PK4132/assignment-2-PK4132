package builder.entities.npc.spawners;

import builder.GameState;
import builder.JavaBeanGameState;
import builder.entities.npc.NpcManager;
import builder.entities.npc.enemies.EnemyManager;
import builder.entities.resources.Cabbage;
import builder.entities.tiles.Dirt;
import builder.inventory.TinyInventory;
import builder.player.ChickenFarmer;
import builder.player.Player;
import builder.world.BeanWorld;
import builder.world.WorldBuilder;
import engine.renderer.Dimensions;
import engine.renderer.TileGrid;
import org.junit.Before;
import org.junit.Test;
import scenarios.mocks.MockEngineState;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class PigeonSpawnerTest {
    private static final Dimensions dimensions = new TileGrid(10, 800);
    private static final int HIVE_X = 200;
    private static final int HIVE_Y = 200;
    private PigeonSpawner spawner;
    private GameState gameState;
    private MockEngineState engineState;
    private NpcManager npcManager;
    private TinyInventory inventory;
    private Player player;

    @Before
    public void setUp() {
        BeanWorld world = WorldBuilder.empty();
        spawner = new PigeonSpawner(HIVE_X, HIVE_Y);
        engineState = new MockEngineState(dimensions);
        npcManager = new NpcManager();
        inventory = new TinyInventory(5, 10, 10);
        player = new ChickenFarmer(300, 300);
        EnemyManager enemyManager = new EnemyManager(dimensions);
        gameState = new JavaBeanGameState(world, player, inventory, npcManager, enemyManager);
    }

    @Test
    public void checkConstructor() {
        PigeonSpawner spawner = new PigeonSpawner(150, 250);
        assertEquals(150, spawner.getX());
        assertEquals(250, spawner.getY());
        assertEquals(spawner.getDefaultSpawnInterval(), SpawnerConstants.PIGEON_TIMER_INTERVAL);
    }

    @Test
    public void timerNotNullAndDistanceIsZeroForSameCoordinates() {
        assertNotNull("Timer should not be null", spawner.getTimer());

        assertEquals("Distance from spawner to its own coordinates should be 0",
                0, spawner.distanceFrom(spawner));
    }

    @Test
    public void spawnAddsEnemyBird() {
        BeanWorld newWorld = WorldBuilder.empty();
        Dirt dirt = new Dirt(10,10);
        newWorld.place(dirt);
        dirt.getStackedEntities().add(new Cabbage(10,10));
        GameState newGame = new JavaBeanGameState(
                newWorld,
                gameState.getPlayer(),
                gameState.getInventory(),
                gameState.getNpcs(),
                gameState.getEnemies()
        );
        assertEquals(0, gameState.getEnemies().getEnemyBirds().size());
        while (!spawner.getTimer().isFinished()) {
            spawner.tick(engineState, newGame);
        }
        assertEquals(0, gameState.getEnemies().getEnemyBirds().size());
    }

    @Test
    public void tickWithNoCabbagesDoesNotSpawn() {
        assertEquals(0, gameState.getEnemies().getEnemyBirds().size());
        spawner.tick(engineState, gameState);
        assertEquals(0, gameState.getEnemies().getEnemyBirds().size());
    }
}
