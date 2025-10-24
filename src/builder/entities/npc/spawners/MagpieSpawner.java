package builder.entities.npc.spawners;

import builder.GameState;

/**
 * This is the class that spawns Magpies.
 */
public class MagpieSpawner extends HelpSpawner {
    private static final int DEFAULT_SPAWN_INTERVAL = SpawnerConstants.MAGPIE_TIMER_INTERVAL;

    /**
     * Another constructor which calls upon the first one but already has a constant timer interval
     * @param x - the horizontal coordinate of the spawner
     * @param y - the vertical coordinate of the spawner.
     */
    public MagpieSpawner(int x, int y) {
        this(x, y, DEFAULT_SPAWN_INTERVAL);
    }

    /**
     * Gets the default spawn interval for the Eagle Spawner
     * @return - the default spawn interval
     */
    public int getDefaultSpawnInterval() {
        return DEFAULT_SPAWN_INTERVAL;
    }

    /**
     * This is the constructor for the MagpieSpawner
     * @param x - the x coordinate of the spawner
     * @param y - the y coordinate of the spawner
     * @param duration - the duration of the spawner's timer
     */
    public MagpieSpawner(int x, int y, int duration) {
        super(x, y, duration);
    }

    @Override
    protected void spawn(GameState game) {
        game.getEnemies().getEnemyBirds().add(game.getEnemies().mkM(game.getPlayer()));
    }
}