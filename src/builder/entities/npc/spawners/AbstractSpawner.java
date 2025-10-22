package builder.entities.npc.spawners;

import builder.GameState;
import engine.EngineState;
import engine.game.HasPosition;
import engine.timing.RepeatingTimer;
import engine.timing.TickTimer;

/**
 * Abstract base class for spawners that handles common position and timer management.
 */
public abstract class AbstractSpawner implements Spawner {
    private int positionX;
    private int positionY;
    private TickTimer timer;

    /**
     * Constructor for spawner with custom timer duration
     * @param x - the x coordinate of the spawner
     * @param y - the y coordinate of the spawner
     * @param duration - the timer duration between spawns
     */
    public AbstractSpawner(int x, int y, int duration) {
        this.positionX = x;
        this.positionY = y;
        this.timer = new RepeatingTimer(duration);
    }


    @Override
    public TickTimer getTimer() {
        return this.timer;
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

    /**
     * Common tick logic that handles timer ticking and spawning
     * @param state - the engine state
     * @param game - the game state
     */
    @Override
    public void tick(EngineState state, GameState game) {
        this.timer.tick();
        if (this.timer.isFinished()) {
            game.getEnemies().setSpawnX(this.positionX);
            game.getEnemies().setSpawnY(this.positionY);
            spawn(game);
        }
    }

    /**
     * Template method for spawning specific enemy types.
     * Subclasses must implement this to define what gets spawned.
     * @param game - the game state
     */
    protected abstract void spawn(GameState game);

    /**
     * Return how far away this spawner is from the given position
     *
     * @param position the position we are measuring to from this spawner's position!
     * @return integer representation for how far apart they are
     */
    protected int distanceFrom(HasPosition position) {
        int deltaX = position.getX() - this.positionX;
        int deltaY = position.getY() - this.positionY;
        return (int) Math.sqrt(deltaX * deltaX + deltaY * deltaY);
    }
}