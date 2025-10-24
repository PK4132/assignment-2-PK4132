package builder.entities.npc;

import builder.GameState;
import builder.JavaBeanGameState;
import builder.entities.npc.enemies.Eagle;
import builder.entities.npc.enemies.EnemyManager;
import builder.entities.npc.enemies.Magpie;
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

public class ScarecrowTest {
    private Scarecrow testScarecrow;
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
        testScarecrow = new Scarecrow(0, 0);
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
        Scarecrow scarecrow = new Scarecrow(100,100);
        assertEquals("Speed should be set to 0", 0, scarecrow.getSpeed(), 0.001);
    }

    @Test
    public void testCoinCost() {
        assertEquals(2, Scarecrow.COIN_COST);
    }

    @Test
    public void testDefaultSpawnInterval() {
        Scarecrow scarecrow = new Scarecrow(0, 0);
        assertEquals(SpawnerConstants.SCARECROW_TIMER_INTERVAL, scarecrow.getDefaultSpawnInterval());
    }

    @Test
    public void testMagpieJustOutsideRadius() {
        testScarecrow.setX(0);
        testScarecrow.setY(0);
        Magpie magpie = new Magpie(321, 0, player);
        magpie.setAttacking(true);

        gameState.getEnemies().getEnemyBirds().add(magpie);
        testScarecrow.interact(engine, gameState);
        assertEquals("Magpie should still be attacking", true, magpie.isAttacking());
    }

    @Test
    public void testMagpieJustInsideRadius() {
        testScarecrow.setX(0);
        testScarecrow.setY(0);
        Magpie magpie = new Magpie(319, 0, player);
        magpie.setAttacking(true);

        gameState.getEnemies().getEnemyBirds().add(magpie);

        testScarecrow.interact(engine, gameState);

        assertFalse("Magpie just inside radius should be scared", magpie.isAttacking());
    }

    @Test
    public void testMagpieExactlyAtRadius() {
        testScarecrow.setX(0);
        testScarecrow.setY(0);

        // Place magpie exactly at scare radius (320)
        Magpie magpie = new Magpie(320, 0, player);
        magpie.setAttacking(true);

        gameState.getEnemies().getEnemyBirds().add(magpie);

        testScarecrow.interact(engine, gameState);
        assertEquals("Magpie exactly at radius should still be attacking",
                true, magpie.isAttacking());
    }

    @Test
    public void testInteractDoesNotAffectEagles() {
        testScarecrow.setX(100);
        testScarecrow.setY(100);
        Eagle eagle = new Eagle(150, 100, player);
        eagle.setAttacking(true);
        gameState.getEnemies().getEnemyBirds().add(eagle);
        testScarecrow.interact(engine, gameState);
        assertEquals("Eagle should still be attacking", true, eagle.isAttacking());
    }

    @Test
    public void interactOnlyScaresBirdsWithinRadius() {
        testScarecrow.setX(0);
        testScarecrow.setY(0);
        Magpie closeMagpie = new Magpie(200, 0, player);
        closeMagpie.setAttacking(true);
        Magpie farMagpie = new Magpie(500, 0, player);
        farMagpie.setAttacking(true);
        gameState.getEnemies().getEnemyBirds().add(closeMagpie);
        gameState.getEnemies().getEnemyBirds().add(farMagpie);
        testScarecrow.interact(engine, gameState);
        assertFalse("Close magpie should be scared", closeMagpie.isAttacking());
        assertTrue("Far magpie should still be attacking", farMagpie.isAttacking());
    }

    @Test
    public void testInteractScaresBothMagpiesAndPigeons() {
        testScarecrow.setX(100);
        testScarecrow.setY(100);
        Magpie magpie = new Magpie(150, 100, player);
        Pigeon pigeon = new Pigeon(100, 150, null);
        magpie.setAttacking(true);
        pigeon.setAttacking(true);
        gameState.getEnemies().getEnemyBirds().add(magpie);
        gameState.getEnemies().getEnemyBirds().add(pigeon);
        testScarecrow.interact(engine, gameState);
        assertFalse("Magpie should be scared", magpie.isAttacking());
        assertFalse("Pigeon should be scared", pigeon.isAttacking());
    }

    @Test
    public void testInteractOutsideRadius() {
        testScarecrow.setX(100);
        testScarecrow.setY(100);
        Magpie magpie = new Magpie(550, 500, player);
        Pigeon pigeon = new Pigeon(500, 550, null);
        magpie.setAttacking(true);
        pigeon.setAttacking(true);
        gameState.getEnemies().getEnemyBirds().add(magpie);
        gameState.getEnemies().getEnemyBirds().add(pigeon);
        testScarecrow.interact(engine, gameState);
        assertTrue("Magpie should still be attacking", magpie.isAttacking());
        assertTrue("Pigeon should still be attacking", pigeon.isAttacking());
    }

    @Test
    public void tickCallsTimerTick() {
        // Smoke test to ensure timer.tick() is called within tick()
        // Checks that the tick method runs without error
        testScarecrow.tick(engine);
        testScarecrow.tick(engine);
        testScarecrow.tick(engine);
    }

    @Test
    public void testScarecrowStaysStill() {
        testScarecrow.setX(100);
        testScarecrow.setY(100);
        testScarecrow.setSpeed(0);
        int startX = testScarecrow.getX();
        testScarecrow.tick(engine);
        assertEquals("Scarecrow should not move (speed is 0)", startX, testScarecrow.getX());
    }

    @Test
    public void interactCallsSuperInteract() {
        //Smoke test to ensure super.interact is called without error
        testScarecrow.interact(engine, gameState);
    }
}
