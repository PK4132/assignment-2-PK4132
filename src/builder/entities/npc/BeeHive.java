package builder.entities.npc;

import builder.GameState;
import builder.entities.npc.enemies.Enemy;
import builder.entities.npc.spawners.SpawnerConstants;
import builder.ui.SpriteGallery;

import engine.EngineState;
import engine.art.sprites.SpriteGroup;
import engine.timing.RepeatingTimer;

import java.util.ArrayList;

/** Spawns bees it fires at enemy's within a set range */
public class BeeHive extends Npc {
    private static final int DEFAULT_SPAWN_INTERVAL = SpawnerConstants.BEEHIVE_TIMER_INTERVAL;


    public static final int DETECTION_DISTANCE = 350;
    public static final int FOOD_COST = 2;
    public static final int COIN_COST = 2;
    private static final SpriteGroup art = SpriteGallery.hive;
    private boolean loaded = true;

    private final RepeatingTimer timer = new RepeatingTimer(DEFAULT_SPAWN_INTERVAL);

    /**
     * This is the constructor for the Beehive
     * @param x - the horizontal coordinate for the Beehive
     * @param y - the vertical coordinate for the Beehive
     */
    public BeeHive(int x, int y) {
        super(x, y);
        this.setSprite(art.getSprite("default"));
        this.setSpeed(0);
    }


    /**
     * Gets the default spawn interval for the Eagle Spawner
     * @return - the default spawn interval
     */
    public int getDefaultSpawnInterval() {
        return DEFAULT_SPAWN_INTERVAL;
    }


    @Override
    public void tick(EngineState state, GameState game) {
        super.tick(state);
        this.timer.tick();
    }

    @Override
    public void interact(EngineState state, GameState game) {
        super.interact(state, game);
        //Could make a pixel to tile method
        timer.tick();

        Npc npc = this.checkAndSpawnBee(game.getEnemies().getEnemyBirds());
        //What does this do?
        if (npc != null) {
            game.getNpcs().getNpcList().add(npc);
        }
        if (timer.isFinished()) {
            this.loaded = true;
        }
    }

    /**
     * This function creates a new GuardBee depending on if there are any enemies.
     * It makes one guard bee per enemy.
     * @param targets - the list of enemies
     * @return a new GuardBee per enemy.
     */
    public Npc checkAndSpawnBee(ArrayList<Enemy> targets) {
        for (Enemy enemy : targets) {
            if (this.distanceFrom(enemy) < DETECTION_DISTANCE && this.loaded) {
                this.loaded = false;
                return new GuardBee(
                        this.getX(), this.getY(), enemy); // can only spawn one bee in a frame
            }
        }
        return null;
    }
}
