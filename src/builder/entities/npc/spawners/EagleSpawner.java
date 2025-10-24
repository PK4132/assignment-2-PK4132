package builder.entities.npc.spawners;

import builder.GameState;


/**
 * This is the class that spawns Eagles.
 */
public class EagleSpawner extends HelpSpawner {
    private static final int DEFAULT_SPAWN_INTERVAL = SpawnerConstants.EAGLE_TIMER_INTERVAL;

    /**
     * Another constructor which calls upon the first one but already has a constant timer interval
     * @param x - the horizontal coordinate of the spawner
     * @param y - the vertical coordinate of the spawner.
     */
    public EagleSpawner(int x, int y) {
        this(x, y, DEFAULT_SPAWN_INTERVAL);
    }

    /**
     * This is also a constructor for the Eagle Spawner.
     * @param x - this is the x Coordinate where it is spawned
     * @param y - this is the y Coordinate where it is spawned
     * @param duration - the timer duration.
     */
    public EagleSpawner(int x, int y, int duration) {
        super(x, y, duration);
    }

    /**
     * Gets the default spawn interval for the Eagle Spawner
     * @return - the default spawn interval
     */
    public int getDefaultSpawnInterval() {
        return DEFAULT_SPAWN_INTERVAL;
    }

    @Override
    protected void spawn(GameState game) {
        game.getEnemies().getEnemyBirds().add(game.getEnemies().mkE(game.getPlayer()));
    }
}