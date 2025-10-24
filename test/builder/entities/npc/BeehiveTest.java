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

import static org.junit.Assert.*;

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
        BeeHive beeHive = new BeeHive(50, 50);
        assertEquals(50, beeHive.getX());
        assertEquals(50, beeHive.getY());
        assertEquals(SpriteGallery.hive.getSprite("default"), beeHive.getSprite());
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

    @Test
    public void isNotClose() {
        enemyPigeon.setX(400);
        enemyPigeon.setY(400);
        testBeeHive.checkAndSpawnBee(gameState.getEnemies().getEnemyBirds());
        assertEquals(0, gameState.getNpcs().getNpcList().size());
    }

    @Test
    public void testSuperTickCalled() {
        testBeeHive.setX(100);
        testBeeHive.setY(100);
        testBeeHive.setSpeed(0); // Beehive doesn't move

        int startX = testBeeHive.getX();

        testBeeHive.tick(engine, gameState);
        assertEquals("Beehive should not move (speed is 0)", startX, testBeeHive.getX());
    }

    @Test
    public void interactAddsBeeWhenEnemyClose() {
        enemyPigeon.setX(100);
        enemyPigeon.setY(0);

        int initialNpcCount = gameState.getNpcs().getNpcList().size();
        testBeeHive.interact(engine, gameState);
        assertEquals("Should add bee when enemy is close",
                initialNpcCount + 1, gameState.getNpcs().getNpcList().size());
    }

    @Test
    public void interactDoesNotAddBeeWhenEnemyFar() {
        enemyPigeon.setX(500);
        enemyPigeon.setY(500);
        int initialNpcCount = gameState.getNpcs().getNpcList().size();

        testBeeHive.interact(engine, gameState);
        assertEquals("Should not add bee when enemy is far",
                initialNpcCount, gameState.getNpcs().getNpcList().size());
    }

    @Test
    public void noBeesAddedWhenEnemiesNull() {
        gameState.getEnemies().getEnemyBirds().clear();
        int initialNpcCount = gameState.getNpcs().getNpcList().size();
        testBeeHive.interact(engine, gameState);
        assertEquals("Should not add bee when check returns null",
                initialNpcCount, gameState.getNpcs().getNpcList().size());
    }

    @Test
    public void spawnReload() {
        enemyPigeon.setX(100);
        enemyPigeon.setY(0);
        testBeeHive.interact(engine, gameState);
        int npcCountAfterFirstSpawn = gameState.getNpcs().getNpcList().size();
        testBeeHive.interact(engine, gameState);
        assertEquals("Should not spawn bee immediately after first spawn",
                npcCountAfterFirstSpawn, gameState.getNpcs().getNpcList().size());
        for (int i = 0; i < SpawnerConstants.BEEHIVE_TIMER_INTERVAL + 10; i++) {
            testBeeHive.interact(engine, gameState);
        }
        testBeeHive.interact(engine, gameState);
        assertEquals("Should spawn bee after timer finishes and reloads",
                npcCountAfterFirstSpawn + 1, gameState.getNpcs().getNpcList().size());
    }

    @Test
    public void spawnReloadNotFinished() {
        enemyPigeon.setX(100);
        enemyPigeon.setY(0);
        testBeeHive.interact(engine, gameState);
        int npcCount = gameState.getNpcs().getNpcList().size();
        // Tick a few times (not enough for timer to finish)
        for (int i = 0; i < 5; i++) {
            testBeeHive.interact(engine, gameState);
        }
        assertEquals("Should not spawn bee before timer finishes",
                npcCount, gameState.getNpcs().getNpcList().size());
    }

    @Test
    public void checkAndSpawnBeeReturnsNull() {
        gameState.getEnemies().getEnemyBirds().clear();
        Npc spawnedBee = testBeeHive.checkAndSpawnBee(gameState.getEnemies().getEnemyBirds());
        assertEquals("Should return null when no enemies are present", null, spawnedBee);
    }

    @Test
    public void checkAndSpawnBeeWhenNoEnemiesClose() {
        enemyPigeon.setX(500);
        enemyPigeon.setY(500);
        Npc spawnedBee = testBeeHive.checkAndSpawnBee(gameState.getEnemies().getEnemyBirds());
        assertEquals("Should return null when no enemies are close", null, spawnedBee);
    }

    @Test
    public void checkAndSpawnBeeWhenEnemyClose() {
        enemyPigeon.setX(100);
        enemyPigeon.setY(0);
        Npc spawnedBee = testBeeHive.checkAndSpawnBee(gameState.getEnemies().getEnemyBirds());
        assertNotNull("Should return a GuardBee", spawnedBee);
        assertTrue("Should be a GuardBee", spawnedBee instanceof GuardBee);
    }

    @Test
    public void checkAndSpawnBeeWhenOnBorder() {
        enemyPigeon.setX(0);
        enemyPigeon.setY(350);
        Npc spawnedBee = testBeeHive.checkAndSpawnBee(gameState.getEnemies().getEnemyBirds());
        assertNull("Should return null when enemy is exactly on detection border", spawnedBee);
    }

    @Test
    public void checkAndSpawnBeeSpawnsOnlyOneBeePerEnemy() {
        Pigeon pigeon1 = new Pigeon(50, 0, null);
        Pigeon pigeon2 = new Pigeon(100, 0, null);
        Pigeon pigeon3 = new Pigeon(150, 0, null);

        gameState.getEnemies().getEnemyBirds().add(pigeon1);
        gameState.getEnemies().getEnemyBirds().add(pigeon2);
        gameState.getEnemies().getEnemyBirds().add(pigeon3);

        testBeeHive.interact(engine, gameState);
        int npcCount = gameState.getNpcs().getNpcList().size();
        assertEquals("Should spawn only one bee per interact call", 1, npcCount);
    }

    @Test
    public void beeTargetsFirstEnemyInRange() {
        // Add multiple enemies
        enemyPigeon.setX(50);
        enemyPigeon.setY(0);
        Pigeon pigeon2 = new Pigeon(100, 0, null);
        gameState.getEnemies().getEnemyBirds().add(pigeon2);
        GuardBee guardBee =
                (GuardBee) testBeeHive.checkAndSpawnBee(gameState.getEnemies().getEnemyBirds());

        assertNotNull("Should spawn bee", guardBee);
        assertEquals("Bee should target first enemy in range",
                enemyPigeon, guardBee.getTrackedTarget());
    }

    @Test
    public void spawnReloadSpawnAgain() {
        enemyPigeon.setX(100);
        enemyPigeon.setY(0);
        testBeeHive.interact(engine, gameState);
        int countAfterFirst = gameState.getNpcs().getNpcList().size();
        assertEquals("Should spawn first bee", 1, countAfterFirst);

        // Try immediate spawn (should fail - not loaded)
        testBeeHive.interact(engine, gameState);
        assertEquals("Should not spawn second bee immediately", 1,
                gameState.getNpcs().getNpcList().size());
        for (int i = 0; i < SpawnerConstants.BEEHIVE_TIMER_INTERVAL + 10; i++) {
            testBeeHive.interact(engine, gameState);
        }
        // Spawn again (should succeed - reloaded)
        testBeeHive.interact(engine, gameState);
        assertEquals("Should spawn second bee after reload", 2,
                gameState.getNpcs().getNpcList().size());
    }

    @Test
    public void beehiveSpawnsBeeAtItsOwnPosition() {
        enemyPigeon.setX(200);
        enemyPigeon.setY(200);

        Npc bee = testBeeHive.checkAndSpawnBee(gameState.getEnemies().getEnemyBirds());
        assertNotNull("Should spawn bee", bee);
        assertTrue("Instance of GuardBee", bee instanceof GuardBee);
        assertEquals("Bee should spawn at beehive X position", 0, bee.getX());
        assertEquals("Bee should spawn at beehive Y position", 0, bee.getY());
    }

    @Test
    public void tickCallsTimerTick() {
        // This is a smoke test that tick executes without error
        testBeeHive.tick(engine, gameState);
        testBeeHive.tick(engine, gameState);
        testBeeHive.tick(engine, gameState);
    }

    @Test
    public void interactCallsSuperInteract() {
        // This is a smoke test that interact executes without error
        testBeeHive.interact(engine, gameState);
    }
}
