package builder.entities.npc.spawners;

import builder.GameState;

import engine.EngineState;
import engine.timing.RepeatingTimer;
import engine.timing.TickTimer;

/**
 * This is the class for the spawner that spawns Magpies.
 */
public class MagpieSpawner implements Spawner {
    private static final int DEFAULT_SPAWN_INTERVAL = SpawnerConstants.MAGPIE_TIMER_INTERVAL;
    private int positionX = 0;
    private int positionY = 0;
    private TickTimer timer;
    //Method overload - need to delete other constructor?

    /**
     * Another constructor which calls upon the first one but already has a constant timer interval
     * @param x - the horizontal coordinate of the spawner
     * @param y - the vertical coordinate of the spawner.
     */
    public MagpieSpawner(int x, int y) {
        new MagpieSpawner(x, y, DEFAULT_SPAWN_INTERVAL);
    }

    /**
     * This is the constructor for the MagpieSpawner
     * @param x - the x coordinate of the spawner
     * @param y - the y coordinate of the spawner
     * @param duration - the duration of the spawner's timer
     */
    public MagpieSpawner(int x, int y, int duration) {
        this.positionX = x;
        this.positionY = y;
        this.timer = new RepeatingTimer(duration);
    }

    @Override
    public TickTimer getTimer() {
        return timer;
    }

    @Override
    public void tick(EngineState state, GameState game) {
        this.timer.tick();
        if (this.getTimer().isFinished()) {
            game.getEnemies().setSpawnX(this.getX());
            game.getEnemies().setSpawnY(this.getY());
            game.getEnemies().getEnemyBirds().add(game.getEnemies().mkM(game.getPlayer()));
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
