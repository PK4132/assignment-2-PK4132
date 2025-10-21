package builder.entities.npc.spawners;

import builder.GameState;

import engine.EngineState;
import engine.timing.RepeatingTimer;
import engine.timing.TickTimer;

/**
 * This is the class that spawns Eagles.
 */
public class EagleSpawner implements Spawner {

    private int positionX = 0;
    private int positionY = 0;
    private int y = 0;
    private TickTimer timer;

    /**
     * This is a constructor for the Eagle Spawner
     * @param x - this is the x Coordinate where it is spawned
     * @param y - this is the y Coordinate where it is spawned
     */
    public EagleSpawner(int x, int y) {
        this.positionX = x;
        this.positionY = y;
        this.timer = new RepeatingTimer(1000);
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
            game.getEnemies().spawnX = this.getX();
            game.getEnemies().spawnY = this.getY();
            game.getEnemies().Birds.add(game.getEnemies().mkE(game.getPlayer()));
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
