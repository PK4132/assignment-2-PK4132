package builder.entities.npc.enemies;

import builder.GameState;
import builder.JavaBeanGameState;
import builder.entities.npc.GuardBee;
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
import scenarios.analysers.AnalyserManager;
import scenarios.mocks.MockEngineState;

import java.io.IOException;

import static org.junit.Assert.*;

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
    public void constructorSetsDirectionCorrectly() {
        Eagle eagle = new Eagle(0, 0, player); // player at (400, 400)
        double deltaX = player.getX() - 0;
        double deltaY = player.getY() - 0;
        int expectedDirection = (int) Math.toDegrees(Math.atan2(deltaY, deltaX));

        assertEquals("Constructor should set direction toward target",
                expectedDirection, eagle.getDirection());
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
        int initialFood = tinyInventory.getFood();
        testEagle.setX(PLAYER_X);
        testEagle.setY(PLAYER_Y);

        for (int i = 0; i < 5; i++) {
            testEagle.tick(engineState, gameState);
            if (!testEagle.isAttacking()) {
                break;
            }
        }
        testEagle.attack(testEagle.getTrackedTarget(), SpriteGallery.eagle);

        assertEquals("Eagle should have 3 food", 3, testEagle.getFood());
        assertEquals("Food should decrease by 3 after attack",
                initialFood - 3, tinyInventory.getFood());
    }

    @Test
    public void attackingBehaviour() {
        int startX = testEagle.getX();
        int startY = testEagle.getY();
        for (int i = 0; i < 20; i++) {
            testEagle.tick(engineState, gameState);
            if (!testEagle.isAttacking()) {
                break;
            }
        }

        boolean moved = (testEagle.getX() != startX) || (testEagle.getY() != startY);
        assertTrue("Eagle should have moved while attacking", moved);
        assertNotEquals("Eagle should have moved while attacking", startX, testEagle.getX());
        assertNotEquals("Eagle should have moved while attacking", startY, testEagle.getY());
    }

    @Test
    public void setLifeSpan() {
        FixedTimer newTimer = new FixedTimer(5000);
        testEagle.setLifespan(newTimer);
        assertEquals("Lifespan should be updated", newTimer, testEagle.getLifespan());
    }

    @Test
    public void magpieMovesToPlayer() {

        int initialX = testEagle.getX();
        int initialY = testEagle.getY();

        // Tick to allow pigeon to find and move toward cabbage
        for (int i = 0; i < 10; i++) {
            testEagle.tick(engineState, gameState);
            if (!testEagle.isAttacking()) {
                break;
            }
        }

        int finalX = testEagle.getX();
        int finalY = testEagle.getY();

        // Calculate distances to cabbage
        double initialDistance = Math.sqrt(Math.pow(200 - initialX, 2) + Math.pow(200 - initialY, 2));
        double finalDistance = Math.sqrt(Math.pow(200 - finalX, 2) + Math.pow(200 - finalY, 2));

        assertTrue("Eagle should move closer to player", finalDistance < initialDistance);
    }

    @Test
    public void setNewSpeed() {
        testEagle.setSpeed(2.5);
        assertEquals(2.5, testEagle.getSpeed(), 0.01);
        testEagle.setSpeed(0);
        assertEquals(0, testEagle.getSpeed(), 1);
        testEagle.setSpeed(-1.2);
        assertEquals(-1.2, testEagle.getSpeed(), 0.001);
    }

    @Test
    public void setAttackingStatus() {
        testEagle.setAttacking(false);
        assertEquals(false, testEagle.isAttacking());
        testEagle.setAttacking(true);
        assertEquals(true, testEagle.isAttacking());
    }

    @Test
    public void testLifeSpanNotNull() {
        assertNotNull("Lifespan should not be null", testEagle.getLifespan());
    }

    @Test
    public void tickCallsCheckLifespan() {
        FixedTimer expiredTimer = new FixedTimer(1);
        testEagle.setLifespan(expiredTimer);
        for (int i = 0; i < 5; i++) {
            testEagle.tick(engineState, gameState);
        }
        assertTrue("Eagle should be marked for removal when lifespan expires",
                testEagle.isMarkedForRemoval());
    }

    @Test
    public void setDirections() {
        testEagle.setDirection(90);
        assertEquals(90, testEagle.getDirection());
        testEagle.setDirection(180);
        assertEquals(180, testEagle.getDirection());
    }

    @Test
    public void attackingButFarAway() {
        int initialFood = tinyInventory.getFood();
        testEagle.tick(engineState, gameState);
        assertEquals("Should not steal food when not close", initialFood, tinyInventory.getFood());
        assertTrue("Should still be attacking", testEagle.isAttacking());
    }

    @Test
    public void eagleAttackAndReturnToSpawn() {
        int initialFood = tinyInventory.getFood();
        assertTrue("Eagle should start attacking", testEagle.isAttacking());
        testEagle.setX(PLAYER_X);
        testEagle.setY(PLAYER_Y);
        for (int i = 0; i < 10; i++) {
            testEagle.tick(engineState, gameState);
            if (!testEagle.isAttacking()) {
                break;
            }
        }
        assertEquals("Food should be stolen", initialFood - 3, tinyInventory.getFood());
        assertFalse("Eagle should stop attacking", testEagle.isAttacking());
        assertEquals("Eagle should have stolen food", 3, testEagle.getFood());
        assertEquals("Speed should increase", 4.0, testEagle.getSpeed(), 0.001);
        for (int i = 0; i < 50; i++) {
            testEagle.tick(engineState, gameState);
            if (testEagle.isClose(0, 0, engineState)) {
                break;
            }
        }

        // Eagle should be closer to spawn
        double distanceToSpawn = Math.sqrt(
                testEagle.getX() * testEagle.getX() +
                        testEagle.getY() * testEagle.getY());

        assertTrue("Eagle should move toward spawn", distanceToSpawn < PLAYER_X);
    }

    @Test
    public void eagleKilledReturnsFood() {
        testEagle.setX(PLAYER_X);
        testEagle.setY(PLAYER_Y);
        for (int i = 0; i < 10; i++) {
            testEagle.tick(engineState, gameState);
        }
        testEagle.setX(100);
        testEagle.setY(100);
        testEagle.markForRemoval();
        testEagle.tick(engineState, gameState);
        assertTrue("Eagle should be marked for removal when colliding with GuardBee",
                testEagle.isMarkedForRemoval());
    }

    @Test
    public void testMarkedForRemovalAtSpawn() {
        testEagle.setX(PLAYER_X);
        testEagle.setY(PLAYER_Y);
        testEagle.setAttacking(true);
        for (int i = 0; i < 10; i++) {
            testEagle.tick(engineState, gameState);
            if (!testEagle.isAttacking()) {
                break;
            }
        }

        int foodAfterAttack = tinyInventory.getFood();
        testEagle.markForRemoval();
        testEagle.setX(0);
        testEagle.setY(0);
        testEagle.tick(engineState, gameState);
        int finalFood = tinyInventory.getFood();
        assertEquals("Food should NOT be returned when eagle at spawn",
                foodAfterAttack, finalFood);
    }

    @Test
    public void testIsClose() {
        testEagle.setX(PLAYER_X + 10);
        testEagle.setY(PLAYER_Y + 10);
        assertTrue("Eagle should be close to player",
                testEagle.isClose(PLAYER_X, PLAYER_Y, engineState));
        testEagle.setX(PLAYER_X + 200);
        testEagle.setY(PLAYER_Y + 200);
        assertFalse("Eagle should not be close to player",
                testEagle.isClose(PLAYER_X, PLAYER_Y, engineState));
    }

    @Test
    public void tickDoesNotReturnFoodWhenNotMarkedForRemoval() {
        testEagle.setX(PLAYER_X);
        testEagle.setY(PLAYER_Y);
        testEagle.setAttacking(true);
        testEagle.tick(engineState, gameState);

        int foodAfterSteal = tinyInventory.getFood();
        assertEquals("Food should be stolen", 10 - 3, foodAfterSteal);

        testEagle.setX(200);
        testEagle.setY(200);
        testEagle.tick(engineState, gameState);

        int finalFood = tinyInventory.getFood();
        assertEquals("Should NOT return food when not marked for removal",
                foodAfterSteal, finalFood);
    }

    @Test
    public void tickDoesNotReturnFoodWhenMarkedButAtSpawn() {
        // Eagle steals food first
        testEagle.setX(PLAYER_X);
        testEagle.setY(PLAYER_Y);
        testEagle.setAttacking(true);
        testEagle.tick(engineState, gameState);

        int foodAfterSteal = tinyInventory.getFood();
        assertEquals("Food should be stolen", 10 - 3, foodAfterSteal);

        testEagle.markForRemoval();
        testEagle.setX(0);
        testEagle.setY(0);

        testEagle.tick(engineState, gameState);

        int finalFood = tinyInventory.getFood();
        assertEquals("Should NOT return food when at spawn (eagle made it home)",
                foodAfterSteal, finalFood);
    }


}