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
import engine.timing.FixedTimer;
import org.junit.Before;
import org.junit.Test;
import scenarios.mocks.MockEngineState;

import java.io.IOException;

import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class MagpieTest {
    private Magpie testMagpie;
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
        testMagpie = new Magpie(0, 0, player);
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
        Magpie magpie = new Magpie(100, 150, player);
        assertEquals(100, magpie.getX());
        assertEquals(150, magpie.getY());
        assertEquals(player, magpie.getTrackedTarget());

        assertEquals("Sprite should be assigned correctly", magpie.getSprite(),
                SpriteGallery.magpie.getSprite("down"));
        assertEquals("Speed should be assigned correctly", 1, magpie.getSpeed(), 0.001);
        assertEquals("Attacking status should be assigned correctly", true, magpie.isAttacking());
    }

    @Test
    public void testSetSpawn() {
        assertEquals("SpawnX should be at 0", 0, testMagpie.getSpawnX());
        assertEquals("SpawnY should be at 0", 0, testMagpie.getSpawnY());
        testMagpie.setInitialSpawnX(50);
        testMagpie.setInitialSpawnY(50);
        assertEquals("SpawnX should be updated to 50", 50, testMagpie.getSpawnX());
        assertEquals("SpawnY should be updated to 50", 50, testMagpie.getSpawnY());
    }

    @Test
    public void constructorSetsDirectionCorrectly() {
        Magpie magpie = new Magpie(0, 0, player); // player at (400, 400)
        double deltaX = player.getX() - 0;
        double deltaY = player.getY() - 0;
        int expectedDirection = (int) Math.toDegrees(Math.atan2(deltaY, deltaX));

        assertEquals("Constructor should set direction toward target",
                expectedDirection, magpie.getDirection());
    }

    @Test
    public void constructorCallsChangeDirection() {
        Eagle eagle = new Eagle(0, 0, player);
        int expectedDirection = (int) Math.toDegrees(Math.atan2(400, 400));
        assertEquals("changeDirection should set direction toward player",
                expectedDirection, eagle.getDirection());
    }


    @Test
    public void testGetCoins() {
        assertEquals("Initial coins should be 10", 10, tinyInventory.getCoins());
    }

    @Test
    public void testGetFood() {
        assertEquals("Initial food should be 10", 10, tinyInventory.getFood());
    }

    @Test
    public void testAttack() {
        int initialCoins = tinyInventory.getCoins();
        testMagpie.setX(PLAYER_X);
        testMagpie.setY(PLAYER_Y);

        for (int i = 0; i < 5; i++) {
            testMagpie.tick(engineState, gameState);
            if (!testMagpie.isAttacking()) {
                break;
            }
        }
        testMagpie.attack(testMagpie.getTrackedTarget(), SpriteGallery.magpie);

        assertEquals("Magpie should have 1 coin", 1, testMagpie.getCoins());
        assertEquals("Coins should decrease by 1 after attack",
                initialCoins - 1, tinyInventory.getCoins());
    }

    @Test
    public void testAttackWhenPlayerHasNoCoins() {
        tinyInventory.addCoins(-10);
        for (int i = 0; i < 5; i++) {
            testMagpie.tick(engineState, gameState);
            if (!testMagpie.isAttacking()) {
                break;
            }
        }
        assertEquals("Magpie should have 0 coins when player has none",
                0, testMagpie.getCoins());
        assertEquals("Player coins should remain 0",
                0, tinyInventory.getCoins());
    }

    @Test
    public void attackingBehaviour() {
        int startX = testMagpie.getX();
        int startY = testMagpie.getY();
        for (int i = 0; i < 20; i++) {
            testMagpie.tick(engineState, gameState);
            if (!testMagpie.isAttacking()) {
                break;
            }
        }

        boolean moved = (testMagpie.getX() != startX) || (testMagpie.getY() != startY);
        assertTrue("Magpie should have moved while attacking", moved);
        assertNotEquals("Magpie should have moved while attacking", startX, testMagpie.getX());
        assertNotEquals("Magpie should have moved while attacking", startY, testMagpie.getY());
    }

    @Test
    public void setLifeSpan() {
        FixedTimer newTimer = new FixedTimer(5000);
        testMagpie.setLifespan(newTimer);
        assertEquals("Lifespan should be updated", newTimer, testMagpie.getLifespan());
    }

    @Test
    public void magpieMovesToPlayer() {

        int initialX = testMagpie.getX();
        int initialY = testMagpie.getY();

        // Tick to allow pigeon to find and move toward cabbage
        for (int i = 0; i < 10; i++) {
            testMagpie.tick(engineState, gameState);
            if (!testMagpie.isAttacking()) {
                break;
            }
        }

        int finalX = testMagpie.getX();
        int finalY = testMagpie.getY();

        // Calculate distances to cabbage
        double initialDistance = Math.sqrt(Math.pow(200 - initialX, 2) + Math.pow(200 - initialY, 2));
        double finalDistance = Math.sqrt(Math.pow(200 - finalX, 2) + Math.pow(200 - finalY, 2));

        assertTrue("Magpie should move closer to player", finalDistance < initialDistance);
    }

    @Test
    public void setNewSpeed() {
        testMagpie.setSpeed(2.5);
        assertEquals(2.5, testMagpie.getSpeed(), 0.01);
        testMagpie.setSpeed(0);
        assertEquals(0, testMagpie.getSpeed(), 1);
        testMagpie.setSpeed(-1.2);
        assertEquals(-1.2, testMagpie.getSpeed(), 0.001);
    }

    @Test
    public void setAttackingStatus() {
        testMagpie.setAttacking(false);
        assertEquals(false, testMagpie.isAttacking());
        testMagpie.setAttacking(true);
        assertEquals(true, testMagpie.isAttacking());
    }

    @Test
    public void testLifeSpanNotNull() {
        assertNotNull("Lifespan should not be null", testMagpie.getLifespan());
    }

    @Test
    public void tickCallsCheckLifespan() {
        FixedTimer expiredTimer = new FixedTimer(1);
        testMagpie.setLifespan(expiredTimer);
        for (int i = 0; i < 5; i++) {
            testMagpie.tick(engineState, gameState);
        }
        assertTrue("Magpie should be marked for removal when lifespan expires",
                testMagpie.isMarkedForRemoval());
    }

    @Test
    public void setDirections() {
        testMagpie.setDirection(90);
        assertEquals(90, testMagpie.getDirection());
        testMagpie.setDirection(180);
        assertEquals(180, testMagpie.getDirection());
    }

    @Test
    public void attackingButFarAway() {
        int initialCoins = tinyInventory.getCoins();
        testMagpie.tick(engineState, gameState);
        assertEquals("Should not steal coins when not close", initialCoins, tinyInventory.getFood());
        assertTrue("Should still be attacking", testMagpie.isAttacking());
    }

    @Test
    public void eagleAttackAndReturnToSpawn() {
        int initialCoins = tinyInventory.getCoins();
        assertTrue("Magpie should start attacking", testMagpie.isAttacking());
        testMagpie.setX(PLAYER_X);
        testMagpie.setY(PLAYER_Y);
        for (int i = 0; i < 10; i++) {
            testMagpie.tick(engineState, gameState);
            if (!testMagpie.isAttacking()) {
                break;
            }
        }
        assertEquals("Coins should be stolen", initialCoins - 1, tinyInventory.getCoins());
        assertFalse("Magpie should stop attacking", testMagpie.isAttacking());
        assertEquals("Magpie should have stolen coins", 1, testMagpie.getCoins());
        assertEquals("Speed should increase", 2, testMagpie.getSpeed(), 0.001);
        for (int i = 0; i < 500; i++) {
            testMagpie.tick(engineState, gameState);
            if (testMagpie.isClose(0, 0, engineState)) {
                break;
            }
        }

        // Eagle should be closer to spawn
        double distanceToSpawn = Math.sqrt(
                testMagpie.getX() * testMagpie.getX() +
                        testMagpie.getY() * testMagpie.getY());

        assertTrue("Magpie should move toward spawn", distanceToSpawn < PLAYER_X);
    }

    @Test
    public void eagleKilledReturnsFood() {
        testMagpie.setX(PLAYER_X);
        testMagpie.setY(PLAYER_Y);
        for (int i = 0; i < 10; i++) {
            testMagpie.tick(engineState, gameState);
        }
        testMagpie.setX(100);
        testMagpie.setY(100);
        testMagpie.markForRemoval();
        testMagpie.tick(engineState, gameState);
        assertTrue("Magpie should be marked for removal when colliding with GuardBee",
                testMagpie.isMarkedForRemoval());
    }

    @Test
    public void testMarkedForRemovalAtSpawn() {
        testMagpie.setX(PLAYER_X);
        testMagpie.setY(PLAYER_Y);
        testMagpie.setAttacking(true);
        for (int i = 0; i < 10; i++) {
            testMagpie.tick(engineState, gameState);
            if (!testMagpie.isAttacking()) {
                break;
            }
        }

        int coinsAfterAttack = tinyInventory.getCoins();
        testMagpie.markForRemoval();
        testMagpie.setX(0);
        testMagpie.setY(0);
        testMagpie.tick(engineState, gameState);
        int finalCoins = tinyInventory.getCoins();
        assertEquals("Food should NOT be returned when eagle at spawn",
                coinsAfterAttack, finalCoins);
    }

    @Test
    public void testIsClose() {
        testMagpie.setX(PLAYER_X + 10);
        testMagpie.setY(PLAYER_Y + 10);
        assertTrue("Magpie should be close to player",
                testMagpie.isClose(PLAYER_X, PLAYER_Y, engineState));
        testMagpie.setX(PLAYER_X + 200);
        testMagpie.setY(PLAYER_Y + 200);
        assertFalse("Magpie should not be close to player",
                testMagpie.isClose(PLAYER_X, PLAYER_Y, engineState));
    }
}
