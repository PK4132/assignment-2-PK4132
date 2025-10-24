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
import scenarios.mocks.MockEngineState;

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


}
