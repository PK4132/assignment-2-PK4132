package builder.entities.npc.enemies;

import builder.GameState;
import builder.JavaBeanGameState;
import builder.entities.npc.NpcManager;
import builder.entities.npc.spawners.MagpieSpawner;
import builder.entities.npc.spawners.Spawner;
import builder.entities.resources.Cabbage;
import builder.entities.tiles.Dirt;
import builder.inventory.TinyInventory;
import builder.player.ChickenFarmer;
import builder.player.Player;
import builder.world.BeanWorld;
import builder.world.WorldBuilder;
import engine.EngineState;
import engine.renderer.Dimensions;
import engine.renderer.TileGrid;
import org.junit.Before;
import org.junit.Test;
import scenarios.mocks.MockEngineState;

import static org.junit.Assert.*;

public class EnemyManagerTest {
    private EnemyManager enemyManager;
    private NpcManager npcManager;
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
    public void setUp() {
        BeanWorld world = WorldBuilder.empty();
        player = new ChickenFarmer(PLAYER_X, PLAYER_Y);
        tinyInventory = new TinyInventory(5, 10, 10);
        engineState = new MockEngineState(dimensions);
        npcManager = new NpcManager();
        enemyManager = new EnemyManager(dimensions);
        gameState = new JavaBeanGameState(world, player, tinyInventory, npcManager, enemyManager);
    }

    @Test
    public void birdsMarkedForRemoval() {
        Magpie magpie1 = new Magpie(10,10, player);
        Magpie magpie2 = new Magpie(20,20, player);
        gameState.getEnemies().getEnemyBirds().add(magpie1);
        gameState.getEnemies().getEnemyBirds().add(magpie2);
        int expectedSize = 2;
        assertEquals(gameState.getEnemies().getEnemyBirds().size(), expectedSize);
        magpie1.markForRemoval();
        enemyManager.cleanup();
        Boolean stillAlive = gameState.getEnemies().getEnemyBirds().contains(magpie1);
        expectedSize = 1;
        assertFalse(stillAlive);
        assertEquals(gameState.getEnemies().getEnemyBirds().size(), expectedSize);
    }

    @Test
    public void MkMNotNull() {
        Magpie newMagpie = enemyManager.mkM(player);
        assertEquals(gameState.getEnemies().getEnemyBirds().size(), 1);
        assertTrue(gameState.getEnemies().getEnemyBirds().get(0) instanceof Magpie);
        assertNotNull(newMagpie);
    }

    @Test
    public void MkENotNull() {
        Eagle newEagle = enemyManager.mkE(player);
        enemyManager.getEnemyBirds().add(newEagle);
        assertEquals(gameState.getEnemies().getEnemyBirds().size(), 1);
        assertTrue(gameState.getEnemies().getEnemyBirds().get(0) instanceof Eagle);
        assertNotNull(newEagle);
    }

    @Test
    public void MkPNotNull() {
        Dirt dirt = new Dirt(10, 10);
        Cabbage cabbage = new Cabbage(10, 10);
        gameState.getWorld().place(dirt);
        dirt.getStackedEntities().add(cabbage);
        Pigeon newPigeon = enemyManager.mkP(cabbage);
        assertEquals(gameState.getEnemies().getEnemyBirds().size(), 1);
        assertTrue(gameState.getEnemies().getEnemyBirds().get(0) instanceof Pigeon);
        assertNotNull(newPigeon);
    }

    @Test
    public void testRender() {
        Magpie magpie1 = new Magpie(10,10, player);
        Magpie magpie2 = new Magpie(20,20, player);
        Eagle eagle = new Eagle(30, 30, player);
        enemyManager.getEnemyBirds().add(magpie1);
        enemyManager.getEnemyBirds().add(magpie2);
        enemyManager.getEnemyBirds().add(eagle);
        enemyManager.render();
        assertFalse(enemyManager.render().isEmpty());
        assertTrue(enemyManager.getEnemyBirds().get(0) instanceof Magpie);
        assertTrue(enemyManager.getEnemyBirds().get(1) instanceof Magpie);
        assertTrue(enemyManager.getEnemyBirds().get(2) instanceof Eagle);
    }

    @Test
    public void tickRemovesDeadEnemy() {
        Magpie deadMagpie = new Magpie(10, 10, player);
        enemyManager.getEnemyBirds().add(deadMagpie);
        assertEquals(1, enemyManager.getEnemyBirds().size());
        deadMagpie.markForRemoval();
        for (int i = 0; i < 20; i++) {
            enemyManager.tick(engineState, gameState);
            if (enemyManager.getEnemyBirds().isEmpty()) {
                break;
            }
        }
        assertTrue(enemyManager.getEnemyBirds().isEmpty());
    }

    @Test
    public void tickCallsSpawnerTick() {
        Spawner spawner = new MagpieSpawner(0,0);
        enemyManager.add(spawner);
        enemyManager.tick(engineState, gameState);
    }

    @Test
    public void tickCallsMagpieTick() {
        Magpie magpie = new Magpie(10, 10, player);
        int initialX = magpie.getX();
        int initialY = magpie.getY();
        enemyManager.getEnemyBirds().add(magpie);
        enemyManager.tick(engineState, gameState);
        assertNotEquals(magpie.getX(), initialX);
        assertNotEquals(magpie.getY(), initialY);
    }

    @Test
    public void tickCallsEagleTick() {
        Eagle eagle = new Eagle(10, 10, player);
        int initialX = eagle.getX();
        int initialY = eagle.getY();
        enemyManager.getEnemyBirds().add(eagle);
        enemyManager.tick(engineState, gameState);
        assertNotEquals(eagle.getX(), initialX);
        assertNotEquals(eagle.getY(), initialY);
    }

    @Test
    public void tickCallsPigeonTick() {
        Dirt dirt = new Dirt(40, 40);
        Cabbage cabbage = new Cabbage(40, 40);
        gameState.getWorld().place(dirt);
        dirt.getStackedEntities().add(cabbage);
        Pigeon pigeon = new Pigeon(10, 10, player);
        int initialX = pigeon.getX();
        enemyManager.getEnemyBirds().add(pigeon);
        enemyManager.tick(engineState, gameState);
        assertNotEquals(pigeon.getX(), initialX);
    }
}
