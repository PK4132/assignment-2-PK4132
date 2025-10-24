package builder.entities.npc.enemies;

import builder.GameState;
import builder.JavaBeanGameState;
import builder.entities.npc.NpcManager;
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
import scenarios.analysers.AnalyserManager;
import scenarios.mocks.MockEngineState;

import java.io.IOException;

import static org.junit.Assert.assertEquals;

public class EagleTest {
    private Eagle testEagle;
    private Player player;
    private EngineState engineState;
    private TinyInventory tinyInventory;
    private GameState gameState;
    private static final int PLAYER_X = 400;
    private static final int PLAYER_Y = 400;
    private static final int SIZE = 800;
    private static final int TILES_PER_ROW = 10;
    private static final Dimensions dimensions = new TileGrid(TILES_PER_ROW, SIZE);

    @Before
    public void setUp() throws IOException, WorldLoadException {
        player = new ChickenFarmer(PLAYER_X, PLAYER_Y);
        testEagle = new Eagle(0, 0, player);
        engineState = new MockEngineState(dimensions);
        BeanWorld world = WorldBuilder.empty();
        tinyInventory = new TinyInventory(5, 10, 10);
        NpcManager npcManager = new NpcManager();
        EnemyManager enemyManager = new EnemyManager(dimensions);

        gameState =
                new JavaBeanGameState(world, player, tinyInventory, npcManager, enemyManager);

    }

    @Test
    public void testConstructor() {
        Eagle eagle = new Eagle(100, 150, player);
        assertEquals(100, eagle.getX());
        assertEquals(150, eagle.getY());
        assertEquals(player, eagle.getTrackedTarget());

        assertEquals("Sprite should be assigned correctly", eagle.getSprite(),
                SpriteGallery.eagle.getSprite("default"));
        assertEquals("Speed should be assigned correctly", 2, eagle.getSpeed(), 0.001);
        assertEquals("Attacking status should be assigned correctly", true, eagle.isAttacking());
    }

    @Test
    public void testSetSpawn() {
        assertEquals("SpawnX should be at 0", 0, testEagle.getSpawnX());
        assertEquals("SpawnY should be at 0", 0, testEagle.getSpawnY());
        testEagle.setInitialSpawnX(50);
        testEagle.setInitialSpawnY(50);
        assertEquals("SpawnX should be updated to 50", 50, testEagle.getSpawnX());
        assertEquals("SpawnY should be updated to 50", 50, testEagle.getSpawnY());
    }

    @Test
    public void test() {

    }

}