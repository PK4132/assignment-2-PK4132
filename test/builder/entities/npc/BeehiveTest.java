package builder.entities.npc;

import builder.GameState;
import builder.JavaBeanGameState;
import builder.entities.npc.enemies.EnemyManager;
import builder.entities.npc.enemies.Pigeon;
import builder.entities.npc.spawners.SpawnerConstants;
import builder.inventory.TinyInventory;
import builder.player.ChickenFarmer;
import builder.player.Player;
import builder.ui.SpriteGallery;
import builder.world.BeanWorld;
import builder.world.WorldBuilder;
import builder.world.WorldLoadException;
import engine.EngineState;
import engine.renderer.Dimensions;
import engine.renderer.TileGrid;
import org.junit.Before;
import org.junit.Test;
import scenarios.mocks.MockEngineState;

import java.io.IOException;

import static org.junit.Assert.assertEquals;

public class BeehiveTest {
    private BeeHive testBeeHive;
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

    @Before
    public void setUp() throws IOException, WorldLoadException {
        enemyPigeon = new Pigeon(200, 200, null);
        testBeeHive = new BeeHive(0, 0);
        engine = new MockEngineState(dimensions);
        player = new ChickenFarmer(PLAYER_X, PLAYER_Y);
        BeanWorld world = WorldBuilder.empty();
        tinyInventory = new TinyInventory(5, 10, 10);
        NpcManager npcManager = new NpcManager();
        EnemyManager enemyManager = new EnemyManager(dimensions);
        gameState = new JavaBeanGameState(world, player, tinyInventory, npcManager, enemyManager);
        gameState.getEnemies().getEnemyBirds().add(enemyPigeon);
    }

    @Test
    public void checkConstructor() {
        Scarecrow scarecrow = new Scarecrow(50, 50);
        assertEquals(50, scarecrow.getX());
        assertEquals(50, scarecrow.getY());
        assertEquals(SpriteGallery.scarecrow.getSprite("default"), scarecrow.getSprite());
    }

    @Test
    public void ConstructorSetsSpeed() {
        BeeHive beeHive = new BeeHive(100, 100);
        assertEquals("Speed should be set to 0", 0, beeHive.getSpeed(), 0.001);
    }

    @Test
    public void testCost() {
        assertEquals(2, BeeHive.COIN_COST);
        assertEquals(2, BeeHive.COIN_COST);
    }

    @Test
    public void testDefaultSpawnInterval() {
        BeeHive beeHive = new BeeHive(100, 100);
        assertEquals(SpawnerConstants.BEEHIVE_TIMER_INTERVAL, beeHive.getDefaultSpawnInterval());
    }
}
