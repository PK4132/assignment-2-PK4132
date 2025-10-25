package builder.entities.npc;

import builder.GameState;
import builder.JavaBeanGameState;
import builder.entities.npc.enemies.EnemyManager;
import builder.entities.npc.enemies.Magpie;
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

public class NpcManagerTest {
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
    public void tickCleanUp() {
        Magpie magpie = new Magpie(40, 40, player);
        Magpie magpie2 = new Magpie(20, 40, player);

        GuardBee bee = new GuardBee(10, 10, magpie);
        GuardBee bee2 = new GuardBee(20, 10, magpie2);

        enemyManager.getEnemyBirds().add(magpie);
        enemyManager.getEnemyBirds().add(magpie2);
        npcManager.addNpc(bee);
        npcManager.addNpc(bee2);
        assertEquals(2, npcManager.getNpcList().size());
        bee2.markForRemoval();
        npcManager.cleanup();
        assertEquals(1, npcManager.getNpcList().size());
    }

    @Test
    public void getInteractables() {
        Magpie magpie = new Magpie(40, 40, player);
        GuardBee bee = new GuardBee(10, 10, magpie);
        BeeHive beeHive = new BeeHive(50, 50);
        Scarecrow scarecrow = new Scarecrow(200, 200);
        enemyManager.getEnemyBirds().add(magpie);
        npcManager.addNpc(bee);
        npcManager.addNpc(beeHive);
        npcManager.addNpc(scarecrow);
        assertTrue(npcManager.getNpcList().get(0) instanceof GuardBee);
        assertTrue(npcManager.getNpcList().get(1) instanceof BeeHive);
        assertTrue(npcManager.getNpcList().get(2) instanceof Scarecrow);
        assertEquals(3, npcManager.getInteractables().size());
        assertNotNull(npcManager.getInteractables());
    }

    @Test
    public void tickCallsBeeHiveTick() {
        BeeHive beeHive = new BeeHive(10, 20);
        npcManager.addNpc(beeHive);
        npcManager.tick(engineState, gameState);
    }

    @Test
    public void tickCallsScarecrowTick() {
        Scarecrow scarecrow = new Scarecrow(10, 20);
        npcManager.addNpc(scarecrow);
        npcManager.tick(engineState, gameState);
    }

    @Test
    public void tickCallsGuardBeeTick() {
        Magpie magpie = new Magpie(0, 0 ,player);
        GuardBee bee = new GuardBee(50, 50, magpie);
        enemyManager.getEnemyBirds().add(magpie);
        npcManager.addNpc(bee);
        npcManager.tick(engineState, gameState);
        assertNotEquals(50, bee.getX());
    }

    @Test
    public void testRender() {
        Magpie magpie = new Magpie(40, 40, player);
        GuardBee bee = new GuardBee(10, 10, magpie);
        BeeHive beeHive = new BeeHive(50, 50);
        Scarecrow scarecrow = new Scarecrow(200, 200);
        enemyManager.getEnemyBirds().add(magpie);
        npcManager.addNpc(bee);
        npcManager.addNpc(beeHive);
        npcManager.addNpc(scarecrow);
        npcManager.render();
        assertFalse(npcManager.render().isEmpty());
        assertTrue(npcManager.getNpcList().get(0) instanceof GuardBee);
        assertTrue(npcManager.getNpcList().get(1) instanceof BeeHive);
        assertTrue(npcManager.getNpcList().get(2) instanceof Scarecrow);
    }
}
