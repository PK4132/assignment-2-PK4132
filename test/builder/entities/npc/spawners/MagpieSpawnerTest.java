package builder.entities.npc.spawners;

import builder.GameState;
import builder.JavaBeanGameState;
import builder.entities.npc.NpcManager;
import builder.entities.npc.enemies.EnemyManager;
import builder.inventory.Inventory;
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

public class MagpieSpawnerTest {
    private static final Dimensions dimensions = new TileGrid(10, 800);
    private static final int HIVE_X = 200;
    private static final int HIVE_Y = 200;
    private MagpieSpawner spawner;
    private GameState gameState;
    private MockEngineState engineState;
    private NpcManager npcManager;
    private TinyInventory inventory;
    private Player player;

    @Before
    public void setUp() {
        BeanWorld world = WorldBuilder.empty();
        spawner = new MagpieSpawner(HIVE_X, HIVE_Y);
        engineState = new MockEngineState(dimensions);
        npcManager = new NpcManager();
        inventory = new TinyInventory(5, 10, 10);
        player = new ChickenFarmer(300, 300);
        EnemyManager enemyManager = new EnemyManager(dimensions);
        gameState = new JavaBeanGameState(world, player, inventory, npcManager, enemyManager);
    }

    @Test
    public void checkConstructor() {
        MagpieSpawner spawner = new MagpieSpawner(150, 250);
        assertEquals(150, spawner.getX());
        assertEquals(250, spawner.getY());
        assertEquals(spawner.getDefaultSpawnInterval(), SpawnerConstants.MAGPIE_TIMER_INTERVAL);
    }

    @Test
    public void timerNotNullAndDistanceIsZeroForSameCoordinates() {
        assertNotNull("Timer should not be null", spawner.getTimer());

        assertEquals("Distance from spawner to its own coordinates should be 0",
                0, spawner.distanceFrom(spawner));
    }

    @Test
    public void spawnAddsEnemyBird() {
        assertEquals(0, gameState.getEnemies().getEnemyBirds().size());
        // call protected spawn directly to make the test deterministic
        spawner.spawn(gameState);
        assertEquals(2, gameState.getEnemies().getEnemyBirds().size());
    }
}
