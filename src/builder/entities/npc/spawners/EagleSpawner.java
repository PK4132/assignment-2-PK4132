package builder.entities.npc.spawners;

import builder.GameState;

import engine.EngineState;
import engine.timing.RepeatingTimer;
import engine.timing.TickTimer;

/**
 * This is the class that spawns Eagles.
 */
public class EagleSpawner implements Spawner {
    private static final int DEFAULT_SPAWN_INTERVAL = SpawnerConstants.EAGLE_TIMER_INTERVAL;
    private int positionX = 0;
    private int positionY = 0;
    private TickTimer timer;

    /**
     * Another constructor which calls upon the first one but already has a constant timer interval
     * @param x - the horizontal coordinate of the spawner
     * @param y - the vertical coordinate of the spawner.
     */
    public EagleSpawner(int x, int y) {
        new EagleSpawner(x, y, DEFAULT_SPAWN_INTERVAL);
    }

    /**
     * This is also a constructor for the Eagle Spawner.
     * @param x - this is the x Coordinate where it is spawned
     * @param y - this is the y Coordinate where it is spawned
     * @param duration - the timer duration.
     */
    public EagleSpawner(int x, int y, int duration) {
        this.positionX = x;
        this.positionY = y;
        this.timer = new RepeatingTimer(duration);
    }

    @Override
    public TickTimer getTimer() {
        return this.timer;
    }

    @Override
    public void tick(EngineState state, GameState game) {
        this.timer.tick();
        if (this.getTimer().isFinished()) {
            game.getEnemies().setSpawnX(this.getX());
            game.getEnemies().setSpawnY(this.getY());
            game.getEnemies().getEnemyBirds().add(game.getEnemies().mkE(game.getPlayer()));
        }
    }

    @Override
    public int getX() {
        return this.positionX;
    }

    @Override
    public void setX(int x) {
        this.positionX = x;
    }

    @Override
    public int getY() {
        return this.positionY;
    }

    @Override
    public void setY(int y) {
        this.positionY = y;
    }
}
