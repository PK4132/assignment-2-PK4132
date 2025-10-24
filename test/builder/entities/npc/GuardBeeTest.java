package builder.entities.npc;

import builder.GameState;
import builder.JavaBeanFarm;
import builder.JavaBeanGameState;
import builder.entities.npc.enemies.EnemyManager;
import builder.entities.npc.enemies.Pigeon;
import builder.inventory.TinyInventory;
import builder.player.ChickenFarmer;
import builder.player.Player;
import builder.ui.SpriteGallery;
import builder.world.BeanWorld;
import builder.world.WorldBuilder;
import builder.world.WorldLoadException;
import engine.Engine;
import engine.EngineState;
import engine.game.Game;
import engine.renderer.Dimensions;
import engine.renderer.TileGrid;
import engine.timing.FixedTimer;
import org.junit.Before;
import org.junit.Test;
import scenarios.analysers.AnalyserManager;
import scenarios.details.ScenarioDetails;
import scenarios.mocks.MockCore;
import scenarios.mocks.MockEngineState;

import java.io.FileReader;
import java.io.IOException;

import static org.junit.Assert.*;

public class GuardBeeTest {
    private GuardBee testBee;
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
        testBee = new GuardBee(0, 0, enemyPigeon);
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
        GuardBee bee = new GuardBee(50, 50, enemyPigeon);
        assertEquals(50, bee.getX());
        assertEquals(50, bee.getY());
        assertEquals(bee.getTrackedTarget(), enemyPigeon);
        assertEquals(bee.getSprite(), SpriteGallery.bee.getSprite("default"));
    }

    @Test
    public void ConstructorSetsSpeed() {
        GuardBee bee = new GuardBee(0, 0, enemyPigeon);
        assertEquals("Speed should be set to 2", 2.0, bee.getSpeed(), 0.001);
    }

    @Test
    public void testLifespanSetterGetter() {
        FixedTimer timer = new FixedTimer(100);
        testBee.setLifespan(timer);
        assertEquals("Lifespan should be set to 100", timer, testBee.getLifespan());
    }

    @Test
    public void movesTowardsPigeon() {
        int initialX = testBee.getX();
        int initialY = testBee.getY();

        for (int i = 0; i < 50; i++) {
            testBee.tick(engine, gameState);
        }

        int finalX = testBee.getX();
        int finalY = testBee.getY();

        // Calculate distances to cabbage
        double initialDistance = Math.sqrt(Math.pow(200 - initialX, 2) + Math.pow(200 - initialY, 2));
        double finalDistance = Math.sqrt(Math.pow(200 - finalX, 2) + Math.pow(200 - finalY, 2));

        assertTrue("Pigeon should move closer to cabbage", finalDistance < initialDistance);
    }

    @Test
    public void updateArtBasedOnDirection_goingDown() {
        testBee.setDirection(90);
        testBee.updateArtBasedOnDirection();

        assertEquals("Should set 'down' sprite when facing down",
                SpriteGallery.bee.getSprite("down"), testBee.getSprite());
    }

    @Test
    public void updateArtBasedOnDirection_goingUp() {
        testBee.setDirection(270);
        testBee.updateArtBasedOnDirection();

        assertEquals("Should set 'up' sprite when facing up",
                SpriteGallery.bee.getSprite("up"), testBee.getSprite());
    }

    @Test
    public void updateArtBasedOnDirection_goingRight() {
        testBee.setDirection(0);
        testBee.updateArtBasedOnDirection();

        assertEquals("Should set 'right' sprite when facing right",
                SpriteGallery.bee.getSprite("right"), testBee.getSprite());
    }

    @Test
    public void updateArtBasedOnDirection_goingLeft() {
        testBee.setDirection(180);
        testBee.updateArtBasedOnDirection();

        assertEquals("Should set 'left' sprite when facing left",
                SpriteGallery.bee.getSprite("left"), testBee.getSprite());
    }

    @Test
    public void beeNotCloseToEnemy() {
        testBee.setX(100);
        testBee.setY(100);
        enemyPigeon.setX(200);
        enemyPigeon.setY(200);
        testBee.tick(engine, gameState);

        assertFalse("Enemy should not be marked when bee not close",
                enemyPigeon.isMarkedForRemoval());
        assertFalse("Bee should not be marked when not hitting enemy",
                testBee.isMarkedForRemoval());
    }

    @Test
    public void beeIsCloseToEnemy() {
        testBee.setX(200);
        testBee.setY(200);
        enemyPigeon.setX(200);
        enemyPigeon.setY(200);

        testBee.tick(engine, gameState);
        assertTrue("Enemy should be marked when bee hits", enemyPigeon.isMarkedForRemoval());
        assertTrue("Bee should be marked when it hits", testBee.isMarkedForRemoval());
    }

    @Test
    public void enemyOutOfRange() {
        testBee.setX(0);
        testBee.setY(0);

        enemyPigeon.setX(500);
        enemyPigeon.setY(500);

        int initialDirection = testBee.getDirection();

        testBee.tick(engine, gameState);

        assertEquals("Should not lock onto distant enemy", initialDirection, testBee.getDirection());
    }


    @Test
    public void targetIsNotNull() {
        testBee.tick(engine, gameState);
        assertNotEquals("Should process full tick when target not null", 0, testBee.getX());
    }

    @Test
    public void tickCallsCheckLifespan() {
        FixedTimer expiredTimer = new FixedTimer(1);
        testBee.setLifespan(expiredTimer);

        for (int i = 0; i < 5; i++) {
            testBee.tick(engine, gameState);
        }

        assertTrue("Bee should be marked for removal when lifespan expires",
                testBee.isMarkedForRemoval());
    }
    @Test
    public void tickCallsUpdateArtBasedOnDirection() {
        GameState testGame = new JavaBeanGameState(gameState.getWorld(),
                gameState.getPlayer(), tinyInventory,
                gameState.getNpcs(), new EnemyManager(dimensions));
        testBee.setDirection(270); // Going up
        testBee.tick(engine, testGame);

        // Sprite should be updated based on direction
        assertEquals("Should set 'up' sprite when facing up",
                SpriteGallery.bee.getSprite("up"), testBee.getSprite());
    }

    @Test
    public void tickMarksBeeForRemovalWhenNoEnemies() {
        GameState testGame = new JavaBeanGameState(gameState.getWorld(),
                gameState.getPlayer(), tinyInventory,
                gameState.getNpcs(), new EnemyManager(dimensions));
        assertFalse("Bee should not be marked initially", testBee.isMarkedForRemoval());

        testBee.tick(engine, testGame);

        assertTrue("Bee should be marked for removal when no enemies exist",
                testBee.isMarkedForRemoval());
    }

    @Test
    public void testEnemiesEmpty() {
        GameState testGame = new JavaBeanGameState(gameState.getWorld(),
                gameState.getPlayer(), tinyInventory,
                gameState.getNpcs(), new EnemyManager(dimensions));
        testBee.tick(engine, testGame);
        assertTrue("Should be removed when no enemies exist", testBee.isMarkedForRemoval());
    }

    @Test
    public void testEnemiesNotEmpty() {
        testBee.tick(engine, gameState);
        assertFalse("Should not be removed when enemies exist", testBee.isMarkedForRemoval());
    }

    @Test
    public void beeDestroyEnemy() {
        testBee.setX(100);
        testBee.setY(100);
        enemyPigeon.setX(150);
        enemyPigeon.setY(150);

        // Tick until bee reaches pigeon
        for (int i = 0; i < 50; i++) {
            if (testBee.isMarkedForRemoval()) {
                break;
            }
            testBee.tick(engine, gameState);
        }

        assertTrue("Bee should eventually hit enemy or time out",
                testBee.isMarkedForRemoval() || enemyPigeon.isMarkedForRemoval());
    }

    @Test
    public void beeHasNoTargets() {
        GameState testGame = new JavaBeanGameState(gameState.getWorld(),
                gameState.getPlayer(), tinyInventory,
                gameState.getNpcs(), new EnemyManager(dimensions));
        assertFalse("Bee should not be marked initially", testBee.isMarkedForRemoval());

        testBee.tick(engine, testGame);

        assertTrue("Bee should disappear when no enemies exist",
                testBee.isMarkedForRemoval());
    }

    @Test
    public void conditionalLine98_targetIsNull() {
        GameState testGame = new JavaBeanGameState(gameState.getWorld(),
                gameState.getPlayer(), tinyInventory,
                gameState.getNpcs(), new EnemyManager(dimensions));

        testBee.tick(engine, testGame);

        // Should return early and head to spawn
        double deltaX = 100 - testBee.getX();
        double deltaY = 100 - testBee.getY();
        int expectedDirection = (int) Math.toDegrees(Math.atan2(deltaY, deltaX));

        assertEquals("Should head to spawn when target is null",
                expectedDirection, testBee.getDirection());
    }
}